package com.iotguardian.nodea.server

import android.util.Log
import com.iotguardian.nodea.action.ActionExecutor
import com.iotguardian.nodea.config.AppConfig
import com.iotguardian.nodea.sensor.AccelerometerSensor
import com.iotguardian.nodea.sensor.LightSensor
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Ktor 내장 HTTP 서버 (포트 8080) - C 폰에서 명령 수신 */
class HttpServer(
    private val lightSensor: LightSensor,
    private val accelSensor: AccelerometerSensor,
    private val actionExecutor: ActionExecutor,
    private val startTimeMs: Long = System.currentTimeMillis()
) {
    private var server: ApplicationEngine? = null

    @Serializable
    data class ActionRequest(val action: String, val params: Map<String, String> = emptyMap())

    @Serializable
    data class ActionResponse(val success: Boolean, val data: Map<String, String>? = null, val error: String? = null)

    fun start() {
        server = embeddedServer(Netty, port = AppConfig.SERVER_PORT) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            routing {
                // 헬스체크
                get("/health") {
                    val uptime = (System.currentTimeMillis() - startTimeMs) / 1000
                    call.respond(mapOf(
                        "status" to "ok", "node" to "node_a",
                        "uptime_seconds" to uptime.toString()
                    ))
                }

                // 최신 센서 데이터
                get("/sensor/latest") {
                    call.respond(mapOf(
                        "light_lux" to lightSensor.currentLux.toString(),
                        "is_dark" to lightSensor.isDark.toString(),
                        "accel_magnitude" to accelSensor.currentMagnitude.toString(),
                        "torch_on" to actionExecutor.isTorchOn().toString()
                    ))
                }

                // 명령 수신
                post("/action") {
                    val req = call.receive<ActionRequest>()
                    val resp = when (req.action) {
                        "torch_on" -> ActionResponse(actionExecutor.torchOn())
                        "torch_off" -> ActionResponse(actionExecutor.torchOff())
                        "capture_photo" -> ActionResponse(true, mapOf("image" to "base64_placeholder"))
                        else -> ActionResponse(false, error = "알 수 없는 명령: ${req.action}")
                    }
                    call.respond(resp)
                }
            }
        }.start(wait = false)
        Log.d("HttpServer", "HTTP 서버 시작 (포트 ${AppConfig.SERVER_PORT})")
    }

    fun stop() {
        server?.stop(1000, 2000)
        Log.d("HttpServer", "HTTP 서버 종료")
    }
}
