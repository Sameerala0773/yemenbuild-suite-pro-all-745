package com.moto.hiddensettings.model

/**
 * تصنيف الاختصارات داخل التطبيق
 */
enum class SettingCategory(val titleAr: String) {
    RADIO_IMS("الشبكة و IMS"),
    APN("نقاط الوصول APN"),
    SYSTEM_HIDDEN("إعدادات مخفية")
}

/**
 * مسار محاولة فتح شاشة نظام عبر Action أو Component محدد
 */
data class LaunchTarget(
    val action: String? = null,
    val packageName: String? = null,
    val className: String? = null,
    val dataUri: String? = null
)

/**
 * نموذج عنصر إعداد مخفي مع مسارات بديلة لضمان العمل على
 * Moto G Stylus 5G (2022) بنظام Android 12/13
 */
data class HiddenSettingItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: SettingCategory,
    val targets: List<LaunchTarget>,
    val fallbackDialCode: String? = null,
    val badgeText: String? = null
)

/**
 * نموذج كود اتصال سري (Dialer Code)
 */
data class DialerCodeItem(
    val code: String,
    val title: String,
    val description: String
)

/**
 * نتيجة فحص حزمة أو أداة على الجهاز (مثل Shizuku أو HiddenMenu)
 */
data class PackageDiagnostic(
    val packageName: String,
    val displayName: String,
    val installed: Boolean,
    val versionName: String?,
    val exportedActivities: List<String>,
    val hasMotoImsLib: Boolean = false
)
