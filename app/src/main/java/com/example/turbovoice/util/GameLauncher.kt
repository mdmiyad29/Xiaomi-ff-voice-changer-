package com.example.turbovoice.util

import android.content.Context
import android.content.Intent

object GameLauncher {

    private val freeFirePackages = listOf(
        "com.dts.freefireth",
        "com.dts.freefiremax"
    )

    fun launchFreeFire(context: Context): Boolean {
        val pm = context.packageManager
        for (pkg in freeFirePackages) {
            val launchIntent = pm.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                return true
            }
        }
        return false
    }
}
