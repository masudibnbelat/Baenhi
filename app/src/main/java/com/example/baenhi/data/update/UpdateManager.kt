package com.example.baenhi.data.update

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.baenhi.MainActivity
import com.example.baenhi.R
import com.example.baenhi.receiver.UpdateAlarmReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Process-wide update engine.
 *
 * Responsibilities:
 *  - checks GitHub Releases in the background (on app start, on a 6-hour alarm and on boot),
 *  - downloads the newest APK automatically into app-private storage,
 *  - remembers the last known release so the install modal can be shown instantly when the app opens,
 *  - fires a system notification when a release is ready to install,
 *  - launches the system package installer when the user taps "Install now".
 *
 * Everything is driven off [state] so Compose screens can simply collect it.
 */
object UpdateManager {

    private const val PREFS = "baenhi_updates"
    private const val CHANNEL_ID = "app_update_channel"
    private const val NOTIFICATION_ID = 7001
    /**
     * Background check interval in minutes.
     *
     * 6 hours: a 1-minute repeating alarm (the old test-mode value) woke the
     * device constantly, drained battery and was killed by Xiaomi/Oppo/Vivo
     * battery optimisers, so background checks silently stopped working.
     */
    const val CHECK_INTERVAL_MINUTES = 360L
    private const val LAST_CHECK_KEY = "last_check_ms"
    private const val DISMISSED_TAG_KEY = "dismissed_tag"
    private const val CACHED_RELEASE_KEY = "cached_release"
    private const val AUTO_UPDATE_KEY = "auto_update_enabled"
    /** App-open checks are throttled separately so a fresh release is noticed soon. */
    private const val APP_OPEN_THROTTLE_MINUTES = 60L

    /** Full UI/domain state of the update flow. */
    data class UpdateState(
        val phase: Phase = Phase.Idle,
        val release: UpdateRelease? = null,
        val progress: Int = 0,
        val error: String? = null,
        val apkFile: File? = null,
        val installedVersion: String = "—"
    ) {
        /** Show the install dialog? Downloaded APKs and available releases both qualify. */
        val shouldPrompt: Boolean
            get() = release != null && (phase == Phase.Ready || (phase == Phase.Available && apkFile != null)) &&
                phase != Phase.Installing
    }

    enum class Phase {
        Idle,          // nothing known
        Checking,      // talking to GitHub
        Available,     // newer release found, download starting
        Downloading,
        Ready,         // APK on disk, waiting for the user
        Installing,    // system installer launched
        Error,         // network / download problem
        UpToDate
    }

    private val _state = MutableStateFlow(UpdateState())
    val state: StateFlow<UpdateState> = _state

    private val scope = CoroutineScope(Dispatchers.IO)
    private val running = java.util.concurrent.atomic.AtomicBoolean(false)

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Auto check + background download toggle (Settings). Default ON. */
    // Auto-update is always on — it is not a user option.
    fun isAutoUpdateEnabled(context: Context): Boolean = true

    fun setAutoUpdateEnabled(context: Context, enabled: Boolean) {
        // No-op: auto-update cannot be turned off.
    }

    fun lastCheckMs(context: Context): Long = prefs(context).getLong(LAST_CHECK_KEY, 0L)

