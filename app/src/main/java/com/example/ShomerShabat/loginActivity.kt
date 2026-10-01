package com.example.ShomerShabat
import android.Manifest
import androidx.compose.foundation.layout.fillMaxWidth
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import kotlinx.coroutines.delay
import org.json.JSONObject
import kotlin.time.Duration.Companion.seconds
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

class LoginActivity : ComponentActivity() { // ודא שהמחלקה יורשת מ-ComponentActivity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // חובה קודם כל לקרוא ל-super
        // הבלוק הזה מחבר את ה-Compose למסך הרגיל
        setContent {
            val context = LocalContext.current
            val sharedPreferences = context.getSharedPreferences("MyAppPrefs",
                Context.MODE_PRIVATE)
            val isLoggedIn = sharedPreferences.getBoolean("IS_LOGGED_IN", false)
            val authorizationLevel = sharedPreferences.getInt("accessLevel", 0)
            if (isLoggedIn) {
                loggedIn(authorizationLevel, context,false)
            } else { LoginScreen() }
            OverlayPermission()
        }
    }
}

@Composable
fun LoginScreen() {
    // --- ניהול ה-State (הנתונים של המסך) ---
    // אלו משתנים חכמים. אם הם משתנים, כל המסך מתרענן אוטומטית
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var serverResponseText by remember { mutableStateOf("") }
    var serverResponseColor by remember { mutableStateOf(Color.Black) }
    var isLoading by remember { mutableStateOf(false) } // כדי לדעת מתי להציג טעינה
    val context = LocalContext.current
    val sharedPreferences = context.getSharedPreferences(
        "MyAppPrefs", Context.MODE_PRIVATE)
    var showDialog by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission() ) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val isGranted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!isGranted) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    // --- בניית ממשק המשתמש (UI) ---
    // Column מסדר את כל מה שבתוכו אחד מתחת לשני
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp), // הוספת ריווח מהקצוות
        horizontalAlignment = Alignment.CenterHorizontally, // מירכוז לאמצע המסך
        verticalArrangement = Arrangement.Center
    ) {
        // 1. שדה טלפון
        OutlinedTextField(
            value = phone, // מה שכתוב בפנים כרגע
            onValueChange = { phone = it }, // מה קורה כשמקלידים
            label = { Text("טלפון") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType= KeyboardType.Phone)
        )
        Spacer(modifier = Modifier.height(16.dp))
        // 2. שדה סיסמה
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("סיסמה") },
            visualTransformation = PasswordVisualTransformation(), // הופך לכוכביות
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(32.dp))
        // 3. כפתור התחברות
        Button(
            onClick = {
                // בלחיצה נשנה את הסטטוס ונשלח בקשה
                isLoading = true
                serverResponseText = "מתחבר לשרת..."
                serverResponseColor = Color.Gray
                performLoginRequest(phone, password) { success, message, accessLevel, needNewPassword ->
                    // זה מה שיקרה כשהתשובה תחזור
                    isLoading = false
                    serverResponseText = message
                    if (success) {
                        showDialog = true
                        serverResponseColor = Color(0xFF4CAF50) // ירוק
                        sharedPreferences.edit {
                            putBoolean("IS_LOGGED_IN", true)
                            putString("USER_PHONE",phone)
                            putInt("accessLevel",accessLevel)
                            putBoolean("needNewPassword",needNewPassword )
                        }
                        android.util.Log.d("TRACE", "Login_activity.req_success")
                        loggedIn(accessLevel,context,needNewPassword)
                        serverResponseColor = Color(0xFFF44336) // אדום
                        serverResponseText="אינך מורשה!"
                    } else {
                        serverResponseColor = Color(0xFFF44336) // אדום
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading // נכבה את הכפתור בזמן טעינה
        ) {
            Text("התחבר")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = serverResponseText,
            color = serverResponseColor  )
    }
    if(showDialog)
        AutoDismissPopup("ההתחברות בוצעה בהצלחה!",
                    " טוען מסך ראשי...")
}
// פונקציה פשוטה שעושה רק את העבודה מול השרת
fun performLoginRequest(phone: String, pass: String, onResult: (Boolean, String, Int, Boolean) -> Unit) {
    val client = OkHttpClient()
    val jsonPayload = """{"phone": "$phone", "password": "$pass"}"""
    val mediaType = "application/json; charset=utf-8".toMediaTypeOrNull()
    val body = jsonPayload.toRequestBody(mediaType)
    val request = Request.Builder()
        .url("http://michaeld2026.duckdns.org").post(body).build()
    client.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            onResult(false, "שגיאת תקשורת", 0,false)
        }

        override fun onResponse(call: Call, response: Response) {
            val responseBody = response.body?.string()

            if (response.isSuccessful && responseBody != null) {
                // המרת התשובה מהשרת לאובייקט JSON ומשיכת רמת הגישה
                val jsonObject = JSONObject(responseBody)
                val accessLevel = jsonObject.getInt("access_level") // השם תלוי באיך שהשרת שלך בנוי
                val needNewPassword=jsonObject.getBoolean("needNewPassword")
                onResult(true, "התחברות הצליחה!", accessLevel,needNewPassword)
            } else {
                onResult(false, "פרטים שגויים", 0,false)
            }
        }
    })
}

