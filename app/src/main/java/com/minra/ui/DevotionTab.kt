package com.minra.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minra.data.NamesOfAllah
import com.minra.data.NameOfAllah
import com.minra.data.Surah
import com.minra.data.QuranData
import com.minra.data.MergedAyah
import com.minra.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.ceil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevotionTab(
    viewModel: AzkarViewModel,
    t: (String) -> String
) {
    val haptic = LocalHapticFeedback.current
    val currentLang by viewModel.currentLanguage.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val isDark = when(themeMode) { "dark" -> true; "light" -> false; else -> androidx.compose.foundation.isSystemInDarkTheme() }

    // Sub-tab selection: "quran", "ai", "names", "feedback"
    var devotionSubTab by remember { mutableStateOf("quran") } 
    val selectedSurah by viewModel.selectedQuranSurah.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("devotion_tab_root"),
    ) {
        // If a Surah is selected to be read, display the Quran Reading UI. Otherwise, show the Index subtabs.
        if (selectedSurah != null) {
            QuranReadingView(
                viewModel = viewModel,
                surah = selectedSurah!!,
                lang = currentLang,
                isDark = isDark,
                haptic = haptic,
                onBack = {
                    viewModel.selectSurah(null)
                },
                onExplainInAi = { verseText, arabicText, verseNum ->
                    // Switch tab to AI and insert explanation prompt automatically
                    devotionSubTab = "ai"
                    viewModel.selectSurah(null)
                    val promptText = when (currentLang) {
                        "ku" -> "تکایە تەفسیری ئەم ئایەتەم بۆ بکە لە سووڕەتی ${selectedSurah!!.englishName} ئایەتی $verseNum:\n\n$arabicText\n\nماناکەی: $verseText\n\nچ وانەیەک یان ئامۆژگارییەکی ڕۆحی لێ فێر دەبین بۆ ژیانی بڕوادار؟ پێم بڵێ."
                        "ar" -> "أرجو تفسير وتوضيح الحكمة والمعنى الروحي والدروس والعبر من هذه الآية الكريمة من سورة ${selectedSurah!!.englishName} آية $verseNum:\n\n$arabicText"
                        else -> "Please explain the spiritual context, translation and daily guidance from Surah ${selectedSurah!!.englishName} verse $verseNum which says:\n\nArabic: $arabicText\n\nKurdish Translation Details: $verseText"
                    }
                    viewModel.askRuhiAI(promptText)
                }
            )
        } else {
            // Segment switch buttons for index
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(
                        if (isDark) Color(0xFF141414) else Color(0xFFF3F3F3),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val tabs = listOf(
                    Triple("quran", Icons.Rounded.MenuBook, if (currentLang == "ku") "قورئان" else if (currentLang == "ar") "القرآن الكريم" else "Quran"),
                    Triple("ai", Icons.Rounded.Psychology, if (currentLang == "ku") "روحی AI" else if (currentLang == "ar") "المعلم الذكي" else "Ruhi AI"),
                    Triple("names", Icons.Rounded.AutoAwesome, if (currentLang == "ku") "ناوە جوانەکان" else if (currentLang == "ar") "أسماء الله" else "99 Names"),
                    Triple("feedback", Icons.Rounded.TouchApp, if (currentLang == "ku") "لەرینەوە" else if (currentLang == "ar") "الاهتزاز" else "Haptics")
                )

                tabs.forEach { (subId, icon, label) ->
                    val active = devotionSubTab == subId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (active) MaterialTheme.colorScheme.primary else Color.Transparent
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                devotionSubTab = subId
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Sub-tab switcher body
            AnimatedContent(
                targetState = devotionSubTab,
                label = "devotion_sub_tab_transition",
                modifier = Modifier.weight(1f)
            ) { currentSubTab ->
                when (currentSubTab) {
                    "quran" -> QuranSubSection(viewModel, currentLang, isDark, haptic)
                    "ai" -> RuhiAiSubSection(viewModel, currentLang, isDark, haptic)
                    "names" -> NamesSubSection(viewModel, currentLang, isDark, haptic)
                    "feedback" -> FeedbackSubSection(viewModel, currentLang, isDark, haptic)
                }
            }
        }
    }
}

// ==========================================
// QURAN INDEX SUBSECTION
// ==========================================
@Composable
fun QuranSubSection(
    viewModel: AzkarViewModel,
    lang: String,
    isDark: Boolean,
    haptic: androidx.compose.ui.hapticfeedback.HapticFeedback
) {
    val pagesRead by viewModel.khatmPagesRead.collectAsState()
    val targetDays by viewModel.khatmTargetDays.collectAsState()
    val bookmarkSurah by viewModel.khatmBookmarkSurah.collectAsState()
    val bookmarkVerse by viewModel.khatmBookmarkVerse.collectAsState()

    val currentPlaySurah by viewModel.currentPlaySurahNumber.collectAsState()
    val isPlayingQuran by viewModel.isPlayingQuran.collectAsState()

    var searchVal by remember { mutableStateOf("") }
    var trackerExpanded by remember { mutableStateOf(false) }

    val percentage = (pagesRead.toFloat() / 604f * 100).coerceAtMost(100f)
    val pagesRemaining = (604 - pagesRead).coerceAtLeast(0)
    val recommendedDailyRead = if (targetDays > 0) ceil(pagesRemaining.toFloat() / targetDays.toFloat()).toInt() else 20

    // Filter Surahs
    val filteredSurahs = remember(searchVal) {
        QuranData.surahs.filter {
            it.englishName.contains(searchVal, ignoreCase = true) ||
            it.name.contains(searchVal, ignoreCase = true) ||
            it.englishNameTranslation.contains(searchVal, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        QuranMediaPlayerPanel(viewModel, lang, isDark, haptic)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 72.dp)
        ) {
        // Collapsible Progress / Khatm tracker at top
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.dp, if (isDark) Color(0xFF262626) else Color(0xFFE5E5E5)),
                        RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF141414) else Color(0xFFFAFAFA)
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                trackerExpanded = !trackerExpanded
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        if (isDark) Color(0xFF2E2714) else Color(0xFFFFF9E3),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (lang == "ku") "ڕێژەی تەواوکراوی قورئانی پیرۆز" else if (lang == "ar") "ختم القرآن ومخطط التقدم" else "Noble Quran Khatm Tracker",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${String.format("%.1f%%", percentage)} - $pagesRead/604 ${if (lang == "ku") "لاپەڕە" else if (lang == "ar") "صفحة" else "pages"}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Icon(
                            imageVector = if (trackerExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AnimatedVisibility(visible = trackerExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            HorizontalDivider()
                            Spacer(Modifier.height(10.dp))

                            // Interactive log elements and settings
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = if (lang == "ku") "نیشانەی کۆتا خوێندنەوە" else if (lang == "ar") "موضع آخر قراءة" else "Your Reading Bookmark",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (bookmarkSurah.isEmpty() || bookmarkSurah == "None") "--" else "$bookmarkSurah (${if (lang == "ku") "ئایەت" else if (lang == "ar") "آية" else "Aya"} $bookmarkVerse)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (lang == "ku") "ڕۆژانە پێویستە" else if (lang == "ar") "المقدار اليومي المطللوب" else "Target Daily",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "$recommendedDailyRead ${if (lang == "ku") "لاپەڕە" else if (lang == "ar") "صفحة" else "pages"}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = if (lang == "ku") "تۆمارکردنی خێرای لاپەڕەی خوێندراو" else if (lang == "ar") "تسجيل قراءة سريع" else "Quick Reading Logger",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(2, 5, 10, 20).forEach { amt ->
                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            viewModel.updateKhatmPagesRead(pagesRead + amt)
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    ) {
                                        Text("+$amt p", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.updateKhatmPagesRead(0)
                                    viewModel.updateKhatmBookmark("None", 1)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text(
                                    text = if (lang == "ku") "سفرکردنەوەی پێشکەوتن" else if (lang == "ar") "إعادة ضبط الختمة" else "Reset Progress Indicators",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search Surah Field
        item {
            OutlinedTextField(
                value = searchVal,
                onValueChange = { searchVal = it },
                placeholder = { Text(if (lang == "ku") "گەڕان لە سورەتەکان..." else if (lang == "ar") "البحث في السور..." else "Search Chapters (Surahs)...") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                trailingIcon = if (searchVal.isNotEmpty()) {
                    { IconButton(onClick = { searchVal = "" }) { Icon(Icons.Rounded.Clear, null) } }
                } else null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFFFD700),
                    unfocusedBorderColor = if (isDark) Color(0xFF262626) else Color(0xFFCCCCCC)
                )
            )
        }

        // Surahs List Header Label
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (lang == "ku") "سورەتەکانی قورئان" else if (lang == "ar") "فهرس السور المباركة" else "Holy Quran Chapters",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${filteredSurahs.size} Surahs",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Render each filtered Surah item
        items(filteredSurahs.size) { index ->
            val surah = filteredSurahs[index]
            val isBookmarkedSurah = bookmarkSurah.equals(surah.englishName, ignoreCase = true)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.selectSurah(surah)
                    }
                    .border(
                        BorderStroke(
                            if (isBookmarkedSurah) 1.5.dp else 1.dp,
                            if (isBookmarkedSurah) Color(0xFFFFD700) else (if (isDark) Color(0xFF1E1E1F) else Color(0xFFEBEBEB))
                        ),
                        RoundedCornerShape(14.dp)
                    ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF111112) else Color(0xFFF9F9FB)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Index Badge
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(
                                if (isDark) Color(0xFF23252E) else Color(0xFFEFF1F8),
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = surah.number.toString(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (isDark) Color.White else Color.Black
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    // Left-Center: Recitation play trigger icon
                    val isThisSurahPlaying = currentPlaySurah == surah.number && isPlayingQuran
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.togglePlayQuran(surah.number)
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                if (isThisSurahPlaying) MaterialTheme.colorScheme.primaryContainer else (if (isDark) Color(0xFF2E240D) else Color(0xFFFFF9E6)),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = if (isThisSurahPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play Surah Recitation",
                            tint = if (isThisSurahPlaying) MaterialTheme.colorScheme.onPrimaryContainer else (if (isDark) Color(0xFFFFD700) else Color(0xFF8B6508)),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    // Center: Surah English label + Translation
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = surah.englishName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = "${surah.revelationType} • ${surah.numberOfAyahs} ayahs",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Right: Arabic designation
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isBookmarkedSurah) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(16.dp).padding(end = 4.dp)
                            )
                        }

                        Text(
                            text = surah.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = if (isDark) Color(0xFFFFD700) else Color(0xFF8B6508),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}
}

// ==========================================
// QURAN READING VIEW (INSIDE ACTIVE SURAH)
// ==========================================
@Composable
fun QuranReadingView(
    viewModel: AzkarViewModel,
    surah: Surah,
    lang: String,
    isDark: Boolean,
    haptic: androidx.compose.ui.hapticfeedback.HapticFeedback,
    onBack: () -> Unit,
    onExplainInAi: (String, String, Int) -> Unit
) {
    val loadState by viewModel.quranLoadState.collectAsState()
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    
    val currentPlayAyahAbsolute by viewModel.currentPlayAyahAbsolute.collectAsState()
    val isPlayingQuran by viewModel.isPlayingQuran.collectAsState()

    // Bottom sheets active selected verse
    var selectedVerseForBottom by remember { mutableStateOf<MergedAyah?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quran_reading_view")
    ) {
        // Flat modern visual top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = if (isDark) Color(0xFF1C1C1D) else Color(0xFFECECEC)
                )
            ) {
                Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = surah.englishName,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${surah.name} • ${surah.revelationType} • ${surah.numberOfAyahs} Verses",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    // Auto Bookmark first verse of Surah
                    viewModel.updateKhatmBookmark(surah.englishName, 1)
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = if (isDark) Color(0xFF1C1C1D) else Color(0xFFECECEC)
                )
            ) {
                Icon(Icons.Rounded.BookmarkBorder, contentDescription = "Bookmark", tint = Color(0xFFFFD700))
            }
        }

        Spacer(Modifier.height(10.dp))

        // Sticky player controls while reading
        QuranMediaPlayerPanel(viewModel, lang, isDark, haptic)

        Spacer(Modifier.height(6.dp))

        // State machine switch body
        Box(modifier = Modifier.weight(1f)) {
            when (val state = loadState) {
                is QuranUiState.Idle, is QuranUiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Color(0xFFFFD700))
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (lang == "ku") "بارکردنی سورەتی پیرۆز لە سێرڤەرەوە..." 
                                   else if (lang == "ar") "جارٍ تحميل السورة المباركة من خادم الوحي..." 
                                   else "Loading chapters with translations...",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                is QuranUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (lang == "ku") "داگرتن بێ هێڵ لەکارکەوت. تکایە هێڵی خۆت بپشکنە."
                                   else if (lang == "ar") "فشل تحميل السورة. يرجى مراجعة هامتك بالإنترنت والتحقق."
                                   else "Error: ${state.message}",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { viewModel.loadSurah(surah.number) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(if (lang == "ku") "دیسان هەوڵ بدەوە" else if (lang == "ar") "إعادة المحاولة" else "Retry loading")
                        }
                    }
                }
                is QuranUiState.Success -> {
                    val verses = state.ayahs
                    val listState = rememberLazyListState()

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        // Bismillah representation header (except Surah At-Tawbah 9)
                        if (surah.number != 9 && surah.number != 1) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif,
                                        textAlign = TextAlign.Center,
                                        color = if (isDark) Color(0xFFFFD700) else Color(0xFF8B6508)
                                    )
                                }
                            }
                        }

                        items(verses.size) { vIndex ->
                            val verse = verses[vIndex]
                            
                            // Adjusting the display Arabic Uthmani text to skip duplicated Bismillah in loaded string except Surah 1 & 9
                            var finalArText = verse.arabicText
                            if (surah.number != 1 && surah.number != 9 && verse.numberInSurah == 1) {
                                if (finalArText.startsWith("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ")) {
                                    finalArText = finalArText.substring("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ".length).trim()
                                }
                            }

                            val isThisAyahPlaying = isPlayingQuran && currentPlayAyahAbsolute == verse.absoluteNumber

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        BorderStroke(
                                            if (isThisAyahPlaying) 1.5.dp else 0.5.dp,
                                            if (isThisAyahPlaying) MaterialTheme.colorScheme.primary else (if (vIndex % 2 == 0) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f) else Color.Transparent)
                                        ),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        selectedVerseForBottom = verse
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isThisAyahPlaying) MaterialTheme.colorScheme.primaryContainer else (if (isDark) Color(0x60121213) else Color(0x60FBFBFD))
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    // Verse Badge indicator top
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(
                                                    if (isDark) Color(0xFF2A2B2D) else Color(0xFFE9E9E9),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = verse.numberInSurah.toString(),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    viewModel.togglePlayAyah(verse.absoluteNumber, surah.number)
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    if (isThisAyahPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, 
                                                    contentDescription = "Play/Pause Ayah", 
                                                    modifier = Modifier.size(16.dp),
                                                    tint = if (isThisAyahPlaying) MaterialTheme.colorScheme.primary else (if (isDark) Color.White else Color.Black)
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            IconButton(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    selectedVerseForBottom = verse
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Rounded.MoreHoriz, null, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(8.dp))

                                    // Arabic verse text block
                                    Text(
                                        text = finalArText,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif,
                                        lineHeight = 36.sp,
                                        textAlign = TextAlign.Right,
                                        color = if (isDark) Color.White else Color(0xFF1E2022),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(Modifier.height(10.dp))

                                    // Kurdish (Sorani) translation
                                    if (verse.kurdishText.isNotEmpty()) {
                                        Text(
                                            text = verse.kurdishText,
                                            fontSize = 12.sp,
                                            lineHeight = 18.sp,
                                            fontFamily = FontFamily.SansSerif,
                                            textAlign = TextAlign.Left,
                                            color = if (isDark) Color(0xFFB1D8B7) else Color(0xFF2D5743),
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                                        )
                                        Spacer(Modifier.height(6.dp))
                                    }

                                    // English translation
                                    if (verse.englishText.isNotEmpty()) {
                                        Text(
                                            text = verse.englishText,
                                            fontSize = 11.sp,
                                            lineHeight = 16.sp,
                                            fontFamily = FontFamily.SansSerif,
                                            textAlign = TextAlign.Left,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Context dialog options sheet for Verse
    if (selectedVerseForBottom != null) {
        val currVerse = selectedVerseForBottom!!
        AlertDialog(
            onDismissRequest = { selectedVerseForBottom = null },
            title = {
                Text(
                    text = "${surah.englishName} : Verse #${currVerse.numberInSurah}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Option 1: AI Explanation (Highly modern integration!)
                    Button(
                        onClick = {
                            selectedVerseForBottom = null
                            onExplainInAi(currVerse.kurdishText, currVerse.arabicText, currVerse.numberInSurah)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (lang == "ku") "شیکردنەوە بە ژیری دەستکرد (روحی)" 
                                   else if (lang == "ar") "تفسير مع رفيق الذكاء الاصطناعي" 
                                   else "Explain with AI Spiritual Companion",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Option 2: Set bookmark progress
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.updateKhatmBookmark(surah.englishName, currVerse.numberInSurah)
                            selectedVerseForBottom = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(Icons.Rounded.Bookmark, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (lang == "ku") "دیاریکردن و پاشەکەوتکردنی شوێن" 
                                   else if (lang == "ar") "حفظ الموضع الحالي كعلامة ختم" 
                                   else "Save as Reading Bookmark",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Option 3: Copy Text values
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            clipboardManager.setText(
                                AnnotatedString("${currVerse.arabicText}\n\n${currVerse.kurdishText}\n\n${currVerse.englishText}")
                            )
                            selectedVerseForBottom = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (lang == "ku") "کۆپیکردنی ئایەت بە تەواوی" 
                                   else if (lang == "ar") "نسخ الآية مع الترجمة" 
                                   else "Copy Complete verse",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedVerseForBottom = null }) {
                    Text(if (lang == "ku") "داخستن" else if (lang == "ar") "إغلاق" else "Close")
                }
            }
        )
    }
}

// ==========================================
// GEMINI RUHI AI COMPANION SUBSECTION
// ==========================================
@Composable
fun RuhiAiSubSection(
    viewModel: AzkarViewModel,
    lang: String,
    isDark: Boolean,
    haptic: androidx.compose.ui.hapticfeedback.HapticFeedback
) {
    val chatHistory by viewModel.aiChatHistory.collectAsState()
    val isGenerating by viewModel.isAiGenerating.collectAsState()
    val activeMood by viewModel.selectedAiMood.collectAsState()

    var textInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Auto-scroll chat history bottom on content updates
    LaunchedEffect(chatHistory.size, isGenerating) {
        if (chatHistory.isNotEmpty()) {
            listState.animateScrollToItem(chatHistory.size)
        }
    }

    val moodsList = listOf(
        Pair("Normal", if (lang == "ku") "ئاسایی" else if (lang == "ar") "طبيعي" else "Quiet"),
        Pair("Anxious", if (lang == "ku") "دڵەڕاوکە" else if (lang == "ar") "قلق" else "Anxious"),
        Pair("Grateful", if (lang == "ku") "سوپاسگوزار" else if (lang == "ar") "حامد شاكر" else "Grateful"),
        Pair("Sad", if (lang == "ku") "خەمبار" else if (lang == "ar") "حزين" else "Grave"),
        Pair("Seeking Guidance", if (lang == "ku") "دۆزینەوەی ڕێ" else if (lang == "ar") "حيران ومستشير" else "Inquiry")
    )

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Mood choosing chips row at the top
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
        ) {
            Text(
                text = if (lang == "ku") "هەستی ڕۆحی و دڵ چۆنە ئێستا؟" 
                       else if (lang == "ar") "ما حالة قلبك ورويتك الآن؟" 
                       else "Select active Spiritual Reflection state:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Take 4 most relevant scrollable or wrap
                val displayMoods = moodsList.take(5)
                displayMoods.forEach { (moodCode, label) ->
                    val isSelected = moodCode == activeMood
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer else (if (isDark) Color(0xFF161617) else Color(0xFFEEEEEE))
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.setAiMood(moodCode)
                            }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        // Chat bubble feed Lazy List
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (chatHistory.isEmpty()) {
                // Welcome screen for Ruhi Spiritual AI
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "AI symbol",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (lang == "ku") "روحی (ڕێبەری ڕۆحی ژیر)" 
                               else if (lang == "ar") "روحي - رفيق التفكر الروحي" 
                               else "Meet 'Ruhi' - AI Spiritual Guide",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (lang == "ku") "هاودەمی ژیری گەشەپێدانە ڕۆحییەکانت. لێی بپرسە سەبارەت بە تەفسیری ئایەتێک، دوعاکان یان مانا جوانەکان."
                               else if (lang == "ar") "بوابة حية لتفسير القرآن، استكشاف معاني الأسماء الحسنى، والحصول على أدعية هادئة مدعومة بالذكاء الاصطناعي."
                               else "A compassionate Islamic companion. Engage layout translations, seek Quran meanings or emotional comfort.",
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(Modifier.height(18.dp))

                    // Suggestion Chip Pills
                    val suggestions = when (lang) {
                        "ku" -> listOf(
                            "چ پاڕانەوەیەک باشە لە کاتی تەنگانەدا؟",
                            "وانەی سەرەکی چییە لە سووڕەتی العصر؟",
                            "واتای ڕازیبوون بە قەزا و قەدەر چییە؟"
                        )
                        "ar" -> listOf(
                            "ما هو الدعاء المأثور عند الهم والشجن؟",
                            "تفسير مبسط لسورة الكوثر المباركة الحكمة",
                            "سبل تحقيق الطمأنينة النفسية بالذكر"
                        )
                        else -> listOf(
                            "Du'a for inner peace and anxieties",
                            "Divine lessons of Surah Al-Kahf",
                            "Understanding beautiful mercy of Allah"
                        )
                    }

                    suggestions.forEach { rawPrompt ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.askRuhiAI(rawPrompt)
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) Color(0xFF141416) else Color(0xFFF3F4F6)
                            )
                        ) {
                            Text(
                                text = rawPrompt,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(all = 4.dp)
                ) {
                    items(chatHistory.size) { index ->
                        val chat = chatHistory[index]

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (chat.isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (chat.isUser) 16.dp else 4.dp,
                                            bottomEnd = if (chat.isUser) 4.dp else 16.dp
                                        )
                                    )
                                    .background(
                                        if (chat.isUser) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            if (isDark) Color(0xFF1B1B1C) else Color(0xFFF3F3F4)
                                        }
                                    )
                                    .border(
                                        BorderStroke(
                                            0.5.dp,
                                            if (chat.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) 
                                            else (if (isDark) Color(0xFF262626) else Color(0xFFE2E2E3))
                                        ),
                                        RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (chat.isUser) 16.dp else 4.dp,
                                            bottomEnd = if (chat.isUser) 4.dp else 16.dp
                                        )
                                    )
                                    .padding(12.dp)
                            ) {
                                Column {
                                    // Header label on bubble
                                    Text(
                                        text = if (chat.isUser) {
                                            if (lang == "ku") "پرسیاری تۆ" else if (lang == "ar") "سؤالك" else "You"
                                        } else {
                                            if (lang == "ku") "وەڵامی روحی AI" else if (lang == "ar") "روحي المعلم" else "Ruhi Companion AI"
                                        },
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (chat.isUser) MaterialTheme.colorScheme.primary else Color(0xFFFFD700)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    // Message markup details
                                    Text(
                                        text = chat.text,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Loading Shimmer State bubble
                    if (isGenerating) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.65f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isDark) Color(0xFF1B1B1C) else Color(0xFFF3F3F4))
                                        .padding(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 2.dp,
                                            color = Color(0xFFFFD700)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (lang == "ku") "روحی بیر دەکاتەوە..." 
                                                   else if (lang == "ar") "روحي يتفكر في معاني الجواب..." 
                                                   else "Ruhi is meditating...",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Send Input Text Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Clear Chat dialogue button
            if (chatHistory.isNotEmpty()) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.clearAiChat()
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = if (isDark) Color(0xFF2C1616) else Color(0xFFFBEBEB)
                    ),
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear Chat", tint = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.width(6.dp))
            }

            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = { Text(if (lang == "ku") "بنووسە بۆ روحی..." else if (lang == "ar") "اسأل روحي..." else "Text Ruhi...") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (textInput.trim().isNotEmpty() && !isGenerating) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.askRuhiAI(textInput)
                            textInput = ""
                        }
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFFFFD700),
                    unfocusedBorderColor = if (isDark) Color(0xFF262626) else Color(0xFFCCCCCC)
                )
            )

            Spacer(Modifier.width(6.dp))

            IconButton(
                onClick = {
                    if (textInput.trim().isNotEmpty() && !isGenerating) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.askRuhiAI(textInput)
                        textInput = ""
                    }
                },
                enabled = textInput.trim().isNotEmpty() && !isGenerating,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.size(44.dp)
            ) {
                Icon(Icons.Rounded.Send, contentDescription = "Send", modifier = Modifier.size(18.dp))
            }
        }
    }
}

