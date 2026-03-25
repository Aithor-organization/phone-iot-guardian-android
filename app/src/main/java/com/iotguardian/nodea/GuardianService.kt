package com.iotguardian.nodea

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.iotguardian.nodea.action.ActionExecutor
import com.iotguardian.nodea.config.AppConfig
import com.iotguardian.nodea.network.EventReporter
import com.iotguardian.nodea.sensor.AccelerometerSensor
import com.iotguardian.nodea.sensor.LightSensor
import com.iotguardian.nodea.server.HttpServer
import kotlinx.coroutines.*

/** 포그라운드 서비스 - 백그라운드에서 센서 모니터링 + HTTP 서버 실행 */
class GuardianService : Service() {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private lateinit var lightSensor: LightSensor
    private lateinit var accelSensor: AccelerometerSensor
    private lateinit var actionExecutor: ActionExecutor
    private lateinit var httpServer: HttpServer
    private lateinit var reporter: EventReporter
    private var lastEventTime = 0L

    override fun onCreate() {
        super.onCreate()
        reporter = EventReporter()
        lightSensor = LightSensor(this)
        accelSensor = AccelerometerSensor(this)
        actionExecutor = ActionExecutor(this)
        httpServer = HttpServer(lightSensor, accelSensor, actionExecutor)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(1, createNotification())

        // HTTP 서버 시작
        httpServer.start()

        // 센서 시작
        lightSensor.start()
        accelSensor.start()

        // 조도 변화 이벤트
        lightSensor.onDarkChanged = { isDark ->
            sendEventThrottled(if (isDark) "dark_detected" else "bright_detected",
                mapOf("lux" to lightSensor.currentLux.toString()))
        }

        // 진동 감지 이벤트
        accelSensor.onShakeDetected = { magnitude ->
            sendEventThrottled("shake", mapOf("magnitude" to magnitude.toString()))
        }

        Log.d("GuardianService", "서비스 시작 완료")
        return START_STICKY
    }

    /** 쿨다운 적용하여 이벤트 전송 */
    private fun sendEventThrottled(eventType: String, data: Map<String, String>) {
        val now = System.currentTimeMillis()
        if (now - lastEventTime < AppConfig.EVENT_COOLDOWN_MS) return
        lastEventTime = now

        scope.launch {
            reporter.sendEvent(EventReporter.SensorEvent(
                event_type = eventType,
                data = data
            ))
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, GuardianApp.CHANNEL_ID)
            .setContentTitle("IoT Guardian 센서 노드")
            .setContentText("센서 모니터링 실행 중 (포트 ${AppConfig.SERVER_PORT})")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    override fun onDestroy() {
        httpServer.stop()
        lightSensor.stop()
        accelSensor.stop()
        scope.cancel()
        Log.d("GuardianService", "서비스 종료")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
