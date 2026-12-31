package bd.digitalfortress.app

import android.content.Context
import android.os.Build
import android.app.KeyguardManager
import android.provider.Settings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SecurityAuditResult(
    val androidVersion: String,
    val sdkVersion: Int,
    val securityPatch: String,
    val screenLockEnabled: Boolean,
    val developerOptionsEnabled: Boolean
)

object DeviceSecurityAudit {

    fun run(context: Context): SecurityAuditResult {
        val keyguard = context.getSystemService(
            Context.KEYGUARD_SERVICE
        ) as KeyguardManager

        val patch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Build.VERSION.SECURITY_PATCH
        } else {
            "Unavailable"
        }

        val developerOptions = try {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                0
            ) == 1
        } catch (e: Exception) {
            false
        }

        return SecurityAuditResult(
            androidVersion = Build.VERSION.RELEASE ?: "Unknown",
            sdkVersion = Build.VERSION.SDK_INT,
            securityPatch = patch,
            screenLockEnabled = keyguard.isDeviceSecure,
            developerOptionsEnabled = developerOptions
        )
    }
}
