package com.berlin.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.webkit.JavascriptInterface
import android.widget.Toast

class BerlinBridge(private val context: Context) {

    @JavascriptInterface
    fun setAlarm(hour: Int, minute: Int, message: String = "BERLIN") {
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_MESSAGE, message)
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            showToast("Alarm uygulaması açılamadı")
        }
    }

    @JavascriptInterface
    fun openYouTube(queryOrUrl: String) {
        val uri = if (queryOrUrl.startsWith("http://") || queryOrUrl.startsWith("https://")) {
            Uri.parse(queryOrUrl)
        } else {
            Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(queryOrUrl))
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            showToast("YouTube açılamadı")
        }
    }

    @JavascriptInterface
    fun openApp(packageName: String) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        } else {
            showToast("Uygulama bulunamadı: $packageName")
        }
    }

    @JavascriptInterface
    fun dialNumber(phoneNumber: String) {
        val cleaned = phoneNumber.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            showToast("Arama ekranı açılamadı")
        }
    }

    @JavascriptInterface
    fun showToast(message: String) {
        android.os.Handler(context.mainLooper).post {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}
