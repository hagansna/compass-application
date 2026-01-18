package com.hagansna.compass

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import kotlin.math.abs

/**
 * Main activity for the Compass application.
 * Displays a compass with cardinal directions, bearing, GPS coordinates, and altitude.
 */
class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var magnetometer: Sensor? = null

    // UI components
    private lateinit var compassView: CompassView
    private lateinit var bearingText: TextView
    private lateinit var directionText: TextView
    private lateinit var coordinatesText: TextView
    private lateinit var altitudeText: TextView

    // Location components
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback
    private var hasLocationPermission = false
    private var currentLatitude: Double? = null
    private var currentLongitude: Double? = null
    private var currentAltitude: Double? = null

    // Arrays to store sensor data
    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)

    // Filtered arrays to store smoothed sensor data
    private val filteredGravity = FloatArray(3)
    private val filteredGeomagnetic = FloatArray(3)

    // Low-pass filter constant (α ≈ 0.15 for smooth filtering)
    private val ALPHA = 0.15f

    // Current azimuth in degrees (0-360)
    var currentAzimuth = 0f
        private set

    // Current sensor accuracy level
    var currentAccuracy = SensorManager.SENSOR_STATUS_UNRELIABLE
        private set

    // Calibration dialog reference
    private var calibrationDialog: AlertDialog? = null

    // Permission request launcher
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true -> {
                // Fine location access granted
                hasLocationPermission = true
                Toast.makeText(this, "Location permission granted", Toast.LENGTH_SHORT).show()
                startLocationUpdates()
            }
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> {
                // Coarse location access granted
                hasLocationPermission = true
                Toast.makeText(this, "Location permission granted", Toast.LENGTH_SHORT).show()
                startLocationUpdates()
            }
            else -> {
                // No location access granted - check if we should show rationale or settings
                hasLocationPermission = false

                // Check if we should show permission rationale
                val shouldShowRationale = ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) || ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )

                if (shouldShowRationale) {
                    // User denied but didn't check "Don't ask again" - show rationale
                    showPermissionRationaleAfterDenial()
                } else {
                    // User permanently denied (checked "Don't ask again") - show settings link
                    showPermissionSettingsDialog()
                }

                updateLocationUI()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize UI components
        compassView = findViewById(R.id.compassView)
        bearingText = findViewById(R.id.bearingText)
        directionText = findViewById(R.id.directionText)
        coordinatesText = findViewById(R.id.coordinatesText)
        altitudeText = findViewById(R.id.altitudeText)

        // Initialize sensor manager
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager

        // Get accelerometer and magnetometer
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        // Check if required sensors are available
        if (accelerometer == null || magnetometer == null) {
            Toast.makeText(
                this,
                "Required sensors not available. This device cannot run the compass app.",
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        // Initialize location client and request
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Create location request with 10-second update interval
        locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10000L // 10 seconds in milliseconds
        ).apply {
            setMinUpdateIntervalMillis(5000L) // Fastest update interval: 5 seconds
            setMaxUpdateDelayMillis(15000L) // Maximum delay: 15 seconds
        }.build()

        // Create location callback to receive location updates
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                super.onLocationResult(locationResult)
                locationResult.lastLocation?.let { location ->
                    currentLatitude = location.latitude
                    currentLongitude = location.longitude
                    currentAltitude = if (location.hasAltitude()) location.altitude else null
                    updateLocationUI()
                }
            }
        }

        // Request location permissions on first launch
        checkAndRequestLocationPermissions()
    }

    /**
     * Checks if location permissions are granted and requests them if not.
     * On first launch, requests permissions directly.
     */
    private fun checkAndRequestLocationPermissions() {
        val hasFineLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarseLocation = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFineLocation || hasCoarseLocation) {
            // Permission already granted, start location updates
            hasLocationPermission = true
            startLocationUpdates()
        } else {
            // Request location permissions directly on first launch
            hasLocationPermission = false
            locationPermissionRequest.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    /**
     * Shows a dialog explaining why location permission is needed after user denies permission.
     * This appears when shouldShowRequestPermissionRationale() returns true.
     * Provides option to grant permission or skip.
     */
    private fun showPermissionRationaleAfterDenial() {
        AlertDialog.Builder(this)
            .setTitle("Location Permission Required")
            .setMessage(
                "This app needs location permission to display GPS coordinates and altitude.\n\n" +
                "The compass will work without this permission, but location features will be unavailable.\n\n" +
                "Would you like to grant location permission?"
            )
            .setPositiveButton("Grant Permission") { _, _ ->
                // Request location permissions again
                locationPermissionRequest.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
            .setNegativeButton("Not Now") { dialog, _ ->
                dialog.dismiss()
                Toast.makeText(
                    this,
                    "GPS features will be unavailable without location permission",
                    Toast.LENGTH_LONG
                ).show()
            }
            .setCancelable(true)
            .show()
    }

    /**
     * Shows a dialog with a link to app settings when permission is permanently denied.
     * This appears when user checks "Don't ask again" and denies permission.
     * Provides a button to open app settings where user can manually grant permission.
     */
    private fun showPermissionSettingsDialog() {
        AlertDialog.Builder(this)
            .setTitle("Location Permission Denied")
            .setMessage(
                "Location permission has been permanently denied.\n\n" +
                "To enable GPS features, you need to grant location permission in app settings.\n\n" +
                "The compass will continue to work, but GPS coordinates and altitude will not be available."
            )
            .setPositiveButton("Open Settings") { _, _ ->
                // Open app settings page
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(true)
            .show()
    }

    override fun onResume() {
        super.onResume()
        // Register sensor listeners with GAME delay for smooth compass rotation (~50Hz)
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        magnetometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        // Resume location updates if permission is granted
        if (hasLocationPermission) {
            startLocationUpdates()
        }
    }

    override fun onPause() {
        super.onPause()
        // Unregister sensor listeners to save battery
        sensorManager.unregisterListener(this)
        // Stop location updates to save battery
        stopLocationUpdates()
        // Dismiss calibration dialog to prevent window leak
        dismissCalibrationDialog()
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                // Copy and apply low-pass filter to accelerometer data
                applyLowPassFilter(event.values, gravity, filteredGravity)
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                // Copy and apply low-pass filter to magnetometer data
                applyLowPassFilter(event.values, geomagnetic, filteredGeomagnetic)
            }
        }

        // Calculate azimuth using sensor fusion
        calculateAzimuth()
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        // Update current accuracy for calibration monitoring
        currentAccuracy = accuracy

        // Only monitor magnetometer accuracy (critical for compass accuracy)
        if (sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
            when (accuracy) {
                SensorManager.SENSOR_STATUS_UNRELIABLE,
                SensorManager.SENSOR_STATUS_ACCURACY_LOW -> {
                    // Show calibration dialog if not already showing
                    showCalibrationDialog()
                }
                SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM,
                SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> {
                    // Accuracy improved, dismiss dialog if showing
                    dismissCalibrationDialog()
                }
            }
        }
    }

    /**
     * Applies low-pass filter to sensor data to reduce jitter.
     * Formula: filteredValue = α * newValue + (1 - α) * oldValue
     *
     * @param input New sensor values
     * @param output Unfiltered output array
     * @param filtered Filtered output array
     */
    private fun applyLowPassFilter(input: FloatArray, output: FloatArray, filtered: FloatArray) {
        for (i in input.indices) {
            output[i] = input[i]
            filtered[i] = ALPHA * input[i] + (1 - ALPHA) * filtered[i]
        }
    }

    /**
     * Calculates azimuth using sensor fusion (rotation matrix approach).
     * Combines accelerometer and magnetometer data to determine device orientation.
     * Normalizes azimuth to 0-360 degree range.
     */
    private fun calculateAzimuth() {
        val rotationMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)

        // Get rotation matrix from accelerometer and magnetometer
        val success = SensorManager.getRotationMatrix(
            rotationMatrix,
            null,
            filteredGravity,
            filteredGeomagnetic
        )

        if (success) {
            // Get orientation angles from rotation matrix
            SensorManager.getOrientation(rotationMatrix, orientationAngles)

            // Azimuth is the first element (in radians), convert to degrees
            var azimuthInDegrees = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()

            // Normalize to 0-360 range
            azimuthInDegrees = normalizeAzimuth(azimuthInDegrees)

            // Update current azimuth
            currentAzimuth = azimuthInDegrees

            // Update UI on main thread
            runOnUiThread {
                updateUI()
            }
        }
    }

    /**
     * Updates all UI components with current sensor data.
     */
    private fun updateUI() {
        // Update compass dial rotation
        compassView.setBearing(currentAzimuth)

        // Update bearing text
        bearingText.text = "${currentAzimuth.toInt()}°"

        // Update direction text
        directionText.text = getCardinalDirection()
    }

    /**
     * Normalizes azimuth to 0-360 degree range.
     * Handles negative values and ensures smooth wraparound at 0/360 boundary.
     *
     * @param azimuth Raw azimuth value in degrees
     * @return Normalized azimuth (0-360)
     */
    private fun normalizeAzimuth(azimuth: Float): Float {
        var normalized = azimuth

        // Convert negative values to positive (e.g., -10° becomes 350°)
        if (normalized < 0) {
            normalized += 360f
        }

        // Handle values >= 360 (wrap around)
        if (normalized >= 360f) {
            normalized %= 360f
        }

        return normalized
    }

    /**
     * Gets the cardinal direction based on current azimuth.
     * Divides 360 degrees into 8 sectors of 45 degrees each.
     *
     * @return Cardinal direction abbreviation (N, NE, E, SE, S, SW, W, NW)
     */
    fun getCardinalDirection(): String {
        val directions = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val index = ((currentAzimuth + 22.5f) / 45f).toInt() % 8
        return directions[index]
    }

    /**
     * Starts location updates from FusedLocationProviderClient.
     * Requires location permission to be granted.
     */
    private fun startLocationUpdates() {
        if (!hasLocationPermission) {
            return
        }

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            // Permission was revoked
            hasLocationPermission = false
            updateLocationUI()
        }
    }

    /**
     * Stops location updates to conserve battery.
     */
    private fun stopLocationUpdates() {
        if (::fusedLocationClient.isInitialized) {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    /**
     * Shows a calibration dialog when magnetometer accuracy is low.
     * Instructs user to move device in figure-8 pattern for calibration.
     * Dialog auto-dismisses when sensor accuracy improves.
     */
    private fun showCalibrationDialog() {
        // Only show if dialog is not already showing
        if (calibrationDialog?.isShowing == true) {
            return
        }

        calibrationDialog = AlertDialog.Builder(this)
            .setTitle("Compass Calibration Needed")
            .setMessage(
                "The compass accuracy is low due to magnetic interference.\n\n" +
                "To calibrate:\n" +
                "1. Move away from magnetic objects (laptops, metal surfaces, speakers)\n" +
                "2. Move your device in a figure-8 pattern\n" +
                "3. Rotate the device in all directions\n\n" +
                "The dialog will dismiss automatically when calibration is complete."
            )
            .setCancelable(false) // Dialog will auto-dismiss when accuracy improves
            .show()
    }

    /**
     * Dismisses the calibration dialog when magnetometer accuracy improves.
     */
    private fun dismissCalibrationDialog() {
        calibrationDialog?.dismiss()
        calibrationDialog = null
    }

    /**
     * Updates the location-related UI components (coordinates and altitude).
     * Displays GPS coordinates with hemisphere indicators and altitude in meters.
     * Shows appropriate messages when permission is denied or GPS fix is unavailable.
     */
    private fun updateLocationUI() {
        if (!hasLocationPermission) {
            coordinatesText.text = "Location permission denied"
            altitudeText.text = "Altitude: N/A"
            return
        }

        if (currentLatitude != null && currentLongitude != null) {
            // Format coordinates with hemisphere indicators
            val latHemisphere = if (currentLatitude!! >= 0) "N" else "S"
            val lonHemisphere = if (currentLongitude!! >= 0) "E" else "W"
            val latFormatted = String.format("%.4f", kotlin.math.abs(currentLatitude!!))
            val lonFormatted = String.format("%.4f", kotlin.math.abs(currentLongitude!!))
            coordinatesText.text = "$latFormatted° $latHemisphere, $lonFormatted° $lonHemisphere"

            // Display altitude if available
            if (currentAltitude != null) {
                altitudeText.text = String.format("Altitude: %.1f m", currentAltitude)
            } else {
                altitudeText.text = "Altitude: N/A"
            }
        } else {
            coordinatesText.text = "Waiting for GPS..."
            altitudeText.text = "Altitude: -- m"
        }
    }
}
