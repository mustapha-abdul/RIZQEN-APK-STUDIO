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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.math.BigInteger
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.Date
import java.util.zip.ZipEntry
import java.util.zip.CRC32
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import com.android.apksig.ApkSigner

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
        var sourceApk by remember { mutableStateOf<File?>(null) }
        var fileName by remember { mutableStateOf("No APK selected") }
        var entries by remember { mutableStateOf(listOf<String>()) }
        var edits by remember { mutableStateOf(mapOf<String, String>()) }
        var editingPath by remember { mutableStateOf<String?>(null) }
        var editorText by remember { mutableStateOf("") }
        var status by remember { mutableStateOf("Choose an APK to inspect and edit supported text resources.") }
        var busy by remember { mutableStateOf(false) }
        var readyToExport by remember { mutableStateOf<File?>(null) }
        val scope = rememberCoroutineScope()

        val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                busy = true
                scope.launch {
                    val result = withContext(Dispatchers.IO) { copyAndInspect(uri) }
                    sourceApk = result.first
                    fileName = result.first?.name ?: "Selected file"
                    entries = result.second
                    edits = emptyMap()
                    editingPath = null
                    status = result.third
                    busy = false
                }
            }
        }

        val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.android.package-archive")) { uri ->
            val built = readyToExport
            if (uri != null && built != null) {
                busy = true
                scope.launch {
                    val message = withContext(Dispatchers.IO) {
                        try {
                            contentResolver.openOutputStream(uri)?.use { out -> built.inputStream().use { input -> input.copyTo(out) } }
                                ?: error("Could not write the output file.")
                            "Signed APK exported successfully. Install it from your Downloads or selected folder."
                        } catch (e: Exception) {
                            "Export failed: ${e.localizedMessage ?: "unknown error"}"
                        }
                    }
                    status = message
                    busy = false
                }
            }
        }

        MaterialTheme(colorScheme = lightColorScheme(primary = Indigo, secondary = Teal, background = Canvas, surface = Color.White, onPrimary = Color.White, onBackground = Ink, onSurface = Ink)) {
            Surface(Modifier.fillMaxSize(), color = Canvas) {
                Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).background(Brush.linearGradient(listOf(Indigo, Blue)), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Android, null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("RIZQEN", color = Indigo, letterSpacing = 2.5.sp, fontSize = 11.sp)
                            Text("APK STUDIO", color = Ink, style = MaterialTheme.typography.titleLarge)
                        }
                        Spacer(Modifier.weight(1f))
                        Surface(color = Color(0xFFE7E9FF), shape = RoundedCornerShape(50)) {
                            Text("BUILD 2", Modifier.padding(horizontal = 10.dp, vertical = 7.dp), color = Indigo, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    if (editingPath != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { editingPath = null }) { Icon(Icons.Default.ArrowBack, "Back") }
                            Column {
                                Text("Edit supported file", style = MaterialTheme.typography.titleMedium, color = Ink)
                                Text(editingPath!!, style = MaterialTheme.typography.labelSmall, color = Muted)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = editorText, onValueChange = { editorText = it },
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            label = { Text("File contents") },
                            placeholder = { Text("Edit text here…") },
                            minLines = 12,
                            shape = RoundedCornerShape(16.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = {
                            edits = edits + (editingPath!! to editorText)
                            status = "Changes saved in the workspace. Rebuild and sign when ready."
                            editingPath = null
                        }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                            Icon(Icons.Default.CheckCircle, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save file changes")
                        }
                    } else {
                        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = Indigo)) {
                            Box(Modifier.background(Brush.linearGradient(listOf(Indigo, Blue, Color(0xFF16A6B2))))) {
                                Column(Modifier.padding(19.dp)) {
                                    Text("APK WORKSPACE", color = Color(0xFFDDE6FF), letterSpacing = 1.5.sp, style = MaterialTheme.typography.labelMedium)
                                    Spacer(Modifier.height(7.dp))
                                    Text("Inspect. Edit. Rebuild. Sign.", color = Color.White, style = MaterialTheme.typography.headlineSmall)
                                    Spacer(Modifier.height(6.dp))
                                    Text("Edit supported text resources and create a separately signed APK. Your original file stays untouched.", color = Color(0xFFE8F1FF), style = MaterialTheme.typography.bodySmall)
                                    Spacer(Modifier.height(14.dp))
                                    Button(onClick = { picker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream", "application/zip")) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Indigo),
                                        shape = RoundedCornerShape(13.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                        Icon(Icons.Default.FolderOpen, null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Choose APK / APKS file")
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            MetricCard("ARCHIVE FILES", entries.size.toString(), Teal, Modifier.weight(1f))
                            MetricCard("CHANGES", edits.size.toString(), Indigo, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(13.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Security, null, tint = Indigo)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Archive explorer", color = Ink, style = MaterialTheme.typography.titleMedium)
                                Text(fileName, color = Muted, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        if (entries.isEmpty()) {
                            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.InsertDriveFile, null, tint = Color(0xFF9BA4C5), modifier = Modifier.size(32.dp))
                                    Spacer(Modifier.height(7.dp))
                                    Text(status, color = Muted, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        } else {
                            Text("Tap a supported text file to edit it. Compiled resources and app code are read-only.", color = Muted, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(5.dp))
                            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(entries) { path ->
                                    val editable = isEditableText(path)
                                    Card(
                                        Modifier.fillMaxWidth().clickable(enabled = editable) {
                                            val current = edits[path]
                                            busy = true
                                            scope.launch {
                                                val content = withContext(Dispatchers.IO) { current ?: readEntry(sourceApk, path) }
                                                editorText = content ?: ""
                                                editingPath = if (content != null) path else null
                                                if (content == null) status = "This file is too large or cannot be decoded as supported text."
                                                busy = false
                                            }
                                        },
                                        shape = RoundedCornerShape(11.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White)
                                    ) {
                                        Row(Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.InsertDriveFile, null, tint = if (editable) Teal else Color(0xFFADB4C8), modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(9.dp))
                                            Text(path, Modifier.weight(1f), color = Ink, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                            if (edits.containsKey(path)) Text("EDITED", color = Teal, style = MaterialTheme.typography.labelSmall)
                                            else if (editable) Text("EDIT", color = Indigo, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    val original = sourceApk
                                    if (original == null) status = "Select an APK first."
                                    else {
                                        busy = true
                                        status = "Rebuilding and signing…"
                                        scope.launch {
                                            val result = withContext(Dispatchers.IO) { rebuildAndSign(original, edits) }
                                            busy = false
                                            if (result.first != null) {
                                                readyToExport = result.first
                                                status = result.second
                                                exporter.launch("RIZQEN-modified-signed.apk")
                                            } else status = result.second
                                        }
                                    }
                                },
                                enabled = !busy && sourceApk != null && edits.isNotEmpty(),
                                modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Security, null)
                                Spacer(Modifier.width(8.dp))
                                Text(if (busy) "Working…" else "Rebuild & sign APK")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(status, color = Muted, style = MaterialTheme.typography.labelSmall, maxLines = 3)
                    }
                    if (busy) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(5.dp))
                    Text("SAFE MODE • Original APK is never overwritten", color = Muted, style = MaterialTheme.typography.labelSmall, letterSpacing = 0.3.sp)
                }
            }
        }
    }

    @Composable
    private fun MetricCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
        Card(modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                Text(label, color = Muted, style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(4.dp))
                Text(value, color = accent, style = MaterialTheme.typography.titleLarge)
            }
        }
    }

    private fun copyAndInspect(uri: Uri): Triple<File?, List<String>, String> {
        return try {
            val name = displayName(uri)
            val file = File(cacheDir, "source-${System.currentTimeMillis()}-${name.substringAfterLast('/')}")
            contentResolver.openInputStream(uri).use { input ->
                requireNotNull(input) { "Unable to open the selected file." }
                FileOutputStream(file).use { output -> input.copyTo(output) }
            }
            require(file.length() <= 300L * 1024 * 1024) { "File exceeds the 300 MB safety limit." }
            val paths = mutableListOf<String>()
            ZipFile(file).use { zip ->
                val it = zip.entries()
                while (it.hasMoreElements() && paths.size < 4000) paths.add(it.nextElement().name)
            }
            Triple(file, paths, "Scanned ${paths.size} archive entries. Only supported text files can be edited.")
        } catch (e: Exception) {
            Triple(null, emptyList(), "Could not open this archive: ${e.localizedMessage ?: "invalid file"}")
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

    private fun isEditableText(path: String): Boolean {
        val lower = path.lowercase()
        if (lower.startsWith("meta-inf/") || lower.endsWith(".dex") || lower.endsWith(".arsc") || lower.endsWith(".so") || lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".webp")) return false
        val allowedFolder = lower.startsWith("assets/") || lower.startsWith("res/raw/") || lower.startsWith("root/")
        val allowedExt = listOf(".txt", ".json", ".xml", ".properties", ".csv", ".html", ".css", ".js", ".md", ".ini", ".cfg").any { lower.endsWith(it) }
        return allowedFolder && allowedExt
    }

    private fun readEntry(apk: File?, path: String): String? {
        if (apk == null) return null
        return try {
            ZipFile(apk).use { zip ->
                val entry = zip.getEntry(path) ?: return null
                if (entry.size > 512 * 1024) return null
                val bytes = zip.getInputStream(entry).use { it.readBytes() }
                val text = bytes.toString(Charsets.UTF_8)
                if (text.contains('\u0000')) null else text
            }
        } catch (_: Exception) { null }
    }

    private fun rebuildAndSign(source: File, edits: Map<String, String>): Pair<File?, String> {
        return try {
            require(source.name.endsWith(".apk", true)) { "This first build can rebuild single APK files. APKS split bundles can be inspected, but rebuilding them is not enabled yet." }
            require(edits.isNotEmpty()) { "No file changes to rebuild." }
            val unsigned = File(cacheDir, "rebuilt-${System.currentTimeMillis()}.apk")
            val signed = File(cacheDir, "signed-${System.currentTimeMillis()}.apk")
            ZipFile(source).use { zip ->
                ZipOutputStream(unsigned.outputStream().buffered()).use { out ->
                    val it = zip.entries()
                    while (it.hasMoreElements()) {
                        val old = it.nextElement()
                        if (old.name.startsWith("META-INF/", true) && (old.name.endsWith(".SF", true) || old.name.endsWith(".RSA", true) || old.name.endsWith(".DSA", true) || old.name.endsWith(".EC", true) || old.name.equals("META-INF/MANIFEST.MF", true))) continue
                        val replacement = edits[old.name]?.toByteArray(Charsets.UTF_8)
                        val entry = ZipEntry(old.name)
                        entry.time = old.time
                        if (!old.isDirectory && old.method == ZipEntry.STORED) {
                            entry.method = ZipEntry.STORED
                            if (replacement != null) {
                                val crc = CRC32().apply { update(replacement) }
                                entry.size = replacement.size.toLong()
                                entry.compressedSize = replacement.size.toLong()
                                entry.crc = crc.value
                            } else {
                                entry.size = old.size
                                entry.compressedSize = old.size
                                entry.crc = old.crc
                            }
                        } else if (!old.isDirectory) {
                            entry.method = ZipEntry.DEFLATED
                        }
                        out.putNextEntry(entry)
                        if (replacement != null) out.write(replacement)
                        else if (!old.isDirectory) zip.getInputStream(old).use { it.copyTo(out) }
                        out.closeEntry()
                    }
                }
            }
            val signing = signingIdentity()
            val config = ApkSigner.SignerConfig.Builder("RIZQEN APK STUDIO", signing.first, listOf(signing.second)).build()
            ApkSigner.Builder(listOf(config))
                .setInputApk(unsigned)
                .setOutputApk(signed)
                .setV1SigningEnabled(true)
                .setV2SigningEnabled(true)
                .setV3SigningEnabled(true)
                .build()
                .sign()
            unsigned.delete()
            signed to "APK rebuilt and signed. It uses RIZQEN's local signing key; updates to the original app may require its original signing key."
        } catch (e: Exception) {
            null to "Build failed: ${e.localizedMessage ?: e.javaClass.simpleName}"
        }
    }

    private fun signingIdentity(): Pair<PrivateKey, X509Certificate> {
        val keyFile = File(filesDir, "studio-signing.p12")
        val password = "RizqenStudioLocalKey".toCharArray()
        val store = KeyStore.getInstance("PKCS12")
        if (keyFile.exists()) {
            keyFile.inputStream().use { store.load(it, password) }
            val alias = store.aliases().toList().first()
            return (store.getKey(alias, password) as PrivateKey) to (store.getCertificate(alias) as X509Certificate)
        }
        val bcProvider = BouncyCastleProvider()
        val generator = KeyPairGenerator.getInstance("RSA")
        generator.initialize(2048, SecureRandom())
        val pair: KeyPair = generator.generateKeyPair()
        val now = System.currentTimeMillis()
        val subject = X500Name("CN=RIZQEN APK STUDIO, OU=Local APK Signing, O=RIZQEN, C=NG")
        val builder = JcaX509v3CertificateBuilder(subject, BigInteger.valueOf(now), Date(now - 60_000), Date(now + 20L * 365 * 24 * 60 * 60 * 1000), subject, pair.public)
        val signer = JcaContentSignerBuilder("SHA256withRSA").setProvider(bcProvider).build(pair.private)
        val cert = JcaX509CertificateConverter().setProvider(bcProvider).getCertificate(builder.build(signer))
        cert.verify(pair.public)
        store.load(null, password)
        store.setKeyEntry("rizqen", pair.private, password, arrayOf(cert))
        keyFile.outputStream().use { store.store(it, password) }
        return pair.private to cert
    }
}
