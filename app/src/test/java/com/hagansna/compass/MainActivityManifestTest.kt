package com.hagansna.compass

import org.junit.Test
import java.io.File

/**
 * Test to verify that MainActivity is properly declared in AndroidManifest.xml
 * with the correct theme, orientation, and launch intent filter.
 */
class MainActivityManifestTest {

    @Test
    fun testMainActivityDeclaredInManifest() {
        // Read the AndroidManifest.xml file
        val manifestFile = File("src/main/AndroidManifest.xml")

        assert(manifestFile.exists()) {
            "AndroidManifest.xml file not found at expected location"
        }

        val manifestContent = manifestFile.readText()

        // Verify MainActivity is declared
        assert(manifestContent.contains("android:name=\".MainActivity\"")) {
            "MainActivity must be declared in AndroidManifest.xml with android:name=\".MainActivity\""
        }
    }

    @Test
    fun testMainActivityHasPortraitOrientation() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        // Verify portrait orientation is set
        assert(manifestContent.contains("android:screenOrientation=\"portrait\"")) {
            "MainActivity must have android:screenOrientation=\"portrait\" to lock orientation"
        }
    }

    @Test
    fun testMainActivityIsExported() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        // Verify activity is exported (required for activities with intent filters on Android 12+)
        assert(manifestContent.contains("android:exported=\"true\"")) {
            "MainActivity must have android:exported=\"true\" for MAIN/LAUNCHER activities"
        }
    }

    @Test
    fun testMainActivityHasTheme() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        // Verify activity has a theme (dark theme)
        assert(manifestContent.contains("android:theme=\"@style/Theme.Compass\"")) {
            "MainActivity must reference dark theme @style/Theme.Compass"
        }
    }

    @Test
    fun testMainActivityHasMainLauncherIntentFilter() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        // Verify MAIN action is present
        assert(manifestContent.contains("<action android:name=\"android.intent.action.MAIN\" />")) {
            "MainActivity must have MAIN action in intent filter"
        }

        // Verify LAUNCHER category is present
        assert(manifestContent.contains("<category android:name=\"android.intent.category.LAUNCHER\" />")) {
            "MainActivity must have LAUNCHER category in intent filter"
        }
    }

    @Test
    fun testMainActivityStructureIsComplete() {
        val manifestFile = File("src/main/AndroidManifest.xml")
        val manifestContent = manifestFile.readText()

        // Extract the activity section for MainActivity
        val activityPattern = """<activity[^>]*android:name="\.MainActivity"[^>]*>.*?</activity>""".toRegex(RegexOption.DOT_MATCHES_ALL)
        val activityMatch = activityPattern.find(manifestContent)

        assert(activityMatch != null) {
            "MainActivity activity block not found or malformed"
        }

        val activitySection = activityMatch!!.value

        // Verify all required attributes and elements are present
        val requiredElements = listOf(
            "android:name=\".MainActivity\"",
            "android:exported=\"true\"",
            "android:screenOrientation=\"portrait\"",
            "android:theme=\"@style/Theme.Compass\"",
            "<intent-filter>",
            "<action android:name=\"android.intent.action.MAIN\" />",
            "<category android:name=\"android.intent.category.LAUNCHER\" />"
        )

        requiredElements.forEach { element ->
            assert(activitySection.contains(element)) {
                "MainActivity missing required element: $element"
            }
        }
    }

    @Test
    fun testMainActivityClassExists() {
        // Verify the MainActivity.kt file exists
        val mainActivityFile = File("src/main/java/com/hagansna/compass/MainActivity.kt")

        assert(mainActivityFile.exists()) {
            "MainActivity.kt file must exist at src/main/java/com/hagansna/compass/MainActivity.kt"
        }

        val mainActivityContent = mainActivityFile.readText()

        // Verify the class is properly defined
        assert(mainActivityContent.contains("class MainActivity")) {
            "MainActivity class must be defined in MainActivity.kt"
        }

        // Verify it extends AppCompatActivity
        assert(mainActivityContent.contains(": AppCompatActivity()")) {
            "MainActivity must extend AppCompatActivity"
        }

        // Verify the package is correct
        assert(mainActivityContent.contains("package com.hagansna.compass")) {
            "MainActivity must be in package com.hagansna.compass"
        }
    }
}