// ==========================================
// 99 BEAUTIFUL NAMES OF ALLAH SUBSECTION
// ==========================================
@Composable
fun NamesSubSection(
    viewModel: AzkarViewModel,
    lang: String,
    isDark: Boolean,
    haptic: androidx.compose.ui.hapticfeedback.HapticFeedback
) {
    val memorizedNames by viewModel.memorizedNames.collectAsState()
    var searchFilter by remember { mutableStateOf("") }

    val names = NamesOfAllah.list
    val filteredNames = remember(searchFilter) {
        names.filter {
            it.ar.contains(searchFilter, ignoreCase = true) ||
            it.en.contains(searchFilter, ignoreCase = true) ||
            it.meaningEn.contains(searchFilter, ignoreCase = true) ||
            it.meaningKu.contains(searchFilter, ignoreCase = true)
        }
    }

    val totalMemorized = memorizedNames.size
    val totalCount = names.size
    val ratio = totalMemorized.toFloat() / totalCount.toFloat()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Percentage Memorization card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    BorderStroke(1.dp, Color(0xFFFFD700)),
                    RoundedCornerShape(16.dp)
                ),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDark) Color(0xFF1B1B1C) else Color(0xFFFFFBEA)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(46.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier.fillMaxSize(),
                        color = Color(0xFFFFD700),
                        strokeWidth = 4.dp,
                        trackColor = if (isDark) Color(0xFF101010) else Color(0xFFEEEBE0)
                    )
                    Text(
                        text = "${(ratio * 100).toInt()}%",
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = if (isDark) Color(0xFFFFD700) else Color(0xFF8B6508)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (lang == "ku") "لەبەرکردنی نەوەد و نۆ ناوی پیرۆز" else if (lang == "ar") "حفظ أسماء الله الحسنى" else "99 Beautiful Names Memorization",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else Color(0xFF5D4300)
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        text = if (lang == "ku") "تا ئێستا $totalMemorized ناوت لەبەرکردووە لە نێو ۹۹ ناو بۆ خەڵاتەکەت."
                               else if (lang == "ar") "لقد أتممت حفظ $totalMemorized اسماً طاهراً حتى الآن."
                               else "You successfully logged $totalMemorized / $totalCount names.",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Search text field
        OutlinedTextField(
            value = searchFilter,
            onValueChange = { searchFilter = it },
            placeholder = { Text(if (lang == "ku") "گەڕان لە ناوی پیرۆز..." else if (lang == "ar") "ابحث عن الاسم المبارك..." else "Search names...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            trailingIcon = if (searchFilter.isNotEmpty()) {
                { IconButton(onClick = { searchFilter = "" }) { Icon(Icons.Rounded.Clear, null) } }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFFFD700),
                unfocusedBorderColor = if (isDark) Color(0xFF262626) else Color(0xFFCCCCCC)
            )
        )

        Spacer(Modifier.height(8.dp))

        // Names grid/list loading
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 76.dp)
        ) {
            items(filteredNames.size) { index ->
                val item = filteredNames[index]
                val memorized = memorizedNames.contains(item.id)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleNameMemorized(item.id)
                        }
                        .border(
                            BorderStroke(
                                if (memorized) 1.5.dp else 1.dp,
                                if (memorized) Color(0xFFFFD700) else (if (isDark) Color(0xFF1A1A1B) else Color(0xFFEBEBEB))
                            ),
                            RoundedCornerShape(14.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (memorized) {
                            if (isDark) Color(0xFF242217) else Color(0xFFFFFDE3)
                        } else {
                            if (isDark) Color(0xFF141414) else Color(0xFFF9F9F9)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    if (memorized) Color(0xFFFFD700) else (if (isDark) Color(0xFF2E2E2F) else Color(0xFFEEEEEE)),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.id,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (memorized) Color.Black else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.en,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (memorized) (if (isDark) Color(0xFFFFD700) else Color(0xFF8B6508)) else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = item.ar,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    color = if (memorized) Color(0xFFFFD700) else MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.End
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = if (lang == "ku") "واتا: ${item.meaningKu}" else if (lang == "ar") "المعنى: ${item.meaningKu}" else "Meaning: ${item.meaningEn}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        Icon(
                            imageVector = if (memorized) Icons.Rounded.CheckCircle else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (memorized) Color(0xFFFFD700) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// TACTILE FEEDBACK PROFILE CHOOSER
// ==========================================
@Composable
fun FeedbackSubSection(
    viewModel: AzkarViewModel,
    lang: String,
    isDark: Boolean,
    haptic: androidx.compose.ui.hapticfeedback.HapticFeedback
) {
    val activeFeedback by viewModel.tasbihFeedbackProfile.collectAsState()

    val profiles = listOf(
        Triple("classic", if (lang == "ku") "مامناوەندی" else if (lang == "ar") "الكلاسيكي" else "Classic Haptics", "Medium click response on tally count taps"),
        Triple("subtle", if (lang == "ku") "تەزووی نەرم" else if (lang == "ar") "نبض لطيف" else "Subtle Feel", "Extremely battery-friendly soft clicks"),
        Triple("heartbeat", if (lang == "ku") "دڵلێدانی توند" else if (lang == "ar") "ضغطة نبضية" else "Strong Heartbeat", "Thump tactile patterns feel like heartbeats"),
        Triple("mute", if (lang == "ku") "بێدەنگ" else if (lang == "ar") "صامت" else "Muted / Silent", "Dharma state haptic vibrations disabled entirely")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 72.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(1.dp, if (isDark) Color(0xFF262626) else Color(0xFFE5E5E5)),
                        RoundedCornerShape(16.dp)
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF141414) else Color(0xFFFAFAFA)
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (lang == "ku") "سیستەمی کاردانەوەی لەرینەوە (Haptics)" else if (lang == "ar") "ردود الفعل اللمسية المخصصة للعداد" else "Custom Haptic Feedback Studio",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (lang == "ku") "شێوازی لەرزینەکە بگۆڕە تاوەکو بێ ئەوەی سەیری شاشەکەت بکەیت، بزانیت تاوەکو کوێ هاتووی."
                               else if (lang == "ar") "اضبط نمط اهتزاز الأصابع الذي يشعرك بالتكرار بوضوح ودون تشتيت دون الحاجة للنظر."
                               else "Select satisfying tactile clicks to tally your counts without visual checks.",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(profiles.size) { index ->
            val (pId, name, desc) = profiles[index]
            val selected = pId == activeFeedback

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else (if (isDark) Color(0xFF1C1C1D) else Color(0xFFEBEBEB))
                        ),
                        RoundedCornerShape(14.dp)
                    )
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        when (pId) {
                            "classic" -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            "subtle" -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            "heartbeat" -> haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            else -> {}
                        }
                        viewModel.updateTasbihFeedbackProfile(pId)
                    },
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    } else {
                        if (isDark) Color(0xFF141414) else Color(0xFFFBFBFB)
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = desc,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    RadioButton(
                        selected = selected,
                        onClick = {
                            viewModel.updateTasbihFeedbackProfile(pId)
                        }
                    )
                }
            }
        }
    }
}

