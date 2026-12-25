package com.kunto.customstudio

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val Bg = Color(0xFF06060B)
private val Panel = Color(0xFF151421)
private val Violet = Color(0xFF8B5CF6)
private val Silver = Color(0xFFE5E7F5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KuntoApp() }
    }
}

@Composable
fun KuntoApp() {
    var tab by remember { mutableStateOf("BROWSER") }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Violet,
        onBackground = Silver, onSurface = Silver
    )) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("BROWSER", "SSH", "VPN", "LOG").forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = {
                            Icon(when(item) {
                                "BROWSER" -> Icons.Default.Language
                                "SSH" -> Icons.Default.Terminal
                                "VPN" -> Icons.Default.VpnKey
                                else -> Icons.Default.ReceiptLong
                            }, contentDescription = item)
                        },
                        label = { Text(item, fontSize = 10.sp) }
                    )
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().background(Bg).padding(padding).padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Menu, null, tint = Silver)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("KUNTO CUSTOM STUDIO", color = Silver, fontSize = 17.sp)
                        Text("HTTP Custom • Secure tools", color = Violet, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.Extension, null, tint = Violet)
                    Spacer(Modifier.width(14.dp))
                    Icon(Icons.Default.Sync, null, tint = Silver)
                }
                Spacer(Modifier.height(16.dp))
                when(tab) {
                    "BROWSER" -> BrowserScreen()
                    "SSH" -> SshScreen()
                    "VPN" -> VpnScreen()
                    else -> LogScreen()
                }
            }
        }
    }
}

@Composable
fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF343044))
    ) { Column(Modifier.padding(14.dp), content = content) }
}

@Composable
fun BrowserScreen() {
    var address by remember { mutableStateOf("https://www.google.com") }
    var current by remember { mutableStateOf("https://www.google.com") }
    Column(Modifier.fillMaxSize()) {
        PanelCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = address, onValueChange = { address = it },
                    modifier = Modifier.weight(1f), singleLine = true,
                    label = { Text("Alamat web / pencarian") }
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = {
                    current = if (address.startsWith("http://") || address.startsWith("https://"))
                        address else "https://www.google.com/search?q=" + address.replace(" ", "+")
                }) { Icon(Icons.Default.ArrowForward, "Buka") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { current = "https://www.google.com" }) { Text("Google") }
                TextButton(onClick = { current = "https://www.youtube.com" }) { Text("YouTube") }
                TextButton(onClick = { current = "https://www.wikipedia.org" }) { Text("Wikipedia") }
            }
        }
        Spacer(Modifier.height(12.dp))
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx -> WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadsImagesAutomatically = true
                webViewClient = WebViewClient()
                loadUrl(current)
            }},
            update = { if (it.url != current) it.loadUrl(current) }
        )
    }
}

@Composable
fun SshScreen() {
    var config by remember { mutableStateOf("") }
    val names = listOf("Use Payload", "SSL", "Enhanced", "SlowDNS", "Enable DNS", "UDP Custom", "Psiphon", "V2Ray")
    val states = remember { names.associateWith { mutableStateOf(false) } }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("SSH TUNNEL", color = Violet)
        PanelCard {
            OutlinedTextField(
                value = config, onValueChange = { config = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("ip:port@user:pass") },
                placeholder = { Text("host:443@username:password") }
            )
            Text("Format: host:port@username:password", color = Color.LightGray, fontSize = 11.sp)
        }
        PanelCard {
            names.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    row.forEach { name ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Switch(checked = states.getValue(name).value,
                                onCheckedChange = { states.getValue(name).value = it })
                            Text(name, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        Text("Tunnel engine belum dikonfigurasi. Toggle menyimpan pilihan mode, bukan membuat koneksi.", color = Color(0xFFFFC76A), fontSize = 12.sp)
    }
}

data class Server(val country: String, val host: String, val protocol: String, val ping: String, val status: String)

@Composable
fun VpnScreen() {
    var query by remember { mutableStateOf("") }
    val servers = remember {
        listOf(
            Server("🇸🇬 Singapore", "sg.example.net", "TCP", "—", "Demo"),
            Server("🇯🇵 Japan", "jp.example.net", "UDP", "—", "Demo"),
            Server("🇩🇪 Germany", "de.example.net", "TCP", "—", "Demo"),
            Server("🇺🇸 United States", "us.example.net", "TCP", "—", "Demo")
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("SERVER DISCOVERY", color = Violet)
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(),
            label = { Text("Cari negara / host") }, singleLine = true)
        Text("4 server contoh • Belum diverifikasi", color = Color.LightGray, fontSize = 12.sp)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(servers.filter { it.country.contains(query, true) || it.host.contains(query, true) }) { server ->
                PanelCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(server.country, color = Silver)
                            Text(server.host, color = Color.LightGray, fontSize = 12.sp)
                            Text("${server.protocol}  •  Ping ${server.ping}  •  ${server.status}",
                                color = Violet, fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = {}) { Text("PILIH") }
                    }
                }
            }
        }
        Text("Tambahkan endpoint JSON/CSV milik Anda untuk memuat server nyata. Server contoh tidak dapat dikoneksikan.", color = Color(0xFFFFC76A), fontSize = 12.sp)
    }
}

@Composable
fun LogScreen() {
    var logs by remember { mutableStateOf(listOf("Kunto Custom Studio siap.", "Browser menggunakan koneksi perangkat.", "Tunnel engine: belum dipasang.")) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("LIVE CONSOLE", color = Violet, modifier = Modifier.weight(1f))
            TextButton(onClick = { logs = emptyList() }) { Text("CLEAR") }
            TextButton(onClick = {
                val clipboard = android.content.ClipData.newPlainText("Kunto logs", logs.joinToString("\n"))
            }) { Text("COPY") }
        }
        PanelCard {
            LazyColumn(Modifier.fillMaxWidth().heightIn(min = 220.dp, max = 520.dp)) {
                items(logs) { Text("> $it", color = Color(0xFFB8F5D0), fontSize = 12.sp) }
            }
        }
    }
}
