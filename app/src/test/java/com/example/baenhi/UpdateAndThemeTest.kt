package com.example.baenhi

import com.example.baenhi.data.update.compareVersions
import com.example.baenhi.ui.theme.ThemeFamily
import com.example.baenhi.ui.theme.appColorsFor
import com.example.baenhi.ui.theme.isForceDarkTheme
import com.example.baenhi.ui.theme.isForceLightTheme
import com.example.baenhi.ui.theme.resolveAppColors
import org.junit.Assert.*
import org.junit.Test

/** Round-3 logic: GitHub version comparison and theme-family resolution. */
class UpdateAndThemeTest {

    @Test fun versionComparisonHandlesTagsAndPadding() {
        assertTrue(compareVersions("v2.3", "2.2") > 0)
        assertEquals(0, compareVersions("v2.2", "2.2.0"))
        assertTrue(compareVersions("2.2", "2.2.1") < 0)
        assertTrue(compareVersions("2.10", "2.9") > 0)
        assertTrue(compareVersions("3.0.0-rc1", "2.9.9") > 0)
        assertEquals(0, compareVersions("V1.0.0+5", "1.0"))
    }

    @Test fun everyThemeFamilyResolvesToTokens() {
        ThemeFamily.entries.forEach { family ->
            val light = appColorsFor(family.key, isDark = false)
            val dark = appColorsFor(family.key, isDark = true)
            // "black" (AMOLED) is always dark and "white" is always light; the rest follow the flag.
            when (family.key) {
                "black" -> { assertTrue(light.isDark); assertTrue(dark.isDark) }
                "white" -> { assertFalse(light.isDark); assertFalse(dark.isDark) }
                else -> { assertFalse("light bg for ${family.key}", light.isDark); assertTrue("dark bg for ${family.key}", dark.isDark) }
            }
            assertEquals("green must differ per family", family.key == "green", light.green == appColorsFor("green", false).green)
            // "white" is a forced-light family (like "black" being forced-dark), so only
            // the families that honour the flag are compared for a surface difference.
            if (family.key !in setOf("black", "white")) {
                assertTrue("surfaces must differ for ${family.key}", light.screenBg != dark.screenBg)
            }
            assertEquals(3, dark.headerGradientColors.size)
            assertEquals("onHeaderPrimary must be opaque", 1f, dark.onHeaderPrimary.alpha, 0.001f)
        }
    }

    @Test fun amoledAndWhiteAreForced() {
        assertTrue(appColorsFor("black", isDark = true).screenBg == androidx.compose.ui.graphics.Color.Black)
        assertTrue(appColorsFor("black", isDark = false).isDark) // AMOLED always dark
        assertFalse(isForceDarkTheme("white"))
        assertTrue(isForceLightTheme("white"))
        assertTrue(resolveAppColors("white", systemDark = true).isDark.not())
    }

    @Test fun legacyKeysStillWork() {
        assertTrue(resolveAppColors("system", systemDark = true).isDark)
        assertFalse(resolveAppColors("system", systemDark = false).isDark)
        assertTrue(resolveAppColors("dark", systemDark = false).isDark)
        assertFalse(resolveAppColors("light", systemDark = true).isDark)
    }

    @Test fun familyModeSuffixOverridesSystem() {
        assertTrue(resolveAppColors("violet:dark", systemDark = false).isDark)
        assertFalse(resolveAppColors("violet:light", systemDark = true).isDark)
        assertTrue(resolveAppColors("violet:system", systemDark = true).isDark)
        assertFalse(resolveAppColors("violet", systemDark = false).isDark)
        assertEquals(ThemeFamily.VIOLET, ThemeFamily.fromKey("violet"))
        assertNull(ThemeFamily.fromKey("pink"))
    }
}
