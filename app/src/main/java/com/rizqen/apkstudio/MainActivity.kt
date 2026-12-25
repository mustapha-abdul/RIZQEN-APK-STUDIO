package com.rizqen.apkstudio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipFile

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { StudioScreen() }
    }

    @Composable
    private fun StudioScreen() {
        var fileName by remember { mutableStateOf("No APK selected") }
        var entries by remember { mutableStateOf(listOf<String>()) }
        var status by remember { mutableStateOf("Import an APK to inspect its archive.") }

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) { }
                fileName = displayName(uri)
                status = "Reading APK archive…"
                inspect(uri) { result, error ->
                    entries = result
                    status = error ?: "Found ${result.size} entries."
                }
            }
        }

        MaterialTheme(colorScheme = darkColorScheme(
            primary = Color(0xFFD8BD79),
            background = Color(0xFF101114),
            surface = Color(0xFF1B1D22)
        )) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Column(Modifier.fillMaxSize().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Android, null, tint = Color(0xFFD8BD79), modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("RIZQEN", color = Color(0xFFD8BD79), letterSpacing = 3.sp, fontSize = 12.sp)
                            Text("APK STUDIO", style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp)) {
                            Text("APK WORKSPACE", color = Color(0xFFD8BD79), style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.height(8.dp))
                            Text(fileName, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(status, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = { picker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream")) },
                                modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.FolderOpen, null)
                                Spacer(Modifier.width(8.dp))
                                Text("IMPORT APK")
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, null, tint = Color(0xFFD8BD79))
                        Spacer(Modifier.width(8.dp))
                        Text("ARCHIVE CONTENTS", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    if (entries.isEmpty()) {
                        Text("The files inside your APK will appear here.", color = Color.Gray)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(entries) { entry ->
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                    Text(entry, Modifier.fillMaxWidth().padding(10.dp), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text("V1 INSPECTOR • ORIGINAL APK IS NOT MODIFIED", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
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
            val temp = File(cacheDir, "apk-inspect-${System.currentTimeMillis()}.apk")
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
            done(emptyList(), "Unable to inspect this file: ${e.localizedMessage ?: "unknown error"}")
        }
    }
}
