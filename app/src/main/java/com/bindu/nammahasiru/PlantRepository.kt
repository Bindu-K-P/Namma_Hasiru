package com.bindu.nammahasiru


import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import android.content.Context
import android.graphics.Bitmap
import kotlinx.coroutines.flow.Flow

class PlantRepository(private val context: Context) {
    private val plantDao = PlantDatabase.getDatabase(context).plantDao()
    val allPlants: Flow<List<PlantEntity>> = plantDao.getAllPlants()

    suspend fun addPlant(
        name: String,
        notes: String,
        latitude: Double,
        longitude: Double,
        locationName:String,
        imageBitmap: Bitmap?
    ) {
        val localPath = imageBitmap?.let {
            ImageStorageManager.saveToInternalStorage(context, it)
        }

        val plant = PlantEntity(
            speciesName = name,
            notes = notes,
            latitude = latitude,
            longitude = longitude,
            locationName =  locationName,
            plantedDate = System.currentTimeMillis(),
            localImagePath = localPath,
            status = "Alive",
            syncStatus = SyncStatus.PENDING

        )


        plantDao.insert(plant)
        scheduleReminder()
    }

    suspend fun updatePlantStatus(plant: PlantEntity, newStatus: String) {
        val updatedPlant = plant.copy(
            status = newStatus,
            syncStatus = SyncStatus.PENDING,
            lastUpdated = System.currentTimeMillis()
        )
        plantDao.update(updatedPlant)
    }

    suspend fun updateGrowthPhotoAndStatus(
        plant: PlantEntity,
        newStatus: String,
        growthBitmap: Bitmap?
    ) {
        val growthPath = growthBitmap?.let {
            ImageStorageManager.saveToInternalStorage(context, it)
        }

        val updatedPlant = plant.copy(
            status = newStatus,
            growthImagePath = growthPath ?: plant.growthImagePath,
            lastUpdated = System.currentTimeMillis()
        )

        plantDao.update(updatedPlant)
    }
    private fun scheduleReminder() {

        val reminderRequest =
            OneTimeWorkRequestBuilder<PlantReminderWorker>()
//                .setInitialDelay(90, TimeUnit.DAYS)
                .setInitialDelay(10, TimeUnit.SECONDS)
                .build()

        WorkManager.getInstance(context)
            .enqueue(reminderRequest)
    }
}
