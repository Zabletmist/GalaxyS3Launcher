package com.zabletmist.galaxys3launcher.core

import java.util.Locale

/**
 * Lógica independiente de Android. Este módulo debe poder compilarse y probarse
 * con Kotlin/JVM sin Android SDK ni clases de la aplicación.
 */
object LauncherLogic {
    fun isUpwardSwipe(startY: Float, endY: Float, threshold: Float): Boolean {
        return startY - endY > threshold
    }

    fun normalizeForSearch(value: String, locale: Locale = Locale.getDefault()): String {
        return value.trim().lowercase(locale)
    }

    fun matchesNormalizedApp(normalizedLabel: String, normalizedQuery: String): Boolean {
        return normalizedQuery.isEmpty() || normalizedLabel.contains(normalizedQuery)
    }

    fun matchesApp(
        label: String,
        query: String,
        locale: Locale = Locale.getDefault()
    ): Boolean {
        return matchesNormalizedApp(
            normalizeForSearch(label, locale),
            normalizeForSearch(query, locale)
        )
    }
}
