package com.example.baenhi.presentation.navigation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.baenhi.presentation.age.AgeCalculatorScreen
import com.example.baenhi.presentation.age.AgeCalculatorViewModel
import com.example.baenhi.presentation.calculator.CalculatorScreen
import com.example.baenhi.presentation.calculator.CalculatorViewModel
import com.example.baenhi.presentation.caltape.CaltapeScreen
import com.example.baenhi.presentation.caltape.CaltapeViewModel
import com.example.baenhi.presentation.calendar.BanglaCalendarScreen
import com.example.baenhi.presentation.calendar.CalendarViewModel
import com.example.baenhi.presentation.calendar.DateDetailScreen
import com.example.baenhi.presentation.calendar.EnglishCalendarScreen
import com.example.baenhi.presentation.prayer.PrayerTimesScreen
import com.example.baenhi.presentation.home.HomeScreen
import com.example.baenhi.presentation.home.HomeViewModel
import com.example.baenhi.presentation.misc.MiscScreen
import com.example.baenhi.presentation.settings.SettingsScreen
import com.example.baenhi.presentation.settings.SettingsViewModel
import com.example.baenhi.presentation.scriptures.SacredTextsScreen
import com.example.baenhi.presentation.scriptures.ScriptureType
import java.time.LocalDate

object NavRoutes {
    const val HOME = "home"
    const val BANGLA = "bangla"
    const val ENGLISH = "english"
    const val PRAYER = "prayer"
    const val MISC = "misc"
    const val SETTINGS = "settings?section={section}"
    const val DATE_DETAIL = "date_detail?date={date}"
    const val CALCULATOR = "calculator?scientific={scientific}"
    const val CALTAPE = "caltape"
    const val AGE_CALCULATOR = "age_calculator"
    const val SCRIPTURE = "scripture?type={type}"

    // Legacy route
    const val CALENDAR = "calendar?tab={tab}"

    fun calendarRoute(tab: Int = 0) = if (tab == 2) PRAYER else BANGLA
    fun calculatorRoute(scientific: Boolean = false) = "calculator?scientific=$scientific"
    fun settingsRoute(section: String = "") = "settings?section=$section"
    fun dateDetailRoute(date: LocalDate = LocalDate.now()) = "date_detail?date=$date"
    fun scriptureRoute(type: String = "QURAN") = "scripture?type=$type"
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    calendarViewModel: CalendarViewModel,
    calculatorViewModel: CalculatorViewModel,
    caltapeViewModel: CaltapeViewModel,
    ageCalculatorViewModel: AgeCalculatorViewModel,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentTabType = when {
        currentRoute == NavRoutes.HOME -> BottomTabType.HOME
        currentRoute == NavRoutes.BANGLA -> BottomTabType.BANGLA
        currentRoute == NavRoutes.PRAYER -> BottomTabType.PRAYER
        currentRoute == NavRoutes.ENGLISH -> BottomTabType.BANGLA
        currentRoute?.startsWith("calendar") == true -> BottomTabType.BANGLA
        currentRoute == NavRoutes.MISC ||
                currentRoute?.startsWith("calculator") == true ||
                currentRoute?.startsWith("scripture") == true ||
                currentRoute == NavRoutes.CALTAPE ||
                currentRoute == NavRoutes.AGE_CALCULATOR -> BottomTabType.MISC
        currentRoute?.startsWith("date_detail") == true -> BottomTabType.BANGLA
        currentRoute?.startsWith("settings") == true -> BottomTabType.SETTINGS
        else -> BottomTabType.HOME
    }

    var isHomeCardModalOpen by remember { mutableStateOf(false) }

