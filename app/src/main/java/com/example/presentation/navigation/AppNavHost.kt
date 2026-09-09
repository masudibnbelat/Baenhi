package com.example.presentation.navigation

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.presentation.age.AgeCalculatorScreen
import com.example.presentation.age.AgeCalculatorViewModel
import com.example.presentation.calculator.CalculatorScreen
import com.example.presentation.calculator.CalculatorViewModel
import com.example.presentation.caltape.CaltapeScreen
import com.example.presentation.caltape.CaltapeViewModel
import com.example.presentation.calendar.BanglaCalendarScreen
import com.example.presentation.calendar.CalendarViewModel
import com.example.presentation.calendar.DateDetailScreen
import com.example.presentation.calendar.EnglishCalendarScreen
import com.example.presentation.prayer.PrayerTimesScreen
import com.example.presentation.home.HomeScreen
import com.example.presentation.home.HomeViewModel
import com.example.presentation.misc.MiscScreen
import com.example.presentation.settings.SettingsScreen
import com.example.presentation.settings.SettingsViewModel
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

    // Legacy route
    const val CALENDAR = "calendar?tab={tab}"

    fun calendarRoute(tab: Int = 0) = if (tab == 2) PRAYER else BANGLA
    fun calculatorRoute(scientific: Boolean = false) = "calculator?scientific=$scientific"
    fun settingsRoute(section: String = "") = "settings?section=$section"
    fun dateDetailRoute(date: LocalDate = LocalDate.now()) = "date_detail?date=$date"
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
        currentRoute == NavRoutes.PRAYER || currentRoute == NavRoutes.ENGLISH -> BottomTabType.PRAYER
        currentRoute?.startsWith("calendar") == true -> BottomTabType.BANGLA
        currentRoute == NavRoutes.MISC ||
                currentRoute?.startsWith("calculator") == true ||
                currentRoute == NavRoutes.CALTAPE ||
                currentRoute == NavRoutes.AGE_CALCULATOR -> BottomTabType.MISC
        currentRoute?.startsWith("settings") == true -> BottomTabType.SETTINGS
        else -> BottomTabType.HOME
    }

    Scaffold(
        bottomBar = {
            BanglaCalendarBottomBar(
                currentTab = currentTabType,
                onTabSelected = { selectedTab ->
                    when (selectedTab) {
                        BottomTabType.HOME -> {
                            homeViewModel.refreshToday()
                            if (currentRoute != NavRoutes.HOME) {
                                navController.navigate(NavRoutes.HOME) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = false
                                    }
                                    launchSingleTop = true
                                }
                            }
                        }
                        BottomTabType.BANGLA -> {
                            calendarViewModel.goToToday()
                            if (currentRoute != NavRoutes.BANGLA) {
                                navController.navigate(NavRoutes.BANGLA) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = false
                                    }
                                    launchSingleTop = true
                                }
                            }
                        }
                        BottomTabType.PRAYER -> {
                            if (currentRoute != NavRoutes.PRAYER) {
                                navController.navigate(NavRoutes.PRAYER) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = false
                                    }
                                    launchSingleTop = true
                                }
                            }
                        }
                        BottomTabType.MISC -> {
                            if (currentRoute != NavRoutes.MISC) {
                                navController.navigate(NavRoutes.MISC) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = false
                                    }
                                    launchSingleTop = true
                                }
                            }
                        }
                        BottomTabType.SETTINGS -> {
                            val targetSettings = NavRoutes.settingsRoute("")
                            if (currentRoute?.startsWith("settings") != true) {
                                navController.navigate(targetSettings) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = false
                                    }
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.HOME,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(animationSpec = tween(120)) + scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            },
            exitTransition = {
                fadeOut(animationSpec = tween(90)) + scaleOut(
                    targetScale = 0.96f,
                    animationSpec = tween(90)
                )
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(120)) + scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            },
            popExitTransition = {
                fadeOut(animationSpec = tween(90)) + scaleOut(
                    targetScale = 0.96f,
                    animationSpec = tween(90)
                )
            }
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
                    onNavigateToMisc = {
                        navController.navigate(NavRoutes.MISC)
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
        }
    }
}
