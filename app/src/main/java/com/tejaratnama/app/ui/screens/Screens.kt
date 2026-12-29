package com.tejaratnama.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tejaratnama.app.R
import com.tejaratnama.app.data.model.Category
import com.tejaratnama.app.data.model.MarketOpportunity
import com.tejaratnama.app.data.model.Product
import com.tejaratnama.app.data.repository.MarketRepository
import com.tejaratnama.app.ui.components.DemoBadge
import com.tejaratnama.app.ui.theme.Card as CardColor
import com.tejaratnama.app.ui.theme.Muted
import com.tejaratnama.app.ui.theme.Navy
import com.tejaratnama.app.ui.theme.Purple
import com.tejaratnama.app.ui.theme.PurpleLight
import com.tejaratnama.app.ui.theme.Turquoise
import com.tejaratnama.app.util.PriceFormatter
import androidx.compose.ui.res.stringResource

@Composable
fun HomeScreen(
    repo: MarketRepository,
    lang: String,
    onCategoryClick: (Int) -> Unit,
    onProductClick: (Int) -> Unit,
    onViewAllOpportunities: () -> Unit
) {
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var opportunities by remember { mutableStateOf<List<MarketOpportunity>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        categories = repo.categories()
        products = repo.products().sortedByDescending {
            kotlin.math.abs(PriceFormatter.priceDifferencePercent(it.iranPrice, it.turkeyPrice, 12000.0))
        }.take(8)
        opportunities = repo.opportunities().take(4)
        loading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DemoBadge()
        Text(text = stringResource(R.string.demo_data_notice), color = Muted, fontSize = 12.sp)

        Text(text = stringResource(R.string.home_opportunities_title), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy)
        opportunities.forEach { opp ->
            OpportunityCard(opp, lang)
        }
        TextButton(onClick = onViewAllOpportunities) {
            Text(text = stringResource(R.string.view_all), color = Purple)
        }

        Text(text = stringResource(R.string.home_products_title), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy)
        if (loading) {
            CircularProgressIndicator(color = Turquoise)
        } else {
            products.forEach { product ->
                ProductCard(product, lang, onClick = { onProductClick(product.id) })
            }
        }

        Text(text = stringResource(R.string.categories_title), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy)
        categories.forEach { cat ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCategoryClick(cat.id) },
                colors = CardDefaults.cardColors(containerColor = CardColor)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = cat.name(lang), fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.weight(1f))
                    DemoBadge()
                }
            }
        }
    }
}

@Composable
fun CategoriesScreen(
    repo: MarketRepository,
    lang: String,
    onCategoryClick: (Int) -> Unit
) {
    var categories by remember { mutableStateOf<List<Category>>(emptyList()) }
    LaunchedEffect(Unit) { categories = repo.categories() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = stringResource(R.string.categories_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        categories.forEach { cat ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCategoryClick(cat.id) },
                colors = CardDefaults.cardColors(containerColor = CardColor)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = cat.name(lang), fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.weight(1f))
                    Text(text = "›", color = Muted)
                }
            }
        }
    }
}

@Composable
fun ProductsScreen(
    repo: MarketRepository,
    lang: String,
    categoryId: Int,
    onProductClick: (Int) -> Unit
) {
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var categoryName by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    LaunchedEffect(categoryId) {
        products = repo.products(categoryId)
        categoryName = repo.categories().firstOrNull { it.id == categoryId }?.name(lang).orEmpty()
    }

    val filtered = products.filter { p ->
        query.isBlank() || p.name(lang).contains(query, true) || p.brand.contains(query, true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = if (categoryName.isBlank()) stringResource(R.string.products_title) else categoryName, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.search)) },
            modifier = Modifier.fillMaxWidth()
        )
        filtered.forEach { product ->
            ProductCard(product, lang, onClick = { onProductClick(product.id) })
        }
        if (filtered.isEmpty()) {
            Text(text = stringResource(R.string.no_data), color = Muted)
        }
    }
}

@Composable
fun ProductDetailScreen(
    repo: MarketRepository,
    lang: String,
    productId: Int
) {
    var product by remember { mutableStateOf<Product?>(null) }
    var rate by remember { mutableStateOf(12000.0) }
    var categoryName by remember { mutableStateOf("") }
    LaunchedEffect(productId) {
        product = repo.product(productId)
        rate = repo.exchangeRate()
        categoryName = repo.categories().firstOrNull { it.id == product?.categoryId }?.name(lang).orEmpty()
    }

    val p = product
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (p == null) {
            CircularProgressIndicator(color = Turquoise)
            return
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = p.name(lang), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
            DemoBadge()
        }
        InfoRow(label = stringResource(R.string.label_brand), value = p.brand)
        if (p.model != null) InfoRow(label = stringResource(R.string.label_model), value = p.model)
        if (categoryName.isNotBlank()) InfoRow(label = stringResource(R.string.label_category), value = categoryName)

        PriceCard(title = stringResource(R.string.price_iran), value = PriceFormatter.formatPrice(p.iranPrice, "Toman"), note = if (p.inStock) stringResource(R.string.in_stock) else stringResource(R.string.out_of_stock))
        PriceCard(title = stringResource(R.string.price_turkey), value = PriceFormatter.formatPrice(p.turkeyPrice, "TRY"), note = PriceFormatter.formatPrice(p.turkeyPrice * rate, "Toman") + " " + stringResource(R.string.converted_price))

        val diff = PriceFormatter.priceDifferencePercent(p.iranPrice, p.turkeyPrice, rate)
        PriceCard(
            title = stringResource(R.string.price_difference),
            value = PriceFormatter.formatPercent(diff, lang),
            note = if (diff >= 0) stringResource(R.string.higher_iran) else stringResource(R.string.higher_turkey)
        )
    }
}

