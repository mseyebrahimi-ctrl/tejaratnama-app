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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tejaratnama.app.R
import com.tejaratnama.app.data.model.Transaction
import com.tejaratnama.app.data.model.TransactionStatus
import com.tejaratnama.app.data.repository.TransactionRepository
import com.tejaratnama.app.ui.components.DemoBadge
import com.tejaratnama.app.ui.theme.Card as CardColor
import com.tejaratnama.app.ui.theme.Muted
import com.tejaratnama.app.ui.theme.Navy
import com.tejaratnama.app.ui.theme.Purple
import com.tejaratnama.app.ui.theme.PurpleLight
import com.tejaratnama.app.util.TransactionStages
import kotlinx.coroutines.launch
import androidx.compose.ui.res.stringResource

@Composable
fun SafeDealScreen(lang: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = stringResource(R.string.safe_deal_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        Text(text = stringResource(R.string.safe_deal_intro), color = Muted, fontSize = 13.sp)

        StageCard(number = 1, title = stringResource(R.string.stage_1_title), desc = stringResource(R.string.stage_1_desc))
        StageCard(number = 2, title = stringResource(R.string.stage_2_title), desc = stringResource(R.string.stage_2_desc))
        StageCard(number = 3, title = stringResource(R.string.stage_3_title), desc = stringResource(R.string.stage_3_desc))
        StageCard(number = 4, title = stringResource(R.string.stage_4_title), desc = stringResource(R.string.stage_4_desc))
        StageCard(number = 5, title = stringResource(R.string.stage_5_title), desc = stringResource(R.string.stage_5_desc))

        Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = stringResource(R.string.safe_deal_disclaimer), color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun StageCard(number: Int, title: String, desc: String) {
    Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, fontWeight = FontWeight.SemiBold, color = Navy)
            Text(text = desc, color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
fun DealHubScreen(
    txRepo: TransactionRepository,
    lang: String,
    onRegister: () -> Unit,
    onTrack: () -> Unit,
    onSafeDeal: () -> Unit,
    onOrg: () -> Unit,
    onWizard: () -> Unit,
    onDashboard: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = stringResource(R.string.deal_hub_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        Text(text = stringResource(R.string.deal_hub_intro), color = Muted, fontSize = 13.sp)

        Button(onClick = onRegister, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.deal_register_button))
        }
        Button(onClick = onTrack, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.deal_track_button))
        }
        TextButton(onClick = onSafeDeal) {
            Text(text = stringResource(R.string.safe_deal_view), color = Purple)
        }
        if (com.tejaratnama.app.config.OrgConfig.ORG_ENABLED) {
            Button(onClick = onOrg, modifier = Modifier.fillMaxWidth()) {
                Text(text = stringResource(R.string.deal_org_button))
            }
        }
        Button(onClick = onWizard, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.deal_wizard_button))
        }
        Button(onClick = onDashboard, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.deal_dashboard_button))
        }
    }
}

@Composable
fun DealRegisterScreen(
    txRepo: TransactionRepository,
    lang: String,
    onDone: () -> Unit
) {
    var productName by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf("") }
    var delivery by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = stringResource(R.string.deal_register_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()

        OutlinedTextField(value = productName, onValueChange = { productName = it }, label = { Text(stringResource(R.string.field_product_name)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text(stringResource(R.string.field_quantity)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text(stringResource(R.string.field_price)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = origin, onValueChange = { origin = it }, label = { Text(stringResource(R.string.field_origin)) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = delivery, onValueChange = { delivery = it }, label = { Text(stringResource(R.string.field_delivery)) }, modifier = Modifier.fillMaxWidth())

        val canSubmit = productName.isNotBlank() && quantity.isNotBlank() && price.isNotBlank() && origin.isNotBlank() && delivery.isNotBlank()
        Button(
            onClick = {
                scope.launch {
                    txRepo.create(productName, quantity, price, origin, delivery)
                    saved = true
                    onDone()
                }
            },
            enabled = canSubmit,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.submit_deal))
        }
        if (saved) {
            Text(text = stringResource(R.string.deal_saved), color = Muted, fontSize = 12.sp)
        }
    }
}

@Composable
fun DealTrackScreen(
    txRepo: TransactionRepository,
    lang: String
) {
    var items by remember { mutableStateOf<List<Transaction>>(emptyList()) }
    var refresh by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(refresh) {
        items = txRepo.all()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = stringResource(R.string.deal_track_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()

        if (items.isEmpty()) {
            Text(text = stringResource(R.string.no_deals), color = Muted)
        } else {
            items.forEach { tx ->
                TransactionCard(
                    tx = tx,
                    lang = lang,
                    onAdvance = {
                        scope.launch {
                            txRepo.advance(tx.id)
                            refresh++
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TransactionCard(tx: Transaction, lang: String, onAdvance: () -> Unit) {
    val idx = TransactionStages.index(tx.status)
    Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = tx.productName, fontWeight = FontWeight.SemiBold, color = Navy)
                DemoBadge()
            }
            Text(text = "${tx.quantity} • ${tx.price} • ${tx.originCountry} → ${tx.deliveryLocation}", color = Muted, fontSize = 13.sp)
            Text(text = stringResource(R.string.deal_stage_progress, idx + 1), color = Muted, fontSize = 12.sp)
            Text(text = stringResource(statusLabel(tx.status)), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            if (!TransactionStages.isFinal(tx.status)) {
                TextButton(onClick = onAdvance) {
                    Text(text = stringResource(R.string.advance_stage), color = Purple)
                }
            }
        }
    }
}

@Composable
fun HelpScreen(lang: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = stringResource(R.string.help_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        Text(text = stringResource(R.string.help_intro), color = Muted, fontSize = 13.sp)
        HelpLine(stringResource(R.string.help_step1))
        HelpLine(stringResource(R.string.help_step2))
        HelpLine(stringResource(R.string.help_step3))
        HelpLine(stringResource(R.string.help_step4))
        HelpLine(stringResource(R.string.help_step5))
        HelpLine(stringResource(R.string.help_step6))
        HelpLine(stringResource(R.string.help_step7))
        Text(text = stringResource(R.string.help_install), color = Muted, fontSize = 12.sp)
        Text(text = stringResource(R.string.help_demo_note), color = Muted, fontSize = 12.sp)
        DemoBadge()
    }
}

@Composable
private fun HelpLine(text: String) {
    Text(text = text, fontSize = 14.sp)
}

private fun statusLabel(status: TransactionStatus): Int {
    return when (status) {
        TransactionStatus.AGREEMENT -> R.string.status_agreement
        TransactionStatus.GUARANTEE -> R.string.status_guarantee
        TransactionStatus.SHIPMENT -> R.string.status_shipment
        TransactionStatus.DELIVERY -> R.string.status_delivery
        TransactionStatus.RELEASE -> R.string.status_release
    }
}
