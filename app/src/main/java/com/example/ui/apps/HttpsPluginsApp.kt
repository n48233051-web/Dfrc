package com.example.ui.apps

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Http
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DesktopSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.net.ssl.HttpsURLConnection

private data class HttpsInspectionResult(
    val finalUrl: String,
    val statusCode: Int,
    val statusMessage: String,
    val latencyMs: Long,
    val protocol: String,
    val cipherSuite: String,
    val certSubject: String,
    val certIssuer: String,
    val certExpiry: String,
    val headers: List<Pair<String, String>>,
    val securityScore: Int,
    val missingSecurityHeaders: List<String>,
    val bodySnippet: String,
    val error: String? = null
)

private data class ConnectionSnapshot(
    val isOnline: Boolean,
    val transport: String,
    val downstreamKbps: Int,
    val upstreamKbps: Int,
    val isVpn: Boolean,
    val isMetered: Boolean,
    val isValidated: Boolean
)

private data class DnsLookupResult(
    val host: String,
    val addresses: List<String>,
    val latencyMs: Long,
    val pingMs: Long?,
    val error: String? = null
)

@Composable
fun HttpsPluginsApp(
    settings: DesktopSettings,
    onUpdateSettings: (DesktopSettings) -> Unit,
    onOpenWebUrl: (title: String, url: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableIntStateOf(0) }
    var targetUrl by remember { mutableStateOf("https://developer.mozilla.org") }
    var requestMethod by remember { mutableStateOf("HEAD") }
    var inspecting by remember { mutableStateOf(false) }
    var inspectionResult by remember { mutableStateOf<HttpsInspectionResult?>(null) }

    var dnsHost by remember { mutableStateOf("cloudflare.com") }
    var dnsLoading by remember { mutableStateOf(false) }
    var dnsResult by remember { mutableStateOf<DnsLookupResult?>(null) }
    var connSnapshot by remember { mutableStateOf(readConnectionSnapshot(context)) }

    LaunchedEffect(activeTab) {
        if (activeTab == 1) connSnapshot = readConnectionSnapshot(context)
    }

    fun runInspection() {
        val raw = targetUrl.trim()
        val normalized = when {
            raw.startsWith("http://") && settings.httpsForceUpgrade -> "https://" + raw.removePrefix("http://")
            raw.startsWith("http://") || raw.startsWith("https://") -> raw
            else -> "https://$raw"
        }
        targetUrl = normalized
        inspecting = true
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                executeHttpsInspection(
                    urlStr = normalized,
                    method = requestMethod,
                    inspectTls = settings.httpsTlsInspector,
                    auditHeaders = settings.httpsHeaderAudit,
                    prettyJson = settings.httpsJsonPretty
                )
            }
            inspectionResult = res
            inspecting = false
        }
    }

    fun runDnsAndPing() {
        val cleanHost = dnsHost.trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore("/")
        if (cleanHost.isBlank()) return
        dnsHost = cleanHost
        dnsLoading = true
        connSnapshot = readConnectionSnapshot(context)
        scope.launch {
            val res = withContext(Dispatchers.IO) { executeDnsLookup(cleanHost) }
            dnsResult = res
            dnsLoading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060C14))
    ) {
        // Authorized defensive lab header
        Surface(
            color = Color(0xFF0A1B22),
            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Security, null, tint = Color(0xFF34D399), modifier = Modifier.size(16.dp))
                Text(
                    "HTTPS Plugins & Connection Lab • Authorized TLS, Header, DNS & Diagnostics",
                    color = Color(0xFFA7F3D0),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (connSnapshot.isOnline) "${connSnapshot.transport} LIVE" else "OFFLINE",
                    color = if (connSnapshot.isOnline) Color(0xFF34D399) else Color(0xFFFB7185),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        TabRow(
            selectedTabIndex = activeTab,
            containerColor = Color(0xFF0A1220),
            contentColor = Color(0xFF34D399)
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("HTTPS Inspector", fontSize = 11.sp) },
                icon = { Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(16.dp)) }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Connection & DNS", fontSize = 11.sp) },
                icon = { Icon(Icons.Rounded.NetworkCheck, null, modifier = Modifier.size(16.dp)) }
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text("HTTPS Plugins", fontSize = 11.sp) },
                icon = { Icon(Icons.Rounded.Extension, null, modifier = Modifier.size(16.dp)) }
            )
        }

        when (activeTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = targetUrl,
                                onValueChange = { targetUrl = it },
                                label = { Text("HTTPS Endpoint URL", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("https_url_input")
                            )
                            OutlinedButton(
                                onClick = { requestMethod = if (requestMethod == "HEAD") "GET" else "HEAD" },
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text(requestMethod, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            Button(
                                onClick = { runInspection() },
                                enabled = !inspecting,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                modifier = Modifier.height(52.dp).testTag("https_inspect_button")
                            ) {
                                if (inspecting) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                                else {
                                    Icon(Icons.Rounded.Http, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Inspect", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // Preset chips
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                "MDN" to "https://developer.mozilla.org",
                                "GitHub API" to "https://api.github.com",
                                "Cloudflare" to "https://1.1.1.1/cdn-cgi/trace",
                                "HTTPBin" to "https://httpbin.org/headers"
                            ).forEach { (label, preset) ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF112031),
                                    border = BorderStroke(1.dp, Color(0xFF213C57)),
                                    modifier = Modifier.clickable {
                                        targetUrl = preset
                                        requestMethod = if (preset.contains("api.") || preset.contains("httpbin")) "GET" else "HEAD"
                                        runInspection()
                                    }
                                ) {
                                    Text(label, color = Color(0xFF7DD3FC), fontSize = 10.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }

                    val result = inspectionResult
                    if (result != null) {
                        if (result.error != null) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF2E1219),
                                    border = BorderStroke(1.dp, Color(0xFFEF4444).copy(0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.Warning, null, tint = Color(0xFFFB7185))
                                        Text("Request failed: ${result.error}", color = Color(0xFFFECDD3), fontSize = 11.sp)
                                    }
                                }
                            }
                        } else {
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    MetricPill("STATUS", "${result.statusCode} ${result.statusMessage}", if (result.statusCode in 200..399) Color(0xFF34D399) else Color(0xFFFBBF24), Modifier.weight(1f))
                                    MetricPill("LATENCY", "${result.latencyMs} ms", Color(0xFF38BDF8), Modifier.weight(1f))
                                    MetricPill("HEADER SCORE", "${result.securityScore}/100", if (result.securityScore >= 70) Color(0xFF34D399) else Color(0xFFF59E0B), Modifier.weight(1f))
                                }
                            }
                            if (settings.httpsTlsInspector) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF0D1726),
                                        border = BorderStroke(1.dp, Color(0xFF1F3652)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("TLS / Certificate Details", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            InfoLine("Protocol", result.protocol)
                                            InfoLine("Cipher Suite", result.cipherSuite)
                                            InfoLine("Subject", result.certSubject)
                                            InfoLine("Issuer", result.certIssuer)
                                            InfoLine("Valid Until", result.certExpiry)
                                        }
                                    }
                                }
                            }
                            if (settings.httpsHeaderAudit && result.missingSecurityHeaders.isNotEmpty()) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF201A0C),
                                        border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Missing Hardening Headers", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            Text(result.missingSecurityHeaders.joinToString(" • "), color = Color(0xFFFDE68A), fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF0D1726),
                                    border = BorderStroke(1.dp, Color(0xFF1F3652)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("Response Headers (${result.headers.size})", color = Color(0xFF7DD3FC), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        result.headers.take(20).forEach { (k, v) ->
                                            Text("$k: $v", color = Color(0xFFCBD5E1), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }
                            }
                            if (result.bodySnippet.isNotBlank()) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF0A101B),
                                        border = BorderStroke(1.dp, Color(0xFF1E2E44)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Body Preview (GET)", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            Text(result.bodySnippet, color = Color(0xFFE2E8F0), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF0D1726),
                                border = BorderStroke(1.dp, Color(0xFF1E2E44)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Enter any authorized HTTPS endpoint above and tap Inspect to read live TLS cipher suite, X.509 certificate dates, HTTP headers, security header score, and response body.",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Live Network Telemetry", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            OutlinedButton(onClick = { connSnapshot = readConnectionSnapshot(context) }) {
                                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Refresh", fontSize = 11.sp)
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            MetricPill("TRANSPORT", connSnapshot.transport, if (connSnapshot.isOnline) Color(0xFF34D399) else Color(0xFFFB7185), Modifier.weight(1f))
                            MetricPill("DOWNSTREAM", "${connSnapshot.downstreamKbps / 1000} Mbps", Color(0xFF38BDF8), Modifier.weight(1f))
                            MetricPill("UPSTREAM", "${connSnapshot.upstreamKbps / 1000} Mbps", Color(0xFFA78BFA), Modifier.weight(1f))
                            MetricPill("VALIDATED", if (connSnapshot.isValidated) "YES" else "NO", if (connSnapshot.isValidated) Color(0xFF22C55E) else Color(0xFFF59E0B), Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = dnsHost,
                                onValueChange = { dnsHost = it },
                                label = { Text("DNS Hostname", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { runDnsAndPing() },
                                enabled = !dnsLoading,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                                modifier = Modifier.height(52.dp)
                            ) {
                                if (dnsLoading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                                else {
                                    Icon(Icons.Rounded.Dns, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Resolve & Ping", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    val dns = dnsResult
                    if (dns != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF0D1726),
                                border = BorderStroke(1.dp, Color(0xFF1F3652)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("DNS & HTTPS Ping — ${dns.host}", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    if (dns.error != null) {
                                        Text("Lookup error: ${dns.error}", color = Color(0xFFFB7185), fontSize = 11.sp)
                                    } else {
                                        InfoLine("DNS Time", "${dns.latencyMs} ms")
                                        InfoLine("HTTPS HEAD Ping", dns.pingMs?.let { "$it ms" } ?: "Timed out")
                                        InfoLine("Records (${dns.addresses.size})", dns.addresses.joinToString(", "))
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF0D1726),
                            border = BorderStroke(1.dp, Color(0xFF1F3652)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Speed, null, tint = Color(0xFFF5B942), modifier = Modifier.size(16.dp))
                                    Text("Flags", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                InfoLine("VPN Tunnel", if (connSnapshot.isVpn) "Active" else "Not Detected")
                                InfoLine("Metered Network", if (connSnapshot.isMetered) "Yes (Data Saver advised)" else "No (Unmetered)")
                            }
                        }
                    }
                }
            }

            2 -> {
                val quickLinks = listOf(
                    "SSL Labs Server Test" to "https://www.ssllabs.com/ssltest/",
                    "SecurityHeaders" to "https://securityheaders.com",
                    "OWASP Cheat Sheets" to "https://cheatsheetseries.owasp.org",
                    "CyberChef Encoder" to "https://gchq.github.io/CyberChef"
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        PluginToggleRow("Force HTTPS Upgrade", "Automatically rewrite http:// checks to https://", settings.httpsForceUpgrade) {
                            onUpdateSettings(settings.copy(httpsForceUpgrade = it))
                        }
                    }
                    item {
                        PluginToggleRow("Security Header Audit", "Score HSTS, CSP, X-Frame-Options, Referrer-Policy & XCTO", settings.httpsHeaderAudit) {
                            onUpdateSettings(settings.copy(httpsHeaderAudit = it))
                        }
                    }
                    item {
                        PluginToggleRow("TLS Cipher & Cert Inspector", "Extract protocol, cipher suite, issuer & expiry date", settings.httpsTlsInspector) {
                            onUpdateSettings(settings.copy(httpsTlsInspector = it))
                        }
                    }
                    item {
                        PluginToggleRow("JSON Pretty Preview", "Auto-indent JSON payloads inside inspector results", settings.httpsJsonPretty) {
                            onUpdateSettings(settings.copy(httpsJsonPretty = it))
                        }
                    }
                    item {
                        PluginToggleRow("Live Latency Monitor", "Measure TCP/TLS + HTTP response timing in milliseconds", settings.httpsLatencyMonitor) {
                            onUpdateSettings(settings.copy(httpsLatencyMonitor = it))
                        }
                    }
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text("Authorized Security & Web References", color = Color(0xFF7DD3FC), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    items(quickLinks) { (label, url) ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF0D1726),
                            border = BorderStroke(1.dp, Color(0xFF1F3652)),
                            modifier = Modifier.fillMaxWidth().clickable { onOpenWebUrl(label, url) }
                        ) {
                            Row(
                                Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(label, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text(url, color = Color(0xFF64748B), fontSize = 10.sp)
                                }
                                Icon(Icons.Rounded.OpenInBrowser, "Open", tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.42f)),
        modifier = modifier
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label, color = color.copy(alpha = 0.85f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, color = Color(0xFF64748B), fontSize = 10.sp, modifier = Modifier.width(110.dp))
        Text(value, color = Color(0xFFE2E8F0), fontSize = 10.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun PluginToggleRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0D1726),
        border = BorderStroke(1.dp, if (checked) Color(0xFF10B981).copy(0.4f) else Color(0xFF1F3652)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.CheckCircle, null, tint = if (checked) Color(0xFF34D399) else Color(0xFF475569), modifier = Modifier.size(18.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Text(desc, color = Color(0xFF94A3B8), fontSize = 10.sp)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}

private fun readConnectionSnapshot(context: Context): ConnectionSnapshot {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return ConnectionSnapshot(false, "None", 0, 0, false, false, false)
    val network = cm.activeNetwork ?: return ConnectionSnapshot(false, "Offline", 0, 0, false, false, false)
    val caps = cm.getNetworkCapabilities(network) ?: return ConnectionSnapshot(false, "Offline", 0, 0, false, false, false)
    val transport = when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "Bluetooth"
        else -> "Network"
    }
    return ConnectionSnapshot(
        isOnline = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET),
        transport = transport,
        downstreamKbps = caps.linkDownstreamBandwidthKbps.coerceAtLeast(0),
        upstreamKbps = caps.linkUpstreamBandwidthKbps.coerceAtLeast(0),
        isVpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN),
        isMetered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED),
        isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    )
}

private fun executeDnsLookup(host: String): DnsLookupResult {
    return try {
        val t0 = System.nanoTime()
        val addrs = InetAddress.getAllByName(host).mapNotNull { it.hostAddress }.distinct()
        val dnsMs = ((System.nanoTime() - t0) / 1_000_000L).coerceAtLeast(1L)
        val pingMs = runCatching {
            val p0 = System.nanoTime()
            val conn = (URL("https://$host").openConnection() as HttpsURLConnection).apply {
                requestMethod = "HEAD"
                connectTimeout = 4500
                readTimeout = 4500
                instanceFollowRedirects = true
            }
            conn.responseCode
            conn.disconnect()
            ((System.nanoTime() - p0) / 1_000_000L).coerceAtLeast(1L)
        }.getOrNull()
        DnsLookupResult(host, addrs, dnsMs, pingMs)
    } catch (e: Exception) {
        DnsLookupResult(host, emptyList(), 0L, null, e.message ?: "Lookup failed")
    }
}

private fun executeHttpsInspection(
    urlStr: String,
    method: String,
    inspectTls: Boolean,
    auditHeaders: Boolean,
    prettyJson: Boolean
): HttpsInspectionResult {
    return try {
        val t0 = System.nanoTime()
        val url = URL(urlStr)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 7000
            readTimeout = 7000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "NVOC-Xtro-HTTPS-Lab/1.0")
        }
        val code = conn.responseCode
        val msg = conn.responseMessage ?: ""
        val latencyMs = ((System.nanoTime() - t0) / 1_000_000L).coerceAtLeast(1L)

        var protocol = "Plain HTTP (No TLS)"
        var cipher = "None"
        var subject = "N/A"
        var issuer = "N/A"
        var expiry = "N/A"
        if (inspectTls && conn is HttpsURLConnection) {
            protocol = "HTTPS / TLS"
            runCatching { cipher = conn.cipherSuite ?: "Unknown" }
            runCatching {
                val cert = conn.serverCertificates.firstOrNull() as? X509Certificate
                if (cert != null) {
                    subject = cert.subjectX500Principal.name
                    issuer = cert.issuerX500Principal.name
                    expiry = SimpleDateFormat("yyyy-MM-dd HH:mm 'UTC'", Locale.US).format(Date(cert.notAfter.time))
                }
            }
        }

        val headersList = mutableListOf<Pair<String, String>>()
        val headerNamesLower = mutableSetOf<String>()
        conn.headerFields.forEach { (k, vals) ->
            if (!k.isNullOrBlank() && vals.isNotEmpty()) {
                val joined = vals.joinToString("; ")
                headersList += k to joined
                headerNamesLower += k.lowercase(Locale.US)
            }
        }

        val expectedHeaders = listOf(
            "strict-transport-security",
            "content-security-policy",
            "x-content-type-options",
            "x-frame-options",
            "referrer-policy"
        )
        val missing = if (auditHeaders) expectedHeaders.filterNot { it in headerNamesLower } else emptyList()
        val score = ((expectedHeaders.size - missing.size) * 100) / expectedHeaders.size

        var snippet = ""
        if (method == "GET") {
            val stream = if (code in 200..399) conn.inputStream else conn.errorStream
            if (stream != null) {
                val rawBody = stream.bufferedReader().use { it.readText() }.take(3000)
                snippet = if (prettyJson && (rawBody.trimStart().startsWith("{") || rawBody.trimStart().startsWith("["))) {
                    runCatching {
                        if (rawBody.trimStart().startsWith("{")) JSONObject(rawBody).toString(2)
                        else JSONArray(rawBody).toString(2)
                    }.getOrDefault(rawBody)
                } else {
                    rawBody
                }
            }
        }
        val finalUrl = conn.url.toString()
        conn.disconnect()
        HttpsInspectionResult(finalUrl, code, msg, latencyMs, protocol, cipher, subject, issuer, expiry, headersList, score, missing, snippet)
    } catch (e: Exception) {
        HttpsInspectionResult(urlStr, 0, "", 0L, "", "", "", "", "", emptyList(), 0, emptyList(), "", e.message ?: "Connection failed")
    }
}
