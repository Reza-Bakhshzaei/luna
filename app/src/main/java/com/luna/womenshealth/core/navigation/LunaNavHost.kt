
package com.luna.womenshealth.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.luna.womenshealth.R
import com.luna.womenshealth.core.preferences.LunaThemeMode
import com.luna.womenshealth.feature.cycle.CycleCalendarCard
import com.luna.womenshealth.feature.cycle.CalendarEvent
import com.luna.womenshealth.feature.cycle.CalendarEventType
import com.luna.womenshealth.feature.cycle.CycleDashboardScreen
import com.luna.womenshealth.feature.cycle.CycleViewModel
import com.luna.womenshealth.feature.dailylog.DailyLogScreen
import com.luna.womenshealth.feature.dailylog.DailyLogViewModel
import com.luna.womenshealth.feature.insights.LunaInsightsScreen
import com.luna.womenshealth.feature.pregnancy.PregnancyAppointmentViewModel
import com.luna.womenshealth.feature.pregnancy.PregnancyAppointmentsScreen
import com.luna.womenshealth.feature.pregnancy.PregnancyDashboardScreen
import com.luna.womenshealth.feature.pregnancy.PregnancySetupScreen
import com.luna.womenshealth.feature.pregnancy.PregnancyViewModel
import com.luna.womenshealth.feature.settings.LunaSettingsScreen

private const val PREGNANCY_ROUTE = "pregnancy"
private const val PREGNANCY_APPOINTMENTS_ROUTE = "pregnancy_appointments"

@Composable
fun LunaNavHost(
    cycleViewModel: CycleViewModel,
    dailyLogViewModel: DailyLogViewModel,
    pregnancyViewModel: PregnancyViewModel,
    pregnancyAppointmentViewModel: PregnancyAppointmentViewModel,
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
                    userName = userName,
                    onOpenSettings = {
                        navController.navigateToSingleTop(
                            LunaDestination.Settings.route
                        )
                    },
                    onOpenPregnancy = {
                        navController.navigateToSingleTop(
                            PREGNANCY_ROUTE
                        )
                    },
                    onOpenJournal = {
                        navController.navigateToSingleTop(
                            LunaDestination.Journal.route
                        )
                    }
                )
            }

            composable(LunaDestination.Calendar.route) {
                LunaCalendarScreen(
                    cycleViewModel = cycleViewModel,
                    dailyLogViewModel = dailyLogViewModel,
                    pregnancyViewModel = pregnancyViewModel,
                    pregnancyAppointmentViewModel = pregnancyAppointmentViewModel,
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

            composable(PREGNANCY_ROUTE) {
                PregnancyEntryScreen(
                    viewModel = pregnancyViewModel,
                    language = language,
                    onAppointmentsClick = {
                        navController.navigateToSingleTop(
                            PREGNANCY_APPOINTMENTS_ROUTE
                        )
                    }
                )
            }

            composable(PREGNANCY_APPOINTMENTS_ROUTE) {
                PregnancyAppointmentsScreen(
                    viewModel = pregnancyAppointmentViewModel,
                    language = language
                )
            }
        }
    }
}

@Composable
private fun PregnancyEntryScreen(
    viewModel: PregnancyViewModel,
    language: String,
    onAppointmentsClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    when {
        state.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        state.profile == null -> {
            PregnancySetupScreen(
                viewModel = viewModel,
                language = language
            )
        }

        else -> {
            PregnancyDashboardScreen(
                viewModel = viewModel,
                language = language,
                onAppointmentsClick = onAppointmentsClick
            )
        }
    }
}

@Composable
private fun LunaCalendarScreen(
    cycleViewModel: CycleViewModel,
    dailyLogViewModel: DailyLogViewModel,
    pregnancyViewModel: PregnancyViewModel,
    pregnancyAppointmentViewModel: PregnancyAppointmentViewModel,
    language: String,
    onOpenJournal: () -> Unit
) {
    val cycleState by cycleViewModel.uiState.collectAsState()
    val dailyLogState by dailyLogViewModel.uiState.collectAsState()
    val pregnancyState by pregnancyViewModel.uiState.collectAsState()
    val appointmentState by pregnancyAppointmentViewModel.uiState.collectAsState()

    val loggedDates = dailyLogState.dailyLogs
        .map { it.date }
        .toSet()

    val weekTitleTemplate = stringResource(
        R.string.calendar_event_pregnancy_week_format
    )
    val secondTrimesterTitle = stringResource(
        R.string.calendar_event_second_trimester
    )
    val thirdTrimesterTitle = stringResource(
        R.string.calendar_event_third_trimester
    )
    val dueDateTitle = stringResource(
        R.string.calendar_event_due_date
    )

    val calendarEvents = buildList {
        appointmentState.appointments.forEach { appointment ->
            add(
                CalendarEvent(
                    id = "appointment_${appointment.id}",
                    date = appointment.date,
                    type = CalendarEventType.PREGNANCY_APPOINTMENT,
                    title = appointment.title,
                    description = appointment.description
                        .takeIf { it.isNotBlank() }
                )
            )
        }

        val profile = pregnancyState.profile?.takeIf { it.isActive }
        if (profile != null) {
            for (week in 1..40) {
                val weekDate = profile.lastMenstrualPeriod
                    .plusDays((week - 1L) * 7L)

                if (weekDate.isAfter(profile.dueDate)) break

                val weekLabel = if (
                    language == com.luna.womenshealth.core.localization.AppLanguage.PERSIAN
                ) {
                    week.toString().map { digit ->
                        "۰۱۲۳۴۵۶۷۸۹"[digit.digitToInt()]
                    }.joinToString("")
                } else {
                    week.toString()
                }

                add(
                    CalendarEvent(
                        id = "pregnancy_week_$week",
                        date = weekDate,
                        type = CalendarEventType.PREGNANCY_WEEK,
                        title = weekTitleTemplate.replace("%1\$s", weekLabel)
                    )
                )
            }

            val secondTrimesterDate =
                profile.lastMenstrualPeriod.plusWeeks(12)
            if (!secondTrimesterDate.isAfter(profile.dueDate)) {
                add(
                    CalendarEvent(
                        id = "pregnancy_second_trimester",
                        date = secondTrimesterDate,
                        type = CalendarEventType.PREGNANCY_MILESTONE,
                        title = secondTrimesterTitle
                    )
                )
            }

            val thirdTrimesterDate =
                profile.lastMenstrualPeriod.plusWeeks(26)
            if (!thirdTrimesterDate.isAfter(profile.dueDate)) {
                add(
                    CalendarEvent(
                        id = "pregnancy_third_trimester",
                        date = thirdTrimesterDate,
                        type = CalendarEventType.PREGNANCY_MILESTONE,
                        title = thirdTrimesterTitle
                    )
                )
            }

            add(
                CalendarEvent(
                    id = "pregnancy_due_date",
                    date = profile.dueDate,
                    type = CalendarEventType.PREGNANCY_MILESTONE,
                    title = dueDateTitle,
                    isEstimated = true
                )
            )
        }
    }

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
            events = calendarEvents,
            onDateSelected = { date ->
                dailyLogViewModel.selectDate(date)
            },
            onOpenDailyLog = { date ->
                dailyLogViewModel.selectDate(date)
                onOpenJournal()
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun NavHostController.navigateToSingleTop(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}
