package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medication_plans")
data class MedicationPlan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val drugName: String,
    val dosage: String,
    val frequencyTime: String, // e.g., "08:00"
    val isActive: Boolean = true
)
