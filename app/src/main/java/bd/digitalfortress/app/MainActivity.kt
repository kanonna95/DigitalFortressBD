
package bd.digitalfortress.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URI

private val Bg = Color(0xFF07111F)
private val Panel = Color(0xFF101E30)
private val Panel2 = Color(0xFF17283D)
private val Green = Color(0xFF31E0A1)
private val White = Color(0xFFF2F7FC)
private val Muted = Color(0xFF9AADC2)
private val Orange = Color(0xFFFFB85C)
private val Red = Color(0xFFFF6B75)
private val Blue = Color(0xFF73A9FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Green,
                    background = Bg,
                    surface = Panel,
                    onBackground = White,
                    onSurface = White
                )
            ) {
                FortressApp()
            }
        }
    }
}

private enum class AppTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    AUDIT("Audit", Icons.Default.Security),
    LINKS("Links", Icons.Default.Link),
    VAULT("Vault", Icons.Default.Lock),
    MORE("More", Icons.Default.Settings)
}

@Composable
fun FortressApp() {
    var selectedTab by remember { mutableStateOf(AppTab.HOME) }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(
                containerColor = Panel,
                contentColor = White
            ) {
                AppTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(tab.icon, contentDescription = tab.label)
                        },
                        label = {
                            Text(tab.label, fontSize = 10.sp)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Green,
                            selectedTextColor = Green,
                            indicatorColor = Color(0xFF1C3D3A),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            AppTab.HOME -> HomeScreen(
                Modifier.padding(padding),
                onNavigate = { selectedTab = it }
            )
            AppTab.AUDIT -> AuditScreen(Modifier.padding(padding))
            AppTab.LINKS -> LinkSafetyScreen(Modifier.padding(padding))
            AppTab.VAULT -> VaultScreen(Modifier.padding(padding))
            AppTab.MORE -> MoreScreen(Modifier.padding(padding))
        }
    }
}

