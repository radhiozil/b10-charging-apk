package com.radhi.b10charging

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val url = Uri.parse("https://radhiozil.github.io/b10-charging/")
        try {
            val colors = CustomTabColorSchemeParams.Builder()
                .setToolbarColor(Color.parseColor("#F5F9F7"))
                .setNavigationBarColor(Color.parseColor("#F5F9F7"))
                .build()
            val customTabsIntent = CustomTabsIntent.Builder()
                .setDefaultColorSchemeParams(colors)
                .setShowTitle(false)
                .setUrlBarHidingEnabled(true)
                .build()
            customTabsIntent.launchUrl(this, url)
        } catch (e: Exception) {
            startActivity(Intent(Intent.ACTION_VIEW, url))
        }
        finish()
    }
}
