package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GfxProfileDao {
    @Query("SELECT * FROM gfx_profiles ORDER BY createdTimestamp DESC")
    fun getAllProfiles(): Flow<List<GfxProfile>>

    @Query("SELECT * FROM gfx_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: Int): GfxProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: GfxProfile): Long

    @Update
    suspend fun updateProfile(profile: GfxProfile)

    @Delete
    suspend fun deleteProfile(profile: GfxProfile)

    @Query("DELETE FROM gfx_profiles")
    suspend fun deleteAllProfiles()
}