    /** Entry point called from Application/MainActivity; throttled unless [force]. */
    fun checkForUpdates(context: Context, force: Boolean = false) {
        if (!running.compareAndSet(false, true)) return
        val app = context.applicationContext
        scope.launch {
            try {
                val repository = UpdateRepository(app)
                _state.update { it.copy(phase = Phase.Checking, installedVersion = repository.installedVersion()) }

                val last = prefs(app).getLong(LAST_CHECK_KEY, 0L)
                val recent = System.currentTimeMillis() - last < TimeUnit.MINUTES.toMillis(APP_OPEN_THROTTLE_MINUTES)
                if (!force && (!isAutoUpdateEnabled(app) || recent)) {
                    // Still hydrate from cache so a previously downloaded update survives restarts.
                    hydrateFromCache(app, repository)
                    // Never leave the UI stuck on "checking" after a throttled run.
                    if (_state.value.phase == Phase.Checking) {
                        _state.update { it.copy(phase = if (it.release != null) Phase.Ready else Phase.Idle) }
                    }
                    return@launch
                }

                when (val result = repository.checkForUpdate(forceFresh = force)) {
                    is UpdateCheckResult.Available -> {
                        prefs(app).edit().putLong(LAST_CHECK_KEY, System.currentTimeMillis()).apply()
                        // The same APK may already be sitting on disk from an earlier check:
                        // never re-download it, otherwise a short check interval would restart
                        // the download every single run.
                        val existing = apkFileFor(app, result.release)
                        if (existing.exists() && repository.isDownloadedApkNewer(existing)) {
                            cacheRelease(app, result.release)
                            _state.update {
                                it.copy(phase = Phase.Ready, release = result.release, error = null,
                                        apkFile = existing, progress = 100)
                            }
                            return@launch
                        }
                        cacheRelease(app, result.release)
                        _state.update { it.copy(release = result.release, error = null, apkFile = null) }
                        download(app, repository, result.release)
                    }
                    is UpdateCheckResult.NoUpdate, is UpdateCheckResult.NoRelease -> {
                        prefs(app).edit().putLong(LAST_CHECK_KEY, System.currentTimeMillis()).apply()
                        clearCachedRelease(app)
                        _state.update { it.copy(phase = Phase.UpToDate, release = null, error = null) }
                    }
                    is UpdateCheckResult.Unchanged -> {
                        // Release unchanged: keep any cached/downloaded update.
                        prefs(app).edit().putLong(LAST_CHECK_KEY, System.currentTimeMillis()).apply()
                        hydrateFromCache(app, repository)
                        if (_state.value.phase == Phase.Checking) {
                            _state.update { it.copy(phase = if (it.release != null) Phase.Ready else Phase.UpToDate) }
                        }
                    }
                    is UpdateCheckResult.Error -> {
                        hydrateFromCache(app, repository)
                        if (_state.value.release == null) {
                            _state.update { it.copy(phase = Phase.Error, error = result.message) }
                        }
                    }
                }
                if (_state.value.phase == Phase.Checking) {
                    _state.update { it.copy(phase = Phase.Idle) }
                }
            } finally {
                running.set(false)
            }
        }
    }

    /**
     * Same check, but suspends until check + download finish. The alarm
     * receiver uses this with goAsync() so Android does not kill the process
     * mid-download when the app is closed.
     */
    suspend fun checkForUpdatesAndWait(context: Context) {
        checkForUpdates(context, force = true)
        // checkForUpdates runs on [scope]; wait until it releases the guard.
        while (running.get()) kotlinx.coroutines.delay(250)
    }

    private suspend fun hydrateFromCache(context: Context, repository: UpdateRepository) {
        val raw = prefs(context).getString(CACHED_RELEASE_KEY, null) ?: return
        val release = runCatching { releaseFromJson(JSONObject(raw)) }.getOrNull() ?: return
        if (compareVersions(release.versionName, repository.installedVersion()) <= 0) return
        val cachedApk = apkFileFor(context, release)
        if (cachedApk.exists() && repository.isDownloadedApkNewer(cachedApk)) {
            _state.update { it.copy(phase = Phase.Ready, release = release, apkFile = cachedApk, installedVersion = repository.installedVersion()) }
        }
    }

    private suspend fun download(context: Context, repository: UpdateRepository, release: UpdateRelease) {
        _state.update { it.copy(phase = Phase.Downloading, progress = 0) }
        val result = repository.downloadApk(release) { percent ->
            _state.update { it.copy(progress = percent) }
        }
        result.onSuccess { file ->
            if (repository.isDownloadedApkNewer(file)) {
                _state.update { it.copy(phase = Phase.Ready, apkFile = file, progress = 100) }
                // Always notify: tapping opens the install modal, which asks
                // for the install permission first if it is still missing.
                notifyReady(context, release)
            } else {
                file.delete()
                _state.update { it.copy(phase = Phase.UpToDate, release = null, apkFile = null) }
            }
        }.onFailure { error ->
            prefs(context).edit().remove("github_release_etag").apply()
            _state.update { it.copy(phase = Phase.Error, error = error.message ?: "আপডেট ডাউনলোড ব্যর্থ হয়েছে — আবার চেষ্টা করুন।") }
        }
    }

    /** Dismisses the dialog until the user asks again (or a newer release arrives). */
    fun dismissPrompt(context: Context) {
        val tag = _state.value.release?.tag
        if (tag != null) prefs(context).edit().putString(DISMISSED_TAG_KEY, tag).apply()
        _state.update { if (it.phase == Phase.Downloading) it else it.copy(phase = Phase.Idle) }
    }

    fun dismissedTag(context: Context): String? = prefs(context).getString(DISMISSED_TAG_KEY, null)

    /** Re-opens the prompt (e.g. from Settings → Check for updates). */
    fun requestPrompt(context: Context) {
        prefs(context).edit().remove(DISMISSED_TAG_KEY).apply()
        val current = _state.value
        if (current.release != null && current.apkFile != null) {
            _state.update { it.copy(phase = Phase.Ready) }
        } else {
            checkForUpdates(context, force = true)
        }
    }

