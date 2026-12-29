package com.tejaratnama.app.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tejaratnama.app.R
import com.tejaratnama.app.data.model.Product
import com.tejaratnama.app.data.repository.MarketRepository
import com.tejaratnama.app.data.service.ApiConfig
import com.tejaratnama.app.data.service.RemoteMarketService
import com.tejaratnama.app.ui.components.DemoBadge
import com.tejaratnama.app.ui.theme.Card as CardColor
import com.tejaratnama.app.ui.theme.Muted
import com.tejaratnama.app.ui.theme.Navy
import com.tejaratnama.app.ui.theme.Purple
import com.tejaratnama.app.ui.theme.Turquoise
import com.tejaratnama.app.util.LandedCost
import com.tejaratnama.app.util.PriceAlertValidator
import com.tejaratnama.app.util.PriceFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import androidx.compose.ui.res.stringResource

@Composable
fun PriceDashboardScreen(repo: MarketRepository, lang: String) {
    val context = LocalContext.current
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var selectedId by remember { mutableStateOf<Int?>(null) }
    var selected by remember { mutableStateOf<Product?>(null) }
    var rate by remember { mutableStateOf(12000.0) }
    var rateInput by remember { mutableStateOf("12000") }
    var rateDate by remember { mutableStateOf("") }
    var compareJson by remember { mutableStateOf<JSONObject?>(null) }
    var loading by remember { mutableStateOf(true) }
    var apiUrl by remember { mutableStateOf(ApiConfig.getBaseUrl(context)) }
    var showConfig by remember { mutableStateOf(false) }
    val isDemo = products.any { it.isDemo }

    var lcTurkey by remember { mutableStateOf("") }
    var lcShipping by remember { mutableStateOf("") }
    var lcCustoms by remember { mutableStateOf("") }
    var lcOther by remember { mutableStateOf("") }

    var alertFloor by remember { mutableStateOf("") }
    var alertCeiling by remember { mutableStateOf("") }
    var alertCountry by remember { mutableStateOf("IR") }
    var alertSaved by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        products = repo.products()
        if (products.isNotEmpty()) selectedId = products.first().id
        rate = repo.exchangeRate()
        rateInput = rate.toString()
        loading = false
    }

    LaunchedEffect(selectedId) {
        val p = products.firstOrNull { it.id == selectedId }
        selected = p
        if (p != null && ApiConfig.isConfigured(context)) {
            val remote = RemoteMarketService(context)
            compareJson = remote.fetchCompare(p.id)
        } else {
            compareJson = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = stringResource(R.string.dashboard_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        if (isDemo) DemoBadge()

        if (showConfig) {
            OutlinedTextField(
                value = apiUrl,
                onValueChange = { apiUrl = it },
                label = { Text(stringResource(R.string.api_url_label)) },
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(onClick = {
                ApiConfig.setBaseUrl(context, apiUrl)
                showConfig = false
            }) { Text(text = stringResource(R.string.save), color = Purple) }
        } else {
            TextButton(onClick = { showConfig = true }) {
                Text(text = stringResource(R.string.configure_api), color = Purple)
            }
        }

        if (loading) {
            CircularProgressIndicator()
            return
        }

        products.forEach { p ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = if (selectedId == p.id) Turquoise.copy(alpha = 0.15f) else CardColor)
            ) {
                TextButton(onClick = { selectedId = p.id }) {
                    Text(text = p.name(lang))
                }
            }
        }

        val p = selected
        if (p != null) {
            val cj = compareJson
            if (cj != null) {
                val iran = cj.optJSONObject("iran")
                val turkey = cj.optJSONObject("turkey")
                CompareBlock(lang, "ایران", iran)
                CompareBlock(lang, "ترکیه", turkey)
            } else {
                PriceCard2(stringResource(R.string.price_iran), PriceFormatter.formatPrice(p.iranPrice, "Toman"))
                PriceCard2(stringResource(R.string.price_turkey), PriceFormatter.formatPrice(p.turkeyPrice, "TRY"))
            }

            val diff = PriceFormatter.priceDifferencePercent(p.iranPrice, p.turkeyPrice, rate)
            PriceCard2(stringResource(R.string.price_difference), PriceFormatter.formatPercent(diff, lang))

            Text(text = "${stringResource(R.string.unknown_cost)}: ${stringResource(R.string.not_calculated)}", color = Muted, fontSize = 13.sp)
        }

        Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = stringResource(R.string.manual_rate_title), fontWeight = FontWeight.Bold, color = Navy)
                OutlinedTextField(
                    value = rateInput,
                    onValueChange = { rateInput = it },
                    label = { Text(stringResource(R.string.rate_value)) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rateDate,
                    onValueChange = { rateDate = it },
                    label = { Text(stringResource(R.string.rate_date)) },
                    modifier = Modifier.fillMaxWidth()
                )
                val parsedRate = rateInput.toDoubleOrNull()
                val valid = parsedRate != null && LandedCost.isValidRate(parsedRate)
                TextButton(onClick = {
                    if (valid && parsedRate != null) rate = parsedRate
                }, enabled = valid) {
                    Text(text = stringResource(R.string.apply_rate), color = Purple)
                }
                if (!valid && rateInput.isNotBlank()) {
                    Text(text = stringResource(R.string.invalid_rate), color = Muted, fontSize = 12.sp)
                }
                Text(text = "${stringResource(R.string.current_rate)}: $rate", color = Muted, fontSize = 12.sp)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = stringResource(R.string.landed_cost_title), fontWeight = FontWeight.Bold, color = Navy)
                OutlinedTextField(value = lcTurkey, onValueChange = { lcTurkey = it }, label = { Text(stringResource(R.string.lc_turkey_price)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = lcShipping, onValueChange = { lcShipping = it }, label = { Text(stringResource(R.string.lc_shipping)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = lcCustoms, onValueChange = { lcCustoms = it }, label = { Text(stringResource(R.string.lc_customs)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = lcOther, onValueChange = { lcOther = it }, label = { Text(stringResource(R.string.lc_other)) }, modifier = Modifier.fillMaxWidth())
                val inputs = LandedCost.Inputs(
                    turkeyPriceTry = lcTurkey.toDoubleOrNull() ?: 0.0,
                    rate = rate,
                    shippingTry = lcShipping.toDoubleOrNull() ?: 0.0,
                    customsTry = lcCustoms.toDoubleOrNull() ?: 0.0,
                    otherTry = lcOther.toDoubleOrNull() ?: 0.0
                )
                val res = LandedCost.calculate(inputs)
                Text(text = "${stringResource(R.string.lc_turkey_in_toman)}: ${PriceFormatter.formatPrice(res.turkeyInToman, "Toman")}", fontSize = 13.sp)
                Text(text = "${stringResource(R.string.lc_shipping_in_toman)}: ${PriceFormatter.formatPrice(res.shippingInToman, "Toman")}", fontSize = 13.sp)
                Text(text = "${stringResource(R.string.lc_customs_in_toman)}: ${PriceFormatter.formatPrice(res.customsInToman, "Toman")}", fontSize = 13.sp)
                Text(text = "${stringResource(R.string.lc_other_in_toman)}: ${PriceFormatter.formatPrice(res.otherInToman, "Toman")}", fontSize = 13.sp)
                Text(text = "${stringResource(R.string.lc_total)}: ${PriceFormatter.formatPrice(res.totalInToman, "Toman")}", fontWeight = FontWeight.Bold, color = Navy)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = stringResource(R.string.price_alert_title), fontWeight = FontWeight.Bold, color = Navy)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { alertCountry = "IR" }) { Text(text = stringResource(R.string.country_iran), color = if (alertCountry == "IR") Purple else Muted) }
                    TextButton(onClick = { alertCountry = "TR" }) { Text(text = stringResource(R.string.country_turkey), color = if (alertCountry == "TR") Purple else Muted) }
                }
                OutlinedTextField(value = alertFloor, onValueChange = { alertFloor = it }, label = { Text(stringResource(R.string.alert_floor)) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = alertCeiling, onValueChange = { alertCeiling = it }, label = { Text(stringResource(R.string.alert_ceiling)) }, modifier = Modifier.fillMaxWidth())
                val alertValid = PriceAlertValidator.isValid(alertFloor, alertCeiling)
                TextButton(onClick = {
                    if (alertValid) alertSaved = true
                }, enabled = alertValid) {
                    Text(text = stringResource(R.string.save_alert), color = Purple)
                }
                if (alertSaved) {
                    Text(text = stringResource(R.string.alert_saved), color = Muted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun CompareBlock(lang: String, label: String, obj: org.json.JSONObject?) {
    if (obj == null) return
    Card(colors = CardDefaults.cardColors(containerColor = com.tejaratnama.app.ui.theme.Card)) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = label, fontWeight = FontWeight.Bold, color = com.tejaratnama.app.ui.theme.Navy)
            Text(text = "min: ${fmt(obj.opt("min"))}", fontSize = 13.sp)
            Text(text = "avg: ${fmt(obj.opt("avg"))}", fontSize = 13.sp)
            Text(text = "max: ${fmt(obj.opt("max"))}", fontSize = 13.sp)
            val latest = obj.optJSONObject("latest")
            if (latest != null) {
                Text(text = "latest: ${latest.optDouble("price")} ${latest.optString("currency")}", fontSize = 12.sp, color = com.tejaratnama.app.ui.theme.Muted)
            }
        }
    }
}

private fun fmt(v: Any?): String = if (v == null || v == org.json.JSONObject.NULL) "—" else v.toString()

@Composable
private fun PriceCard2(title: String, value: String) {
    Card(colors = CardDefaults.cardColors(containerColor = com.tejaratnama.app.ui.theme.Card)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, color = com.tejaratnama.app.ui.theme.Muted, fontSize = 13.sp)
            Text(text = value, fontWeight = FontWeight.Bold, color = com.tejaratnama.app.ui.theme.Navy)
        }
    }
}
