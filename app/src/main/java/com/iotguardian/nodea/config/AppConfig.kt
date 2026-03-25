package com.iotguardian.nodea.config

/** 앱 전체 설정 */
object AppConfig {
    // C 폰 (두뇌) 연결 정보
    const val BRAIN_IP = "192.168.219.127"
    const val BRAIN_PORT = 8081

    // 이 폰의 HTTP 서버 포트
    const val SERVER_PORT = 8080

    // 센서 임계값
    const val MOTION_THRESHOLD = 15       // 픽셀 차이 (0-255)
    const val LIGHT_DARK_LUX = 10f        // 어두움 판단 기준 (lux)
    const val SHAKE_THRESHOLD = 15f       // 진동 감지 (m/s²)

    // 센서 수집 간격 (밀리초)
    const val CAMERA_INTERVAL_MS = 2000L
    const val LIGHT_INTERVAL_MS = 10000L
    const val ACCEL_INTERVAL_MS = 5000L

    // 이벤트 쿨다운 (밀리초)
    const val EVENT_COOLDOWN_MS = 30000L

    // 재시도
    const val RETRY_COUNT = 3
    const val RETRY_DELAY_MS = 1000L
}
