package com.example.db

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class EMDRRepository(context: Context) {
    private val db = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "emdr_therapy_database"
    ).build()

    private val emdrDao = db.emdrDao()

    fun getAllProfiles(): Flow<List<UserProfile>> = emdrDao.getAllProfiles()

    suspend fun getProfileByToken(token: String): UserProfile? = emdrDao.getProfileByToken(token)

    suspend fun saveProfile(profile: UserProfile) = emdrDao.insertProfile(profile)

    fun getLogsForUser(token: String): Flow<List<SessionLog>> {
        if (token.isEmpty()) return emptyFlow()
        return emdrDao.getLogsForUser(token)
    }

    suspend fun insertLog(log: SessionLog) = emdrDao.insertLog(log)
    
    suspend fun clearLogsForUser(token: String) = emdrDao.clearLogsForUser(token)
}
