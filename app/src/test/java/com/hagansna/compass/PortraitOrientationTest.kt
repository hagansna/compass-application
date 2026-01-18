package com.hagansna.compass

import android.content.pm.ActivityInfo
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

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
@Config(sdk = [Build.VERSION_CODES.P])
class PortraitOrientationTest {

    @Test
    fun testMainActivityHasPortraitOrientation() {
        // Get the application context
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val packageManager = context.packageManager
        val packageName = context.packageName

        // Get package info with activity metadata
        val packageInfo = packageManager.getPackageInfo(
            packageName,
            android.content.pm.PackageManager.GET_ACTIVITIES
        )

        // Find MainActivity in the list of activities
        val mainActivity = packageInfo.activities?.find {
            it.name == "com.hagansna.compass.MainActivity"
        }

        assertNotNull(mainActivity, "MainActivity should be declared in AndroidManifest.xml")

        // Verify screenOrientation is set to portrait
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            mainActivity.screenOrientation,
            "MainActivity should have screenOrientation set to portrait"
        )
    }

    @Test
    fun testMainActivityOrientationLockedInActivityInstance() {
        // Create MainActivity instance using Robolectric
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.create().start().resume().get()

        // Verify the activity's requested orientation is portrait
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            activity.requestedOrientation,
            "MainActivity requested orientation should be portrait at runtime"
        )
    }

    @Test
    fun testPortraitOrientationValueCorrect() {
        // Verify that SCREEN_ORIENTATION_PORTRAIT has the expected constant value
        // This is 1 in the Android framework
        assertEquals(
            1,
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            "SCREEN_ORIENTATION_PORTRAIT constant should equal 1"
        )
    }

    @Test
    fun testActivityDoesNotUseLandscapeOrientation() {
        // Get the application context
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val packageManager = context.packageManager
        val packageName = context.packageName

        // Get package info with activity metadata
        val packageInfo = packageManager.getPackageInfo(
            packageName,
            android.content.pm.PackageManager.GET_ACTIVITIES
        )

        // Find MainActivity
        val mainActivity = packageInfo.activities?.find {
            it.name == "com.hagansna.compass.MainActivity"
        }

        assertNotNull(mainActivity, "MainActivity should be declared in AndroidManifest.xml")

        // Verify it's not landscape or sensor-based orientations
        assertTrue(
            mainActivity.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE &&
            mainActivity.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE &&
            mainActivity.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE &&
            mainActivity.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE,
            "MainActivity should not use any landscape orientation modes"
        )
    }

    @Test
    fun testActivityDoesNotUseUnspecifiedOrientation() {
        // Get the application context
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val packageManager = context.packageManager
        val packageName = context.packageName

        // Get package info with activity metadata
        val packageInfo = packageManager.getPackageInfo(
            packageName,
            android.content.pm.PackageManager.GET_ACTIVITIES
        )

        // Find MainActivity
        val mainActivity = packageInfo.activities?.find {
            it.name == "com.hagansna.compass.MainActivity"
        }

        assertNotNull(mainActivity, "MainActivity should be declared in AndroidManifest.xml")

        // Verify orientation is explicitly set (not unspecified or sensor-based)
        assertTrue(
            mainActivity.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED &&
            mainActivity.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_SENSOR &&
            mainActivity.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_USER,
            "MainActivity should have explicit portrait orientation, not unspecified or sensor-based"
        )
    }
}
