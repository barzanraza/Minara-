package com.minra.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minra.data.PrayerTimesCalculator
import com.minra.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesTab(
    viewModel: AzkarViewModel,
    t: (String) -> String
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val currentLang by viewModel.currentLanguage.collectAsState()
    val activeCountry by viewModel.prayerCountry.collectAsState()
    val activeCity by viewModel.prayerCity.collectAsState()
    val prayerTimesMap by viewModel.prayerTimes.collectAsState()

    val calcMethod by viewModel.prayerCalcMethod.collectAsState()
    val offsetFajr by viewModel.offsetFajr.collectAsState()
    val offsetSunrise by viewModel.offsetSunrise.collectAsState()
    val offsetDhuhr by viewModel.offsetDhuhr.collectAsState()
    val offsetAsr by viewModel.offsetAsr.collectAsState()
    val offsetMaghrib by viewModel.offsetMaghrib.collectAsState()
    val offsetIsha by viewModel.offsetIsha.collectAsState()

    // Countdown / ticking state
    var countdownStr by remember { mutableStateOf("00:00:00") }
    var nextPrayerName by remember { mutableStateOf("-") }
    var tickingTrigger by remember { mutableStateOf(0) }

    // Dropdown States
    var showCountryDropdown by remember { mutableStateOf(false) }
    var showCityDropdown by remember { mutableStateOf(false) }

    // Read current individual prayer toggles from preferences
    var isFajrOn by remember { mutableStateOf(viewModel.prefs.isFajrNotificationEnabled) }
    var isSunriseOn by remember { mutableStateOf(viewModel.prefs.isSunriseNotificationEnabled) }
    var isDhuhrOn by remember { mutableStateOf(viewModel.prefs.isDhuhrNotificationEnabled) }
    var isAsrOn by remember { mutableStateOf(viewModel.prefs.isAsrNotificationEnabled) }
    var isMaghribOn by remember { mutableStateOf(viewModel.prefs.isMaghribNotificationEnabled) }
    var isIshaOn by remember { mutableStateOf(viewModel.prefs.isIshaNotificationEnabled) }

    LaunchedEffect(key1 = tickingTrigger, key2 = prayerTimesMap) {
        val calculated = calculateUpcomingPrayer(prayerTimesMap)
        nextPrayerName = calculated.first
        countdownStr = calculated.second
        delay(1000L)
        tickingTrigger += 1
    }

    // Get coordinates for Qibla calculation
    val currentCityInfo = PrayerTimesCalculator.countries
        .firstOrNull { it.nameEn.equals(activeCountry, ignoreCase = true) }
        ?.cities?.firstOrNull { it.nameEn.equals(activeCity, ignoreCase = true) }
        ?: PrayerTimesCalculator.countries[0].cities[0] // Fallback

    val qiblaAngle = calculateQiblaDirection(currentCityInfo.latitude, currentCityInfo.longitude)

    val listCountries = PrayerTimesCalculator.countries
    val listCities = PrayerTimesCalculator.countries.firstOrNull { it.nameEn == activeCountry }?.cities ?: emptyList()

    val themeMode by viewModel.themeMode.collectAsState()
    val isDark = when(themeMode) { "dark" -> true; "light" -> false; else -> androidx.compose.foundation.isSystemInDarkTheme() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("prayer_tab_root"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 96.dp, top = 8.dp)
    ) {
        // --- ROW 1: PRESET LOCATION & QUICK ACTION RIBBON ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isDark) Color(0xFF232B25) else Color(0xFFE2EBE5)
                        ),
                        RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF111612) else Color(0xFFF4F9F5)
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left side: Active Location Tag
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color(0xFF1E2821) else Color(0xFFE8F3EB))
                                .clickable { showCountryDropdown = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Place,
                                contentDescription = "Location",
                                tint = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when (currentLang) {
                                    "ku" -> listCountries.firstOrNull { it.nameEn == activeCountry }?.nameKu ?: activeCountry
                                    "ar" -> listCountries.firstOrNull { it.nameEn == activeCountry }?.nameAr ?: activeCountry
                                    else -> activeCountry
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF81C784) else Color(0xFF1B5E20)
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.ArrowDropDown, null, modifier = Modifier.size(14.dp), tint = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32))
                        }

                        // Right side: Active City Tag
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color(0xFF1E2821) else Color(0xFFE8F3EB))
                                .clickable { showCityDropdown = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = when (currentLang) {
                                    "ku" -> listCities.firstOrNull { it.nameEn == activeCity }?.nameKu ?: activeCity
                                    "ar" -> listCities.firstOrNull { it.nameEn == activeCity }?.nameAr ?: activeCity
                                    else -> activeCity
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF81C784) else Color(0xFF1B5E20)
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.ArrowDropDown, null, modifier = Modifier.size(14.dp), tint = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32))
                        }
                    }

                    // Quick Switch to Iraq button
                    if (activeCountry != "Iraq") {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isDark) Color(0xFF231E1E) else Color(0xFFFBEBEB))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.updateLocation("Iraq", "Baghdad")
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text("🇮🇶 ", fontSize = 14.sp)
                            Text(
                                text = if (currentLang == "ku") "گۆڕین بۆ شارەکانی عێراق" else if (currentLang == "ar") "التحويل سريعاً لمدن العراق" else "Quick Switch to Iraq Locations",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFEF9A9A) else Color(0xFFC62828)
                            )
                        }
                    }

                    // Hidden Country Dropdown
                    DropdownMenu(
                        expanded = showCountryDropdown,
                        onDismissRequest = { showCountryDropdown = false }
                    ) {
                        listCountries.forEach { country ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = when(currentLang) {
                                            "ku" -> country.nameKu
                                            "ar" -> country.nameAr
                                            else -> country.nameEn
                                        },
                                        fontWeight = if (country.nameEn == activeCountry) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.updateLocation(country.nameEn, country.cities[0].nameEn)
                                    showCountryDropdown = false
                                }
                            )
                        }
                    }

                    // Hidden City Dropdown
                    DropdownMenu(
                        expanded = showCityDropdown,
                        onDismissRequest = { showCityDropdown = false }
                    ) {
                        listCities.forEach { city ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = when(currentLang) {
                                            "ku" -> city.nameKu
                                            "ar" -> city.nameAr
                                            else -> city.nameEn
                                        },
                                        fontWeight = if (city.nameEn == activeCity) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.updateLocation(activeCountry, city.nameEn)
                                    showCityDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // --- ROW 2: MODERN INTRINSIC DAILY PRAYERS GRID (AT THE TOP) ---
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (currentLang == "ku") "میقاتەکانی ئەمرۆ" else if (currentLang == "ar") "مواقيت اليوم" else "Today's Schedule",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )

                Spacer(Modifier.height(8.dp))

                val prayersList = listOf(
                    Triple("Fajr", isFajrOn, { value: Boolean -> isFajrOn = value; viewModel.prefs.isFajrNotificationEnabled = value }),
                    Triple("Sunrise", isSunriseOn, { value: Boolean -> isSunriseOn = value; viewModel.prefs.isSunriseNotificationEnabled = value }),
                    Triple("Dhuhr", isDhuhrOn, { value: Boolean -> isDhuhrOn = value; viewModel.prefs.isDhuhrNotificationEnabled = value }),
                    Triple("Asr", isAsrOn, { value: Boolean -> isAsrOn = value; viewModel.prefs.isAsrNotificationEnabled = value }),
                    Triple("Maghrib", isMaghribOn, { value: Boolean -> isMaghribOn = value; viewModel.prefs.isMaghribNotificationEnabled = value }),
                    Triple("Isha", isIshaOn, { value: Boolean -> isIshaOn = value; viewModel.prefs.isIshaNotificationEnabled = value })
                )

                // 2-column Grid of 3 rows
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (i in 0 until 3) {
                        val firstIdx = i * 2
                        val secondIdx = firstIdx + 1

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Column 1
                            Box(modifier = Modifier.weight(1f)) {
                                val (name, isNotified, onToggle) = prayersList[firstIdx]
                                val timeStr = prayerTimesMap[name] ?: "--:--"
                                val active = isCurrentActivePrayer(name, prayerTimesMap)
                                PrayerGridItem(
                                    name = name,
                                    timeStr = timeStr,
                                    active = active,
                                    isNotified = isNotified,
                                    onToggle = onToggle,
                                    isDark = isDark,
                                    t = t,
                                    haptic = haptic
                                )
                            }
                            // Column 2
                            Box(modifier = Modifier.weight(1f)) {
                                val (name, isNotified, onToggle) = prayersList[secondIdx]
                                val timeStr = prayerTimesMap[name] ?: "--:--"
                                val active = isCurrentActivePrayer(name, prayerTimesMap)
                                PrayerGridItem(
                                    name = name,
                                    timeStr = timeStr,
                                    active = active,
                                    isNotified = isNotified,
                                    onToggle = onToggle,
                                    isDark = isDark,
                                    t = t,
                                    haptic = haptic
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- ROW 2.5: CALIBRATION AND SETTINGS CARD ---
        item {
            var showCalibration by remember { mutableStateOf(false) }
            var showMethodMenu by remember { mutableStateOf(false) }
            val themeMode by viewModel.themeMode.collectAsState()
    val isDark = when(themeMode) { "dark" -> true; "light" -> false; else -> androidx.compose.foundation.isSystemInDarkTheme() }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isDark) Color(0xFF232B25) else Color(0xFFE2EBE5)
                        ),
                        RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF111612) else Color(0xFFF4F9F5)
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Header row (Clickable to Toggle Expansion)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showCalibration = !showCalibration
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Calibration Settings",
                                tint = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (currentLang == "ku") "ڕێکخستنی کاتی نوێژەکان" 
                                       else if (currentLang == "ar") "ضبط وتصحيح المواقيت" 
                                       else "Prayer Time Calibration",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else Color.Black
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Active style indicator
                            val activeShortMethod = when (calcMethod) {
                                "krg_awqaf" -> if (currentLang == "ku") "ئەوقافی کوردستان" else if (currentLang == "ar") "أوقاف كردستان" else "KRG Awqaf"
                                "sunni_mwl" -> if (currentLang == "ku") "سوننی (MWL)" else if (currentLang == "ar") "سني (MWL)" else "Sunni (MWL)"
                                "sunni_egas" -> if (currentLang == "ku") "سوننی (وەقف)" else if (currentLang == "ar") "سني (الوقف)" else "Sunni (Waqf)"
                                "sunni_un" -> if (currentLang == "ku") "ئوم ئەلقورا" else if (currentLang == "ar") "أم القرى" else "Umm Al-Qura"
                                "shia_jafari" -> if (currentLang == "ku") "شیعە (جەعفەری)" else if (currentLang == "ar") "شيعي (جعفري)" else "Shia (Jafari)"
                                else -> "Custom"
                            }
                            Text(
                                text = activeShortMethod,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isDark) Color(0xFF1E2821) else Color(0xFFE8F3EB))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = if (showCalibration) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Toggle Expand",
                                tint = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Expandable Body
                    AnimatedVisibility(
                        visible = showCalibration,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider(color = if (isDark) Color(0xFF232B25) else Color(0xFFE2EBE5))
                            Spacer(Modifier.height(12.dp))

                            // Description text explaining why this is important for Iraq
                            Text(
                                text = if (currentLang == "ku") "بۆ بەدەستھێنانی کاتی تەواو دروست بەپێی شار و مزگەوتەکەت لە عێراق (سوننی/شیعە)، مەزھەب/ڕێگای حیسابکردن ھەڵبژێرە یان خولەکەکان بە دەست ڕێکبخە کە زۆر گرنگە بۆ عێراق بەهۆی جیاوازی وەقفەکانەوە."
                                       else if (currentLang == "ar") "للحصول على مواقيت دقيقة تماماً ومطابقة لمدينتك أو مسجدك في العراق، اختر طريقة الحساب المناسبة (سني/جعفري) أو اضبط الدقائق يدوياً لتطابق الوقف الخاص بك."
                                       else "To match your local mosque's official schedule in Iraq perfectly, select your calculation method (Sunni / Shia) or adjust minutes manually to match your regional endowment.",
                                fontSize = 11.sp,
                                color = if (isDark) Color(0xFFB0BEC5) else Color(0xFF546E7A),
                                lineHeight = 16.sp
                            )

                            Spacer(Modifier.height(14.dp))

                            // 1. Calculation Method Selector Label
                            Text(
                                text = if (currentLang == "ku") "ڕێگای حیسابکردن:" 
                                       else if (currentLang == "ar") "طريقة الحساب المعتمدة:" 
                                       else "Calculation Convention:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
                            )

                            Spacer(Modifier.height(6.dp))

                            // Calculation Method Selector Display Box
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isDark) Color(0xFF1E2821) else Color(0xFFE8F3EB))
                                    .clickable { showMethodMenu = true }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val activeMethodName = when (calcMethod) {
                                        "krg_awqaf" -> if (currentLang == "ku") "وەزارەتی ئەوقاف / سوننی عێراق (١٥°/١٤°)" else if (currentLang == "ar") "وزارة الأوقاف / الوقف السني (١٥°/١٤°)" else "KRG Awqaf / Iraq Sunni (15.0°/14.0°)"
                                        "sunni_mwl" -> if (currentLang == "ku") "سوننی - ڕابیتەی جیهانی ئیسلامی (١٨°/١٧°)" else if (currentLang == "ar") "سني - رابطة العالم الإسلامي (١٨°/١٧°)" else "Sunni - Muslim World League (18.0°/17.0°)"
                                        "sunni_egas" -> if (currentLang == "ku") "سوننی - میسر / وەقفی عێراق (١٩.٥°/١٧.٥°)" else if (currentLang == "ar") "سني - الهيئة العامة المصرية / الوقف (١٩.٥°/١٧.٥°)" else "Sunni - Egyptian Authority / Iraq Waqf (19.5°/17.5°)"
                                        "sunni_un" -> if (currentLang == "ku") "سوننی - ئوم ئەلقورا، مەککە" else if (currentLang == "ar") "سني - أم القرى، مكة المكرمة" else "Sunni - Umm Al-Qura, Makkah (18.5°)"
                                        "shia_jafari" -> if (currentLang == "ku") "شیعە جەعفەری - وەقفی شیعە / نەجەف (١٥°/١٤°)" else if (currentLang == "ar") "شيعي جعفري - ديوان الوقف الشيعي / النجف (١٥°/١٤°)" else "Shia Ja'fari - Najaf Endowment (15.0°/14.0°)"
                                        else -> calcMethod
                                    }

                                    Text(
                                        text = activeMethodName,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDark) Color.White else Color.Black
                                    )

                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDropDown,
                                        contentDescription = "Dropdown",
                                        tint = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
                                    )
                                }

                                DropdownMenu(
                                    expanded = showMethodMenu,
                                    onDismissRequest = { showMethodMenu = false },
                                    modifier = Modifier.fillMaxWidth(0.85f)
                                ) {
                                    val methods = listOf(
                                        "krg_awqaf" to Triple(
                                            "KRG Awqaf / Iraq Sunni (15.0°/14.0°)",
                                            "وەزارەتی ئەوقاف / سوننی عێراق (١٥°/١٤°)",
                                            "وزارة الأوقاف / الوقف السني (١٥°/١٤°)"
                                        ),
                                        "sunni_mwl" to Triple(
                                            "Sunni - Muslim World League (18.0°/17.0°)",
                                            "سوننی - ڕابیتەی جیهانی ئیسلامی (١٨°/١٧°)",
                                            "سني - رابطة العالم الإسلامي (١٨°/١٧°)"
                                        ),
                                        "sunni_egas" to Triple(
                                            "Sunni - Egyptian General Authority / Iraq Waqf (19.5°/17.5°)",
                                            "سوننی - میسر / وەقفی عێراق (١٩.٥°/١٧.٥°)",
                                            "سني - الهيئة العامة المصرية / الوقف (١٩.٥°/١٧.٥°)"
                                        ),
                                        "sunni_un" to Triple(
                                            "Sunni - Umm Al-Qura, Makkah (18.5°)",
                                            "سوننی - ئوم ئەلقورا، مەککە",
                                            "سني - أم القرى، مكة المكرمة"
                                        ),
                                        "shia_jafari" to Triple(
                                            "Shia Ja'fari - Shia Endowment / Najaf (15.0°/14.0°)",
                                            "شیعە جەعفەری - وەقفی شیعە / نەجەف (١٥°/١٤°)",
                                            "شيعي جعفري - ديوان الوقف الشيعي / النجف (١٥°/١٤°)"
                                        )
                                    )

                                    methods.forEach { (key, names) ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = when (currentLang) {
                                                        "ku" -> names.second
                                                        "ar" -> names.third
                                                        else -> names.first
                                                    },
                                                    fontSize = 12.sp,
                                                    fontWeight = if (calcMethod == key) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.updatePrayerCalcMethod(key)
                                                showMethodMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            // 2. Fine-tuning Label
                            Text(
                                text = if (currentLang == "ku") "ڕاستکردنەوەی خولەکەکان بە دەست:" 
                                       else if (currentLang == "ar") "التعديل اليدوي للدقائق:" 
                                       else "Manual Custom Offsets:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
                            )

                            Spacer(Modifier.height(8.dp))

                            // List of core prayer offsets
                            val offsetList = listOf(
                                OffsetConfig("Fajr", offsetFajr, if (currentLang == "ku") "بەیانی" else if (currentLang == "ar") "الفجر" else "Fajr", Icons.Rounded.Brightness5),
                                OffsetConfig("Sunrise", offsetSunrise, if (currentLang == "ku") "خۆرهەڵاتن" else if (currentLang == "ar") "الشروق" else "Sunrise", Icons.Rounded.WbSunny),
                                OffsetConfig("Dhuhr", offsetDhuhr, if (currentLang == "ku") "نیوەڕۆ" else if (currentLang == "ar") "الظهر" else "Dhuhr", Icons.Rounded.LightMode),
                                OffsetConfig("Asr", offsetAsr, if (currentLang == "ku") "عەسر" else if (currentLang == "ar") "العصر" else "Asr", Icons.Rounded.Cloud),
                                OffsetConfig("Maghrib", offsetMaghrib, if (currentLang == "ku") "مەغریب" else if (currentLang == "ar") "المغرب" else "Maghrib", Icons.Rounded.NightsStay),
                                OffsetConfig("Isha", offsetIsha, if (currentLang == "ku") "عیشا" else if (currentLang == "ar") "العشاء" else "Isha", Icons.Rounded.Bedtime)
                            )

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                offsetList.forEach { item ->
                                    PrayerOffsetRow(
                                        name = item.name,
                                        value = item.value,
                                        label = item.label,
                                        icon = item.icon,
                                        onValueChange = { newValue ->
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            viewModel.updateOffset(item.name, newValue)
                                        },
                                        isDark = isDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- ROW 3: CELESTIAL NEXT PRAYER SOLAR-ARC & CURIOSITY BANNER ---
        item {
            val upcomingInfo = calculateUpcomingPrayer(prayerTimesMap)
            val upcomingPrayerName = upcomingInfo.first
            val upcomingCountdown = upcomingInfo.second

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isDark) Color(0xFF28251B) else Color(0xFFF0EBE0)
                        ),
                        RoundedCornerShape(24.dp)
                    ),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF13110C) else Color(0xFFFCF9F3)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (currentLang == "ku") "نوێژی داهاتوو و ژیری ڕۆحی"
                               else if (currentLang == "ar") "الصلاة القادمة والهمسات الإيمانية"
                               else "Next Prayer & Spiritual Sync",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isDark) Color(0xFF1E1D13) else Color(0xFFFFF9E8))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )

                    Spacer(Modifier.height(14.dp))

                    // Embedded Solar Arc Visual Trajectory
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        SolarArcCanvas(isDark = isDark)
                    }

                    Spacer(Modifier.height(10.dp))

                    // Engaged curiosity message based on next prayer name
                    Text(
                        text = getCuriosityMessage(upcomingPrayerName, upcomingCountdown, currentLang),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        ),
                        color = if (isDark) Color(0xFFFFFDD0) else Color(0xFF5D4037),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    HorizontalDivider(color = if (isDark) Color(0xFF221E14) else Color(0xFFECE5D8))

                    Spacer(Modifier.height(10.dp))

                    // High prominence Countdown HUD
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDark) Color(0xFF1C1A14) else Color(0xFFF7F2E9))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFFFFB300), CircleShape)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${t("upcoming_in")} $upcomingCountdown",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            color = if (isDark) Color.White else Color.Black
                        )
                    }
                }
            }
        }

        // --- ROW 4: COGNITIVE QIBLA PRECISION COMPASS ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isDark) Color(0xFF262626) else Color(0xFFE5E5E5)
                        ),
                        RoundedCornerShape(24.dp)
                    ),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF141414) else Color(0xFFF9F9F9)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = t("qibla_bearing"),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${t("qibla")}: ${qiblaAngle.roundToInt()}° ${if (currentLang == "ku") "لە باکوورەوە" else if (currentLang == "ar") "من الشمال" else "from True North"}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.height(16.dp))

                    // Draw Cardinal Compass Dial
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .background(
                                if (isDark) Color(0xFF1C1C1E) else Color(0xFFF0F0F2),
                                CircleShape
                            )
                            .border(
                                BorderStroke(
                                    2.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val qiblaFloat = qiblaAngle.toFloat()
                        Canvas(modifier = Modifier.size(140.dp)) {
                            val centerX = size.width / 2
                            val centerY = size.height / 2
                            val radius = size.minDimension / 2

                            // Draw Compass Ring Marks
                            drawCircle(
                                color = if (isDark) Color(0x1AFFFFFF) else Color(0x1B000000),
                                radius = radius * 0.95f,
                                style = Stroke(width = 1.dp.toPx())
                            )

                            // Ticks at Cardinal points
                            val cardinalPoints = listOf(0f to "N", 90f to "E", 180f to "S", 270f to "W")
                            cardinalPoints.forEach { (angleDeg, label) ->
                                val angleRad = Math.toRadians((angleDeg - 90).toDouble())
                                val startX = centerX + radius * 0.8f * cos(angleRad).toFloat()
                                val startY = centerY + radius * 0.8f * sin(angleRad).toFloat()
                                val endX = centerX + radius * 0.9f * cos(angleRad).toFloat()
                                val endY = centerY + radius * 0.9f * sin(angleRad).toFloat()

                                drawLine(
                                    color = if (label == "N") Color.Red else (if (isDark) Color.White else Color.Black),
                                    start = Offset(startX, startY),
                                    end = Offset(endX, endY),
                                    strokeWidth = if (label == "N") 3.dp.toPx() else 1.5.dp.toPx()
                                )
                            }
                        }

                        // Rotated needle box representing Qibla heading
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .rotate(qiblaFloat),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(120.dp)) {
                                val cX = size.width / 2
                                val cY = size.height / 2
                                val len = (size.minDimension / 2) * 0.85f

                                // Draw Arrow heading to Qibla
                                val needlePath = Path().apply {
                                    moveTo(cX, cY - len) // Tip of arrow
                                    lineTo(cX - 8.dp.toPx(), cY) // Left corner
                                    lineTo(cX + 8.dp.toPx(), cY) // Right corner
                                    close()
                                }
                                drawPath(
                                    path = needlePath,
                                    color = Color(0xFFFFD700) // Pure Gold
                                )

                                // Tail arrow representation
                                val tailPath = Path().apply {
                                    moveTo(cX, cY + len * 0.6f)
                                    lineTo(cX - 5.dp.toPx(), cY)
                                    lineTo(cX + 5.dp.toPx(), cY)
                                    close()
                                }
                                drawPath(
                                    path = tailPath,
                                    color = Color(0xFF4A4A4A)
                                )

                                // Center pin
                                drawCircle(
                                    color = Color.White,
                                    radius = 4.dp.toPx(),
                                    center = Offset(cX, cY)
                                )
                                drawCircle(
                                    color = Color(0xFFFFD700),
                                    radius = 2.dp.toPx(),
                                    center = Offset(cX, cY)
                                )
                            }
                        }

                        // Icon overlays for Holy Kabah center position
                        Icon(
                            imageVector = Icons.Rounded.Place,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.Center)
                                .offset(
                                    x = (54 * sin(Math.toRadians(qiblaAngle))).dp,
                                    y = (-54 * cos(Math.toRadians(qiblaAngle))).dp
                                )
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "${currentCityInfo.nameEn} • Lat: ${currentCityInfo.latitude} • Lng: ${currentCityInfo.longitude}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ========================================================
// REUSABLE MODERN PILLED PRAYER TIMES CARD (GRID ELEMENT)
// ========================================================
@Composable
fun PrayerGridItem(
    name: String,
    timeStr: String,
    active: Boolean,
    isNotified: Boolean,
    onToggle: (Boolean) -> Unit,
    isDark: Boolean,
    t: (String) -> String,
    haptic: androidx.compose.ui.hapticfeedback.HapticFeedback
) {
    val cardBackground = if (active) {
        if (isDark) {
            Brush.verticalGradient(listOf(Color(0xFF0F2B16), Color(0xFF081F0E)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFE8F5E9), Color(0xFFD4EDD6)))
        }
    } else {
        if (isDark) {
            Brush.verticalGradient(listOf(Color(0xFF141414), Color(0xFF111111)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFFCFCFC), Color(0xFFFAFAFA)))
        }
    }

    val borderColor = if (active) {
        if (isDark) Color(0xFF81C784) else Color(0xFF4CAF50)
    } else {
        if (isDark) Color(0xFF222222) else Color(0xFFEBEBEB)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                BorderStroke(if (active) 2.dp else 1.dp, borderColor),
                RoundedCornerShape(18.dp)
            )
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggle(!isNotified)
            },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardBackground)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Small beautiful sun phase icon badge container
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                if (active) {
                                    if (isDark) Color(0xFF1B5E20) else Color(0xFFFFF9C4)
                                } else {
                                    if (isDark) Color(0xFF1E1E1E) else Color(0xFFF1F5F1)
                                },
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (name) {
                                "Fajr" -> Icons.Rounded.Brightness5
                                "Sunrise" -> Icons.Rounded.WbSunny
                                "Dhuhr" -> Icons.Rounded.LightMode
                                "Asr" -> Icons.Rounded.Cloud
                                "Maghrib" -> Icons.Rounded.NightsStay
                                else -> Icons.Rounded.Bedtime
                            },
                            contentDescription = name,
                            tint = if (active) {
                                if (isDark) Color(0xFF81C784) else Color(0xFFF57F17)
                            } else {
                                if (isDark) Color(0xFF888888) else Color(0xFF666666)
                            },
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    // Bell Toggle Switch
                    Icon(
                        imageVector = if (isNotified) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                        contentDescription = "Alert status",
                        tint = if (isNotified) {
                            if (isDark) Color(0xFFFFCC00) else Color(0xFFFFA000)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        },
                        modifier = Modifier
                            .size(20.dp)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggle(!isNotified)
                            }
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Translation labeled title
                Text(
                    text = t(name.lowercase()),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (active) {
                        if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )

                Spacer(Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = timeStr,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = if (active) {
                            if (isDark) Color.White else Color(0xFF1B5E20)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )

                    if (active) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFF4CAF50), CircleShape)
                        )
                    }
                }
            }
        }
    }
}

