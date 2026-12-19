package com.example.baenhi.data.update

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Configuration of the GitHub repository that publishes Baenhi releases.
 * Change [OWNER] / [REPO] here if the project moves.
 */
object UpdateConfig {
    const val OWNER = "masudibnbelat"
    const val REPO = "Baenhi"
    const val API_URL = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"
    const val RELEASES_PAGE = "https://github.com/$OWNER/$REPO/releases/latest"

    /** Releases whose title/tag mentions any of these are never offered to users. */
    private val PRERELEASE_MARKERS = listOf("alpha", "beta", "rc", "draft", "pre")

    fun isPrerelease(tag: String, name: String): Boolean {
        val haystack = "$tag $name".lowercase()
        return PRERELEASE_MARKERS.any { haystack.contains("-$it") || haystack.contains(" $it") }
    }
}

/**
 * Picks the right APK when a release carries several (per-ABI splits):
 * universal first, then the device's preferred ABI, then any APK.
 */
fun pickApkAsset(names: List<String>, deviceAbis: List<String>): String? {
    val apks = names.filter { it.endsWith(".apk", ignoreCase = true) }
    if (apks.isEmpty()) return null
    apks.firstOrNull { it.contains("universal", ignoreCase = true) }?.let { return it }
    for (abi in deviceAbis) {
        apks.firstOrNull { it.contains(abi, ignoreCase = true) }?.let { return it }
    }
    // No ABI in any name = single universal build.
    return apks.firstOrNull { name ->
        listOf("arm64", "armeabi", "x86").none { name.contains(it, ignoreCase = true) }
    } ?: apks.first()
}

/** One published release from the GitHub API. */
data class UpdateRelease(
    val tag: String,
    val name: String,
    val notes: String,
    val publishedAt: String,
    val downloadUrl: String,
    val downloadSize: Long,
    val fileName: String,
    val versionName: String
) {
    val versionLabel: String get() = if (versionName.isNotBlank()) versionName else tag.removePrefix("v")
}

/** Parses a semantic version such as "2.10.1" or "v2.3" into comparable parts. */
fun compareVersions(a: String, b: String): Int {
    fun parts(v: String) = v.trim().removePrefix("v").removePrefix("V")
        .substringBefore('-').substringBefore('+')
        .split('.').map { it.toIntOrNull() ?: 0 }
    val pa = parts(a)
    val pb = parts(b)
    for (i in 0 until maxOf(pa.size, pb.size, 3)) {
        val x = pa.getOrElse(i) { 0 }
        val y = pb.getOrElse(i) { 0 }
        if (x != y) return x.compareTo(y)
    }
    return 0
}

/**
 * Talks to the GitHub Releases API, downloads the APK asset and reports progress.
 * All network work happens on [Dispatchers.IO]; nothing here touches the UI.
 */
class UpdateRepository(private val context: Context) {

    private fun etagPrefs() =
        context.getSharedPreferences("baenhi_updates", Context.MODE_PRIVATE)

    private companion object {
        const val ETAG_KEY = "github_release_etag"
    }

