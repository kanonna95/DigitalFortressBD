package bd.digitalfortress.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF071426)
private val Panel = Color(0xFF10243D)
private val Blue = Color(0xFF39A7FF)
private val Violet = Color(0xFF9B7BFF)
private val Muted = Color(0xFF9CB0C8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val audit = DeviceSecurityAudit(this)
        val vault = SecureVault(this)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Blue,
                    secondary = Violet,
                    background = Navy,
                    surface = Panel
                )
            ) {
                FortressApp(audit, vault)
            }
        }
    }
}

@Composable
private fun FortressApp(audit: DeviceSecurityAudit, vault: SecureVault) {
    var screen by remember { mutableStateOf("Home") }
    var result by remember { mutableStateOf<DeviceAuditResult?>(null) }
    var note by remember { mutableStateOf("") }
    var vaultMessage by remember { mutableStateOf("Vault is locked until you save a note.") }
    var savedCipher by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { result = audit.runAudit() }

    Scaffold(
        containerColor = Navy,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0B1B30)) {
                listOf(
                    Triple("Home", Icons.Default.Shield, "Home"),
                    Triple("Audit", Icons.Default.Security, "Audit"),
                    Triple("Vault", Icons.Default.Lock, "Vault")
                ).forEach { (label, icon, route) ->
                    NavigationBarItem(
                        selected = screen == route,
                        onClick = { screen = route },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Header()
            when (screen) {
                "Home" -> {
                    SecurityHero(result)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MetricCard("Checks", "${result?.checks?.size ?: 0}", Modifier.weight(1f))
                        MetricCard("Alerts", "${result?.issues?.size ?: 0}", Modifier.weight(1f))
                    }
                    SectionTitle("Protection modules")
                    ModuleRow(Icons.Default.PhoneAndroid, "Device Security", "Screen lock and Android security patch")
                    ModuleRow(Icons.Default.Apps, "App Risk Review", "Planned module — not active in this build")
                    ModuleRow(Icons.Default.Link, "Phishing Protection", "Planned module — not active in this build")
                    ModuleRow(Icons.Default.AccountBalance, "Banking Safety", "Risk guidance; no banking credentials accessed")
                    Text(
                        "This first build performs a limited local device audit. It is not an antivirus and cannot inspect other apps' private data.",
                        color = Muted, fontSize = 12.sp
                    )
                }
                "Audit" -> {
                    SectionTitle("Device security audit")
                    Button(
                        onClick = { result = audit.runAudit() },
                        modifier = Modifier.fillMaxWidth()
                    ) { Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text("Run audit again") }
                    result?.checks?.forEach { item ->
                        AuditRow(item.title, item.detail, item.passed)
                    }
                    if (result?.checks.isNullOrEmpty()) {
                        Text("Preparing device audit…", color = Muted)
                    }
                    Text(
                        "Audit results are informational signals only. A passing check does not prove that a device is malware-free.",
                        color = Muted, fontSize = 12.sp
                    )
                }
                "Vault" -> {
                    SectionTitle("Private Vault")
                    Text("A local encrypted note demo using an Android Keystore AES-GCM key. The key is non-exportable where supported.", color = Muted)
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Private note") },
                        minLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Blue,
                            unfocusedBorderColor = Muted
                        )
                    )
                    Button(
                        onClick = {
                            vaultMessage = try {
                                vault.save(note)
                                savedCipher = true
                                "Encrypted note saved locally."
                            } catch (e: Exception) {
                                "Could not save securely: ${e.message ?: "unknown error"}"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = note.isNotBlank()
                    ) { Icon(Icons.Default.Lock, null); Spacer(Modifier.width(8.dp)); Text("Encrypt & save") }
                    OutlinedButton(
                        onClick = {
                            vaultMessage = try {
                                val clear = vault.read()
                                note = clear ?: ""
                                if (clear == null) "No encrypted note found." else "Encrypted note decrypted locally."
                            } catch (e: Exception) {
                                "Could not decrypt: ${e.message ?: "unknown error"}"
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = savedCipher
                    ) { Text("Unlock saved note") }
                    Text(vaultMessage, color = Blue, fontSize = 13.sp)
                    Text("Prototype limitation: this screen is a foundation demo, not a complete password manager. Do not store banking PINs, OTPs, or account passwords here.", color = Muted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("DIGITAL FORTRESS BD  •  V1.0.0 FOUNDATION", color = Color(0xFF627B98), fontSize = 10.sp)
        }
    }
}

@Composable
private fun Header() {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(
            Modifier.size(44.dp).background(
                Brush.linearGradient(listOf(Blue, Violet)),
                RoundedCornerShape(14.dp)
            ),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.Shield, null, tint = Color.White, modifier = Modifier.size(26.dp)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("DIGITAL FORTRESS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("BD  •  PERSONAL SECURITY", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp)
        }
        Icon(Icons.Default.VerifiedUser, contentDescription = "Security", tint = Blue)
    }
}

@Composable
private fun SecurityHero(result: DeviceAuditResult?) {
    val score = result?.score ?: 0
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("DEVICE SECURITY STATUS", color = Muted, fontSize = 11.sp, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.size(142.dp).background(
                    Brush.linearGradient(listOf(Color(0xFF123D68), Color(0xFF292454))),
                    RoundedCornerShape(100.dp)
                ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Shield, null, tint = Blue, modifier = Modifier.size(30.dp))
                    Text("$score", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                    Text(" / 100", color = Muted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                when {
                    result == null -> "Checking device…"
                    result.issues.isEmpty() -> "No issues found in basic checks"
                    else -> "${result.issues.size} item(s) need attention"
                },
                color = if (result?.issues.isNullOrEmpty()) Color(0xFF6DE0B0) else Color(0xFFFFC36B),
                fontWeight = FontWeight.SemiBold
            )
            Text("Basic local audit • not a malware-free guarantee", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Muted, fontSize = 12.sp)
            Text(value, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun ModuleRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Blue, modifier = Modifier.size(25.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun AuditRow(title: String, detail: String, passed: Boolean) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (passed) Icons.Default.CheckCircle else Icons.Default.Warning,
                null,
                tint = if (passed) Color(0xFF65D9A5) else Color(0xFFFFB75E)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(detail, color = Muted, fontSize = 12.sp)
            }
        }
    }
}
