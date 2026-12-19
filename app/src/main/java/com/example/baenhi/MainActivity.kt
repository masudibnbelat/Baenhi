package com.example.baenhi

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.os.Bundle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue as getStateValue
import com.example.baenhi.data.datastore.LocalUserSettings
import com.example.baenhi.data.datastore.UserSettings
import com.example.baenhi.data.repository.AppRepository
import com.example.baenhi.presentation.AppViewModelFactory
import com.example.baenhi.presentation.age.AgeCalculatorViewModel
import com.example.baenhi.presentation.calendar.CalendarViewModel
import com.example.baenhi.presentation.home.HomeViewModel
import com.example.baenhi.presentation.navigation.AppNavigation
import com.example.baenhi.presentation.navigation.NavRoutes
import com.example.baenhi.presentation.settings.SettingsViewModel
import com.example.baenhi.presentation.update.UpdateInstallDialog
import com.example.baenhi.presentation.update.UpdateViewModel
import com.example.baenhi.ui.theme.BaenhiTheme
import com.example.baenhi.widget.CalendarAppWidgetProvider
import java.time.LocalDate

private val LIGHT_SCRIM = android.graphics.Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val DARK_SCRIM = android.graphics.Color.argb(0x80, 0x1b, 0x1b, 0x1b)

class MainActivity : ComponentActivity() {

