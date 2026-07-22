package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MedicationPlan
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchedulesScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val plans by viewModel.allPlans.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var drugName by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var hour by remember { mutableStateOf("08") }
    var minute by remember { mutableStateOf("00") }

    var planToDelete by remember { mutableStateOf<MedicationPlan?>(null) }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "📋 长期用药方案管理",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkCharcoal
                    )
                    Text(
                        text = "配置您的日常精神科处方用药计划，每日会自动生成提醒打卡条目。",
                        fontSize = 12.sp,
                        color = TextLilacGrey
                    )
                }

                Button(
                    onClick = {
                        drugName = ""
                        dosage = ""
                        hour = "08"
                        minute = "00"
                        showAddDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CelestialPrimary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("add_plan_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "添加")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("新增", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Plans List
            if (plans.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Medication,
                        contentDescription = "无用药计划",
                        tint = TextLilacGrey.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "暂无配置用药方案",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextLilacGrey
                    )
                    Text(
                        text = "点击右上角的【新增】按钮添加您的第一种每日药品方案吧。",
                        fontSize = 12.sp,
                        color = TextLilacGrey,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                plans.forEach { plan ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("plan_card_${plan.id}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (plan.isActive) CleanWhite else CleanWhite.copy(alpha = 0.6f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = "提醒时间",
                                        tint = if (plan.isActive) CelestialPrimary else TextLilacGrey,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = plan.frequencyTime,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (plan.isActive) CelestialPrimary else TextLilacGrey
                                    )

                                    if (!plan.isActive) {
                                        Box(
                                            modifier = Modifier
                                                .background(TextLilacGrey.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("已暂停", fontSize = 10.sp, color = TextLilacGrey)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = plan.drugName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (plan.isActive) TextDarkCharcoal else TextDarkCharcoal.copy(alpha = 0.5f)
                                )

                                Text(
                                    text = "单次用量: ${plan.dosage}",
                                    fontSize = 13.sp,
                                    color = TextLilacGrey
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Enable / Disable Switch
                                Switch(
                                    checked = plan.isActive,
                                    onCheckedChange = { viewModel.togglePlanActive(plan) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = CleanWhite,
                                        checkedTrackColor = CelestialPrimary,
                                        uncheckedThumbColor = CleanWhite,
                                        uncheckedTrackColor = TextLilacGrey.copy(alpha = 0.3f)
                                    )
                                )

                                // Delete icon
                                IconButton(
                                    onClick = { planToDelete = plan },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "删除",
                                        tint = RoseWarning,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Plan Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = "➕ 新增长期服药计划",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDarkCharcoal
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = drugName,
                        onValueChange = { drugName = it },
                        label = { Text("药品名称") },
                        placeholder = { Text("例如：奥氮平、氨磺必利、利培酮") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("drug_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CelestialPrimary,
                            unfocusedBorderColor = SoftBorder
                        ),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = dosage,
                        onValueChange = { dosage = it },
                        label = { Text("单次用药剂量") },
                        placeholder = { Text("例如：1片 (5mg) 、半片 (2.5mg)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dosage_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CelestialPrimary,
                            unfocusedBorderColor = SoftBorder
                        ),
                        singleLine = true
                    )

                    // Time picking
                    Text(
                        text = "⏰ 每日提醒服药时间：",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkCharcoal
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = hour,
                            onValueChange = { if (it.length <= 2) hour = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hour_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CelestialPrimary)
                        )
                        Text(":", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextDarkCharcoal)
                        OutlinedTextField(
                            value = minute,
                            onValueChange = { if (it.length <= 2) minute = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("minute_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CelestialPrimary)
                        )
                    }
                    Text(
                        text = "请输入 24 小时制时间，例如：早上08时00分，晚餐20时30分。",
                        fontSize = 10.sp,
                        color = TextLilacGrey
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hr = hour.toIntOrNull() ?: 8
                        val min = minute.toIntOrNull() ?: 0
                        if (drugName.isBlank() || dosage.isBlank()) {
                            Toast.makeText(context, "请填写完整的药品信息！", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (hr !in 0..23 || min !in 0..59) {
                            Toast.makeText(context, "请输入有效的24小时制时间（0-23时，0-59分）！", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val timeFormatted = String.format("%02d:%02d", hr, min)
                        viewModel.addMedicationPlan(drugName, dosage, timeFormatted)
                        showAddDialog = false
                        Toast.makeText(context, "方案 $drugName 添加成功！", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CelestialPrimary)
                ) {
                    Text("保存计划", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("取消", color = TextLilacGrey)
                }
            },
            containerColor = CleanWhite,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Delete Plan Confirmation Dialog
    if (planToDelete != null) {
        AlertDialog(
            onDismissRequest = { planToDelete = null },
            title = {
                Text(
                    text = "⚠️ 确认删除方案？",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDarkCharcoal
                )
            },
            text = {
                Text(
                    text = "确定要删除药品【${planToDelete!!.drugName}】的用药方案吗？这将不可撤销地一并删除该药品过往的所有打卡打卡记录！建议您通过开关将其“暂停”，而非直接删除。",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = TextDarkCharcoal
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deletePlan(planToDelete!!)
                        planToDelete = null
                        Toast.makeText(context, "用药方案已安全删除！", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseWarning)
                ) {
                    Text("确认删除", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { planToDelete = null }) {
                    Text("不了，保持现状", color = TextLilacGrey)
                }
            },
            containerColor = CleanWhite,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
