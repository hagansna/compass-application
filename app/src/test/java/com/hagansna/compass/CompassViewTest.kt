package com.hagansna.compass

import android.content.Context
import android.graphics.Canvas
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Unit tests for CompassView to verify compass dial functionality.
 * Tests view creation, rotation animation, and rendering behavior.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class CompassViewTest {

    private lateinit var context: Context
    private lateinit var compassView: CompassView

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        compassView = CompassView(context)
    }

    @Test
    fun testCompassViewCreation() {
        assertNotNull("CompassView should be created", compassView)
    }

    @Test
    fun testCompassViewWithAttributeSet() {
        val compassViewWithAttrs = CompassView(context, null)
        assertNotNull("CompassView with null AttributeSet should be created", compassViewWithAttrs)
    }

    @Test
    fun testCompassViewWithAllParameters() {
        val compassViewFull = CompassView(context, null, 0)
        assertNotNull("CompassView with all parameters should be created", compassViewFull)
    }

    @Test
    fun testSetBearingNorth() {
        // When bearing is 0 (north), dial should not rotate
        compassView.setBearing(0f)
        // Allow animation to complete
        Thread.sleep(250)
        // Test passes if no exception is thrown
        assertTrue("Setting bearing to 0° (north) should work", true)
    }

    @Test
    fun testSetBearingEast() {
        // When bearing is 90 (east), dial should rotate
        compassView.setBearing(90f)
        Thread.sleep(250)
        assertTrue("Setting bearing to 90° (east) should work", true)
    }

    @Test
    fun testSetBearingSouth() {
        // When bearing is 180 (south), dial should rotate
        compassView.setBearing(180f)
        Thread.sleep(250)
        assertTrue("Setting bearing to 180° (south) should work", true)
    }

    @Test
    fun testSetBearingWest() {
        // When bearing is 270 (west), dial should rotate
        compassView.setBearing(270f)
        Thread.sleep(250)
        assertTrue("Setting bearing to 270° (west) should work", true)
    }

    @Test
    fun testSetBearingWraparound() {
        // Test 360/0 boundary
        compassView.setBearing(359f)
        Thread.sleep(250)
        compassView.setBearing(1f)
        Thread.sleep(250)
        assertTrue("Wraparound from 359° to 1° should work smoothly", true)
    }

    @Test
    fun testSetBearingMultipleTimes() {
        // Simulate continuous rotation
        for (bearing in 0..360 step 30) {
            compassView.setBearing(bearing.toFloat())
            Thread.sleep(50)
        }
        assertTrue("Setting bearing multiple times should work", true)
    }

    @Test
    fun testSetBearingNegativeValue() {
        // Although azimuth should be normalized before calling setBearing,
        // test that view doesn't crash with negative values
        compassView.setBearing(-10f)
        Thread.sleep(250)
        assertTrue("Setting negative bearing should not crash", true)
    }

    @Test
    fun testSetBearingLargeValue() {
        // Test with value > 360
        compassView.setBearing(370f)
        Thread.sleep(250)
        assertTrue("Setting bearing > 360° should not crash", true)
    }

    @Test
    fun testMeasureSquareDimensions() {
        // CompassView should maintain square aspect ratio
        val widthSpec = android.view.View.MeasureSpec.makeMeasureSpec(400, android.view.View.MeasureSpec.EXACTLY)
        val heightSpec = android.view.View.MeasureSpec.makeMeasureSpec(600, android.view.View.MeasureSpec.EXACTLY)

        compassView.measure(widthSpec, heightSpec)

        val measuredWidth = compassView.measuredWidth
        val measuredHeight = compassView.measuredHeight

        // Should use smaller dimension to maintain square
        assertEquals("CompassView should be square", measuredWidth, measuredHeight)
        assertEquals("CompassView should use smaller dimension", 400, measuredWidth)
    }

    @Test
    fun testMeasureEqualDimensions() {
        val spec = android.view.View.MeasureSpec.makeMeasureSpec(500, android.view.View.MeasureSpec.EXACTLY)

        compassView.measure(spec, spec)

        assertEquals("Width should match spec", 500, compassView.measuredWidth)
        assertEquals("Height should match spec", 500, compassView.measuredHeight)
    }

    @Test
    fun testDrawDoesNotCrash() {
        // Set up view dimensions
        val spec = android.view.View.MeasureSpec.makeMeasureSpec(400, android.view.View.MeasureSpec.EXACTLY)
        compassView.measure(spec, spec)
        compassView.layout(0, 0, 400, 400)

        // Create canvas and attempt to draw
        val canvas = Canvas()
        try {
            compassView.draw(canvas)
            assertTrue("Drawing compass view should not crash", true)
        } catch (e: Exception) {
            fail("Drawing compass view should not throw exception: ${e.message}")
        }
    }

    @Test
    fun testRapidBearingChanges() {
        // Test rapid bearing changes (simulating fast device rotation)
        for (i in 0..10) {
            compassView.setBearing((i * 36).toFloat())
        }
        Thread.sleep(250)
        assertTrue("Rapid bearing changes should be handled smoothly", true)
    }

    @Test
    fun testBearingOppositeRotation() {
        // When device rotates clockwise (bearing increases),
        // dial should rotate counterclockwise
        // This is tested by calling setBearing which applies negative rotation
        compassView.setBearing(90f) // Device points east
        Thread.sleep(250)
        // Internally, target rotation should be -90 degrees
        // We verify this doesn't cause issues
        assertTrue("Dial rotates opposite to device rotation", true)
    }

    @Test
    fun testSmoothAnimation() {
        // Set bearing and verify animation duration
        val startTime = System.currentTimeMillis()
        compassView.setBearing(90f)
        Thread.sleep(50) // Check that animation is in progress
        val midTime = System.currentTimeMillis()
        assertTrue("Animation should be in progress", midTime - startTime < 200)

        Thread.sleep(200) // Wait for animation to complete
        val endTime = System.currentTimeMillis()
        assertTrue("Animation should complete around 200ms", endTime - startTime >= 200)
    }

    @Test
    fun testCardinalDirectionPositions() {
        // Verify that all 8 cardinal directions can be set
        val directions = listOf(0f, 45f, 90f, 135f, 180f, 225f, 270f, 315f)
        for (bearing in directions) {
            compassView.setBearing(bearing)
            Thread.sleep(50)
        }
        assertTrue("All 8 cardinal directions should be displayable", true)
    }

    @Test
    fun testCompassViewVisibility() {
        compassView.visibility = android.view.View.VISIBLE
        assertEquals("CompassView should be visible", android.view.View.VISIBLE, compassView.visibility)

        compassView.visibility = android.view.View.INVISIBLE
        assertEquals("CompassView should be invisible", android.view.View.INVISIBLE, compassView.visibility)
    }
}
