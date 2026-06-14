package com.minra.data

import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface QuranApi {
    @GET("v1/surah/{number}/editions/quran-uthmani,en.sahih,ku.asan")
    suspend fun getSurahEditions(@Path("number") surahNumber: Int): QuranResponse
}

object QuranService {
    private const val BASE_URL = "https://api.alquran.cloud/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: QuranApi = retrofit.create(QuranApi::class.java)

    private val surahCache = java.util.concurrent.ConcurrentHashMap<Int, List<MergedAyah>>()

    /**
     * Fetch a Surah and merge the Uthmani script, English Sahih International translation,
     * and Tafsiri Asan (Kurdish) translation verse by verse.
     */
    suspend fun fetchMergedSurah(surahNumber: Int): List<MergedAyah> = withContext(Dispatchers.IO) {
        surahCache[surahNumber]?.let {
            Log.d("QuranService", "Serving Surah $surahNumber from cache")
            return@withContext it
        }
        try {
            val response = api.getSurahEditions(surahNumber)
            if (response.code == 200 && response.data.size >= 3) {
                val arabicEdition = response.data.find { it.edition.identifier == "quran-uthmani" }
                val englishEdition = response.data.find { it.edition.identifier == "en.sahih" }
                val kurdishEdition = response.data.find { it.edition.identifier == "ku.asan" }

                if (arabicEdition != null && englishEdition != null && kurdishEdition != null) {
                    val count = arabicEdition.numberOfAyahs
                    val mergedList = mutableListOf<MergedAyah>()

                    for (i in 0 until count) {
                        val arAyah = arabicEdition.ayahs.getOrNull(i)
                        val enAyah = englishEdition.ayahs.getOrNull(i)
                        val kuAyah = kurdishEdition.ayahs.getOrNull(i)

                        if (arAyah != null) {
                            mergedList.add(
                                MergedAyah(
                                    absoluteNumber = arAyah.number,
                                    numberInSurah = arAyah.numberInSurah,
                                    arabicText = arAyah.text,
                                    englishText = enAyah?.text ?: "",
                                    kurdishText = kuAyah?.text ?: "",
                                    juz = arAyah.juz,
                                    page = arAyah.page
                                )
                            )
                        }
                    }
                    surahCache[surahNumber] = mergedList
                    return@withContext mergedList
                }
            }
            throw Exception("Expected three languages but received: ${response.data.size}")
        } catch (e: Exception) {
            Log.e("QuranService", "Error loading Surah $surahNumber", e)
            throw e
        }
    }
}
