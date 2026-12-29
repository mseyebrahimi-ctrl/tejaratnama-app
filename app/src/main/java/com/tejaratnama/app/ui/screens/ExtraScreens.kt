package com.tejaratnama.app.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tejaratnama.app.R
import com.tejaratnama.app.data.model.AlertItem
import com.tejaratnama.app.data.model.FavoriteItem
import com.tejaratnama.app.data.model.Merchant
import com.tejaratnama.app.data.model.TransitRoute
import com.tejaratnama.app.data.model.TrustInfo
import com.tejaratnama.app.data.service.DemoData
import com.tejaratnama.app.ui.components.DemoBadge
import com.tejaratnama.app.ui.theme.Card as CardColor
import com.tejaratnama.app.ui.theme.Muted
import com.tejaratnama.app.ui.theme.Navy
import com.tejaratnama.app.ui.theme.Purple
import androidx.compose.ui.res.stringResource

@Composable
fun MenuScreen(lang: String, onNavigate: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = stringResource(R.string.menu_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        val items = mutableListOf(
            "home" to stringResource(R.string.nav_home),
            "categories" to stringResource(R.string.nav_categories),
            "opportunities" to stringResource(R.string.nav_opportunities),
            "merchants" to stringResource(R.string.nav_merchants),
            "safe_deal" to stringResource(R.string.nav_safe_deal),
            "deal" to stringResource(R.string.nav_deal),
            "search_wizard" to stringResource(R.string.nav_wizard),
            "price_dashboard" to stringResource(R.string.nav_dashboard),
            "trust" to stringResource(R.string.nav_trust),
            "transit" to stringResource(R.string.nav_transit),
            "favorites" to stringResource(R.string.nav_favorites),
            "alerts" to stringResource(R.string.nav_alerts),
            "help" to stringResource(R.string.help_menu)
        )
        if (com.tejaratnama.app.config.OrgConfig.ORG_ENABLED) {
            items.add(4, "org_facilitation" to stringResource(R.string.nav_facilitation))
        }
        items.forEach { (route, label) ->
            Card(modifier = Modifier.fillMaxWidth().clickable { onNavigate(route) }, colors = CardDefaults.cardColors(containerColor = CardColor)) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Text(text = label, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun MerchantsScreen(lang: String) {
    var query by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("all") }
    var tab by remember { mutableStateOf(0) }
    val tabs = listOf(R.string.merchants_tab_profiles, R.string.merchants_tab_listings, R.string.merchants_tab_requests)
    val base = DemoData.merchants.filter { m ->
        (country == "all" || m.country == country) &&
            (query.isBlank() || m.name.contains(query, true) || m.goods.contains(query, true) || m.city.contains(query, true))
    }
    val filtered = when (tab) {
        1 -> base.filter { it.role.contains("صادر") || it.role.contains("export", true) }
        2 -> base.filter { it.role.contains("وارد") || it.role.contains("import", true) }
        else -> base
    }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = stringResource(R.string.merchants_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        Text(text = stringResource(R.string.merchants_intro), color = Muted, fontSize = 12.sp)
        androidx.compose.material3.TabRow(selectedTabIndex = tab) {
            tabs.forEachIndexed { i, t ->
                androidx.compose.material3.Tab(selected = tab == i, onClick = { tab = i }, text = { Text(stringResource(t)) })
            }
        }
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text(stringResource(R.string.search)) }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = country == "all", onClick = { country = "all" }, label = { Text(stringResource(R.string.all_countries)) })
            FilterChip(selected = country == "ایران", onClick = { country = "ایران" }, label = { Text(stringResource(R.string.country_iran)) })
            FilterChip(selected = country == "ترکیه", onClick = { country = "ترکیه" }, label = { Text(stringResource(R.string.country_turkey)) })
        }
        filtered.forEach { m ->
            Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = m.name, fontWeight = FontWeight.Bold)
                        DemoBadge()
                    }
                    Text(text = "${m.country} ° ${m.city}", color = Muted, fontSize = 13.sp)
                    Text(text = "${stringResource(R.string.role)}: ${m.role}", fontSize = 13.sp)
                    Text(text = "${stringResource(R.string.goods)}: ${m.goods}", fontSize = 13.sp)
                    Text(text = m.description, fontSize = 13.sp)
                    TextButton(onClick = { }) { Text(text = stringResource(R.string.send_message), color = Purple) }
                }
            }
        }
        if (filtered.isEmpty()) {
            Text(text = stringResource(R.string.no_data), color = Muted)
        }
    }
}

