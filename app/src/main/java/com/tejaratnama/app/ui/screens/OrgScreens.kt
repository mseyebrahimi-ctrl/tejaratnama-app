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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tejaratnama.app.R
import com.tejaratnama.app.config.OrgConfig
import com.tejaratnama.app.ui.components.DemoBadge
import com.tejaratnama.app.ui.theme.Card as CardColor
import com.tejaratnama.app.ui.theme.Muted
import com.tejaratnama.app.ui.theme.Navy
import com.tejaratnama.app.ui.theme.Purple
import com.tejaratnama.app.util.OrgFacilitation
import androidx.compose.ui.res.stringResource

@Composable
fun OrgFacilitationScreen(lang: String) {
    if (!OrgConfig.ORG_ENABLED) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(text = stringResource(R.string.no_data), color = Muted)
        }
        return
    }
    val axes = OrgFacilitation.axes(lang)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = stringResource(R.string.org_title), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Navy)
        DemoBadge()
        Text(text = stringResource(R.string.org_role), color = Muted, fontSize = 13.sp)
        axes.forEach { a ->
            Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = a.icon, fontSize = 18.sp)
                        Text(text = "${a.n}. ${a.title}", fontWeight = FontWeight.SemiBold, color = Navy)
                    }
                    a.items.forEach { it ->
                        Text(text = "• $it", color = Muted, fontSize = 13.sp)
                    }
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = CardColor)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = stringResource(R.string.org_boundary_title), fontWeight = FontWeight.Bold, color = Navy)
                Text(text = stringResource(R.string.org_is_header), fontWeight = FontWeight.SemiBold, color = Navy)
                OrgFacilitation.isList(lang).forEach { Text(text = "• $it", fontSize = 13.sp) }
                Text(text = stringResource(R.string.org_isnot_header), fontWeight = FontWeight.SemiBold, color = Navy)
                OrgFacilitation.isNotList(lang).forEach { Text(text = "• $it", fontSize = 13.sp) }
            }
        }
    }
}
