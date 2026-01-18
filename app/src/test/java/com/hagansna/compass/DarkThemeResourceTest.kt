package com.hagansna.compass

import org.junit.Test
import org.junit.Assert.*
import java.io.File

/**
 * Test suite to verify dark theme resource files exist and are properly configured.
 * Requirements tested (PRD lines 81-89):
 * - App uses dark color scheme (not light/white)
 * - Theme configuration is set to dark mode
 * - Required color resources are defined
 */
class DarkThemeResourceTest {

    private val projectRoot = File(System.getProperty("user.dir") ?: ".")
    private val resDir: File by lazy {
        // Try to find the res directory - could be in app/src/main/res or src/main/res
        val appResDir = File(projectRoot, "app/src/main/res")
        val srcResDir = File(projectRoot, "src/main/res")
        when {
            appResDir.exists() -> appResDir
            srcResDir.exists() -> srcResDir
            else -> {
                // We might be running from the app directory already
                val localResDir = File(projectRoot, "../src/main/res")
                if (localResDir.exists()) localResDir else appResDir
            }
        }
    }

    @Test
    fun testThemeXmlExists() {
        val themesFile = File(resDir, "values/themes.xml")
        assertTrue("themes.xml should exist at ${themesFile.path}", themesFile.exists())
        assertTrue("themes.xml should be readable", themesFile.canRead())
    }

    @Test
    fun testThemeUsesMaterialComponentsNotDayNight() {
        val themesFile = File(resDir, "values/themes.xml")
        val content = themesFile.readText()

        // Verify it doesn't use DayNight theme which switches between light/dark
        assertFalse(
            "Theme should not use DayNight parent (which switches themes based on system setting)",
            content.contains("Theme.MaterialComponents.DayNight")
        )

        // Verify it uses a Material Components theme
        assertTrue(
            "Theme should use MaterialComponents theme",
            content.contains("Theme.MaterialComponents")
        )
    }

    @Test
    fun testDarkThemeColorsAreDefined() {
        val colorsFile = File(resDir, "values/colors.xml")
        assertTrue("colors.xml should exist", colorsFile.exists())

        val content = colorsFile.readText()

        // Verify dark theme colors are defined
        val requiredColors = listOf(
            "dark_background",
            "dark_surface",
            "dark_primary",
            "dark_primary_variant",
            "dark_secondary",
            "dark_secondary_variant",
            "dark_status_bar",
            "white"
        )

        for (colorName in requiredColors) {
            assertTrue(
                "Color '$colorName' should be defined in colors.xml",
                content.contains("name=\"$colorName\"")
            )
        }
    }

    @Test
    fun testBackgroundColorIsDark() {
        val colorsFile = File(resDir, "values/colors.xml")
        val content = colorsFile.readText()

        // Extract dark_background color value
        val backgroundPattern = """name="dark_background"[^>]*>([^<]+)<""".toRegex()
        val match = backgroundPattern.find(content)
        assertNotNull("dark_background color should be defined", match)

        val colorValue = match!!.groupValues[1].trim()
        assertTrue("Background color should be in #AARRGGBB or #RRGGBB format",
            colorValue.matches("""#[0-9A-Fa-f]{6,8}""".toRegex()))

        // Extract RGB values and verify they're dark (low values)
        val hexColor = colorValue.removePrefix("#")
        val rgb = if (hexColor.length == 8) hexColor.substring(2) else hexColor

        val red = rgb.substring(0, 2).toInt(16)
        val green = rgb.substring(2, 4).toInt(16)
        val blue = rgb.substring(4, 6).toInt(16)

        val averageBrightness = (red + green + blue) / 3
        assertTrue(
            "Background should be dark (RGB average < 50). Got RGB($red, $green, $blue) with average $averageBrightness",
            averageBrightness < 50
        )
    }

    @Test
    fun testTextColorIsLight() {
        val colorsFile = File(resDir, "values/colors.xml")
        val content = colorsFile.readText()

        // Extract white color value for text
        val whitePattern = """name="white"[^>]*>([^<]+)<""".toRegex()
        val match = whitePattern.find(content)
        assertNotNull("white color should be defined for text", match)

        val colorValue = match!!.groupValues[1].trim()
        assertTrue("Text color should be in #AARRGGBB or #RRGGBB format",
            colorValue.matches("""#[0-9A-Fa-f]{6,8}""".toRegex()))

        // Extract RGB values and verify they're light (high values)
        val hexColor = colorValue.removePrefix("#")
        val rgb = if (hexColor.length == 8) hexColor.substring(2) else hexColor

        val red = rgb.substring(0, 2).toInt(16)
        val green = rgb.substring(2, 4).toInt(16)
        val blue = rgb.substring(4, 6).toInt(16)

        val averageBrightness = (red + green + blue) / 3
        assertTrue(
            "Text color (white) should be light (RGB average > 200). Got RGB($red, $green, $blue) with average $averageBrightness",
            averageBrightness > 200
        )
    }

    @Test
    fun testThemeSetsDarkBackground() {
        val themesFile = File(resDir, "values/themes.xml")
        val content = themesFile.readText()

        // Verify theme references dark_background color
        assertTrue(
            "Theme should set android:colorBackground to dark_background",
            content.contains("android:colorBackground") && content.contains("@color/dark_background")
        )
    }

    @Test
    fun testThemeSetsLightTextColor() {
        val themesFile = File(resDir, "values/themes.xml")
        val content = themesFile.readText()

        // Verify theme sets text colors to light values
        assertTrue(
            "Theme should set textColorPrimary to white for readability",
            content.contains("android:textColorPrimary") && content.contains("@color/white")
        )
    }

    @Test
    fun testNightThemeVariantDoesNotExist() {
        val nightThemesFile = File(resDir, "values-night/themes.xml")

        // Verify night theme variant doesn't exist since we want dark theme only
        assertFalse(
            "values-night/themes.xml should not exist (app should remain dark regardless of system theme)",
            nightThemesFile.exists()
        )
    }

    @Test
    fun testStatusBarIsDark() {
        val themesFile = File(resDir, "values/themes.xml")
        val content = themesFile.readText()

        // Verify status bar is set to dark color
        assertTrue(
            "Theme should set statusBarColor",
            content.contains("android:statusBarColor")
        )

        assertTrue(
            "Status bar should use dark color",
            content.contains("@color/dark_status_bar") || content.contains("?attr/colorPrimaryVariant")
        )
    }
}
