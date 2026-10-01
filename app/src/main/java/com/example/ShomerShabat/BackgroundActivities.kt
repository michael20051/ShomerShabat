package com.example.ShomerShabat
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.media.MediaPlayer
import android.media.RingtoneManager
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun PlayMassageSound() {//TODO: activate by an alert
    val context = LocalContext.current
    try {
        // 1. קבלת הנתיב (Uri) של הצליל המבוקש.
        // אפשר לשנות את TYPE_NOTIFICATION ל- TYPE_ALARM או TYPE_RINGTONE
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        // 2. טעינת הצליל למנהל הצלצולים
        val ringtone = RingtoneManager.getRingtone(context, soundUri)

        // 3. הפעלת הצליל
        ringtone.play()

    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@Composable
fun FullRingtoneScreen() {//TODO: change activation to automatic
    val context = LocalContext.current

    // משתנה שיחזיק את נגן המדיה שלנו כדי שנוכל לשלוט בו
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    Column(modifier = Modifier.padding(16.dp)) {
        Button(
            onClick = {
                // מונע הפעלה כפולה אם כבר מנגן
                if (mediaPlayer == null) {
                    // 1. קבלת הנתיב לצלצול הטלפון המובנה
                    val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

                    // 2. יצירת הנגן והגדרת לולאה
                    mediaPlayer = MediaPlayer.create(context, soundUri).apply {
                        isLooping = true // כאן אנחנו אומרים לו להתנהג כמו שיחה נכנסת (לנגן ברצף)
                        start()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            Text("הפעל צלצול טלפון")
        }

        Button(
            onClick = {
                // 3. עצירת הצלצול ושחרור הזיכרון
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("עצור צלצול")
        }
    }
}
@Preview(showBackground = true)
@Composable
fun RingtonePreview(){
    MaterialTheme{
    FullRingtoneScreen()
    }
}