@Composable
fun OpportunitiesScreen(
    repo: MarketRepository,
    lang: String
) {
    var opportunities by remember { mutableStateOf<List<MarketOpportunity>>(emptyList()) }
    var filter by remember { mutableStateOf("all") }
    LaunchedEffect(Unit) { opportunities = repo.opportunities() }

    val filtered = when (filter) {
        "buy_tr" -> opportunities.filter { it.country.contains("ترکیه", true) || it.title(lang).contains("ترکیه") }
        "buy_ir" -> opportunities.filter { it.country.contains("ایران", true) || it.title(lang).contains("ایران") }
        "low" -> opportunities.filter { it.title(lang).contains("کم") || it.goods.contains("کم") }
        "insufficient" -> opportunities.filter { it.goods.isBlank() }
        else -> opportunities
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = stringResource(R.string.opportunities_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            FilterChipSmall(label = stringResource(R.string.opp_filter_all), selected = filter == "all") { filter = "all" }
            FilterChipSmall(label = stringResource(R.string.opp_filter_buy_tr), selected = filter == "buy_tr") { filter = "buy_tr" }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            FilterChipSmall(label = stringResource(R.string.opp_filter_buy_ir), selected = filter == "buy_ir") { filter = "buy_ir" }
            FilterChipSmall(label = stringResource(R.string.opp_filter_low), selected = filter == "low") { filter = "low" }
            FilterChipSmall(label = stringResource(R.string.opp_filter_insufficient), selected = filter == "insufficient") { filter = "insufficient" }
        }
        filtered.forEach { opp ->
            OpportunityCard(opp, lang)
        }
        if (filtered.isEmpty()) {
            Text(text = stringResource(R.string.no_data), color = Muted)
        }
    }
}

@Composable
private fun FilterChipSmall(label: String, selected: Boolean, onClick: () -> Unit) {
    androidx.compose.material3.Button(
        onClick = onClick,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = if (selected) Purple else PurpleLight,
            contentColor = if (selected) androidx.compose.ui.graphics.Color.White else Purple
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(999.dp)
    ) { Text(text = label, fontSize = 11.sp) }
}

@Composable
fun AccountScreen(
    lang: String,
    onLanguageChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = stringResource(R.string.account_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        Text(text = stringResource(R.string.language), fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LanguageButton(label = stringResource(R.string.lang_fa), selected = lang == "fa", onClick = { onLanguageChange("fa") })
            LanguageButton(label = stringResource(R.string.lang_tr), selected = lang == "tr", onClick = { onLanguageChange("tr") })
        }
        Text(text = stringResource(R.string.demo_account_note), color = Muted)
        DemoBadge()
    }
}

@Composable
private fun LanguageButton(label: String, selected: Boolean, onClick: () -> Unit) {
    androidx.compose.material3.Button(
        onClick = onClick,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = if (selected) Purple else PurpleLight,
            contentColor = if (selected) Color.White else Purple
        ),
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(text = label, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ProductCard(product: Product, lang: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = product.name(lang), fontWeight = FontWeight.SemiBold)
                DemoBadge()
            }
            Text(text = product.brand, color = Muted, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = PriceFormatter.formatPrice(product.iranPrice, "Toman"), color = Navy, fontSize = 13.sp)
                Text(text = PriceFormatter.formatPrice(product.turkeyPrice, "TRY"), color = Turquoise, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun OpportunityCard(opportunity: MarketOpportunity, lang: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardColor)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = opportunity.title(lang), fontWeight = FontWeight.SemiBold)
                DemoBadge()
            }
            Text(text = opportunity.goods, color = Muted, fontSize = 13.sp)
            Text(text = "${opportunity.quantity} • ${opportunity.price} ${opportunity.currency} • ${opportunity.city}", fontSize = 13.sp)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = Muted)
        Text(text = value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PriceCard(title: String, value: String, note: String) {
    Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, color = Muted, fontSize = 13.sp)
            Text(text = value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Navy)
            Text(text = note, color = Muted, fontSize = 12.sp)
        }
    }
}
