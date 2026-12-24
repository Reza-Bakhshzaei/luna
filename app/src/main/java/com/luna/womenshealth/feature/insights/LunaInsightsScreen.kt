package com.luna.womenshealth.feature.insights

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.luna.womenshealth.R
import com.luna.womenshealth.feature.cycle.CycleStatisticsCard
import com.luna.womenshealth.feature.cycle.CycleViewModel
import com.luna.womenshealth.feature.dailylog.DailyLogViewModel

@Composable
fun LunaInsightsScreen(
    cycleViewModel: CycleViewModel,
    dailyLogViewModel: DailyLogViewModel,
    language: String
) {
    val cycleState by cycleViewModel.uiState.collectAsState()
    val dailyLogState by dailyLogViewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            androidx.compose.foundation.layout.Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.insights_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = stringResource(R.string.insights_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SectionHeading(
                title = stringResource(R.string.insights_statistics_section),
                subtitle = stringResource(R.string.insights_statistics_description)
            )
        }

        item {
            CycleStatisticsCard(
                cycles = cycleState.cycles,
                language = language
            )
        }

        item {
            DailyLogInsightsCard(
                dailyLogs = dailyLogState.dailyLogs
            )
        }

        item {
            DailyLogTrendChart(
                dailyLogs = dailyLogState.dailyLogs,
                language = language
            )
        }

        item {
            CycleSymptomPatternCard(
                cycles = cycleState.cycles,
                dailyLogs = dailyLogState.dailyLogs
            )
        }
    }
}

@Composable
private fun SectionHeading(
    title: String,
    subtitle: String
) {
    androidx.compose.foundation.layout.Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
