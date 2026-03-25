package com.iotguardian.nodea.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import com.iotguardian.nodea.config.AppConfig
import kotlin.math.sqrt

/** 가속도계 - 진동/낙하 감지 */
class AccelerometerSensor(context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    var currentMagnitude: Float = 0f; private set
    var onShakeDetected: ((Float) -> Unit)? = null

    fun start() {
        accelSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            Log.d("AccelSensor", "가속도계 시작")
        } ?: Log.w("AccelSensor", "가속도계 없음")
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        // 중력 제외한 동적 가속도 크기
        currentMagnitude = sqrt(x * x + y * y + z * z) - SensorManager.GRAVITY_EARTH
        if (currentMagnitude > AppConfig.SHAKE_THRESHOLD) {
            onShakeDetected?.invoke(currentMagnitude)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
