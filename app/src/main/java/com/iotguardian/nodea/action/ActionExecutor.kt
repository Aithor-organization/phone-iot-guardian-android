package com.iotguardian.nodea.action

import android.content.Context
import android.hardware.camera2.CameraManager
import android.util.Log

/** 명령 실행기 - 손전등 제어 */
class ActionExecutor(private val context: Context) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private var torchOn = false

    /** 손전등 ON */
    fun torchOn(): Boolean {
        return try {
            val cameraId = cameraManager.cameraIdList[0]
            cameraManager.setTorchMode(cameraId, true)
            torchOn = true
            Log.d("ActionExecutor", "손전등 ON")
            true
        } catch (e: Exception) {
            Log.e("ActionExecutor", "손전등 ON 실패: ${e.message}")
            false
        }
    }

    /** 손전등 OFF */
    fun torchOff(): Boolean {
        return try {
            val cameraId = cameraManager.cameraIdList[0]
            cameraManager.setTorchMode(cameraId, false)
            torchOn = false
            Log.d("ActionExecutor", "손전등 OFF")
            true
        } catch (e: Exception) {
            Log.e("ActionExecutor", "손전등 OFF 실패: ${e.message}")
            false
        }
    }

    fun isTorchOn() = torchOn
}
