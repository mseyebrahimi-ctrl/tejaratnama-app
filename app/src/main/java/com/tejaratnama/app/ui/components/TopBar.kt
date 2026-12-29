package com.tejaratnama.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tejaratnama.app.R
import com.tejaratnama.app.ui.theme.Navy
import com.tejaratnama.app.ui.theme.NavyDark
import com.tejaratnama.app.ui.theme.NavyLight
import com.tejaratnama.app.ui.theme.Purple
import com.tejaratnama.app.ui.theme.PurpleLight
import androidx.compose.ui.res.stringResource

@Composable
fun TopBar(title: String, lang: String, onLanguageChange: (String) -> Unit, onHelpClick: () -> Unit, onMenuClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(NavyDark, Navy, NavyLight)))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            TextButton(onClick = onMenuClick) {
                Text(text = "☰", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            TextButton(onClick = onHelpClick) {
                Text(text = stringResource(R.string.help_menu), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            LanguageChip(label = stringResource(R.string.lang_fa), selected = lang == "fa", onClick = { onLanguageChange("fa") })
            LanguageChip(label = stringResource(R.string.lang_tr), selected = lang == "tr", onClick = { onLanguageChange("tr") })
        }
    }
}

@Composable
private fun LanguageChip(label: String, selected: Boolean, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.background(
            if (selected) Purple else PurpleLight,
            RoundedCornerShape(999.dp)
        )
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Purple,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}
