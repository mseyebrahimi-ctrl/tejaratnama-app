package com.tejaratnama.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tejaratnama.app.R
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
import com.tejaratnama.app.util.SearchWizard
import com.tejaratnama.app.util.SearchWizardSelection
import androidx.compose.ui.res.stringResource

@Composable
fun SearchWizardScreen(repo: MarketRepository, lang: String) {
    var step by remember { mutableStateOf(0) }
    var selection by remember { mutableStateOf(SearchWizardSelection()) }
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var categories by remember { mutableStateOf<List<com.tejaratnama.app.data.model.Category>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf<List<Product>?>(null) }

    LaunchedEffect(Unit) {
        categories = repo.categories()
        products = repo.products()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = stringResource(R.string.wizard_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()

        if (results == null) {
            Text(text = "${stringResource(R.string.wizard_step)} ${step + 1} ${stringResource(R.string.wizard_of)} ${SearchWizard.STEP_COUNT}", color = Muted, fontSize = 13.sp)
            Text(text = SearchWizard.stepTitle(lang, step), fontWeight = FontWeight.SemiBold, color = Navy)

            when (step) {
                0 -> {
                    categories.forEach { c ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = if (selection.categoryId == c.id) Turquoise.copy(alpha = 0.2f) else CardColor)
                        ) {
                            TextButton(onClick = { selection = selection.copy(categoryId = c.id) }) {
                                Text(text = c.name(lang))
                            }
                        }
                    }
                }
                4 -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MarketChip("IR", selection.market == "IR") { selection = selection.copy(market = "IR") }
                        MarketChip("TR", selection.market == "TR") { selection = selection.copy(market = "TR") }
                    }
                }
                else -> {
                    val value = when (step) {
                        1 -> selection.productType
                        2 -> selection.brand
                        3 -> selection.spec
                        5 -> selection.purchaseType
                        6 -> selection.consumption
                        7 -> selection.quantity
                        8 -> selection.budget
                        else -> ""
                    }
                    OutlinedTextField(
                        value = value,
                        onValueChange = { v ->
                            selection = when (step) {
                                1 -> selection.copy(productType = v)
                                2 -> selection.copy(brand = v)
                                3 -> selection.copy(spec = v)
                                5 -> selection.copy(purchaseType = v)
                                6 -> selection.copy(consumption = v)
                                7 -> selection.copy(quantity = v)
                                8 -> selection.copy(budget = v)
                                else -> selection
                            }
                        },
                        label = { Text(SearchWizard.stepTitle(lang, step)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            error?.let { Text(text = it, color = Muted) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (step > 0) {
                    TextButton(onClick = { step--; error = null }) { Text(text = stringResource(R.string.wizard_prev), color = Purple) }
                }
                Button(onClick = {
                    val err = SearchWizard.validate(step, selection, lang)
                    if (err != null) { error = err; return@Button }
                    error = null
                    if (step < SearchWizard.STEP_COUNT - 1) step++
                    else results = SearchWizard.filterProducts(products, selection)
                }) {
                    Text(text = if (step == SearchWizard.STEP_COUNT - 1) stringResource(R.string.wizard_finish) else stringResource(R.string.wizard_next))
                }
            }
        } else {
            Text(text = stringResource(R.string.wizard_results), fontWeight = FontWeight.Bold, color = Navy)
            results!!.forEach { p ->
                Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = p.name(lang), fontWeight = FontWeight.SemiBold, color = Navy)
                        Text(text = "${stringResource(R.string.price_iran)}: ${PriceFormatter.formatPrice(p.iranPrice, "Toman")}", fontSize = 13.sp)
                        Text(text = "${stringResource(R.string.price_turkey)}: ${PriceFormatter.formatPrice(p.turkeyPrice, "TRY")}", fontSize = 13.sp)
                    }
                }
            }
            TextButton(onClick = { results = null; step = 0; selection = SearchWizardSelection() }) {
                Text(text = stringResource(R.string.wizard_restart), color = Purple)
            }
        }
    }
}

@Composable
private fun MarketChip(code: String, selected: Boolean, onClick: () -> Unit) {
    androidx.compose.material3.Button(
        onClick = onClick,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = if (selected) Purple else PurpleLight,
            contentColor = if (selected) androidx.compose.ui.graphics.Color.White else Purple
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(999.dp)
    ) { Text(text = code) }
}