@Composable
fun TransitScreen(lang: String) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = stringResource(R.string.transit_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        Text(text = stringResource(R.string.transit_intro), color = Muted, fontSize = 12.sp)
        Text(text = stringResource(R.string.transit_map_note), color = Muted, fontSize = 12.sp)
        DemoData.transitRoutes.forEach { r ->
            Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = r.name, fontWeight = FontWeight.Bold)
                        DemoBadge()
                    }
                    Text(text = "${stringResource(R.string.origin)}: ${r.origin}", fontSize = 13.sp)
                    Text(text = "${stringResource(R.string.destination)}: ${r.destination}", fontSize = 13.sp)
                    Text(text = "${stringResource(R.string.crossing)}: ${r.crossing}", fontSize = 13.sp)
                    Text(text = "${stringResource(R.string.distance)}: ${r.distanceKm}", fontSize = 13.sp)
                    Text(text = "${stringResource(R.string.duration)}: ${r.duration}", fontSize = 13.sp)
                    Text(text = "${stringResource(R.string.active_deals)}: ${r.activeDeals}", fontSize = 13.sp)
                    Text(text = "${stringResource(R.string.shipping_cost)}: ${r.shippingCost}", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun TrustScreen(lang: String) {
    val t = DemoData.trust
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = stringResource(R.string.trust_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "${t.score}", fontWeight = FontWeight.Bold, fontSize = 32.sp, color = Navy)
                Text(text = stringResource(R.string.trust_score_label), color = Muted)
                Text(text = "${stringResource(R.string.commitment)}: ${t.commitment}%", fontSize = 13.sp)
                Text(text = "${stringResource(R.string.timeliness)}: ${t.timeliness}%", fontSize = 13.sp)
                Text(text = "${stringResource(R.string.reviews)}: ${t.review}%", fontSize = 13.sp)
                Text(text = stringResource(R.string.trust_formula), color = Muted, fontSize = 12.sp)
                Text(text = "${stringResource(R.string.completed_deals)}: ${t.completedDeals}", fontSize = 13.sp)
                Text(text = "${stringResource(R.string.released_guarantees)}: ${t.releasedGuarantees}", fontSize = 13.sp)
                Text(text = "${stringResource(R.string.total_shipments)}: ${t.totalShipments} · ${stringResource(R.string.delayed)}: ${t.delayedShipments}", fontSize = 13.sp)
                Text(text = "${stringResource(R.string.review_count)}: ${t.reviewCount}", fontSize = 13.sp)
            }
        }
        Text(text = stringResource(R.string.reviews_title), fontWeight = FontWeight.Bold, color = Navy)
        Text(text = stringResource(R.string.no_reviews), color = Muted)
    }
}

@Composable
fun AlertsScreen(lang: String) {
    var title by remember { mutableStateOf("") }
    var threshold by remember { mutableStateOf("") }
    var alerts by remember { mutableStateOf(DemoData.defaultAlerts()) }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = stringResource(R.string.alerts_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        Text(text = stringResource(R.string.set_alert), fontWeight = FontWeight.SemiBold, color = Navy)
        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(stringResource(R.string.alert_title_field)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = threshold, onValueChange = { threshold = it }, label = { Text(stringResource(R.string.alert_threshold_field)) }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            if (title.isNotBlank()) {
                alerts = alerts + AlertItem(System.currentTimeMillis(), title, threshold.ifBlank { "" })
                title = ""; threshold = ""
            }
        }) { Text(text = stringResource(R.string.save)) }
        Text(text = stringResource(R.string.alerts_list), fontWeight = FontWeight.Bold, color = Navy)
        if (alerts.isEmpty()) Text(text = "", color = Muted)
        alerts.forEach { a ->
            Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(text = a.title, fontWeight = FontWeight.SemiBold)
                        Text(text = a.threshold, color = Muted, fontSize = 12.sp)
                    }
                    TextButton(onClick = { alerts = alerts.filter { it.id != a.id } }) {
                        Text(text = stringResource(R.string.remove), color = Purple)
                    }
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(lang: String) {
    var favorites by remember { mutableStateOf(DemoData.defaultFavorites()) }
    var input by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = stringResource(R.string.favorites_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = input, onValueChange = { input = it }, label = { Text(stringResource(R.string.favorite_item)) }, modifier = Modifier.weight(1f))
            Button(onClick = {
                if (input.isNotBlank()) {
                    favorites = favorites + FavoriteItem(System.currentTimeMillis(), input)
                    input = ""
                }
            }) { Text(text = stringResource(R.string.add)) }
        }
        if (favorites.isEmpty()) Text(text = "", color = Muted)
        favorites.forEach { f ->
            Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = f.title, fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = { favorites = favorites.filter { it.id != f.id } }) { Text(text = stringResource(R.string.remove), color = Purple) }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(lang: String, onLogin: (Boolean) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var messageRes by remember { mutableStateOf<Int?>(null) }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = stringResource(R.string.login_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(stringResource(R.string.email)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text(stringResource(R.string.password)) }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            if (email == "admin@tejaratnama.com" && password == "admin123") {
                messageRes = R.string.login_success
                onLogin(true)
            } else {
                messageRes = R.string.login_error
                onLogin(false)
            }
        }) { Text(text = stringResource(R.string.login_button)) }
        messageRes?.let { Text(text = stringResource(it), color = Muted) }
        Text(text = stringResource(R.string.demo_account_hint), color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun RegisterScreen(lang: String) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var messageRes by remember { mutableStateOf<Int?>(null) }
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = stringResource(R.string.register_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(stringResource(R.string.name)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(stringResource(R.string.email)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text(stringResource(R.string.password)) }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            messageRes = if (name.isNotBlank() && email.contains("@") && password.length >= 4) R.string.register_success else R.string.register_error
        }) { Text(text = stringResource(R.string.register_button)) }
        messageRes?.let { Text(text = stringResource(it), color = Muted) }
        Text(text = stringResource(R.string.subscription_note), color = Muted, fontSize = 12.sp)
    }
}
