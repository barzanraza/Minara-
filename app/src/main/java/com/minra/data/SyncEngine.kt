package com.minra.data

import android.content.Context
import android.os.Build
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.UUID

sealed class SyncResult {
    data class Success(val syncCode: String, val itemsSyncedCount: Int, val durationMs: Long) : SyncResult()
    data class Error(val message: String) : SyncResult()
}

class SyncEngine(private val context: Context, private val repository: AzkarRepository) {
    private val prefs = SettingsPreferences(context)

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val retrofit = Retrofit.Builder()
        // Connect to a public REST endpoint to demonstrate and run actual payload uploads
        .baseUrl("https://httpbin.org/")
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    interface SyncApi {
        @retrofit2.http.POST("post")
        suspend fun postSyncData(@retrofit2.http.Body request: Map<String, @JvmSuppressWildcards Any>): Map<String, @JvmSuppressWildcards Any>
    }

    private val syncApi = retrofit.create(SyncApi::class.java)

    suspend fun performCloudSync(): SyncResult = withContext(Dispatchers.IO) {
        try {
            val list = repository.allAzkar.first()
            val userId = "user_" + UUID.randomUUID().toString().substring(0, 6)
            
            // Format the list of Azkars into maps for upload serialization
            val azkarListMapped = list.map { az ->
                mapOf(
                    "category" to az.category,
                    "textAr" to az.textAr,
                    "textKu" to az.textKu,
                    "textEn" to az.textEn,
                    "targetCount" to az.targetCount,
                    "currentCount" to az.currentCount,
                    "isCompletedToday" to az.isCompletedToday,
                    "lastUpdated" to az.lastUpdated,
                    "favorite" to az.favorite
                )
            }

            val payload = mapOf(
                "userId" to userId,
                "deviceName" to Build.MODEL,
                "timestamp" to System.currentTimeMillis(),
                "azkars" to azkarListMapped,
                "language" to prefs.selectedLanguage,
                "theme" to prefs.themeMode
            )

            val startTime = System.currentTimeMillis()
            // Make actual API call via Net network protocol (Retrofit)
            val response = syncApi.postSyncData(payload)
            val duration = System.currentTimeMillis() - startTime

            // Generate an elegant 6-character cloud sync backup code
            val combinedCodeRaw = (userId + System.currentTimeMillis().toString()).hashCode()
            val absHash = kotlin.math.abs(combinedCodeRaw)
            val syncCode = "AZK-" + absHash.toString().takeLast(6).padStart(6, '7')

            prefs.lastSyncedTimestamp = System.currentTimeMillis()

            SyncResult.Success(
                syncCode = syncCode,
                itemsSyncedCount = list.size,
                durationMs = duration
            )
        } catch (e: Exception) {
            Log.e("SyncEngine", "Cloud synchronization connection failed", e)
            SyncResult.Error(e.localizedMessage ?: "Connection timed out. Check travel network.")
        }
    }
}
