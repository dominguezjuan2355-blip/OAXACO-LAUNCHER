package com.oaxaco.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LaunchApp(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
            android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        setContent { OaxacoHome() }
    }
}

@Composable
fun OaxacoHome() {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var showApps by remember { mutableStateOf(false) }
    var apps by remember { mutableStateOf(emptyList<LaunchApp>()) }

    fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        apps = context.packageManager.queryIntentActivities(intent, 0)
            .mapNotNull { info ->
                try {
                    LaunchApp(info.loadLabel(context.packageManager).toString(), info.activityInfo.packageName, info.loadIcon(context.packageManager))
                } catch (_: Exception) { null }
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    LaunchedEffect(Unit) { loadApps() }
    val filtered = apps.filter { it.label.contains(query, ignoreCase = true) }

    Box(modifier = Modifier.fillMaxSize().background(
        Brush.linearGradient(listOf(Color(0xFFF9FCFF), Color(0xFFEAF3FA), Color(0xFFF8F7FC)))
    )) {
        Box(Modifier.size(230.dp).offset(x = 210.dp, y = 110.dp).blur(65.dp).background(Color(0x99C9E8FF), CircleShape))
        Box(Modifier.size(190.dp).offset(x = (-65).dp, y = 390.dp).blur(65.dp).background(Color(0x99E5DDFB), CircleShape))

        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp)) {
            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("OAXACO", fontSize = 13.sp, color = Color(0xFF738397), fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("Launcher", fontSize = 26.sp, color = Color(0xFF172536), fontWeight = FontWeight.SemiBold)
                }
                Surface(shape = CircleShape, color = Color.White.copy(alpha = .55f), tonalElevation = 2.dp) {
                    IconButton(onClick = { showApps = !showApps }) { Icon(Icons.Default.Apps, "Aplicaciones", tint = Color(0xFF34495E)) }
                }
            }
            Spacer(Modifier.height(34.dp))
            val date = remember { SimpleDateFormat("EEEE, d MMMM", Locale("es", "MX")).format(Date()).replaceFirstChar { it.uppercase() } }
            Text(date, color = Color(0xFF78899A), fontSize = 14.sp)
            Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()), color = Color(0xFF1D3044), fontSize = 58.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.height(20.dp))
            GlassCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (showApps) "Todas tus apps" else "Tu espacio", color = Color(0xFF718397), fontSize = 12.sp)
                        Text(if (showApps) "${apps.size} aplicaciones" else "Todo en calma.", color = Color(0xFF203247), fontSize = 20.sp, fontWeight = FontWeight.Medium)
                    }
                    Icon(Icons.Default.Settings, contentDescription = "Ajustes", tint = Color(0xFF718397), modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.height(18.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar aplicaciones", color = Color(0xFF8796A5)) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color(0xFF718397)) },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White.copy(alpha = .48f),
                    focusedContainerColor = Color.White.copy(alpha = .72f),
                    unfocusedBorderColor = Color.White.copy(alpha = .8f),
                    focusedBorderColor = Color(0xFFB7D9F1)
                )
            )
            Spacer(Modifier.height(18.dp))
            Text(if (showApps) "APLICACIONES" else "APPS", color = Color(0xFF8191A1), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.height(10.dp))
            LazyVerticalGrid(columns = GridCells.Fixed(4), modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
                items(filtered.take(if (showApps) filtered.size else 12), key = { it.packageName }) { app ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                        val launch = context.packageManager.getLaunchIntentForPackage(app.packageName)
                        if (launch != null) context.startActivity(launch)
                    }.padding(vertical = 5.dp)) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.graphics.painter.DrawablePainter(app.icon),
                            contentDescription = app.label,
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(15.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(app.label, color = Color(0xFF34485B), fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
            GlassCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    Text("OAXACO", color = Color(0xFF60758A), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("•", color = Color(0xFFB5C9DA), fontSize = 20.sp)
                    Text("LIQUID GLASS", color = Color(0xFF8798A8), fontSize = 10.sp, letterSpacing = 1.sp)
                    IconButton(onClick = { showApps = !showApps }) { Icon(Icons.Default.Apps, "Abrir aplicaciones", tint = Color(0xFF526B80)) }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(alpha = .48f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = .85f)),
        shadowElevation = 8.dp
    ) {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 15.dp), content = content)
    }
}
