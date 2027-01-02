package com.streaknotfound.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.streaknotfound.app.data.repository.CheckInOutcome
import com.streaknotfound.app.data.repository.TrackerRepository
import com.streaknotfound.app.data.repository.toDomainEntries
import com.streaknotfound.app.designsystem.AdvancementToast
import com.streaknotfound.app.designsystem.DialogueStrings
import com.streaknotfound.app.designsystem.MascotSprite
import com.streaknotfound.app.designsystem.PixelItemIcon
import com.streaknotfound.app.designsystem.StreakPalette
import com.streaknotfound.app.designsystem.StreakThemeDefaults
import com.streaknotfound.app.designsystem.StreakType
import com.streaknotfound.app.designsystem.ToastContent
import com.streaknotfound.app.domain.StreakCalculator
import com.streaknotfound.app.domain.TotemCalculator
import com.streaknotfound.app.domain.XpCalculator
import com.streaknotfound.app.domain.model.DialogueState
import com.streaknotfound.app.domain.model.IconId
import com.streaknotfound.app.domain.model.MascotId
import com.streaknotfound.app.domain.model.MascotPose
import com.streaknotfound.app.ui.achievements.AchievementsScreen
import com.streaknotfound.app.ui.craft.CraftScreen
import com.streaknotfound.app.ui.debug.DebugToolsScreen
import com.streaknotfound.app.ui.detail.StreakDetailScreen
import com.streaknotfound.app.ui.flows.CheckInSuccessOverlay
import com.streaknotfound.app.ui.flows.RespawnScreen
import com.streaknotfound.app.ui.flows.TotemSaveScreen
import com.streaknotfound.app.ui.home.HomeScreen
import com.streaknotfound.app.ui.home.HomeViewModel
import com.streaknotfound.app.ui.kpi.MonthlyKpiSummaryScreen
import com.streaknotfound.app.ui.onboarding.OnboardingScreen
import com.streaknotfound.app.ui.settings.SettingsScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import java.time.LocalDate

object Routes {
    const val HOME = "home"
    const val DETAIL = "detail"
    const val BADGES = "badges"
    const val CRAFT = "craft?type={type}"
    const val SETTINGS = "settings"
    const val KPI_SUMMARY = "kpi_summary"
    const val DEBUG = "debug"

    fun craft(type: String = "course") = "craft?type=$type"
}

