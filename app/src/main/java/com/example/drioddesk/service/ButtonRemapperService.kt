package com.example.drioddesk.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class ButtonRemapperService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    
    // Back long press
    private var isBackDown = false
    private var interceptedBack = false
    private val backLongPressRunnable = Runnable {
        if (isBackDown) {
            interceptedBack = true
            triggerGoogleSearch()
            Toast.makeText(this, "Playground: Launched Google", Toast.LENGTH_SHORT).show()
        }
    }

    // Recents double tap
    private var lastRecentsTap = 0L

    // Flashlight
    private var isFlashlightOn = false
    private lateinit var cameraManager: CameraManager
    private var cameraId: String? = null
    
    // Volume long press
    private var isVolumeDown = false
    private val volumeLongPressRunnable = Runnable {
        if (isVolumeDown) {
            toggleFlashlight()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        try {
            cameraId = cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Not used
    }

    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent): Boolean {
        when (event.keyCode) {
            KeyEvent.KEYCODE_BACK -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    if (!isBackDown) {
                        isBackDown = true
                        interceptedBack = false
                        handler.postDelayed(backLongPressRunnable, 3000) // 3 seconds
                    }
                    return true // Block default back
                } else if (event.action == KeyEvent.ACTION_UP) {
                    isBackDown = false
                    handler.removeCallbacks(backLongPressRunnable)
                    if (!interceptedBack) {
                        performGlobalAction(GLOBAL_ACTION_BACK)
                    }
                    interceptedBack = false
                    return true
                }
            }
            KeyEvent.KEYCODE_APP_SWITCH -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    val current = System.currentTimeMillis()
                    if (current - lastRecentsTap < 400) {
                        performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
                        Toast.makeText(this, "Playground: Taking Screenshot", Toast.LENGTH_SHORT).show()
                        lastRecentsTap = 0 // reset
                        return true // consume it
                    } else {
                        lastRecentsTap = current
                        return false // Let system open recents
                    }
                }
            }
            KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN -> {
                if (event.action == KeyEvent.ACTION_DOWN) {
                    if (!isVolumeDown) {
                        isVolumeDown = true
                        handler.postDelayed(volumeLongPressRunnable, 2000)
                    }
                    return false // Let volume change normally
                } else if (event.action == KeyEvent.ACTION_UP) {
                    isVolumeDown = false
                    handler.removeCallbacks(volumeLongPressRunnable)
                    return false
                }
            }
        }
        return super.onKeyEvent(event)
    }

    private fun triggerGoogleSearch() {
        val intent = Intent(Intent.ACTION_WEB_SEARCH)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun toggleFlashlight() {
        try {
            cameraId?.let { id ->
                isFlashlightOn = !isFlashlightOn
                cameraManager.setTorchMode(id, isFlashlightOn)
                Toast.makeText(this, "Playground: Flashlight " + if (isFlashlightOn) "ON" else "OFF", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