@Composable
private fun PageTitle(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            title,
            color = White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(5.dp))
        Text(
            subtitle,
            color = Muted,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier = Modifier,
    onNavigate: (AppTab) -> Unit
) {
    val context = LocalContext.current
    var audit by remember(context) {
        mutableStateOf(DeviceSecurityAudit.run(context))
    }

    val passed =
        (if (audit.screenLockEnabled) 1 else 0) +
        (if (!audit.developerOptionsEnabled) 1 else 0)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Bg)
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
        contentPadding = PaddingValues(top = 22.dp, bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "DIGITAL FORTRESS",
                        color = Green,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Text(
                        "Your security center",
                        color = White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF153A36), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Shield,
                        contentDescription = "Security",
                        tint = Green,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            tint = Green
                        )
                        Spacer(Modifier.width(9.dp))
                        Text(
                            "DEVICE SECURITY CHECK",
                            color = Muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(Modifier.height(17.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(105.dp)
                                .background(Color(0xFF173B37), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    "$passed/2",
                                    color = Green,
                                    fontSize = 31.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "PASSED",
                                    color = Muted,
                                    fontSize = 9.sp
                                )
                            }
                        }

                        Spacer(Modifier.width(18.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (passed == 2) "Basic checks passed"
                                else "Review recommended",
                                color = White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "This result covers two device settings only. It is not a malware scan.",
                                color = Muted,
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            TextButton(
                                onClick = { onNavigate(AppTab.AUDIT) },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("View full audit", color = Green)
                                Icon(
                                    Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    tint = Green,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Panel2)

                    Spacer(Modifier.height(12.dp))

                    StatusLine(
                        "Screen lock",
                        if (audit.screenLockEnabled) "Enabled" else "Not detected",
                        audit.screenLockEnabled
                    )
                    Spacer(Modifier.height(8.dp))
                    StatusLine(
                        "Developer options",
                        if (audit.developerOptionsEnabled) "Enabled" else "Disabled",
                        !audit.developerOptionsEnabled
                    )
                }
            }
        }

        item {
            SectionLabel("SECURITY TOOLS", "Open a tool")
        }

        item {
            ToolCard(
                Icons.Default.Apps,
                "App Permission Review",
                "Review sensitive permissions requested by visible apps",
                Blue
            ) {
                onNavigate(AppTab.AUDIT)
            }
        }

        item {
            ToolCard(
                Icons.Default.Link,
                "Link Safety Check",
                "Check basic URL warning signs on this device",
                Orange
            ) {
                onNavigate(AppTab.LINKS)
            }
        }

        item {
            ToolCard(
                Icons.Default.Lock,
                "Encrypted Secure Vault",
                "Store a private note using Android Keystore encryption",
                Green
            ) {
                onNavigate(AppTab.VAULT)
            }
        }

        item {
            ToolCard(
                Icons.Default.PrivacyTip,
                "Privacy & Device Settings",
                "Open Android security and app settings",
                Color(0xFFB99AFF)
            ) {
                onNavigate(AppTab.MORE)
            }
        }

        item {
            Text(
                "Digital Fortress BD • Early security build",
                color = Muted,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun SectionLabel(title: String, subtitle: String) {
    Column {
        Text(
            title,
            color = White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun StatusLine(
    title: String,
    status: String,
    good: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (good) Icons.Default.CheckCircle else Icons.Default.Warning,
            contentDescription = null,
            tint = if (good) Green else Orange,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.width(9.dp))
        Text(title, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.weight(1f))
        Text(
            status,
            color = if (good) Green else Orange,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ToolCard(
    icon: ImageVector,
    title: String,
    description: String,
    tint: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(tint.copy(alpha = 0.13f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint)
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(description, color = Muted, fontSize = 11.sp)
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "Open",
                tint = Muted
            )
        }
    }
}

@Composable
private fun AuditScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var audit by remember(context) {
        mutableStateOf(DeviceSecurityAudit.run(context))
    }
    var apps by remember { mutableStateOf(emptyList<ScannedApp>()) }
    var scanning by remember { mutableStateOf(false) }
    var scanMessage by remember { mutableStateOf("") }
    var hasScanned by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Bg)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            PageTitle(
                "Security Audit",
                "Review real device information and visible app permissions"
            )
        }

        item {
            SectionLabel("DEVICE INFORMATION", "Read directly from Android")
        }

        item {
            AuditRow("Android version", "Android ${audit.androidVersion} • SDK ${audit.sdkVersion}", true)
            AuditRow("Security patch", audit.securityPatch, audit.securityPatch != "Unavailable")
            AuditRow(
                "Screen lock",
                if (audit.screenLockEnabled) "Secure lock detected" else "No secure lock detected",
                audit.screenLockEnabled
            )
            AuditRow(
                "Developer options",
                if (audit.developerOptionsEnabled) "Enabled" else "Disabled",
                !audit.developerOptionsEnabled
            )

            OutlinedButton(
                onClick = { audit = DeviceSecurityAudit.run(context) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Green)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Refresh device audit")
            }
        }

        item {
            Spacer(Modifier.height(5.dp))
            SectionLabel("APP PERMISSION REVIEW", "Review visible launcher apps")
            Text(
                "This reads permission declarations. A requested permission does not prove that access is currently granted or that an app is malicious.",
                color = Muted,
                fontSize = 11.sp
            )
        }

        item {
            Button(
                onClick = {
                    scope.launch {
                        scanning = true
                        scanMessage = "Reviewing visible apps..."
                        try {
                            apps = withContext(Dispatchers.IO) {
                                AppSecurityScanner.scan(context)
                            }
                            hasScanned = true
                            scanMessage = "Review finished: ${apps.size} visible apps."
                        } catch (_: Exception) {
                            scanMessage = "The app review could not be completed. Try again."
                        }
                        scanning = false
                    }
                },
                enabled = !scanning,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Green,
                    contentColor = Bg
                )
            ) {
                if (scanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Bg,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(9.dp))
                } else {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                }
                Text(if (scanning) "Reviewing..." else "Review visible apps")
            }
        }

        if (scanMessage.isNotBlank()) {
            item {
                Text(scanMessage, color = Green, fontSize = 12.sp)
            }
        }

        if (hasScanned) {
            if (apps.isEmpty()) {
                item {
                    InfoCard("No visible launcher apps were returned by Android.")
                }
            }

            items(apps, key = { it.packageName }) { app ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Column(Modifier.padding(15.dp)) {
                        Text(
                            app.name,
                            color = White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            app.packageName,
                            color = Muted,
                            fontSize = 10.sp
                        )
                        Spacer(Modifier.height(9.dp))

                        if (app.sensitivePermissions.isEmpty()) {
                            Text(
                                "No listed sensitive permissions found in the requested permission list.",
                                color = Green,
                                fontSize = 11.sp
                            )
                        } else {
                            Text(
                                "Sensitive permissions requested:",
                                color = Orange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            app.sensitivePermissions.forEach { permission ->
                                Text("• $permission", color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            InfoCard(
                "Limitations: Android package visibility may hide some apps. This is a permission review, not malware detection or a replacement for Google Play Protect."
            )
        }
    }
}

@Composable
private fun AuditRow(
    title: String,
    value: String,
    good: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (good) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = null,
                tint = if (good) Green else Orange
            )
            Spacer(Modifier.width(11.dp))
            Column {
                Text(title, color = White, fontWeight = FontWeight.SemiBold)
                Text(value, color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun LinkSafetyScreen(modifier: Modifier = Modifier) {
    var url by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<LinkCheckResult?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Bg)
            .padding(18.dp)
    ) {
        PageTitle(
            "Link Safety",
            "Basic offline checks for suspicious URL patterns"
        )

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(17.dp)) {
                Text(
                    "Enter a website address",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = url,
                    onValueChange = {
                        url = it
                        result = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("https://example.com") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                        focusedBorderColor = Green,
                        unfocusedBorderColor = Muted,
                        focusedLabelColor = Green,
                        cursorColor = Green
                    )
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = { result = checkUrlLocally(url) },
                    enabled = url.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green,
                        contentColor = Bg
                    )
                ) {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Check URL")
                }
            }
        }

        result?.let { checked ->
            Spacer(Modifier.height(15.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(Modifier.padding(17.dp)) {
                    Text(
                        checked.title,
                        color = if (checked.warning) Orange else Green,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    checked.details.forEach {
                        Text("• $it", color = Muted, fontSize = 12.sp)
                        Spacer(Modifier.height(5.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        InfoCard(
            "Important: These are local pattern checks only. No threat-intelligence service or live website reputation database is connected yet. A clean result does not mean a link is safe. Do not enter passwords or payment details on an untrusted website."
        )
    }
}

private data class LinkCheckResult(
    val title: String,
    val warning: Boolean,
    val details: List<String>
)

private fun checkUrlLocally(input: String): LinkCheckResult {
    val raw = input.trim()
    val candidate = if (raw.contains("://")) raw else "https://$raw"

    return try {
        val uri = URI(candidate)
        val host = uri.host ?: return LinkCheckResult(
            "Invalid website address",
            true,
            listOf("The address could not be parsed as a valid website host.")
        )

        val details = mutableListOf<String>()
        var warning = false

        if (uri.scheme != "https") {
            warning = true
            details.add("The address does not use HTTPS.")
        } else {
            details.add("HTTPS scheme is present. This does not prove the site is trustworthy.")
        }

        if (uri.rawAuthority?.contains("@") == true) {
            warning = true
            details.add("The address contains an @ symbol in its authority section.")
        }

        if (host.startsWith("xn--") || host.contains(".xn--")) {
            warning = true
            details.add("The domain contains an internationalized punycode label.")
        }

        if (host.matches(Regex("""\d{1,3}(\.\d{1,3}){3}"""))) {
            warning = true
            details.add("The host looks like a direct IPv4 address rather than a normal domain.")
        }

        if (host.count { it == '.' } >= 4) {
            warning = true
            details.add("The domain has an unusually large number of subdomain sections.")
        }

        if (details.isEmpty()) {
            details.add("No basic warning pattern was detected.")
        }

        LinkCheckResult(
            if (warning) "Caution: warning signs found" else "No basic warning pattern found",
            warning,
            details
        )
    } catch (_: Exception) {
        LinkCheckResult(
            "Invalid website address",
            true,
            listOf("The address could not be parsed.")
        )
    }
}

@Composable
private fun VaultScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val vault = remember(context) { SecureVault(context) }

    var note by remember(vault) {
        mutableStateOf(vault.readNote().orEmpty())
    }
    var message by remember { mutableStateOf("") }
    var failed by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Bg)
            .padding(18.dp)
    ) {
        PageTitle(
            "Secure Vault",
            "Encrypted private note stored on this device"
        )

        Spacer(Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(17.dp)) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = Green,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Private encrypted note",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = {
                        note = it
                        message = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 5,
                    placeholder = { Text("Write your private note...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                        focusedBorderColor = Green,
                        unfocusedBorderColor = Muted,
                        cursorColor = Green
                    )
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {
                        val success = vault.saveNote(note)
                        failed = !success
                        message = if (success) {
                            "Encrypted note saved on this device."
                        } else {
                            "Could not encrypt and save the note."
                        }
                    },
                    enabled = note.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green,
                        contentColor = Bg
                    )
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Encrypt & Save")
                }

                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        vault.deleteNote()
                        note = ""
                        message = "Saved note deleted."
                        failed = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Red)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete saved note")
                }

                if (message.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        message,
                        color = if (failed) Red else Green,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(15.dp))

        InfoCard(
            "Encryption: AES-GCM with a key managed by Android Keystore. Data is stored in this app's private storage. This is an encrypted note feature, not a complete password manager. Avoid storing bank PINs, OTPs or recovery codes."
        )
    }
}

@Composable
private fun MoreScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Bg)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            PageTitle(
                "Privacy & Settings",
                "Android security shortcuts and practical guidance"
            )
        }

        item {
            ToolCard(
                Icons.Default.Security,
                "Android Security Settings",
                "Open the device security settings",
                Green
            ) {
                openSettings(context, Settings.ACTION_SECURITY_SETTINGS)
            }
        }

        item {
            ToolCard(
                Icons.Default.Apps,
                "Installed App Settings",
                "Manage apps and permissions in Android",
                Blue
            ) {
                openSettings(context, Settings.ACTION_APPLICATION_SETTINGS)
            }
        }

        item {
            ToolCard(
                Icons.Default.Settings,
                "Digital Fortress App Settings",
                "Open this app's Android settings",
                Orange
            ) {
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                )
                context.startActivity(intent)
            }
        }

        item {
            SectionLabel("PRIVACY CHECKLIST", "Recommended security habits")
        }

        item {
            AuditRow("Use a strong screen lock", "Use a PIN, password or biometric lock.", true)
            AuditRow("Install Android updates", "Check for official security updates regularly.", true)
            AuditRow("Review app permissions", "Remove access that an app does not need.", true)
            AuditRow("Use trusted app sources", "Prefer official app stores and known developers.", true)
            AuditRow("Enable account two-step verification", "Protect important online accounts.", true)
        }

        item {
            InfoCard(
                "Digital Fortress BD does not currently provide continuous malware monitoring, automatic threat removal or a live network firewall. These features require separate implementation and testing."
            )
        }

        item {
            Text(
                "DIGITAL FORTRESS BD • EARLY BUILD",
                color = Muted,
                fontSize = 10.sp
            )
        }
    }
}

private fun openSettings(context: android.content.Context, action: String) {
    try {
        context.startActivity(Intent(action))
    } catch (_: Exception) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_SETTINGS)
            )
        } catch (_: Exception) {
            // No settings activity available.
        }
    }
}

@Composable
private fun InfoCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Panel2),
        shape = RoundedCornerShape(15.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = Blue,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(9.dp))
            Text(message, color = Muted, fontSize = 11.sp)
        }
    }
}
