package com.example.manhattanlandmarklens.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.manhattanlandmarklens.data.BuildingRepository
import com.example.manhattanlandmarklens.data.local.entity.BuildingEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LandmarkViewModel(private val repository: BuildingRepository) : ViewModel() {
    private val _selectedBuilding = MutableStateFlow<BuildingEntity?>(null)
    val selectedBuilding: StateFlow<BuildingEntity?> = _selectedBuilding.asStateFlow()

    private val _nearbyBuildings = MutableStateFlow<List<BuildingEntity>>(emptyList())
    val nearbyBuildings: StateFlow<List<BuildingEntity>> = _nearbyBuildings.asStateFlow()

    init {
        viewModelScope.launch {
            repository.allBuildings.collect {
                _nearbyBuildings.value = it
            }
        }
    }

    fun selectBuilding(building: BuildingEntity?) {
        _selectedBuilding.value = building
    }
}
