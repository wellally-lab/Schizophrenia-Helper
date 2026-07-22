package com.example.data.db

import androidx.room.*
import com.example.data.model.DailySnapshot
import com.example.data.model.MedicationLog
import com.example.data.model.MedicationPlan
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {
    // Medication Plans
    @Query("SELECT * FROM medication_plans ORDER BY id DESC")
    fun getAllPlans(): Flow<List<MedicationPlan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: MedicationPlan): Long

    @Update
    suspend fun updatePlan(plan: MedicationPlan)

    @Delete
    suspend fun deletePlan(plan: MedicationPlan)

    // Medication Logs
    @Query("SELECT * FROM medication_logs ORDER BY takenTimeMillis DESC")
    fun getAllLogs(): Flow<List<MedicationLog>>

    @Query("SELECT * FROM medication_logs WHERE dateStr = :dateStr")
    fun getLogsForDate(dateStr: String): Flow<List<MedicationLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: MedicationLog): Long

    @Query("DELETE FROM medication_logs WHERE id = :id")
    suspend fun deleteLogById(id: Int)

    @Query("DELETE FROM medication_logs WHERE scheduleId = :scheduleId")
    suspend fun deleteLogsForPlan(scheduleId: Int)

    // Daily Snapshots
    @Query("SELECT * FROM daily_snapshots ORDER BY dateStr DESC")
    fun getAllSnapshots(): Flow<List<DailySnapshot>>

    @Query("SELECT * FROM daily_snapshots WHERE dateStr = :dateStr LIMIT 1")
    fun getSnapshotForDate(dateStr: String): Flow<DailySnapshot?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSnapshot(snapshot: DailySnapshot): Long
}
