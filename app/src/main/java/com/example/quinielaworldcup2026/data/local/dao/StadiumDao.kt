package com.example.quinielaworldcup2026.data.local.dao

import androidx.room.*
import com.example.quinielaworldcup2026.data.local.entity.StadiumEntity

@Dao
interface StadiumDao {

    @Query("SELECT * FROM stadiums ORDER BY name ASC")
    suspend fun getAllStadiums(): List<StadiumEntity>

    @Query("SELECT * FROM stadiums WHERE id = :id")
    suspend fun getStadiumById(id: Int): StadiumEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stadiums: List<StadiumEntity>)

    @Query("DELETE FROM stadiums")
    suspend fun clearAll()
}