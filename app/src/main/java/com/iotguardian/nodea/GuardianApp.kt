package com.iotguardian.nodea

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

/** 앱 초기화 - 알림 채널 생성 */
class GuardianApp : Application() {
    companion object {
        const val CHANNEL_ID = "guardian_service"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "IoT Guardian 센서 노드",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "센서 모니터링 서비스 실행 중"
            }
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }
}
