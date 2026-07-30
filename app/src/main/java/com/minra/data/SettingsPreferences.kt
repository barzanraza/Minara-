package com.minra.data

import android.content.Context
import android.content.SharedPreferences

class SettingsPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("azkar_settings", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LANGUAGE = "key_app_language"
        private const val KEY_DARK_MODE = "key_dark_mode"
        private const val KEY_BIOMETRIC_LOCK = "key_biometric_lock"
        private const val KEY_REMINDER_MORNING = "key_reminder_morning_enabled"
        private const val KEY_REMINDER_EVENING = "key_reminder_evening_enabled"
        private const val KEY_REMINDER_MORNING_TIME = "key_reminder_morning_time" // "HH:mm"
        private const val KEY_REMINDER_EVENING_TIME = "key_reminder_evening_time" // "HH:mm"
        private const val KEY_SYNCED_TIMESTAMP = "key_last_synced_timestamp"
        private const val KEY_PRAYER_COUNTRY = "key_prayer_country"
        private const val KEY_PRAYER_CITY = "key_prayer_city"
        private const val KEY_PRAYER_CALC_METHOD = "key_prayer_calc_method"
        private const val KEY_OFFSET_FAJR = "key_offset_fajr"
        private const val KEY_OFFSET_SUNRISE = "key_offset_sunrise"
        private const val KEY_OFFSET_DHUHR = "key_offset_dhuhr"
        private const val KEY_OFFSET_ASR = "key_offset_asr"
        private const val KEY_OFFSET_MAGHRIB = "key_offset_maghrib"
        private const val KEY_OFFSET_ISHA = "key_offset_isha"
        private const val KEY_FAJR_NOTIF = "key_fajr_notif"
        private const val KEY_DHUHR_NOTIF = "key_dhuhr_notif"
        private const val KEY_ASR_NOTIF = "key_asr_notif"
        private const val KEY_MAGHRIB_NOTIF = "key_maghrib_notif"
        private const val KEY_ISHA_NOTIF = "key_isha_notif"
        private const val KEY_SUNRISE_NOTIF = "key_sunrise_notif"

        // Khatm & 99 Names & Haptics Keys
        private const val KEY_KHATM_PAGES_READ = "key_khatm_pages_completed"
        private const val KEY_KHATM_TARGET_DAYS = "key_khatm_target_days"
        private const val KEY_KHATM_SURAH = "key_khatm_bookmark_surah"
        private const val KEY_KHATM_VERSE = "key_khatm_bookmark_verse"
        private const val KEY_MEMORIZED_NAMES = "key_memorized_names_set"
        private const val KEY_TASBIH_FEEDBACK = "key_tasbih_feedback_profile"
        private const val KEY_APP_FONT_SIZE = "key_app_font_size"
        private const val KEY_APP_FONT_FAMILY = "key_app_font_family"
    }

    var selectedLanguage: String
        get() = prefs.getString(KEY_LANGUAGE, "ku") ?: "ku"
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    // "system", "dark", "light"
    var themeMode: String
        get() = prefs.getString(KEY_DARK_MODE, "system") ?: "system"
        set(value) = prefs.edit().putString(KEY_DARK_MODE, value).apply()

    var isBiometricEnabled: Boolean
        get() = prefs.getBoolean(KEY_BIOMETRIC_LOCK, false)
        set(value) = prefs.edit().putBoolean(KEY_BIOMETRIC_LOCK, value).apply()

    var isMorningReminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_REMINDER_MORNING, true)
        set(value) = prefs.edit().putBoolean(KEY_REMINDER_MORNING, value).apply()

    var isEveningReminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_REMINDER_EVENING, true)
        set(value) = prefs.edit().putBoolean(KEY_REMINDER_EVENING, value).apply()

    var morningReminderTime: String
        get() = prefs.getString(KEY_REMINDER_MORNING_TIME, "06:00") ?: "06:00"
        set(value) = prefs.edit().putString(KEY_REMINDER_MORNING_TIME, value).apply()

    var eveningReminderTime: String
        get() = prefs.getString(KEY_REMINDER_EVENING_TIME, "17:00") ?: "17:00"
        set(value) = prefs.edit().putString(KEY_REMINDER_EVENING_TIME, value).apply()

    var lastSyncedTimestamp: Long
        get() = prefs.getLong(KEY_SYNCED_TIMESTAMP, 0L)
        set(value) = prefs.edit().putLong(KEY_SYNCED_TIMESTAMP, value).apply()

    var prayerCountry: String
        get() = prefs.getString(KEY_PRAYER_COUNTRY, "Iraq") ?: "Iraq"
        set(value) = prefs.edit().putString(KEY_PRAYER_COUNTRY, value).apply()

    var prayerCity: String
        get() = prefs.getString(KEY_PRAYER_CITY, "Sulaymaniyah") ?: "Sulaymaniyah"
        set(value) = prefs.edit().putString(KEY_PRAYER_CITY, value).apply()

    var prayerCalcMethod: String
        get() = prefs.getString(KEY_PRAYER_CALC_METHOD, "krg_awqaf") ?: "krg_awqaf"
        set(value) = prefs.edit().putString(KEY_PRAYER_CALC_METHOD, value).apply()

    var offsetFajr: Int
        get() = prefs.getInt(KEY_OFFSET_FAJR, 7)
        set(value) = prefs.edit().putInt(KEY_OFFSET_FAJR, value).apply()

    var offsetSunrise: Int
        get() = prefs.getInt(KEY_OFFSET_SUNRISE, 0)
        set(value) = prefs.edit().putInt(KEY_OFFSET_SUNRISE, value).apply()

    var offsetDhuhr: Int
        get() = prefs.getInt(KEY_OFFSET_DHUHR, 4)
        set(value) = prefs.edit().putInt(KEY_OFFSET_DHUHR, value).apply()

    var offsetAsr: Int
        get() = prefs.getInt(KEY_OFFSET_ASR, 0)
        set(value) = prefs.edit().putInt(KEY_OFFSET_ASR, value).apply()

    var offsetMaghrib: Int
        get() = prefs.getInt(KEY_OFFSET_MAGHRIB, 3)
        set(value) = prefs.edit().putInt(KEY_OFFSET_MAGHRIB, value).apply()

    var offsetIsha: Int
        get() = prefs.getInt(KEY_OFFSET_ISHA, 0)
        set(value) = prefs.edit().putInt(KEY_OFFSET_ISHA, value).apply()

    var isFajrNotificationEnabled: Boolean
        get() = prefs.getBoolean(KEY_FAJR_NOTIF, true)
        set(value) = prefs.edit().putBoolean(KEY_FAJR_NOTIF, value).apply()

    var isDhuhrNotificationEnabled: Boolean
        get() = prefs.getBoolean(KEY_DHUHR_NOTIF, true)
        set(value) = prefs.edit().putBoolean(KEY_DHUHR_NOTIF, value).apply()

    var isAsrNotificationEnabled: Boolean
        get() = prefs.getBoolean(KEY_ASR_NOTIF, true)
        set(value) = prefs.edit().putBoolean(KEY_ASR_NOTIF, value).apply()

    var isMaghribNotificationEnabled: Boolean
        get() = prefs.getBoolean(KEY_MAGHRIB_NOTIF, true)
        set(value) = prefs.edit().putBoolean(KEY_MAGHRIB_NOTIF, value).apply()

    var isIshaNotificationEnabled: Boolean
        get() = prefs.getBoolean(KEY_ISHA_NOTIF, true)
        set(value) = prefs.edit().putBoolean(KEY_ISHA_NOTIF, value).apply()

    var isSunriseNotificationEnabled: Boolean
        get() = prefs.getBoolean(KEY_SUNRISE_NOTIF, false)
        set(value) = prefs.edit().putBoolean(KEY_SUNRISE_NOTIF, value).apply()

    var khatmPagesRead: Int
        get() = prefs.getInt(KEY_KHATM_PAGES_READ, 0)
        set(value) = prefs.edit().putInt(KEY_KHATM_PAGES_READ, value).apply()

    var khatmTargetDays: Int
        get() = prefs.getInt(KEY_KHATM_TARGET_DAYS, 30)
        set(value) = prefs.edit().putInt(KEY_KHATM_TARGET_DAYS, value).apply()

    var khatmBookmarkSurah: String
        get() = prefs.getString(KEY_KHATM_SURAH, "Al-Fatihah") ?: "Al-Fatihah"
        set(value) = prefs.edit().putString(KEY_KHATM_SURAH, value).apply()

    var khatmBookmarkVerse: Int
        get() = prefs.getInt(KEY_KHATM_VERSE, 1)
        set(value) = prefs.edit().putInt(KEY_KHATM_VERSE, value).apply()

    var memorizedNames: Set<String>
        get() = prefs.getStringSet(KEY_MEMORIZED_NAMES, emptySet()) ?: emptySet()
        set(value) = prefs.edit().putStringSet(KEY_MEMORIZED_NAMES, value).apply()

    var appFontSize: Float
        get() = prefs.getFloat(KEY_APP_FONT_SIZE, 1f)
        set(value) = prefs.edit().putFloat(KEY_APP_FONT_SIZE, value).apply()

    var appFontFamily: String
        get() = prefs.getString(KEY_APP_FONT_FAMILY, "standard") ?: "standard"
        set(value) = prefs.edit().putString(KEY_APP_FONT_FAMILY, value).apply()

    var tasbihFeedbackProfile: String
        get() = prefs.getString(KEY_TASBIH_FEEDBACK, "classic") ?: "classic"
        set(value) = prefs.edit().putString(KEY_TASBIH_FEEDBACK, value).apply()
}
