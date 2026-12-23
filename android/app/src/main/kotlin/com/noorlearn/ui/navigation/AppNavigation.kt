package com.noorlearn.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.noorlearn.audio.SurahPlaybackController
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.DividerLight
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.OrangeAccent
import com.noorlearn.ui.theme.PrimaryTextAccent
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.noorlearn.ui.components.AppTourController
import com.noorlearn.ui.components.AppTourOverlay
import com.noorlearn.ui.components.AppUpdateHost
import com.noorlearn.ui.components.LocalAppTourController
import com.noorlearn.ui.components.TourTargetId
import com.noorlearn.ui.components.tourTarget
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalOnChangeLanguage
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.localization.stringsFor
import com.noorlearn.ui.screens.*
import com.noorlearn.ui.theme.BeigeBackground
import com.noorlearn.ui.theme.PrimaryGreen
import com.noorlearn.ui.theme.GrayText

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("dashboard", "Home", Icons.Filled.Home)
    object Quran : Screen("surah_list", "Qur'an", Icons.AutoMirrored.Filled.MenuBook)
    object Journey : Screen("daily_journey", "Journey", Icons.Filled.Explore)
    object Tools : Screen("tools", "Duas+", Icons.Filled.Mosque)
    object Profile : Screen("profile", "Profile", Icons.Filled.Person)
}

val items = listOf(
    Screen.Home,
    Screen.Quran,
    Screen.Journey,
    Screen.Tools,
    Screen.Profile
)

// Routes that should show the bottom bar
private val bottomBarRoutes = items.map { it.route }.toSet()

/**
 * Navigates safely to a top-level bottom navigation tab without relying on NavGraph.findStartDestination(),
 * which may refer to a popped `"auth"` route when signed-out users start at auth and later transition to Dashboard.
 */
