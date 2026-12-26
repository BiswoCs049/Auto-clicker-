package com.example.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.database.entities.AutomationProfile
import com.example.data.database.entities.Macro
import com.example.data.database.entities.SessionHistory
import com.example.data.database.entities.TargetPoint
import kotlinx.coroutines.flow.Flow

@Dao
interface AutomationDao {

    // Profiles
    @Query("SELECT * FROM automation_profiles ORDER BY createdAt DESC")
    fun getAllProfiles(): Flow<List<AutomationProfile>>

    @Query("SELECT * FROM automation_profiles WHERE mode = :mode ORDER BY createdAt DESC")
    fun getProfilesByMode(mode: String): Flow<List<AutomationProfile>>

    @Query("SELECT * FROM automation_profiles WHERE id = :id")
    suspend fun getProfileById(id: Long): AutomationProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: AutomationProfile): Long

    @Update
    suspend fun updateProfile(profile: AutomationProfile)

    @Delete
    suspend fun deleteProfile(profile: AutomationProfile)

    // Targets
    @Query("SELECT * FROM target_points WHERE profileId = :profileId ORDER BY targetOrder ASC")
    fun getTargetsForProfile(profileId: Long): Flow<List<TargetPoint>>

    @Query("SELECT * FROM target_points WHERE profileId = :profileId ORDER BY targetOrder ASC")
    suspend fun getTargetsForProfileSync(profileId: Long): List<TargetPoint>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTarget(target: TargetPoint): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTargets(targets: List<TargetPoint>)

    @Update
    suspend fun updateTarget(target: TargetPoint)

    @Delete
    suspend fun deleteTarget(target: TargetPoint)

    @Query("DELETE FROM target_points WHERE profileId = :profileId")
    suspend fun deleteTargetsForProfile(profileId: Long)

    // Macros
    @Query("SELECT * FROM macros ORDER BY createdAt DESC")
    fun getAllMacros(): Flow<List<Macro>>

    @Query("SELECT * FROM macros WHERE id = :id")
    suspend fun getMacroById(id: Long): Macro?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMacro(macro: Macro): Long

    @Update
    suspend fun updateMacro(macro: Macro)

    @Delete
    suspend fun deleteMacro(macro: Macro)

    // Sessions & Statistics
    @Query("SELECT * FROM session_history ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<SessionHistory>>

    @Query("SELECT * FROM session_history ORDER BY startTime DESC LIMIT :limit")
    fun getRecentSessions(limit: Int): Flow<List<SessionHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionHistory): Long

    @Query("SELECT COUNT(*) FROM session_history")
    fun getTotalSessionsCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(totalClicks), 0) FROM session_history")
    fun getTotalClicksSum(): Flow<Long>

    @Query("SELECT COALESCE(SUM(totalDurationMs), 0) FROM session_history")
    fun getTotalDurationSum(): Flow<Long>

    @Query("DELETE FROM session_history")
    suspend fun clearHistory()
}
