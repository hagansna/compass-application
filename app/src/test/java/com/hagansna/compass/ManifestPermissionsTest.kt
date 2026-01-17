package com.hagansna.compass

import org.junit.Test
import java.io.File

/**
 * Test to verify that the required location permissions are declared in AndroidManifest.xml
 */
class ManifestPermissionsTest {

    @Test
    fun testLocationPermissionsDeclaredInManifest() {
        // Read the AndroidManifest.xml file
        val manifestFile = File("src/main/AndroidManifest.xml")

        assert(manifestFile.exists()) {
            "AndroidManifest.xml file not found at expected location"
        }

        val manifestContent = manifestFile.readText()

        // Verify ACCESS_FINE_LOCATION is declared
        assert(manifestContent.contains("android.permission.ACCESS_FINE_LOCATION")) {
            "ACCESS_FINE_LOCATION permission must be declared in AndroidManifest.xml"
        }

        // Verify ACCESS_COARSE_LOCATION is declared
        assert(manifestContent.contains("android.permission.ACCESS_COARSE_LOCATION")) {
            "ACCESS_COARSE_LOCATION permission must be declared in AndroidManifest.xml"
        }

        // Verify permissions are properly formatted as uses-permission tags
        assert(manifestContent.contains("<uses-permission") &&
               manifestContent.contains("ACCESS_FINE_LOCATION")) {
            "ACCESS_FINE_LOCATION must be declared using <uses-permission> tag"
        }

        assert(manifestContent.contains("<uses-permission") &&
               manifestContent.contains("ACCESS_COARSE_LOCATION")) {
            "ACCESS_COARSE_LOCATION must be declared using <uses-permission> tag"
        }
    }

    @Test
    fun testBothLocationPermissionsPresent() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        val fineLocationPattern = """<uses-permission\s+android:name="android\.permission\.ACCESS_FINE_LOCATION"\s*/>""".toRegex()
        val coarseLocationPattern = """<uses-permission\s+android:name="android\.permission\.ACCESS_COARSE_LOCATION"\s*/>""".toRegex()

        assert(fineLocationPattern.containsMatchIn(manifestContent)) {
            "ACCESS_FINE_LOCATION permission not properly declared"
        }

        assert(coarseLocationPattern.containsMatchIn(manifestContent)) {
            "ACCESS_COARSE_LOCATION permission not properly declared"
        }
    }
}
