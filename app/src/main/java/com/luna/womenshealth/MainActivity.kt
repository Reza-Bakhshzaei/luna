package com.luna.womenshealth

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import com.luna.womenshealth.core.localization.AppLanguage
import com.luna.womenshealth.core.navigation.LunaNavHost
import com.luna.womenshealth.core.preferences.LunaPreferences
import com.luna.womenshealth.core.preferences.LunaThemeMode
import com.luna.womenshealth.feature.cycle.CycleViewModel
import com.luna.womenshealth.feature.dailylog.DailyLogViewModel
import com.luna.womenshealth.feature.pregnancy.PregnancyAppointmentViewModel
import com.luna.womenshealth.feature.pregnancy.PregnancyViewModel
import com.luna.womenshealth.ui.theme.LunaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var cycleViewModel: CycleViewModel
    private lateinit var dailyLogViewModel: DailyLogViewModel
    private lateinit var pregnancyViewModel: PregnancyViewModel

    private lateinit var pregnancyAppointmentViewModel: PregnancyAppointmentViewModel

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        cycleViewModel =
            ViewModelProvider(this)[CycleViewModel::class.java]

        dailyLogViewModel =
            ViewModelProvider(this)[DailyLogViewModel::class.java]

        pregnancyViewModel =
            ViewModelProvider(this)[PregnancyViewModel::class.java]

        pregnancyAppointmentViewModel =
            ViewModelProvider(this)[PregnancyAppointmentViewModel::class.java]

        enableEdgeToEdge()

        setContent {
            val preferences = remember {
                LunaPreferences(applicationContext)
            }

            var userName by remember {
                mutableStateOf(preferences.getUserName())
            }

            var themeMode by remember {
                mutableStateOf(preferences.getThemeMode())
            }

            val systemDarkTheme = isSystemInDarkTheme()

            val darkTheme = when (themeMode) {
                LunaThemeMode.SYSTEM -> systemDarkTheme
                LunaThemeMode.LIGHT -> false
                LunaThemeMode.DARK -> true
            }

            LunaTheme(darkTheme = darkTheme) {
                LunaNavHost(
                    cycleViewModel = cycleViewModel,
                    dailyLogViewModel = dailyLogViewModel,
                    pregnancyViewModel = pregnancyViewModel,
                    language = AppLanguage.getLanguage(this),
                    userName = userName,
                    themeMode = themeMode,
                    pregnancyAppointmentViewModel = pregnancyAppointmentViewModel,
                    onUserNameChange = { newName ->
                        preferences.saveUserName(newName)
                        userName = newName
                    },
                    onThemeModeChange = { newMode ->
                        preferences.saveThemeMode(newMode)
                        themeMode = newMode
                    }
                )
            }
        }
    }
}