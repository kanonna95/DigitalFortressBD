package bd.digitalfortress.app

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class AuditCheck(
    val title: String,
    val detail: String,
    val passed: Boolean
)

data class DeviceAuditResult(
    val checks: List<AuditCheck>,
    val score: Int
) {
    val issues: List<AuditCheck> get() = checks.filterNot { it.passed }
}

class DeviceSecurityAudit(private val context: Context) {
    fun runAudit(): DeviceAuditResult {
        val checks = mutableListOf<AuditCheck>()

        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        val secureLock = keyguard.isDeviceSecure
        checks += AuditCheck(
            "Screen lock",
            if (secureLock) "A secure screen lock is configured." else "Set a PIN, password, or supported biometric screen lock.",
            secureLock
        )

        val patch = Build.VERSION.SECURITY_PATCH.orEmpty()
        val patchDate = runCatching { LocalDate.parse(patch) }.getOrNull()
        val patchRecent = patchDate?.let { ChronoUnit.DAYS.between(it, LocalDate.now()) <= 180 } ?: false
        checks += AuditCheck(
            "Android security patch",
            if (patch.isBlank()) "Patch level could not be read on this device." else "Reported patch level: $patch. Keep Android updated through your device manufacturer.",
            patchRecent
        )

        val supportedAndroid = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        checks += AuditCheck(
            "Android platform version",
            "Android API level ${Build.VERSION.SDK_INT}. Use the latest supported OS update from your manufacturer.",
            supportedAndroid
        )

        val score = if (checks.isEmpty()) 0 else ((checks.count { it.passed }.toFloat() / checks.size) * 100).toInt()
        return DeviceAuditResult(checks, score)
    }
}
