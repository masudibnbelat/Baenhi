package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.CompositionLocalProvider
import com.example.data.datastore.LocalUserSettings
import com.example.data.datastore.UserSettings
import com.example.data.repository.AppRepository
import com.example.presentation.AppViewModelFactory
import com.example.presentation.age.AgeCalculatorViewModel
import com.example.presentation.calculator.CalculatorViewModel
import com.example.presentation.caltape.CaltapeViewModel
import com.example.presentation.calendar.CalendarViewModel
import com.example.presentation.home.HomeViewModel
import com.example.presentation.navigation.AppNavigation
import com.example.presentation.navigation.NavRoutes
import com.example.presentation.settings.SettingsViewModel
import com.example.ui.theme.BDUtilityTheme
import com.example.widget.CalendarAppWidgetProvider
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    private var pendingDateDetail by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        CalendarAppWidgetProvider.updateAllWidgets(this)
        handleWidgetIntent(intent)

        val repository = AppRepository(applicationContext)
        val factory = AppViewModelFactory(application, repository)
        val provider = ViewModelProvider(this, factory)

        val homeViewModel = provider[HomeViewModel::class.java]
        val calendarViewModel = provider[CalendarViewModel::class.java]
        val calculatorViewModel = provider[CalculatorViewModel::class.java]
        val caltapeViewModel = provider[CaltapeViewModel::class.java]
        val ageCalculatorViewModel = provider[AgeCalculatorViewModel::class.java]
        val settingsViewModel = provider[SettingsViewModel::class.java]

        setContent {
            val userSettings by repository.userSettings.collectAsStateWithLifecycle(initialValue = UserSettings())

            CompositionLocalProvider(LocalUserSettings provides userSettings) {
                BDUtilityTheme(
                    themeMode = userSettings.themeMode,
                    fontChoice = userSettings.appFont
                ) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        val navController = rememberNavController()

                        LaunchedEffect(pendingDateDetail) {
                            pendingDateDetail?.let { dateStr ->
                                try {
                                    val parsed = LocalDate.parse(dateStr)
                                    navController.navigate(NavRoutes.dateDetailRoute(parsed))
                                } catch (_: Exception) {
                                    navController.navigate(NavRoutes.dateDetailRoute(LocalDate.now()))
                                }
                                pendingDateDetail = null
                            }
                        }

                        AppNavigation(
                            navController = navController,
                            homeViewModel = homeViewModel,
                            calendarViewModel = calendarViewModel,
                            calculatorViewModel = calculatorViewModel,
                            caltapeViewModel = caltapeViewModel,
                            ageCalculatorViewModel = ageCalculatorViewModel,
                            settingsViewModel = settingsViewModel
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        CalendarAppWidgetProvider.updateAllWidgets(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWidgetIntent(intent)
    }

    private fun handleWidgetIntent(intent: Intent?) {
        if (intent?.getStringExtra("navigate_to") == "date_detail") {
            pendingDateDetail = intent.getStringExtra("date") ?: LocalDate.now().toString()
        }
    }
}
