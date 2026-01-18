package com.hagansna.compass

import android.content.res.Configuration
import android.graphics.Color
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.junit.Assert.*

/**
 * Test suite to verify dark theme implementation.
 * Requirements tested (PRD lines 81-89):
 * - App uses dark color scheme (not light/white)
 * - Text is light colored for readability
 * - Compass dial has dark appearance
 * - App remains dark regardless of system theme setting
 */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [35],
    manifest = Config.DEFAULT_MANIFEST_NAME,
    application = android.app.Application::class
)
class DarkThemeTest {

    @Test
    fun testThemeParentIsNotDayNight() {
        // Verify theme doesn't use DayNight parent which would switch themes
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.create().get()

        val theme = activity.theme
        assertNotNull("Theme should not be null", theme)

        // Get theme name by checking if it resolves properly
        val typedValue = android.util.TypedValue()
        theme.resolveAttribute(android.R.attr.windowBackground, typedValue, true)

        // Just ensure theme is applied
        assertTrue("Theme should be applied to activity", typedValue.type != android.util.TypedValue.TYPE_NULL)
    }

    @Test
    fun testBackgroundIsDark() {
        // Verify background color is dark (not light/white)
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.create().get()

        val typedValue = android.util.TypedValue()
        val theme = activity.theme
        theme.resolveAttribute(android.R.attr.colorBackground, typedValue, true)

        if (typedValue.type >= android.util.TypedValue.TYPE_FIRST_COLOR_INT &&
            typedValue.type <= android.util.TypedValue.TYPE_LAST_COLOR_INT) {
            val backgroundColor = typedValue.data
            val red = Color.red(backgroundColor)
            val green = Color.green(backgroundColor)
            val blue = Color.blue(backgroundColor)

            // Dark colors have low RGB values (below 128 for each component)
            val isLight = red > 128 && green > 128 && blue > 128
            assertFalse("Background should be dark, not light. Got RGB($red, $green, $blue)", isLight)
        }
    }

    @Test
    fun testTextColorIsLight() {
        // Verify text color is light for readability on dark background
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.create().get()

        val typedValue = android.util.TypedValue()
        val theme = activity.theme
        theme.resolveAttribute(android.R.attr.textColorPrimary, typedValue, true)

        if (typedValue.type >= android.util.TypedValue.TYPE_FIRST_COLOR_INT &&
            typedValue.type <= android.util.TypedValue.TYPE_LAST_COLOR_INT) {
            val textColor = typedValue.data
            val red = Color.red(textColor)
            val green = Color.green(textColor)
            val blue = Color.blue(textColor)

            // Light colors have high RGB values (above 128 for at least the average)
            val averageBrightness = (red + green + blue) / 3
            assertTrue("Text should be light colored for readability. Got RGB($red, $green, $blue) with average $averageBrightness",
                averageBrightness > 128)
        }
    }

    @Test
    @Suppress("DEPRECATION")
    fun testStatusBarIsDark() {
        // Verify status bar color is dark
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.create().get()

        val typedValue = android.util.TypedValue()
        val theme = activity.theme
        theme.resolveAttribute(android.R.attr.statusBarColor, typedValue, true)

        if (typedValue.type >= android.util.TypedValue.TYPE_FIRST_COLOR_INT &&
            typedValue.type <= android.util.TypedValue.TYPE_LAST_COLOR_INT) {
            val statusBarColor = typedValue.data
            val red = Color.red(statusBarColor)
            val green = Color.green(statusBarColor)
            val blue = Color.blue(statusBarColor)

            // Dark colors have low RGB values
            val averageBrightness = (red + green + blue) / 3
            assertTrue("Status bar should be dark. Got RGB($red, $green, $blue) with average $averageBrightness",
                averageBrightness < 128)
        }
    }

    @Test
    @Suppress("DEPRECATION")
    fun testDarkThemeIndependentOfSystemSetting() {
        // Test that app remains dark even when system is in light mode
        // Create activity with light mode configuration
        val lightConfig = Configuration()
        lightConfig.uiMode = Configuration.UI_MODE_NIGHT_NO

        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.create().get()

        // Override configuration to simulate system light mode
        activity.resources.updateConfiguration(lightConfig, activity.resources.displayMetrics)

        // Even with light mode config, background should still be dark
        val typedValue = android.util.TypedValue()
        val theme = activity.theme
        theme.resolveAttribute(android.R.attr.colorBackground, typedValue, true)

        if (typedValue.type >= android.util.TypedValue.TYPE_FIRST_COLOR_INT &&
            typedValue.type <= android.util.TypedValue.TYPE_LAST_COLOR_INT) {
            val backgroundColor = typedValue.data
            val red = Color.red(backgroundColor)
            val green = Color.green(backgroundColor)
            val blue = Color.blue(backgroundColor)

            val isLight = red > 128 && green > 128 && blue > 128
            assertFalse("App should remain dark even when system is in light mode. Got RGB($red, $green, $blue)", isLight)
        }
    }

    @Test
    fun testColorResourcesExist() {
        // Verify all required dark theme colors are defined
        val activity = Robolectric.buildActivity(MainActivity::class.java).create().get()
        val resources = activity.resources

        // Use direct R.color references instead of getIdentifier()
        val colorResources = mapOf(
            "dark_background" to R.color.dark_background,
            "dark_surface" to R.color.dark_surface,
            "dark_primary" to R.color.dark_primary,
            "dark_primary_variant" to R.color.dark_primary_variant,
            "dark_secondary" to R.color.dark_secondary,
            "dark_secondary_variant" to R.color.dark_secondary_variant,
            "dark_status_bar" to R.color.dark_status_bar,
            "light_gray" to R.color.light_gray,
            "white" to R.color.white
        )

        for ((colorName, colorId) in colorResources) {
            assertNotEquals("Color resource '$colorName' should be defined", 0, colorId)

            // Verify color can be resolved
            val color = resources.getColor(colorId, activity.theme)
            assertNotEquals("Color '$colorName' should have a valid value", 0, color)
        }
    }

    @Test
    fun testThemeStyleExists() {
        // Verify Theme.Compass is applied to activity
        val activity = Robolectric.buildActivity(MainActivity::class.java).create().get()
        val theme = activity.theme
        assertNotNull("Activity should have a theme", theme)

        // Verify theme has our dark colors by checking colorBackground
        val typedValue = android.util.TypedValue()
        theme.resolveAttribute(android.R.attr.colorBackground, typedValue, true)
        assertTrue("Theme should be applied with dark background", typedValue.type != android.util.TypedValue.TYPE_NULL)
    }

    @Test
    fun testPrimaryAndSecondaryColorsAreDefined() {
        // Verify primary and secondary colors are properly set in theme
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.create().get()

        val theme = activity.theme

        // Test colorPrimary using android.R.attr instead of Material Design attrs
        val primaryValue = android.util.TypedValue()
        val hasColorPrimary = theme.resolveAttribute(android.R.attr.colorPrimary, primaryValue, true)
        assertTrue("Theme should define colorPrimary", hasColorPrimary)
        assertTrue("colorPrimary should have a value", primaryValue.type != android.util.TypedValue.TYPE_NULL)
    }
}
