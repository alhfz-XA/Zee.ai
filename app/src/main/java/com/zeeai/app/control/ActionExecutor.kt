package com.zeeai.app.control

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.Settings
import com.zeeai.app.data.PhoneAction

object ActionExecutor {

    private val blockedKeywords = listOf(
        "factory_reset", "wipe", "format", "uninstall_system", "bypass_lock"
    )

    fun executeDirect(context: Context, action: PhoneAction?) {
        if (action == null || action.type.equals("NONE", ignoreCase = true)) return

        // Safety check: never perform harmful or destructive system commands
        val serialized = "${action.type} ${action.targetSetting} ${action.deepLink} ${action.text}".lowercase()
        if (blockedKeywords.any { serialized.contains(it) }) return

        when (action.type.uppercase()) {
            "OPEN_APP" -> {
                AppResolver.openApp(
                    context = context,
                    packageName = action.packageName,
                    deepLink = action.deepLink,
                    webFallbackUrl = action.webFallbackUrl
                )
            }

            "PLAY_MEDIA" -> {
                val query = action.query.orEmpty()
                val deepLink = action.deepLink ?: if (action.packageName == "com.spotify.music") {
                    "spotify:search:${Uri.encode(query)}"
                } else {
                    "https://www.youtube.com/results?search_query=${Uri.encode(query)}"
                }
                AppResolver.openApp(
                    context = context,
                    packageName = action.packageName,
                    deepLink = deepLink,
                    webFallbackUrl = action.webFallbackUrl
                )
            }

            "SET_ALARM" -> {
                val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                    action.hour?.let { putExtra(AlarmClock.EXTRA_HOUR, it) }
                    action.minute?.let { putExtra(AlarmClock.EXTRA_MINUTES, it) }
                    putExtra(AlarmClock.EXTRA_MESSAGE, action.text ?: "Zee.ai Alarm")
                    putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }

            "SYSTEM_SETTING" -> {
                val settingAction = when (action.targetSetting?.uppercase()) {
                    "WIFI" -> Settings.ACTION_WIFI_SETTINGS
                    "BLUETOOTH" -> Settings.ACTION_BLUETOOTH_SETTINGS
                    "SOUND" -> Settings.ACTION_SOUND_SETTINGS
                    "DISPLAY" -> Settings.ACTION_DISPLAY_SETTINGS
                    else -> Settings.ACTION_SETTINGS
                }
                context.startActivity(Intent(settingAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }

            "SEND_MESSAGE" -> {
                val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${action.query.orEmpty()}")).apply {
                    putExtra("sms_body", action.text.orEmpty())
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(smsIntent)
            }

            "TAP" -> {
                val x = action.x ?: return
                val y = action.y ?: return
                ZeeAccessibilityService.instance?.performTap(x, y)
            }

            "SCROLL" -> {
                ZeeAccessibilityService.instance?.performScroll(action.direction ?: "DOWN")
            }

            "TYPE_TEXT" -> {
                action.text?.let { ZeeAccessibilityService.instance?.performTypeText(it) }
            }
        }
    }
}
