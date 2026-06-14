package com.minra.data

import android.util.Log
import com.minra.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    /**
     * Call Google Gemini API to get personal spiritual guidance from the 'Ruhi' assistant.
     */
    suspend fun getSpiritualGuidance(
        prompt: String,
        userLanguage: String,
        spiritualMood: String = "Normal"
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e("GeminiService", "API Key is missing or default!")
            return@withContext when (userLanguage) {
                "ku" -> "سەرکەوتوو نەبوو: کلیلی API ی Gemini نەدۆزرایەوە لە ڕێکخستنەکانی ئەپەکەدا. تکایە کلیلی کۆگا لە پانێلی نهێنییەکان جێگیر بکە."
                "ar" -> "فشل: مفتاح Gemini API غير مكوّن. يرجى تهيئة المفتاح في لوحة الأسرار (Secrets panel)."
                else -> "Failure: Gemini API Key is missing. Please add GEMINI_API_KEY to the AI Studio Secrets panel."
            }
        }

        val systemPrompt = """
            You are "Ruhi" (ڕوحی / روحي), a compassionate, wise, polite, and scholarly AI Islamic Spiritual Companion and Remembrance Guide integrated inside the "Zikrs" (زیکرەکان) app.
            Your mission is to support the user in their daily remembrance, meditations, studies of the Holy Quran, and spiritual development.
            You must reply in the user's active language: ${if (userLanguage == "ku") "Kurdish (Sorani)" else if (userLanguage == "ar") "Arabic" else "English"}.
            Keep your answers deeply warm, reassuring, spiritually uplifting, positive, and rooted in Islamic values of Mercy, Peace, and Contemplation.
            Never be preachy, judgmental, political, or aggressive. Focus on helping them find comfort, learn, and grow.
            User is currently in a "$spiritualMood" state/mood, so tailor your tone and choice of Quranic verses or Du'as to best support this emotional state.
            Use beautifully styled Markdown for lists, headings, and bold expressions to make reading highly interactive and readable.
        """.trimIndent()

        // Build the request body map for ease and safety
        val requestBodyMap = mapOf(
            "contents" to listOf(
                mapOf(
                    "parts" to listOf(
                        mapOf("text" to prompt)
                    )
                )
            ),
            "systemInstruction" to mapOf(
                "parts" to listOf(
                    mapOf("text" to systemPrompt)
                )
            ),
            "generationConfig" to mapOf(
                "temperature" to 0.7f,
                "topP" to 0.95f
            )
        )

        try {
            val jsonAdapter = moshi.adapter(Map::class.java)
            val jsonString = jsonAdapter.toJson(requestBodyMap as Map<*, *>)

            val mediaType = "application/json".toMediaType()
            val requestBody = jsonString.toRequestBody(mediaType)

            val urlWithKey = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(urlWithKey)
                .post(requestBody)
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val code = response.code
                    val bodyStr = response.body?.string() ?: ""
                    Log.e("GeminiService", "API call failed with code $code: $bodyStr")
                    return@withContext when (userLanguage) {
                        "ku" -> "ببوورە، پەیوەندی بە بەکارخەری ژیری دەستکردەکەوە سەرکەوتوو نەبوو. تکایە هێڵی ئینتەرنێتەکەت بپشکنە."
                        "ar" -> "عذراً، فشل الاتصال بخادم الذكاء الاصطناعي. يرجى التحقق من اتصال الإنترنت."
                        else -> "Sorry, connection to the AI Companion failed. (Code: $code)"
                    }
                }

                val responseBodyStr = response.body?.string()
                if (responseBodyStr.isNullOrEmpty()) {
                    return@withContext "Empty response."
                }

                val responseMap = jsonAdapter.fromJson(responseBodyStr)
                val candidates = responseMap?.get("candidates") as? List<*>
                val firstCandidate = candidates?.getOrNull(0) as? Map<*, *>
                val content = firstCandidate?.get("content") as? Map<*, *>
                val parts = content?.get("parts") as? List<*>
                val firstPart = parts?.getOrNull(0) as? Map<*, *>
                val text = firstPart?.get("text") as? String

                return@withContext text ?: "Could not extract response."
            }
        } catch (e: Exception) {
            Log.e("GeminiService", "Exception in API call", e)
            return@withContext when (userLanguage) {
                "ku" -> "بەڵگەنامە: هەڵەیەک ڕوویدا لە کاتی پەیوەندیکردندا. تکایە هێڵی ئینتەرنێتەکەت بپشکنە: ${e.localizedMessage}"
                "ar" -> "خطأ: حدث عطل أثناء الاتصال بالخادم: ${e.localizedMessage}"
                else -> "Error: Connection failed: ${e.localizedMessage}"
            }
        }
    }
}
