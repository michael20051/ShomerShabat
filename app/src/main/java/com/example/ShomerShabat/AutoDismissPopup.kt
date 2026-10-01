package com.example.ShomerShabat

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@Composable
fun AutoDismissPopup(title1: String, content: String) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(
            text=title1,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Right,
            style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl) )},
        text = { Text(
            text=content,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Right,
            style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl) )},
        confirmButton = {}
    )

    LaunchedEffect(Unit) {
        delay(1.5.seconds)
    }

}