internal fun NavController.navigateToBottomTab(route: String) {
    val targetBase = route.substringBefore("?")
    val currentBase = currentDestination?.route?.substringBefore("?")
    if (currentBase == targetBase && route == targetBase) {
        return
    }
    val hasDashboardInStack = runCatching { getBackStackEntry(Screen.Home.route) }.isSuccess
    navigate(route) {
        if (hasDashboardInStack) {
            popUpTo(Screen.Home.route) {
                saveState = targetBase != Screen.Home.route
            }
        } else {
            popUpTo(0) { inclusive = true }
        }
        launchSingleTop = true
        // Skip restoreState when returning directly to Home or opening an explicit tab query (e.g. tools?tab=2)
        restoreState = targetBase != Screen.Home.route && route == targetBase
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel(),
    pendingNotificationRoute: String? = null,
    onNotificationRouteConsumed: () -> Unit = {}
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val user by authViewModel.user.collectAsState()
    val authLoading by authViewModel.isLoading.collectAsState()
    val hasCompletedOnboarding by authViewModel.hasCompletedOnboarding.collectAsState()
    val appLanguage by authViewModel.appLanguage.collectAsState()
    val strings = remember(appLanguage) { stringsFor(appLanguage) }
    val appTourController = remember { AppTourController() }
    val context = LocalContext.current
    val playbackState by SurahPlaybackController.state.collectAsState()

    LaunchedEffect(Unit) {
        SurahPlaybackController.connect(context)
    }

    LaunchedEffect(pendingNotificationRoute, hasCompletedOnboarding, authLoading) {
        val route = pendingNotificationRoute ?: return@LaunchedEffect
        if (hasCompletedOnboarding == null || (user == null && authLoading)) return@LaunchedEffect
        val isBottomTab = bottomBarRoutes.contains(route.substringBefore("?"))
        if (isBottomTab) {
            navController.navigateToBottomTab(route)
        } else {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
        onNotificationRouteConsumed()
    }

    LaunchedEffect(currentRoute) {
        if (currentRoute != Screen.Home.route && appTourController.isTourVisible) {
            appTourController.dismissTour()
        }
    }

    val isBottomBarRoute = currentRoute != null && (
        currentRoute == "dashboard" ||
        currentRoute == "surah_list" ||
        currentRoute == "daily_journey" ||
        currentRoute.startsWith("tools") ||
        currentRoute == "profile"
    )

    CompositionLocalProvider(
        LocalAppTourController provides appTourController,
        LocalAppLanguage provides appLanguage,
        LocalStrings provides strings,
        LocalOnChangeLanguage provides { lang -> authViewModel.setAppLanguage(lang) }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = BeigeBackground,
                bottomBar = {
                    // Only show bottom bar on main tabs
                    if (isBottomBarRoute) {
                        Column {
                            if (playbackState.hasActiveTrack) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .clickable {
                                            navController.navigate(playbackState.targetRoute) {
                                                launchSingleTop = true
                                            }
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = CardWhite,
                                    border = BorderStroke(1.dp, DividerLight),
                                    shadowElevation = 4.dp
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .background(LightGreen, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                    contentDescription = null,
                                                    tint = PrimaryTextAccent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = playbackState.surahName.ifBlank { tr("Qur'an Recitation") },
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DarkText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = playbackState.reciterName.ifBlank { tr("Playing in background") },
                                                    fontSize = 11.sp,
                                                    color = GrayText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(
                                                onClick = { SurahPlaybackController.togglePlayPause() },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                                    contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                                    tint = PrimaryTextAccent
                                                )
                                            }
                                            IconButton(
                                                onClick = { SurahPlaybackController.stopAndClear() },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = "Stop",
                                                    tint = GrayText,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        LinearProgressIndicator(
                                            progress = { playbackState.progress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(2.5.dp),
                                            color = OrangeAccent,
                                            trackColor = Color.Transparent
                                        )
                                    }
                                }
                            }
                            NavigationBar(
                                containerColor = BeigeBackground,
                                contentColor = PrimaryGreen
                            ) {
                                val currentDestination = navBackStackEntry?.destination
                                items.forEach { screen ->
                                    val itemTourModifier = when (screen) {
                                        Screen.Quran -> Modifier.tourTarget(TourTargetId.NAV_QURAN)
                                        Screen.Tools -> Modifier.tourTarget(TourTargetId.NAV_TOOLS)
                                        Screen.Profile -> Modifier.tourTarget(TourTargetId.NAV_PROFILE)
                                        else -> Modifier
                                    }
                                    val navTitle = when (screen) {
                                        Screen.Home -> strings.navHome
                                        Screen.Quran -> strings.navQuran
                                        Screen.Journey -> strings.navJourney
                                        Screen.Tools -> strings.navDuas
                                        Screen.Profile -> strings.navProfile
                                    }
                                    NavigationBarItem(
                                        modifier = itemTourModifier,
                                        icon = { Icon(screen.icon, contentDescription = navTitle) },
                                        label = { Text(navTitle) },
                                        selected = currentDestination?.hierarchy?.any {
                                            val baseRoute = it.route?.substringBefore("?") ?: ""
                                            val screenBaseRoute = screen.route.substringBefore("?")
                                            baseRoute == screenBaseRoute
                                        } == true,
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = PrimaryGreen,
                                            selectedTextColor = PrimaryGreen,
                                            indicatorColor = PrimaryGreen.copy(alpha = 0.2f),
                                            unselectedIconColor = GrayText,
                                            unselectedTextColor = GrayText
                                        ),
                                        onClick = {
                                            navController.navigateToBottomTab(screen.route)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->

                // Show loading indicator until session & onboarding preferences finish loading
                if (hasCompletedOnboarding == null || (user == null && authLoading)) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryGreen)
                    }
                    return@Scaffold
                }

                val initialStartDestination = remember {
                    if (user != null || hasCompletedOnboarding == true) Screen.Home.route else "onboarding"
                }

                NavHost(
                    navController = navController,
                    startDestination = initialStartDestination,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable("auth") {
                        AuthScreen(navController = navController)
                    }
                    composable("onboarding") {
                        OnboardingScreen(navController = navController)
                    }
                    composable(Screen.Home.route) {
                        DashboardScreen(navController = navController)
                    }
                    composable(Screen.Quran.route) {
                        SurahListScreen(navController = navController)
                    }
                    composable(Screen.Journey.route) {
                        DailyJourneyScreen(navController = navController)
                    }
                    composable("chatbot") {
                        ChatbotScreen(navController = navController)
                    }
                    composable(
                        route = "tools?tab={tab}",
                        arguments = listOf(
                            navArgument("tab") {
                                type = NavType.IntType
                                defaultValue = 0
                            }
                        )
                    ) { backStackEntry ->
                        val tab = backStackEntry.arguments?.getInt("tab") ?: 0
                        ToolsScreen(navController = navController, initialTab = tab)
                    }
                    composable(Screen.Profile.route) {
                        ProfileScreen(navController = navController)
                    }
                    composable("hadith_hub") {
                        HadithHubScreen(navController = navController)
                    }
                    composable("prophet_stories") {
                        ProphetStoriesScreen(navController = navController)
                    }
                    composable(
                        route = "ayah_reader/{surahId}/{surahName}?ayah={ayah}",
                        arguments = listOf(
                            navArgument("surahId") { type = NavType.IntType },
                            navArgument("surahName") { type = NavType.StringType },
                            navArgument("ayah") {
                                type = NavType.IntType
                                defaultValue = 1
                            }
                        )
                    ) { backStackEntry ->
                        val surahId = backStackEntry.arguments?.getInt("surahId") ?: 1
                        val surahName = backStackEntry.arguments?.getString("surahName") ?: ""
                        val initialAyah = backStackEntry.arguments?.getInt("ayah") ?: 1
                        AyahReaderScreen(
                            navController = navController,
                            surahId = surahId,
                            surahName = surahName,
                            initialAyahNumber = initialAyah
                        )
                    }
                    composable(
                        route = "juz_reader/{juzNumber}",
                        arguments = listOf(
                            navArgument("juzNumber") { type = NavType.IntType }
                        )
                    ) { backStackEntry ->
                        val juzNum = backStackEntry.arguments?.getInt("juzNumber") ?: 1
                        AyahReaderScreen(
                            navController = navController,
                            juzNumber = juzNum
                        )
                    }
                    composable(
                        route = "qaida?chapter={chapter}",
                        arguments = listOf(
                            navArgument("chapter") {
                                type = NavType.IntType
                                defaultValue = -1
                            }
                        )
                    ) { backStackEntry ->
                        val chapterArg = backStackEntry.arguments?.getInt("chapter") ?: -1
                        QaidaScreen(
                            navController = navController,
                            initialChapterNumber = chapterArg.takeIf { it in 1..17 }
                        )
                    }
                    composable("bookmarks") {
                        BookmarksScreen(navController = navController)
                    }
                    composable("reflection_journal") {
                        ReflectionJournalScreen(navController = navController)
                    }
                    composable("vocabulary_builder") {
                        VocabularyBuilderScreen(navController = navController)
                    }
                    composable("recitation_history") {
                        RecitationHistoryScreen(navController = navController)
                    }
                    composable("achievements") {
                        AchievementsScreen(navController = navController)
                    }
                    composable(
                        route = "heart_sanctuary/{stateId}",
                        arguments = listOf(
                            navArgument("stateId") {
                                type = NavType.StringType
                                defaultValue = "STRESSED"
                            }
                        )
                    ) { backStackEntry ->
                        val stateId = backStackEntry.arguments?.getString("stateId") ?: "STRESSED"
                        HeartSanctuaryScreen(navController = navController, initialStateId = stateId)
                    }
                    composable(
                        route = "faith_foundations?tab={tab}",
                        arguments = listOf(
                            navArgument("tab") {
                                type = NavType.IntType
                                defaultValue = 0
                            }
                        )
                    ) { backStackEntry ->
                        val tab = backStackEntry.arguments?.getInt("tab") ?: 0
                        FaithFoundationsScreen(navController = navController, initialTab = tab)
                    }
                    composable(
                        route = "salah_coach?tab={tab}",
                        arguments = listOf(
                            navArgument("tab") {
                                type = NavType.IntType
                                defaultValue = 0
                            }
                        )
                    ) { backStackEntry ->
                        val tab = backStackEntry.arguments?.getInt("tab") ?: 0
                        SalahCoachScreen(navController = navController, initialTab = tab)
                    }
                    composable(
                        route = "legal/{type}",
                        arguments = listOf(navArgument("type") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val legalType = backStackEntry.arguments?.getString("type") ?: "privacy"
                        LegalScreen(navController = navController, initialSection = legalType)
                    }
                }
            }

            if (currentRoute == Screen.Home.route) {
                AppTourOverlay(
                    controller = appTourController,
                    onTourFinishedOrSkipped = { authViewModel.markAppTourCompleted() },
                    onJumpToRoute = { route ->
                        val isBottomTab = bottomBarRoutes.contains(route.substringBefore("?"))
                        if (isBottomTab) {
                            navController.navigateToBottomTab(route)
                        } else {
                            navController.navigate(route) {
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            if (currentRoute != null && currentRoute != "onboarding" && currentRoute != "auth") {
                AppUpdateHost()
            }
        }
    }
}
