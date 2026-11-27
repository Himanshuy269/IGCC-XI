package com.example.igccxi.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsCricket
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.igccxi.data.repository.RepositoryProvider
import com.example.igccxi.screens.create.CreateMatchScreen
import com.example.igccxi.screens.details.MatchDetailsScreen
import com.example.igccxi.screens.history.MatchHistoryScreen
import com.example.igccxi.screens.home.HomeScreen
import com.example.igccxi.screens.home.components.ActiveUsersInfoDialog
import com.example.igccxi.screens.home.components.CricketRulesDialog
import com.example.igccxi.screens.rankings.RankingsScreen
import com.example.igccxi.screens.scoring.LiveScoringScreen
import com.example.igccxi.ui.components.IgccSidebar
import com.example.igccxi.ui.theme.CricketGreenPrimary
import com.example.igccxi.ui.theme.IgccCardBorder
import com.example.igccxi.ui.theme.IgccCardWhite
import com.example.igccxi.ui.theme.IgccTextSecondary
import com.example.igccxi.ui.theme.igccAppBackground

private data class BottomNavItem(
    val title: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(
        title = "Home",
        route = Screen.Home.route,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        title = "Scorecards",
        route = Screen.Scorecards.route,
        selectedIcon = Icons.Filled.SportsCricket,
        unselectedIcon = Icons.Outlined.SportsCricket
    ),
    BottomNavItem(
        title = "Rankings",
        route = Screen.Rankings.route,
        selectedIcon = Icons.Filled.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents
    )
)

/**
 * Main application navigation graph defining all screen destinations, route transitions, and arguments.
 * Hosts adaptive left sidebar for wide screens and bottom navigation bar for mobile.
 */
