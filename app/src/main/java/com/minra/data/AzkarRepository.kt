package com.minra.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AzkarRepository(private val azkarDao: AzkarDao) {
    val allAzkar: Flow<List<AzkarEntity>> = azkarDao.getAllAzkar()

    fun getAzkarByCategory(category: String): Flow<List<AzkarEntity>> =
        azkarDao.getAzkarByCategory(category)

    suspend fun getAzkarById(id: Int): AzkarEntity? =
        azkarDao.getAzkarById(id)

    suspend fun insertAzkar(azkar: AzkarEntity): Long =
        azkarDao.insertAzkar(azkar)

    suspend fun updateAzkar(azkar: AzkarEntity) =
        azkarDao.updateAzkar(azkar)

    suspend fun deleteAzkar(azkar: AzkarEntity) =
        azkarDao.deleteAzkar(azkar)

    suspend fun updateProgress(id: Int, count: Int, completed: Boolean) =
        azkarDao.updateAzkarProgress(id, count, completed)

    suspend fun resetDailyCounts() =
        azkarDao.resetDailyCounts()

    suspend fun prepopulateIfEmpty() = withContext(Dispatchers.IO) {
        val currentList = azkarDao.getAllAzkar().first()
        if (currentList.isEmpty()) {
            azkarDao.insertAzkarList(AzkarDatabase.getPrepopulatedAzkar())
        } else {
            val hasPrayer = currentList.any { it.category == "prayer" }
            if (!hasPrayer) {
                val prayers = AzkarDatabase.getPrepopulatedAzkar().filter { it.category == "prayer" }
                if (prayers.isNotEmpty()) {
                    azkarDao.insertAzkarList(prayers)
                }
            }
        }
    }
}