// ========================================================
// SOLAR HELIOCENTRIC CELESTIAL ARC CANVAS
// ========================================================
@Composable
fun SolarArcCanvas(isDark: Boolean) {
    val now = Calendar.getInstance()
    val minOfDay = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
    val fraction = minOfDay.toFloat() / 1440f

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val margin = 20.dp.toPx()

        // 1. Draw dashed arc representing sun trajectory path
        val path = Path().apply {
            moveTo(margin, h - 5)
            quadraticTo(w / 2, -15.dp.toPx(), w - margin, h - 5)
        }

        drawPath(
            path = path,
            color = if (isDark) Color(0x33FFB300) else Color(0x22FBC02D),
            style = Stroke(
                width = 2.dp.toPx(),
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                    floatArrayOf(10f, 10f), 0f
                )
            )
        )

        // 2. Interpolate sun sphere along the parabolic curve based on current fraction
        val sunX = margin + (w - 2 * margin) * fraction
        // Parabolic arc displacement formula
        val normalizedX = (fraction - 0.5f) * 2f // -1 to 1
        val sunY = (h - 10) - (h - 20) * (1f - normalizedX * normalizedX)

        // Draw Ambient Sun Aura
        drawCircle(
            color = if (isDark) Color(0x33FFEB3B) else Color(0x44FFB300),
            radius = 12.dp.toPx(),
            center = Offset(sunX, sunY)
        )

        // Draw Sun Core sphere
        drawCircle(
            color = Color(0xFFFFC107),
            radius = 6.dp.toPx(),
            center = Offset(sunX, sunY)
        )
    }
}

