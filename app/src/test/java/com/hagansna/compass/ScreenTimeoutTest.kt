package com.hagansna.compass

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.view.WindowManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSensor
import java.io.File

/**
 * Test suite to verify that the app follows default screen timeout behavior.
 * The app should NOT force the screen to stay on - it should allow the device's
 * screen timeout settings to control when the screen dims and turns off.
 *
 * PRD Requirement (lines 249-257):
 * - Default screen timeout behavior (screen can turn off)
 * - Verify app doesn't force screen to stay on
 * - No WAKE_LOCK or FLAG_KEEP_SCREEN_ON
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ScreenTimeoutTest {

    /**
     * Test 1: Verify WAKE_LOCK permission is NOT declared in manifest.
     * The app should not request WAKE_LOCK permission as it doesn't need to keep screen on.
     */
    @Test
    fun testWakeLockPermissionNotDeclared() {
        val manifestFile = File("app/src/main/AndroidManifest.xml")

        if (manifestFile.exists()) {
            val manifestContent = manifestFile.readText()

            // Assert WAKE_LOCK permission is NOT in manifest
            assertFalse(
                "WAKE_LOCK permission should not be declared in manifest",
                manifestContent.contains("android.permission.WAKE_LOCK") ||
                manifestContent.contains("WAKE_LOCK")
            )
        }
    }

    /**
     * Test 2: Verify MainActivity window does NOT have FLAG_KEEP_SCREEN_ON set.
     * The app should not prevent screen timeout by keeping the screen on.
     */
    @Test
    fun testMainActivityDoesNotKeepScreenOn() {
        // Create mock sensors to prevent activity finish
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val shadowSensorManager = shadowOf(sensorManager)

        shadowSensorManager.addSensor(
            ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER)
        )
        shadowSensorManager.addSensor(
            ShadowSensor.newInstance(Sensor.TYPE_MAGNETIC_FIELD)
        )

        // Create activity
        val controller = Robolectric.buildActivity(MainActivity::class.java)
        controller.create().start().resume()
        val activity = controller.get()

        // Get window flags
        val window = activity.window
        val flags = window.attributes.flags

        // Assert FLAG_KEEP_SCREEN_ON is NOT set
        val hasKeepScreenOn = (flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0
        assertFalse(
            "MainActivity window should not have FLAG_KEEP_SCREEN_ON set",
            hasKeepScreenOn
        )
    }

    /**
     * Test 3: Verify MainActivity does not add FLAG_KEEP_SCREEN_ON flag at runtime.
     * Check that the window flags don't include keep screen on during activity lifecycle.
     */
    @Test
    fun testMainActivityDoesNotAddKeepScreenOnFlag() {
        // Create mock sensors
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val shadowSensorManager = shadowOf(sensorManager)

        shadowSensorManager.addSensor(
            ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER)
        )
        shadowSensorManager.addSensor(
            ShadowSensor.newInstance(Sensor.TYPE_MAGNETIC_FIELD)
        )

        // Create activity and go through lifecycle
        val controller = Robolectric.buildActivity(MainActivity::class.java)
        controller.create()

        // Check flags after onCreate
        var flags = controller.get().window.attributes.flags
        var hasKeepScreenOn = (flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0
        assertFalse("FLAG_KEEP_SCREEN_ON should not be set after onCreate", hasKeepScreenOn)

        controller.start().resume()

        // Check flags after onResume
        flags = controller.get().window.attributes.flags
        hasKeepScreenOn = (flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0
        assertFalse("FLAG_KEEP_SCREEN_ON should not be set after onResume", hasKeepScreenOn)
    }

    /**
     * Test 4: Verify MainActivity source code does not contain window.addFlags with FLAG_KEEP_SCREEN_ON.
     * This is a code inspection test to ensure the flag is not added programmatically.
     */
    @Test
    fun testMainActivitySourceDoesNotSetKeepScreenOn() {
        // Read MainActivity source file
        val mainActivityFile = java.io.File("app/src/main/java/com/hagansna/compass/MainActivity.kt")

        // Only run this test if source file is accessible (it won't be in CI)
        if (mainActivityFile.exists()) {
            val sourceCode = mainActivityFile.readText()

            // Assert source code does not contain FLAG_KEEP_SCREEN_ON
            assertFalse(
                "MainActivity source should not contain FLAG_KEEP_SCREEN_ON",
                sourceCode.contains("FLAG_KEEP_SCREEN_ON")
            )

            // Assert source code does not contain window.addFlags(...KEEP_SCREEN_ON...)
            assertFalse(
                "MainActivity source should not call window.addFlags with keep screen on",
                sourceCode.contains("window.addFlags") && sourceCode.contains("KEEP_SCREEN_ON")
            )
        }
    }

    /**
     * Test 5: Verify AndroidManifest.xml does not contain android:keepScreenOn="true" attribute.
     * The manifest should not configure the activity to keep screen on.
     */
    @Test
    fun testManifestDoesNotHaveKeepScreenOnAttribute() {
        val manifestFile = java.io.File("app/src/main/AndroidManifest.xml")

        // Only run if manifest is accessible
        if (manifestFile.exists()) {
            val manifestContent = manifestFile.readText()

            // Assert manifest does not contain keepScreenOn="true"
            assertFalse(
                "AndroidManifest should not contain android:keepScreenOn=\"true\"",
                manifestContent.contains("android:keepScreenOn=\"true\"") ||
                manifestContent.contains("keepScreenOn=\"true\"")
            )
        }
    }

    /**
     * Test 6: Verify MainActivity does not use PowerManager with WAKE_LOCK.
     * The app should not acquire wake locks to prevent screen timeout.
     */
    @Test
    fun testMainActivityDoesNotUsePowerManagerWakeLock() {
        val mainActivityFile = java.io.File("app/src/main/java/com/hagansna/compass/MainActivity.kt")

        if (mainActivityFile.exists()) {
            val sourceCode = mainActivityFile.readText()

            // Assert source code does not contain PowerManager
            assertFalse(
                "MainActivity should not use PowerManager",
                sourceCode.contains("PowerManager")
            )

            // Assert source code does not contain WAKE_LOCK
            assertFalse(
                "MainActivity should not use WAKE_LOCK",
                sourceCode.contains("WAKE_LOCK") || sourceCode.contains("WakeLock")
            )

            // Assert source code does not acquire wake locks
            assertFalse(
                "MainActivity should not acquire wake locks",
                sourceCode.contains("newWakeLock") || sourceCode.contains("acquire()")
            )
        }
    }

    /**
     * Test 7: Verify window layout params do not have keepScreenOn set to true.
     * Check the window's view hierarchy to ensure no views have keepScreenOn enabled.
     */
    @Test
    fun testWindowLayoutParamsDoNotKeepScreenOn() {
        // Create mock sensors
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val shadowSensorManager = shadowOf(sensorManager)

        shadowSensorManager.addSensor(
            ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER)
        )
        shadowSensorManager.addSensor(
            ShadowSensor.newInstance(Sensor.TYPE_MAGNETIC_FIELD)
        )

        // Create activity
        val controller = Robolectric.buildActivity(MainActivity::class.java)
        controller.create().start().resume()
        val activity = controller.get()

        // Get window layout params
        val layoutParams = activity.window.attributes

        // Verify keepScreenOn flag is not set in layout params
        val keepScreenOnValue = (layoutParams.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        assertEquals(
            "Window layout params should not have keepScreenOn flag set",
            0,
            keepScreenOnValue
        )
    }

    /**
     * Test 8: Verify activity allows screen timeout by checking window flags mask.
     * The absence of FLAG_KEEP_SCREEN_ON means screen timeout will work normally.
     */
    @Test
    fun testActivityAllowsScreenTimeout() {
        // Create mock sensors
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val shadowSensorManager = shadowOf(sensorManager)

        shadowSensorManager.addSensor(
            ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER)
        )
        shadowSensorManager.addSensor(
            ShadowSensor.newInstance(Sensor.TYPE_MAGNETIC_FIELD)
        )

        // Create activity
        val controller = Robolectric.buildActivity(MainActivity::class.java)
        controller.create().start().resume()
        val activity = controller.get()

        // Get all window flags
        val allFlags = activity.window.attributes.flags

        // Create expected flags (without FLAG_KEEP_SCREEN_ON)
        // We expect all flags EXCEPT keep screen on
        val flagsWithKeepScreenOn = allFlags or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON

        // If FLAG_KEEP_SCREEN_ON was already set, these would be equal
        // If it wasn't set, they would be different
        val keepScreenOnNotSet = (allFlags != flagsWithKeepScreenOn)

        assertTrue(
            "Activity should allow screen timeout (FLAG_KEEP_SCREEN_ON should not be set)",
            keepScreenOnNotSet
        )
    }

    /**
     * Test 9: Comprehensive check - verify no screen timeout prevention mechanisms are used.
     * This test ensures the app uses default Android screen timeout behavior.
     */
    @Test
    fun testNoScreenTimeoutPreventionMechanisms() {
        // Check manifest for WAKE_LOCK permission
        val manifestFile = File("app/src/main/AndroidManifest.xml")
        if (manifestFile.exists()) {
            val manifestContent = manifestFile.readText()
            assertFalse(
                "No WAKE_LOCK permission in manifest",
                manifestContent.contains("android.permission.WAKE_LOCK")
            )
        }

        // Create activity with mock sensors
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val shadowSensorManager = shadowOf(sensorManager)

        shadowSensorManager.addSensor(
            ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER)
        )
        shadowSensorManager.addSensor(
            ShadowSensor.newInstance(Sensor.TYPE_MAGNETIC_FIELD)
        )

        val controller = Robolectric.buildActivity(MainActivity::class.java)
        controller.create().start().resume()
        val activity = controller.get()

        // Check window flags
        val flags = activity.window.attributes.flags
        val hasKeepScreenOn = (flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0
        assertFalse("No FLAG_KEEP_SCREEN_ON in window", hasKeepScreenOn)

        // Verify source code doesn't contain screen timeout prevention code
        val mainActivityFile = File("app/src/main/java/com/hagansna/compass/MainActivity.kt")
        if (mainActivityFile.exists()) {
            val sourceCode = mainActivityFile.readText()
            assertFalse("No FLAG_KEEP_SCREEN_ON in source", sourceCode.contains("FLAG_KEEP_SCREEN_ON"))
            assertFalse("No PowerManager in source", sourceCode.contains("PowerManager"))
            assertFalse("No WAKE_LOCK in source", sourceCode.contains("WAKE_LOCK") || sourceCode.contains("WakeLock"))
        }
    }

    /**
     * Test 10: Verify screen can turn off during app usage.
     * This test confirms that the activity does not prevent screen timeout.
     */
    @Test
    fun testScreenCanTurnOffDuringAppUsage() {
        // Create mock sensors
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val shadowSensorManager = shadowOf(sensorManager)

        shadowSensorManager.addSensor(
            ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER)
        )
        shadowSensorManager.addSensor(
            ShadowSensor.newInstance(Sensor.TYPE_MAGNETIC_FIELD)
        )

        // Create and resume activity (simulating active usage)
        val controller = Robolectric.buildActivity(MainActivity::class.java)
        controller.create().start().resume()
        val activity = controller.get()

        // Even when activity is resumed (active), screen should be allowed to turn off
        val window = activity.window
        val flags = window.attributes.flags
        val preventsScreenTimeout = (flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0

        assertFalse(
            "Screen should be allowed to turn off even when app is active",
            preventsScreenTimeout
        )
    }
}
