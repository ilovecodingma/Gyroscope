package com.example.gyroscope

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var gyroscope: Sensor? = null

    private lateinit var tvX: TextView
    private lateinit var tvY: TextView
    private lateinit var tvZ: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvRotationX: TextView
    private lateinit var tvRotationY: TextView
    private lateinit var tvRotationZ: TextView

    // Accumulated rotation angles (in degrees)
    private var rotationX = 0f
    private var rotationY = 0f
    private var rotationZ = 0f
    private var lastTimestamp: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        tvX = findViewById(R.id.tvX)
        tvY = findViewById(R.id.tvY)
        tvZ = findViewById(R.id.tvZ)
        tvStatus = findViewById(R.id.tvStatus)
        tvRotationX = findViewById(R.id.tvRotationX)
        tvRotationY = findViewById(R.id.tvRotationY)
        tvRotationZ = findViewById(R.id.tvRotationZ)

        // Initialize sensor manager
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        if (gyroscope == null) {
            tvStatus.text = "Gyroscope sensor not available on this device"
        } else {
            tvStatus.text = "Gyroscope sensor ready"
        }

        // Reset button
        findViewById<android.widget.Button>(R.id.btnReset).setOnClickListener {
            rotationX = 0f
            rotationY = 0f
            rotationZ = 0f
            updateRotationDisplay()
        }
    }

    override fun onResume() {
        super.onResume()
        gyroscope?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
            tvStatus.text = "Listening to gyroscope..."
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            if (it.sensor.type == Sensor.TYPE_GYROSCOPE) {
                // Angular velocity in rad/s
                val x = it.values[0]
                val y = it.values[1]
                val z = it.values[2]

                // Display angular velocity (rad/s)
                tvX.text = String.format("X: %.4f rad/s", x)
                tvY.text = String.format("Y: %.4f rad/s", y)
                tvZ.text = String.format("Z: %.4f rad/s", z)

                // Calculate rotation angle
                if (lastTimestamp != 0L) {
                    val dt = (it.timestamp - lastTimestamp) * NS2S

                    // Only update if there's meaningful rotation
                    if (abs(x) > EPSILON) rotationX += Math.toDegrees((x * dt).toDouble()).toFloat()
                    if (abs(y) > EPSILON) rotationY += Math.toDegrees((y * dt).toDouble()).toFloat()
                    if (abs(z) > EPSILON) rotationZ += Math.toDegrees((z * dt).toDouble()).toFloat()

                    updateRotationDisplay()
                }
                lastTimestamp = it.timestamp
            }
        }
    }

    private fun updateRotationDisplay() {
        tvRotationX.text = String.format("Rotation X: %.1f°", rotationX)
        tvRotationY.text = String.format("Rotation Y: %.1f°", rotationY)
        tvRotationZ.text = String.format("Rotation Z: %.1f°", rotationZ)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        val accuracyText = when (accuracy) {
            SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "High"
            SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Medium"
            SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "Low"
            else -> "Unreliable"
        }
        tvStatus.text = "Accuracy: $accuracyText"
    }

    companion object {
        private const val NS2S = 1.0f / 1_000_000_000.0f // nanoseconds to seconds
        private const val EPSILON = 0.01f // threshold to filter noise
    }
}