// =========================================================
// PRAYER TIME STATE INTRINSIC ACTIVE SELECTOR LOGIC
// =========================================================
private fun isCurrentActivePrayer(name: String, prayerTimes: Map<String, String>): Boolean {
    if (prayerTimes.isEmpty()) return false
    val now = Calendar.getInstance()
    val nowTotalSec = (now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)) * 60 + now.get(Calendar.SECOND)

    val sortedPrayers = listOf("Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha").mapNotNull { pName ->
        val timeStr = prayerTimes[pName] ?: return@mapNotNull null
        val parts = timeStr.split(":")
        if (parts.size != 2) return@mapNotNull null
        val h = parts[0].toIntOrNull() ?: return@mapNotNull null
        val m = parts[1].toIntOrNull() ?: return@mapNotNull null
        val totalSec = (h * 60 + m) * 60
        pName to totalSec
    }.sortedBy { it.second }

    if (sortedPrayers.isEmpty()) return false

    // Find indices
    val selfIdx = sortedPrayers.indexOfFirst { it.first == name }
    if (selfIdx == -1) return false

    val selfTime = sortedPrayers[selfIdx].second

    if (nowTotalSec >= selfTime) {
        val nextIdx = (selfIdx + 1) % sortedPrayers.size
        val nextTime = sortedPrayers[nextIdx].second
        if (nextIdx > selfIdx) {
            return nowTotalSec < nextTime
        } else {
            return true // It is Isha past current time, next is Fajr tomorrow
        }
    } else {
        if (name == "Isha") {
            val fajrTime = sortedPrayers.firstOrNull { it.first == "Fajr" }?.second ?: 0
            if (nowTotalSec < fajrTime) {
                return true // Before Fajr, Isha is active!
            }
        }
    }
    return false
}

