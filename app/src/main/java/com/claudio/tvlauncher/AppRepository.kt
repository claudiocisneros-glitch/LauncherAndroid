package com.claudio.tvlauncher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo

/** Loads launchable apps. Prefers TV (leanback) entries, falls back to standard launcher. */
object AppRepository {

    fun loadApps(context: Context): List<AppInfo> {
        val pm = context.packageManager
        val out = LinkedHashMap<String, AppInfo>()

        collect(pm, Intent.CATEGORY_LEANBACK_LAUNCHER, context.packageName, out)
        collect(pm, Intent.CATEGORY_LAUNCHER, context.packageName, out)

        return out.values.sortedBy { it.label.lowercase() }
    }

    private fun collect(
        pm: PackageManager,
        category: String,
        selfPackage: String,
        out: LinkedHashMap<String, AppInfo>
    ) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
        val resolved: List<ResolveInfo> = try {
            pm.queryIntentActivities(intent, 0)
        } catch (e: Exception) {
            emptyList()
        }
        for (ri in resolved) {
            val info = ri.activityInfo ?: continue
            val pkg = info.packageName ?: continue
            if (pkg == selfPackage || out.containsKey(pkg)) continue
            val icon = try { ri.loadIcon(pm) } catch (e: Exception) { continue }
            val label = try { ri.loadLabel(pm)?.toString() } catch (e: Exception) { null } ?: pkg
            val launch = Intent(Intent.ACTION_MAIN).apply {
                addCategory(category)
                setClassName(pkg, info.name)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            out[pkg] = AppInfo(pkg, label, icon, launch)
        }
    }
}
