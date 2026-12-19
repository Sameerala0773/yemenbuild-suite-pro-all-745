package com.moto.hiddensettings.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.NetworkCell
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.moto.hiddensettings.data.SettingsCatalog
import com.moto.hiddensettings.model.ApnProfile
import com.moto.hiddensettings.model.DialerCodeItem
import com.moto.hiddensettings.model.HiddenSettingItem
import com.moto.hiddensettings.model.PackageDiagnostic
import com.moto.hiddensettings.model.SettingCategory
import com.moto.hiddensettings.util.IntentLauncher

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("الإعدادات المخفية", "APN و IMS", "فحص Shizuku وMoto", "أكواد الاتصال")

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "إعدادات Moto المخفية",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Moto G Stylus 5G (2022) — الشبكة / APN / IMS / Shizuku",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 8.dp
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, maxLines = 1) }
                        )
                    }
                }

                when (selectedTab) {
                    0 -> HiddenSettingsTab(
                        items = SettingsCatalog.hiddenSettings,
                        onOpen = { IntentLauncher.launch(context, it) }
                    )
                    1 -> ApnAndImsTab(
                        templates = SettingsCatalog.apnTemplates,
                        onOpenApn = {
                            val apnItem = SettingsCatalog.hiddenSettings.first { it.id == "apn_list" }
                            IntentLauncher.launch(context, apnItem)
                        },
                        onCopy = { IntentLauncher.copyToClipboard(context, it) }
                    )
                    2 -> DiagnosticsTab(
                        onCopy = { IntentLauncher.copyToClipboard(context, it) },
                        onOpenPackage = { IntentLauncher.launchPackage(context, it) },
                        onOpenActivity = { pkg, cls -> IntentLauncher.launchActivity(context, pkg, cls) },
                        onOpenDevOptions = {
                            val dev = SettingsCatalog.hiddenSettings.first { it.id == "dev_options" }
                            IntentLauncher.launch(context, dev)
                        }
                    )
                    3 -> DialerCodesTab(
                        codes = SettingsCatalog.dialerCodes,
                        onDial = { IntentLauncher.openDialerWithCode(context, it) },
                        onCopy = { IntentLauncher.copyToClipboard(context, it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HiddenSettingsTab(
    items: List<HiddenSettingItem>,
    onOpen: (HiddenSettingItem) -> Unit
) {
    val grouped = remember(items) { items.groupBy { it.category } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SettingCategory.entries.forEach { category ->
            val groupItems = grouped[category].orEmpty()
            if (groupItems.isNotEmpty()) {
                item(key = "header_${category.name}") {
                    Text(
                        text = category.titleAr,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                    )
                }
                items(groupItems, key = { it.id }) { setting ->
                    SettingCard(item = setting, onClick = { onOpen(setting) })
                }
            }
        }
    }
}

@Composable
private fun SettingCard(
    item: HiddenSettingItem,
    onClick: () -> Unit
) {
    val icon = when (item.category) {
        SettingCategory.RADIO_IMS -> Icons.Outlined.NetworkCell
        SettingCategory.APN -> Icons.Outlined.SimCard
        SettingCategory.SYSTEM_HIDDEN -> Icons.Outlined.Settings
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!item.badgeText.isNullOrBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        AssistChip(
                            onClick = onClick,
                            label = {
                                Text(
                                    text = item.badgeText,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Outlined.OpenInNew,
                contentDescription = "فتح",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ApnAndImsTab(
    templates: List<ApnProfile>,
    onOpenApn: () -> Unit,
    onCopy: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "ملاحظة حول IMS في Moto G Stylus 5G (2022)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "نظام Android 12/13 يمنع التطبيقات العادية من تعديل حالة IMS/VoLTE مباشرة بدون صلاحيات النظام أو Shizuku. يمكنك هنا فتح قائمة APN وإضافة القيم المرجعية بسهولة، ثم التحقق من التبويب الثالث (فحص Shizuku وMoto).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(onClick = onOpenApn) {
                        Text("فتح إعدادات نقاط الوصول الآن")
                    }
                }
            }
        }

        items(templates, key = { it.id }) { profile ->
            ApnTemplateCard(profile = profile, onCopy = onCopy)
        }
    }
}

@Composable
private fun DiagnosticsTab(
    onCopy: (String) -> Unit,
    onOpenPackage: (String) -> Unit,
    onOpenActivity: (String, String) -> Unit,
    onOpenDevOptions: () -> Unit
) {
    val context = LocalContext.current
    var diagnostics by remember {
        mutableStateOf(
            SettingsCatalog.diagnosticPackages.map { (pkg, name) ->
                IntentLauncher.inspectPackage(context, pkg, name)
            }
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تشغيل Shizuku بدون روت",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            diagnostics = SettingsCatalog.diagnosticPackages.map { (pkg, name) ->
                                IntentLauncher.inspectPackage(context, pkg, name)
                            }
                        }) {
                            Icon(
                                Icons.Outlined.Refresh,
                                contentDescription = "تحديث الفحص",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Text(
                        text = "لتفعيل VoLTE/IMS عبر Pixel IMS أو أدوات CarrierConfig، شغّل Shizuku عبر التصحيح اللاسلكي أو بالأمر التالي في ADB:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    CopyRow(
                        label = "ADB",
                        value = SettingsCatalog.shizukuAdbCommand,
                        onCopy = onCopy
                    )
                    Row {
                        TextButton(onClick = onOpenDevOptions) {
                            Text("فتح خيارات المطور")
                        }
                    }
                }
            }
        }

        items(diagnostics, key = { it.packageName }) { info ->
            DiagnosticCard(
                info = info,
                onOpenPackage = { onOpenPackage(info.packageName) },
                onOpenActivity = { cls -> onOpenActivity(info.packageName, cls) },
                onCopy = onCopy
            )
        }
    }
}

@Composable
private fun DiagnosticCard(
    info: PackageDiagnostic,
    onOpenPackage: () -> Unit,
    onOpenActivity: (String) -> Unit,
    onCopy: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (info.installed) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = if (info.installed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = info.displayName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = info.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (info.installed) {
                    TextButton(onClick = onOpenPackage) {
                        Text("فتح")
                    }
                }
            }

            if (info.installed) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = buildString {
                        append("الحالة: مثبّت")
                        if (!info.versionName.isNullOrBlank()) append(" • الإصدار ${info.versionName}")
                        if (info.hasMotoImsLib) append(" • يتضمن مؤشر moto-ims-ext")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                if (info.exportedActivities.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "الواجهات المتاحة للفتح المباشر (${info.exportedActivities.size}):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    info.exportedActivities.take(10).forEach { act ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenActivity(act) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = act.substringAfterLast('.'),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onCopy("adb shell am start -n ${info.packageName}/$act") }) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "نسخ أمر ADB")
                            }
                            Icon(
                                Icons.Outlined.OpenInNew,
                                contentDescription = "تجربة الفتح",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "غير مثبّت أو مخفي من إعدادات النظام الحالية.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ApnTemplateCard(
    profile: ApnProfile,
    onCopy: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = profile.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = profile.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            CopyRow(label = "Name", value = profile.name, onCopy = onCopy)
            CopyRow(label = "APN", value = profile.apn, onCopy = onCopy)
            CopyRow(label = "APN Type", value = profile.apnType, onCopy = onCopy)
            CopyRow(label = "Protocol", value = profile.protocol, onCopy = onCopy)
            CopyRow(label = "Roaming Protocol", value = profile.roamingProtocol, onCopy = onCopy)
            CopyRow(label = "Bearer", value = profile.bearer, onCopy = onCopy)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = profile.notes,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun CopyRow(
    label: String,
    value: String,
    onCopy: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(120.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { onCopy(value) }) {
            Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = "نسخ $label"
            )
        }
    }
}

@Composable
private fun DialerCodesTab(
    codes: List<DialerCodeItem>,
    onDial: (String) -> Unit,
    onCopy: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(codes, key = { it.code }) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.code,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onCopy(item.code) }) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = "نسخ الكود")
                    }
                    IconButton(onClick = { onDial(item.code) }) {
                        Icon(Icons.Outlined.Call, contentDescription = "فتح الاتصال")
                    }
                }
            }
        }
    }
}
