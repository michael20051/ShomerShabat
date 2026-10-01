package com.example.ShomerShabat

import androidx.activity.ComponentActivity
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import org.json.JSONObject
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.tooling.preview.Preview

class RegularUser : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RegularUserScreen()
        }
    }
}
@Composable
fun RegularUserScreen() {
    val context = LocalContext.current
    val sharedPreferences = context.getSharedPreferences("MyAppPrefs",
                                                    Context.MODE_PRIVATE)
    // שליפת הטלפון ששמרנו בהתחברות
    val userPhone = sharedPreferences.getString("USER_PHONE", "") ?: ""
    // ניהול מצבי המסך (State)
    var userName by remember { mutableStateOf("") }
    var placements by remember { mutableStateOf<List<Placement>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    // מופעל אוטומטית פעם אחת כשהמסך עולה
    LaunchedEffect(Unit) {
        fetchUserData(userPhone) { success, error, name, list ->
            isLoading = false
            if (success) {
                userName = name
                placements = list
            } else {
                errorMessage = error
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "שלום, $userName",
            color = Color.Red,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
            modifier = Modifier
                .align(alignment = Alignment.TopCenter)
                .padding(4.dp)
        )
    }
    AppNavigationWrapper(false) {
        // --- התוכן המרכזי ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else if (errorMessage.isNotEmpty()) {
                Text(text = errorMessage, color = Color.Red)
            } else {
                // רשימת השיבוצים נגללת
                // weight(1f) גורם לרשימה לתפוס את כל המקום הפנוי, ודוחף את הכפתור התחתון למטה
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(placements) { placement ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            // שורה שמציגה שעה ומיקום
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween, // מפצל אותם לצדדים
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = placement.location,
                                    style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl)
                                )
                                Text(
                                    text = placement.time,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class Placement(val time: String, val location: String)

fun fetchUserData(phone: String, onResult: (Boolean, String, String, List<Placement>) -> Unit) {
    val client = OkHttpClient()

    // שליחת הטלפון לשרת
    val jsonPayload = """{"phone": "$phone"}"""
    val body = jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())

    val request = Request.Builder()
        .url("https://your-api-url.com/getUserData") // החלף בכתובת השרת שלך
        .post(body)
        .build()

    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            onResult(false, "שגיאת תקשורת: ${e.message}", "", emptyList())
        }

        override fun onResponse(call: Call, response: Response) {
            val responseBody = response.body?.string()

            if (response.isSuccessful && responseBody != null) {
                try {
                    val jsonObject = JSONObject(responseBody)
                    val userName = jsonObject.getString("name")
                    val placementsArray = jsonObject.getJSONArray("placements")

                    val placementsList = mutableListOf<Placement>()
                    for (i in 0 until placementsArray.length()) {
                        val item = placementsArray.getJSONObject(i)
                        placementsList.add(
                            Placement(
                                time = item.getString("time"),
                                location = item.getString("location")
                            )
                        )
                    }

                    onResult(true, "", userName, placementsList)
                } catch (e: Exception) {
                    onResult(false, "שגיאה בפענוח הנתונים", "", emptyList())
                }
            } else {
                onResult(false, "שגיאה בקבלת נתונים מהשרת", "", emptyList())
            }
        }
    })
}

@Preview(showBackground = true)
@Composable
fun RegularPreview() {
    MaterialTheme{
        RegularUserScreen()
    }
}