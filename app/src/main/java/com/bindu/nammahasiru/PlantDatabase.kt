package com.bindu.nammahasiru

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

enum class SyncStatus {
    SYNCED, PENDING, FAILED
}

@Entity(tableName = "plants")
data class PlantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val speciesName: String,
    val latitude: Double,
    val longitude: Double,
    val locationName: String = "",
    val plantedDate: Long,
    val notes: String,
    val localImagePath: String? = null,
    val photoUrl: String? = null,
    val growthImagePath: String? = null,
    val status: String,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
    val lastUpdated: Long = System.currentTimeMillis()
)
@Entity(tableName = "sync_queue")
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true) val queueId: Long = 0,
    val plantId: Long,
    val operationType: String, // "INSERT" or "UPDATE"
    val createdAt: Long = System.currentTimeMillis(),
    val retryCount: Int = 0
)

@Dao
interface PlantDao {
    @Query("SELECT * FROM plants ORDER BY lastUpdated DESC")
    fun getAllPlants(): Flow<List<PlantEntity>>

    @Query("SELECT * FROM plants WHERE id = :id")
    suspend fun getPlantById(id: Long): PlantEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(plant: PlantEntity): Long

    @Update
    suspend fun update(plant: PlantEntity)

    @Delete
    suspend fun delete(plant: PlantEntity)

    // Sync Queue methods
    @Insert
    suspend fun addToSyncQueue(syncEntry: SyncQueueEntity)

    @Query("SELECT * FROM sync_queue ORDER BY createdAt ASC")
    suspend fun getPendingSyncs(): List<SyncQueueEntity>

    @Delete
    suspend fun removeFromSyncQueue(syncEntry: SyncQueueEntity)

    @Update
    suspend fun updateSyncQueue(syncEntry: SyncQueueEntity)
    
    @Transaction
    suspend fun insertWithSync(plant: PlantEntity) {
        val id = insert(plant)
        addToSyncQueue(SyncQueueEntity(plantId = id, operationType = "INSERT"))
    }

    @Transaction
    suspend fun updateWithSync(plant: PlantEntity) {
        update(plant)
        addToSyncQueue(SyncQueueEntity(plantId = plant.id, operationType = "UPDATE"))
    }
}

@Database(entities = [PlantEntity::class, SyncQueueEntity::class], version = 5, exportSchema = false)
abstract class PlantDatabase : RoomDatabase() {
    abstract fun plantDao(): PlantDao

    companion object {
        @Volatile
        private var INSTANCE: PlantDatabase? = null

        fun getDatabase(context: Context): PlantDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PlantDatabase::class.java,
                    "plant_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