    /**
     * Starts the system package installer for the downloaded APK.
     * Returns false when the "install unknown apps" permission is still missing.
     */
    fun installNow(context: Context): Boolean {
        val apk = _state.value.apkFile ?: return false
        if (!apk.exists()) return false
        if (!isAutoInstallAllowed(context)) return false
        return try {
            val installer = context.packageManager.packageInstaller
            val params = android.content.pm.PackageInstaller.SessionParams(
                android.content.pm.PackageInstaller.SessionParams.MODE_FULL_INSTALL
            )
            val sessionId = installer.createSession(params)
            installer.openSession(sessionId).use { session ->
                apk.inputStream().use { input ->
                    session.openWrite("baenhi-update", 0, apk.length()).use { output ->
                        input.copyTo(output)
                        session.fsync(output)
                    }
                }
                val statusIntent = Intent(context, com.example.baenhi.receiver.UpdateAlarmReceiver::class.java)
                    .setAction("com.example.baenhi.ACTION_INSTALL_STATUS")
                val pending = PendingIntent.getBroadcast(
                    context, sessionId, statusIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                )
                session.commit(pending.intentSender)
            }
            _state.update { it.copy(phase = Phase.Installing) }
            true
        } catch (e: Exception) {
            _state.update { it.copy(phase = Phase.Error, error = e.message) }
            false
        }
    }

    /** Opens the per-app "Install unknown apps" settings screen. */
    fun openInstallPermissionSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
        } else {
            Intent(android.provider.Settings.ACTION_SETTINGS)
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openReleasePage(context: Context) {
        val url = _state.value.release?.let { "https://github.com/${UpdateConfig.OWNER}/${UpdateConfig.REPO}/releases/tag/${it.tag}" }
            ?: UpdateConfig.RELEASES_PAGE
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun isAutoInstallAllowed(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    /** Schedules a periodic background check (survives reboots via [UpdateAlarmReceiver]). */
    fun scheduleBackgroundChecks(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, UpdateAlarmReceiver::class.java).apply {
            action = UpdateAlarmReceiver.ACTION_CHECK_UPDATE
        }
        val pending = PendingIntent.getBroadcast(
            context,
            9001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val interval = TimeUnit.MINUTES.toMillis(CHECK_INTERVAL_MINUTES)
        try {
            alarmManager.setInexactRepeating(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + interval, interval, pending)
        } catch (_: SecurityException) {
            // Alarms unavailable on some OEM builds; the in-app check still covers it.
        }
    }

    private fun notifyReady(context: Context, release: UpdateRelease) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        createChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_update_dialog", true)
        }
        val pending = PendingIntent.getActivity(
            context,
            9002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_app_logo_vector)
            .setContentTitle("Baenhi ${release.versionLabel} ডাউনলোড হয়েছে")
            .setContentText("ইনস্টল করতে ট্যাপ করুন — নতুন আপডেট প্রস্তুত")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification) }
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(CHANNEL_ID, "অ্যাপ আপডেট", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "নতুন GitHub রিলিজ ডাউনলোড হলে জানানো হয়"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun apkFileFor(context: Context, release: UpdateRelease): File =
        File(File(context.filesDir, "updates"), "Baenhi-${release.versionName}.apk")

    private fun cacheRelease(context: Context, release: UpdateRelease) {
        prefs(context).edit().putString(CACHED_RELEASE_KEY, releaseToJson(release).toString()).apply()
    }

    private fun clearCachedRelease(context: Context) {
        prefs(context).edit().remove(CACHED_RELEASE_KEY).apply()
        File(context.filesDir, "updates").listFiles()?.forEach { it.delete() }
    }

    private fun releaseToJson(release: UpdateRelease): JSONObject = JSONObject().apply {
        put("tag", release.tag)
        put("name", release.name)
        put("notes", release.notes)
        put("publishedAt", release.publishedAt)
        put("downloadUrl", release.downloadUrl)
        put("downloadSize", release.downloadSize)
        put("fileName", release.fileName)
        put("versionName", release.versionName)
    }

    private fun releaseFromJson(json: JSONObject): UpdateRelease = UpdateRelease(
        tag = json.getString("tag"),
        name = json.optString("name"),
        notes = json.optString("notes"),
        publishedAt = json.optString("publishedAt"),
        downloadUrl = json.optString("downloadUrl"),
        downloadSize = json.optLong("downloadSize"),
        fileName = json.optString("fileName"),
        versionName = json.optString("versionName")
    )

    /** Human friendly release date, e.g. "12 Dec 2026". */
    fun formatReleaseDate(iso: String): String = runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        val date: Date = parser.parse(iso) ?: return@runCatching iso.substringBefore('T')
        SimpleDateFormat("d MMM yyyy", Locale.ENGLISH).format(date)
    }.getOrDefault(iso)

    /** Formats bytes as "15.2 MB". */
    fun formatSize(bytes: Long): String = if (bytes <= 0) "" else String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f))
}