fun loggedIn(accessLevel:Int, context: Context, needNewPassword: Boolean){
    when (accessLevel) {
        3-> {
            // TODO: editor screen
        }
        2 -> {
            if(!needNewPassword) {
                // טעינת מסך מנהלים
                val intent = Intent(context, AdminUser::class.java).apply {
                    // החלף את 'dataToPass' במידע האמיתי שתרצה להעביר מהשרת
                    putExtra("INTERNET_DATA", "שלום מנהל!") }
                context.startActivity(intent)
            }
            else{
                val intent = Intent(context, ChangePassword::class.java).apply {
                // החלף את 'dataToPass' במידע האמיתי שתרצה להעביר מהשרת
                putExtra("INTERNET_DATA", "יש לשנות את הסיסמה!") }
                context.startActivity(intent)
            }
            // 3. סגירת המסך הנוכחי
            (context as? Activity)?.finish()
        }
        1 -> {
            // טעינת מסך משתמש רגיל
            val intent = Intent(context, RegularUser::class.java).apply {
                // החלף את 'dataToPass' במידע האמיתי שתרצה להעביר מהשרת
                putExtra("INTERNET_DATA", "שלום משתמש!")
            }
            context.startActivity(intent)
            // 3. סגירת המסך הנוכחי
            (context as? Activity)?.finish()
        }
        else -> {
            return
        }
    }
}

@Composable
fun OverlayPermission() {
    val context = LocalContext.current
    var showPermissionNeeded by remember { mutableStateOf(false) }
    var permissionDeniedCounter by remember { mutableIntStateOf(0) }
    // 1. הגדרת המשגר שממתין לחזרה ממסך ההגדרות
    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { _ -> if (!Settings.canDrawOverlays(context)) {permissionDeniedCounter++}
    }
    LaunchedEffect(permissionDeniedCounter) {
        if (!Settings.canDrawOverlays(context)) {
            // 3. אם אין, בונים נתיב ישיר למסך ההגדרות של האפליקציה שלך
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
            showPermissionNeeded=true
            delay(1.5.seconds)
            showPermissionNeeded=false
            // 4. משגרים את מסך ההגדרות
            overlayPermissionLauncher.launch(intent)
        }
    }
    if(showPermissionNeeded){
        AutoDismissPopup("הרשאה נדרשת!"
            ,"במסך הבא יש לאשר הצגה מעל אפליקציות אחרות")
    }
}

// התגית הזו אומרת לאנדרואיד סטודיו לצייר את הפונקציה הזו בחלון צדדי
// showBackground = true נותן רקע לבן כדי שיהיה נוח לראות את הטקסט
@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    // מומלץ לעטוף בעיצוב הבסיסי כדי שזה ייראה כמו באפליקציה האמיתית
    MaterialTheme {
        LoginScreen()
    }
}

