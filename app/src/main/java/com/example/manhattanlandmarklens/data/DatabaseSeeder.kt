package com.example.manhattanlandmarklens.data

import com.example.manhattanlandmarklens.data.local.dao.BuildingDao
import com.example.manhattanlandmarklens.data.local.entity.BuildingEntity
import kotlinx.coroutines.flow.firstOrNull

class DatabaseSeeder(private val buildingDao: BuildingDao) {
    suspend fun seed() {
        if (buildingDao.getAllBuildings().firstOrNull()?.isEmpty() != false) {
            val buildings = listOf(
                BuildingEntity(
                    name = "Empire State Building",
                    latitude = 40.7484,
                    longitude = -73.9857,
                    altitude = 381.0,
                    yearBuilt = 1931,
                    architect = "Shreve, Lamb & Harmon",
                    style = "Art Deco",
                    description = "A 102-story Art Deco skyscraper in Midtown Manhattan."
                ),
                BuildingEntity(
                    name = "One World Trade Center",
                    latitude = 40.7127,
                    longitude = -74.0134,
                    altitude = 541.3,
                    yearBuilt = 2014,
                    architect = "David Childs",
                    style = "Modern",
                    description = "The main building of the rebuilt World Trade Center complex."
                ),
                BuildingEntity(
                    name = "Chrysler Building",
                    latitude = 40.7516,
                    longitude = -73.9755,
                    altitude = 319.0,
                    yearBuilt = 1930,
                    architect = "William Van Alen",
                    style = "Art Deco",
                    description = "An Art Deco skyscraper on the East Side of Manhattan."
                ),
                BuildingEntity(
                    name = "Flatiron Building",
                    latitude = 40.7411,
                    longitude = -73.9897,
                    altitude = 87.0,
                    yearBuilt = 1902,
                    architect = "Daniel Burnham",
                    style = "Beaux-Arts",
                    description = "A triangular 22-story steel-framed landmark."
                ),
                BuildingEntity(
                    name = "Rockefeller Center",
                    latitude = 40.7587,
                    longitude = -73.9787,
                    altitude = 260.0,
                    yearBuilt = 1939,
                    architect = "Associated Architects",
                    style = "Art Deco",
                    description = "A large complex consisting of 19 commercial buildings."
                ),
                BuildingEntity(
                    name = "Summit One Vanderbilt",
                    latitude = 40.7530,
                    longitude = -73.9785,
                    altitude = 427.0,
                    yearBuilt = 2020,
                    architect = "Kohn Pedersen Fox",
                    style = "Modern",
                    description = "A 93-story skyscraper at the corner of 42nd and Vanderbilt."
                ),
                BuildingEntity(
                    name = "Central Park Tower",
                    latitude = 40.7663,
                    longitude = -73.9810,
                    altitude = 472.0,
                    yearBuilt = 2020,
                    architect = "Adrian Smith + Gordon Gill",
                    style = "Modern",
                    description = "The second-tallest building in the United States."
                ),
                BuildingEntity(
                    name = "Bank of America Tower",
                    latitude = 40.7557,
                    longitude = -73.9836,
                    altitude = 366.0,
                    yearBuilt = 2009,
                    architect = "COOKFOX",
                    style = "Deconstructivism",
                    description = "A 55-story skyscraper in the Midtown area."
                ),
                BuildingEntity(
                    name = "432 Park Avenue",
                    latitude = 40.7616,
                    longitude = -73.9718,
                    altitude = 425.5,
                    yearBuilt = 2015,
                    architect = "Rafael Viñoly",
                    style = "Modern",
                    description = "A residential skyscraper overlooking Central Park."
                ),
                BuildingEntity(
                    name = "Hearst Tower",
                    latitude = 40.7665,
                    longitude = -73.9830,
                    altitude = 182.0,
                    yearBuilt = 2006,
                    architect = "Norman Foster",
                    style = "Diagrid",
                    description = "The world headquarters of Hearst Communications."
                )
            )
            buildingDao.insertAll(buildings)
        }
    }
}
