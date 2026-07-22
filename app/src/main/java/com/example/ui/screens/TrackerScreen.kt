package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val todaySnapshot by viewModel.currentDaySnapshot.collectAsState()

    // Form states
    var moodScore by remember { mutableStateOf(8) }
    var hallucinationLevel by remember { mutableStateOf(0) }
    var sleepHours by remember { mutableStateOf(8.0f) }
    val selectedSleepTags = remember { mutableStateListOf<String>() }
    val selectedSideEffectTags = remember { mutableStateListOf<String>() }
    var notes by remember { mutableStateOf("") }

    // When a snapshot is loaded, populate the fields
    LaunchedEffect(todaySnapshot) {
        todaySnapshot?.let { snapshot ->
            moodScore = snapshot.moodScore
            hallucinationLevel = snapshot.hallucinationLevel
            sleepHours = snapshot.sleepHours

            selectedSleepTags.clear()
            if (snapshot.sleepQualityTags.isNotBlank()) {
                selectedSleepTags.addAll(snapshot.sleepQualityTags.split(","))
            }

            selectedSideEffectTags.clear()
            if (snapshot.sideEffectTags.isNotBlank()) {
                selectedSideEffectTags.addAll(snapshot.sideEffectTags.split(","))
            }

            notes = snapshot.notes
        }
    }

    val scrollState = rememberScrollState()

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
                    text = "🧠 每日状态随手记",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDarkCharcoal
                )
                Text(
                    text = "滑动或点击即可完成，降低您的认知负担。记录将作为复诊报告的重要参考。",
                    fontSize = 12.sp,
                    color = TextLilacGrey
                )
            }

            // 1. Mood slider
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mood_card"),
                colors = CardDefaults.cardColors(containerColor = CleanWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "😌 情绪状况评分",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDarkCharcoal
                        )
                        Text(
                            text = "${moodScore}分 / 10分",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CelestialPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "1代表极度焦躁、压抑；5代表平和安宁；10代表精力过于充沛亢奋。",
                        fontSize = 11.sp,
                        color = TextLilacGrey
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Slider(
                        value = moodScore.toFloat(),
                        onValueChange = { moodScore = it.toInt() },
                        valueRange = 1f..10f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = CelestialPrimary,
                            activeTrackColor = CelestialPrimary,
                            inactiveTrackColor = CelestialPrimaryContainer
                        ),
                        modifier = Modifier.testTag("mood_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("焦虑低落 (1)", fontSize = 10.sp, color = TextLilacGrey)
                        Text("平静安宁 (5)", fontSize = 10.sp, color = CelestialPrimary, fontWeight = FontWeight.Bold)
                        Text("亢奋兴奋 (10)", fontSize = 10.sp, color = TextLilacGrey)
                    }
                }
            }

            // 2. Hallucination/Illusion slider
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("symptom_card"),
                colors = CardDefaults.cardColors(containerColor = CleanWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🔊 异常体验自评 (如幻听、幻视、多疑妄想等)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkCharcoal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "真实记录过去24小时内听见别人听不见的声音、或被监视多疑的感觉频率，帮助医生调整药量。",
                        fontSize = 11.sp,
                        color = TextLilacGrey
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("完全没有 (0)", "偶尔有一点 (1)", "比较频繁 (2)", "频繁发生 (3)").forEachIndexed { level, label ->
                            val isSelected = hallucinationLevel == level
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) CelestialPrimaryContainer else CloudBg)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) CelestialPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { hallucinationLevel = level }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) CelestialPrimary else TextDarkCharcoal,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // 3. Sleep tracker
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sleep_card"),
                colors = CardDefaults.cardColors(containerColor = CleanWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "😴 昨晚睡眠时长",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDarkCharcoal
                        )
                        Text(
                            text = "${sleepHours} 小时",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CelestialPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Slider(
                        value = sleepHours,
                        onValueChange = { sleepHours = Math.round(it * 2) / 2.0f },
                        valueRange = 0f..12f,
                        steps = 23, // 0.5 hour steps
                        colors = SliderDefaults.colors(
                            thumbColor = CelestialPrimary,
                            activeTrackColor = CelestialPrimary,
                            inactiveTrackColor = CelestialPrimaryContainer
                        ),
                        modifier = Modifier.testTag("sleep_slider")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "睡眠状况 (可多选):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkCharcoal
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val sleepQualityTagsList = listOf("睡眠良好", "入睡困难", "早醒", "睡不深", "噩梦", "嗜睡困倦")
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sleepQualityTagsList.forEach { tag ->
                            val isSelected = selectedSleepTags.contains(tag)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) {
                                        selectedSleepTags.remove(tag)
                                    } else {
                                        selectedSleepTags.add(tag)
                                    }
                                },
                                label = { Text(tag, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CelestialPrimaryContainer,
                                    selectedLabelColor = CelestialPrimary
                                )
                            )
                        }
                    }
                }
            }

            // 4. Side Effects tracker
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("side_effects_card"),
                colors = CardDefaults.cardColors(containerColor = CleanWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🤢 身体药物副作用追踪 (抗精神病药常见反应)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkCharcoal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "常见副作用包括体重明显增加、手脚发抖、坐立不安、白天困倦等。可多选记录：",
                        fontSize = 11.sp,
                        color = TextLilacGrey
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val sideEffectsTagsList = listOf("无任何不适", "手脚发抖", "坐立不安", "白天困倦", "体重增加", "口干舌燥", "视物模糊", "便秘")
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sideEffectsTagsList.forEach { tag ->
                            val isSelected = selectedSideEffectTags.contains(tag)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (tag == "无任何不适") {
                                        selectedSideEffectTags.clear()
                                        selectedSideEffectTags.add(tag)
                                    } else {
                                        selectedSideEffectTags.remove("无任何不适")
                                        if (isSelected) {
                                            selectedSideEffectTags.remove(tag)
                                        } else {
                                            selectedSideEffectTags.add(tag)
                                        }
                                    }
                                },
                                label = { Text(tag, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (tag == "无任何不适") CelestialPrimaryContainer else RoseWarningContainer,
                                    selectedLabelColor = if (tag == "无任何不适") CelestialPrimary else RoseWarning
                                )
                            )
                        }
                    }
                }
            }

            // 5. Text diary notes
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notes_card"),
                colors = CardDefaults.cardColors(containerColor = CleanWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "✍️ 今日补充备注 (选填)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkCharcoal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "您可以写下今天的心情变化、想说的话，或者给医生的备忘，同样仅保存在本地。",
                        fontSize = 11.sp,
                        color = TextLilacGrey
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("notes_input"),
                        placeholder = { Text("今天发生了什么？情绪稳定吗？和家人相处如何...", fontSize = 13.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CelestialPrimary,
                            unfocusedBorderColor = SoftBorder
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            // 6. Save Button
            Button(
                onClick = {
                    viewModel.saveDailySnapshot(
                        moodScore = moodScore,
                        hallucinationLevel = hallucinationLevel,
                        sleepHours = sleepHours,
                        sleepQualityTags = selectedSleepTags,
                        sideEffectTags = selectedSideEffectTags,
                        notes = notes
                    )
                    Toast.makeText(context, "✅ 今日健康快照保存成功！", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_snapshot_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CelestialPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "保存",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "保存今日状态快照",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement
    ) {
        content()
    }
}
