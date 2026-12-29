package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
  @PrimaryKey val id: Int = 1,
  val cashRupees: Long = 145_000L,
  val fastagBalance: Long = 2_000L,
  val xp: Int = 0,
  val jobsCompleted: Int = 0,
  val totalKmDriven: Float = 0f,
  val totalFinesPaid: Long = 0L,
  val permitValidTrips: Int = 5,
  val activeTruckId: String = "bv_shakti_6w",
  val artThemeName: String = "MUMBAI_SAFFRON",
  val sloganName: String = "HORN_OK",
  val hasMarigold: Boolean = true,
  val hasLemonChilli: Boolean = true,
  val hasIdol: Boolean = true,
  val energy: Float = 94f,
  val hunger: Float = 88f,
  val hydration: Float = 90f,
  val seasonMode: String = "AUTO",
  val festival: String = "NONE",
  val timeMode: String = "AUTO",
  val graphicsPreset: String = "HIGH",
  val controlMode: String = "BUTTONS",
  val automaticGearbox: Boolean = true,
  val language: String = "EN",
  val soundEnabled: Boolean = true,
  val radioStation: String = "BHAJAN",
)

@Entity(tableName = "owned_trucks")
data class OwnedTruckEntity(
  @PrimaryKey val truckId: String,
  val owned: Boolean,
  val fuelLiters: Float,
  val engineHealth: Float = 100f,
  val tireHealth: Float = 100f,
  val brakeHealth: Float = 100f,
  val bodyHealth: Float = 100f,
  val flatTire: Boolean = false,
  val emiRemaining: Long = 0L,
)

@Entity(tableName = "hired_drivers")
data class HiredDriverEntity(
  @PrimaryKey val driverId: String,
  val hired: Boolean,
)

@Entity(tableName = "trip_records")
data class TripRecordEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val jobTitle: String,
  val weightTons: Float,
  val netEarned: Long,
  val fines: Long,
  val cargoIntegrityPct: Int,
  val season: String,
  val timestampMs: Long,
)

@Dao
interface GameDao {
  @Query("SELECT * FROM player_profile WHERE id = 1")
  suspend fun getProfile(): PlayerProfileEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun saveProfile(profile: PlayerProfileEntity)

  @Query("SELECT * FROM owned_trucks")
  suspend fun getTrucks(): List<OwnedTruckEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun saveTruck(truck: OwnedTruckEntity)

  @Query("SELECT * FROM hired_drivers")
  suspend fun getDrivers(): List<HiredDriverEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun saveDriver(driver: HiredDriverEntity)

  @Query("SELECT * FROM trip_records ORDER BY timestampMs DESC LIMIT 20")
  suspend fun getRecentTrips(): List<TripRecordEntity>

  @Insert
  suspend fun insertTrip(record: TripRecordEntity)
}

@Database(
  entities = [
    PlayerProfileEntity::class,
    OwnedTruckEntity::class,
    HiredDriverEntity::class,
    TripRecordEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class IndiaTruckDatabase : RoomDatabase() {
  abstract fun dao(): GameDao

  companion object {
    @Volatile private var instance: IndiaTruckDatabase? = null

    fun get(context: Context): IndiaTruckDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                IndiaTruckDatabase::class.java,
                "india_truck_sim.db",
              )
              .build()
              .also { instance = it }
        }
  }
}
