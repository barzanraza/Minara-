package com.minra.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.minra.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class SyncUiState {
    object Idle : SyncUiState()
    object Syncing : SyncUiState()
    data class Success(val code: String, val count: Int, val duration: Long) : SyncUiState()
    data class Error(val message: String) : SyncUiState()
}

sealed class QuranUiState {
    object Idle : QuranUiState()
    object Loading : QuranUiState()
    data class Success(val ayahs: List<MergedAyah>) : QuranUiState()
    data class Error(val message: String) : QuranUiState()
}

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class AzkarViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AzkarDatabase.getDatabase(application)
    private val repository = AzkarRepository(database.azkarDao())
    val prefs = SettingsPreferences(application)
    private val syncEngine = SyncEngine(application, repository)

    // Quran Reader States
    private val _selectedQuranSurah = MutableStateFlow<Surah?>(null)
    val selectedQuranSurah: StateFlow<Surah?> = _selectedQuranSurah.asStateFlow()

    private val _quranLoadState = MutableStateFlow<QuranUiState>(QuranUiState.Idle)
    val quranLoadState: StateFlow<QuranUiState> = _quranLoadState.asStateFlow()

    // AI Spiritual Companion States
    private val _aiChatHistory = MutableStateFlow<List<ChatMessage>>(emptyList())
    val aiChatHistory: StateFlow<List<ChatMessage>> = _aiChatHistory.asStateFlow()

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    private val _selectedAiMood = MutableStateFlow("Normal")
    val selectedAiMood: StateFlow<String> = _selectedAiMood.asStateFlow()

    // Prayer configuration states
    private val _appFontSize = MutableStateFlow(prefs.appFontSize)
    val appFontSize: StateFlow<Float> = _appFontSize.asStateFlow()

    private val _appFontFamily = MutableStateFlow(prefs.appFontFamily)
    val appFontFamily: StateFlow<String> = _appFontFamily.asStateFlow()

    private val _prayerCountry = MutableStateFlow(prefs.prayerCountry)
    val prayerCountry: StateFlow<String> = _prayerCountry.asStateFlow()

    private val _prayerCity = MutableStateFlow(prefs.prayerCity)
    val prayerCity: StateFlow<String> = _prayerCity.asStateFlow()

    private val _prayerCalcMethod = MutableStateFlow(prefs.prayerCalcMethod)
    val prayerCalcMethod: StateFlow<String> = _prayerCalcMethod.asStateFlow()

    private val _offsetFajr = MutableStateFlow(prefs.offsetFajr)
    val offsetFajr: StateFlow<Int> = _offsetFajr.asStateFlow()

    private val _offsetSunrise = MutableStateFlow(prefs.offsetSunrise)
    val offsetSunrise: StateFlow<Int> = _offsetSunrise.asStateFlow()

    private val _offsetDhuhr = MutableStateFlow(prefs.offsetDhuhr)
    val offsetDhuhr: StateFlow<Int> = _offsetDhuhr.asStateFlow()

    private val _offsetAsr = MutableStateFlow(prefs.offsetAsr)
    val offsetAsr: StateFlow<Int> = _offsetAsr.asStateFlow()

    private val _offsetMaghrib = MutableStateFlow(prefs.offsetMaghrib)
    val offsetMaghrib: StateFlow<Int> = _offsetMaghrib.asStateFlow()

    private val _offsetIsha = MutableStateFlow(prefs.offsetIsha)
    val offsetIsha: StateFlow<Int> = _offsetIsha.asStateFlow()

    val prayerTimes: StateFlow<Map<String, String>> = combine<Any, Map<String, String>>(
        _prayerCountry,
        _prayerCity,
        _prayerCalcMethod,
        _offsetFajr,
        _offsetSunrise,
        _offsetDhuhr,
        _offsetAsr,
        _offsetMaghrib,
        _offsetIsha
    ) { params ->
        val country = params[0] as String
        val city = params[1] as String
        val calcMethod = params[2] as String
        val oFajr = params[3] as Int
        val oSunrise = params[4] as Int
        val oDhuhr = params[5] as Int
        val oAsr = params[6] as Int
        val oMaghrib = params[7] as Int
        val oIsha = params[8] as Int

        // Find matching city info
        val cityInfo = com.minra.data.PrayerTimesCalculator.countries
            .firstOrNull { it.nameEn.equals(country, ignoreCase = true) || it.nameKu.equals(country, ignoreCase = true) || it.nameAr.equals(country, ignoreCase = true) }
            ?.cities?.firstOrNull { it.nameEn.equals(city, ignoreCase = true) || it.nameKu.equals(city, ignoreCase = true) || it.nameAr.equals(city, ignoreCase = true) }
            ?: com.minra.data.PrayerTimesCalculator.countries[0].cities[0] // Fallback to Baghdad

        val today = java.util.Calendar.getInstance()
        val year = today.get(java.util.Calendar.YEAR)
        val month = today.get(java.util.Calendar.MONTH) + 1
        val day = today.get(java.util.Calendar.DAY_OF_MONTH)

        com.minra.data.PrayerTimesCalculator.calculateTimes(
            year = year,
            month = month,
            day = day,
            lat = cityInfo.latitude,
            lng = cityInfo.longitude,
            timezone = cityInfo.timezone,
            calcMethod = calcMethod,
            offsetFajr = oFajr,
            offsetSunrise = oSunrise,
            offsetDhuhr = oDhuhr,
            offsetAsr = oAsr,
            offsetMaghrib = oMaghrib,
            offsetIsha = oIsha
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyMap()
    )

    fun updateLocation(country: String, city: String) {
        prefs.prayerCountry = country
        prefs.prayerCity = city
        _prayerCountry.value = country
        _prayerCity.value = city
    }

    fun updatePrayerCalcMethod(method: String) {
        prefs.prayerCalcMethod = method
        _prayerCalcMethod.value = method
    }

    fun updateOffset(prayerName: String, value: Int) {
        when (prayerName.lowercase()) {
            "fajr" -> { prefs.offsetFajr = value; _offsetFajr.value = value }
            "sunrise" -> { prefs.offsetSunrise = value; _offsetSunrise.value = value }
            "dhuhr" -> { prefs.offsetDhuhr = value; _offsetDhuhr.value = value }
            "asr" -> { prefs.offsetAsr = value; _offsetAsr.value = value }
            "maghrib" -> { prefs.offsetMaghrib = value; _offsetMaghrib.value = value }
            "isha" -> { prefs.offsetIsha = value; _offsetIsha.value = value }
        }
    }

    // UI Configuration States
    private val _currentLanguage = MutableStateFlow(prefs.selectedLanguage)
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    private val _themeMode = MutableStateFlow(prefs.themeMode)
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(prefs.isBiometricEnabled)
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    // Unlock Gate state for Biometrics
    private val _isUnlocked = MutableStateFlow(!prefs.isBiometricEnabled)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    // Selected category for filtering ("all", "morning", "evening", "sleep", "custom")
    private val _selectedCategory = MutableStateFlow("all")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Loaded list of Azkars based on category
    val azkarList: StateFlow<List<AzkarEntity>> = combine(
        repository.allAzkar,
        _selectedCategory
    ) { all, category ->
        if (category == "all") all else all.filter { it.category == category }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allAzkarList: StateFlow<List<AzkarEntity>> = repository.allAzkar.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Sync state
    private val _syncState = MutableStateFlow<SyncUiState>(SyncUiState.Idle)
    val syncState: StateFlow<SyncUiState> = _syncState.asStateFlow()

    // Khatm (Quran Completion) tracker states
    private val _khatmPagesRead = MutableStateFlow(prefs.khatmPagesRead)
    val khatmPagesRead: StateFlow<Int> = _khatmPagesRead.asStateFlow()

    private val _khatmTargetDays = MutableStateFlow(prefs.khatmTargetDays)
    val khatmTargetDays: StateFlow<Int> = _khatmTargetDays.asStateFlow()

    private val _khatmBookmarkSurah = MutableStateFlow(prefs.khatmBookmarkSurah)
    val khatmBookmarkSurah: StateFlow<String> = _khatmBookmarkSurah.asStateFlow()

    private val _khatmBookmarkVerse = MutableStateFlow(prefs.khatmBookmarkVerse)
    val khatmBookmarkVerse: StateFlow<Int> = _khatmBookmarkVerse.asStateFlow()

    // 99 Names: Set of IDs that are memorized (e.g. "1", "2")
    private val _memorizedNames = MutableStateFlow(prefs.memorizedNames)
    val memorizedNames: StateFlow<Set<String>> = _memorizedNames.asStateFlow()

    private val _tasbihFeedbackProfile = MutableStateFlow(prefs.tasbihFeedbackProfile)
    val tasbihFeedbackProfile: StateFlow<String> = _tasbihFeedbackProfile.asStateFlow()

    init {
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    fun unlockApp() {
        _isUnlocked.value = true
    }

    fun lockApp() {
        if (prefs.isBiometricEnabled) {
            _isUnlocked.value = false
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun changeLanguage(langCode: String) {
        prefs.selectedLanguage = langCode
        _currentLanguage.value = langCode
    }

    fun changeTheme(mode: String) {
        prefs.themeMode = mode
        _themeMode.value = mode
    }

    fun toggleBiometric(enabled: Boolean) {
        prefs.isBiometricEnabled = enabled
        _isBiometricEnabled.value = enabled
        if (!enabled) {
            _isUnlocked.value = true
        } else {
            _isUnlocked.value = false
        }
    }

    fun incrementCount(azkar: AzkarEntity, onTargetReached: () -> Unit = {}) {
        viewModelScope.launch {
            val newProgress = azkar.currentCount + 1
            // Lock at target or let it exceed? Safe increment up to target count is good, but allowing overshoot is also fine. Let's lock at target for beautiful completion loops!
            if (azkar.currentCount < azkar.targetCount) {
                val completed = newProgress >= azkar.targetCount
                repository.updateProgress(azkar.id, newProgress, completed)
                if (completed) {
                    onTargetReached()
                }
            }
        }
    }

    fun decrementCount(azkar: AzkarEntity) {
        viewModelScope.launch {
            if (azkar.currentCount > 0) {
                val newProgress = azkar.currentCount - 1
                val completed = newProgress >= azkar.targetCount
                repository.updateProgress(azkar.id, newProgress, completed)
            }
        }
    }

    fun resetItemCount(azkar: AzkarEntity) {
        viewModelScope.launch {
            repository.updateProgress(azkar.id, 0, false)
        }
    }

    fun toggleFavorite(azkar: AzkarEntity) {
        viewModelScope.launch {
            repository.updateAzkar(azkar.copy(favorite = !azkar.favorite))
        }
    }

    fun addCustomAzkar(textAr: String, textKu: String, textEn: String, target: Int) {
        viewModelScope.launch {
            val azkar = AzkarEntity(
                category = "custom",
                textAr = textAr,
                textKu = textKu,
                textEn = textEn,
                targetCount = target,
                currentCount = 0
            )
            repository.insertAzkar(azkar)
        }
    }

    fun updateCustomAzkar(azkar: AzkarEntity) {
        viewModelScope.launch {
            repository.updateAzkar(azkar)
        }
    }

    fun deleteAzkar(azkar: AzkarEntity) {
        viewModelScope.launch {
            repository.deleteAzkar(azkar)
        }
    }

    fun resetAllDailyProgress() {
        viewModelScope.launch {
            repository.resetDailyCounts()
        }
    }

    fun launchCloudSync() {
        viewModelScope.launch {
            _syncState.value = SyncUiState.Syncing
            val result = syncEngine.performCloudSync()
            _syncState.value = when (result) {
                is SyncResult.Success -> SyncUiState.Success(
                    code = result.syncCode,
                    count = result.itemsSyncedCount,
                    duration = result.durationMs
                )
                is SyncResult.Error -> SyncUiState.Error(result.message)
            }
        }
    }
    
    fun dismissSyncState() {
        _syncState.value = SyncUiState.Idle
    }

    fun updateKhatmPagesRead(pages: Int) {
        val bounded = pages.coerceIn(0, 604)
        prefs.khatmPagesRead = bounded
        _khatmPagesRead.value = bounded
    }

    fun updateKhatmTargetDays(days: Int) {
        val bounded = days.coerceIn(1, 365)
        prefs.khatmTargetDays = bounded
        _khatmTargetDays.value = bounded
    }

    fun updateKhatmBookmark(surah: String, verse: Int) {
        prefs.khatmBookmarkSurah = surah
        prefs.khatmBookmarkVerse = verse
        _khatmBookmarkSurah.value = surah
        _khatmBookmarkVerse.value = verse
    }

    fun toggleNameMemorized(id: String) {
        val currentSet = prefs.memorizedNames.toMutableSet()
        if (currentSet.contains(id)) {
            currentSet.remove(id)
        } else {
            currentSet.add(id)
        }
        prefs.memorizedNames = currentSet
        _memorizedNames.value = currentSet
    }

    fun updateTasbihFeedbackProfile(profile: String) {
        prefs.tasbihFeedbackProfile = profile
        _tasbihFeedbackProfile.value = profile
    }

    // --- Quran Reader Logic ---
    fun selectSurah(surah: Surah?) {
        _selectedQuranSurah.value = surah
        if (surah == null) {
            _quranLoadState.value = QuranUiState.Idle
        } else {
            loadSurah(surah.number)
        }
    }

    fun loadSurah(surahNumber: Int) {
        viewModelScope.launch {
            _quranLoadState.value = QuranUiState.Loading
            try {
                val mergedAyahs = QuranService.fetchMergedSurah(surahNumber)
                _quranLoadState.value = QuranUiState.Success(mergedAyahs)
                
                // Update Khatm visual bookmark if it's currently empty
                if (prefs.khatmBookmarkSurah.isEmpty() || prefs.khatmBookmarkSurah == "None") {
                    val surahName = QuranData.surahs.find { it.number == surahNumber }?.englishName ?: "Surah $surahNumber"
                    updateKhatmBookmark(surahName, 1)
                }
            } catch (e: Exception) {
                _quranLoadState.value = QuranUiState.Error(e.localizedMessage ?: "Network connection failed")
            }
        }
    }

    // --- Gemini AI Spiritual Companion Logic ---
    fun setAiMood(mood: String) {
        _selectedAiMood.value = mood
    }

    fun clearAiChat() {
        _aiChatHistory.value = emptyList()
    }

    fun askRuhiAI(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty()) return

        val userMsg = ChatMessage(text = trimmed, isUser = true)
        _aiChatHistory.value = _aiChatHistory.value + userMsg

        viewModelScope.launch {
            _isAiGenerating.value = true
            try {
                val responseText = GeminiService.getSpiritualGuidance(
                    prompt = trimmed,
                    userLanguage = prefs.selectedLanguage,
                    spiritualMood = _selectedAiMood.value
                )
                val aiMsg = ChatMessage(text = responseText, isUser = false)
                _aiChatHistory.value = _aiChatHistory.value + aiMsg
            } catch (e: Exception) {
                val errMsg = when (prefs.selectedLanguage) {
                    "ku" -> "ببوورە، پێوەستبوونەکە بڕدرا: ${e.localizedMessage}"
                    "ar" -> "خطأ في الاتصال بالخادم: ${e.localizedMessage}"
                    else -> "Connection failed: ${e.localizedMessage}"
                }
                _aiChatHistory.value = _aiChatHistory.value + ChatMessage(text = errMsg, isUser = false)
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    // --- Audio Streaming & TTS features ---
    private var tts: android.speech.tts.TextToSpeech? = null
    private val _isTtsReady = MutableStateFlow(false)
    val isTtsReady: StateFlow<Boolean> = _isTtsReady.asStateFlow()

    private val _currentlyPlayingAzkarId = MutableStateFlow<Int?>(null)
    val currentlyPlayingAzkarId: StateFlow<Int?> = _currentlyPlayingAzkarId.asStateFlow()

    private var mediaPlayer: android.media.MediaPlayer? = null

    private val _currentPlaySurahNumber = MutableStateFlow<Int?>(null)
    val currentPlaySurahNumber: StateFlow<Int?> = _currentPlaySurahNumber.asStateFlow()

    private val _currentPlayAyahAbsolute = MutableStateFlow<Int?>(null)
    val currentPlayAyahAbsolute: StateFlow<Int?> = _currentPlayAyahAbsolute.asStateFlow()

    private val _isPlayingQuran = MutableStateFlow(false)
    val isPlayingQuran: StateFlow<Boolean> = _isPlayingQuran.asStateFlow()

    private val _quranPlaybackError = MutableStateFlow<String?>(null)
    val quranPlaybackError: StateFlow<String?> = _quranPlaybackError.asStateFlow()

    private val _selectedReciterId = MutableStateFlow("ar.alafasy") // Default
    val selectedReciterId: StateFlow<String> = _selectedReciterId.asStateFlow()

    // Reciter configuration representation
    data class Reciter(
        val id: String, 
        val nameEn: String, 
        val nameKu: String, 
        val nameAr: String, 
        val networkId: String
    )

    val reciters = listOf(
        Reciter("ar.alafasy", "Mishary Rashid Alafasy", "میشاری ڕاشد ئەلعەفاسی", "مشاري راشد العفاسي", "ar.alafasy"),
        Reciter("ar.abdurrahmaansudais", "Abdurrahman As-Sudais", "عەبدولرەحمان ئەلسودەیس", "عبدالرحمن السديس", "ar.abdurrahmaansudais"),
        Reciter("ar.abdulbasitmurattal", "Abdul Basit (Murattal)", "عەبدولباست عەبدولسەمەد", "عبد الباسط عبد الصمد", "ar.abdulbasitmurattal"),
        Reciter("ar.mahermuaiqly", "Maher Al Muaiqly", "ماهیر ئەلموعەیقلی", "ماهر المعيقلي", "ar.mahermuaiqly"),
        Reciter("ar.saoodshuraym", "Saud Al-Shuraim", "سعود ئەلشڕەیم", "سعود الشريم", "ar.saoodshuraym"),
        Reciter("ar.husary", "Mahmoud Khalil Al-Husary", "مەحمود خەلیل ئەلحوسەری", "محمود خليل الحصري", "ar.husary"),
        Reciter("ar.minshawi", "Muhammad Siddiq Al-Minshawi", "محەمەد سدیق مەنشاوی", "محمد صديق المنشاوي", "ar.minshawi"),
        Reciter("ar.ahmedajamy", "Ahmed Al-Ajmi", "ئەحمەد ئەل عەجمی", "أحمد علي العجمي", "ar.ahmedajamy"),
        Reciter("ar.muhammadayyoub", "Muhammad Ayyub", "محەممەد ئەیيوب", "محمد أيوب", "ar.muhammadayyoub")
    )

    init {
        try {
            tts = android.speech.tts.TextToSpeech(application) { status ->
                if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                    tts?.language = java.util.Locale("ar")
                    _isTtsReady.value = true
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun toggleSpeakAzkar(id: Int, text: String) {
        if (_currentlyPlayingAzkarId.value == id) {
            stopSpeaking()
        } else {
            stopQuranAudio() // Stop Quran audio stream if active
            _currentlyPlayingAzkarId.value = id
            tts?.let { player ->
                player.language = java.util.Locale("ar")
                
                // For modern devices, specify the utterance ID to listen to completion
                val params = android.os.Bundle().apply {
                    putString(android.speech.tts.TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, id.toString())
                }
                
                player.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        if (_currentlyPlayingAzkarId.value == id) {
                            _currentlyPlayingAzkarId.value = null
                        }
                    }
                    override fun onError(utteranceId: String?) {
                        if (_currentlyPlayingAzkarId.value == id) {
                            _currentlyPlayingAzkarId.value = null
                        }
                    }
                })
                
                player.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, params, id.toString())
            }
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _currentlyPlayingAzkarId.value = null
    }

    fun getQuranAudioUrlForAyah(absoluteNumber: Int, networkId: String): String {
        return "https://cdn.islamic.network/quran/audio/128/$networkId/$absoluteNumber.mp3"
    }

    fun togglePlayAyah(ayahAbsolute: Int, surahNumber: Int) {
        stopSpeaking() // Stop Azkar TTS if running
        
        if (_currentPlayAyahAbsolute.value == ayahAbsolute) {
            if (_isPlayingQuran.value) {
                mediaPlayer?.pause()
                _isPlayingQuran.value = false
            } else {
                mediaPlayer?.start()
                _isPlayingQuran.value = true
            }
        } else {
            playAyahAudio(ayahAbsolute, surahNumber)
        }
    }

    private fun playAyahAudio(ayahAbsolute: Int, surahNumber: Int) {
        _quranPlaybackError.value = null
        _currentPlaySurahNumber.value = surahNumber
        _currentPlayAyahAbsolute.value = ayahAbsolute
        _isPlayingQuran.value = false
        val reciter = reciters.firstOrNull { it.id == _selectedReciterId.value } ?: reciters[0]
        
        try {
            mediaPlayer?.release()
            mediaPlayer = android.media.MediaPlayer().apply {
                setAudioStreamType(android.media.AudioManager.STREAM_MUSIC)
                setDataSource(getQuranAudioUrlForAyah(ayahAbsolute, reciter.networkId))
                setOnPreparedListener {
                    start()
                    _isPlayingQuran.value = true
                }
                setOnCompletionListener {
                    val state = _quranLoadState.value
                    if (state is QuranUiState.Success) {
                        val idx = state.ayahs.indexOfFirst { it.absoluteNumber == ayahAbsolute }
                        if (idx != -1 && idx + 1 < state.ayahs.size) {
                            playAyahAudio(state.ayahs[idx + 1].absoluteNumber, surahNumber)
                        } else {
                            _isPlayingQuran.value = false
                            _currentPlayAyahAbsolute.value = null
                            _currentPlaySurahNumber.value = null
                        }
                    } else {
                        _isPlayingQuran.value = false
                        _currentPlayAyahAbsolute.value = null
                        _currentPlaySurahNumber.value = null
                    }
                }
                setOnErrorListener { _, what, extra ->
                    _quranPlaybackError.value = "Playback Error code: $what"
                    _isPlayingQuran.value = false
                    _currentPlayAyahAbsolute.value = null
                    _currentPlaySurahNumber.value = null
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            _quranPlaybackError.value = e.localizedMessage ?: "Failed to buffer audio link"
            _isPlayingQuran.value = false
            _currentPlayAyahAbsolute.value = null
            _currentPlaySurahNumber.value = null
        }
    }

    fun togglePlayQuran(surahNumber: Int) {
        stopSpeaking()
        val state = _quranLoadState.value
        if (state !is QuranUiState.Success) return

        if (_currentPlaySurahNumber.value == surahNumber) {
            if (_isPlayingQuran.value) {
                mediaPlayer?.pause()
                _isPlayingQuran.value = false
            } else {
                mediaPlayer?.start()
                _isPlayingQuran.value = true
            }
        } else {
            val firstAyah = state.ayahs.firstOrNull()?.absoluteNumber ?: return
            playAyahAudio(firstAyah, surahNumber)
        }
    }

    fun changeReciter(reciterId: String) {
        _selectedReciterId.value = reciterId
        val currentAyah = _currentPlayAyahAbsolute.value
        val currentSurah = _currentPlaySurahNumber.value
        if (currentAyah != null && currentSurah != null && _isPlayingQuran.value) {
            playAyahAudio(currentAyah, currentSurah)
        }
    }

    fun stopQuranAudio() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _isPlayingQuran.value = false
        _currentPlaySurahNumber.value = null
        _currentPlayAyahAbsolute.value = null
    }

    override fun onCleared() {
        super.onCleared()
        try {
            tts?.shutdown()
            mediaPlayer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
