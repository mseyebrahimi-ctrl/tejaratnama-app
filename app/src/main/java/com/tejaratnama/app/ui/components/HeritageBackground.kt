package com.tejaratnama.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.tejaratnama.app.R
import com.tejaratnama.app.ui.theme.Bg

@Composable
fun HeritageBackground(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
        Image(
            painter = painterResource(id = R.drawable.arg_alishah),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().alpha(0.05f)
        )
        Image(
            painter = painterResource(id = R.drawable.sardar_maku),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().alpha(0.04f)
        )
        content()
    }
}
