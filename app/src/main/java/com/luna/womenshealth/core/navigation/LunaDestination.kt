package com.luna.womenshealth.core.navigation

import androidx.annotation.StringRes
import com.luna.womenshealth.R

sealed class LunaDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: String
) {
    data object Home : LunaDestination(
        route = "home",
        labelRes = R.string.nav_home,
        icon = "⌂"
    )

    data object Calendar : LunaDestination(
        route = "calendar",
        labelRes = R.string.nav_calendar,
        icon = "▦"
    )

    data object Journal : LunaDestination(
        route = "journal",
        labelRes = R.string.nav_journal,
        icon = "♡"
    )

    data object Insights : LunaDestination(
        route = "insights",
        labelRes = R.string.nav_insights,
        icon = "▥"
    )

    data object Settings : LunaDestination(
        route = "settings",
        labelRes = R.string.nav_settings,
        icon = "⚙"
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