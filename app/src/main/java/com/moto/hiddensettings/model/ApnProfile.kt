package com.moto.hiddensettings.model

/**
 * نموذج إعدادات نقطة الوصول (APN) و IMS للنسخ السريع إلى إعدادات النظام
 */
data class ApnProfile(
    val id: String,
    val title: String,
    val description: String,
    val name: String,
    val apn: String,
    val apnType: String,
    val protocol: String = "IPv4/IPv6",
    val roamingProtocol: String = "IPv4/IPv6",
    val bearer: String = "LTE",
    val notes: String
)
