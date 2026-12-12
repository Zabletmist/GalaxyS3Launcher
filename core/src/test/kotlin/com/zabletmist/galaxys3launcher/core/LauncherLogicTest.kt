package com.zabletmist.galaxys3launcher.core

import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LauncherLogicTest {
    @Test
    fun upwardSwipeMustExceedThreshold() {
        assertTrue(LauncherLogic.isUpwardSwipe(100f, 20f, 72f))
        assertFalse(LauncherLogic.isUpwardSwipe(100f, 28f, 72f))
        assertFalse(LauncherLogic.isUpwardSwipe(20f, 100f, 72f))
    }

    @Test
    fun searchNormalizationTrimsAndIgnoresCase() {
        assertEquals("calculadora", LauncherLogic.normalizeForSearch("  CALCULADORA  ", Locale.ROOT))
    }

    @Test
    fun appSearchIsCaseInsensitive() {
        val label = LauncherLogic.normalizeForSearch("Calculadora", Locale.ROOT)
        val query = LauncherLogic.normalizeForSearch("CALC", Locale.ROOT)
        assertTrue(LauncherLogic.matchesNormalizedApp(label, query))
        assertFalse(LauncherLogic.matchesNormalizedApp(label, "reloj"))
    }

    @Test
    fun blankSearchMatchesEveryApp() {
        assertTrue(LauncherLogic.matchesApp("Calculadora", "   ", Locale.ROOT))
        assertTrue(LauncherLogic.matchesNormalizedApp("calculadora", ""))
    }
}
