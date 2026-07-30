package com.minra.ui

import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.minra.data.AzkarEntity
import com.minra.receiver.ReminderScheduler
import com.minra.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    viewModel: AzkarViewModel,
    modifier: Modifier = Modifier,
    isExpandedScreen: Boolean = false // Adaptive window class supporting tablets
) {
    val currentLang by viewModel.currentLanguage.collectAsState()
    val azkars by viewModel.azkarList.collectAsState()
    val allAzkars by viewModel.allAzkarList.collectAsState()
    val selectedCat by viewModel.selectedCategory.collectAsState()
    val syncState by viewModel.syncState.collectAsState()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    var activeTab by remember { mutableStateOf("daily") } // "daily", "custom", "devotion", "settings"
    var showAddDialog by remember { mutableStateOf(false) }

    // Multi-Language Helper translate
    val t: (String) -> String = { token -> Localization.translate(currentLang, token) }

    // Layout Root
    Box(modifier = modifier.fillMaxSize()) {
        ModernBackground()

        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            // TAB-SELECTORS: Left side NavigationRail for Tablet/Expanded Screen
        if (isExpandedScreen) {
            val isDark = when(viewModel.themeMode.collectAsState().value) { "dark" -> true; "light" -> false; else -> androidx.compose.foundation.isSystemInDarkTheme() }
            val railItemColors = NavigationRailItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                indicatorColor = MaterialTheme.colorScheme.primary
            )
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.testTag("app_navigation_rail")
            ) {
                Spacer(Modifier.height(16.dp))
                Icon(
                    imageVector = Icons.Rounded.Brightness3,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.height(32.dp))

                NavigationRailItem(
                    selected = activeTab == "daily",
                    onClick = { activeTab = "daily" },
                    icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null) },
                    label = { Text(t("tab_daily")) },
                    colors = railItemColors,
                    modifier = Modifier.testTag("rail_tab_daily")
                )
                NavigationRailItem(
                    selected = activeTab == "custom",
                    onClick = { activeTab = "custom" },
                    icon = { Icon(Icons.Rounded.Star, contentDescription = null) },
                    label = { Text(t("tab_custom")) },
                    colors = railItemColors,
                    modifier = Modifier.testTag("rail_tab_custom")
                )
                NavigationRailItem(
                    selected = activeTab == "prayer",
                    onClick = { activeTab = "prayer" },
                    icon = { Icon(Icons.Rounded.AccessTime, contentDescription = null) },
                    label = { Text(t("tab_prayer")) },
                    colors = railItemColors,
                    modifier = Modifier.testTag("rail_tab_prayer")
                )
                NavigationRailItem(
                    selected = activeTab == "devotion",
                    onClick = { activeTab = "devotion" },
                    icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                    label = { Text(t("tab_devotion")) },
                    colors = railItemColors,
                    modifier = Modifier.testTag("rail_tab_devotion")
                )
                NavigationRailItem(
                    selected = activeTab == "settings",
                    onClick = { activeTab = "settings" },
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    label = { Text(t("tab_settings")) },
                    colors = railItemColors,
                    modifier = Modifier.testTag("rail_tab_settings")
                )
            }
        }

        // Screen Body Scaffolding
        Scaffold(
            bottomBar = {
                // Adaptive Bottom navigation for Compact Screens/Phones
                if (!isExpandedScreen) {
                    val isDarkNav = when(viewModel.themeMode.collectAsState().value) { "dark" -> true; "light" -> false; else -> androidx.compose.foundation.isSystemInDarkTheme() }
                    val navBarItemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp,
                        modifier = Modifier.testTag("app_bottom_bar")
                    ) {
                        NavigationBarItem(
                            selected = activeTab == "daily",
                            onClick = { activeTab = "daily" },
                            icon = { Icon(if (activeTab == "daily") Icons.Rounded.MenuBook else Icons.Rounded.MenuBook, contentDescription = t("tab_daily")) },
                            label = { Text(t("tab_daily"), fontSize = 11.sp) },
                            colors = navBarItemColors,
                            modifier = Modifier.testTag("bottom_tab_daily")
                        )
                        NavigationBarItem(
                            selected = activeTab == "custom",
                            onClick = { activeTab = "custom" },
                            icon = { Icon(if (activeTab == "custom") Icons.Rounded.AutoAwesome else Icons.Rounded.AutoAwesome, contentDescription = t("tab_custom")) },
                            label = { Text(t("tab_custom"), fontSize = 11.sp) },
                            colors = navBarItemColors,
                            modifier = Modifier.testTag("bottom_tab_custom")
                        )
                        NavigationBarItem(
                            selected = activeTab == "prayer",
                            onClick = { activeTab = "prayer" },
                            icon = { Icon(if (activeTab == "prayer") Icons.Rounded.AccessTime else Icons.Rounded.AccessTime, contentDescription = t("tab_prayer")) },
                            label = { Text(t("tab_prayer"), fontSize = 11.sp) },
                            colors = navBarItemColors,
                            modifier = Modifier.testTag("bottom_tab_prayer")
                        )
                        NavigationBarItem(
                            selected = activeTab == "devotion",
                            onClick = { activeTab = "devotion" },
                            icon = { Icon(if (activeTab == "devotion") Icons.Rounded.AutoAwesome else Icons.Rounded.AutoAwesome, contentDescription = t("tab_devotion")) },
                            label = { Text(t("tab_devotion"), fontSize = 11.sp) },
                            colors = navBarItemColors,
                            modifier = Modifier.testTag("bottom_tab_devotion")
                        )
                        NavigationBarItem(
                            selected = activeTab == "settings",
                            onClick = { activeTab = "settings" },
                            icon = { Icon(if (activeTab == "settings") Icons.Rounded.Settings else Icons.Rounded.Settings, contentDescription = t("tab_settings")) },
                            label = { Text(t("tab_settings"), fontSize = 11.sp) },
                            colors = navBarItemColors,
                            modifier = Modifier.testTag("bottom_tab_settings")
                        )
                    }
                }
            },
            floatingActionButton = {
                // Add Custom Azkar button (only matches if we are on Custom list)
                if (activeTab == "custom") {
                    ExtendedFloatingActionButton(
                        onClick = { showAddDialog = true },
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text(t("btn_add")) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .testTag("fab_add_custom")
                    )
                }
            },
            containerColor = Color.Transparent,
            modifier = Modifier.weight(1f)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
            ) {
                // Header & Body switcher
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp)
                        .align(Alignment.TopCenter)
                ) {
                    HeaderSection(currentLang, t("app_title"), viewModel)

                    Spacer(Modifier.height(12.dp))

                    // Dynamic Screen Content view switcher with fade animations
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                        },
                        label = "content_transition",
                        modifier = Modifier.weight(1f)
                    ) { tab ->
                        when (tab) {
                            "daily" -> DailyAzkarTab(viewModel, azkars, selectedCat, t)
                            "custom" -> CustomAzkarTab(viewModel, allAzkars, t)
                            "prayer" -> PrayerTimesTab(viewModel, t)
                            "devotion" -> DevotionTab(viewModel, t)
                            "settings" -> SettingsTab(viewModel, currentLang, t)
                        }
                    }
                }
            }
        }
    }
    } // End of Box

    // New/Add custom items Dialogue
    if (showAddDialog) {
        AddEditAzkarDialog(
            isEdit = false,
            onDismiss = { showAddDialog = false },
            onSave = { arStr, kuStr, enStr, numTarget ->
                viewModel.addCustomAzkar(arStr, kuStr, enStr, numTarget)
                showAddDialog = false
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            t = t
        )
    }
}

