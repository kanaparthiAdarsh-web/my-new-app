package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

data class MotionOffset(val x: Float, val y: Float)

/**
 * Listens to the device's physical accelerometer sensor and returns smooth filtered offsets
 * for custom parallax, motion tilt, or motion-capture tracking effects.
 */
@Composable
fun rememberAccelerometerSensorOffsets(): State<MotionOffset> {
    val context = LocalContext.current
    val offsets = remember { mutableStateOf(MotionOffset(0f, 0f)) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event != null && event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    // values[0]: tilt left-to-right (invert for natural horizontal parallax)
                    // values[1]: tilt forward-to-backward (vertical parallax)
                    val rawX = -event.values[0]
                    val rawY = event.values[1]

                    val currentX = offsets.value.x
                    val currentY = offsets.value.y
                    
                    // Low-pass filter smoothing coefficient (lower is smoother)
                    val alpha = 0.08f 
                    val filteredX = currentX + alpha * (rawX - currentX)
                    val filteredY = currentY + alpha * (rawY - currentY)

                    offsets.value = MotionOffset(filteredX, filteredY)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    return offsets
}
