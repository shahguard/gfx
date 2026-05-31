package com.example.data

import kotlinx.coroutines.flow.Flow

class GfxRepository(private val dao: GfxProfileDao) {
    val allProfiles: Flow<List<GfxProfile>> = dao.getAllProfiles()

    suspend fun getProfileById(id: Int): GfxProfile? {
        return dao.getProfileById(id)
    }

    suspend fun insertProfile(profile: GfxProfile): Long {
        return dao.insertProfile(profile)
    }

    suspend fun updateProfile(profile: GfxProfile) {
        dao.updateProfile(profile)
    }

    suspend fun deleteProfile(profile: GfxProfile) {
        dao.deleteProfile(profile)
    }
}
