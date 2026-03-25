package com.iotguardian.nodea.network

import android.util.Log
import com.iotguardian.nodea.config.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/** C 폰(두뇌)에 센서 이벤트를 HTTP POST로 전송 */
class EventReporter {
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }
    private val url = "http://${AppConfig.BRAIN_IP}:${AppConfig.BRAIN_PORT}/sensor/vision"

    @Serializable
    data class SensorEvent(
        val node_id: String = "node_a",
        val event_type: String,
        val data: Map<String, String> = emptyMap(),
        val image: String? = null
    )

    /** 이벤트 전송 (재시도 포함) */
    suspend fun sendEvent(event: SensorEvent): Boolean = withContext(Dispatchers.IO) {
        val body = json.encodeToString(event)
            .toRequestBody("application/json".toMediaType())

        repeat(AppConfig.RETRY_COUNT) { attempt ->
            try {
                val request = Request.Builder().url(url).post(body).build()
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        Log.d("EventReporter", "이벤트 전송 성공: ${event.event_type}")
                        return@withContext true
                    }
                }
            } catch (e: Exception) {
                Log.w("EventReporter", "전송 실패 (${attempt + 1}/${AppConfig.RETRY_COUNT}): ${e.message}")
                if (attempt < AppConfig.RETRY_COUNT - 1) {
                    delay(AppConfig.RETRY_DELAY_MS * (attempt + 1))
                }
            }
        }
        Log.e("EventReporter", "이벤트 전송 최종 실패: ${event.event_type}")
        false
    }
}
