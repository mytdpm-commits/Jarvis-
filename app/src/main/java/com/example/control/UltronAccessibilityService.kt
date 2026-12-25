package com.example.control

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AccessibilitySnapshot(
    val isConnected: Boolean = false,
    val emergencyStopped: Boolean = false,
    val lastPackageName: String = "",
    val lastSummary: String = "No permitted UI scan requested yet."
)

/**
 * Optional, privacy-first AccessibilityService.
 * Strictly requires explicit user enablement inside Android Accessibility Settings.
 * Never reads password fields, OTPs, lock screens, or banking credentials.
 */
class UltronAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        _snapshot.value = _snapshot.value.copy(
            isConnected = true,
            lastSummary = "Service connected. Waiting for user-confirmed actions."
        )
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (_snapshot.value.emergencyStopped) return
        val pkg = event?.packageName?.toString().orEmpty()
        if (pkg.isNotBlank() && !isBlockedSensitivePackage(pkg)) {
            _snapshot.value = _snapshot.value.copy(lastPackageName = pkg)
        }
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        super.onDestroy()
        if (instance === this) {
            instance = null
        }
        _snapshot.value = _snapshot.value.copy(isConnected = false)
    }

    private fun readSafeVisibleSummary(): String {
        val root = rootInActiveWindow ?: return "No active window available."
        val pkg = root.packageName?.toString().orEmpty()
        if (isBlockedSensitivePackage(pkg)) {
            return "Blocked for privacy: sensitive or protected screen detected."
        }
        val collected = mutableListOf<String>()
        collectNonSensitiveLabels(root, collected, depth = 0, limit = 10)
        return if (collected.isEmpty()) {
            "Window: $pkg (no readable public labels)"
        } else {
            "Window: $pkg\n• " + collected.joinToString("\n• ")
        }
    }

    private fun collectNonSensitiveLabels(
        node: AccessibilityNodeInfo?,
        out: MutableList<String>,
        depth: Int,
        limit: Int
    ) {
        if (node == null || depth > 4 || out.size >= limit) return
        if (node.isPassword) return // Never inspect password inputs
        val label = node.text?.toString()?.trim()?.takeIf { it.length in 2..60 }
            ?: node.contentDescription?.toString()?.trim()?.takeIf { it.length in 2..60 }
        if (label != null && label !in out && !looksLikeOtpOrPin(label)) {
            out.add(label)
        }
        for (i in 0 until node.childCount) {
            if (out.size >= limit) break
            collectNonSensitiveLabels(node.getChild(i), out, depth + 1, limit)
        }
    }

    private fun looksLikeOtpOrPin(text: String): Boolean {
        val lower = text.lowercase()
        return "otp" in lower || "password" in lower || "cvv" in lower || "pin" in lower
    }

    companion object {
        @Volatile
        private var instance: UltronAccessibilityService? = null

        private val _snapshot = MutableStateFlow(AccessibilitySnapshot())
        val snapshot: StateFlow<AccessibilitySnapshot> = _snapshot.asStateFlow()

        private val SENSITIVE_KEYWORDS = listOf(
            "bank", "pay", "upi", "wallet", "keyguard", "lockscreen", "password", "authenticator"
        )

        private fun isBlockedSensitivePackage(pkg: String): Boolean {
            val lower = pkg.lowercase()
            return SENSITIVE_KEYWORDS.any { it in lower }
        }

        fun triggerEmergencyStop() {
            _snapshot.value = _snapshot.value.copy(
                emergencyStopped = true,
                lastSummary = "EMERGENCY STOP ACTIVE. All device-control actions halted."
            )
        }

        fun resumeFromEmergencyStop() {
            _snapshot.value = _snapshot.value.copy(
                emergencyStopped = false,
                lastSummary = "Device-control ready (explicit confirmation still required)."
            )
        }

        fun performBack(): Boolean {
            val svc = instance ?: return false
            if (_snapshot.value.emergencyStopped) return false
            return svc.performGlobalAction(GLOBAL_ACTION_BACK)
        }

        fun performHome(): Boolean {
            val svc = instance ?: return false
            if (_snapshot.value.emergencyStopped) return false
            return svc.performGlobalAction(GLOBAL_ACTION_HOME)
        }

        fun performRecents(): Boolean {
            val svc = instance ?: return false
            if (_snapshot.value.emergencyStopped) return false
            return svc.performGlobalAction(GLOBAL_ACTION_RECENTS)
        }

        fun performNotifications(): Boolean {
            val svc = instance ?: return false
            if (_snapshot.value.emergencyStopped) return false
            return svc.performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
        }

        fun scanSafeUiInfo(): String {
            val svc = instance ?: return "AccessibilityService is not enabled."
            if (_snapshot.value.emergencyStopped) {
                return "Emergency Stop is active. Resume before scanning."
            }
            val summary = svc.readSafeVisibleSummary()
            _snapshot.value = _snapshot.value.copy(lastSummary = summary)
            return summary
        }
    }
}
