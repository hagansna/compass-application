package com.hagansna.compass

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Custom view that displays a traditional circular compass dial with rotating animation.
 * The dial rotates smoothly in the opposite direction to device rotation.
 * Displays cardinal directions (N, NE, E, SE, S, SW, W, NW) around the compass dial.
 */
class CompassView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Paint objects for drawing
    private val dialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 8f
        color = 0xFF2196F3.toInt() // Blue color
    }

    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = 0xFFB0B0B0.toInt() // Light gray
    }

    private val cardinalTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = 0xFFFFFFFF.toInt() // White for cardinal directions
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt() // White text
        textAlign = Paint.Align.CENTER
        textSize = 48f
    }

    private val northIndicatorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFFF44336.toInt() // Red color for north indicator
    }

    // Current rotation angle (in degrees)
    private var currentRotation = 0f

    // Target rotation angle for animation
    private var targetRotation = 0f

    // Animation object
    private var rotationAnimator: ValueAnimator? = null

    // Cardinal directions
    private val cardinalDirections = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")

    /**
     * Sets the bearing (azimuth) and animates the compass dial rotation.
     * The dial rotates in the opposite direction to device rotation.
     *
     * @param bearing Current azimuth in degrees (0-360)
     */
    fun setBearing(bearing: Float) {
        // The dial should rotate opposite to the device rotation
        // If device points north (0°), dial should show N at top
        // If device points east (90°), dial should rotate 90° counterclockwise
        targetRotation = -bearing

        // Handle 360°/0° wraparound to ensure smooth rotation
        val diff = targetRotation - currentRotation
        if (diff > 180f) {
            currentRotation += 360f
        } else if (diff < -180f) {
            currentRotation -= 360f
        }

        // Animate rotation with 200ms duration
        animateRotation()
    }

    /**
     * Animates the rotation from current position to target position.
     * Uses 200ms duration with linear interpolation for smooth animation.
     */
    private fun animateRotation() {
        rotationAnimator?.cancel()

        rotationAnimator = ValueAnimator.ofFloat(currentRotation, targetRotation).apply {
            duration = 200
            interpolator = LinearInterpolator()
            addUpdateListener { animation ->
                currentRotation = animation.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val radius = min(width, height) / 2f - 60f // Leave margin for text

        // Save canvas state
        canvas.save()

        // Rotate canvas for dial rotation
        canvas.rotate(currentRotation, centerX, centerY)

        // Draw outer circle
        canvas.drawCircle(centerX, centerY, radius, dialPaint)

        // Draw tick marks and cardinal directions
        for (i in 0 until 360 step 5) {
            val angle = Math.toRadians(i.toDouble())
            val startRadius = radius - 20f
            val endRadius: Float
            val paint: Paint

            // Determine tick length and paint based on angle
            when {
                i % 90 == 0 -> {
                    // Cardinal directions (N, E, S, W) - longest ticks
                    endRadius = radius - 50f
                    paint = cardinalTickPaint
                }
                i % 45 == 0 -> {
                    // Intercardinal directions (NE, SE, SW, NW) - medium ticks
                    endRadius = radius - 40f
                    paint = cardinalTickPaint
                }
                i % 15 == 0 -> {
                    // Major ticks every 15 degrees
                    endRadius = radius - 35f
                    paint = tickPaint
                }
                else -> {
                    // Minor ticks every 5 degrees
                    endRadius = radius - 25f
                    paint = tickPaint
                }
            }

            val startX = centerX + startRadius * sin(angle).toFloat()
            val startY = centerY - startRadius * cos(angle).toFloat()
            val endX = centerX + endRadius * sin(angle).toFloat()
            val endY = centerY - endRadius * cos(angle).toFloat()

            canvas.drawLine(startX, startY, endX, endY, paint)
        }

        // Draw cardinal direction labels
        val textRadius = radius - 80f
        for (i in cardinalDirections.indices) {
            val angle = Math.toRadians((i * 45).toDouble())
            val textX = centerX + textRadius * sin(angle).toFloat()
            val textY = centerY - textRadius * cos(angle).toFloat() + 16f // Offset for text centering

            canvas.drawText(cardinalDirections[i], textX, textY, textPaint)
        }

        // Restore canvas state
        canvas.restore()

        // Draw fixed north indicator (red triangle/arrow at top center)
        // This doesn't rotate with the dial
        drawNorthIndicator(canvas, centerX, centerY, radius)
    }

    /**
     * Draws a fixed north indicator (red triangle) at the top center.
     * This indicator doesn't rotate and always points upward relative to the device.
     *
     * @param canvas Canvas to draw on
     * @param centerX Center X coordinate
     * @param centerY Center Y coordinate
     * @param radius Radius of compass dial
     */
    private fun drawNorthIndicator(canvas: Canvas, centerX: Float, centerY: Float, radius: Float) {
        val indicatorSize = 30f
        val topY = centerY - radius + 15f

        // Draw triangle pointing upward
        val path = android.graphics.Path().apply {
            moveTo(centerX, topY - indicatorSize) // Top point
            lineTo(centerX - indicatorSize / 2, topY) // Bottom left
            lineTo(centerX + indicatorSize / 2, topY) // Bottom right
            close()
        }

        canvas.drawPath(path, northIndicatorPaint)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // Make the view square (use the smaller dimension)
        val size = min(
            MeasureSpec.getSize(widthMeasureSpec),
            MeasureSpec.getSize(heightMeasureSpec)
        )
        setMeasuredDimension(size, size)
    }
}
