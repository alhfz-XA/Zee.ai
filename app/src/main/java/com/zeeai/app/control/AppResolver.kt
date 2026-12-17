package com.zeeai.app.control

import android.content.Context
import android.content.Intent
import android.net.Uri

object AppResolver {

    fun openApp(
        context: Context,
        packageName: String?,
        deepLink: String?,
        webFallbackUrl: String?
    ): Boolean {
        // 1. Resolve by packageName first
        if (!packageName.isNullOrBlank()) {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                return true
            }
        }

        // 2. Fallback to deep link / URI intent
        if (!deepLink.isNullOrBlank()) {
            val deepIntent = Intent(Intent.ACTION_VIEW, Uri.parse(deepLink)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (deepIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(deepIntent)
                return true
            }
        }

        // 3. Fallback to Play Store (if packageName known) or Web URL
        if (!packageName.isNullOrBlank()) {
            val marketIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://details?id=$packageName")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (marketIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(marketIntent)
                return true
            }
        }

        val fallbackUrl = webFallbackUrl
            ?: packageName?.let { "https://play.google.com/store/apps/details?id=$it" }

        if (!fallbackUrl.isNullOrBlank()) {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
            return true
        }

        return false
    }
}
