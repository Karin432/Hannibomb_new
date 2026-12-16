package dev.hannibomb.app.ui.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.hannibomb.app.R
import dev.hannibomb.app.data.RootShell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private data class DnsChoice(val id: String, val title: String, val host: String)

private val dnsChoices = listOf(
    DnsChoice("system", "System default", ""),
    DnsChoice("cloudflare", "Cloudflare", "one.one.one.one"),
    DnsChoice("google", "Google", "dns.google"),
    DnsChoice("quad9", "Quad9", "dns.quad9.net"),
)

/**
 * Root-only visual and network controls. The controls are deliberately small,
 * reversible, and capability-checked instead of applying device-wide presets blindly.
 */
@Composable
fun ToolsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) { context.getSharedPreferences("hannibomb_toolkit", 0) }

    var rootAvailable by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    var colorStrength by rememberSaveable { mutableFloatStateOf(1.0f) }

    var tcpAlgorithms by remember { mutableStateOf(emptyList<String>()) }
    var currentTcp by remember { mutableStateOf("-") }
    var selectedTcp by rememberSaveable { mutableStateOf("") }
    var showTcpMenu by remember { mutableStateOf(false) }

    var currentDns by remember { mutableStateOf("-") }
    var selectedDns by rememberSaveable { mutableStateOf("system") }
    var pingResult by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val snapshot = withContext(Dispatchers.IO) {
            val hasRoot = runCatching { RootShell.hasRoot() }.getOrDefault(false)
            if (!hasRoot) return@withContext Triple(false, emptyList<String>(), "-")
            val available = RootShell.run("cat /proc/sys/net/ipv4/tcp_available_congestion_control 2>/dev/null")
                .trim().split(Regex("\\s+")).filter { it.matches(Regex("[A-Za-z0-9_]{1,32}")) }.distinct()
            val active = RootShell.run("cat /proc/sys/net/ipv4/tcp_congestion_control 2>/dev/null").trim().ifBlank { "-" }
            Triple(true, available, active)
        }
        rootAvailable = snapshot.first
        tcpAlgorithms = snapshot.second
        currentTcp = snapshot.third
        if (selectedTcp.isBlank()) selectedTcp = snapshot.third
        if (snapshot.first) {
            val dns = withContext(Dispatchers.IO) {
                val mode = RootShell.run("settings get global private_dns_mode 2>/dev/null").trim()
                val host = RootShell.run("settings get global private_dns_specifier 2>/dev/null").trim()
                mode to host
            }
            currentDns = if (dns.first == "hostname" && dns.second.isNotBlank() && dns.second != "null") {
                dns.second
            } else {
                "system default"
            }
            selectedDns = if (dns.first == "hostname") {
                dnsChoices.firstOrNull { it.host == dns.second && it.host.isNotEmpty() }?.id ?: "system"
            } else {
                "system"
            }
        }
        loading = false
    }

    fun launchRootTask(task: suspend () -> String) {
        if (busy) return
        scope.launch {
            busy = true
            message = ""
            try {
                message = task()
            } catch (error: Throwable) {
                message = error.message ?: "Operation failed"
            } finally {
                busy = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 124.dp),
    ) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.tools_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.tools_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (loading) {
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.tools_loading), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else if (!rootAvailable) {
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.tools_root_required), color = MaterialTheme.colorScheme.error)
                }
            }
        }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.tools_color_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.tools_color_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = stringResource(R.string.tools_color_strength, colorStrength),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Slider(
                        value = colorStrength,
                        onValueChange = { colorStrength = it },
                        valueRange = 1.0f..2.0f,
                        steps = 9,
                        enabled = rootAvailable && !loading && !busy,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                launchRootTask {
                                    val wire = String.format(Locale.US, "%.1f", colorStrength)
                                    val rc = withContext(Dispatchers.IO) {
                                        RootShell.exec("service call SurfaceFlinger 1022 f $wire >/dev/null 2>&1")
                                    }
                                    if (rc == 0) "SurfaceFlinger request sent: $wire. Effect depends on ROM support." else "SurfaceFlinger request failed (exit $rc)."
                                }
                            },
                            enabled = rootAvailable && !loading && !busy,
                        ) { Text(stringResource(R.string.tools_apply)) }
                        OutlinedButton(
                            onClick = {
                                colorStrength = 1.0f
                                launchRootTask {
                                    val rc = withContext(Dispatchers.IO) {
                                        RootShell.exec("service call SurfaceFlinger 1022 f 1.0 >/dev/null 2>&1")
                                    }
                                    if (rc == 0) context.getString(R.string.tools_color_reset_done) else "Could not reset color enhancement (exit $rc)."
                                }
                            },
                            enabled = rootAvailable && !loading && !busy,
                        ) { Text(stringResource(R.string.tools_reset)) }
                    }
                    Text(stringResource(R.string.tools_color_notice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.tools_network_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.tools_network_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Text(stringResource(R.string.tools_tcp_label), fontWeight = FontWeight.SemiBold)
                    Text(stringResource(R.string.tools_tcp_current, currentTcp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    androidx.compose.foundation.layout.Box {
                        OutlinedButton(onClick = { showTcpMenu = true }, enabled = rootAvailable && tcpAlgorithms.isNotEmpty() && !busy) {
                            Text(selectedTcp.ifBlank { currentTcp })
                        }
                        DropdownMenu(expanded = showTcpMenu, onDismissRequest = { showTcpMenu = false }) {
                            tcpAlgorithms.forEach { algorithm ->
                                DropdownMenuItem(
                                    text = { Text(algorithm) },
                                    onClick = {
                                        selectedTcp = algorithm
                                        showTcpMenu = false
                                    },
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                launchRootTask {
                                    val algorithm = selectedTcp
                                    if (algorithm !in tcpAlgorithms) return@launchRootTask "The selected TCP algorithm is not reported by this kernel."
                                    val result = withContext(Dispatchers.IO) {
                                        val current = RootShell.run("cat /proc/sys/net/ipv4/tcp_congestion_control 2>/dev/null").trim()
                                        if (current.isBlank()) return@withContext "Could not read the current TCP algorithm."
                                        if (!prefs.contains("tcp_original")) prefs.edit().putString("tcp_original", current).apply()
                                        val rc = RootShell.exec("echo '$algorithm' > /proc/sys/net/ipv4/tcp_congestion_control")
                                        if (rc == 0) "TCP congestion control changed to $algorithm (runtime only)." else "Kernel rejected $algorithm (exit $rc)."
                                    }
                                    currentTcp = withContext(Dispatchers.IO) { RootShell.run("cat /proc/sys/net/ipv4/tcp_congestion_control 2>/dev/null").trim().ifBlank { currentTcp } }
                                    result
                                }
                            },
                            enabled = rootAvailable && selectedTcp in tcpAlgorithms && !loading && !busy,
                        ) { Text(stringResource(R.string.tools_apply)) }
                        TextButton(
                            onClick = {
                                launchRootTask {
                                    val original = prefs.getString("tcp_original", null)
                                        ?: return@launchRootTask "No original TCP value has been saved yet."
                                    if (original !in tcpAlgorithms) return@launchRootTask "Original TCP algorithm $original is no longer available."
                                    val rc = withContext(Dispatchers.IO) { RootShell.exec("echo '$original' > /proc/sys/net/ipv4/tcp_congestion_control") }
                                    if (rc == 0) {
                                        prefs.edit().remove("tcp_original").apply()
                                        currentTcp = original
                                        selectedTcp = original
                                        "Restored original TCP algorithm: $original."
                                    } else "Could not restore TCP algorithm (exit $rc)."
                                }
                            },
                            enabled = rootAvailable && prefs.contains("tcp_original") && !loading && !busy,
                        ) { Text(stringResource(R.string.tools_restore)) }
                    }
                    Text(stringResource(R.string.tools_tcp_notice), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.tools_dns_label), fontWeight = FontWeight.SemiBold)
                    val dnsRows = listOf(dnsChoices.take(2), dnsChoices.drop(2))
                    dnsRows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { choice ->
                                FilterChip(
                                    selected = selectedDns == choice.id,
                                    onClick = { selectedDns = choice.id },
                                    label = { Text(choice.title) },
                                    enabled = rootAvailable && !busy,
                                )
                            }
                        }
                    }
                    Text(stringResource(R.string.tools_dns_current, currentDns), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                launchRootTask {
                                    val choice = dnsChoices.first { it.id == selectedDns }
                                    val (rc, result) = withContext(Dispatchers.IO) {
                                        val mode = RootShell.run("settings get global private_dns_mode 2>/dev/null").trim().ifBlank { "null" }
                                        val host = RootShell.run("settings get global private_dns_specifier 2>/dev/null").trim().ifBlank { "null" }
                                        if (!prefs.getBoolean("dns_original_saved", false)) {
                                            prefs.edit().putString("dns_original_mode", mode).putString("dns_original_host", host).putBoolean("dns_original_saved", true).apply()
                                        }
                                        val command = if (choice.host.isEmpty()) {
                                            "settings put global private_dns_mode opportunistic && settings delete global private_dns_specifier"
                                        } else {
                                            "settings put global private_dns_specifier '${choice.host}' && settings put global private_dns_mode hostname"
                                        }
                                        val commandRc = RootShell.exec(command)
                                        commandRc to if (commandRc == 0) "Private DNS set to ${choice.title}." else "Private DNS update failed (exit $commandRc)."
                                    }
                                    if (rc == 0) currentDns = if (choice.host.isEmpty()) "system default" else choice.host
                                    result
                                }
                            },
                            enabled = rootAvailable && !loading && !busy,
                        ) { Text(stringResource(R.string.tools_apply)) }
                        TextButton(
                            onClick = {
                                launchRootTask {
                                    if (!prefs.getBoolean("dns_original_saved", false)) return@launchRootTask "No original Private DNS setting has been saved yet."
                                    val mode = prefs.getString("dns_original_mode", "null") ?: "null"
                                    val host = prefs.getString("dns_original_host", "null") ?: "null"
                                    val safeMode = mode in setOf("null", "", "off", "opportunistic", "hostname")
                                    val safeHost = host == "null" || host.isBlank() || host.matches(Regex("[A-Za-z0-9.-]{1,253}"))
                                    if (!safeMode || !safeHost) return@launchRootTask "Saved Private DNS backup failed validation; leaving settings unchanged."
                                    val hostCommand = if (host == "null" || host.isBlank()) "settings delete global private_dns_specifier" else "settings put global private_dns_specifier '$host'"
                                    val modeCommand = if (mode == "null" || mode.isBlank()) "settings delete global private_dns_mode" else "settings put global private_dns_mode '$mode'"
                                    val rc = withContext(Dispatchers.IO) { RootShell.exec("$hostCommand && $modeCommand") }
                                    if (rc == 0) {
                                        prefs.edit().remove("dns_original_saved").remove("dns_original_mode").remove("dns_original_host").apply()
                                        currentDns = if (mode == "hostname") host else "system default"
                                        selectedDns = if (mode == "hostname") {
                                            dnsChoices.firstOrNull { it.host == host && it.host.isNotEmpty() }?.id ?: "system"
                                        } else {
                                            "system"
                                        }
                                        "Restored the original Private DNS settings."
                                    } else "Private DNS restore failed (exit $rc)."
                                }
                            },
                            enabled = rootAvailable && prefs.getBoolean("dns_original_saved", false) && !loading && !busy,
                        ) { Text(stringResource(R.string.tools_restore)) }
                    }

                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                launchRootTask {
                                    val output = withContext(Dispatchers.IO) { RootShell.runWithStderr("ping -c 3 -W 2 1.1.1.1 2>&1") }
                                    pingResult = output.takeLast(900).ifBlank { "No ping output returned." }
                                    val average = Regex("(?:min/avg/max|rtt min/avg/max)[^=]*=\\s*[\\d.]+/([\\d.]+)/[\\d.]+")
                                        .find(output)?.groupValues?.getOrNull(1)
                                    if (average != null) "Connection test completed. Average latency: $average ms." else "Connection test completed; see output below."
                                }
                            },
                            enabled = rootAvailable && !loading && !busy,
                        ) { Text(stringResource(R.string.tools_ping_test)) }
                    }
                    if (pingResult.isNotBlank()) {
                        Text(pingResult, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        if (message.isNotBlank()) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Text(message, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        if (busy) {
            item { Text(stringResource(R.string.tools_working), color = MaterialTheme.colorScheme.primary) }
        }
    }
}

