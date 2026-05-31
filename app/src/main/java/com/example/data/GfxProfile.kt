package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gfx_profiles")
data class GfxProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val profileName: String,
    val targetGame: String = "BGMI / global",
    val resolutionWidth: Int = 1920,
    val resolutionHeight: Int = 1080,
    val fpsCap: Int = 117,
    val antiAliasing: Boolean = true,
    val shadowsEnabled: Boolean = true,
    val textureQuality: String = "High", // Low, Medium, High, Ultra
    val zeroLagMode: Boolean = true,
    val customGraphicsApi: String = "Vulkan", // Vulkan, OpenGL, Default
    val createdTimestamp: Long = System.currentTimeMillis()
)
