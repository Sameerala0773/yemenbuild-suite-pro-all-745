package com.moto.hiddensettings.data

import com.moto.hiddensettings.model.ApnProfile
import com.moto.hiddensettings.model.DialerCodeItem
import com.moto.hiddensettings.model.HiddenSettingItem
import com.moto.hiddensettings.model.LaunchTarget
import com.moto.hiddensettings.model.SettingCategory

object SettingsCatalog {

    val diagnosticPackages: List<Pair<String, String>> = listOf(
        "moe.shizuku.privileged.api" to "Shizuku (صلاحيات ADB بدون روت)",
        "dev.bluehouse.enablevolte" to "Pixel IMS (تفعيل VoLTE عبر Shizuku)",
        "com.motorola.hiddenmenuapp" to "Motorola HiddenMenu (مع moto-ims-ext)",
        "com.motorola.motocit" to "Motorola CQATest",
        "com.qualcomm.qti.ims" to "Qualcomm IMS",
        "com.android.ims" to "Android IMS"
    )

    val shizukuAdbCommand =
        "adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh"

    val hiddenSettings: List<HiddenSettingItem> = listOf(
        // === الشبكة و IMS ===
        HiddenSettingItem(
            id = "radio_info",
            title = "معلومات الهاتف والشبكة (RadioInfo)",
            subtitle = "تحديد نوع الشبكة (LTE/NR only) والتحقق من حالة IMS وVoLTE",
            category = SettingCategory.RADIO_IMS,
            targets = listOf(
                LaunchTarget(
                    action = "android.intent.action.MAIN",
                    packageName = "com.android.phone",
                    className = "com.android.phone.settings.RadioInfo"
                ),
                LaunchTarget(
                    action = "android.intent.action.MAIN",
                    packageName = "com.android.settings",
                    className = "com.android.settings.RadioInfo"
                ),
                LaunchTarget(
                    action = "android.settings.TESTING_SETTINGS"
                )
            ),
            fallbackDialCode = "*#*#4636#*#*",
            badgeText = "الأهم"
        ),
        HiddenSettingItem(
            id = "testing_menu",
            title = "قائمة الاختبار المخفية (Testing)",
            subtitle = "الوصول لقائمة معلومات الهاتف وإحصائيات الاستخدام وWi-Fi",
            category = SettingCategory.RADIO_IMS,
            targets = listOf(
                LaunchTarget(
                    action = "android.intent.action.MAIN",
                    packageName = "com.android.settings",
                    className = "com.android.settings.Settings\$TestingSettingsActivity"
                ),
                LaunchTarget(action = "android.settings.TESTING_SETTINGS")
            ),
            fallbackDialCode = "*#*#4636#*#*"
        ),
        HiddenSettingItem(
            id = "mobile_network",
            title = "إعدادات شبكة الجوال وVoLTE",
            subtitle = "التحكم في البيانات، التجوال، ونمط الشبكة المفضل",
            category = SettingCategory.RADIO_IMS,
            targets = listOf(
                LaunchTarget(action = "android.settings.DATA_ROAMING_SETTINGS"),
                LaunchTarget(
                    action = "android.intent.action.MAIN",
                    packageName = "com.android.phone",
                    className = "com.android.phone.MobileNetworkSettings"
                ),
                LaunchTarget(action = "android.settings.NETWORK_OPERATOR_SETTINGS")
            )
        ),
        HiddenSettingItem(
            id = "ims_settings",
            title = "إعدادات IMS (موتورولا / كوالكوم)",
            subtitle = "محاولة فتح واجهة IMS أو HiddenMenu إن كانت متاحة على النظام",
            category = SettingCategory.RADIO_IMS,
            targets = listOf(
                LaunchTarget(
                    action = "android.intent.action.MAIN",
                    packageName = "com.qualcomm.qti.ims",
                    className = "com.qualcomm.qti.ims.ImsSettings"
                ),
                LaunchTarget(
                    action = "android.intent.action.MAIN",
                    packageName = "com.android.ims",
                    className = "com.android.ims.ImsSettings"
                ),
                LaunchTarget(
                    action = "android.intent.action.MAIN",
                    packageName = "com.motorola.hiddenmenuapp",
                    className = "com.motorola.hiddenmenuapp.HiddenMenu"
                )
            ),
            fallbackDialCode = "*#*#2486#*#*",
            badgeText = "حسب النظام"
        ),
        HiddenSettingItem(
            id = "carrier_select",
            title = "اختيار مشغل الشبكة يدوياً",
            subtitle = "البحث عن الشبكات المتاحة واختيار المشغل",
            category = SettingCategory.RADIO_IMS,
            targets = listOf(
                LaunchTarget(action = "android.settings.NETWORK_OPERATOR_SETTINGS")
            )
        ),

        // === نقاط الوصول APN ===
        HiddenSettingItem(
            id = "apn_list",
            title = "نقاط الوصول (APN Settings)",
            subtitle = "عرض وتعديل وحذف نقاط الوصول الخاصة بالشريحة",
            category = SettingCategory.APN,
            targets = listOf(
                LaunchTarget(action = "android.settings.APN_SETTINGS"),
                LaunchTarget(
                    action = "android.intent.action.MAIN",
                    packageName = "com.android.settings",
                    className = "com.android.settings.Settings\$ApnSettingsActivity"
                )
            ),
            badgeText = "مباشر"
        ),
        HiddenSettingItem(
            id = "apn_insert",
            title = "إضافة نقطة وصول جديدة (New APN)",
            subtitle = "محاولة فتح شاشة إنشاء APN جديد مباشرة",
            category = SettingCategory.APN,
            targets = listOf(
                LaunchTarget(
                    action = "android.intent.action.INSERT",
                    dataUri = "content://telephony/carriers"
                ),
                LaunchTarget(action = "android.settings.APN_SETTINGS")
            )
        ),

        // === إعدادات مخفية ===
        HiddenSettingItem(
            id = "wireless_settings",
            title = "إعدادات الإنترنت واللاسلكي",
            subtitle = "الشبكات المحمولة، Wi-Fi، ونقطة الاتصال",
            category = SettingCategory.SYSTEM_HIDDEN,
            targets = listOf(
                LaunchTarget(action = "android.settings.WIRELESS_SETTINGS"),
                LaunchTarget(
                    action = "android.intent.action.MAIN",
                    packageName = "com.android.settings",
                    className = "com.android.settings.Settings\$NetworkDashboardActivity"
                )
            )
        ),
        HiddenSettingItem(
            id = "dev_options",
            title = "خيارات المطور (Developer Options)",
            subtitle = "لتفعيل تصحيح أخطاء USB أو التصحيح اللاسلكي لـ Shizuku",
            category = SettingCategory.SYSTEM_HIDDEN,
            targets = listOf(
                LaunchTarget(action = "android.settings.APPLICATION_DEVELOPMENT_SETTINGS")
            )
        ),
        HiddenSettingItem(
            id = "device_info",
            title = "حول الهاتف ومعلومات الشريحة",
            subtitle = "رقم الطراز، إصدار Android، وحالة الشريحة وIMEI",
            category = SettingCategory.SYSTEM_HIDDEN,
            targets = listOf(
                LaunchTarget(action = "android.settings.DEVICE_INFO_SETTINGS")
            )
        ),
        HiddenSettingItem(
            id = "moto_cqa",
            title = "اختبار أجهزة موتورولا (CQATest)",
            subtitle = "محاولة فتح تطبيق الفحص المصنعي إن كان مفعلاً",
            category = SettingCategory.SYSTEM_HIDDEN,
            targets = listOf(
                LaunchTarget(
                    action = "android.intent.action.MAIN",
                    packageName = "com.motorola.motocit",
                    className = "com.motorola.motocit.Test_Main"
                )
            )
        )
    )

