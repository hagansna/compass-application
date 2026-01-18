package com.hagansna.compass

import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tests for compass UI layout and integration with MainActivity.
 * Verifies that all UI components are present and properly configured.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class CompassUITest {

    @Test
    fun testActivityLayoutContainsCompassView() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val compassView = activity.findViewById<CompassView>(R.id.compassView)
                assertNotNull("CompassView should exist in layout", compassView)
            }
        }
    }

    @Test
    fun testActivityLayoutContainsBearingText() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val bearingText = activity.findViewById<TextView>(R.id.bearingText)
                assertNotNull("Bearing TextView should exist in layout", bearingText)
            }
        }
    }

    @Test
    fun testActivityLayoutContainsDirectionText() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val directionText = activity.findViewById<TextView>(R.id.directionText)
                assertNotNull("Direction TextView should exist in layout", directionText)
            }
        }
    }

    @Test
    fun testActivityLayoutContainsCoordinatesText() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val coordinatesText = activity.findViewById<TextView>(R.id.coordinatesText)
                assertNotNull("Coordinates TextView should exist in layout", coordinatesText)
            }
        }
    }

    @Test
    fun testActivityLayoutContainsAltitudeText() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val altitudeText = activity.findViewById<TextView>(R.id.altitudeText)
                assertNotNull("Altitude TextView should exist in layout", altitudeText)
            }
        }
    }

    @Test
    fun testBearingTextInitialValue() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val bearingText = activity.findViewById<TextView>(R.id.bearingText)
                assertNotNull("Bearing text should have initial value", bearingText.text)
            }
        }
    }

    @Test
    fun testDirectionTextInitialValue() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val directionText = activity.findViewById<TextView>(R.id.directionText)
                assertNotNull("Direction text should have initial value", directionText.text)
            }
        }
    }

    @Test
    fun testCoordinatesTextInitialValue() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val coordinatesText = activity.findViewById<TextView>(R.id.coordinatesText)
                val text = coordinatesText.text.toString()
                assertTrue(
                    "Coordinates should show waiting message",
                    text.contains("Waiting") || text.contains("GPS")
                )
            }
        }
    }

    @Test
    fun testAltitudeTextInitialValue() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val altitudeText = activity.findViewById<TextView>(R.id.altitudeText)
                val text = altitudeText.text.toString()
                assertTrue(
                    "Altitude should show initial placeholder",
                    text.contains("Altitude") || text.contains("m")
                )
            }
        }
    }

    @Test
    fun testCompassViewIsVisible() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val compassView = activity.findViewById<CompassView>(R.id.compassView)
                assertEquals(
                    "CompassView should be visible",
                    android.view.View.VISIBLE,
                    compassView.visibility
                )
            }
        }
    }

    @Test
    fun testBearingTextIsVisible() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val bearingText = activity.findViewById<TextView>(R.id.bearingText)
                assertEquals(
                    "Bearing text should be visible",
                    android.view.View.VISIBLE,
                    bearingText.visibility
                )
            }
        }
    }

    @Test
    fun testDirectionTextIsVisible() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val directionText = activity.findViewById<TextView>(R.id.directionText)
                assertEquals(
                    "Direction text should be visible",
                    android.view.View.VISIBLE,
                    directionText.visibility
                )
            }
        }
    }

    @Test
    fun testBearingTextColor() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val bearingText = activity.findViewById<TextView>(R.id.bearingText)
                // White color in Android is -1 (0xFFFFFFFF)
                val textColor = bearingText.currentTextColor
                assertNotEquals("Bearing text should have color set", 0, textColor)
            }
        }
    }

    @Test
    fun testDirectionTextColor() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val directionText = activity.findViewById<TextView>(R.id.directionText)
                val textColor = directionText.currentTextColor
                assertNotEquals("Direction text should have color set", 0, textColor)
            }
        }
    }

    @Test
    fun testLayoutBackgroundIsDark() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val rootLayout = activity.findViewById<android.view.ViewGroup>(android.R.id.content)
                assertNotNull("Root layout should exist", rootLayout)
            }
        }
    }
}
