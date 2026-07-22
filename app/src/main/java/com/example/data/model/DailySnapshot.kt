package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_snapshots")
data class DailySnapshot(
    @PrimaryKey val dateStr: String, // e.g., "2026-06-24"
    val moodScore: Int, // 1-10
    val hallucinationLevel: Int, // 0 = None, 1 = Mild, 2 = Moderate, 3 = Frequent
    val sleepHours: Float,
    val sleepQualityTags: String, // comma separated tags (e.g., "入睡困难,早醒")
    val sideEffectTags: String, // comma separated tags (e.g., "手脚发抖,坐立不安")
    val notes: String
)