    private var pendingDateDetail by mutableStateOf<String?>(null)
    private var pendingPrayer by mutableStateOf(false)
    private var pendingOpenUpdateDialog by mutableStateOf(false)
    private var dialogOpenedTag by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Transparent system bars; icon colours are set per-frame from the app theme below
        // (the no-argument overload guesses from the *system* theme, which is why the status
        // bar icons disappeared and the navigation bar turned white in dark mode).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { true },
            navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { true }
        )

        if (savedInstanceState == null) handleWidgetIntent(intent)

        val repository = AppRepository(applicationContext)
        val factory = AppViewModelFactory(application, repository)
        val provider = ViewModelProvider(this, factory)

        val homeViewModel = provider[HomeViewModel::class.java]
        val calendarViewModel = provider[CalendarViewModel::class.java]
        val ageCalculatorViewModel = provider[AgeCalculatorViewModel::class.java]
        val settingsViewModel = provider[SettingsViewModel::class.java]
        val updateViewModel = provider[UpdateViewModel::class.java]

        // Update system: schedule periodic GitHub release checks and check now.
        updateViewModel.onAppOpened()
        // While the app is open, re-check every minute so a fresh GitHub
        // release is noticed (and auto-downloaded) almost immediately.
        // ETag conditional requests keep this inside GitHub's rate limit.
        lifecycleScope.launch {
            while (true) {
                kotlinx.coroutines.delay(60_000)
                if (com.example.baenhi.data.update.UpdateManager.isAutoUpdateEnabled(applicationContext)) {
                    val phase = com.example.baenhi.data.update.UpdateManager.state.value.phase
                    if (phase != com.example.baenhi.data.update.UpdateManager.Phase.Downloading &&
                        phase != com.example.baenhi.data.update.UpdateManager.Phase.Ready
                    ) {
                        com.example.baenhi.data.update.UpdateManager.checkForUpdates(applicationContext, force = true)
                    }
                }
            }
        }

        // Holiday alerts: schedule the daily 7:30 check here too — before, it was
        // only scheduled on BOOT_COMPLETED, so a fresh install never got alerts
        // until the phone rebooted.
        com.example.baenhi.notification.HolidayNotificationManager.scheduleDailyHolidayCheck(applicationContext)
        // Event/task reminders: re-arm every future alarm on app open
        // (covers reboot, app update and exact-alarm permission changes).
        lifecycleScope.launch(Dispatchers.IO) {
            com.example.baenhi.notification.EventReminderScheduler.rescheduleAll(applicationContext)
            com.example.baenhi.notification.PrayerNotificationScheduler.scheduleNext(applicationContext)
        }
        requestNotificationPermissionOnce()
        if (intent?.getBooleanExtra("open_update_dialog", false) == true) {
            pendingOpenUpdateDialog = true
        }

        lifecycleScope.launch(Dispatchers.IO) {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.userSettings.map { Triple(it.widgetShowSeconds, it.district, it.hijriAdjustment) }
                    .distinctUntilChanged().collect {
                        CalendarAppWidgetProvider.updateAllWidgets(applicationContext)
                        com.example.baenhi.widget.MinimalTransparentWidgetProvider.updateAllWidgets(applicationContext)
                        com.example.baenhi.widget.NextPrayerWidgetProvider.updateAllWidgets(applicationContext)
                    }
            }
        }
        setContent {
            val userSettings by repository.userSettings.collectAsStateWithLifecycle(initialValue = UserSettings())
            SideEffect { com.example.baenhi.data.datastore.OfflineState.enabled = userSettings.offlineMode }

            CompositionLocalProvider(LocalUserSettings provides userSettings) {
                // Keep the system bars legible against whatever theme is active right now.
                val appIsDark = com.example.baenhi.ui.theme.resolveAppColors(userSettings.themeMode, isSystemInDarkTheme(), userSettings.themeAccent).isDark
                // Keep the launcher icon the selected theme colour (no-op
                // when it already is, e.g. after a backup restore).
                val iconContext = LocalContext.current
                LaunchedEffect(userSettings.themeAccent, userSettings.logoVariant) {
                    com.example.baenhi.ui.theme.applyLauncherIcon(
                        iconContext, userSettings.themeAccent, userSettings.logoVariant
                    )
                }
                val view = LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        val window = (view.context as? Activity)?.window ?: return@SideEffect
                        WindowCompat.getInsetsController(window, view).apply {
                            isAppearanceLightStatusBars = !appIsDark
                            isAppearanceLightNavigationBars = !appIsDark
                        }
                        @Suppress("DEPRECATION")
                        window.navigationBarColor = Color.Transparent.toArgb()
                    }
                }
                BaenhiTheme(
                    themeMode = userSettings.themeMode,
                    themeAccent = userSettings.themeAccent,
                    fontChoice = userSettings.appFont
                ) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        val navController = rememberNavController()

                        LaunchedEffect(pendingPrayer) {
                            if (pendingPrayer) {
                                navController.navigate(NavRoutes.PRAYER) {
                                    launchSingleTop = true
                                }
                                pendingPrayer = false
                            }
                        }

                        LaunchedEffect(pendingDateDetail) {
                            pendingDateDetail?.let { dateStr ->
                                try {
                                    val parsed = LocalDate.parse(dateStr)
                                    navController.navigate(NavRoutes.dateDetailRoute(parsed)) {
                                        launchSingleTop = true
                                    }
                                } catch (_: Exception) {
                                    navController.navigate(NavRoutes.dateDetailRoute(LocalDate.now())) {
                                        launchSingleTop = true
                                    }
                                }
                                pendingDateDetail = null
                            }
                        }

                        // Update install modal (shared AppDialog shell).
                        val updateState by updateViewModel.state.collectAsStateWithLifecycle()
                        val updateContext = LocalContext.current
                        val dismissedTag = remember(updateState.release?.tag) {
                            com.example.baenhi.data.update.UpdateManager.dismissedTag(updateContext)
                        }
                        // Download happens silently (progress in Settings);
                        // only a small install modal once ready (2026-12-19).
                        val showUpdateDialog = updateState.release != null &&
                            updateState.phase == com.example.baenhi.data.update.UpdateManager.Phase.Ready &&
                            updateState.release!!.tag != dismissedTag &&
                            (pendingOpenUpdateDialog || dialogOpenedTag != updateState.release!!.tag)

                        // NOTE: do not mark dialogOpenedTag here. Doing so made
                        // showUpdateDialog false on the next recomposition, so the
                        // install dialog flashed and vanished before it could be read.
                        LaunchedEffect(showUpdateDialog) {
                            if (showUpdateDialog) pendingOpenUpdateDialog = false
                        }

                        if (showUpdateDialog) {
                            UpdateInstallDialog(
                                state = updateState,
                                onDismiss = {
                                    dialogOpenedTag = updateState.release?.tag
                                    pendingOpenUpdateDialog = false
                                    updateViewModel.dismiss()
                                },
                                onInstall = { updateViewModel.install() },
                                onOpenPermissionSettings = { updateViewModel.openUpdateSettings() },
                                onOpenReleasePage = { updateViewModel.openReleasePage() },
                                onRetry = { updateViewModel.retry() }
                            )
                        }

                        AppNavigation(
                            navController = navController,
                            homeViewModel = homeViewModel,
                            calendarViewModel = calendarViewModel,
                            ageCalculatorViewModel = ageCalculatorViewModel,
                            settingsViewModel = settingsViewModel
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWidgetIntent(intent)
        if (intent.getBooleanExtra("open_update_dialog", false)) {
            pendingOpenUpdateDialog = true
        }
    }

    /**
     * Android 13+ needs POST_NOTIFICATIONS granted at runtime; nothing asked for
     * it before, so holiday and update notifications silently never appeared.
     * Ask once, never nag again after a refusal.
     */
    private fun requestNotificationPermissionOnce() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        ) return
        val prefs = getSharedPreferences("baenhi_permissions", MODE_PRIVATE)
        if (prefs.getBoolean("notification_asked", false)) return
        prefs.edit().putBoolean("notification_asked", true).apply()
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
            .launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun handleWidgetIntent(intent: Intent?) {
        when (intent?.getStringExtra("navigate_to")) {
            "date_detail" ->
                pendingDateDetail = intent.getStringExtra("date") ?: LocalDate.now().toString()
            // Next-prayer widget tap: before, this extra was ignored and the
            // widget just opened Home instead of the prayer screen.
            "prayer" -> pendingPrayer = true
        }
    }
}
