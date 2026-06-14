package com.minra.data

import java.util.Calendar
import kotlin.math.*

object PrayerTimesCalculator {
    
    data class CityInfo(
        val nameEn: String,
        val nameKu: String,
        val nameAr: String,
        val latitude: Double,
        val longitude: Double,
        val timezone: Double
    )

    data class CountryInfo(
        val nameEn: String,
        val nameKu: String,
        val nameAr: String,
        val cities: List<CityInfo>
    )

    val countries = listOf(
        CountryInfo(
            nameEn = "Iraq",
            nameKu = "عێراق",
            nameAr = "العراق",
            cities = listOf(
                CityInfo("Baghdad", "بەغداد", "بغداد", 33.3152, 44.3661, 3.0),
                CityInfo("Erbil (Hewlêr)", "هەولێر", "أربيل", 36.1911, 44.0091, 3.0),
                CityInfo("Sulaymaniyah", "سلێمانی", "السليمانية", 35.5620, 45.4375, 3.0),
                CityInfo("Duhok", "دۆهۆک", "دهوك", 36.8601, 42.9882, 3.0),
                CityInfo("Mosul", "مووسڵ", "الموصل", 36.3489, 43.1577, 3.0),
                CityInfo("Basra", "بەسرە", "البصرة", 30.5081, 47.7835, 3.0),
                CityInfo("Kirkuk", "کەرکووک", "كركوك", 35.4687, 44.3922, 3.0),
                CityInfo("Najaf", "نەجەف", "النجف", 31.9959, 44.3548, 3.0),
                CityInfo("Karbala", "کەربەلا", "كربلاء", 32.6160, 44.0248, 3.0),
                CityInfo("Halabja", "هەڵەبجە", "حلبجة", 35.1778, 45.9861, 3.0),
                CityInfo("Nasiriyah", "ناسیریە", "الناصرية", 31.0575, 46.2573, 3.0),
                CityInfo("Amara", "عەمارە", "العمارة", 31.8413, 47.1444, 3.0),
                CityInfo("Samarra", "سامەڕا", "سامراء", 34.1983, 43.8742, 3.0),
                CityInfo("Tikrit", "تکریت", "تكريت", 34.6074, 43.6782, 3.0),
                CityInfo("Ramadi", "ڕەمادی", "الرمادي", 33.4215, 43.3039, 3.0),
                CityInfo("Diwaniyah", "دیوانیە", "الديوانية", 31.9918, 44.9254, 3.0),
                CityInfo("Kut", "کووت", "الكوت", 32.5113, 45.8150, 3.0),
                CityInfo("Baqubah", "باقووبە", "بعقوبة", 33.7439, 44.6461, 3.0),
                CityInfo("Zakho", "زاخۆ", "زاخو", 37.1436, 42.6841, 3.0),
                CityInfo("Soran", "سۆران", "سوران", 36.6500, 44.5333, 3.0),
                CityInfo("Ranya", "ڕانیە", "رانية", 36.2553, 44.8824, 3.0),
                CityInfo("Kalar", "کەلار", "كلار", 34.6253, 45.3122, 3.0)
            )
        ),
        CountryInfo(
            nameEn = "Saudi Arabia",
            nameKu = "عەرەبستانی سعودی",
            nameAr = "المملكة العربية السعودية",
            cities = listOf(
                CityInfo("Makkah", "مەککە", "مكة المكرمة", 21.3891, 39.8579, 3.0),
                CityInfo("Madinah", "مەدینە", "المدينة المنورة", 24.4672, 39.6111, 3.0),
                CityInfo("Riyadh", "ڕیاز", "الرياض", 24.7136, 46.6753, 3.0),
                CityInfo("Jeddah", "جەددە", "جدة", 21.5433, 39.1728, 3.0)
            )
        ),
        CountryInfo(
            nameEn = "Turkey",
            nameKu = "تورکیا",
            nameAr = "تركيا",
            cities = listOf(
                CityInfo("Istanbul", "ئەستەمبوڵ", "إسطنبول", 41.0082, 28.9784, 3.0),
                CityInfo("Ankara", "ئەنکەرە", "أنقرة", 39.9334, 32.8597, 3.0),
                CityInfo("Izmir", "ئیزمیر", "إزمير", 38.4192, 27.1389, 3.0),
                CityInfo("Gaziantep", "گازی عەنتاب", "غازي عنتاب", 37.0662, 37.3833, 3.0)
            )
        ),
        CountryInfo(
            nameEn = "Egypt",
            nameKu = "میسر",
            nameAr = "مصر",
            cities = listOf(
                CityInfo("Cairo", "قاهیرە", "القاهرة", 30.0444, 31.2357, 2.0),
                CityInfo("Alexandria", "ئەلەکسیاندریا", "الإسكندرية", 31.2001, 29.9187, 2.0)
            )
        ),
        CountryInfo(
            nameEn = "United Arab Emirates",
            nameKu = "ئیمارات",
            nameAr = "الإمارات العربية المتحدة",
            cities = listOf(
                CityInfo("Dubai", "دوبەی", "دبي", 25.2048, 55.2708, 4.0),
                CityInfo("Abu Dhabi", "ئەبو زەبی", "أبو ظبي", 24.4539, 54.3773, 4.0)
            )
        ),
        CountryInfo(
            nameEn = "United Kingdom",
            nameKu = "شانشینی یەکگرتوو",
            nameAr = "المملكة المتحدة",
            cities = listOf(
                CityInfo("London", "لەندەن", "لندن", 51.5074, -0.1278, 0.0),
                CityInfo("Birmingham", "بیرمینگهام", "برمنغهام", 52.4862, -1.8904, 0.0)
            )
        ),
        CountryInfo(
            nameEn = "United States",
            nameKu = "ویلایەتە یەکگرتووەکان",
            nameAr = "الولايات المتحدة",
            cities = listOf(
                CityInfo("New York", "نیویۆرک", "نيويورك", 40.7128, -74.0060, -5.0),
                CityInfo("Los Angeles", "لۆس ئەنجلس", "لوس أنجلوس", 34.0522, -118.2437, -8.0)
            )
        )
    )