@Composable
fun AppNavShell(repository: TrackerRepository) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
    val context = LocalContext.current

    val prefs by repository.prefs.state.collectAsStateWithLifecycle()
    val logs by repository.progressLogs.collectAsStateWithLifecycle(initialValue = emptyList())
    val unlocks by repository.achievementUnlocks.collectAsStateWithLifecycle(initialValue = emptyList())
    val courses by repository.courses.collectAsStateWithLifecycle(initialValue = emptyList())
    val docs by repository.documents.collectAsStateWithLifecycle(initialValue = emptyList())
    val kpis by repository.allKpis.collectAsStateWithLifecycle(initialValue = emptyList())
    val clockRev by repository.clockRevision.collectAsStateWithLifecycle()

    var activeToast by remember { mutableStateOf<ToastContent?>(null) }
    var checkInOverlayOutcome by remember { mutableStateOf<CheckInOutcome?>(null) }

    LaunchedEffect(repository) {
        merge(
            repository.unlockedAchievements.map { ToastContent.Advancement(it) },
            repository.totemEarnedEvents.map { ToastContent.TotemEarned(it) }
        ).collect { toast ->
            activeToast = toast
            delay(3_500)
            if (activeToast == toast) activeToast = null
        }
    }

    LaunchedEffect(repository) {
        repository.firstCheckInEvents.collect { outcome ->
            checkInOverlayOutcome = outcome
        }
    }

    val today = remember(clockRev) { repository.clock.today() }
    val domainEntries = remember(logs) { logs.toDomainEntries() }
    val activeDates = remember(domainEntries) { StreakCalculator.activeDatesFromLogs(domainEntries) }
    val lastAckDate = remember(prefs.lastAcknowledgedBrokenDate) {
        prefs.lastAcknowledgedBrokenDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    }
    val totems = remember(activeDates, today, prefs.totemStartDate) {
        TotemCalculator.calculate(activeDates, today, prefs.totemStartDate)
    }
    val respawnCheck = remember(activeDates, today, lastAckDate, totems) {
        StreakCalculator.detectBrokenStreak(activeDates, today, lastAckDate, totems.savedDates)
    }
    val newSaves = remember(totems, prefs.lastShownTotemSave) {
        val shown = prefs.lastShownTotemSave
        totems.currentStreakSaves.filter { shown == null || it.isAfter(shown) }.toSet()
    }

    val totalXp = remember(logs, unlocks) {
        (logs.sumOf { it.xpDelta } + unlocks.size * XpCalculator.XP_ACHIEVEMENT).coerceAtLeast(0)
    }
    val xpProgress = remember(totalXp) { XpCalculator.calculateProgress(totalXp) }

    val colors = StreakThemeDefaults.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        when {
            // 1. First-launch onboarding flow
            !prefs.onboardingCompleted -> {
                OnboardingScreen(
                    repository = repository,
                    onFinish = { /* prefs flips onboardingCompleted = true */ }
                )
            }

            // 2. Respawn screen after a broken streak (unless user is inside Debug screen)
            respawnCheck.shouldShowRespawn && currentRoute != Routes.DEBUG -> {
                val period = repository.clock.currentPeriod()
                RespawnScreen(
                    previousStreak = respawnCheck.previousStreakLength,
                    courseCount = courses.size,
                    docCount = docs.size,
                    kpiCount = kpis.count { it.period == period },
                    onGoAgain = {
                        respawnCheck.lastActiveDate?.let { repository.prefs.acknowledgeBrokenStreak(it) }
                    }
                )
            }

            newSaves.isNotEmpty() && currentRoute != Routes.DEBUG -> {
                val lastSave = newSaves.max()
                // keeps the saved day visible when the app is opened long after it
                val weekEnd = minOf(today, lastSave.plusDays(5))
                TotemSaveScreen(
                    streak = StreakCalculator.calculateDailyStreak(activeDates, today, totems.savedDates).current,
                    newSaves = newSaves,
                    totemsLeft = totems.held,
                    week = StreakCalculator.buildHeatmap(activeDates, today, 60, totems.savedDates)
                        .filter { !it.date.isAfter(weekEnd) }
                        .takeLast(7),
                    onContinue = { repository.prefs.setLastShownTotemSave(lastSave) }
                )
            }

            // 3. Main App Shell
            else -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.HOME
                        ) {
                            composable(Routes.HOME) {
                                val vm: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repository))
                                HomeScreen(
                                    viewModel = vm,
                                    onOpenCraft = { type -> navController.navigateToTab(Routes.craft(type)) },
                                    onOpenSettings = { navController.navigateToTab(Routes.SETTINGS) },
                                    onOpenKpiSummary = {
                                        navController.navigate(Routes.KPI_SUMMARY) {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }

                            composable(Routes.DETAIL) {
                                StreakDetailScreen(
                                    repository = repository,
                                    onFirstCheckInToday = { outcome ->
                                        checkInOverlayOutcome = outcome
                                    }
                                )
                            }

                            composable(Routes.BADGES) {
                                AchievementsScreen(repository = repository)
                            }

                            composable(
                                route = Routes.CRAFT,
                                arguments = listOf(
                                    navArgument("type") {
                                        type = NavType.StringType
                                        defaultValue = "course"
                                    }
                                )
                            ) { entry ->
                                val type = entry.arguments?.getString("type")
                                CraftScreen(
                                    repository = repository,
                                    initialTypeKey = type,
                                    onCrafted = {
                                        navController.navigate(Routes.HOME) {
                                            popUpTo(Routes.HOME) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }

                            composable(Routes.SETTINGS) {
                                SettingsScreen(
                                    repository = repository,
                                    onOpenDebug = {
                                        navController.navigate(Routes.DEBUG) {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }

                            composable(Routes.KPI_SUMMARY) {
                                MonthlyKpiSummaryScreen(
                                    repository = repository,
                                    onDone = { navController.popBackStack() }
                                )
                            }

                            composable(Routes.DEBUG) {
                                DebugToolsScreen(
                                    repository = repository,
                                    onClose = { navController.popBackStack() },
                                    onTriggerOnboarding = { navController.popBackStack() }
                                )
                            }
                        }
                    }

                    if (currentRoute != Routes.DEBUG && currentRoute != Routes.KPI_SUMMARY) {
                        BottomNavBar(
                            currentRoute = currentRoute,
                            onNavigate = { route -> navController.navigateToTab(route) }
                        )
                    }
                }
            }
        }

        // Check-In Success overlay on first check-in of the day
        val outcome = checkInOverlayOutcome
        if (outcome != null) {
            CheckInSuccessOverlay(
                streakCount = outcome.newDailyStreak,
                xpEarned = outcome.xpEarned,
                xpProgress = xpProgress,
                bubbleLine = DialogueStrings.pick(context, today, DialogueState.CHECK_IN),
                onContinue = { checkInOverlayOutcome = null }
            )
        }

        // Global Minecraft Advancement Toast overlay
        AdvancementToast(
            content = activeToast,
            onDismiss = { activeToast = null },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        )
    }
}

// tabs opened without this popUpTo leave home unmapped, so going home later restores the tab instead
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun BottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StreakPalette.SurfaceStone)
            .border(2.dp, StreakPalette.Outline)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        NavSlot(
            label = "home",
            selected = currentRoute == Routes.HOME,
            onClick = { onNavigate(Routes.HOME) },
            modifier = Modifier.weight(1f),
            icon = {
                MascotSprite(
                    mascot = MascotId.MAIN,
                    pose = MascotPose.HEAD,
                    modifier = Modifier.size(20.dp),
                    shadowOffset = 0.dp
                )
            }
        )
        NavSlot(
            label = "detail",
            selected = currentRoute == Routes.DETAIL,
            onClick = { onNavigate(Routes.DETAIL) },
            modifier = Modifier.weight(1f),
            icon = { PixelItemIcon(IconId.COMPASS, modifier = Modifier.size(20.dp)) }
        )
        NavSlot(
            label = "badges",
            selected = currentRoute == Routes.BADGES,
            onClick = { onNavigate(Routes.BADGES) },
            modifier = Modifier.weight(1f),
            icon = { PixelItemIcon(IconId.DIAMOND, modifier = Modifier.size(20.dp)) }
        )
        NavSlot(
            label = "craft",
            selected = currentRoute.startsWith("craft"),
            onClick = { onNavigate(Routes.craft("course")) },
            modifier = Modifier.weight(1f),
            icon = { PixelItemIcon(IconId.PICKAXE, modifier = Modifier.size(20.dp)) }
        )
        NavSlot(
            label = "config",
            selected = currentRoute == Routes.SETTINGS,
            onClick = { onNavigate(Routes.SETTINGS) },
            modifier = Modifier.weight(1f),
            icon = { PixelItemIcon(IconId.REDSTONE, modifier = Modifier.size(20.dp)) }
        )
    }
}

@Composable
private fun NavSlot(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .background(if (selected) StreakPalette.Primary else StreakPalette.SurfaceSlot)
            .border(2.dp, StreakPalette.Outline)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        icon()
        Text(
            text = label,
            style = StreakType.pixelSm,
            color = if (selected) StreakPalette.OnPrimary else StreakPalette.OnSurfaceSlot
        )
    }
}
