package com.hagansna.compass

import android.content.pm.ActivityInfo
import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.junit.Assert.*

/**
 * Test suite to verify portrait orientation requirement
 * PRD Reference: Orientation category, lines 236-245
 *
 * Requirement: Portrait orientation only (app doesn't rotate to landscape)
 *
 * Verification steps:
 * 1. Check AndroidManifest has screenOrientation='portrait'
 * 2. Verify MainActivity is locked to portrait mode
 * 3. Ensure orientation setting prevents landscape rotation
 */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [35],
    manifest = Config.DEFAULT_MANIFEST_NAME,
    application = android.app.Application::class
)
class PortraitOrientationTest {

    @Test
    fun testMainActivityHasPortraitOrientation() {
        // Build activity first to ensure it's registered
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.create().get()

        // Check activity info from the activity controller
        val activityInfo = activity.packageManager.getActivityInfo(
            activity.componentName,
            0
        )

        assertNotNull("MainActivity should be declared", activityInfo)
        assertEquals(
            "MainActivity should have screenOrientation set to portrait",
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            activityInfo.screenOrientation
        )
    }

    @Test
    fun testMainActivityOrientationLockedInActivityInstance() {
        // Create MainActivity instance using Robolectric
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.create().start().resume().get()

        // Get activity info from package manager
        val activityInfo = activity.packageManager.getActivityInfo(
            activity.componentName,
            0
        )

        assertEquals(
            "MainActivity requested orientation should be portrait at runtime",
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            activityInfo.screenOrientation
        )
    }

    @Test
    fun testPortraitOrientationValueCorrect() {
        // Verify that SCREEN_ORIENTATION_PORTRAIT has the expected constant value
        // This is 1 in the Android framework
        assertEquals(
            "SCREEN_ORIENTATION_PORTRAIT constant should equal 1",
            1,
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        )
    }

    @Test
    fun testActivityDoesNotUseLandscapeOrientation() {
        // Build activity first to ensure it's registered
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.create().get()

        val activityInfo = activity.packageManager.getActivityInfo(
            activity.componentName,
            0
        )

        assertNotNull("MainActivity should be declared", activityInfo)

        // Verify it's not landscape or sensor-based orientations
        assertTrue(
            "MainActivity should not use any landscape orientation modes",
            activityInfo.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE &&
            activityInfo.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE &&
            activityInfo.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE &&
            activityInfo.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
        )
    }

    @Test
    fun testActivityDoesNotUseUnspecifiedOrientation() {
        // Build activity first to ensure it's registered
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.create().get()

        val activityInfo = activity.packageManager.getActivityInfo(
            activity.componentName,
            0
        )

        assertNotNull("MainActivity should be declared", activityInfo)

        // Verify orientation is explicitly set (not unspecified or sensor-based)
        assertTrue(
            "MainActivity should have explicit portrait orientation, not unspecified or sensor-based",
            activityInfo.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED &&
            activityInfo.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_SENSOR &&
            activityInfo.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_USER
        )
    }
}
