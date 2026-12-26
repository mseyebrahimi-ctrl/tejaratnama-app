package com.tejaratnama.app

import android.content.Context
import android.content.SharedPreferences

object LanguageManager {
    private const val PREFS = "tejaratnama_prefs"
    private const val KEY_LANG = "app_language"

    fun getLanguage(context: Context): String {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANG, "fa") ?: "fa"
    }

    fun setLanguage(context: Context, lang: String) {
        val prefs: SharedPreferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANG, lang).apply()
    }
}
