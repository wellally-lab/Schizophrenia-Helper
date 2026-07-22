package com.example.data.repository

import com.example.data.db.HealthDao
import com.example.data.model.DailySnapshot
import com.example.data.model.MedicationLog
import com.example.data.model.MedicationPlan
import kotlinx.coroutines.flow.Flow

class HealthRepository(private val healthDao: HealthDao) {

    // Plans
    val allPlans: Flow<List<MedicationPlan>> = healthDao.getAllPlans()

    suspend fun insertPlan(plan: MedicationPlan): Long {
        return healthDao.insertPlan(plan)
    }

    suspend fun updatePlan(plan: MedicationPlan) {
        healthDao.updatePlan(plan)
    }

    suspend fun deletePlan(plan: MedicationPlan) {
        healthDao.deletePlan(plan)
        // clean up logs associated with this plan
        healthDao.deleteLogsForPlan(plan.id)
    }

    // Logs
    val allLogs: Flow<List<MedicationLog>> = healthDao.getAllLogs()

    fun getLogsForDate(dateStr: String): Flow<List<MedicationLog>> {
        return healthDao.getLogsForDate(dateStr)
    }

    suspend fun insertLog(log: MedicationLog): Long {
        return healthDao.insertLog(log)
    }

    suspend fun deleteLogById(id: Int) {
        healthDao.deleteLogById(id)
    }

    // Snapshots
    val allSnapshots: Flow<List<DailySnapshot>> = healthDao.getAllSnapshots()

    fun getSnapshotForDate(dateStr: String): Flow<DailySnapshot?> {
        return healthDao.getSnapshotForDate(dateStr)
    }

    suspend fun insertSnapshot(snapshot: DailySnapshot): Long {
        return healthDao.insertSnapshot(snapshot)
    }
}
