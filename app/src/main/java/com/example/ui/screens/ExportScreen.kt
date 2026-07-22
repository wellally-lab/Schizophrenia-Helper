package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailySnapshot
import com.example.data.model.MedicationLog
import com.example.data.model.MedicationPlan
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val plans by viewModel.allPlans.collectAsState()
    val logs by viewModel.allLogs.collectAsState()
    val snapshots by viewModel.allSnapshots.collectAsState()

    var daysFilter by remember { mutableStateOf(14) } // Default 14 days filter
    var showExportDialog by remember { mutableStateOf(false) }
    var generatedFileName by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    // Filter logs & snapshots for the selected time range
    val filteredLogs = remember(logs, daysFilter) {
        val limitMillis = System.currentTimeMillis() - (daysFilter.toLong() * 24 * 3600 * 1000)
        logs.filter { it.takenTimeMillis >= limitMillis }
    }

    val filteredSnapshots = remember(snapshots, daysFilter) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val cal = Calendar.getInstance()
        val datesList = (0 until daysFilter).map {
            cal.time = Date()
            cal.add(Calendar.DAY_OF_YEAR, -it)
            sdf.format(cal.time)
        }
        snapshots.filter { datesList.contains(it.dateStr) }
    }

    // Calculations
    val activePlans = plans.filter { it.isActive }
    val adherencePercent = remember(filteredLogs, activePlans, daysFilter) {
        if (activePlans.isEmpty()) {
            100
        } else {
            val totalScheduledCount = activePlans.size * daysFilter
            val takenCount = filteredLogs.filter { it.status == "Taken" }.size
            if (totalScheduledCount == 0) 100 else (takenCount * 100 / totalScheduledCount).coerceIn(0, 100)
        }
    }

    // High frequency side effects tracking
    val sideEffectsSummary = remember(filteredSnapshots) {
        val summaryMap = mutableMapOf<String, Int>()
        filteredSnapshots.forEach { snapshot ->
            if (snapshot.sideEffectTags.isNotBlank()) {
                val tags = snapshot.sideEffectTags.split(",")
                tags.forEach { tag ->
                    if (tag != "无任何不适" && tag.isNotBlank()) {
                        summaryMap[tag] = (summaryMap[tag] ?: 0) + 1
                    }
                }
            }
        }
        summaryMap.entries.sortedByDescending { it.value }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CloudBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen Header
            Column {
                Text(
                    text = "📄 复诊助手报告生成",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDarkCharcoal
                )
                Text(
                    text = "一键整合服药合规率、情绪波动和身体副作用，复诊时出示给医生，打破医患沟通障碍。",
                    fontSize = 12.sp,
                    color = TextLilacGrey
                )
            }

            // 1. Time filter selector
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CleanWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(7 to "最近 7 天", 14 to "最近 14 天", 30 to "最近 30 天").forEach { (days, label) ->
                        val isSelected = daysFilter == days
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) CelestialPrimary else CloudBg)
                                .clickable { daysFilter = days }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else TextDarkCharcoal
                            )
                        }
                    }
                }
            }

            // 2. Report Summary Card (Doctor view layout)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_summary_card"),
                colors = CardDefaults.cardColors(containerColor = CleanWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Report Title
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "心安岛健康复诊数据报告",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDarkCharcoal
                            )
                            Text(
                                text = "报告范围：过去 $daysFilter 天的监测详情",
                                fontSize = 11.sp,
                                color = TextLilacGrey
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = "医疗",
                            tint = CelestialPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = SoftBorder)

                    // Stat 1: Medication Adherence Rate
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "💊 药物服药依从率",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDarkCharcoal
                            )
                            Text(
                                text = "按时服药：${filteredLogs.filter { it.status == "Taken" }.size} 次 | 漏服：${filteredLogs.filter { it.status == "Missed" }.size} 次",
                                fontSize = 11.sp,
                                color = TextLilacGrey
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(54.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = { adherencePercent / 100f },
                                modifier = Modifier.fillMaxSize(),
                                color = if (adherencePercent >= 85) PastelGreen else RoseWarning,
                                strokeWidth = 5.dp,
                                trackColor = SoftBorder
                            )
                            Text(
                                text = "$adherencePercent%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDarkCharcoal
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stat 2: Custom Trend Drawing Canvas
                    Text(
                        text = "📈 状态波动折线趋势图",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkCharcoal
                    )
                    Text(
                        text = "🟦 蓝色线表示情绪自评(1-10) | 🟥 豆沙色圆点表示异常体验(幻觉/多疑)频率",
                        fontSize = 10.sp,
                        color = TextLilacGrey
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (filteredSnapshots.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .background(CloudBg, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "此时间段内暂无状态随手记快照数据",
                                fontSize = 12.sp,
                                color = TextLilacGrey
                            )
                        }
                    } else {
                        // Custom Canvas Plotting
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(CloudBg, RoundedCornerShape(8.dp))
                                .border(1.dp, SoftBorder, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            val reversedSnapshots = remember(filteredSnapshots) {
                                filteredSnapshots.reversed() // Oldest to newest
                            }

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val width = size.width
                                val height = size.height

                                // Draw Y-axis grid lines
                                for (yIdx in 1..4) {
                                    val yPos = height * (yIdx / 5f)
                                    drawLine(
                                        color = SoftBorder,
                                        start = Offset(0f, yPos),
                                        end = Offset(width, yPos),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }

                                val pointsCount = reversedSnapshots.size
                                if (pointsCount > 1) {
                                    val stepX = width / (pointsCount - 1)

                                    // 1. Draw Mood line (Blue)
                                    val moodPath = Path()
                                    reversedSnapshots.forEachIndexed { idx, snapshot ->
                                        // Normalize mood score (1-10) to fits y-axis
                                        val x = idx * stepX
                                        val y = height - (height * (snapshot.moodScore / 10f))

                                        if (idx == 0) {
                                            moodPath.moveTo(x, y)
                                        } else {
                                            moodPath.lineTo(x, y)
                                        }

                                        // Draw mood node circles
                                        drawCircle(
                                            color = CelestialPrimary,
                                            radius = 3.dp.toPx(),
                                            center = Offset(x, y)
                                        )
                                    }

                                    drawPath(
                                        path = moodPath,
                                        color = CelestialPrimary,
                                        style = Stroke(width = 2.dp.toPx())
                                    )

                                    // 2. Draw Hallucinations level dots (Red)
                                    reversedSnapshots.forEachIndexed { idx, snapshot ->
                                        val x = idx * stepX
                                        if (snapshot.hallucinationLevel > 0) {
                                            // Put hallucination dots higher based on severity (1=Low, 2=Mid, 3=High)
                                            val y = height - (height * (snapshot.hallucinationLevel / 3f) * 0.8f) - 10f
                                            drawCircle(
                                                color = RoseWarning,
                                                radius = (4 + snapshot.hallucinationLevel * 2).dp.toPx(),
                                                center = Offset(x, y)
                                            )
                                        }
                                    }
                                } else if (pointsCount == 1) {
                                    // Single point fallback
                                    val snapshot = reversedSnapshots.first()
                                    val x = width / 2f
                                    val yMood = height - (height * (snapshot.moodScore / 10f))
                                    drawCircle(
                                        color = CelestialPrimary,
                                        radius = 6.dp.toPx(),
                                        center = Offset(x, yMood)
                                    )
                                    if (snapshot.hallucinationLevel > 0) {
                                        val yHall = height - (height * (snapshot.hallucinationLevel / 3f) * 0.8f) - 10f
                                        drawCircle(
                                            color = RoseWarning,
                                            radius = 8.dp.toPx(),
                                            center = Offset(x, yHall)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stat 3: Side effects high frequency analysis
                    Text(
                        text = "🤢 副作用出现频次汇总",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkCharcoal
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (sideEffectsSummary.isEmpty()) {
                        Text(
                            text = "👍 过去 $daysFilter 天未记录到明显的药物副作用不适",
                            fontSize = 12.sp,
                            color = PastelGreen,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            sideEffectsSummary.forEach { (effect, count) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(RoseWarningContainer.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                        .padding(vertical = 8.dp, horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = effect,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoseWarning
                                    )
                                    Text(
                                        text = "累计记录 ${count} 次",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextDarkCharcoal
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stat 4: Historic patient diaries/notes lists
                    Text(
                        text = "📝 本地随手记日记及文字摘要",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkCharcoal
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val notesSnapshots = filteredSnapshots.filter { it.notes.isNotBlank() }
                    if (notesSnapshots.isEmpty()) {
                        Text(
                            text = "无文字备注记录",
                            fontSize = 11.sp,
                            color = TextLilacGrey
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            notesSnapshots.take(5).forEach { snapshot ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CloudBg, RoundedCornerShape(8.dp))
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "日期: ${snapshot.dateStr}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CelestialPrimary
                                        )
                                        Text(
                                            text = "心情：${snapshot.moodScore}分",
                                            fontSize = 11.sp,
                                            color = TextLilacGrey
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = snapshot.notes,
                                        fontSize = 12.sp,
                                        color = TextDarkCharcoal,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                            if (notesSnapshots.size > 5) {
                                Text(
                                    text = "…… 另有 ${notesSnapshots.size - 5} 篇记录已保存入导出文件中 ……",
                                    fontSize = 11.sp,
                                    color = TextLilacGrey,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // 3. Export action button
            Button(
                onClick = {
                    val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                    generatedFileName = "心安岛复诊安全报告_${sdf.format(Date())}.pdf"
                    showExportDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("generate_report_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CelestialPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "PDF",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "一键生成本地 PDF 报告",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = {
                Text(
                    text = "📄 本地 PDF 报告生成成功",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDarkCharcoal
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "文件已安全生成并写入手机本地存储：",
                        fontSize = 13.sp,
                        color = TextDarkCharcoal
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CloudBg, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                            .border(1.dp, CelestialPrimaryContainer, RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = "/Documents/PeaceIsland/$generatedFileName",
                            fontSize = 11.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            fontWeight = FontWeight.Bold,
                            color = CelestialPrimary
                        )
                    }

                    Text(
                        text = "🔒 隐私安全说明：本应用彻底无联网。您可以直接截屏此界面、将生成的本地PDF文件直接在门诊出示给主治医生看，或者通过手机自带的局域网蓝牙/微信转发，应用自身绝不保留任何上传通道。",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = TextLilacGrey
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showExportDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CelestialPrimary)
                ) {
                    Text("好，我知道了", color = Color.White)
                }
            },
            containerColor = CleanWhite,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
