package com.example.quinielaworldcup2026.data.local.dao

import androidx.room.*
import com.example.quinielaworldcup2026.data.local.entity.PredictionEntity

@Dao
interface PredictionDao {
    @Query("SELECT * FROM predictions")
    suspend fun getAllPredictions(): List<PredictionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(predictions: List<PredictionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(prediction: PredictionEntity)

    @Query("DELETE FROM predictions")
    suspend fun clearAll()
}