// ---------------------- SUB VIEWS ----------------------

@Composable
fun HeaderSection(lang: String, appTitle: String, viewModel: AzkarViewModel) {
    val isDark = when(viewModel.themeMode.collectAsState().value) { "dark" -> true; "light" -> false; else -> androidx.compose.foundation.isSystemInDarkTheme() }
    val brushColor = if (isDark) {
        Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary))
    } else {
        Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 16.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Brightness3, // Crescent symbol representation
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                val fontFamHeader = com.minra.ui.theme.LocalAppFontFamily.current
                Text(
                    text = appTitle,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        fontFamily = if (fontFamHeader == "amiri") FontFamily.Serif else FontFamily.Default,
                        brush = brushColor
                    ),
                    modifier = Modifier.testTag("app_title_text")
                )
            }
            Text(
                text = "يادکەرەوە • Remembrance Tracker",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            )
        }

        // Inline language switcher quick-triggers
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            listOf("ku", "ar", "en").forEach { item ->
                val active = item == lang
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { viewModel.changeLanguage(item) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("quicklang_$item")
                ) {
                    Text(
                        text = item.uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun DailyAzkarTab(
    viewModel: AzkarViewModel,
    azkars: List<AzkarEntity>,
    selectedCategory: String,
    t: (String) -> String
) {
    val itemsToShow = remember(azkars) { azkars.filter { it.category != "custom" } }
    val feedbackProfile by viewModel.tasbihFeedbackProfile.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Scrollable Tabbed Category Selection bar
        val categories = listOf("all", "morning", "evening", "prayer", "sleep")
        val selectedIndex = categories.indexOf(selectedCategory).coerceAtLeast(0)

        ScrollableTabRow(
            selectedTabIndex = selectedIndex,
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            divider = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .testTag("daily_categories_tabs")
        ) {
            categories.forEachIndexed { index, cat ->
                val active = index == selectedIndex
                Tab(
                    selected = active,
                    onClick = { viewModel.selectCategory(cat) },
                    modifier = Modifier.testTag("tab_$cat"),
                    text = {
                        Text(
                            text = when (cat) {
                                "all" -> t("cat_all")
                                "morning" -> t("cat_morning")
                                "evening" -> t("cat_evening")
                                "prayer" -> t("cat_prayer")
                                else -> t("cat_sleep")
                            },
                            fontSize = 14.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                )
            }
        }

        if (itemsToShow.isEmpty()) {
            EmptyStateView(t("empty_list"))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("daily_azkar_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(itemsToShow, key = { it.id }) { azkar ->
                    val currentlyPlayingId by viewModel.currentlyPlayingAzkarId.collectAsState()
                    AzkarCard(
                        azkar = azkar,
                        onIncrement = { viewModel.incrementCount(azkar, it) },
                        onDecrement = { viewModel.decrementCount(azkar) },
                        onReset = { viewModel.resetItemCount(azkar) },
                        onFavoriteToggle = { viewModel.toggleFavorite(azkar) },
                        currentLanguage = viewModel.prefs.selectedLanguage,
                        feedbackProfile = feedbackProfile,
                        currentlyPlayingId = currentlyPlayingId,
                        onSpeakToggle = { viewModel.toggleSpeakAzkar(azkar.id, azkar.textAr) },
                        t = t
                    )
                }
            }
        }
    }
}

@Composable
fun CustomAzkarTab(
    viewModel: AzkarViewModel,
    azkars: List<AzkarEntity>,
    t: (String) -> String
) {
    val itemsToShow = remember(azkars) { azkars.filter { it.category == "custom" } }
    val feedbackProfile by viewModel.tasbihFeedbackProfile.collectAsState()
    var editItem by remember { mutableStateOf<AzkarEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        if (itemsToShow.isEmpty()) {
            EmptyStateView(t("empty_list"))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("custom_azkar_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(itemsToShow, key = { it.id }) { azkar ->
                    val currentlyPlayingId by viewModel.currentlyPlayingAzkarId.collectAsState()
                    AzkarCard(
                        azkar = azkar,
                        onIncrement = { viewModel.incrementCount(azkar, it) },
                        onDecrement = { viewModel.decrementCount(azkar) },
                        onReset = { viewModel.resetItemCount(azkar) },
                        onFavoriteToggle = { viewModel.toggleFavorite(azkar) },
                        currentLanguage = viewModel.prefs.selectedLanguage,
                        isCustom = true,
                        onEdit = { editItem = azkar },
                        onDelete = { viewModel.deleteAzkar(azkar) },
                        feedbackProfile = feedbackProfile,
                        currentlyPlayingId = currentlyPlayingId,
                        onSpeakToggle = { viewModel.toggleSpeakAzkar(azkar.id, azkar.textAr) },
                        t = t
                    )
                }
            }
        }
    }

    if (editItem != null) {
        AddEditAzkarDialog(
            isEdit = true,
            existingAzkar = editItem,
            onDismiss = { editItem = null },
            onSave = { ar, ku, en, target ->
                editItem?.let {
                    viewModel.updateCustomAzkar(
                        it.copy(
                            textAr = ar,
                            textKu = ku,
                            textEn = en,
                            targetCount = target
                        )
                    )
                }
                editItem = null
            },
            t = t
        )
    }
}

@Composable
fun CloudSyncTab(
    viewModel: AzkarViewModel,
    syncState: SyncUiState,
    lang: String,
    t: (String) -> String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sync_tab_root")
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.CloudSync,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(90.dp)
        )
        Spacer(Modifier.height(16.dp))

        Text(
            text = t("sync_title"),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center
        )
        Text(
            text = t("sync_subtitle"),
            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(Modifier.height(28.dp))

        // Travel Network indicator
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = t("sync_offline_mode"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // State Machine rendering for visual feedback
        when (syncState) {
            is SyncUiState.Idle -> {
                Button(
                    onClick = { viewModel.launchCloudSync() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("btn_sync_database")
                ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(t("sync_btn"), fontWeight = FontWeight.Bold)
                }
            }
            is SyncUiState.Syncing -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                    Text(t("sync_running"), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            }
            is SyncUiState.Success -> {
                val isDarkCard = when(viewModel.themeMode.collectAsState().value) { "dark" -> true; "light" -> false; else -> androidx.compose.foundation.isSystemInDarkTheme() }
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkCard) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isDarkCard) Color(0x3DFFFFFF) else Color(0x1F000000)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sync_success_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(t("sync_success"), fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))

                        Spacer(Modifier.height(12.dp))

                        // Render code to write on travel device
                        Text(t("sync_desc"), fontSize = 11.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = syncState.code,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("sync_recovery_code")
                        )

                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(t("sync_meta_count"), fontSize = 11.sp)
                            Text("${syncState.count}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(t("sync_meta_speed"), fontSize = 11.sp)
                            Text("${syncState.duration} ms", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Spacer(Modifier.height(16.dp))
                        TextButton(onClick = { viewModel.dismissSyncState() }) {
                            Text("OK")
                        }
                    }
                }
            }
            is SyncUiState.Error -> {
                val isDarkCard = when(viewModel.themeMode.collectAsState().value) { "dark" -> true; "light" -> false; else -> androidx.compose.foundation.isSystemInDarkTheme() }
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkCard) Color(0x28FF0000) else MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isDarkCard) Color(0x3DFF0000) else Color(0x1FFF0000)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(syncState.message, color = MaterialTheme.colorScheme.onErrorContainer, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { viewModel.launchCloudSync() }) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsTab(
    viewModel: AzkarViewModel,
    lang: String,
    t: (String) -> String
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val activeTheme by viewModel.themeMode.collectAsState()
    val isBioEnabled by viewModel.isBiometricEnabled.collectAsState()

    var morningReminder by remember { mutableStateOf(viewModel.prefs.isMorningReminderEnabled) }
    var eveningReminder by remember { mutableStateOf(viewModel.prefs.isEveningReminderEnabled) }
    var morningTime by remember { mutableStateOf(viewModel.prefs.morningReminderTime) }
    var eveningTime by remember { mutableStateOf(viewModel.prefs.eveningReminderTime) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_tab_root"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp)
    ) {
        item {
            Text(t("settings_title"), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        }

        // Language Select card
        item {
            LanguageSelectionCard(
                currentLang = lang,
                onLanguageChange = { viewModel.changeLanguage(it) },
                title = t("settings_lang")
            )
        }

        // Theme Select card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(t("settings_theme"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))

                    listOf(
                        "system" to t("settings_theme_system"),
                        "dark" to t("settings_theme_dark"),
                        "light" to t("settings_theme_light")
                    ).forEach { (mode, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.changeTheme(mode) }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = activeTheme == mode,
                                onClick = { viewModel.changeTheme(mode) },
                                modifier = Modifier.testTag("theme_radio_$mode")
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(label)
                        }
                    }
                }
            }
        }

        // Biometrics Security Toggle Card
        item {
            val biometricSupported = remember { BiometricHelper.isBiometricAvailable(context) }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(t("settings_biometrics_toggle"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (biometricSupported) t("settings_biometrics_desc") else "Biometrics not supported on this device lock screen",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                        Switch(
                            checked = isBioEnabled,
                            onCheckedChange = { enabled ->
                                viewModel.toggleBiometric(enabled)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            enabled = biometricSupported,
                            modifier = Modifier.testTag("toggle_biometrics")
                        )
                    }
                }
            }
        }

        // Real-Time Notification Alarms Schedule
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(t("settings_notifications_title"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))

                    // Morning time schedule
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(t("settings_morning_reminder"), fontWeight = FontWeight.Medium)
                            Text(
                                text = "Daily trigger at $morningTime",
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .clickable {
                                        showTimePicker(context, morningTime) { finalTime ->
                                            morningTime = finalTime
                                            viewModel.prefs.morningReminderTime = finalTime
                                            ReminderScheduler.scheduleAllReminders(context)
                                        }
                                    }
                                    .testTag("lbl_morning_time"),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Switch(
                            checked = morningReminder,
                            onCheckedChange = {
                                morningReminder = it
                                viewModel.prefs.isMorningReminderEnabled = it
                                ReminderScheduler.scheduleAllReminders(context)
                            },
                            modifier = Modifier.testTag("toggle_morning_reminder")
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    Spacer(Modifier.height(16.dp))

                    // Evening time schedule
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(t("settings_evening_reminder"), fontWeight = FontWeight.Medium)
                            Text(
                                text = "Daily trigger at $eveningTime",
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .clickable {
                                        showTimePicker(context, eveningTime) { finalTime ->
                                            eveningTime = finalTime
                                            viewModel.prefs.eveningReminderTime = finalTime
                                            ReminderScheduler.scheduleAllReminders(context)
                                        }
                                    }
                                    .testTag("lbl_evening_time"),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Switch(
                            checked = eveningReminder,
                            onCheckedChange = {
                                eveningReminder = it
                                viewModel.prefs.isEveningReminderEnabled = it
                                ReminderScheduler.scheduleAllReminders(context)
                            },
                            modifier = Modifier.testTag("toggle_evening_reminder")
                        )
                    }
                }
            }
        }

        // Action Toggles: Daily clear counters
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(t("settings_reset_all"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = {
                            viewModel.resetAllDailyProgress()
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_reset_daily_stats")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(t("settings_reset_btn"))
                    }
                }
            }
        }

        // Integrated Cloud Sync backup & restore block inside Settings tab!
        item {
            val syncState by viewModel.syncState.collectAsState()
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(t("sync_title"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = t("sync_subtitle"),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.height(12.dp))

                    when (val state = syncState) {
                        is SyncUiState.Idle -> {
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.launchCloudSync()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.CloudSync, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(t("sync_btn"))
                            }
                        }
                        is SyncUiState.Syncing -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(t("sync_running"), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        is SyncUiState.Success -> {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32))
                                    Spacer(Modifier.width(8.dp))
                                    Text(t("sync_success"), fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = state.code,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                    color = MaterialTheme.colorScheme.secondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = { viewModel.dismissSyncState() },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Dismiss")
                                }
                            }
                        }
                        is SyncUiState.Error -> {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(state.message, color = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = { viewModel.launchCloudSync() },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------- GENERIC COMPONENTS ----------------------

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AzkarCard(
    azkar: AzkarEntity,
    onIncrement: (() -> Unit) -> Unit,
    onDecrement: () -> Unit,
    onReset: () -> Unit,
    onFavoriteToggle: () -> Unit,
    currentLanguage: String,
    isCustom: Boolean = false,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    feedbackProfile: String = "classic",
    currentlyPlayingId: Int? = null,
    onSpeakToggle: (() -> Unit)? = null,
    t: (String) -> String
) {
    var expandedActionMenu by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val arcPrimaryColor = MaterialTheme.colorScheme.primary

    val triggerHaptic = {
        when (feedbackProfile) {
            "classic" -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            "subtle" -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            "heartbeat" -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            else -> {}
        }
    }

    // Detect the appropriate active language and translations
    val localizedMainText = when (currentLanguage) {
        "ku" -> azkar.textKu.ifEmpty { azkar.textAr }
        "en" -> azkar.textEn.ifEmpty { azkar.textAr }
        else -> azkar.textAr
    }

    val translationText = when (currentLanguage) {
        "ku" -> azkar.translationKu
        "en" -> azkar.translationEn
        else -> azkar.translationAr
    }

    // Modern card background
    val fraction = if (azkar.targetCount > 0) azkar.currentCount.toFloat() / azkar.targetCount else 0f
    val isCompleted = azkar.currentCount >= azkar.targetCount

    val bgModifier = if (isCompleted) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
    } else {
        MaterialTheme.colorScheme.surface
    }

    val cardBorderColor = if (isCompleted) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.03f)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = bgModifier),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isCompleted) 0.dp else 4.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = cardBorderColor
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(
                onClick = {
                    onIncrement {
                        triggerHaptic()
                    }
                    triggerHaptic()
                },
                onLongClick = {
                    expandedActionMenu = true
                    triggerHaptic()
                }
            )
            .testTag("azkar_card_${azkar.id}")
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            // Card visual top label & Favorite icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val iconTheme = when (azkar.category) {
                        "morning" -> Icons.Rounded.WbSunny to Color(0xFFFFA000)
                        "evening" -> Icons.Rounded.Brightness3 to Color(0xFF7986CB)
                        "sleep" -> Icons.Rounded.Bedtime to Color(0xFF64B5F6)
                        else -> Icons.Rounded.BookmarkBorder to MaterialTheme.colorScheme.primary
                    }
                    Icon(
                        imageVector = iconTheme.first,
                        contentDescription = null,
                        tint = iconTheme.second,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = azkar.category.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onSpeakToggle != null) {
                        val isPlayingThis = currentlyPlayingId == azkar.id
                        IconButton(
                            onClick = onSpeakToggle,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlayingThis) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeMute,
                                contentDescription = "Listen to Azkar",
                                tint = if (isPlayingThis) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                    }

                    IconButton(
                        onClick = onFavoriteToggle,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (azkar.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = t("favorites"),
                            tint = if (azkar.favorite) Color.Red else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (isCustom) {
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = { expandedActionMenu = true }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Original Arabic text
            val fontSizeMultiplier = com.minra.ui.theme.LocalAppFontSize.current
            val fontFam = com.minra.ui.theme.LocalAppFontFamily.current
            Text(
                text = azkar.textAr,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = (20 * fontSizeMultiplier).sp,
                    lineHeight = (32 * fontSizeMultiplier).sp,
                    fontFamily = if (fontFam == "amiri") FontFamily.Serif else FontFamily.Default,
                    textDirection = androidx.compose.ui.text.style.TextDirection.Rtl
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                textAlign = TextAlign.Right
            )

            // Kurdish translation display (if available)
            val showKurdish = azkar.textKu.isNotEmpty() || azkar.translationKu.isNotEmpty()
            if (showKurdish) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "کوردی",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontSize = 9.sp
                            )
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        if (azkar.textKu.isNotEmpty()) {
                            Text(
                                text = azkar.textKu,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                    textDirection = androidx.compose.ui.text.style.TextDirection.Rtl
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (azkar.translationKu.isNotEmpty() && azkar.translationKu != azkar.textKu) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = azkar.translationKu,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                                    textDirection = androidx.compose.ui.text.style.TextDirection.Rtl
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // English translation display (if available)
            val showEnglish = azkar.translationEn.isNotEmpty()
            if (showEnglish) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ENG",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                fontSize = 9.sp
                            )
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = azkar.translationEn,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Counter status & controllers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Progress stats with Tap-to-Increment interactive Digital Counter
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .clickable {
                                onIncrement { triggerHaptic() }
                                triggerHaptic()
                            }
                            .drawBehind {
                                val strokeWidth = 4.dp.toPx()
                                drawCircle(
                                    color = Color.LightGray.copy(alpha = 0.2f),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
                                )
                                drawArc(
                                    color = if (isCompleted) Color(0xFF2E7D32) else arcPrimaryColor,
                                    startAngle = -90f,
                                    sweepAngle = fraction * 360f,
                                    useCenter = false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${azkar.currentCount}",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = if (isCompleted) Color(0xFF2E7D32) else arcPrimaryColor
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "${t("counter_target")}: ${azkar.targetCount}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        androidx.compose.animation.AnimatedVisibility(visible = isCompleted) {
                            Text(
                                text = "COMPLETE ✓",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                }

                // Increment/decrement triggers
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = onDecrement,
                        modifier = Modifier.size(36.dp),
                        enabled = azkar.currentCount > 0,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "-", modifier = Modifier.size(16.dp))
                    }

                    FilledIconButton(
                        onClick = {
                            onIncrement { triggerHaptic() }
                            triggerHaptic()
                        },
                        modifier = Modifier
                            .height(36.dp)
                            .width(64.dp)
                            .testTag("inc_btn_${azkar.id}"),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (isCompleted) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "+")
                    }
                }
            }
        }
    }

    // Action Dropdown inside Context menu click
    if (expandedActionMenu) {
        DropdownMenu(
            expanded = expandedActionMenu,
            onDismissRequest = { expandedActionMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("Reset Item") },
                onClick = {
                    onReset()
                    expandedActionMenu = false
                },
                leadingIcon = { Icon(Icons.Rounded.RestartAlt, contentDescription = null) }
            )
            if (isCustom && onEdit != null) {
                DropdownMenuItem(
                    text = { Text("Edit") },
                    onClick = {
                        onEdit()
                        expandedActionMenu = false
                    },
                    leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) }
                )
            }
            if (isCustom && onDelete != null) {
                DropdownMenuItem(
                    text = { Text("Delete", color = Color.Red) },
                    onClick = {
                        onDelete()
                        expandedActionMenu = false
                    },
                    leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = Color.Red) }
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(message: String) {
    androidx.compose.animation.AnimatedVisibility(visible = true, enter = androidx.compose.animation.fadeIn(), exit = androidx.compose.animation.fadeOut()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .testTag("empty_state"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                modifier = Modifier.size(100.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

// Dialog Component for Adding or Editing Azkars
@Composable
fun AddEditAzkarDialog(
    isEdit: Boolean,
    existingAzkar: AzkarEntity? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int) -> Unit,
    t: (String) -> String
) {
    var textAr by remember { mutableStateOf(existingAzkar?.textAr ?: "") }
    var textKu by remember { mutableStateOf(existingAzkar?.textKu ?: "") }
    var textEn by remember { mutableStateOf(existingAzkar?.textEn ?: "") }
    var target by remember { mutableStateOf(existingAzkar?.targetCount ?: 3) }
    var errorText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("add_edit_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isEdit) t("dialog_edit_title") else t("dialog_add_title"),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )

                // Input field for Arabic Main text
                OutlinedTextField(
                    value = textAr,
                    onValueChange = { textAr = it },
                    label = { Text(t("dialog_text_ar")) },
                    textStyle = androidx.compose.ui.text.TextStyle(textDirection = TextDirection.Rtl),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_text_ar")
                )

                // Input field for Kurdish Translation
                OutlinedTextField(
                    value = textKu,
                    onValueChange = { textKu = it },
                    label = { Text(t("dialog_text_ku")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_text_ku")
                )

                // Target Counter selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(t("dialog_target"), fontWeight = FontWeight.Bold)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(3, 7, 33, 100).forEach { marker ->
                            Button(
                                onClick = { target = marker },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (target == marker) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = if (target == marker) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("$marker", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Custom limit text field
                OutlinedTextField(
                    value = target.toString(),
                    onValueChange = { target = it.toIntOrNull() ?: 1 },
                    label = { Text("Custom repetition limit") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_custom_target")
                )

                if (errorText.isNotEmpty()) {
                    Text(errorText, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                Spacer(Modifier.height(8.dp))

                // Triggers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(t("cancel"))
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (textAr.trim().isEmpty()) {
                                errorText = t("dialog_empty_error")
                            } else {
                                onSave(textAr, textKu, textEn, target)
                            }
                        },
                        modifier = Modifier.testTag("dialog_save_btn")
                    ) {
                        Text(t("settings_save"))
                    }
                }
            }
        }
    }
}

// Local helper to launch simple time pickers
private fun showTimePicker(context: Context, currentTime: String, onTimeSelected: (String) -> Unit) {
    val parts = currentTime.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: 6
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

    TimePickerDialog(
        context,
        { _, h, m ->
            val formatted = String.format("%02d:%02d", h, m)
            onTimeSelected(formatted)
        },
        hour,
        minute,
        true
    ).show()
}

@Composable
fun LanguageSelectionCard(
    currentLang: String,
    onLanguageChange: (String) -> Unit,
    title: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))

            listOf("ku" to "Kurdî (Sorani)", "ar" to "العربية (Arabic)", "en" to "English").forEach { (code, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLanguageChange(code) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = currentLang == code,
                        onClick = { onLanguageChange(code) },
                        modifier = Modifier.testTag("lang_radio_$code")
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(label, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