    // Bottom bar MUST stay fixed and stable everywhere as requested by user (never disappear in tools/misc/calculators/settings)
    val showBottomBar = !(isHomeCardModalOpen && currentRoute == NavRoutes.HOME) && (currentRoute?.startsWith("date_detail") != true)

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(tween(200)),
                exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(140))
            ) {
                BanglaCalendarBottomBar(
                    currentTab = currentTabType,
                    onTabSelected = { selectedTab ->
                        // Standard Material 3 tab behaviour: each tab keeps its
                        // own back stack + scroll state instead of being thrown
                        // away on every switch (saveState/restoreState).
                        fun go(route: String, restore: Boolean = true) {
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = restore
                            }
                        }
                        when (selectedTab) {
                            BottomTabType.HOME -> {
                                homeViewModel.refreshToday()
                                if (currentRoute != NavRoutes.HOME) go(NavRoutes.HOME)
                            }
                            BottomTabType.BANGLA -> {
                                calendarViewModel.goToToday()
                                if (currentRoute != NavRoutes.BANGLA) go(NavRoutes.BANGLA)
                            }
                            BottomTabType.PRAYER ->
                                if (currentRoute != NavRoutes.PRAYER) go(NavRoutes.PRAYER)
                            BottomTabType.MISC ->
                                if (currentRoute != NavRoutes.MISC) go(NavRoutes.MISC)
                            BottomTabType.SETTINGS ->
                                // Always land on the settings root, not a restored section.
                                if (currentRoute?.startsWith("settings") != true) {
                                    go(NavRoutes.settingsRoute(""), restore = false)
                                }
                        }
                    }
            )
        }
    },
    modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.HOME,
            modifier = Modifier.padding(
                bottom = innerPadding.calculateBottomPadding()
            ),
            enterTransition = {
                fadeIn(tween(220)) + slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it / 14 } +
                    scaleIn(tween(220), initialScale = 0.985f)
            },
            exitTransition = { fadeOut(tween(160)) + slideOutHorizontally(tween(200)) { -it / 20 } },
            popEnterTransition = {
                fadeIn(tween(220)) + slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { -it / 14 } +
                    scaleIn(tween(220), initialScale = 0.985f)
            },
            popExitTransition = { fadeOut(tween(160)) + slideOutHorizontally(tween(200)) { it / 20 } }
        ) {
            // Home (এক নজরে)
            composable(NavRoutes.HOME) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onNavigateToCalendar = { tab ->
                        if (tab == 2) navController.navigate(NavRoutes.ENGLISH)
                        else navController.navigate(NavRoutes.BANGLA)
                    },
                    onNavigateToCalculator = { sci ->
                        navController.navigate(NavRoutes.calculatorRoute(sci))
                    },
                    onNavigateToCaltape = {
                        navController.navigate(NavRoutes.CALTAPE)
                    },
                    onNavigateToAgeCalculator = {
                        navController.navigate(NavRoutes.AGE_CALCULATOR)
                    },
                    onNavigateToSettings = { section ->
                        navController.navigate(NavRoutes.settingsRoute(section))
                    },
                    onNavigateToDateDetail = { date ->
                        navController.navigate(NavRoutes.dateDetailRoute(date))
                    },
                    onNavigateToPrayer = { navController.navigate(NavRoutes.PRAYER) },
                    onNavigateToMisc = {
                        navController.navigate(NavRoutes.MISC)
                    },
                    onModalStateChanged = { isOpen ->
                        isHomeCardModalOpen = isOpen
                    }
                )
            }

            // Dedicated Bangla Calendar (Image 2 - Unified Bangla, English, Hijri)
            composable(NavRoutes.BANGLA) {
                BanglaCalendarScreen(
                    viewModel = calendarViewModel,
                    onNavigateToDateDetail = { date ->
                        navController.navigate(NavRoutes.dateDetailRoute(date))
                    }
                )
            }

            // Prayer Times Screen (Live namajer time, Sehri, Iftar)
            composable(NavRoutes.PRAYER) {
                PrayerTimesScreen(
                    homeViewModel = homeViewModel,
                    onNavigateToDateDetail = { date ->
                        navController.navigate(NavRoutes.dateDetailRoute(date))
                    }
                )
            }

            // Dedicated English Calendar (Image 3 - Pure Gregorian Calendar)
            composable(NavRoutes.ENGLISH) {
                EnglishCalendarScreen(
                    viewModel = calendarViewModel,
                    onNavigateToDateDetail = { date ->
                        navController.navigate(NavRoutes.dateDetailRoute(date))
                    }
                )
            }

            // Fallback Calendar
            composable(
                route = NavRoutes.CALENDAR,
                arguments = listOf(
                    navArgument("tab") {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) { backStackEntry ->
                val tab = backStackEntry.arguments?.getInt("tab") ?: 0
                if (tab == 2) {
                    EnglishCalendarScreen(
                        viewModel = calendarViewModel,
                        onNavigateToDateDetail = { date ->
                            navController.navigate(NavRoutes.dateDetailRoute(date))
                        }
                    )
                } else {
                    BanglaCalendarScreen(
                        viewModel = calendarViewModel,
                        onNavigateToDateDetail = { date ->
                            navController.navigate(NavRoutes.dateDetailRoute(date))
                        }
                    )
                }
            }

            // Misc
            composable(NavRoutes.MISC) {
                MiscScreen(
                    onNavigateToHijriCalendar = {
                        navController.navigate(NavRoutes.BANGLA)
                    },
                    onNavigateToAgeCalculator = {
                        navController.navigate(NavRoutes.AGE_CALCULATOR)
                    },
                    onNavigateToCaltape = {
                        navController.navigate(NavRoutes.CALTAPE)
                    },
                    onNavigateToCalculator = {
                        navController.navigate(NavRoutes.calculatorRoute(true))
                    },
                    onNavigateToSettings = { section ->
                        navController.navigate(NavRoutes.settingsRoute(section))
                    },
                    onNavigateToScripture = { scriptureType ->
                        navController.navigate(NavRoutes.scriptureRoute(scriptureType.name))
                    }
                )
            }

            // Calculator
            composable(
                route = NavRoutes.CALCULATOR,
                arguments = listOf(
                    navArgument("scientific") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { backStackEntry ->
                val isSci = backStackEntry.arguments?.getBoolean("scientific") ?: false
                CalculatorScreen(
                    viewModel = calculatorViewModel,
                    initialScientific = isSci
                )
            }

            // Caltape
            composable(NavRoutes.CALTAPE) {
                CaltapeScreen(viewModel = caltapeViewModel)
            }

            // Age Calculator
            composable(NavRoutes.AGE_CALCULATOR) {
                AgeCalculatorScreen(viewModel = ageCalculatorViewModel)
            }

            // Settings
            composable(
                route = NavRoutes.SETTINGS,
                arguments = listOf(
                    navArgument("section") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
            ) { backStackEntry ->
                val section = backStackEntry.arguments?.getString("section")
                SettingsScreen(
                    viewModel = settingsViewModel,
                    initialSection = section
                )
            }

            // Date Detail
            composable(
                route = NavRoutes.DATE_DETAIL,
                arguments = listOf(
                    navArgument("date") {
                        type = NavType.StringType
                        defaultValue = LocalDate.now().toString()
                    }
                )
            ) { backStackEntry ->
                val dateStr = backStackEntry.arguments?.getString("date") ?: LocalDate.now().toString()
                val parsedDate = try {
                    LocalDate.parse(dateStr)
                } catch (e: Exception) {
                    LocalDate.now()
                }
                DateDetailScreen(
                    initialDate = parsedDate,
                    viewModel = calendarViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Sacred Texts / Scriptures Screen via Path
            composable(
                route = NavRoutes.SCRIPTURE,
                arguments = listOf(
                    navArgument("type") {
                        type = NavType.StringType
                        defaultValue = "QURAN"
                    }
                )
            ) { backStackEntry ->
                val typeStr = backStackEntry.arguments?.getString("type") ?: "QURAN"
                val scriptureType = try {
                    ScriptureType.valueOf(typeStr)
                } catch (e: Exception) {
                    ScriptureType.QURAN
                }
                SacredTextsScreen(
                    initialType = scriptureType,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
