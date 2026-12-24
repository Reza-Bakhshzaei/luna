
package com.luna.womenshealth.feature.cycle

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luna.womenshealth.R
import com.luna.womenshealth.data.local.entity.CycleRecord
import com.luna.womenshealth.core.localization.AppLanguage
import com.luna.womenshealth.core.localization.LunaDateFormatter
import androidx.compose.material3.Button
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.material3.IconButton
import androidx.activity.compose.BackHandler
import androidx.compose.material3.TextButton
import com.luna.womenshealth.core.localization.LunaJalaliCalendar.toPersianDigits
import com.luna.womenshealth.feature.dailylog.DailyLogScreen
import com.luna.womenshealth.feature.dailylog.DailyLogViewModel

@Composable
fun CycleDashboardScreen(
    viewModel: CycleViewModel,
    dailyLogViewModel: DailyLogViewModel,
    userName: String = "",
    onOpenSettings: () -> Unit = {},
    onOpenPregnancy: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val language = remember(context) { AppLanguage.getLanguage(context) }

    var showDailyLogScreen by remember {
        mutableStateOf(false)
    }

    BackHandler(enabled = showDailyLogScreen) {
        showDailyLogScreen = false
    }

    if (showDailyLogScreen) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            TextButton(
                onClick = {
                    showDailyLogScreen = false
                },
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                Text(
                    text = stringResource(R.string.back_to_dashboard)
                )
            }

            Box(
                modifier = Modifier.weight(1f)
            ) {
                DailyLogScreen(
                    viewModel = dailyLogViewModel,
                    language = language
                )
            }
        }

        return
    }


    val sortedCycles = state.cycles.sortedByDescending { it.startDate }
    val latestCycle = sortedCycles.firstOrNull()

    var showAddCycleDialog by remember {
        mutableStateOf(false)
    }

    var selectedCycle by remember {
        mutableStateOf<CycleRecord?>(null)
    }

    var cycleToEdit by remember {
        mutableStateOf<CycleRecord?>(null)
    }

    val dailyLogState by dailyLogViewModel.uiState.collectAsState()

    val loggedDates = remember(dailyLogState.dailyLogs) {
        dailyLogState.dailyLogs
            .map { it.date }
            .toSet()
    }


    val background = MaterialTheme.colorScheme.background
    val primary = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(
                WindowInsets.statusBars
            )
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp, bottom = 32.dp)
    ) {

        DashboardHeader(
            userName = userName,
            onSettingsClick = onOpenSettings
        )

        Spacer(modifier = Modifier.height(28.dp))

        CycleHeroCard(
            cycleCount = state.cycles.size,
            latestCycle = latestCycle,
            language = language
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenPregnancy),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 1.dp
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = stringResource(
                            R.string.pregnancy_entry_card_title
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = stringResource(
                            R.string.pregnancy_entry_card_subtitle
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }

                Text(
                    text = "♡",
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }


        Spacer(modifier = Modifier.height(16.dp))

        CyclePredictionCard(
            cycles = state.cycles,
            language = language
        )

        Spacer(modifier = Modifier.height(20.dp))

        CycleStatisticsCard(
            cycles = state.cycles,
            language = language
        )

        Spacer(modifier = Modifier.height(20.dp))

        CycleCalendarCard(
            cycles = state.cycles,
            language = language,
            dailyLogDates = loggedDates,
            selectedDailyLog = dailyLogState.dailyLog,
            onDateSelected = { selectedDate ->
                dailyLogViewModel.selectDate(selectedDate)
            },
            onOpenDailyLog = { selectedDate ->
                dailyLogViewModel.selectDate(selectedDate)
                showDailyLogScreen = true
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    showDailyLogScreen = true
                },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 1.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = stringResource(R.string.daily_journal_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.daily_journal_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.clearError()
                showAddCycleDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                text = stringResource(R.string.add_period),
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        SectionTitle(
            title = stringResource(R.string.cycle_overview),
            subtitle = stringResource(R.string.dashboard_overview_subtitle)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OverviewMetricCard(
                modifier = Modifier.weight(1f),
                title = stringResource(R.string.cycles_recorded),
                value = state.cycles.size.toString(),
                description = stringResource(R.string.total_cycles_description),
                accent = primary,
                language = language
            )

            OverviewMetricCard(
                modifier = Modifier.weight(1f),
                title = stringResource(R.string.latest_period_start),
                value = latestCycle?.let { LunaDateFormatter.format(it.startDate, language) }
                    ?: stringResource(R.string.not_recorded),
                description = stringResource(R.string.last_record_description),
                accent = MaterialTheme.colorScheme.tertiary,
                language = language
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        SectionTitle(
            title = stringResource(R.string.latest_cycle),
            subtitle = stringResource(R.string.latest_cycle_subtitle)
        )

        Spacer(modifier = Modifier.height(14.dp))

        when {
            state.isLoading -> {
                LoadingCard()
            }

            latestCycle != null -> {
                LatestCycleCard(
                    cycle = latestCycle,
                    language = language,
                    onClick = { selectedCycle = latestCycle }
                )
            }

            else -> {
                EmptyCycleState()
            }
        }

        if (!state.isLoading && state.cycles.size > 1) {
            Spacer(modifier = Modifier.height(28.dp))

            CycleHistorySection(
                cycles = sortedCycles.drop(1),
                language = language,
                onCycleClick = { selectedCycle = it }
            )
        }

        state.error?.let { error ->
            Spacer(modifier = Modifier.height(16.dp))
            ErrorCard(error = error)
        }

        Spacer(modifier = Modifier.height(24.dp))

        PrivacyNote()
    }
    if (showAddCycleDialog) {
        AddCycleDialog(
            viewModel = viewModel,
            onDismiss = {
                showAddCycleDialog = false
            }
        )
    }

    cycleToEdit?.let { cycle ->
        AddCycleDialog(
            viewModel = viewModel,
            cycleToEdit = cycle,
            onDismiss = {
                cycleToEdit = null
            }
        )
    }

    selectedCycle?.let { cycle ->
        CycleDetailsDialog(
            cycle = cycle,
            language = language,
            onEdit = { selected ->
                selectedCycle = null
                viewModel.clearError()
                cycleToEdit = selected
            },
            onDelete = { selected ->
                viewModel.clearError()
                viewModel.deleteCycle(selected)
                selectedCycle = null
            },
            onDismiss = {
                selectedCycle = null
            }
        )
    }

}

@Composable
private fun DashboardHeader(
    userName: String,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(
                        MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "L",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = "LUNA",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = stringResource(R.string.dashboard_greeting),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = if (userName.isBlank()) {
                stringResource(R.string.dashboard_title)
            } else {
                stringResource(
                    R.string.dashboard_title_named,
                    userName
                )
            },
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.dashboard_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CycleHeroCard(
    cycleCount: Int,
    latestCycle: CycleRecord?,
    language: String
) {
    val shape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF9272B9),
                        Color(0xFFB58AB9),
                        Color(0xFFD49AAE)
                    )
                )
            )
            .padding(22.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.luna_cycle_label),
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (cycleCount > 0) {
                            stringResource(R.string.cycle_data_available)
                        } else {
                            stringResource(R.string.cycle_not_started)
                        },
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✿",
                        fontSize = 35.sp,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.25f))
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.cycles_recorded),
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if(language == AppLanguage.PERSIAN) cycleCount.toString().toPersianDigits() else cycleCount.toString(),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = stringResource(R.string.latest_period_start),
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = latestCycle?.let { LunaDateFormatter.format(it.startDate, language) }
                            ?: stringResource(R.string.not_recorded),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun OverviewMetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    description: String,
    accent: Color,
    language: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (language == AppLanguage.PERSIAN) value.toPersianDigits() else value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LatestCycleCard(
    cycle: CycleRecord,
    language: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            InfoRow(
                title = stringResource(R.string.period_start),
                value = LunaDateFormatter.format(cycle.startDate, language)
            )

            Spacer(modifier = Modifier.height(16.dp))

            InfoRow(
                title = stringResource(R.string.period_end),
                value = cycle.endDate?.let { LunaDateFormatter.format(it, language) }
                    ?: stringResource(R.string.not_recorded)
            )

            cycle.flowIntensity?.let { intensity ->
                Spacer(modifier = Modifier.height(16.dp))

                InfoRow(
                    title = stringResource(R.string.flow_intensity),
                    value = when (intensity) {
                        1 -> stringResource(R.string.flow_light)
                        2 -> stringResource(R.string.flow_medium)
                        3 -> stringResource(R.string.flow_heavy)
                        else -> stringResource(R.string.not_recorded)
                    }
                )
            }

            cycle.note?.takeIf { it.isNotBlank() }?.let { note ->
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.cycle_note),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun CycleHistorySection(
    cycles: List<CycleRecord>,
    language: String,
    onCycleClick: (CycleRecord) -> Unit
) {
    Column {
        SectionTitle(
            title = stringResource(R.string.cycle_history_title),
            subtitle = stringResource(R.string.cycle_history_subtitle)
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (cycles.isEmpty()) {
            Text(
                text = stringResource(R.string.no_previous_cycles),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                cycles.forEach { cycle ->
                    CycleHistoryItem(
                        cycle = cycle,
                        language = language,
                        onClick = { onCycleClick(cycle) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CycleHistoryItem(
    cycle: CycleRecord,
    language: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            InfoRow(
                title = stringResource(R.string.period_start),
                value = LunaDateFormatter.format(cycle.startDate, language)
            )

            Spacer(modifier = Modifier.height(10.dp))

            InfoRow(
                title = stringResource(R.string.period_end),
                value = cycle.endDate?.let {
                    LunaDateFormatter.format(it, language)
                } ?: stringResource(R.string.not_recorded)
            )

            cycle.flowIntensity?.let { intensity ->
                Spacer(modifier = Modifier.height(10.dp))
                InfoRow(
                    title = stringResource(R.string.flow_intensity),
                    value = when (intensity) {
                        1 -> stringResource(R.string.flow_light)
                        2 -> stringResource(R.string.flow_medium)
                        3 -> stringResource(R.string.flow_heavy)
                        else -> stringResource(R.string.not_recorded)
                    }
                )
            }

            cycle.note?.takeIf { it.isNotBlank() }?.let { note ->
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InfoRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun EmptyCycleState() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
                .copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✿",
                    fontSize = 32.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.empty_cycle_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.empty_cycle_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun LoadingCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ErrorCard(
    error: CycleError
) {
    val message = when (error) {
        CycleError.INVALID_DATE_RANGE ->
            stringResource(R.string.error_invalid_date_range)

        CycleError.INVALID_FLOW_INTENSITY ->
            stringResource(R.string.error_invalid_flow_intensity)

        CycleError.DUPLICATE_START_DATE ->
            stringResource(R.string.error_duplicate_start_date)

        CycleError.RECORD_NOT_FOUND ->
            stringResource(R.string.error_record_not_found)

        CycleError.UNKNOWN ->
            stringResource(R.string.error_unknown)

        CycleError.MINIMUM_GAP_NOT_MET ->
            stringResource(R.string.error_minimum_gap_not_met)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.onErrorContainer,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun PrivacyNote() {
    Text(
        text = stringResource(R.string.dashboard_privacy_note),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
