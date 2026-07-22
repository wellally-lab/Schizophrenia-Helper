package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medication_logs")
data class MedicationLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateStr: String, // e.g., "2026-06-24"
    val scheduleId: Int,
    val drugName: String,
    val dosage: String,
    val frequencyTime: String,
    val takenTimeMillis: Long,
    val status: String // "Taken" or "Missed"
)
