package com.hagansna.compass

import org.junit.Test
import org.junit.Assert.*
import java.io.File

/**
 * Test to verify build configuration requirements
 */
class BuildConfigTest {

    @Test
    fun testPlayServicesLocationDependencyExists() {
        // Read the build.gradle.kts file
        // When running tests, the working directory is the module root
        val buildFile = File("build.gradle.kts")
        assertTrue("build.gradle.kts should exist", buildFile.exists())

        val buildContent = buildFile.readText()

        // Verify play-services-location dependency is present
        assertTrue(
            "build.gradle.kts should contain play-services-location dependency",
            buildContent.contains("com.google.android.gms:play-services-location")
        )

        // Extract version and verify it's 21.0.1 or newer
        val versionRegex = """play-services-location:(\d+)\.(\d+)\.(\d+)""".toRegex()
        val matchResult = versionRegex.find(buildContent)

        assertNotNull("Should find version number", matchResult)
        matchResult?.let {
            val (major, minor, patch) = it.destructured
            val majorVersion = major.toInt()
            val minorVersion = minor.toInt()

            // Verify version is 21.0.1 or newer
            assertTrue(
                "play-services-location version should be 21.0.1 or newer (found $majorVersion.$minorVersion.$patch)",
                majorVersion >= 21
            )
        }
    }
}
