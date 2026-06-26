package com.example.quinielaworldcup2026.di

import android.content.Context
import androidx.room.Room
import com.example.quinielaworldcup2026.data.local.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "quiniela_db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideUserDao(db: AppDatabase)       = db.userDao()
    @Provides fun provideGroupDao(db: AppDatabase)      = db.groupDao()
    @Provides fun provideMatchDao(db: AppDatabase)      = db.matchDao()
    @Provides fun providePredictionDao(db: AppDatabase) = db.predictionDao()
    @Provides fun provideStadiumDao(db: AppDatabase)    = db.stadiumDao()
}