package com.tejaratnama.app.data.service

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

object ApiConfig {
    private const val PREFS = "tejaratnama_api"
    private const val KEY_BASE_URL = "api_base_url"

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

    fun getBaseUrl(context: Context): String {
        val p = prefs(context)
        return p.getString(KEY_BASE_URL, "") ?: ""
    }

    fun setBaseUrl(context: Context, url: String) {
        val p = prefs(context)
        p.edit().putString(KEY_BASE_URL, url.trim().trimEnd('/')).apply()
    }

    fun isConfigured(context: Context): Boolean = getBaseUrl(context).isNotBlank()
}