// ========================================================
// TAILORED SPIRITUAL MOTIVATING CURIOSITY STRINGS
// ========================================================
fun getCuriosityMessage(name: String, countdown: String, lang: String): String {
    val nameLower = name.lowercase()
    return when (lang) {
        "ku" -> {
            when (nameLower) {
                "fajr" -> "✨ بەختەوەریی بەربەیان نزیکە: بەیانی پاش $countdown. دڵەکانمان بە نوێژ ڕۆشن بکەین."
                "sunrise" -> "🌅 گەردوون ڕۆشن دەبێتەوە: خۆرهەڵاتن پاش $countdown. بە زیکری خودا دەست پێبکە."
                "dhuhr" -> "🕊️ ساتێک بۆ ئارامی دڵت: نیوەڕۆ پاش $countdown. دەروازەکانی سۆز کراوەن."
                "asr" -> "☀️ نوری عەسر لە ئاسمانە: عەسر پاش $countdown. ئامادەی بۆ سوجدەی عیشق؟"
                "maghrib" -> "🌙 ئاوابوونی زێڕین و نزا: مەغریب پاش $countdown. ژیانت جوانتر بکە بە سوپاسگوزاری."
                "isha" -> "🌌 شەوێکی پڕ لە ئارامی: عیشا پاش $countdown. دڵت هێمن کەرەوە بە گەورەیی خودا."
                else -> "✨ کاتی عیبادەتی داهاتوو نزیک دەبێتەوە پاش $countdown."
            }
        }
        "ar" -> {
            when (nameLower) {
                "fajr" -> "✨ بركات الفجر تدنو: صلاة الفجر بعد $countdown. هل أنت جاهز لمناجاة الودود؟"
                "sunrise" -> "🌅 كوكب الصباح يشرق: الشروق بعد $countdown. ابدأ يومك بنور الذكر المبارك."
                "dhuhr" -> "🕊️ سكينة الظهيرة قادمة: الظهر بعد $countdown. تهيأ من أجل وقفة حبّ وسلام."
                "asr" -> "☀️ روعة العصر تقترب: العصر بعد $countdown. أقمْ صلاتك تنعمْ بحياتك."
                "maghrib" -> "🌙 شمس الغروب ونسمات الرجاء: المغرب بعد $countdown. الحمد لله والندى العذب."
                "isha" -> "🌌 طمأنينة الليل والسكون الفاخر: العشاء بعد $countdown. هدوء الكون يكتمل بفرضها."
                else -> "✨ تقترب الصلاة القادمة بنور وهدى بعد $countdown."
            }
        }
        else -> {
            when (nameLower) {
                "fajr" -> "✨ Dawn's whispers are near: Fajr begins in $countdown. Arise and find real peace."
                "sunrise" -> "🌅 Universe awakens in $countdown: Sunrise approaches. Start with divine gratitude."
                "dhuhr" -> "🕊️ Midday sanctuary in $countdown: Dhuhr calls. Ready to pause and align your soul?"
                "asr" -> "☀️ Golden hour descends: Asr will reach in $countdown. Stand in divine mindfulness."
                "maghrib" -> "🌙 Sacred dusk approaches: Maghrib begins in $countdown. Fill your home with light & thanks."
                "isha" -> "🌌 Peaceful starry night: Isha arrives in $countdown. Perfect time to quiet your mind in prayer."
                else -> "✨ The upcoming blessing of prayer is approaching in $countdown."
            }
        }
    }
}

