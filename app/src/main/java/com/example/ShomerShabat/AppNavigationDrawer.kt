package com.example.ShomerShabat

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.core.content.edit
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigationWrapper( isAdmin: Boolean = false, isEditor:Boolean = false,
    content: @Composable (PaddingValues) -> Unit // כאן ייכנס התוכן של המסך הספציפי
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var showTip by remember { mutableStateOf(false) }
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(5.dp))

                NavigationDrawerItem(
                    label = { Text(text="הגדרות התראה", fontWeight= FontWeight.SemiBold) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        /* TODO: לוגיקת הגדרות */
                    },
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 8.dp)
                )
                if (isAdmin||isEditor) {
                    NavigationDrawerItem(
                        label = { Text(text="שיבוצים להיום", fontWeight= FontWeight.SemiBold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            /* TODO: פופאפ טעינה, שולף מהשרת את כל השמירות להיום */
                        },
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 8.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(text="שיבוצים קודמים", fontWeight= FontWeight.SemiBold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            /* TODO: פופאפ טעינה, שולף מהשרת את השמירות לשבוע האחרון */
                        },
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 8.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(fontWeight = FontWeight.SemiBold,text="הוספת אנשים מאקסל") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            /* TODO: העלאת קובץ, פופאפ "מעלה" והודעת הצלחה/כישלון */
                        },
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 8.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(fontWeight = FontWeight.SemiBold,text="הוספת אנשים ידנית") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            /* TODO: שם:טלפון, כפתור פלוס להוספת אדם נוסף וכפתור שמירה שיעלה את הנתונים לשרת, הוספת פופאפ "מעלה" ואז משתנה ל"הצלחה" וחוזר למסך ראשי*/
                        },
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 8.dp)
                    )
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = "עדכון אנשים מקובץ",
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            /* TODO: פופאפ טעינה, שולף מהשרת את השמירות לשבוע האחרון */
                        },
                        badge = {
                            Box {
                                IconButton(onClick = { showTip = true }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = "מידע נוסף"
                                    )
                                }
                                if (showTip) {
                                    InfoPopup(explanation = "עדכון אנשים-מוחק את המאגר הקיים ומכניס רק מי שמופיע בקובץ")
                                    LaunchedEffect(key1 = Unit) {
                                        delay(duration = 3.seconds)
                                        showTip = false
                                    }
                                }
                            }
                        },
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 8.dp)
                    )

                    NavigationDrawerItem(
                        label = { Text(text="מחיקת אנשים", fontWeight= FontWeight.SemiBold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            /* TODO: פופאפ טעינה, שולף מהשרת את השמירות לשבוע האחרון */
                        },
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 8.dp)
                    )
                }
                if(isEditor){
                    NavigationDrawerItem(
                        label = { Text(color = Color.Green, text= "הגדרת מיקום חדש",
                            fontWeight= FontWeight.Bold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            /* TODO: לוגיקת הגדרת מיקום;שם המיקום, כמות שומרים דרושים, משך שמירה */
                        },
                        modifier = Modifier.padding(horizontal = 5.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(color = Color.Green, text= "שינוי משך שמירה",
                            fontWeight= FontWeight.SemiBold) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            /* TODO: לוגיקת שינוי שמירה. לאפשר רק שיתחלק ב 24 */
                        },
                        modifier = Modifier.padding(horizontal = 5.dp)
                    )
                }
                NavigationDrawerItem(
                    label = { Text(color = Color.Blue, text= "שינוי סיסמה",
                                fontWeight= FontWeight.SemiBold) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        val intent = Intent(context, ChangePassword::class.java)
                        context.startActivity(intent)
                    },
                    modifier = Modifier.padding(horizontal = 5.dp)
                )
                NavigationDrawerItem(
                    label = { Text(fontWeight = FontWeight.Bold, color = Color.Red,text= "התנתקות") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        val sharedPreferences = context.getSharedPreferences("MyAppPrefs",
                            Context.MODE_PRIVATE)
                        sharedPreferences.edit{clear()}
                        val intent = Intent(context, LoginActivity::class.java)
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    },
                    modifier = Modifier.padding(horizontal = 5.dp)
                )
            }
        }
    ) {
        Scaffold { innerPadding ->
            Box(modifier = Modifier.fillMaxSize()){
                content(innerPadding)
                IconButton(
                    onClick = { scope.launch { drawerState.open() } },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                ) {
                    Icon(Icons.Default.Menu, contentDescription = "פתיחת תפריט")
                }
            }
        }
    }
}


@Preview(showBackground = true, widthDp = 360, heightDp = 640)
@Composable
fun AppNavigationWrapperPreview() {
    MaterialTheme {
        AppNavigationWrapper(
            isAdmin = true, isEditor = true
        ) { innerPadding ->
            // תוכן מדומה כדי להמחיש איך המסך ייראה
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                Text("התוכן של המסך הספציפי יופיע כאן")
            }
        }
    }
}
