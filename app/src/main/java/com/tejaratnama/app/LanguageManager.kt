package com.tejaratnama.app

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

object LanguageManager {
    private const val PREFS = "tejaratnama_prefs"
    private const val KEY_LANG = "app_language"

    private fun prefs(context: Context): SharedPreferences {
        return try {
            val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
            EncryptedSharedPreferences.create(
                PREFS,
                masterKeyAlias,
                context,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
    }

    fun getLanguage(context: Context): String {
        val p = prefs(context)
        return p.getString(KEY_LANG, "fa") ?: "fa"
    }

    fun setLanguage(context: Context, lang: String) {
        val p = prefs(context)
        p.edit().putString(KEY_LANG, lang).apply()
    }
}
