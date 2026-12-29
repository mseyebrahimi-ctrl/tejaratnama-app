package com.tejaratnama.app

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.tejaratnama.app.data.repository.MarketRepository
import com.tejaratnama.app.data.repository.TransactionRepository
import com.tejaratnama.app.data.service.ApiConfig
import com.tejaratnama.app.data.service.LocalDemoService
import com.tejaratnama.app.data.service.LocalTransactionRepository
import com.tejaratnama.app.data.service.RemoteMarketService
import com.tejaratnama.app.ui.navigation.AppRoot
import com.tejaratnama.app.ui.theme.TejaratNamaTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val lang = LanguageManager.getLanguage(newBase)
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val service = if (ApiConfig.isConfigured(this)) RemoteMarketService(this) else LocalDemoService(this)
        val repo = MarketRepository(service)
        val txRepo: TransactionRepository = LocalTransactionRepository(this)
        setContent {
            TejaratNamaTheme {
                val langState = remember { mutableStateOf(LanguageManager.getLanguage(this@MainActivity)) }
                AppRoot(
                    repo = repo,
                    txRepo = txRepo,
                    lang = langState.value,
                    onLanguageChange = { newLang ->
                        LanguageManager.setLanguage(this@MainActivity, newLang)
                        langState.value = newLang
                        recreate()
                    }
                )
            }
        }
    }
}
