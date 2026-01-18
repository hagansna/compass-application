package com.hagansna.compass

import android.Manifest
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.test.core.app.ApplicationProvider
import com.google.android.gms.location.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode
import org.robolectric.shadows.ShadowSensor

/**
 * Comprehensive test suite for GPS location functionality.
 * Tests FusedLocationProviderClient integration, location updates,
 * coordinate display with hemisphere indicators, and altitude display.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
@LooperMode(LooperMode.Mode.PAUSED)
class GPSFunctionalityTest {

    private lateinit var activity: MainActivity
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()

        // Create mock sensors to prevent activity finish
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val shadowSensorManager = Shadows.shadowOf(sensorManager)
        shadowSensorManager.addSensor(ShadowSensor.newInstance(Sensor.TYPE_ACCELEROMETER))
        shadowSensorManager.addSensor(ShadowSensor.newInstance(Sensor.TYPE_MAGNETIC_FIELD))

        // Create activity
        activity = Robolectric.buildActivity(MainActivity::class.java)
            .create()
            .get()
    }

    @Test
    fun testFusedLocationClientIsInitialized() {
        val field = MainActivity::class.java.getDeclaredField("fusedLocationClient")
        field.isAccessible = true
        val client = field.get(activity)
        assertNotNull("FusedLocationProviderClient should be initialized", client)
    }

    @Test
    fun testLocationRequestHas10SecondInterval() {
        val field = MainActivity::class.java.getDeclaredField("locationRequest")
        field.isAccessible = true
        val locationRequest = field.get(activity) as LocationRequest
        assertEquals("Location request interval should be 10 seconds", 10000L, locationRequest.intervalMillis)
    }

    @Test
    fun testLocationRequestHasHighAccuracyPriority() {
        val field = MainActivity::class.java.getDeclaredField("locationRequest")
        field.isAccessible = true
        val locationRequest = field.get(activity) as LocationRequest
        assertEquals("Location request should use PRIORITY_HIGH_ACCURACY",
            Priority.PRIORITY_HIGH_ACCURACY, locationRequest.priority)
    }

    @Test
    fun testLocationCallbackIsCreated() {
        val field = MainActivity::class.java.getDeclaredField("locationCallback")
        field.isAccessible = true
        val callback = field.get(activity)
        assertNotNull("LocationCallback should be created", callback)
        assertTrue("Callback should be instance of LocationCallback", callback is LocationCallback)
    }

    @Test
    fun testHasLocationPermissionFieldExists() {
        val field = MainActivity::class.java.getDeclaredField("hasLocationPermission")
        field.isAccessible = true
        val hasPermission = field.get(activity)
        assertNotNull("hasLocationPermission field should exist", hasPermission)
    }

    @Test
    fun testCurrentLatitudeFieldExists() {
        val field = MainActivity::class.java.getDeclaredField("currentLatitude")
        field.isAccessible = true
        val latitude = field.get(activity)
        assertTrue("currentLatitude should be null or Double", latitude == null || latitude is Double)
    }

    @Test
    fun testCurrentLongitudeFieldExists() {
        val field = MainActivity::class.java.getDeclaredField("currentLongitude")
        field.isAccessible = true
        val longitude = field.get(activity)
        assertTrue("currentLongitude should be null or Double", longitude == null || longitude is Double)
    }

    @Test
    fun testCurrentAltitudeFieldExists() {
        val field = MainActivity::class.java.getDeclaredField("currentAltitude")
        field.isAccessible = true
        val altitude = field.get(activity)
        assertTrue("currentAltitude should be null or Double", altitude == null || altitude is Double)
    }

    @Test
    fun testStartLocationUpdatesMethodExists() {
        val method = MainActivity::class.java.getDeclaredMethod("startLocationUpdates")
        assertNotNull("startLocationUpdates method should exist", method)
    }

    @Test
    fun testStopLocationUpdatesMethodExists() {
        val method = MainActivity::class.java.getDeclaredMethod("stopLocationUpdates")
        assertNotNull("stopLocationUpdates method should exist", method)
    }

    @Test
    fun testUpdateLocationUIMethodExists() {
        val method = MainActivity::class.java.getDeclaredMethod("updateLocationUI")
        assertNotNull("updateLocationUI method should exist", method)
    }

    @Test
    fun testCoordinatesTextShowsPermissionDeniedWhenNoPermission() {
        val shadowApp = Shadows.shadowOf(context as android.app.Application)
        shadowApp.denyPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        shadowApp.denyPermissions(Manifest.permission.ACCESS_COARSE_LOCATION)

        val permField = MainActivity::class.java.getDeclaredField("hasLocationPermission")
        permField.isAccessible = true
        permField.set(activity, false)

        val method = MainActivity::class.java.getDeclaredMethod("updateLocationUI")
        method.isAccessible = true
        method.invoke(activity)

        val coordinatesText = activity.findViewById<android.widget.TextView>(R.id.coordinatesText)
        assertEquals("Location permission denied", coordinatesText.text.toString())
    }

    @Test
    fun testAltitudeTextShowsNAWhenNoPermission() {
        val permField = MainActivity::class.java.getDeclaredField("hasLocationPermission")
        permField.isAccessible = true
        permField.set(activity, false)

        val method = MainActivity::class.java.getDeclaredMethod("updateLocationUI")
        method.isAccessible = true
        method.invoke(activity)

        val altitudeText = activity.findViewById<android.widget.TextView>(R.id.altitudeText)
        assertEquals("Altitude: N/A", altitudeText.text.toString())
    }

    @Test
    fun testCoordinatesTextShowsWaitingWhenNoGPSFix() {
        val permField = MainActivity::class.java.getDeclaredField("hasLocationPermission")
        permField.isAccessible = true
        permField.set(activity, true)

        val latField = MainActivity::class.java.getDeclaredField("currentLatitude")
        latField.isAccessible = true
        latField.set(activity, null)

        val method = MainActivity::class.java.getDeclaredMethod("updateLocationUI")
        method.isAccessible = true
        method.invoke(activity)

        val coordinatesText = activity.findViewById<android.widget.TextView>(R.id.coordinatesText)
        assertEquals("Waiting for GPS...", coordinatesText.text.toString())
    }

    @Test
    fun testNorthernHemisphereCoordinateFormatting() {
        val permField = MainActivity::class.java.getDeclaredField("hasLocationPermission")
        permField.isAccessible = true
        permField.set(activity, true)

        val latField = MainActivity::class.java.getDeclaredField("currentLatitude")
        latField.isAccessible = true
        latField.set(activity, 40.7128)

        val lonField = MainActivity::class.java.getDeclaredField("currentLongitude")
        lonField.isAccessible = true
        lonField.set(activity, -74.0060)

        val method = MainActivity::class.java.getDeclaredMethod("updateLocationUI")
        method.isAccessible = true
        method.invoke(activity)

        val coordinatesText = activity.findViewById<android.widget.TextView>(R.id.coordinatesText)
        val text = coordinatesText.text.toString()
        assertTrue("Should show N for northern latitude", text.contains("N"))
        assertTrue("Should show W for western longitude", text.contains("W"))
        assertTrue("Should show latitude value", text.contains("40.7128"))
        assertTrue("Should show absolute longitude value", text.contains("74.0060"))
    }

    @Test
    fun testSouthernHemisphereCoordinateFormatting() {
        val permField = MainActivity::class.java.getDeclaredField("hasLocationPermission")
        permField.isAccessible = true
        permField.set(activity, true)

        val latField = MainActivity::class.java.getDeclaredField("currentLatitude")
        latField.isAccessible = true
        latField.set(activity, -33.8688)

        val lonField = MainActivity::class.java.getDeclaredField("currentLongitude")
        lonField.isAccessible = true
        lonField.set(activity, 151.2093)

        val method = MainActivity::class.java.getDeclaredMethod("updateLocationUI")
        method.isAccessible = true
        method.invoke(activity)

        val coordinatesText = activity.findViewById<android.widget.TextView>(R.id.coordinatesText)
        val text = coordinatesText.text.toString()
        assertTrue("Should show S for southern latitude", text.contains("S"))
        assertTrue("Should show E for eastern longitude", text.contains("E"))
        assertTrue("Should show absolute latitude value", text.contains("33.8688"))
        assertTrue("Should show longitude value", text.contains("151.2093"))
    }

    @Test
    fun testAltitudeDisplayWithValue() {
        val permField = MainActivity::class.java.getDeclaredField("hasLocationPermission")
        permField.isAccessible = true
        permField.set(activity, true)

        val latField = MainActivity::class.java.getDeclaredField("currentLatitude")
        latField.isAccessible = true
        latField.set(activity, 40.0)

        val lonField = MainActivity::class.java.getDeclaredField("currentLongitude")
        lonField.isAccessible = true
        lonField.set(activity, -74.0)

        val altField = MainActivity::class.java.getDeclaredField("currentAltitude")
        altField.isAccessible = true
        altField.set(activity, 123.4)

        val method = MainActivity::class.java.getDeclaredMethod("updateLocationUI")
        method.isAccessible = true
        method.invoke(activity)

        val altitudeText = activity.findViewById<android.widget.TextView>(R.id.altitudeText)
        assertTrue("Should show altitude value", altitudeText.text.toString().contains("123.4"))
        assertTrue("Should show meters unit", altitudeText.text.toString().contains("m"))
    }

    @Test
    fun testAltitudeDisplayWithoutValue() {
        val permField = MainActivity::class.java.getDeclaredField("hasLocationPermission")
        permField.isAccessible = true
        permField.set(activity, true)

        val latField = MainActivity::class.java.getDeclaredField("currentLatitude")
        latField.isAccessible = true
        latField.set(activity, 40.0)

        val lonField = MainActivity::class.java.getDeclaredField("currentLongitude")
        lonField.isAccessible = true
        lonField.set(activity, -74.0)

        val altField = MainActivity::class.java.getDeclaredField("currentAltitude")
        altField.isAccessible = true
        altField.set(activity, null)

        val method = MainActivity::class.java.getDeclaredMethod("updateLocationUI")
        method.isAccessible = true
        method.invoke(activity)

        val altitudeText = activity.findViewById<android.widget.TextView>(R.id.altitudeText)
        assertEquals("Altitude: N/A", altitudeText.text.toString())
    }

    @Test
    fun testCoordinateFormatHasFourDecimalPlaces() {
        val permField = MainActivity::class.java.getDeclaredField("hasLocationPermission")
        permField.isAccessible = true
        permField.set(activity, true)

        val latField = MainActivity::class.java.getDeclaredField("currentLatitude")
        latField.isAccessible = true
        latField.set(activity, 40.712776)

        val lonField = MainActivity::class.java.getDeclaredField("currentLongitude")
        lonField.isAccessible = true
        lonField.set(activity, -74.005974)

        val method = MainActivity::class.java.getDeclaredMethod("updateLocationUI")
        method.isAccessible = true
        method.invoke(activity)

        val coordinatesText = activity.findViewById<android.widget.TextView>(R.id.coordinatesText)
        val text = coordinatesText.text.toString()
        assertTrue("Latitude should be rounded to 4 decimal places", text.contains("40.7128"))
        assertTrue("Longitude should be rounded to 4 decimal places", text.contains("74.0060"))
    }

    @Test
    fun testCompassWorksWithoutLocationPermission() {
        val permField = MainActivity::class.java.getDeclaredField("hasLocationPermission")
        permField.isAccessible = true
        permField.set(activity, false)

        val bearingText = activity.findViewById<android.widget.TextView>(R.id.bearingText)
        val directionText = activity.findViewById<android.widget.TextView>(R.id.directionText)

        assertNotNull("Bearing text should exist", bearingText)
        assertNotNull("Direction text should exist", directionText)

        val direction = activity.getCardinalDirection()
        assertNotNull("Cardinal direction should be available without location permission", direction)
    }

    @Test
    fun testLocationRequestMinUpdateInterval() {
        val field = MainActivity::class.java.getDeclaredField("locationRequest")
        field.isAccessible = true
        val locationRequest = field.get(activity) as LocationRequest
        assertEquals("Min update interval should be 5 seconds", 5000L, locationRequest.minUpdateIntervalMillis)
    }

    @Test
    fun testLocationRequestMaxUpdateDelay() {
        val field = MainActivity::class.java.getDeclaredField("locationRequest")
        field.isAccessible = true
        val locationRequest = field.get(activity) as LocationRequest
        assertEquals("Max update delay should be 15 seconds", 15000L, locationRequest.maxUpdateDelayMillis)
    }

    @Test
    fun testEquatorCoordinateFormatting() {
        val permField = MainActivity::class.java.getDeclaredField("hasLocationPermission")
        permField.isAccessible = true
        permField.set(activity, true)

        val latField = MainActivity::class.java.getDeclaredField("currentLatitude")
        latField.isAccessible = true
        latField.set(activity, 0.0)

        val lonField = MainActivity::class.java.getDeclaredField("currentLongitude")
        lonField.isAccessible = true
        lonField.set(activity, 50.0)

        val method = MainActivity::class.java.getDeclaredMethod("updateLocationUI")
        method.isAccessible = true
        method.invoke(activity)

        val coordinatesText = activity.findViewById<android.widget.TextView>(R.id.coordinatesText)
        val text = coordinatesText.text.toString()
        assertTrue("Equator (0°) should show N hemisphere", text.contains("N"))
        assertTrue("Positive longitude should show E", text.contains("E"))
    }

    @Test
    fun testPrimeMeridianCoordinateFormatting() {
        val permField = MainActivity::class.java.getDeclaredField("hasLocationPermission")
        permField.isAccessible = true
        permField.set(activity, true)

        val latField = MainActivity::class.java.getDeclaredField("currentLatitude")
        latField.isAccessible = true
        latField.set(activity, 51.4778)

        val lonField = MainActivity::class.java.getDeclaredField("currentLongitude")
        lonField.isAccessible = true
        lonField.set(activity, 0.0)

        val method = MainActivity::class.java.getDeclaredMethod("updateLocationUI")
        method.isAccessible = true
        method.invoke(activity)

        val coordinatesText = activity.findViewById<android.widget.TextView>(R.id.coordinatesText)
        val text = coordinatesText.text.toString()
        assertTrue("Positive latitude should show N", text.contains("N"))
        assertTrue("Prime meridian (0°) should show E hemisphere", text.contains("E"))
    }
}
