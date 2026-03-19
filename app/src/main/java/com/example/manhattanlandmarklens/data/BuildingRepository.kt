package com.example.manhattanlandmarklens.data

import com.example.manhattanlandmarklens.data.local.dao.BuildingDao
import com.example.manhattanlandmarklens.data.local.entity.BuildingEntity
import kotlinx.coroutines.flow.Flow

class BuildingRepository(private val buildingDao: BuildingDao) {
    val allBuildings: Flow<List<BuildingEntity>> = buildingDao.getAllBuildings()

    suspend fun getBuildingById(id: Int): BuildingEntity? {
        return buildingDao.getBuildingById(id)
    }

    suspend fun insertBuildings(buildings: List<BuildingEntity>) {
        buildingDao.insertAll(buildings)
    }
}
