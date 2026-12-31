package bd.digitalfortress.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF080D18)
private val SurfaceDark = Color(0xFF111B2B)
private val Accent = Color(0xFF32D6A0)
private val TextPrimary = Color(0xFFF3F7FC)
private val TextMuted = Color(0xFF9AA9BD)
private val Warning = Color(0xFFFFB454)
private val Danger = Color(0xFFFF6B6B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Accent,
                    background = Background,
                    surface = SurfaceDark
                )
            ) {
                FortressApp()
            }
        }
    }
}

@Composable
fun FortressApp() {
    var selectedTab by remember { mutableStateOf("Home") }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark
            ) {
                val tabs = listOf(
                    "Home" to Icons.Default.Home,
                    "Audit" to Icons.Default.Security,
                    "Vault" to Icons.Default.Lock,
                    "Privacy" to Icons.Default.Shield
                )

                tabs.forEach { (name, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == name,
                        onClick = { selectedTab = name },
                        icon = {
                            Icon(
                                icon,
                                contentDescription = name
                            )
                        },
                        label = { Text(name) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Accent,
                            selectedTextColor = Accent,
                            indicatorColor = Color(0xFF203B3A),
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            "Home" -> HomeScreen(Modifier.padding(padding))
            "Audit" -> AuditScreen(Modifier.padding(padding))
            "Vault" -> VaultScreen(Modifier.padding(padding))
            "Privacy" -> PrivacyScreen(Modifier.padding(padding))
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val audit = remember(context) {
        DeviceSecurityAudit.run(context)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "DIGITAL FORTRESS BD",
                color = Accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Your Digital Safety,\nOur Priority.",
                color = TextPrimary,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Your personal Android security center.",
                color = TextMuted,
                fontSize = 13.sp
            )
        }

        item {
            SecurityScoreCard(
                screenLockEnabled = audit.screenLockEnabled,
                developerOptionsEnabled = audit.developerOptionsEnabled
            )
        }

        item {
            Text(
                "Security Overview",
                color = TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            FeatureCard(
                Icons.Default.Security,
                "Device Security Audit",
                "Check Android security settings and installed app permissions",
                Accent
            )
        }

        item {
            FeatureCard(
                Icons.Default.Apps,
                "App Permission Scanner",
                "Review sensitive permissions requested by visible apps",
                Color(0xFF6C9BFF)
            )
        }

        item {
            FeatureCard(
                Icons.Default.Lock,
                "Secure Vault",
                "Save a private note using Android Keystore encryption",
                Color(0xFF6C9BFF)
            )
        }

        item {
            FeatureCard(
                Icons.Default.Shield,
                "Privacy Protection",
                "Learn how to protect your personal data",
                Color(0xFFB18AFF)
            )
        }

        item {
            FeatureCard(
                Icons.Default.Link,
                "Phishing Safety",
                "Learn how to identify suspicious links",
                Warning
            )
        }

        item {
            Text(
                "Security checks are limited to information Android makes available to this app. This is not a guarantee against malware.",
                color = TextMuted,
                fontSize = 11.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Text(
                "Digital Fortress BD • Version 1.0",
                color = TextMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun SecurityScoreCard(
    screenLockEnabled: Boolean,
    developerOptionsEnabled: Boolean
) {
    val checksPassed =
        (if (screenLockEnabled) 1 else 0) +
        (if (!developerOptionsEnabled) 1 else 0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "DEVICE SECURITY STATUS",
                color = TextMuted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .size(125.dp)
                    .background(
                        Color(0xFF173A35),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "$checksPassed/2",
                        color = Accent,
                        fontSize = 35.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "CHECKS PASSED",
                        color = TextMuted,
                        fontSize = 9.sp
                    )
                }
            }

            Spacer(Modifier.height(15.dp))

            Text(
                "Device audit summary",
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                "Screen lock: ${if (screenLockEnabled) "Enabled" else "Not detected"}",
                color = if (screenLockEnabled) Accent else Warning,
                fontSize = 12.sp
            )

            Text(
                "Developer options: ${if (developerOptionsEnabled) "Enabled" else "Disabled"}",
                color = if (developerOptionsEnabled) Warning else Accent,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "These checks are not a malware scan or an overall security rating.",
                color = TextMuted,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun FeatureCard(
    icon: ImageVector,
    title: String,
    description: String,
    tint: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        )
    ) {
        Row(
            modifier = Modifier.padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        tint.copy(alpha = 0.13f),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = tint
                )
            }

            Spacer(Modifier.width(14.dp))

            Column {
                Text(
                    title,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    description,
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun AuditScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    var auditResult by remember(context) {
        mutableStateOf(DeviceSecurityAudit.run(context))
    }

    var scannedApps by remember {
        mutableStateOf(emptyList<ScannedApp>())
    }

    var scanStarted by remember {
        mutableStateOf(false)
    }

    var scanMessage by remember {
        mutableStateOf("")
    }

    var scanning by remember {
        mutableStateOf(false)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Security Audit",
                color = TextPrimary,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                "Review your device settings and app permissions.",
                color = TextMuted,
                fontSize = 13.sp
            )
        }

        item {
            SectionHeading("Device Information")

            AuditItem(
                "Android version",
                "Android ${auditResult.androidVersion} • SDK ${auditResult.sdkVersion}",
                true
            )

            AuditItem(
                "Security patch",
                auditResult.securityPatch,
                auditResult.securityPatch != "Unavailable"
            )

            AuditItem(
                "Screen lock",
                if (auditResult.screenLockEnabled)
                    "A secure screen lock is enabled"
                else
                    "No secure screen lock detected",
                auditResult.screenLockEnabled
            )

            AuditItem(
                "Developer options",
                if (auditResult.developerOptionsEnabled)
                    "Developer options are enabled"
                else
                    "Developer options are disabled",
                !auditResult.developerOptionsEnabled
            )

            OutlinedButton(
                onClick = {
                    auditResult = DeviceSecurityAudit.run(context)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text("Refresh Device Audit")
            }
        }

        item {
            Spacer(Modifier.height(8.dp))

            SectionHeading("Installed App Permission Review")

            Text(
                "This check reviews apps visible through Android's launcher app list and the sensitive permissions they request. A requested permission does not necessarily mean that access is currently granted.",
                color = TextMuted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    scanning = true
                    scanMessage = ""

                    try {
                        scannedApps = AppSecurityScanner.scan(context)
                        scanStarted = true
                        scanMessage = if (scannedApps.isEmpty()) {
                            "No launcher apps were returned by Android."
                        } else {
                            "Review complete: ${scannedApps.size} visible apps."
                        }
                    } catch (e: Exception) {
                        scanMessage = "Unable to complete the app review. Please try again."
                    }

                    scanning = false
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !scanning,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Accent
                )
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = Background
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    if (scanning) "Reviewing..." else "Scan Visible Apps",
                    color = Background
                )
            }

            if (scanMessage.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))

                Text(
                    scanMessage,
                    color = if (scannedApps.isEmpty() && scanStarted) Warning else Accent,
                    fontSize = 12.sp
                )
            }
        }

        if (scanStarted) {
            items(scannedApps.size) { index ->
                val app = scannedApps[index]

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceDark
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(15.dp)
                    ) {
                        Text(
                            app.name,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(3.dp))

                        Text(
                            app.packageName,
                            color = TextMuted,
                            fontSize = 10.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        if (app.sensitivePermissions.isEmpty()) {
                            Text(
                                "No listed sensitive permissions found in the requested permission list.",
                                color = Accent,
                                fontSize = 11.sp
                            )
                        } else {
                            Text(
                                "Sensitive permissions requested:",
                                color = Warning,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )

                            app.sensitivePermissions.forEach { permission ->
                                Text(
                                    "• $permission",
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(8.dp))

            Text(
                "Important: This feature reviews permission declarations. It does not inspect app-private files, prove an app is malicious, or replace Google Play Protect.",
                color = Warning,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun SectionHeading(title: String) {
    Text(
        title,
        color = TextPrimary,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(Modifier.height(10.dp))
}

@Composable
fun AuditItem(
    title: String,
    subtitle: String,
    complete: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (complete) Icons.Default.CheckCircle
                else Icons.Default.Warning,
                contentDescription = null,
                tint = if (complete) Accent else Warning
            )

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    title,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    subtitle,
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun VaultScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val vault = remember(context) {
        SecureVault(context)
    }

    var note by remember(vault) {
        mutableStateOf(vault.readNote().orEmpty())
    }

    var message by remember {
        mutableStateOf("")
    }

    var messageIsError by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {
        Text(
            "Secure Vault",
            color = TextPrimary,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Encrypted private note storage",
            color = TextMuted
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Your note is encrypted using AES-GCM with a key managed by Android Keystore before it is stored locally.",
            color = TextMuted,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = note,
            onValueChange = {
                note = it
                message = ""
            },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text("Write a private note")
            },
            minLines = 5,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = Accent,
                unfocusedBorderColor = TextMuted,
                focusedLabelColor = Accent,
                unfocusedLabelColor = TextMuted,
                cursorColor = Accent
            )
        )

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = {
                val success = vault.saveNote(note)

                messageIsError = !success

                message = if (success) {
                    "Your note was encrypted and saved on this device."
                } else {
                    "Could not save the note. Please try again."
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = note.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Accent,
                disabledContainerColor = Color(0xFF40534F)
            )
        ) {
            Icon(
                Icons.Default.Lock,
                contentDescription = null,
                tint = Background
            )

            Spacer(Modifier.width(8.dp))

            Text(
                "Encrypt & Save Note",
                color = Background
            )
        }

        Spacer(Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                vault.deleteNote()
                note = ""
                message = "Saved note deleted from this device."
                messageIsError = false
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = null
            )

            Spacer(Modifier.width(8.dp))

            Text("Delete Saved Note")
        }

        if (message.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))

            Text(
                message,
                color = if (messageIsError) Danger else Accent,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = SurfaceDark
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(15.dp)
            ) {
                Text(
                    "Vault security information",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "• Uses AES/GCM authenticated encryption.\n• Encryption key is managed by Android Keystore.\n• Note data is stored locally in app-private storage.\n• Uninstalling the app may remove the stored note and its key.",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "This is an encrypted note feature, not yet a complete password manager. Avoid storing bank PINs, OTPs or account recovery codes.",
            color = Warning,
            fontSize = 11.sp
        )
    }
}

@Composable
fun PrivacyScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Privacy Protection",
                color = TextPrimary,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Practical steps to protect your digital life.",
                color = TextMuted
            )

            Spacer(Modifier.height(15.dp))
        }

        item {
            AuditItem(
                "Review app permissions",
                "Remove access that an app does not need.",
                true
            )
        }

        item {
            AuditItem(
                "Use a secure screen lock",
                "Set a strong PIN, password or biometric lock.",
                true
            )
        }

        item {
            AuditItem(
                "Keep Android updated",
                "Install official Android and security updates.",
                true
            )
        }

        item {
            AuditItem(
                "Avoid suspicious links",
                "Check the website address before opening links.",
                true
            )
        }

        item {
            AuditItem(
                "Install trusted apps",
                "Prefer Google Play and verify the app developer.",
                true
            )
        }

        item {
            AuditItem(
                "Enable two-step verification",
                "Protect important online accounts with an additional sign-in step.",
                true
            )
        }

        item {
            Spacer(Modifier.height(10.dp))

            Text(
                "Digital Fortress BD provides security guidance and device checks. Always keep Google Play Protect enabled and follow Android security recommendations.",
                color = TextMuted,
                fontSize = 12.sp
            )
        }
    }
}
