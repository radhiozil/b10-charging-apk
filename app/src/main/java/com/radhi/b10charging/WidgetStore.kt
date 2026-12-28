package com.radhi.b10charging

import android.content.Context

data class WidgetData(
    val mode: Int,          // 0 = Calendar Month, 1 = TNB Bill Cycle
    val mLabel: String,
    val mKwh: String,
    val mCost: String,
    val mSess: Int,
    val cLabel: String,
    val cKwh: String,
    val cCost: String,
    val cSess: Int,
    val lifeKwh: String,
    val syncedAt: String
)

object WidgetStore {
    private const val PREF_NAME = "b10_widget_prefs"

    fun saveSync(
        context: Context,
        mLabel: String,
        mKwh: String,
        mCost: String,
        mSess: Int,
        cLabel: String,
        cKwh: String,
        cCost: String,
        cSess: Int,
        lifeKwh: String,
        syncedAt: String = ""
    ) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString("mLabel", mLabel)
            .putString("mKwh", mKwh)
            .putString("mCost", mCost)
            .putInt("mSess", mSess)
            .putString("cLabel", cLabel)
            .putString("cKwh", cKwh)
            .putString("cCost", cCost)
            .putInt("cSess", cSess)
            .putString("lifeKwh", lifeKwh)
            .putString("syncedAt", syncedAt)
            .apply()
    }

    fun toggleMode(context: Context): Int {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val next = if (prefs.getInt("mode", 0) == 0) 1 else 0
        prefs.edit().putInt("mode", next).apply()
        return next
    }

    fun load(context: Context): WidgetData {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return WidgetData(
            mode = prefs.getInt("mode", 0),
            mLabel = prefs.getString("mLabel", "TAP SYNC IN APP") ?: "TAP SYNC IN APP",
            mKwh = prefs.getString("mKwh", "0.0") ?: "0.0",
            mCost = prefs.getString("mCost", "0.00") ?: "0.00",
            mSess = prefs.getInt("mSess", 0),
            cLabel = prefs.getString("cLabel", "TNB CYCLE") ?: "TNB CYCLE",
            cKwh = prefs.getString("cKwh", "0.0") ?: "0.0",
            cCost = prefs.getString("cCost", "0.00") ?: "0.00",
            cSess = prefs.getInt("cSess", 0),
            lifeKwh = prefs.getString("lifeKwh", "0.0") ?: "0.0",
            syncedAt = prefs.getString("syncedAt", "") ?: ""
        )
    }
}
