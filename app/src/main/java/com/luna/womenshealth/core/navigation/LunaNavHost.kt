
package com.luna.womenshealth.core.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.luna.womenshealth.R
import com.luna.womenshealth.core.preferences.LunaThemeMode
import com.luna.womenshealth.data.local.entity.DailyLog
import com.luna.womenshealth.feature.cycle.CycleCalendarCard
import com.luna.womenshealth.feature.cycle.CycleDashboardScreen
import com.luna.womenshealth.feature.cycle.CyclePredictionCard
import com.luna.womenshealth.feature.cycle.CycleStatisticsCard
import com.luna.womenshealth.feature.cycle.CycleViewModel
import com.luna.womenshealth.feature.dailylog.DailyLogScreen
import com.luna.womenshealth.feature.dailylog.DailyLogViewModel
import com.luna.womenshealth.feature.settings.LunaSettingsScreen

@Composable
fun LunaNavHost(
    cycleViewModel: CycleViewModel,
    dailyLogViewModel: DailyLogViewModel,
    language: String,
    userName: String,
    themeMode: LunaThemeMode,
    onUserNameChange: (String) -> Unit,
    onThemeModeChange: (LunaThemeMode) -> Unit
) {
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            LunaBottomBar(navController)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = LunaDestination.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(LunaDestination.Home.route) {
                CycleDashboardScreen(
                    viewModel = cycleViewModel,
                    dailyLogViewModel = dailyLogViewModel,
                    userName = userName,
                    onOpenSettings = {
                        navController.navigateToSingleTop(
                            LunaDestination.Settings.route
                        )
                    }
                )
            }

            composable(LunaDestination.Calendar.route) {
                LunaCalendarScreen(
                    cycleViewModel = cycleViewModel,
                    dailyLogViewModel = dailyLogViewModel,
                    language = language,
                    onOpenJournal = {
                        navController.navigateToSingleTop(
                            LunaDestination.Journal.route
                        )
                    }
                )
            }

            composable(LunaDestination.Journal.route) {
                DailyLogScreen(
                    viewModel = dailyLogViewModel,
                    language = language
                )
            }

            composable(LunaDestination.Insights.route) {
                LunaInsightsScreen(
                    cycleViewModel = cycleViewModel,
                    dailyLogViewModel = dailyLogViewModel,
                    language = language
                )
            }

            composable(LunaDestination.Settings.route) {
                LunaSettingsScreen(
                    userName = userName,
                    themeMode = themeMode,
                    onUserNameChange = onUserNameChange,
                    onThemeModeChange = onThemeModeChange
                )
            }
        }
    }
}

@Composable
private fun LunaCalendarScreen(
    cycleViewModel: CycleViewModel,
    dailyLogViewModel: DailyLogViewModel,
    language: String,
    onOpenJournal: () -> Unit
) {
    val cycleState by cycleViewModel.uiState.collectAsState()
    val dailyLogState by dailyLogViewModel.uiState.collectAsState()

    val loggedDates = dailyLogState.dailyLogs
        .map { it.date }
        .toSet()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        CycleCalendarCard(
            cycles = cycleState.cycles,
            language = language,
            dailyLogDates = loggedDates,
            selectedDailyLog = dailyLogState.dailyLog,
            onDateSelected = { date ->
                dailyLogViewModel.selectDate(date)
            },
            onOpenDailyLog = { date ->
                // Select the requested date before opening Journal.
                dailyLogViewModel.selectDate(date)
                onOpenJournal()
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}


@Composable
private fun LunaInsightsScreen(
    cycleViewModel: CycleViewModel,
    dailyLogViewModel: DailyLogViewModel,
    language: String
) {
    val cycleState by cycleViewModel.uiState.collectAsState()
    val dailyLogState by dailyLogViewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        Text(
            text = stringResource(R.string.nav_insights),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.insights_screen_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        CyclePredictionCard(
            cycles = cycleState.cycles,
            language = language
        )

        Spacer(modifier = Modifier.height(20.dp))

        CycleStatisticsCard(
            cycles = cycleState.cycles,
            language = language
        )

        Spacer(modifier = Modifier.height(20.dp))

        com.luna.womenshealth.feature.insights.DailyLogInsightsCard(
            dailyLogs = dailyLogState.dailyLogs
        )

        Spacer(modifier = Modifier.height(20.dp))

        com.luna.womenshealth.feature.insights.DailyLogTrendChart(
            dailyLogs = dailyLogState.dailyLogs,
            language = language
        )

        Spacer(modifier = Modifier.height(20.dp))

        com.luna.womenshealth.feature.insights.CycleSymptomPatternCard(
            cycles = cycleState.cycles,
            dailyLogs = dailyLogState.dailyLogs
        )
        
        Spacer(modifier = Modifier.height(24.dp))

    }
}


private fun NavHostController.navigateToSingleTop(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}
