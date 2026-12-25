package com.example.control

import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import androidx.core.net.toUri

data class ApprovedAppAction(
    val id: String,
    val label: String,
    val subtitle: String,
    val description: String
)

object AppLauncherHelper {

    val approvedApps: List<ApprovedAppAction> = listOf(
        ApprovedAppAction("settings", "System Settings", "Android preferences", "Open device Settings screen"),
        ApprovedAppAction("clock", "Clock & Alarms", "Timers & alarms", "Open Clock / Alarms screen"),
        ApprovedAppAction("camera", "Camera", "Capture photo", "Open device Camera app"),
        ApprovedAppAction("calendar", "Calendar", "Schedule view", "Open Calendar app"),
        ApprovedAppAction("calculator", "Calculator", "Quick math", "Open Calculator app"),
        ApprovedAppAction("maps", "Maps", "Navigation", "Open Maps application")
    )

    fun launchApprovedApp(context: Context, id: String): Result<String> {
        val intent = when (id) {
            "settings" -> Intent(Settings.ACTION_SETTINGS)
            "clock" -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
            "camera" -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
            "calendar" -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR)
            "calculator" -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALCULATOR)
            "maps" -> Intent(Intent.ACTION_VIEW, "geo:0,0".toUri())
            else -> return Result.failure(IllegalArgumentException("Unknown app action"))
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        return runCatching {
            val resolved = intent.resolveActivity(context.packageManager)
                ?: throw IllegalStateException("No compatible app installed on this device.")
            context.startActivity(intent)
            "Opened ${resolved.packageName}"
        }
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openAppDetailsSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = "package:${context.packageName}".toUri()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