// Logic to parse the current upcoming prayer
private fun calculateUpcomingPrayer(prayerTimes: Map<String, String>): Pair<String, String> {
    if (prayerTimes.isNullOrEmpty()) return "-" to "--:--:--"
    
    val now = Calendar.getInstance()
    val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
    val nowSeconds = now.get(Calendar.SECOND)
    val nowTotalSeconds = nowMinutes * 60 + nowSeconds

    // Convert prayer times to total seconds of the day
    val sortedPrayers = listOf("Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha").mapNotNull { name ->
        val timeStr = prayerTimes[name] ?: return@mapNotNull null
        val parts = timeStr.split(":")
        if (parts.size != 2) return@mapNotNull null
        val h = parts[0].toIntOrNull() ?: return@mapNotNull null
        val m = parts[1].toIntOrNull() ?: return@mapNotNull null
        val totalSec = (h * 60 + m) * 60
        Triple(name, totalSec, timeStr)
    }.sortedBy { it.second }

    if (sortedPrayers.isEmpty()) return "-" to "--:--:--"

    // Find next prayer after nowTotalSeconds
    val next = sortedPrayers.firstOrNull { it.second > nowTotalSeconds }
        ?: sortedPrayers.first() // If past Isha, next is Fajr tomorrow!

    val diffSeconds = if (next.second > nowTotalSeconds) {
        next.second - nowTotalSeconds
    } else {
        // Next prayer is tomorrow (morning)
        val dayInSec = 24 * 60 * 60
        (dayInSec - nowTotalSeconds) + next.second
    }

    val h = diffSeconds / 3600
    val m = (diffSeconds % 3600) / 60
    val s = diffSeconds % 60

    val countdownStr = String.format("%02d:%02d:%02d", h, m, s)
    return next.first to countdownStr
}

