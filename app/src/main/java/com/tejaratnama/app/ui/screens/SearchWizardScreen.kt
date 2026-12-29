package com.tejaratnama.app.ui.screens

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
    var loading by remember { mutableStateOf(false) }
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CountryChip("IR", selection.origin == "IR") { selection = selection.copy(origin = "IR") }
                        CountryChip("TR", selection.origin == "TR") { selection = selection.copy(origin = "TR") }
                    }
                }
                1 -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CountryChip("IR", selection.destination == "IR") { selection = selection.copy(destination = "IR") }
                        CountryChip("TR", selection.destination == "TR") { selection = selection.copy(destination = "TR") }
                    }
                }
                2 -> {
                    categories.forEach { c ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = if (selection.categoryId == c.id) com.tejaratnama.app.ui.theme.Turquoise.copy(alpha = 0.2f) else CardColor)
                        ) {
                            TextButton(onClick = { selection = selection.copy(categoryId = c.id) }) {
                                Text(text = c.name(lang))
                            }
                        }
                    }
                }
                3 -> {
                    OutlinedTextField(
                        value = selection.productType,
                        onValueChange = { selection = selection.copy(productType = it) },
                        label = { Text(stringResource(R.string.wizard_product_type)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            error?.let { Text(text = it, color = com.tejaratnama.app.ui.theme.Muted) }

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
private fun CountryChip(code: String, selected: Boolean, onClick: () -> Unit) {
    androidx.compose.material3.Button(
        onClick = onClick,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = if (selected) com.tejaratnama.app.ui.theme.Purple else com.tejaratnama.app.ui.theme.PurpleLight,
            contentColor = if (selected) androidx.compose.ui.graphics.Color.White else com.tejaratnama.app.ui.theme.Purple
        ),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(999.dp)
    ) { Text(text = code) }
}