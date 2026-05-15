package com.bindu.nammahasiru

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class PlantViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PlantRepository(application)
    val allPlants: Flow<List<PlantEntity>> = repository.allPlants

    fun addPlant(
        name: String,
        notes: String,
        latitude: Double,
        longitude: Double,
        locationName:String,
        imageBitmap: Bitmap?
    ) {
        viewModelScope.launch {
            repository.addPlant(name, notes, latitude, longitude, locationName,imageBitmap)
        }
    }

    fun updateStatus(plant: PlantEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updatePlantStatus(plant, newStatus)
        }
    }

    fun updateGrowthPhotoAndStatus(
        plant: PlantEntity,
        newStatus: String,
        growthBitmap: Bitmap?
    ) {
        viewModelScope.launch {
            repository.updateGrowthPhotoAndStatus(
                plant,
                newStatus,
                growthBitmap
            )
        }
    }
}
