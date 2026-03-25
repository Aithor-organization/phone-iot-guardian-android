package com.iotguardian.nodea.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import com.iotguardian.nodea.config.AppConfig

/** 조도 센서 모니터링 */
class LightSensor(context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    var currentLux: Float = 0f; private set
    var isDark: Boolean = false; private set
    var onDarkChanged: ((Boolean) -> Unit)? = null

    fun start() {
        lightSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            Log.d("LightSensor", "조도 센서 시작")
        } ?: Log.w("LightSensor", "조도 센서 없음")
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        currentLux = event.values[0]
        val wasDark = isDark
        isDark = currentLux < AppConfig.LIGHT_DARK_LUX
        if (isDark != wasDark) {
            onDarkChanged?.invoke(isDark)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
