package com.example.manhattanlandmarklens.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "buildings")
data class BuildingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    val yearBuilt: Int,
    val architect: String,
    val style: String,
    val description: String,
    val imageUrl: String? = null
)