    private fun installedVersionName(): String =
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0"
        } catch (_: PackageManager.NameNotFoundException) {
            "0"
        }

    private fun installedVersionCode(): Int =
        try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode.toInt() else @Suppress("DEPRECATION") info.versionCode
        } catch (_: Exception) {
            0
        }

    /**
     * Fetches the newest release and returns it only when it is newer than
     * the installed build.
     *
     * The releases page redirect is checked FIRST: it has no rate limit.
     * The GitHub API allows only 60 unauthenticated requests/hour per IP,
     * and checking every minute from a shared mobile-network IP exhausted
     * that limit, so checks silently failed with HTTP 403. The API is now
     * only a fallback for release notes/size when the redirect fails.
     */
    suspend fun checkForUpdate(forceFresh: Boolean = false): UpdateCheckResult = withContext(Dispatchers.IO) {
        fallbackCheck()?.let { return@withContext it }
        checkViaApi(forceFresh)
    }

    private fun checkViaApi(forceFresh: Boolean): UpdateCheckResult {
        val connection = (URL(UpdateConfig.API_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Baenhi-Android-Update")
            if (!forceFresh) etagPrefs().getString(ETAG_KEY, null)?.let { setRequestProperty("If-None-Match", it) }
        }
        try {
            val code = connection.responseCode
            if (code == 304) return UpdateCheckResult.Unchanged
            if (code == 404) return UpdateCheckResult.NoRelease
            if (code !in 200..299) return UpdateCheckResult.Error("GitHub থেকে আপডেটের তথ্য পাওয়া যায়নি (HTTP $code) — ইন্টারনেট সংযোগ দেখে আবার চেষ্টা করুন।")
            connection.getHeaderField("ETag")?.let {
                etagPrefs().edit().putString(ETAG_KEY, it).apply()
            }
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            if (json.optBoolean("draft", false)) return UpdateCheckResult.NoUpdate
            val tag = json.optString("tag_name", "")
            val name = json.optString("name", tag)
            if (UpdateConfig.isPrerelease(tag, name)) return UpdateCheckResult.NoUpdate

            val asset = json.optJSONArray("assets")?.let { assets ->
                val apks = (0 until assets.length())
                    .map { assets.getJSONObject(it) }
                    .filter { it.optString("name").endsWith(".apk", ignoreCase = true) }
                val picked = pickApkAsset(apks.map { it.optString("name") }, Build.SUPPORTED_ABIS.toList())
                apks.firstOrNull { it.optString("name") == picked }
            } ?: return UpdateCheckResult.NoRelease
            val downloadUrl = asset.optString("browser_download_url", "")
            if (downloadUrl.isBlank()) return UpdateCheckResult.NoRelease

            val release = UpdateRelease(
                    tag = tag,
                    name = name.ifBlank { tag },
                    notes = json.optString("body", ""),
                    publishedAt = json.optString("published_at", ""),
                    downloadUrl = downloadUrl,
                    downloadSize = asset.optLong("size", 0L),
                    fileName = asset.optString("name", "baenhi-update.apk"),
                    versionName = tag.removePrefix("v").removePrefix("V")
                )

            return if (compareVersions(release.versionName, installedVersionName()) <= 0) {
                UpdateCheckResult.NoUpdate
            } else {
                UpdateCheckResult.Available(release)
            }
        } catch (e: Exception) {
            return UpdateCheckResult.Error("আপডেট চেক করা যায়নি — ইন্টারনেট সংযোগ দেখে আবার চেষ্টা করুন। (${e.message ?: "Network error"})")
        } finally {
            connection.disconnect()
        }
    }

    /**
     * Primary check: github.com/releases/latest redirects to the
     * newest tag without using the API at all. The APK asset name follows
     * the release naming Baenhi-<tag>-universal.apk, and the downloaded
     * file is still verified as a newer APK before it is offered.
     */
    private fun fallbackCheck(): UpdateCheckResult? {
        return try {
            val connection = (URL(UpdateConfig.RELEASES_PAGE).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 15_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "Baenhi-Android-Update")
            }
            val location = connection.getHeaderField("Location") ?: return null
            connection.disconnect()
            val tag = location.substringAfterLast("/tag/").substringBefore("?").trim()
            if (tag.isBlank() || !tag.startsWith("v")) return null
            val version = tag.removePrefix("v")
            if (compareVersions(version, installedVersionName()) <= 0) {
                return UpdateCheckResult.NoUpdate
            }
            val fileName = "Baenhi-$tag-universal.apk"
            UpdateCheckResult.Available(
                UpdateRelease(
                    tag = tag,
                    name = "Baenhi $tag",
                    notes = "",
                    publishedAt = "",
                    downloadUrl = "https://github.com/${UpdateConfig.OWNER}/${UpdateConfig.REPO}/releases/download/$tag/$fileName",
                    downloadSize = 0L,
                    fileName = fileName,
                    versionName = version
                )
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Downloads the APK into app-private storage (no storage permission needed).
     * Returns the [File] on success. [onProgress] receives 0..100.
     */
    suspend fun downloadApk(
        release: UpdateRelease,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val targetDir = File(context.filesDir, "updates").apply { mkdirs() }
            // Download to a temp file first: clearing updates/ up front destroyed
            // the previously downloaded, installable APK if this download failed.
            val target = File(targetDir, "Baenhi-${release.versionName}.apk")
            val temp = File(targetDir, "Baenhi-${release.versionName}.apk.part")
            temp.delete()

            val connection = (URL(release.downloadUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 30_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Baenhi-Android-Update")
            }
            try {
                if (connection.responseCode !in 200..299) {
                    return@withContext Result.failure(IllegalStateException("আপডেট ডাউনলোড ব্যর্থ হয়েছে (HTTP ${connection.responseCode}) — আবার চেষ্টা করুন।"))
                }
                val total = release.downloadSize.takeIf { it > 0 } ?: connection.contentLengthLong
                var copied = 0L
                var lastPercent = -1
                connection.inputStream.use { input ->
                    FileOutputStream(temp).use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            copied += read
                            if (total > 0) {
                                val percent = ((copied * 100) / total).toInt().coerceIn(0, 100)
                                if (percent != lastPercent) {
                                    lastPercent = percent
                                    onProgress(percent)
                                }
                            }
                        }
                    }
                }
                // A dropped connection ends the read loop early; a truncated file
                // must never count as a successful download.
                if (total > 0 && copied != total) {
                    temp.delete()
                    return@withContext Result.failure(
                        IllegalStateException("ডাউনলোড অসম্পূর্ণ হয়েছে ($copied / $total bytes) — ইন্টারনেট সংযোগ দেখে আবার চেষ্টা করুন।")
                    )
                }
                downloadedApkError(temp)?.let { reason ->
                    temp.delete()
                    return@withContext Result.failure(IllegalStateException(reason))
                }
                // Verified: only now replace the old APK and clean up stale files.
                targetDir.listFiles()?.forEach { if (it != temp) it.delete() }
                if (!temp.renameTo(target)) {
                    temp.copyTo(target, overwrite = true)
                    temp.delete()
                }
                onProgress(100)
                Result.success(target)
            } finally {
                connection.disconnect()
            }
        } catch (e: Exception) {
            runCatching { File(File(context.filesDir, "updates"), "Baenhi-${release.versionName}.apk.part").delete() }
            Result.failure(e)
        }
    }

    /** True when the downloaded file really is a newer APK than what is installed. */
    fun isDownloadedApkNewer(file: File): Boolean = downloadedApkError(file) == null

    /**
     * Why [file] cannot be offered as an update, or null when it can.
     *
     * A release counts as newer when EITHER its versionCode or its
     * versionName is higher than the installed build. Requiring a higher
     * versionCode alone broke auto-update completely: the release script
     * bumped only versionName (2.7.3 → 2.7.5 → 2.7.7) while versionCode
     * stayed 18, so every downloaded APK was rejected as "not a valid
     * newer APK" even though it was a genuine newer release. Android
     * happily installs an APK with the same versionCode over the old one
     * (same signature), so equal code + higher name is a valid update.
     * A LOWER versionCode is still rejected: Android refuses downgrades.
     */
    fun downloadedApkError(file: File): String? {
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageArchiveInfo(
                file.absolutePath,
                PackageManager.PackageInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageArchiveInfo(file.absolutePath, 0)
        } ?: return "ডাউনলোড করা ফাইলটি বৈধ APK নয় — ফাইলটি নষ্ট বা অসম্পূর্ণ হতে পারে, আবার চেষ্টা করুন।"

        if (packageInfo.packageName != context.packageName) {
            return "ডাউনলোড করা APK-টি Baenhi-র নয় (${packageInfo.packageName}) — ইনস্টল করা যাবে না।"
        }
        if (!signaturesMatch(file)) {
            return "ডাউনলোড করা APK-র signature ইনস্টল করা অ্যাপের সাথে মেলে না — এই ফাইল দিয়ে আপডেট করা যাবে না।"
        }

        val apkVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode.toInt()
        } else {
            @Suppress("DEPRECATION") packageInfo.versionCode
        }
        val apkVersionName = packageInfo.versionName ?: "0"
        val currentCode = installedVersionCode()
        val currentName = installedVersionName()

        if (apkVersionCode < currentCode) {
            return "ডাউনলোড করা সংস্করণটি পুরনো (v$apkVersionName) — ইনস্টল করা v$currentName-এর উপর বসানো যাবে না।"
        }
        val newer = apkVersionCode > currentCode ||
            compareVersions(apkVersionName, currentName) > 0
        if (!newer) {
            return "নতুন আপডেট নেই — ডাউনলোড করা সংস্করণ (v$apkVersionName) ইনস্টল করা সংস্করণের (v$currentName) চেয়ে নতুন নয়।"
        }
        return null
    }

    /**
     * True when the APK on disk is signed with the same key as the installed
     * app (Android rejects the install otherwise). Unknown/unreadable
     * signatures count as a match so a parsing quirk never blocks a genuine
     * update — the system installer remains the final authority.
     */
    private fun signaturesMatch(file: File): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return true
        return try {
            val flags = PackageManager.GET_SIGNING_CERTIFICATES
            val archive = context.packageManager.getPackageArchiveInfo(file.absolutePath, flags)
            val installed = context.packageManager.getPackageInfo(context.packageName, flags)
            val archiveCerts = archive?.signingInfo?.apkContentsSigners
                ?.map { it.toByteArray().contentHashCode() }?.toSet()
            val installedCerts = installed.signingInfo?.apkContentsSigners
                ?.map { it.toByteArray().contentHashCode() }?.toSet()
            if (archiveCerts.isNullOrEmpty() || installedCerts.isNullOrEmpty()) true
            else archiveCerts == installedCerts
        } catch (_: Exception) {
            true
        }
    }

    fun installedVersion(): String = installedVersionName()
}

sealed class UpdateCheckResult {
    data class Available(val release: UpdateRelease) : UpdateCheckResult()
    data object NoUpdate : UpdateCheckResult()
    data object NoRelease : UpdateCheckResult()
    /** ETag match: latest release unchanged since the last full check. */
    data object Unchanged : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}
