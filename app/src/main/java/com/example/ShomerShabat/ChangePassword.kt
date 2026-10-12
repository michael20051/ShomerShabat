package com.example.ShomerShabat

import android.app.Activity
import android.os.Bundle
import android.os.PersistableBundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.layout.fillMaxWidth
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.core.content.edit


class ChangePassword : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?, persistentState: PersistableBundle?) {
        super.onCreate(savedInstanceState, persistentState)
        setContent{ ChangePassScreen() }
    }
}
@Composable
fun ChangePassScreen(){
    val context = LocalContext.current
    val sharedPreferences = context.getSharedPreferences(
        "MyAppPrefs", Context.MODE_PRIVATE)
    var oldPassword by remember { mutableStateOf("")}
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var showMismatchError by remember { mutableStateOf(false) }
    //TODO: fetch old pass from server
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = oldPassword,
            onValueChange = { oldPassword = it },
            label = { Text("סיסמה ישנה") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = newPassword,
            onValueChange = { newPassword = it },
            label = { Text("סיסמה חדשה") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = confirmNewPassword,
            onValueChange = { confirmNewPassword = it },
            label = { Text("אישור סיסמה") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Button(onClick = {
            if(newPassword!=confirmNewPassword){ showMismatchError=true}
            },modifier = Modifier.align(Alignment.CenterHorizontally)) {Text("שנה סיסמה")}
        if(showMismatchError){ AutoDismissPopup("","הסיסמאות לא תואמות")
            LaunchedEffect(Unit) {
                delay(1.5.seconds)
                showMismatchError=false }
        }
        else{
            sharedPreferences.edit { putBoolean("IS_LOGGED_IN", false) }
            //TODO: server call, change pass. if failed- show error and stay in screen
            val intent = Intent(context, LoginActivity::class.java)
            context.startActivity(intent)
            (context as? Activity)?.finish()
        }
    }
}
@Preview(showBackground = true)
@Composable
fun changePassPreview(){
    ChangePassScreen()
}