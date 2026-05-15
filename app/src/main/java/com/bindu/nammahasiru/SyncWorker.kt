package com.bindu.nammahasiru

import android.content.Context
import android.util.Log
import androidx.work.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    private val plantDao = PlantDatabase.getDatabase(appContext).plantDao()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val pendingSyncs = plantDao.getPendingSyncs()
        
        if (pendingSyncs.isEmpty()) return@withContext Result.success()

        var allSuccessful = true

        for (syncEntry in pendingSyncs) {
            val plant = plantDao.getPlantById(syncEntry.plantId)
            if (plant == null) {
                plantDao.removeFromSyncQueue(syncEntry)
                continue
            }

            try {
                // Mock sync logic
                // In a real app, you would upload the image to Firebase Storage and then the data to Firestore
                Log.d("SyncWorker", "Syncing plant: ${plant.speciesName}")
                
                // Simulate network delay
                kotlinx.coroutines.delay(1000)

                // Update plant as synced
                plantDao.update(plant.copy(syncStatus = SyncStatus.SYNCED))
                plantDao.removeFromSyncQueue(syncEntry)
                
            } catch (e: Exception) {
                allSuccessful = false
                Log.e("SyncWorker", "Failed to sync plant ${plant.id}", e)
                
                if (syncEntry.retryCount < 3) {
                    plantDao.updateSyncQueue(syncEntry.copy(retryCount = syncEntry.retryCount + 1))
                } else {
                    plantDao.update(plant.copy(syncStatus = SyncStatus.FAILED))
                    plantDao.removeFromSyncQueue(syncEntry)
                }
            }
        }

        if (allSuccessful) Result.success() else Result.retry()
    }

    companion object {
        fun startSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, WorkRequest.MIN_BACKOFF_MILLIS, java.util.concurrent.TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "PlantSync",
                ExistingWorkPolicy.REPLACE,
                syncRequest
            )
        }
    }
}
