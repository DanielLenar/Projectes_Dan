package com.example.mapd.ui.components

import android.view.MotionEvent
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.gestures.RotationGestureOverlay
import kotlin.math.abs
import kotlin.math.atan2

/**
 * Smart rotation gesture overlay.
 * Enforces a 500ms hold delay or 12° angular threshold before enabling rotation,
 * preventing accidental map spinning during two-finger pinch-to-zoom gestures.
 */
class SmartRotationOverlay(
    mapView: MapView,
) : RotationGestureOverlay(mapView) {

    private var twoFingerDownTime = 0L
    private var initialAngle = 0f
    private var isRotationUnlocked = false

    override fun onTouchEvent(event: MotionEvent, mapView: MapView): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount == 2) {
                    twoFingerDownTime = System.currentTimeMillis()
                    initialAngle = calculateTouchAngle(event)
                    isRotationUnlocked = false
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount == 2) {
                    val elapsedTime = System.currentTimeMillis() - twoFingerDownTime
                    val currentAngle = calculateTouchAngle(event)
                    var angleDelta = abs(currentAngle - initialAngle)
                    if (angleDelta > 180f) angleDelta = 360f - angleDelta

                    // Unlock rotation if held for >= 450ms or intentional rotation > 12°
                    if (elapsedTime >= 450L || angleDelta >= 12f) {
                        isRotationUnlocked = true
                    }

                    if (!isRotationUnlocked) {
                        // Rotation locked - allow zoom without spinning map
                        return false
                    }
                }
            }
            MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP -> {
                if (event.pointerCount <= 2) {
                    isRotationUnlocked = false
                }
            }
        }
        return super.onTouchEvent(event, mapView)
    }

    private fun calculateTouchAngle(event: MotionEvent): Float {
        val dx = (event.getX(1) - event.getX(0)).toDouble()
        val dy = (event.getY(1) - event.getY(0)).toDouble()
        return Math.toDegrees(atan2(dy, dx)).toFloat()
    }
}
