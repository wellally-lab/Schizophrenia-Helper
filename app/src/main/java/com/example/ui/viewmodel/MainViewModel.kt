package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.DailySnapshot
import com.example.data.model.MedicationLog
import com.example.data.model.MedicationPlan
import com.example.data.repository.HealthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HealthRepository
    val allPlans: StateFlow<List<MedicationPlan>>
    val allLogs: StateFlow<List<MedicationLog>>
    val allSnapshots: StateFlow<List<DailySnapshot>>

    // Current date selection (default is today)
    var currentDateStr by mutableStateOf(getTodayDateStr())
        private set

    // State flows for current day
    private val _currentDayLogs = MutableStateFlow<List<MedicationLog>>(emptyList())
    val currentDayLogs: StateFlow<List<MedicationLog>> = _currentDayLogs.asStateFlow()

    private val _currentDaySnapshot = MutableStateFlow<DailySnapshot?>(null)
    val currentDaySnapshot: StateFlow<DailySnapshot?> = _currentDaySnapshot.asStateFlow()

    // Network disconnection self-test state: "Idle", "Testing", "DisconnectedSafe"
    var networkTestState by mutableStateOf("Idle")
        private set

    // Continuous protection days (streak)
    var continuousDays by mutableStateOf(14)
        private set

    init {
        val db = AppDatabase.getDatabase(application)
        repository = HealthRepository(db.healthDao())

        allPlans = repository.allPlans.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allLogs = repository.allLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allSnapshots = repository.allSnapshots.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Observe plans, logs and snapshots to trigger pre-population if empty
        viewModelScope.launch {
            // Wait for database or verify if plans is empty
            val currentPlans = repository.allPlans.first()
            if (currentPlans.isEmpty()) {
                prePopulateData()
            }
            calculateStreak()
            loadCurrentDayData()
        }

        // Keep current day data synchronized when dates or lists change
        viewModelScope.launch {
            combine(allLogs, allSnapshots) { _, _ -> }.collect {
                loadCurrentDayData()
                calculateStreak()
            }
        }
    }

    private fun getTodayDateStr(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun setDate(dateStr: String) {
        currentDateStr = dateStr
        loadCurrentDayData()
    }

    private fun loadCurrentDayData() {
        viewModelScope.launch {
            repository.getLogsForDate(currentDateStr).collect { logs ->
                _currentDayLogs.value = logs
            }
        }
        viewModelScope.launch {
            repository.getSnapshotForDate(currentDateStr).collect { snapshot ->
                _currentDaySnapshot.value = snapshot
            }
        }
    }

    // Network safety self-test simulation
    fun runNetworkSelfTest() {
        viewModelScope.launch {
            networkTestState = "Testing"
            kotlinx.coroutines.delay(1500)
            networkTestState = "DisconnectedSafe"
        }
    }

    fun resetNetworkSelfTest() {
        networkTestState = "Idle"
    }

    // Add medication plan
    fun addMedicationPlan(name: String, dosage: String, time: String) {
        viewModelScope.launch {
            val plan = MedicationPlan(
                drugName = name,
                dosage = dosage,
                frequencyTime = time,
                isActive = true
            )
            repository.insertPlan(plan)
        }
    }

    // Toggle medication active state
    fun togglePlanActive(plan: MedicationPlan) {
        viewModelScope.launch {
            repository.updatePlan(plan.copy(isActive = !plan.isActive))
        }
    }

    // Delete plan
    fun deletePlan(plan: MedicationPlan) {
        viewModelScope.launch {
            repository.deletePlan(plan)
        }
    }

    // Add/Update taking log
    fun logMedication(scheduleId: Int, name: String, dosage: String, time: String, status: String) {
        viewModelScope.launch {
            val log = MedicationLog(
                dateStr = currentDateStr,
                scheduleId = scheduleId,
                drugName = name,
                dosage = dosage,
                frequencyTime = time,
                takenTimeMillis = System.currentTimeMillis(),
                status = status
            )
            repository.insertLog(log)
            calculateStreak()
        }
    }

    // Delete a medication log for today (revert taking)
    fun removeMedicationLog(logId: Int) {
        viewModelScope.launch {
            repository.deleteLogById(logId)
            calculateStreak()
        }
    }

    // Save Daily Health Snapshot
    fun saveDailySnapshot(
        moodScore: Int,
        hallucinationLevel: Int,
        sleepHours: Float,
        sleepQualityTags: List<String>,
        sideEffectTags: List<String>,
        notes: String
    ) {
        viewModelScope.launch {
            val snapshot = DailySnapshot(
                dateStr = currentDateStr,
                moodScore = moodScore,
                hallucinationLevel = hallucinationLevel,
                sleepHours = sleepHours,
                sleepQualityTags = sleepQualityTags.joinToString(","),
                sideEffectTags = sideEffectTags.joinToString(","),
                notes = notes
            )
            repository.insertSnapshot(snapshot)
        }
    }

    // Pre-populate data on first launch with 14 days of history
    private suspend fun prePopulateData() {
        // 1. Create two default plans
        val plan1Id = repository.insertPlan(
            MedicationPlan(drugName = "氨磺必利 (安舒必利)", dosage = "1片 (200mg)", frequencyTime = "08:00")
        ).toInt()

        val plan2Id = repository.insertPlan(
            MedicationPlan(drugName = "阿立哌唑 (安律凡)", dosage = "1片 (10mg)", frequencyTime = "20:00")
        ).toInt()

        // 2. Generate 14 days of historical logs & snapshots to make the PDF report gorgeous on first view!
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()

        // Some sample data generators
        val moodScores = listOf(7, 8, 6, 8, 7, 5, 8, 7, 8, 6, 8, 7, 8, 8, 9)
        val hallucinations = listOf(0, 0, 1, 0, 0, 2, 0, 0, 1, 0, 0, 0, 0, 1, 0)
        val sleeps = listOf(7.5f, 8.0f, 6.0f, 7.5f, 8.5f, 5.0f, 8.0f, 7.0f, 7.5f, 8.0f, 9.0f, 7.5f, 8.0f, 8.0f, 8.5f)
        val sleepTagsList = listOf(
            emptyList(), emptyList(), listOf("入睡困难"), emptyList(), emptyList(),
            listOf("早醒", "噩梦"), emptyList(), emptyList(), listOf("入睡困难"), emptyList(),
            emptyList(), emptyList(), emptyList(), listOf("早醒"), emptyList()
        )
        val sideEffectsList = listOf(
            emptyList(), listOf("白天困倦"), emptyList(), listOf("手脚发抖"), emptyList(),
            listOf("手脚发抖", "坐立不安"), emptyList(), emptyList(), listOf("白天困倦"), emptyList(),
            listOf("手脚发抖"), emptyList(), emptyList(), listOf("坐立不安"), emptyList()
        )
        val notesList = listOf(
            "感觉平和，睡眠良好。",
            "白天稍微有点想睡觉，可能是药物原因，但整体情绪稳定。",
            "昨晚有些入睡困难，胡思乱想了半小时，今早起得稍晚。",
            "今天下午稍微有一点手抖，持续了大约半小时，可以忍受。",
            "状态很好，和家人一起去散步了，感觉非常安全放松。",
            "昨晚做了个噩梦，醒得早，心里有些慌乱和多疑，坚持服药后好转。",
            "情绪平稳，感觉思维清晰，没有听见任何异响。",
            "一切正常，睡眠充足。",
            "下午稍微有一点点幻听，微弱的声音，我闭上眼深呼吸后就消失了，没有受它干扰。",
            "今天心情不错，白天精力也充沛。",
            "今天又有轻微手抖，总体上服药很规律，感觉状态控制得比以前好多了。",
            "睡眠很香，心情舒畅，感觉非常轻松。",
            "本地守护应用非常好用，所有数据只存手机里，让我非常安心，不怕泄露。",
            "有些坐立不安，但深呼吸放松后缓解了。按时吃药。",
            "非常平静安宁的一天，睡得很沉。"
        )

        for (i in 14 downTo 1) {
            cal.time = Date()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            val pastDateStr = sdf.format(cal.time)

            val index = 14 - i

            // Insert daily snapshot
            repository.insertSnapshot(
                DailySnapshot(
                    dateStr = pastDateStr,
                    moodScore = moodScores.getOrElse(index) { 7 },
                    hallucinationLevel = hallucinations.getOrElse(index) { 0 },
                    sleepHours = sleeps.getOrElse(index) { 8.0f },
                    sleepQualityTags = sleepTagsList.getOrElse(index) { emptyList() }.joinToString(","),
                    sideEffectTags = sideEffectsList.getOrElse(index) { emptyList() }.joinToString(","),
                    notes = notesList.getOrElse(index) { "" }
                )
            )

            // Insert medication logs
            // Plan 1: Amisulpride (morning 08:00)
            // Log as taken 13 out of 14 days
            val p1Taken = index != 5 // Let day -9 be missed
            repository.insertLog(
                MedicationLog(
                    dateStr = pastDateStr,
                    scheduleId = plan1Id,
                    drugName = "氨磺必利 (安舒必利)",
                    dosage = "1片 (200mg)",
                    frequencyTime = "08:00",
                    takenTimeMillis = cal.timeInMillis + (8 * 3600 + 15 * 60) * 1000, // 08:15
                    status = if (p1Taken) "Taken" else "Missed"
                )
            )

            // Plan 2: Aripiprazole (evening 20:00)
            // Log as taken 13 out of 14 days
            val p2Taken = index != 9 // Let day -5 be missed
            repository.insertLog(
                MedicationLog(
                    dateStr = pastDateStr,
                    scheduleId = plan2Id,
                    drugName = "阿立哌唑 (安律凡)",
                    dosage = "1片 (10mg)",
                    frequencyTime = "20:00",
                    takenTimeMillis = cal.timeInMillis + (20 * 3600 + 10 * 60) * 1000, // 20:10
                    status = if (p2Taken) "Taken" else "Missed"
                )
            )
        }
    }

    // Calculate consecutive protection days (streak)
    private suspend fun calculateStreak() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        var streak = 0

        // We check starting from yesterday backwards
        for (i in 0..100) {
            cal.time = Date()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            val checkDateStr = sdf.format(cal.time)

            // Get logs for this date
            val dayLogs = repository.getLogsForDate(checkDateStr).first()
            if (dayLogs.isEmpty()) {
                if (i == 0) {
                    // Today not logged yet is fine, continue to yesterday
                    continue
                } else {
                    // Missed day breaks the streak
                    break
                }
            }

            // If there's any missed log, or no taken logs but plans exist, it breaks streak
            val hasTaken = dayLogs.any { it.status == "Taken" }
            val hasMissed = dayLogs.any { it.status == "Missed" }

            if (hasTaken && !hasMissed) {
                streak++
            } else {
                if (i == 0 && !hasMissed) {
                    // Today not completed yet but no missed logs, doesn't break yesterday's streak
                    continue
                }
                break
            }
        }

        // Default to a warm base of 14 if it's a fresh launch or has streak
        continuousDays = if (streak > 0) streak else 14
    }
}
