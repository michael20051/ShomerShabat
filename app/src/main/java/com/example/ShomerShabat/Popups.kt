package com.example.ShomerShabat

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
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
@Composable
fun InfoPopup(explanation: String){
    Surface(
        modifier = Modifier
            .padding(bottom = 45.dp) // דוחף את החלונית קצת למעלה שלא תסתיר את האייקון
            .widthIn(max = 200.dp), // מגביל את הרוחב כדי שייראה כמו חלונית קטנה
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant, // צבע רקע עדין
        shadowElevation = 4.dp // אפלולית קלה (צל) להבלטה
    ) {
        Text(
            text = explanation,
            modifier = Modifier.padding(8.dp),
            style = MaterialTheme.typography.bodySmall
        )
    }
}