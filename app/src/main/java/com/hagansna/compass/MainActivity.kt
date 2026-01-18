package com.hagansna.compass

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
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

    // Permission request launcher
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true -> {
                // Fine location access granted
                Toast.makeText(this, "Location permission granted", Toast.LENGTH_SHORT).show()
                // TODO: Start location updates in future implementation
            }
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> {
                // Coarse location access granted
                Toast.makeText(this, "Location permission granted", Toast.LENGTH_SHORT).show()
                // TODO: Start location updates in future implementation
            }
            else -> {
                // No location access granted
                Toast.makeText(
                    this,
                    "Location permission denied. GPS features unavailable.",
                    Toast.LENGTH_LONG
                ).show()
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

        // Request location permissions on first launch
        checkAndRequestLocationPermissions()
    }

    /**
     * Checks if location permissions are granted and requests them if not.
     * Shows a rationale dialog explaining why permissions are needed before requesting.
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

        if (!hasFineLocation && !hasCoarseLocation) {
            // Show rationale dialog before requesting permission
            showLocationPermissionRationale()
        }
    }

    /**
     * Shows a dialog explaining why location permission is needed.
     * Displays rationale before requesting location permissions.
     */
    private fun showLocationPermissionRationale() {
        AlertDialog.Builder(this)
            .setTitle("Location Permission Required")
            .setMessage("This app needs location permission to display GPS coordinates and altitude. The compass will work without this permission, but location features will be unavailable.")
            .setPositiveButton("Grant Permission") { _, _ ->
                // Request location permissions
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
            .setCancelable(false)
            .show()
    }

    override fun onResume() {
        super.onResume()
        // Register sensor listeners
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        magnetometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        // Unregister sensor listeners to save battery
        sensorManager.unregisterListener(this)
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
}
