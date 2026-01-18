package com.hagansna.compass

import androidx.appcompat.app.AlertDialog
import android.hardware.Sensor
import android.hardware.SensorManager
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowSensor

/**
 * Test suite for compass calibration dialog functionality.
 * Tests dialog appearance, dismissal, and interaction with sensor accuracy changes.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class CalibrationDialogTest {

    private lateinit var activity: MainActivity
    private lateinit var magnetometer: Sensor
    private lateinit var accelerometer: Sensor

    @Before
    fun setup() {
        // Create mock sensors to prevent activity finish
        magnetometer = ShadowSensor.newInstance(Sensor.TYPE_MAGNETIC_FIELD)
        accelerometer = ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER)

        // Create activity
        activity = Robolectric.buildActivity(MainActivity::class.java)
            .create()
            .start()
            .resume()
            .get()
    }

    /**
     * Helper method to get the calibrationDialog field value using reflection
     */
    private fun getCalibrationDialogField(): AlertDialog? {
        val field = MainActivity::class.java.getDeclaredField("calibrationDialog")
        field.isAccessible = true
        return field.get(activity) as? AlertDialog
    }

    /**
     * Helper method to invoke showCalibrationDialog using reflection
     */
    private fun invokeShowCalibrationDialog() {
        val method = MainActivity::class.java.getDeclaredMethod("showCalibrationDialog")
        method.isAccessible = true
        method.invoke(activity)
    }

    /**
     * Helper method to invoke dismissCalibrationDialog using reflection
     */
    private fun invokeDismissCalibrationDialog() {
        val method = MainActivity::class.java.getDeclaredMethod("dismissCalibrationDialog")
        method.isAccessible = true
        method.invoke(activity)
    }

    @Test
    fun testShowCalibrationDialogMethodExists() {
        // Verify the method exists and is callable
        val method = MainActivity::class.java.getDeclaredMethod("showCalibrationDialog")
        assertNotNull("showCalibrationDialog method should exist", method)
    }

    @Test
    fun testDismissCalibrationDialogMethodExists() {
        // Verify the method exists and is callable
        val method = MainActivity::class.java.getDeclaredMethod("dismissCalibrationDialog")
        assertNotNull("dismissCalibrationDialog method should exist", method)
    }

    @Test
    fun testCalibrationDialogFieldExists() {
        // Verify calibrationDialog field exists
        val field = MainActivity::class.java.getDeclaredField("calibrationDialog")
        assertNotNull("calibrationDialog field should exist", field)
        assertEquals("calibrationDialog should be AlertDialog type",
            AlertDialog::class.java, field.type)
    }

    @Test
    fun testShowCalibrationDialogCreatesDialog() {
        // Dialog should be null initially
        assertNull("Dialog should be null initially", getCalibrationDialogField())

        // Call showCalibrationDialog
        invokeShowCalibrationDialog()

        // Verify dialog was created
        val dialog = getCalibrationDialogField()
        assertNotNull("Dialog should be created", dialog)
        assertTrue("Dialog should be showing", dialog!!.isShowing)
    }

    @Test
    fun testShowCalibrationDialogDoesNotCreateDuplicateWhenAlreadyShowing() {
        // Show dialog first time
        invokeShowCalibrationDialog()
        val firstDialog = getCalibrationDialogField()

        // Try to show again
        invokeShowCalibrationDialog()
        val secondDialog = getCalibrationDialogField()

        // Verify same dialog instance (no duplicate created)
        assertSame("Should not create duplicate dialog", firstDialog, secondDialog)
    }

    @Test
    fun testDismissCalibrationDialogDismissesDialog() {
        // Show dialog first
        invokeShowCalibrationDialog()
        val dialog = getCalibrationDialogField()
        assertTrue("Dialog should be showing initially", dialog!!.isShowing)

        // Dismiss dialog
        invokeDismissCalibrationDialog()

        assertFalse("Dialog should be dismissed", dialog.isShowing)
    }

    @Test
    fun testDismissCalibrationDialogNullsOutReference() {
        // Show dialog first
        invokeShowCalibrationDialog()
        assertNotNull("Dialog should exist initially", getCalibrationDialogField())

        // Dismiss dialog
        invokeDismissCalibrationDialog()

        // Check field is null
        assertNull("calibrationDialog field should be null after dismissal", getCalibrationDialogField())
    }

    @Test
    fun testDismissCalibrationDialogHandlesNullDialog() {
        // Ensure dialog is null
        assertNull("Dialog should be null initially", getCalibrationDialogField())

        // Call dismiss when dialog is null (should not crash)
        try {
            invokeDismissCalibrationDialog()
            // If we get here, the method handled null correctly
            assertTrue("dismissCalibrationDialog should handle null gracefully", true)
        } catch (e: Exception) {
            fail("dismissCalibrationDialog should not crash when dialog is null")
        }
    }

    @Test
    fun testOnAccuracyChangedShowsDialogForUnreliableAccuracy() {
        // Call onAccuracyChanged with UNRELIABLE accuracy for magnetometer
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_UNRELIABLE)

        // Verify dialog was shown
        val dialog = getCalibrationDialogField()
        assertNotNull("Dialog should be shown for unreliable accuracy", dialog)
        assertTrue("Dialog should be showing", dialog!!.isShowing)
    }

    @Test
    fun testOnAccuracyChangedShowsDialogForLowAccuracy() {
        // Call onAccuracyChanged with LOW accuracy for magnetometer
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_ACCURACY_LOW)

        // Verify dialog was shown
        val dialog = getCalibrationDialogField()
        assertNotNull("Dialog should be shown for low accuracy", dialog)
        assertTrue("Dialog should be showing", dialog!!.isShowing)
    }

    @Test
    fun testOnAccuracyChangedDismissesDialogForMediumAccuracy() {
        // First show dialog with low accuracy
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_UNRELIABLE)
        val dialog = getCalibrationDialogField()
        assertTrue("Dialog should be showing initially", dialog!!.isShowing)

        // Improve accuracy to medium
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM)

        // Verify dialog was dismissed
        assertFalse("Dialog should be dismissed for medium accuracy", dialog.isShowing)
    }

    @Test
    fun testOnAccuracyChangedDismissesDialogForHighAccuracy() {
        // First show dialog with low accuracy
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_UNRELIABLE)
        val dialog = getCalibrationDialogField()
        assertTrue("Dialog should be showing initially", dialog!!.isShowing)

        // Improve accuracy to high
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_ACCURACY_HIGH)

        // Verify dialog was dismissed
        assertFalse("Dialog should be dismissed for high accuracy", dialog.isShowing)
    }

    @Test
    fun testOnAccuracyChangedOnlyMonitorsMagnetometer() {
        // Call onAccuracyChanged for accelerometer with low accuracy
        activity.onAccuracyChanged(accelerometer, SensorManager.SENSOR_STATUS_UNRELIABLE)

        // Verify no dialog was shown (accelerometer doesn't trigger calibration dialog)
        val dialog = getCalibrationDialogField()
        assertNull("Dialog should not be shown for accelerometer accuracy changes", dialog)
    }

    @Test
    fun testCurrentAccuracyFieldIsUpdatedOnAccuracyChanged() {
        // Set accuracy to medium
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM)

        // Verify currentAccuracy field was updated
        assertEquals("currentAccuracy should be updated",
            SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM, activity.currentAccuracy)
    }

    @Test
    fun testCalibrationDialogDismissedOnPause() {
        // Create activity with controller for lifecycle management
        val controller = Robolectric.buildActivity(MainActivity::class.java)
            .create()
            .start()
            .resume()
        val activityInstance = controller.get()

        // Show dialog on this instance
        activityInstance.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_UNRELIABLE)

        // Get dialog field
        val field = MainActivity::class.java.getDeclaredField("calibrationDialog")
        field.isAccessible = true
        val dialog = field.get(activityInstance) as? AlertDialog

        assertTrue("Dialog should be showing", dialog!!.isShowing)

        // Pause using controller
        controller.pause()

        // Verify dialog was dismissed
        assertFalse("Dialog should be dismissed on pause", dialog.isShowing)
    }

    @Test
    fun testCalibrationDialogPreventsWindowLeak() {
        // Create activity with controller for lifecycle management
        val controller = Robolectric.buildActivity(MainActivity::class.java)
            .create()
            .start()
            .resume()
        val activityInstance = controller.get()

        // Show dialog using reflection
        val showMethod = MainActivity::class.java.getDeclaredMethod("showCalibrationDialog")
        showMethod.isAccessible = true
        showMethod.invoke(activityInstance)

        // Get field reference
        val field = MainActivity::class.java.getDeclaredField("calibrationDialog")
        field.isAccessible = true

        // Verify dialog reference exists
        assertNotNull("Dialog reference should exist", field.get(activityInstance))

        // Pause activity using controller
        controller.pause()

        // Verify reference is nulled
        assertNull("Dialog reference should be null after pause", field.get(activityInstance))
    }

    @Test
    fun testShowCalibrationDialogIsCalledWhenAccuracyBecomesLow() {
        // Start with good accuracy
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_ACCURACY_HIGH)
        assertNull("No dialog should exist initially", getCalibrationDialogField())

        // Degrade accuracy to low
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_UNRELIABLE)

        // Verify dialog was created
        assertNotNull("Dialog should be created when accuracy becomes low", getCalibrationDialogField())
    }

    @Test
    fun testDismissCalibrationDialogIsCalledWhenAccuracyImproves() {
        // Show dialog with low accuracy
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_UNRELIABLE)
        val dialog = getCalibrationDialogField()
        assertNotNull("Dialog should exist", dialog)

        // Improve accuracy
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_ACCURACY_HIGH)

        // Verify dialog was dismissed
        assertFalse("Dialog should be dismissed when accuracy improves", dialog!!.isShowing)
        assertNull("Dialog reference should be nulled", getCalibrationDialogField())
    }

    @Test
    fun testCalibrationDialogLifecycleForMultipleAccuracyChanges() {
        // Start with high accuracy - no dialog
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_ACCURACY_HIGH)
        assertNull("No dialog initially", getCalibrationDialogField())

        // Degrade to low - dialog should appear
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_UNRELIABLE)
        val dialog1 = getCalibrationDialogField()
        assertNotNull("Dialog should appear", dialog1)
        assertTrue("Dialog should be showing", dialog1!!.isShowing)

        // Improve to medium - dialog should dismiss
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM)
        assertFalse("Dialog should be dismissed", dialog1.isShowing)
        assertNull("Dialog reference should be null", getCalibrationDialogField())

        // Degrade again to low - new dialog should appear
        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_ACCURACY_LOW)
        val dialog2 = getCalibrationDialogField()
        assertNotNull("New dialog should appear", dialog2)
        assertTrue("New dialog should be showing", dialog2!!.isShowing)
    }
}
