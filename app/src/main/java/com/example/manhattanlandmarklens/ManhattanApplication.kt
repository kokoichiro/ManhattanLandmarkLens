package com.example.manhattanlandmarklens

import android.app.Application
import com.example.manhattanlandmarklens.data.BuildingRepository
import com.example.manhattanlandmarklens.data.DatabaseSeeder
import com.example.manhattanlandmarklens.data.local.BuildingDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ManhattanApplication : Application() {
    // No dependency injection framework, manual DI.
    val database by lazy { BuildingDatabase.getDatabase(this) }
    val repository by lazy { BuildingRepository(database.buildingDao()) }
    
    val applicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            DatabaseSeeder(database.buildingDao()).seed()
        }
    }
}