    val apnTemplates: List<ApnProfile> = listOf(
        ApnProfile(
            id = "ims_template",
            title = "قالب IMS (للمكالمات عبر 4G / VoLTE)",
            description = "قالب مرجعي لإضافة نقطة وصول IMS إذا لم تكن موجودة تلقائياً",
            name = "ims",
            apn = "ims",
            apnType = "ims",
            protocol = "IPv4/IPv6",
            roamingProtocol = "IPv4/IPv6",
            bearer = "LTE",
            notes = "أضفها بجانب نقطة الإنترنت العادية، ولا تعدّل حقلي MCC وMNC إلا وفق بيانات شركة الاتصالات."
        ),
        ApnProfile(
            id = "data_ims_template",
            title = "قالب إنترنت + IMS مدمج",
            description = "مناسب للشبكات التي تقبل تجميع نوعي الإنترنت وIMS في نقطة واحدة",
            name = "Carrier Internet",
            apn = "<اكتب اسم APN من مشغّل الشبكة>",
            apnType = "default,supl,ims,xcap",
            protocol = "IPv4/IPv6",
            roamingProtocol = "IPv4/IPv6",
            bearer = "LTE",
            notes = "استبدل حقل APN بالقيمة الرسمية لمزود الخدمة، ثم احفظ واختر النقطة وأعد تشغيل الهاتف."
        )
    )

    val dialerCodes: List<DialerCodeItem> = listOf(
        DialerCodeItem(
            code = "*#*#4636#*#*",
            title = "معلومات الهاتف والشبكة (Testing)",
            description = "افتح Phone Information ← النقاط الثلاث ← IMS Service Status للتحقق من تسجيل IMS"
        ),
        DialerCodeItem(
            code = "*#*#2486#*#*",
            title = "قائمة خدمة موتورولا (Engineering Mode)",
            description = "فحوصات العتاد وبعض إعدادات الشبكة وتشخيص الأداء في أجهزة Motorola"
        ),
        DialerCodeItem(
            code = "*#*#426#*#*",
            title = "تشخيص Google Play Services",
            description = "عرض حالة اتصال خدمات Google Play وبيانات التشخيص"
        ),
        DialerCodeItem(
            code = "*#06#",
            title = "عرض رقم IMEI",
            description = "يعرض أرقام التعريف الدولية للجهاز"
        )
    )
}
