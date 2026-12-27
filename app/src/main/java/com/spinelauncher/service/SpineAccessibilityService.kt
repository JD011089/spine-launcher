package com.spinelauncher.service

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.Context
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AccessibilityBridge {
    private val _isEnabled = MutableStateFlow(false)
    val isEnabled: StateFlow<Boolean> = _isEnabled.asStateFlow()

    @Volatile
    internal var serviceInstance: SpineAccessibilityService? = null

    fun lockScreen(): Boolean {
        return serviceInstance?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN) == true
    }

    fun takeScreenshot(): Boolean {
        return serviceInstance?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT) == true
    }

    fun expandNotificationShade(context: Context): Boolean {
        // Prefer accessibility action when connected (100% reliable on modern One UI)
        if (serviceInstance?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS) == true) {
            return true
        }
        // Fallback: standard status bar service reflection
        return expandStatusBarFallback(context)
    }

    @SuppressLint("WrongConstant", "PrivateApi")
    private fun expandStatusBarFallback(context: Context): Boolean {
        return runCatching {
            val statusBarService = context.getSystemService("statusbar") ?: return false
            val clazz = Class.forName("android.app.StatusBarManager")
            val expand = clazz.getMethod("expandNotificationsPanel")
            expand.invoke(statusBarService)
            true
        }.getOrDefault(false)
    }

    internal fun attach(service: SpineAccessibilityService) {
        serviceInstance = service
        _isEnabled.value = true
    }

    internal fun detach() {
        serviceInstance = null
        _isEnabled.value = false
    }
}

class SpineAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        AccessibilityBridge.attach(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally unused: Spine never inspects screen content.
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        super.onDestroy()
        AccessibilityBridge.detach()
    }
}
