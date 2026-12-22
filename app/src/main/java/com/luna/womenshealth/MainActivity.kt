package com.luna.womenshealth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.luna.womenshealth.feature.cycle.CycleDashboardScreen
import com.luna.womenshealth.feature.cycle.CycleViewModel
import com.luna.womenshealth.ui.theme.LunaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var cycleViewModel: CycleViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        cycleViewModel = ViewModelProvider(this)[CycleViewModel::class.java]

        enableEdgeToEdge()

        setContent {
            LunaTheme {
                CycleDashboardScreen(
                    viewModel = cycleViewModel
                )
            }
        }
    }
}