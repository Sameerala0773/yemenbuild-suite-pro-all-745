package com.moto.hiddensettings.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import com.moto.hiddensettings.model.HiddenSettingItem
import com.moto.hiddensettings.model.PackageDiagnostic

object IntentLauncher {

    fun launch(context: Context, item: HiddenSettingItem): Boolean {
        for (target in item.targets) {
            try {
                val intent = Intent().apply {
                    if (!target.action.isNullOrBlank()) {
                        action = target.action
                    }
                    if (!target.packageName.isNullOrBlank() && !target.className.isNullOrBlank()) {
                        component = ComponentName(target.packageName, target.className)
                    }
                    if (!target.dataUri.isNullOrBlank()) {
                        data = Uri.parse(target.dataUri)
                    }
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return true
            } catch (_: ActivityNotFoundException) {
                // جرّب المسار البديل التالي
            } catch (_: SecurityException) {
                // النظام يقيد فتح هذه الشاشة مباشرة
            } catch (_: Exception) {
                // تجاهل وانتقل للمسار التالي
            }
        }

        val hint = if (!item.fallbackDialCode.isNullOrBlank()) {
            copyToClipboard(context, item.fallbackDialCode, showToast = false)
            "الشاشة مقيدة على هذا النظام. تم نسخ الكود ${item.fallbackDialCode} للصقه في الهاتف."
        } else {
            "هذه الشاشة غير متاحة أو مقيدة على إصدار النظام الحالي."
        }
        Toast.makeText(context, hint, Toast.LENGTH_LONG).show()
        return false
    }

    fun launchPackage(context: Context, packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        return if (launchIntent != null) {
            try {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                true
            } catch (_: Exception) {
                Toast.makeText(context, "تعذر فتح الحزمة: $packageName", Toast.LENGTH_SHORT).show()
                false
            }
        } else {
            Toast.makeText(context, "الحزمة غير مثبّتة أو لا تملك شاشة رئيسية: $packageName", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun launchActivity(context: Context, packageName: String, className: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                component = ComponentName(packageName, className)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            Toast.makeText(context, "النشاط مقيد أو غير متاح: $className", Toast.LENGTH_LONG).show()
            false
        }
    }

    @Suppress("DEPRECATION")
    fun inspectPackage(context: Context, packageName: String, displayName: String): PackageDiagnostic {
        val pm = context.packageManager
        return try {
            val flags = PackageManager.GET_ACTIVITIES
            val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                pm.getPackageInfo(packageName, flags)
            }

            val exported = pkgInfo.activities
                ?.filter { it.exported }
                ?.map { it.name }
                ?.sorted()
                .orEmpty()

            val sharedLibs = pkgInfo.applicationInfo?.sharedLibraryFiles
                ?.any { it.contains("moto-ims-ext", ignoreCase = true) }
                ?: false

            val hasMotoImsLib = sharedLibs || (packageName == "com.motorola.hiddenmenuapp" && exported.any {
                it.contains("ims", ignoreCase = true)
            })

            PackageDiagnostic(
                packageName = packageName,
                displayName = displayName,
                installed = true,
                versionName = pkgInfo.versionName,
                exportedActivities = exported,
                hasMotoImsLib = hasMotoImsLib
            )
        } catch (_: Exception) {
            PackageDiagnostic(
                packageName = packageName,
                displayName = displayName,
                installed = false,
                versionName = null,
                exportedActivities = emptyList(),
                hasMotoImsLib = false
            )
        }
    }

    fun openDialerWithCode(context: Context, code: String) {
        copyToClipboard(context, code, showToast = false)
        try {
            val encoded = Uri.encode(code)
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$encoded")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Toast.makeText(context, "تم نسخ الكود $code وفتح تطبيق الاتصال", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(context, "تم نسخ الكود: $code", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(context: Context, text: String, showToast: Boolean = true) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Copied Value", text))
        if (showToast) {
            Toast.makeText(context, "تم النسخ: $text", Toast.LENGTH_SHORT).show()
        }
    }
}
