package bd.digitalfortress.app

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

data class ScannedApp(
    val name: String,
    val packageName: String,
    val requestedPermissions: List<String>,
    val sensitivePermissions: List<String>
)

object AppSecurityScanner {

    private val sensitivePermissionNames = mapOf(
        "android.permission.CAMERA" to "Camera",
        "android.permission.RECORD_AUDIO" to "Microphone",
        "android.permission.ACCESS_FINE_LOCATION" to "Precise location",
        "android.permission.ACCESS_COARSE_LOCATION" to "Approximate location",
        "android.permission.READ_CONTACTS" to "Contacts",
        "android.permission.READ_SMS" to "Read SMS",
        "android.permission.SEND_SMS" to "Send SMS",
        "android.permission.READ_CALL_LOG" to "Call logs",
        "android.permission.READ_PHONE_STATE" to "Phone state"
    )

    @Suppress("DEPRECATION")
    fun scan(context: Context): List<ScannedApp> {
        val pm = context.packageManager

        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val activities = if (Build.VERSION.SDK_INT >= 33) {
            pm.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            pm.queryIntentActivities(
                launcherIntent,
                0
            )
        }

        return activities
            .mapNotNull { it.activityInfo?.packageName }
            .distinct()
            .mapNotNull { packageName ->

                try {
                    val info = if (Build.VERSION.SDK_INT >= 33) {
                        pm.getPackageInfo(
                            packageName,
                            PackageManager.PackageInfoFlags.of(
                                PackageManager.GET_PERMISSIONS.toLong()
                            )
                        )
                    } else {
                        pm.getPackageInfo(
                            packageName,
                            PackageManager.GET_PERMISSIONS
                        )
                    }

                    val permissions =
                        info.requestedPermissions?.toList() ?: emptyList()

                    val sensitive = permissions
                        .filter { it in sensitivePermissionNames }
                        .mapNotNull { sensitivePermissionNames[it] }

                    ScannedApp(
                        name = info.applicationInfo
                            ?.loadLabel(pm)?.toString()
                            ?: packageName,
                        packageName = packageName,
                        requestedPermissions = permissions,
                        sensitivePermissions = sensitive
                    )

                } catch (_: Exception) {
                    null
                }
            }
            .sortedBy { it.name.lowercase() }
    }
}
