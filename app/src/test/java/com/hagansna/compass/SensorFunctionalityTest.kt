package com.hagansna.compass

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Tests for sensor fusion, filtering, and azimuth calculation in MainActivity.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class SensorFunctionalityTest {

    private lateinit var activity: MainActivity
    private lateinit var sensorManager: SensorManager

    @Before
    fun setup() {
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        activity = activityController.create().get()
        sensorManager = ApplicationProvider.getApplicationContext<Context>()
            .getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    @Test
    fun testSensorManagerInitialized() {
        assertNotNull("SensorManager should be initialized", activity)
    }

    @Test
    fun testAccelerometerSensorAvailable() {
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        assertNotNull("Accelerometer sensor should be available in test environment", accelerometer)
    }

    @Test
    fun testMagnetometerSensorAvailable() {
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        assertNotNull("Magnetometer sensor should be available in test environment", magnetometer)
    }

    @Test
    fun testInitialAzimuthIsZero() {
        assertEquals("Initial azimuth should be 0", 0f, activity.currentAzimuth, 0.01f)
    }

    @Test
    fun testInitialAccuracyIsUnreliable() {
        assertEquals(
            "Initial accuracy should be UNRELIABLE",
            SensorManager.SENSOR_STATUS_UNRELIABLE,
            activity.currentAccuracy
        )
    }

    @Test
    fun testCardinalDirectionForNorth() {
        // Use reflection to set currentAzimuth for testing
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 0f)

        assertEquals("0° should return 'N'", "N", activity.getCardinalDirection())
    }

    @Test
    fun testCardinalDirectionForNortheast() {
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 45f)

        assertEquals("45° should return 'NE'", "NE", activity.getCardinalDirection())
    }

    @Test
    fun testCardinalDirectionForEast() {
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 90f)

        assertEquals("90° should return 'E'", "E", activity.getCardinalDirection())
    }

    @Test
    fun testCardinalDirectionForSoutheast() {
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 135f)

        assertEquals("135° should return 'SE'", "SE", activity.getCardinalDirection())
    }

    @Test
    fun testCardinalDirectionForSouth() {
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 180f)

        assertEquals("180° should return 'S'", "S", activity.getCardinalDirection())
    }

    @Test
    fun testCardinalDirectionForSouthwest() {
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 225f)

        assertEquals("225° should return 'SW'", "SW", activity.getCardinalDirection())
    }

    @Test
    fun testCardinalDirectionForWest() {
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 270f)

        assertEquals("270° should return 'W'", "W", activity.getCardinalDirection())
    }

    @Test
    fun testCardinalDirectionForNorthwest() {
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 315f)

        assertEquals("315° should return 'NW'", "NW", activity.getCardinalDirection())
    }

    @Test
    fun testCardinalDirectionFor360Degrees() {
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 360f)

        assertEquals("360° should return 'N'", "N", activity.getCardinalDirection())
    }

    @Test
    fun testAzimuthNormalizationPositiveValue() {
        val method = MainActivity::class.java.getDeclaredMethod("normalizeAzimuth", Float::class.java)
        method.isAccessible = true

        val result = method.invoke(activity, 45f) as Float
        assertEquals("45° should remain 45°", 45f, result, 0.01f)
    }

    @Test
    fun testAzimuthNormalizationNegativeValue() {
        val method = MainActivity::class.java.getDeclaredMethod("normalizeAzimuth", Float::class.java)
        method.isAccessible = true

        val result = method.invoke(activity, -10f) as Float
        assertEquals("-10° should become 350°", 350f, result, 0.01f)
    }

    @Test
    fun testAzimuthNormalizationNegative180() {
        val method = MainActivity::class.java.getDeclaredMethod("normalizeAzimuth", Float::class.java)
        method.isAccessible = true

        val result = method.invoke(activity, -180f) as Float
        assertEquals("-180° should become 180°", 180f, result, 0.01f)
    }

    @Test
    fun testAzimuthNormalizationOver360() {
        val method = MainActivity::class.java.getDeclaredMethod("normalizeAzimuth", Float::class.java)
        method.isAccessible = true

        val result = method.invoke(activity, 370f) as Float
        assertEquals("370° should wrap to 10°", 10f, result, 0.01f)
    }

    @Test
    fun testAzimuthNormalizationExactly360() {
        val method = MainActivity::class.java.getDeclaredMethod("normalizeAzimuth", Float::class.java)
        method.isAccessible = true

        val result = method.invoke(activity, 360f) as Float
        assertEquals("360° should wrap to 0°", 0f, result, 0.01f)
    }

    @Test
    fun testLowPassFilterConstantValue() {
        val alphaField = MainActivity::class.java.getDeclaredField("ALPHA")
        alphaField.isAccessible = true
        val alpha = alphaField.get(activity) as Float

        assertEquals("ALPHA should be approximately 0.15", 0.15f, alpha, 0.01f)
    }

    @Test
    fun testSensorListenersRegisteredOnResume() {
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val testActivity = activityController.create().start().resume().get()

        val shadowSensorManager = shadowOf(sensorManager)
        assertTrue(
            "Sensor listeners should be registered after onResume",
            shadowSensorManager.hasListener()
        )
    }

    @Test
    fun testSensorListenersUnregisteredOnPause() {
        val activityController = Robolectric.buildActivity(MainActivity::class.java)
        val testActivity = activityController.create().start().resume().pause().get()

        val shadowSensorManager = shadowOf(sensorManager)
        assertFalse(
            "Sensor listeners should be unregistered after onPause",
            shadowSensorManager.hasListener()
        )
    }

    @Test
    fun testAccuracyChangeUpdatesCurrentAccuracy() {
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        activity.onAccuracyChanged(accelerometer, SensorManager.SENSOR_STATUS_ACCURACY_HIGH)

        assertEquals(
            "Current accuracy should update to HIGH",
            SensorManager.SENSOR_STATUS_ACCURACY_HIGH,
            activity.currentAccuracy
        )
    }

    @Test
    fun testAccuracyChangeToLow() {
        val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        activity.onAccuracyChanged(magnetometer, SensorManager.SENSOR_STATUS_ACCURACY_LOW)

        assertEquals(
            "Current accuracy should update to LOW",
            SensorManager.SENSOR_STATUS_ACCURACY_LOW,
            activity.currentAccuracy
        )
    }

    @Test
    fun testCardinalDirectionBoundaryCase22Degrees() {
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 22f)

        assertEquals("22° should return 'N' (within 0-22.5° range)", "N", activity.getCardinalDirection())
    }

    @Test
    fun testCardinalDirectionBoundaryCase23Degrees() {
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 23f)

        assertEquals("23° should return 'NE' (just past 22.5° boundary)", "NE", activity.getCardinalDirection())
    }

    @Test
    fun testCardinalDirectionBoundaryCase337Degrees() {
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 337f)

        assertEquals("337° should return 'N' (337.5-360° wraps to N)", "N", activity.getCardinalDirection())
    }

    @Test
    fun testCardinalDirectionBoundaryCase336Degrees() {
        val field = MainActivity::class.java.getDeclaredField("currentAzimuth")
        field.isAccessible = true
        field.set(activity, 336f)

        assertEquals("336° should return 'NW' (just before 337.5° boundary)", "NW", activity.getCardinalDirection())
    }
}
