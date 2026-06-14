package com.minra.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class QuranResponse(
    val code: Int,
    val status: String,
    val data: List<EditionData>
)

@JsonClass(generateAdapter = true)
data class EditionData(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String,
    val ayahs: List<AyahData>,
    val edition: EditionInfo
)

@JsonClass(generateAdapter = true)
data class AyahData(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val juz: Int,
    val manzil: Int,
    val page: Int,
    val ruku: Int,
    val hizbQuarter: Int
)

@JsonClass(generateAdapter = true)
data class EditionInfo(
    val identifier: String,
    val language: String
)

// UI representation of a merged Verse
data class MergedAyah(
    val absoluteNumber: Int,
    val numberInSurah: Int,
    val arabicText: String,
    val englishText: String,
    val kurdishText: String,
    val juz: Int,
    val page: Int
)