// ==========================================
// QURAN AUDIO MEDIA PLAYER PANEL
// ==========================================
@Composable
    fun QuranMediaPlayerPanel(
        viewModel: AzkarViewModel,
        lang: String,
        isDark: Boolean,
        haptic: androidx.compose.ui.hapticfeedback.HapticFeedback
    ) {
        val currentPlaySurah by viewModel.currentPlaySurahNumber.collectAsState()
        val currentPlayAyahAbsolute by viewModel.currentPlayAyahAbsolute.collectAsState()
        val isPlayingQuran by viewModel.isPlayingQuran.collectAsState()
        val playError by viewModel.quranPlaybackError.collectAsState()
        val selectedReciterId by viewModel.selectedReciterId.collectAsState()

        val currentReciter = viewModel.reciters.firstOrNull { it.id == selectedReciterId } ?: viewModel.reciters[0]
        var showReciterDropdown by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .border(
                BorderStroke(1.dp, if (isDark) Color(0xFF2E240D) else Color(0xFFFFF2CC)),
                RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF1E190E) else Color(0xFFFFFDF5)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // First Row: Reciter dropdown and title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = if (isDark) Color(0xFFFFD700) else Color(0xFF8B6508),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (lang == "ku") "خوێنەری قورئان" else if (lang == "ar") "قارئ القرآن" else "Quran Reciter",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Dropdown box
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isDark) Color(0xFF2A2211) else Color(0xFFFFF9E6))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showReciterDropdown = true
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (lang == "ku") currentReciter.nameKu else if (lang == "ar") currentReciter.nameAr else currentReciter.nameEn,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isDark) Color(0xFFFFD700) else Color(0xFF8B6508)
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.ArrowDropDown,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFFFD700) else Color(0xFF8B6508),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showReciterDropdown,
                        onDismissRequest = { showReciterDropdown = false }
                    ) {
                        viewModel.reciters.forEach { reciter ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (lang == "ku") reciter.nameKu else if (lang == "ar") reciter.nameAr else reciter.nameEn,
                                        fontSize = 12.sp,
                                        fontWeight = if (reciter.id == selectedReciterId) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.changeReciter(reciter.id)
                                    showReciterDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Second row: Player information and controls
            if (currentPlaySurah != null) {
                val playingSurahName = QuranData.surahs.find { it.number == currentPlaySurah }?.englishName ?: "Unknown"
                val playingSurahAr = QuranData.surahs.find { it.number == currentPlaySurah }?.name ?: ""

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF14120E) else Color(0xFFFFFDF8))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = playingSurahName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = playingSurahAr,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFFFD700) else Color(0xFF8B6508)
                            )
                        }
                        val playStateText = if (isPlayingQuran) {
                            if (lang == "ku") "پەخش دەکرێت لە هێڵەوە..." else if (lang == "ar") "جاري التشغيل..." else "Currently Playing..."
                        } else {
                            if (lang == "ku") "پچڕاوە / دەوەستێنرێت" else if (lang == "ar") "متوقف مؤقتاً" else "Paused"
                        }
                        
                        val ayahLabel = if (currentPlayAyahAbsolute != null) " - Ayah $currentPlayAyahAbsolute" else ""
                        
                        Text(
                            text = "$playStateText$ayahLabel",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Playing actions
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.togglePlayQuran(currentPlaySurah!!)
                            }
                        ) {
                            Icon(
                                imageVector = if (isPlayingQuran) Icons.Rounded.PauseCircleFilled else Icons.Rounded.PlayCircleFilled,
                                contentDescription = "Play/Pause",
                                tint = if (isDark) Color(0xFFFFD700) else Color(0xFF8B6508),
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.stopQuranAudio()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = "Stop",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            } else {
                // Guidance placeholder
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF14120E) else Color(0xFFFFFDF8))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (lang == "ku") "بۆ گوێگرتن لە قورئان سووڕەتێک لە خوارەوە هەڵبژێرە"
                               else if (lang == "ar") "اختر سورة مباركة من الأسفل للاستماع المباشر"
                               else "Select any chapter below to stream recitation",
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Display playback error if any
            playError?.let { err ->
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (lang == "ku") "هەڵە لە پەخشکردن: تکایە هێڵەکەت بپشکنە یان خوێنەرێکی تر هەڵبژێرە."
                               else if (lang == "ar") "خطأ في التلقي: يرجى التحقق من الشبكة أو تجربة قارئ آخر."
                               else "Playback error: $err. Check connection or select another reciter.",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
