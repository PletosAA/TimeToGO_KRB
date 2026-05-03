package com.rk.timetogo.presentation.blocking

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.rk.timetogo.presentation.model.InstalledApp
import java.util.Locale

class InstalledAppsProvider(private val context: Context) {

    fun getAllInstalledApps(): List<InstalledApp> {
        val pm = context.packageManager

        return pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .asSequence()
            .filter { it.packageName != context.packageName }
            .filter { isRealApp(it, pm) }
            .filterNot { isTrashApp(it, pm) }
            .mapNotNull { appInfo ->
                val label = runCatching {
                    pm.getApplicationLabel(appInfo).toString().trim()
                }.getOrNull()

                if (label.isNullOrBlank()) return@mapNotNull null

                InstalledApp(
                    appName = label,
                    packageName = appInfo.packageName,
                    icon = runCatching { pm.getApplicationIcon(appInfo) }.getOrNull()
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase(Locale.getDefault()) }
            .toList()
    }

    private fun isRealApp(appInfo: ApplicationInfo, pm: PackageManager): Boolean {
        val packageName = appInfo.packageName
        val launchIntent = pm.getLaunchIntentForPackage(packageName)

        return launchIntent != null
    }

    private fun isTrashApp(appInfo: ApplicationInfo, pm: PackageManager): Boolean {
        val pkg = appInfo.packageName.lowercase(Locale.getDefault())
        val label = runCatching {
            pm.getApplicationLabel(appInfo).toString().trim().lowercase(Locale.getDefault())
        }.getOrNull().orEmpty()

        val blockedExactPackages = setOf(
            "com.android.mtp",
            "com.android.proxyhandler",
            "com.android.pacprocessor",
            "com.android.providers.downloads.ui",
            "com.android.role.notes.enabled",
            "com.miui.msa.global",
            "com.miui.global.packageinstaller",
            "com.xiaomi.mtb",
            "android.autoinstalls.config.xiaomi.model"
        )

        if (pkg in blockedExactPackages) return true

        val blockedPackageParts = listOf(
            "overlay",
            ".rro",
            "autoinstalls",
            "pacprocessor",
            "proxyhandler",
            "capctrl",
            "daemon",
            "provider",
            "installer",
            "optical",
            "fingerprint",
            "role."
        )

        if (blockedPackageParts.any { pkg.contains(it) }) return true

        val blockedLabelParts = listOf(
            "overlay",
            "optical test",
            "package installer",
            "proxyhandler",
            "pacprocessor",
            "mtp",
            "role enabled",
            "msa"
        )

        if (blockedLabelParts.any { label.contains(it) }) return true

        return false
    }
}