private fun calculateQiblaDirection(lat: Double, lng: Double): Double {
    // Kaaba coordinates
    val kLat = Math.toRadians(21.3891)
    val kLng = Math.toRadians(39.8579)
    val uLat = Math.toRadians(lat)
    val uLng = Math.toRadians(lng)
    
    val deltaLng = kLng - uLng
    val y = sin(deltaLng)
    val x = cos(uLat) * tan(kLat) - sin(uLat) * cos(deltaLng)
    var bearing = Math.toDegrees(atan2(y, x))
    bearing = (bearing + 360.0) % 360.0
    return bearing
}

data class OffsetConfig(
    val name: String,
    val value: Int,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun PrayerOffsetRow(
    name: String,
    value: Int,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onValueChange: (Int) -> Unit,
    isDark: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isDark) Color(0xFF141A16) else Color(0xFFF1F7F3))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isDark) Color(0xFFA5D6A7) else Color(0xFF4CAF50),
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDark) Color.White else Color.Black
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { onValueChange(value - 1) },
                modifier = Modifier
                    .size(28.dp)
                    .background(if (isDark) Color(0xFF2E3E33) else Color(0xFFC8E6C9), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Decrease",
                    tint = if (isDark) Color.White else Color(0xFF1B5E20),
                    modifier = Modifier.size(14.dp)
                )
            }

            val offsetText = if (value > 0) "+$value min" else if (value < 0) "$value min" else "0 min"
            Text(
                text = offsetText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = if (value != 0) {
                    if (isDark) Color(0xFFFFD54F) else Color(0xFFF57F17)
                } else {
                    if (isDark) Color.LightGray else Color.DarkGray
                },
                modifier = Modifier.widthIn(min = 52.dp),
                textAlign = TextAlign.Center
            )

            IconButton(
                onClick = { onValueChange(value + 1) },
                modifier = Modifier
                    .size(28.dp)
                    .background(if (isDark) Color(0xFF2E3E33) else Color(0xFFC8E6C9), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Increase",
                    tint = if (isDark) Color.White else Color(0xFF1B5E20),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
