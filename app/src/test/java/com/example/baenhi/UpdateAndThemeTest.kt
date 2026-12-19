package com.example.baenhi

import com.example.baenhi.data.update.compareVersions
import com.example.baenhi.ui.theme.isDarkThemeMode
import com.example.baenhi.ui.theme.resolveAppColors
import org.junit.Assert.*
import org.junit.Test

/** GitHub version comparison and light-red / dark-red theme resolution. */
class UpdateAndThemeTest {

    @Test fun versionComparisonHandlesTagsAndPadding() {
        assertTrue(compareVersions("v2.3", "2.2") > 0)
        assertEquals(0, compareVersions("v2.2", "2.2.0"))
        assertTrue(compareVersions("2.2", "2.2.1") < 0)
        assertTrue(compareVersions("2.10", "2.9") > 0)
        assertTrue(compareVersions("3.0.0-rc1", "2.9.9") > 0)
        assertEquals(0, compareVersions("V1.0.0+5", "1.0"))
    }

    @Test fun onlyLightRedAndDarkRedExist() {
        val light = resolveAppColors("light", systemDark = true)
        val dark = resolveAppColors("dark", systemDark = false)
        assertFalse(light.isDark)
        assertTrue(dark.isDark)
        assertTrue("surfaces must differ", light.screenBg != dark.screenBg)
        assertTrue("accent must differ", light.primary != dark.primary)
        assertEquals(3, light.headerGradientColors.size)
        assertEquals(3, dark.headerGradientColors.size)
        assertEquals("onHeaderPrimary must be opaque", 1f, dark.onHeaderPrimary.alpha, 0.001f)
        // Dark mode background is the neutral #181819 the user picked.
        val bg = dark.screenBg
        assertEquals(0x18, (bg.red * 255).toInt())
        assertEquals(0x18, (bg.green * 255).toInt())
        assertEquals(0x19, (bg.blue * 255).toInt())
    }

    @Test fun legacyColourValuesResolveByLightDarkPartOnly() {
        // Older versions stored "<family>:<mode>"; the family is gone, but the
        // user's light/dark choice must survive the update untouched.
        assertTrue(resolveAppColors("violet:dark", systemDark = false).isDark)
        assertFalse(resolveAppColors("violet:light", systemDark = true).isDark)
        assertTrue(resolveAppColors("green:system", systemDark = true).isDark)
        assertFalse(resolveAppColors("red:system", systemDark = false).isDark)
        assertTrue(resolveAppColors("black", systemDark = false).isDark)
        assertFalse(resolveAppColors("white", systemDark = true).isDark)
        // A legacy family that is now a theme colour migrates to that
        // colour; an unknown family falls back to the default red.
        assertEquals(
            resolveAppColors("light", systemDark = false, themeAccent = "blue").primary,
            resolveAppColors("blue:light", systemDark = true).primary
        )
        assertEquals(
            resolveAppColors("dark", systemDark = true).primary,
            resolveAppColors("amber:dark", systemDark = false).primary
        )
        // Accent is independent of mode: same colour, both modes.
        assertFalse(resolveAppColors("light", false, themeAccent = "teal").isDark)
        assertTrue(resolveAppColors("dark", false, themeAccent = "teal").isDark)
        assertTrue(
            resolveAppColors("light", false, themeAccent = "teal").primary !=
                resolveAppColors("light", false).primary
        )
    }

    @Test fun legacyKeysStillWork() {
        assertTrue(resolveAppColors("system", systemDark = true).isDark)
        assertFalse(resolveAppColors("system", systemDark = false).isDark)
        assertTrue(resolveAppColors("dark", systemDark = false).isDark)
        assertFalse(resolveAppColors("light", systemDark = true).isDark)
        assertTrue(isDarkThemeMode("dark", systemDark = false))
        assertFalse(isDarkThemeMode("light", systemDark = true))
    }
}
