package com.luna.womenshealth

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.luna.womenshealth.core.localization.AppLanguage
import com.luna.womenshealth.core.navigation.LunaNavHost
import com.luna.womenshealth.feature.cycle.CycleViewModel
import com.luna.womenshealth.feature.dailylog.DailyLogViewModel
import com.luna.womenshealth.ui.theme.LunaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var cycleViewModel: CycleViewModel
    private lateinit var dailyLogViewModel: DailyLogViewModel

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(
            AppLanguage.wrap(newBase)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        cycleViewModel =
            ViewModelProvider(this)[CycleViewModel::class.java]

        dailyLogViewModel =
            ViewModelProvider(this)[DailyLogViewModel::class.java]

        enableEdgeToEdge()

        setContent {
            LunaTheme {
                LunaNavHost(
                    cycleViewModel = cycleViewModel,
                    dailyLogViewModel = dailyLogViewModel,
                    language = AppLanguage.getLanguage(this)
                )
            }
        }
    }
}