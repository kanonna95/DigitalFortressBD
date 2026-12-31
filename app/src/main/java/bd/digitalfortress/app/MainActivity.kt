package bd.digitalfortress.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF080D18)
private val SurfaceDark = Color(0xFF111B2B)
private val Accent = Color(0xFF32D6A0)
private val TextPrimary = Color(0xFFF3F7FC)
private val TextMuted = Color(0xFF9AA9BD)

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
            NavigationBar(containerColor = SurfaceDark) {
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
                        icon = { Icon(icon, contentDescription = name) },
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
                "Welcome to your personal security center.",
                color = TextMuted,
                fontSize = 13.sp
            )
        }

        item {
            SecurityScoreCard()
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
                "Review basic Android security settings",
                Accent
            )
        }

        item {
            FeatureCard(
                Icons.Default.Lock,
                "Secure Vault",
                "Private encrypted notes foundation",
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
                "Learn to identify suspicious links",
                Color(0xFFFFB454)
            )
        }

        item {
            Text(
                "Digital Fortress BD • Version 1.0",
                color = TextMuted,
                fontSize = 11.sp,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }
    }
}

@Composable
fun SecurityScoreCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("DEVICE SECURITY STATUS", color = TextMuted, fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .size(135.dp)
                    .background(Color(0xFF173A35), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("75", color = Accent, fontSize = 43.sp, fontWeight = FontWeight.Bold)
                    Text("DEMO SCORE", color = TextMuted, fontSize = 10.sp)
                }
            }

            Spacer(Modifier.height(15.dp))
            Text("Security dashboard ready", color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(
                "This is a demo score, not a malware scan.",
                color = TextMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun FeatureCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    tint: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Row(
            modifier = Modifier.padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(tint.copy(alpha = 0.13f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint)
            }

            Spacer(Modifier.width(14.dp))

            Column {
                Text(title, color = TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(description, color = TextMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun AuditScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {
        Text("Device Security Audit", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Basic security checklist", color = TextMuted)
        Spacer(Modifier.height(20.dp))

        AuditItem("Android device", "Device information available", true)
        AuditItem("Screen lock", "Check your phone's lock settings", false)
        AuditItem("System updates", "Check Android security updates", false)
        AuditItem("App permissions", "Review permissions in Android Settings", false)

        Spacer(Modifier.height(16.dp))
        Text(
            "This screen provides guidance only. It does not scan other apps or guarantee device safety.",
            color = TextMuted,
            fontSize = 12.sp
        )
    }
}

@Composable
fun AuditItem(title: String, subtitle: String, complete: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (complete) Icons.Default.CheckCircle else Icons.Default.Info,
                contentDescription = null,
                tint = if (complete) Accent else Color(0xFFFFB454)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(subtitle, color = TextMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun VaultScreen(modifier: Modifier = Modifier) {
    var note by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {
        Text("Secure Vault", color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Private note demo", color = TextMuted)
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = note,
            onValueChange = {
                note = it
                saved = false
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Write a private note") },
            minLines = 5,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = Accent,
                unfocusedBorderColor = TextMuted
            )
        )

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = { saved = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Accent)
        ) {
            Text("Save Demo Note", color = Background)
        }

        if (saved) {
            Spacer(Modifier.height(12.dp))
            Text(
                "Demo only: this note is not encrypted or permanently stored.",
                color = Color(0xFFFFB454),
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(
            "Do not enter passwords, bank PINs, OTPs or other secrets here. Encrypted storage will be added in a later build.",
            color = TextMuted,
            fontSize = 12.sp
        )
    }
}

@Composable
fun PrivacyScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(20.dp)
    ) {
        Text("Privacy Protection", color = TextPrimary, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Simple steps to protect your digital life", color = TextMuted)
        Spacer(Modifier.height(20.dp))

        AuditItem("Review app permissions", "Disable unnecessary access", false)
        AuditItem("Use screen lock", "Set a strong PIN or biometric lock", false)
        AuditItem("Update Android", "Install official security updates", false)
        AuditItem("Avoid unknown links", "Verify links before opening", false)
        AuditItem("Use trusted apps", "Install apps from trusted sources", false)
    }
}
