package com.radhi.b10charging

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SyncActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val data = intent?.data
        if (data != null && data.scheme == "b10log" && data.host == "sync") {
            val mLabel = data.getQueryParameter("mLabel") ?: "MONTH"
            val mKwh = data.getQueryParameter("mKwh") ?: "0.0"
            val mCost = data.getQueryParameter("mCost") ?: "0.00"
            val mSess = data.getQueryParameter("mSess")?.toIntOrNull() ?: 0

            val cLabel = data.getQueryParameter("cLabel") ?: "TNB CYCLE"
            val cKwh = data.getQueryParameter("cKwh") ?: "0.0"
            val cCost = data.getQueryParameter("cCost") ?: "0.00"
            val cSess = data.getQueryParameter("cSess")?.toIntOrNull() ?: 0

            val lifeKwh = data.getQueryParameter("lifeKwh") ?: "0.0"
            val quiet = data.getQueryParameter("quiet") == "1"
            val syncedAt = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

            WidgetStore.saveSync(
                context = this,
                mLabel = mLabel,
                mKwh = mKwh,
                mCost = mCost,
                mSess = mSess,
                cLabel = cLabel,
                cKwh = cKwh,
                cCost = cCost,
                cSess = cSess,
                lifeKwh = lifeKwh,
                syncedAt = syncedAt
            )
            B10WidgetProvider.updateAllWidgets(this)
            if (!quiet) {
                Toast.makeText(this, "B10 widget updated", Toast.LENGTH_SHORT).show()
            }
        }
        finish()
    }
}
