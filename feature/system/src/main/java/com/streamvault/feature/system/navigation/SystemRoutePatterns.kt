package com.streamvault.feature.system.navigation

object SystemRoutePatterns {
    const val WELCOME = "welcome"
    const val DOWNLOADS = "downloads"
}

internal fun systemGraphRoutes(): List<String> = listOf(
    SystemRoutePatterns.WELCOME,
    SystemRoutePatterns.DOWNLOADS,
)