    private fun degToRad(deg: Double): Double = deg * PI / 180.0
    private fun radToDeg(rad: Double): Double = rad * 180.0 / PI

    private fun normalize(value: Double, max: Double): Double {
        var v = value % max
        if (v < 0) v += max
        return v
    }

    fun calculateTimes(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lng: Double,
        timezone: Double,
        calcMethod: String = "sunni_mwl",
        offsetFajr: Int = 0,
        offsetSunrise: Int = 0,
        offsetDhuhr: Int = 0,
        offsetAsr: Int = 0,
        offsetMaghrib: Int = 0,
        offsetIsha: Int = 0
    ): Map<String, String> {
        var fAngle = 18.0
        var iAngle = 17.0
        var isUmmAlQura = false
        var isJafari = false

        when (calcMethod) {
            "krg_awqaf" -> {
                // Official KRG Ministry of Awqaf / Iraq Sunni Waqf uses 15.0 for Fajr and 14.0 for Isha
                fAngle = 15.0
                iAngle = 14.0
            }
            "sunni_mwl" -> {
                fAngle = 18.0
                iAngle = 17.0
            }
            "sunni_un" -> {
                fAngle = 18.5
                isUmmAlQura = true
            }
            "sunni_egas" -> {
                fAngle = 19.5
                iAngle = 17.5
            }
            "shia_jafari" -> {
                fAngle = 15.0
                iAngle = 14.0
                isJafari = true
            }
            else -> {
                fAngle = 18.5
                iAngle = 17.5
            }
        }

        val calendar = Calendar.getInstance().apply {
            set(year, month - 1, day, 12, 0, 0)
        }
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)

        val d = dayOfYear.toDouble()
        val a = degToRad(360.0 * (d - 80.0) / 365.24)
        val declination = 23.44 * sin(a)

        val b = degToRad(360.0 * (d - 81.0) / 365.0)
        val eqt = 9.87 * sin(2.0 * b) - 7.53 * cos(b) - 1.5 * sin(b)

        val midDay = 12.0 + timezone - (lng / 15.0) - (eqt / 60.0)

        fun getHourAngle(angle: Double): Double {
            val hAngleRad = degToRad(angle)
            val latRad = degToRad(lat)
            val decRad = degToRad(declination)
            
            val cosH = (sin(hAngleRad) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
            return if (cosH in -1.0..1.0) {
                radToDeg(acos(cosH)) / 15.0
            } else {
                0.0
            }
        }

        val sunriseAngle = -0.833
        val hSunrise = getHourAngle(sunriseAngle)

        val sunrise = midDay - hSunrise
        val sunset = midDay + hSunrise

        val hFajr = getHourAngle(-fAngle)
        val fajr = midDay - hFajr

        val shadowRate = 1.0
        val diff = degToRad(abs(lat - declination))
        val asrAltitude = radToDeg(atan(1.0 / (shadowRate + tan(diff))))
        val hAsr = getHourAngle(asrAltitude)
        val asr = midDay + hAsr

        val maghrib = if (isJafari) {
            sunset + (17.0 / 60.0)
        } else {
            sunset + (3.0 / 60.0)
        }

        var isha = if (isUmmAlQura) {
            maghrib + 1.5
        } else {
            val hIsha = getHourAngle(-iAngle)
            midDay + hIsha
        }
        if (isha <= sunset) {
            isha = sunset + 1.5
        }

        val finalFajr = fajr + (offsetFajr / 60.0)
        val finalSunrise = sunrise + (offsetSunrise / 60.0)
        val finalDhuhr = midDay + (offsetDhuhr / 60.0)
        val finalAsr = asr + (offsetAsr / 60.0)
        val finalMaghrib = maghrib + (offsetMaghrib / 60.0)
        val finalIsha = isha + (offsetIsha / 60.0)

        fun formatTime(hours: Double): String {
            val normHours = normalize(hours, 24.0)
            val hVal = normHours.toInt()
            val mVal = round((normHours - hVal) * 60.0).toInt()
            val finalM = if (mVal == 60) 0 else mVal
            val finalH = if (mVal == 60) (hVal + 1) % 24 else hVal
            return String.format("%02d:%02d", finalH, finalM)
        }

        return mapOf(
            "Fajr" to formatTime(finalFajr),
            "Sunrise" to formatTime(finalSunrise),
            "Dhuhr" to formatTime(finalDhuhr),
            "Asr" to formatTime(finalAsr),
            "Maghrib" to formatTime(finalMaghrib),
            "Isha" to formatTime(finalIsha)
        )
    }
}
