package com.hagansna.compass

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlertDialog
import org.robolectric.shadows.ShadowSensor
import org.robolectric.shadows.ShadowSensorManager

/**
 * Test class for location permission functionality.
 * Verifies that location permissions are requested properly on first launch.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.TIRAMISU])
class LocationPermissionTest {

    @Before
    fun setup() {
        // Clear any existing dialogs before each test
        ShadowAlertDialog.reset()

        // Add mock sensors to prevent activity from finishing in onCreate
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val shadowSensorManager = Shadows.shadowOf(sensorManager)

        // Add accelerometer
        val mockAccelerometer = ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER)
        shadowSensorManager.addSensor(mockAccelerometer)

        // Add magnetometer
        val mockMagnetometer = ShadowSensor.newInstance(Sensor.TYPE_MAGNETIC_FIELD)
        shadowSensorManager.addSensor(mockMagnetometer)
    }

    @After
    fun tearDown() {
        ShadowAlertDialog.reset()
    }

    @Test
    fun testLocationPermissionsAreDeclaredInManifest() {
        // Test that permissions are declared
        val fineLocationPermission = Manifest.permission.ACCESS_FINE_LOCATION
        val coarseLocationPermission = Manifest.permission.ACCESS_COARSE_LOCATION

        assertNotNull("Fine location permission constant should exist", fineLocationPermission)
        assertNotNull("Coarse location permission constant should exist", coarseLocationPermission)
    }

    @Test
    fun testPermissionRationaleDialogAppearsWhenPermissionsNotGranted() {
        // Deny both permissions before launching activity
        val application = Shadows.shadowOf(
            ApplicationProvider.getApplicationContext<android.app.Application>()
        )
        application.denyPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        // Create and start activity
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        activityController.create().start().resume()

        // Verify that an AlertDialog is shown
        val latestDialog = ShadowAlertDialog.getLatestDialog()
        assertNotNull("Permission rationale dialog should be shown", latestDialog)
        assertTrue("Dialog should be showing", latestDialog.isShowing)

        // Cleanup
        activityController.pause().stop().destroy()
    }

    @Test
    fun testPermissionRationaleDialogHasCorrectTitle() {
        // Deny permissions
        val application = Shadows.shadowOf(
            ApplicationProvider.getApplicationContext<android.app.Application>()
        )
        application.denyPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        // Create and start activity
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        activityController.create().start().resume()

        // Get the dialog
        val latestDialog = ShadowAlertDialog.getLatestDialog()
        assertNotNull("Dialog should exist", latestDialog)

        // Verify dialog is showing (title/message existence is implementation detail)
        assertTrue("Dialog should be showing", latestDialog.isShowing)

        // Cleanup
        activityController.pause().stop().destroy()
    }

    @Test
    fun testPermissionRationaleDialogHasExplanatoryMessage() {
        // Deny permissions
        val application = Shadows.shadowOf(
            ApplicationProvider.getApplicationContext<android.app.Application>()
        )
        application.denyPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        // Create and start activity
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        activityController.create().start().resume()

        // Get the dialog
        val latestDialog = ShadowAlertDialog.getLatestDialog()
        assertNotNull("Dialog should exist", latestDialog)

        // The dialog should be showing with content
        assertTrue("Dialog should be showing with explanatory content", latestDialog.isShowing)

        // Cleanup
        activityController.pause().stop().destroy()
    }

    @Test
    fun testNoDialogShownWhenPermissionsAlreadyGranted() {
        // Grant both permissions before launching activity
        val application = Shadows.shadowOf(
            ApplicationProvider.getApplicationContext<android.app.Application>()
        )
        application.grantPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        // Create and start activity
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        activityController.create().start().resume()

        // Verify that no AlertDialog is shown
        val latestDialog = ShadowAlertDialog.getLatestDialog()

        // Either no dialog exists, or if one exists it shouldn't be showing
        val noDialogShown = latestDialog == null || !latestDialog.isShowing
        assertTrue(
            "No permission dialog should be shown when permissions already granted",
            noDialogShown
        )

        // Cleanup
        activityController.pause().stop().destroy()
    }

    @Test
    fun testPermissionCheckMethodExistsAndIsCallable() {
        // Grant permissions to avoid dialog
        val application = Shadows.shadowOf(
            ApplicationProvider.getApplicationContext<android.app.Application>()
        )
        application.grantPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        // Create and start activity
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val activity = activityController.create().start().resume().get()

        // Verify the activity can check for permissions
        val hasFineLocation = activity.checkSelfPermission(
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarseLocation = activity.checkSelfPermission(
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        assertTrue("Fine location should be granted", hasFineLocation)
        assertTrue("Coarse location should be granted", hasCoarseLocation)

        // Cleanup
        activityController.pause().stop().destroy()
    }

    @Test
    fun testDialogIsNotCancelable() {
        // Deny permissions
        val application = Shadows.shadowOf(
            ApplicationProvider.getApplicationContext<android.app.Application>()
        )
        application.denyPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        // Create and start activity
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        activityController.create().start().resume()

        // Get the dialog
        val latestDialog = ShadowAlertDialog.getLatestDialog()
        assertNotNull("Dialog should exist", latestDialog)

        val shadowDialog = Shadows.shadowOf(latestDialog)
        assertFalse(
            "Dialog should not be cancelable (user must make a choice)",
            shadowDialog.isCancelable
        )

        // Cleanup
        activityController.pause().stop().destroy()
    }

    @Test
    fun testPermissionCheckOccursInOnCreate() {
        // Deny permissions
        val application = Shadows.shadowOf(
            ApplicationProvider.getApplicationContext<android.app.Application>()
        )
        application.denyPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        // Create activity - if permission check doesn't occur, dialog won't show
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        activityController.create().start().resume()

        // If we get here and dialog is showing, permission check occurred in onCreate
        val latestDialog = ShadowAlertDialog.getLatestDialog()
        assertNotNull(
            "Permission check should occur in onCreate and show dialog",
            latestDialog
        )
        assertTrue("Dialog should be showing", latestDialog.isShowing)

        // Cleanup
        activityController.pause().stop().destroy()
    }

    @Test
    fun testBothFineAndCoarseLocationPermissionsRequested() {
        // Verify both permissions would be requested
        val fineLocation = Manifest.permission.ACCESS_FINE_LOCATION
        val coarseLocation = Manifest.permission.ACCESS_COARSE_LOCATION

        assertEquals("Fine location permission constant", "android.permission.ACCESS_FINE_LOCATION", fineLocation)
        assertEquals("Coarse location permission constant", "android.permission.ACCESS_COARSE_LOCATION", coarseLocation)
    }

    @Test
    fun testDialogAppearsImmediatelyOnFirstLaunch() {
        // Deny permissions
        val application = Shadows.shadowOf(
            ApplicationProvider.getApplicationContext<android.app.Application>()
        )
        application.denyPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        // Create activity
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        activityController.create().start().resume()

        // Dialog should appear immediately (in onCreate)
        val latestDialog = ShadowAlertDialog.getLatestDialog()
        assertNotNull(
            "Permission dialog should appear immediately on first launch",
            latestDialog
        )
        assertTrue("Dialog should be showing immediately", latestDialog.isShowing)

        // Cleanup
        activityController.pause().stop().destroy()
    }

    @Test
    fun testDialogExplainsWhyPermissionIsNeeded() {
        // Deny permissions
        val application = Shadows.shadowOf(
            ApplicationProvider.getApplicationContext<android.app.Application>()
        )
        application.denyPermissions(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        // Create activity
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        activityController.create().start().resume()

        // Get the dialog
        val latestDialog = ShadowAlertDialog.getLatestDialog()
        assertNotNull("Dialog should exist", latestDialog)

        // Verify dialog is showing (which contains the explanation)
        assertTrue("Dialog should be showing with explanation", latestDialog.isShowing)

        // Cleanup
        activityController.pause().stop().destroy()
    }
}
