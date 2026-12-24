package com.spinelauncher.data

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Controls the device's real rear LED flashlight via CameraManager.setTorchMode
 * (requires no runtime camera permission on Android 6+ / API 31+).
 */
class TorchController(context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val _isTorchOn = MutableStateFlow(false)
    val isTorchOn: StateFlow<Boolean> = _isTorchOn.asStateFlow()

    private val rearFlashCameraId: String? = runCatching {
        cameraManager?.cameraIdList?.firstOrNull { id ->
            val chars = cameraManager.getCameraCharacteristics(id)
            val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            val lens = chars.get(CameraCharacteristics.LENS_FACING)
            hasFlash && lens == CameraCharacteristics.LENS_FACING_BACK
        }
    }.getOrNull()

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == rearFlashCameraId) {
                _isTorchOn.value = enabled
            }
        }
    }

    init {
        runCatching {
            cameraManager?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        }
    }

    fun toggle(): Boolean {
        val camId = rearFlashCameraId ?: return false
        val next = !_isTorchOn.value
        return runCatching {
            cameraManager?.setTorchMode(camId, next)
            _isTorchOn.value = next
            true
        }.getOrDefault(false)
    }

    fun dispose() {
        runCatching { cameraManager?.unregisterTorchCallback(torchCallback) }
    }
}
