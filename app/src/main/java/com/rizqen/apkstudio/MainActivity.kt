package com.rizqen.apkstudio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipFile

private val Ink = Color(0xFF20264A)
private val Indigo = Color(0xFF5146E5)
private val Blue = Color(0xFF2588E8)
private val Teal = Color(0xFF0E9FAD)
private val Canvas = Color(0xFFF3F5FC)
private val Muted = Color(0xFF727A96)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudioScreen() }
    }

    @Composable
    private fun StudioScreen() {
        var fileName by remember { mutableStateOf("No APK selected") }
        var entries by remember { mutableStateOf(listOf<String>()) }
        var status by remember { mutableStateOf("Select an APK from your phone to get started.") }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
                fileName = displayName(uri)
                status = "Reading APK archive…"
                inspect(uri) { result, error ->
                    entries = result
                    status = error ?: ("Successfully scanned " + result.size + " archive entries.")
                }
            }
        }

        MaterialTheme(colorScheme = lightColorScheme(
            primary = Indigo, secondary = Teal, background = Canvas, surface = Color.White,
            onPrimary = Color.White, onBackground = Ink, onSurface = Ink
        )) {
            Surface(Modifier.fillMaxSize(), color = Canvas) {
                Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(46.dp).background(Brush.linearGradient(listOf(Indigo, Blue)), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Android, null, tint = Color.White, modifier = Modifier.size(29.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("RIZQEN", color = Indigo, letterSpacing = 2.5.sp, fontSize = 11.sp)
                            Text("APK STUDIO", color = Ink, style = MaterialTheme.typography.titleLarge)
                        }
                        Spacer(Modifier.weight(1f))
                        Surface(color = Color(0xFFE7E9FF), shape = RoundedCornerShape(50)) {
                            Text("V1 PREVIEW", Modifier.padding(horizontal = 11.dp, vertical = 7.dp), color = Indigo, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = Indigo), elevation = CardDefaults.cardElevation(5.dp)) {
                        Box(Modifier.background(Brush.linearGradient(listOf(Color(0xFF5146E5), Color(0xFF2588E8), Color(0xFF16A6B2))))) {
                            Column(Modifier.fillMaxWidth().padding(21.dp)) {
                                Text("YOUR APK WORKSPACE", color = Color(0xFFDDE6FF), letterSpacing = 1.7.sp, style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.height(9.dp))
                                Text("Explore apps.\nUnderstand what’s inside.", color = Color.White, style = MaterialTheme.typography.headlineSmall)
                                Spacer(Modifier.height(8.dp))
                                Text("A clean workspace to inspect APK files right from your phone.", color = Color(0xFFE8F1FF), style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(18.dp))
                                Button(onClick = { picker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream")) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Indigo),
                                    shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
                                    Icon(Icons.Default.FolderOpen, null)
                                    Spacer(Modifier.width(9.dp))
                                    Text("Choose APK file", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(17.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        MetricCard("FILES FOUND", entries.size.toString(), Teal, Modifier.weight(1f))
                        MetricCard("SELECTED FILE", if (entries.isEmpty()) "—" else "1 APK", Indigo, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(36.dp).background(Color(0xFFE7E9FF), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Security, null, tint = Indigo)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Archive explorer", color = Ink, style = MaterialTheme.typography.titleMedium)
                            Text("Browse the contents of your selected APK", color = Muted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (entries.isEmpty()) {
                        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.InsertDriveFile, null, tint = Color(0xFF9BA4C5), modifier = Modifier.size(34.dp))
                                Spacer(Modifier.height(9.dp))
                                Text(fileName, color = Ink, style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(5.dp))
                                Text(status, color = Muted, style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(3.dp))
                                Text("Your original APK is kept unchanged.", color = Teal, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    } else {
                        Text(status, color = Muted, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(7.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.weight(1f)) {
                            items(entries) { entry ->
                                Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                    Text(entry, Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), color = Ink, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("INSPECTOR PREVIEW  •  APK MODIFICATION NOT YET ENABLED", color = Muted, style = MaterialTheme.typography.labelSmall, letterSpacing = 0.4.sp)
                }
            }
        }
    }

    @Composable
    private fun MetricCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
        Card(modifier = modifier, shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Text(label, color = Muted, style = MaterialTheme.typography.labelSmall, letterSpacing = 0.5.sp)
                Spacer(Modifier.height(5.dp))
                Text(value, color = accent, style = MaterialTheme.typography.titleLarge)
            }
        }
    }

    private fun displayName(uri: Uri): String {
        var name = "selected.apk"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && index >= 0) name = cursor.getString(index)
        }
        return name
    }

    private fun inspect(uri: Uri, done: (List<String>, String?) -> Unit) {
        try {
            val temp = File(cacheDir, "apk-inspect-" + System.currentTimeMillis() + ".apk")
            contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "Unable to open the selected file." }
                FileOutputStream(temp).use { output -> input.copyTo(output) }
            }
            val names = mutableListOf<String>()
            ZipFile(temp).use { zip ->
                val all = zip.entries()
                while (all.hasMoreElements() && names.size < 2000) names.add(all.nextElement().name)
            }
            temp.delete()
            done(names, null)
        } catch (e: Exception) {
            done(emptyList(), "Unable to inspect this file: " + (e.localizedMessage ?: "unknown error"))
        }
    }
}
