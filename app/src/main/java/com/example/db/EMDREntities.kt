package com.example.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val token: String,
    val name: String,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val speedPreference: Int = 1500,
    val soundType: String = "BINAURAL_BEAT",
    val styleIndex: Int = 0,
    val beepSoundEnabled: Boolean = true,
    val asmrVisualsEnabled: Boolean = true
)

@Entity(tableName = "session_logs")
data class SessionLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userToken: String,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int,
    val preSuds: Int,
    val postSuds: Int,
    val styleName: String
)

@Dao
interface EMDRDao {
    @Query("SELECT * FROM user_profiles WHERE token = :token LIMIT 1")
    suspend fun getProfileByToken(token: String): UserProfile?

    @Query("SELECT * FROM user_profiles ORDER BY createdTimestamp DESC")
    fun getAllProfiles(): Flow<List<UserProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile)

    @Query("SELECT * FROM session_logs WHERE userToken = :token ORDER BY timestamp DESC")
    fun getLogsForUser(token: String): Flow<List<SessionLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SessionLog)
    
    @Query("DELETE FROM session_logs WHERE userToken = :token")
    suspend fun clearLogsForUser(token: String)
}

@Database(entities = [UserProfile::class, SessionLog::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun emdrDao(): EMDRDao
}
