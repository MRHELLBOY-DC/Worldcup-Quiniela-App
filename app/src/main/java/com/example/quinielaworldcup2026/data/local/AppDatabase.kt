package com.example.quinielaworldcup2026.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.quinielaworldcup2026.data.local.dao.GroupDao
import com.example.quinielaworldcup2026.data.local.dao.MatchDao
import com.example.quinielaworldcup2026.data.local.dao.PredictionDao
import com.example.quinielaworldcup2026.data.local.dao.StadiumDao
import com.example.quinielaworldcup2026.data.local.dao.UserDao
import com.example.quinielaworldcup2026.data.local.entity.GroupEntity
import com.example.quinielaworldcup2026.data.local.entity.MatchEntity
import com.example.quinielaworldcup2026.data.local.entity.PredictionEntity
import com.example.quinielaworldcup2026.data.local.entity.StadiumEntity
import com.example.quinielaworldcup2026.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        GroupEntity::class,
        MatchEntity::class,
        PredictionEntity::class,
        StadiumEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun groupDao(): GroupDao
    abstract fun matchDao(): MatchDao
    abstract fun predictionDao(): PredictionDao
    abstract fun stadiumDao(): StadiumDao
}