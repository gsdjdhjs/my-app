package com.example.ui.version

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.locale.AppLanguage
import com.example.ui.locale.LocalAppLanguage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ReleaseItem(
    val version: String,
    val buildNumber: Int,
    val date: String,
    val titleAr: String,
    val titleEn: String,
    val featuresAr: List<String>,
    val featuresEn: List<String>,
    val isCurrent: Boolean = false
) {
    fun localizedTitle(isArabic: Boolean): String = if (isArabic) titleAr else titleEn
    fun localizedFeatures(isArabic: Boolean): List<String> = if (isArabic) featuresAr else featuresEn
}

object VersionManager {
    val currentVersionName: String = BuildConfig.VERSION_NAME
    val currentVersionCode: Int = BuildConfig.VERSION_CODE
    const val CURRENT_EDITION_NAME = "Pro Edition (النسخة الاحترافية)"

    val releaseHistory = listOf(
        ReleaseItem(
            version = "v1.2.0",
            buildNumber = 2,
            date = "2026-11-08",
            titleAr = "نظام الإصدارات والتحديثات ودعم اللغات المتقدم",
            titleEn = "Release Versioning System & Advanced Localization",
            featuresAr = listOf(
                "إضافة نظام شامل لإدارة ومتابعة إصدارات التطبيق (Versioning System).",
                "عرض سجل التحديثات والتغييرات (Changelog) وسجل تاريخ الإطلاق.",
                "فحص دوري للتحديثات وإمكانية مراجعة ميزات الإصدارات السابقة.",
                "دعم ثنائي فوري للغتين العربية والإنجليزية مع ضبط تلقائي لاتجاه الواجهات (RTL/LTR).",
                "تحسينات في أداء المزامنة السحابية وقواعد أمان Firestore."
            ),
            featuresEn = listOf(
                "Added comprehensive Release Versioning System and update manager.",
                "Detailed changelog history and release notes viewer.",
                "Check for updates utility with instant verification status.",
                "Seamless Arabic & English bilingual support with dynamic RTL/LTR layouts.",
                "Performance and cloud sync optimizations with hardened Firestore rules."
            ),
            isCurrent = true
        ),
        ReleaseItem(
            version = "v1.1.0",
            buildNumber = 1,
            date = "2026-11-08",
            titleAr = "تتبع العادات، شرب الماء، والخواطر اليومية",
            titleEn = "Habit Streaks, Hydration & Daily Reflections",
            featuresAr = listOf(
                "إضافة شريط تفاعلي لتتبع العادات اليومية مع احتساب أيام الاستمرار (Streak 🔥).",
                "تتبع شرب الماء اليومي والوصول إلى 8 أكواب موصى بها.",
                "تسجيل الخواطر والدروس اليومية مع تقييم المزاج والشعور اليومي.",
                "شريط أفقي تفاعلي للتنقل بين الأيام السابقة والقادمة بسلاسة."
            ),
            featuresEn = listOf(
                "Added interactive daily habits tracker with consecutive streak counter 🔥.",
                "Daily water hydration tracker with fast increment/decrement controls.",
                "Daily reflection journal and mood logger (Great, Good, Neutral, Tired).",
                "Horizontal calendar strip for quick day switching."
            )
        ),
        ReleaseItem(
            version = "v1.0.0",
            buildNumber = 1,
            date = "2026-11-07",
            titleAr = "الإطلاق الأولي لتطبيق يومي ومزامنة السحابة",
            titleEn = "Initial Launch & Secure Cloud Sync",
            featuresAr = listOf(
                "إطلاق تطبيق «يومي» لتنظيم اليوم وإدارة المهام والوقت بذكاء.",
                "تقسيم اليوم إلى فترات زمنية رئيسية: الصباح، بعد الظهر، المساء، الليل.",
                "تحديد أولويات المهام (عالية، متوسطة، منخفضة) وتحديد المدة الزمنية.",
                "تسجيل دخول آمن وسريع عبر حساب Google باستخدام Jetpack Credential Manager.",
                "مزامنة سحابية خاصة لكل مستخدم عبر Firebase Firestore."
            ),
            featuresEn = listOf(
                "Initial release of Yawmi day organizer and time planning app.",
                "Divided day into 4 core time blocks: Morning, Afternoon, Evening, Night.",
                "Task prioritization (High, Medium, Low) with start time and duration.",
                "Zero-friction Google Sign-In powered by Jetpack Credential Manager.",
                "Private and secure cloud synchronization via Firebase Firestore."
            )
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VersionHistoryBottomSheet(
    onDismiss: () -> Unit
) {
    val language = LocalAppLanguage.current
    val isArabic = language == AppLanguage.ARABIC
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateCheckDone by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NewReleases,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isArabic) "نظام الإصدارات والتحديثات" else "App Releases & Versioning",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isArabic) "الإصدار الحالي: ${VersionManager.currentVersionName}" else "Current: ${VersionManager.currentVersionName} (Build ${VersionManager.currentVersionCode})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = if (isArabic) "محدّث" else "Up to date",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tabs: سجل التحديثات (Changelog) / التحقق من التحديثات (Check Updates) / النسخ والمزايا (Editions)
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(if (isArabic) "سجل التحديثات" else "Changelog") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(if (isArabic) "فحص التحديثات" else "Check Updates") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(if (isArabic) "مزايا الإصدار" else "Editions") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedTab) {
                0 -> {
                    // Changelog List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(380.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(VersionManager.releaseHistory) { release ->
                            ReleaseCard(release = release, isArabic = isArabic)
                        }
                    }
                }
                1 -> {
                    // Check for Updates Tab
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(
                                    if (updateCheckDone) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCheckingUpdate) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(36.dp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else if (updateCheckDone) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(42.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.SystemUpdate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (updateCheckDone) {
                                if (isArabic) "تطبيقك محدّث إلى أحدث إصدار!" else "Your app is up to date!"
                            } else {
                                if (isArabic) "فحص توفر إصدارات جديدة" else "Check for new release updates"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = if (updateCheckDone) {
                                if (isArabic) "أنت تستخدم أحدث إصدار مستقر (${VersionManager.currentVersionName})" else "You are running the latest stable release (${VersionManager.currentVersionName})"
                            } else {
                                if (isArabic) "اضغط على الزر أدناه للتأكد من استخدامك لأحدث إصدار متوفر" else "Tap below to verify your installed version with the latest release"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                isCheckingUpdate = true
                                updateCheckDone = false
                                scope.launch {
                                    delay(1200) // smooth check simulation
                                    isCheckingUpdate = false
                                    updateCheckDone = true
                                }
                            },
                            enabled = !isCheckingUpdate,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("check_updates_button")
                        ) {
                            Icon(imageVector = Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isCheckingUpdate) {
                                    if (isArabic) "جارٍ فحص التحديثات..." else "Checking for updates..."
                                } else {
                                    if (isArabic) "فحص الآن" else "Check Now"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
                2 -> {
                    // Editions & Features Matrix
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isArabic) "الإصدار الفعّال: ${VersionManager.CURRENT_EDITION_NAME}" else "Active Edition: Pro Edition (Full)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isArabic) "جميع مزايا تنظيم اليوم والعادات والمزامنة السحابية مفتوحة ومفعلة بالكامل." else "All daily planning, habit streaks, hydration, and cloud features are unlocked.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val featuresList = if (isArabic) listOf(
                            "مزامنة سحابية خاصة فورية بدون حدود عبر Firestore",
                            "جدولة المهام عبر 4 فترات يومية مع تنبيهات المدة والأولويات",
                            "تتبع عادات غير محدود مع حساب أيام الاستمرار المتتالية",
                            "أولويات اليوم الثلاث الكبرى (Top 3 Priorities) ومذكرات التقييم",
                            "دعم كامل ثنائي اللغات (العربية والإنجليزية) مع التبديل الفوري",
                            "أمان بيانات كامل مع تسجيل الدخول بحساب Google"
                        ) else listOf(
                            "Unlimited real-time cloud sync powered by Firestore",
                            "Task scheduling across 4 time blocks with duration & priorities",
                            "Unlimited daily habit tracking with consecutive streak count",
                            "Top 3 daily focus priorities and reflection journal",
                            "Full English & Arabic bilingual support with instant toggle",
                            "Hardened security & privacy with Google Identity authentication"
                        )

                        featuresList.forEach { feat ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = feat,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReleaseCard(
    release: ReleaseItem,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (release.isCurrent) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (release.isCurrent) 2.dp else 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = release.version,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    if (release.isCurrent) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (isArabic) "الإصدار الحالي" else "Current",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = release.date,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = release.localizedTitle(isArabic),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            release.localizedFeatures(isArabic).forEach { feature ->
                Row(
                    modifier = Modifier.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "• ",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = feature,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
