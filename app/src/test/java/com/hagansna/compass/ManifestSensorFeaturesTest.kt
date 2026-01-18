package com.hagansna.compass

import org.junit.Test
import java.io.File

/**
 * Test to verify that the required sensor features are declared in AndroidManifest.xml
 * as per PRD requirements (lines 341-349)
 */
class ManifestSensorFeaturesTest {

    @Test
    fun testSensorFeaturesDeclaredInManifest() {
        // Read the AndroidManifest.xml file
        val manifestFile = File("src/main/AndroidManifest.xml")

        assert(manifestFile.exists()) {
            "AndroidManifest.xml file not found at expected location"
        }

        val manifestContent = manifestFile.readText()

        // Verify accelerometer feature is declared
        assert(manifestContent.contains("android.hardware.sensor.accelerometer")) {
            "Accelerometer sensor feature must be declared in AndroidManifest.xml"
        }

        // Verify compass (magnetometer) feature is declared
        assert(manifestContent.contains("android.hardware.sensor.compass")) {
            "Compass sensor feature must be declared in AndroidManifest.xml"
        }

        // Verify features are properly formatted as uses-feature tags
        assert(manifestContent.contains("<uses-feature") &&
               manifestContent.contains("android.hardware.sensor.accelerometer")) {
            "Accelerometer must be declared using <uses-feature> tag"
        }

        assert(manifestContent.contains("<uses-feature") &&
               manifestContent.contains("android.hardware.sensor.compass")) {
            "Compass must be declared using <uses-feature> tag"
        }
    }

    @Test
    fun testSensorFeaturesAreRequired() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        // Verify accelerometer is marked as required
        val accelerometerPattern = """<uses-feature\s+android:name="android\.hardware\.sensor\.accelerometer"\s+android:required="true"\s*/>""".toRegex()
        assert(accelerometerPattern.containsMatchIn(manifestContent)) {
            "Accelerometer feature must be declared with android:required=\"true\""
        }

        // Verify compass is marked as required
        val compassPattern = """<uses-feature\s+android:name="android\.hardware\.sensor\.compass"\s+android:required="true"\s*/>""".toRegex()
        assert(compassPattern.containsMatchIn(manifestContent)) {
            "Compass feature must be declared with android:required=\"true\""
        }
    }

    @Test
    fun testBothSensorFeaturesPresent() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        // Count occurrences of sensor feature declarations
        val accelerometerCount = manifestContent.split("android.hardware.sensor.accelerometer").size - 1
        val compassCount = manifestContent.split("android.hardware.sensor.compass").size - 1

        assert(accelerometerCount >= 1) {
            "Accelerometer sensor feature not found in manifest"
        }

        assert(compassCount >= 1) {
            "Compass sensor feature not found in manifest"
        }
    }

    @Test
    fun testSensorFeaturesPreventIncompatibleInstallation() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        // Verify both sensors are marked as required=true to prevent installation on devices without sensors
        assert(manifestContent.contains("android.hardware.sensor.accelerometer") &&
               manifestContent.contains("required=\"true\"")) {
            "Accelerometer must be required to prevent installation on incompatible devices"
        }

        assert(manifestContent.contains("android.hardware.sensor.compass") &&
               manifestContent.contains("required=\"true\"")) {
            "Compass must be required to prevent installation on incompatible devices"
        }
    }
}
