package com.luna.womenshealth.core.navigation

import androidx.annotation.StringRes
import com.luna.womenshealth.R

sealed class LunaDestination(
    val route: String,
    @StringRes val labelRes: Int
) {
    data object Home : LunaDestination(
        route = "home",
        labelRes = R.string.nav_home,
    )

    data object Calendar : LunaDestination(
        route = "calendar",
        labelRes = R.string.nav_calendar,
    )

    data object Journal : LunaDestination(
        route = "journal",
        labelRes = R.string.nav_journal,
    )

    data object Insights : LunaDestination(
        route = "insights",
        labelRes = R.string.nav_insights,
    )

    data object Settings : LunaDestination(
        route = "settings",
        labelRes = R.string.nav_settings,
    )

    companion object {
        val bottomNavigationItems = listOf(
            Home,
            Calendar,
            Journal,
            Insights,
            Settings
        )
    }
}