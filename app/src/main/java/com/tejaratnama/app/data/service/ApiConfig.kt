package com.tejaratnama.app.data.service

import android.content.Context
import android.content.SharedPreferences

object ApiConfig {
    private const val PREFS = "tejaratnama_api"
    private const val KEY_BASE_URL = "api_base_url"

    fun getBaseUrl(context: Context): String {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_BASE_URL, "") ?: ""
    }

    fun setBaseUrl(context: Context, url: String) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_BASE_URL, url.trim().trimEnd('/')).apply()
    }

    fun isConfigured(context: Context): Boolean = getBaseUrl(context).isNotBlank()
}
