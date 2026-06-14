package com.minra.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AzkarDao {
    @Query("SELECT * FROM azkar_table ORDER BY id ASC")
    fun getAllAzkar(): Flow<List<AzkarEntity>>

    @Query("SELECT * FROM azkar_table WHERE category = :category ORDER BY id ASC")
    fun getAzkarByCategory(category: String): Flow<List<AzkarEntity>>

    @Query("SELECT * FROM azkar_table WHERE id = :id")
    suspend fun getAzkarById(id: Int): AzkarEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAzkar(azkar: AzkarEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAzkarList(azkars: List<AzkarEntity>)

    @Update
    suspend fun updateAzkar(azkar: AzkarEntity)

    @Delete
    suspend fun deleteAzkar(azkar: AzkarEntity)

    @Query("UPDATE azkar_table SET currentCount = 0, isCompletedToday = 0, lastUpdated = :timestamp")
    suspend fun resetDailyCounts(timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE azkar_table SET currentCount = :count, isCompletedToday = :completed, lastUpdated = :timestamp WHERE id = :id")
    suspend fun updateAzkarProgress(id: Int, count: Int, completed: Boolean, timestamp: Long = System.currentTimeMillis())
}