@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val topLevelRoutes = setOf(
        Screen.Home.route,
        Screen.Scorecards.route,
        Screen.Rankings.route
    )

    val context = LocalContext.current
    val observeActiveUsersUseCase = remember { RepositoryProvider.provideObserveActiveUsersUseCase(context) }
    val activeUsersCount by observeActiveUsersUseCase().collectAsState(initial = 1)

    var showActiveUsersDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .igccAppBackground()
    ) {
        val isWideScreen = maxWidth >= 768.dp
        val isTopLevelRoute = currentRoute in topLevelRoutes
        val showSidebar = isWideScreen && isTopLevelRoute
        val showBottomBar = !isWideScreen && isTopLevelRoute

        Row(modifier = Modifier.fillMaxSize()) {
            // Desktop / Tablet Left Sidebar
            if (showSidebar) {
                IgccSidebar(
                    currentRoute = currentRoute,
                    activeUsersCount = maxOf(activeUsersCount, 1),
                    onCreateMatchClick = {
                        navController.navigate(Screen.CreateMatch.route)
                    },
                    onNavigateToHome = {
                        if (currentRoute != Screen.Home.route) {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    onNavigateToScorecards = {
                        if (currentRoute != Screen.Scorecards.route) {
                            navController.navigate(Screen.Scorecards.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    onNavigateToRankings = {
                        if (currentRoute != Screen.Rankings.route) {
                            navController.navigate(Screen.Rankings.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    onActiveUsersClick = { showActiveUsersDialog = true },
                    onHelpClick = { showHelpDialog = true }
                )
            }

            // Main Content Area
            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    AnimatedVisibility(
                        visible = showBottomBar,
                        enter = slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(220)
                        ) + fadeIn(animationSpec = tween(200)),
                        exit = slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = tween(200)
                        ) + fadeOut(animationSpec = tween(180))
                    ) {
                        IgccBottomNavigationBar(
                            currentDestination = currentDestination,
                            onNavigate = { route ->
                                if (currentRoute != route) {
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.fillMaxSize(),
                        enterTransition = {
                            slideIntoContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                animationSpec = tween(280)
                            ) + fadeIn(animationSpec = tween(280))
                        },
                        exitTransition = {
                            slideOutOfContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                animationSpec = tween(240)
                            ) + fadeOut(animationSpec = tween(240))
                        },
                        popEnterTransition = {
                            slideIntoContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(280)
                            ) + fadeIn(animationSpec = tween(280))
                        },
                        popExitTransition = {
                            slideOutOfContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(240)
                            ) + fadeOut(animationSpec = tween(240))
                        }
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                onNavigateToCreateMatch = {
                                    navController.navigate(Screen.CreateMatch.route)
                                },
                                onNavigateToScoring = { matchId ->
                                    navController.navigate(Screen.LiveScoring.createRoute(matchId))
                                },
                                onNavigateToDetails = { matchId ->
                                    navController.navigate(Screen.MatchDetails.createRoute(matchId))
                                },
                                onNavigateToScorecards = {
                                    navController.navigate(Screen.Scorecards.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateToRankings = {
                                    navController.navigate(Screen.Rankings.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable(Screen.CreateMatch.route) {
                            CreateMatchScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onMatchCreated = { matchId ->
                                    navController.navigate(Screen.LiveScoring.createRoute(matchId)) {
                                        popUpTo(Screen.Home.route)
                                    }
                                }
                            )
                        }

                        composable(
                            route = Screen.LiveScoring.route,
                            arguments = listOf(navArgument(Screen.LiveScoring.MATCH_ID_ARG) { type = NavType.StringType })
                        ) { backStackEntry ->
                            val matchId = backStackEntry.arguments?.getString(Screen.LiveScoring.MATCH_ID_ARG) ?: ""
                            LiveScoringScreen(
                                matchId = matchId,
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToScorecard = { id ->
                                    navController.navigate(Screen.MatchDetails.createRoute(id))
                                }
                            )
                        }

                        composable(
                            route = Screen.MatchDetails.route,
                            arguments = listOf(navArgument(Screen.MatchDetails.MATCH_ID_ARG) { type = NavType.StringType })
                        ) { backStackEntry ->
                            val matchId = backStackEntry.arguments?.getString(Screen.MatchDetails.MATCH_ID_ARG) ?: ""
                            MatchDetailsScreen(
                                matchId = matchId,
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToScoring = { id ->
                                    navController.navigate(Screen.LiveScoring.createRoute(id))
                                }
                            )
                        }

                        composable(Screen.Scorecards.route) {
                            MatchHistoryScreen(
                                canNavigateBack = false,
                                onNavigateToDetails = { matchId ->
                                    navController.navigate(Screen.MatchDetails.createRoute(matchId))
                                },
                                onNavigateToScoring = { matchId ->
                                    navController.navigate(Screen.LiveScoring.createRoute(matchId))
                                }
                            )
                        }

                        composable(Screen.Rankings.route) {
                            RankingsScreen(
                                canNavigateBack = false
                            )
                        }
                    }
                }
            }
        }
    }

    if (showActiveUsersDialog) {
        ActiveUsersInfoDialog(
            activeUsersCount = maxOf(activeUsersCount, 1),
            onDismiss = { showActiveUsersDialog = false }
        )
    }

    if (showHelpDialog) {
        CricketRulesDialog(
            onDismiss = { showHelpDialog = false }
        )
    }
}

/**
 * Reusable, memoized bottom navigation bar for top-level tabs.
 */
@Composable
private fun IgccBottomNavigationBar(
    currentDestination: NavDestination?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = IgccCardWhite,
        border = BorderStroke(1.dp, IgccCardBorder),
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        NavigationBar(
            modifier = Modifier.fillMaxWidth(),
            windowInsets = NavigationBarDefaults.windowInsets,
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            bottomNavItems.forEach { item ->
                val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.title
                        )
                    },
                    label = {
                        Text(
                            text = item.title,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 11.sp
                        )
                    },
                    selected = selected,
                    onClick = { onNavigate(item.route) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CricketGreenPrimary,
                        selectedTextColor = CricketGreenPrimary,
                        indicatorColor = Color(0xFFE8F6F0),
                        unselectedIconColor = IgccTextSecondary,
                        unselectedTextColor = IgccTextSecondary
                    )
                )
            }
        }
    }
}
