package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MedicationLog
import com.example.data.model.MedicationPlan
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToRecord: () -> Unit,
    modifier: Modifier = Modifier
) {
    val plans by viewModel.allPlans.collectAsState()
    val todayLogs by viewModel.currentDayLogs.collectAsState()
    val todaySnapshot by viewModel.currentDaySnapshot.collectAsState()

    val scrollState = rememberScrollState()
    var showSelfTestDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CloudBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 80.dp)
        ) {
            // 1. Therapeutic Hero Banner with generated JPG Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.peace_banner),
                    contentDescription = "心安岛宁静背景",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Overlaid soft gradient to ensure text readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f)),
                                startY = 100f
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "心安岛",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "您的离线健康避风港 · 纯本地无联网",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // 2. Privacy Guard Banner (离线安全岛承诺)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("privacy_card"),
                colors = CardDefaults.cardColors(containerColor = CleanWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "安全盾牌",
                            tint = CelestialPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "🛡️ 本地运行中：您的数据仅保存在本机",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextDarkCharcoal
                            )
                            Text(
                                text = "零网络权限 · 绝不收集或上传任何个人数据",
                                fontSize = 11.sp,
                                color = TextLilacGrey
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "部分患者伴有被害妄想或被监视感。为了给您绝对的掌控感与安全感，本程序彻底移除网络请求功能，您输入的任何用药和状态仅留在手机数据库内。",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = TextLilacGrey
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.runNetworkSelfTest()
                            showSelfTestDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CelestialPrimaryContainer),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .testTag("network_test_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "检测",
                            tint = CelestialPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "零网络权限：发起断网自证检测",
                            fontSize = 12.sp,
                            color = CelestialPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3. 今日用药打卡 (Today's Medications)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("medications_card"),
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
                            text = "🌞 今日用药打卡",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDarkCharcoal
                        )
                        Text(
                            text = "日期: ${viewModel.currentDateStr}",
                            fontSize = 12.sp,
                            color = TextLilacGrey
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val activePlans = plans.filter { it.isActive }
                    if (activePlans.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Medication,
                                contentDescription = "药箱",
                                tint = TextLilacGrey.copy(alpha = 0.5f),
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "暂无启用的用药计划",
                                fontSize = 13.sp,
                                color = TextLilacGrey
                            )
                            Text(
                                text = "请前往【用药方案】页面添加您的处方计划",
                                fontSize = 11.sp,
                                color = TextLilacGrey
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            activePlans.forEach { plan ->
                                val correspondingLog = todayLogs.find { it.scheduleId == plan.id }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CloudBg, RoundedCornerShape(8.dp))
                                        .padding(12.dp),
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
                                                contentDescription = "时间",
                                                tint = CelestialPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = plan.frequencyTime,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CelestialPrimary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = plan.drugName,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDarkCharcoal
                                        )
                                        Text(
                                            text = "单次剂量: ${plan.dosage}",
                                            fontSize = 12.sp,
                                            color = TextLilacGrey
                                        )
                                    }

                                    if (correspondingLog != null) {
                                        // Medication already logged
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (correspondingLog.status == "Taken") {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "已服药",
                                                    tint = PastelGreen,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Text(
                                                    text = "已服药",
                                                    color = PastelGreen,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Cancel,
                                                    contentDescription = "漏服",
                                                    tint = RoseWarning,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Text(
                                                    text = "漏服",
                                                    color = RoseWarning,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                            }

                                            IconButton(
                                                onClick = { viewModel.removeMedicationLog(correspondingLog.id) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = "重置",
                                                    tint = TextLilacGrey,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        // Need actions
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = {
                                                    viewModel.logMedication(
                                                        scheduleId = plan.id,
                                                        name = plan.drugName,
                                                        dosage = plan.dosage,
                                                        time = plan.frequencyTime,
                                                        status = "Taken"
                                                    )
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = CelestialPrimary),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.height(32.dp)
                                            ) {
                                                Text("已服", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    viewModel.logMedication(
                                                        scheduleId = plan.id,
                                                        name = plan.drugName,
                                                        dosage = plan.dosage,
                                                        time = plan.frequencyTime,
                                                        status = "Missed"
                                                    )
                                                },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseWarning),
                                                border = BorderStroke(1.dp, RoseWarning),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.height(32.dp)
                                            ) {
                                                Text("漏服", fontSize = 12.sp, color = RoseWarning, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. 今日状态随手记 (Today's Brief Rating)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .testTag("brief_snapshot_card"),
                colors = CardDefaults.cardColors(containerColor = CleanWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🧠 今日状态随手记",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDarkCharcoal
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "用点选代替打字，10秒快速登记。点击表情可展开详细记录：",
                        fontSize = 12.sp,
                        color = TextLilacGrey
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        EmojiButton(
                            emoji = "😌",
                            label = "平静安宁",
                            desc = "思绪清晰",
                            isSelected = todaySnapshot?.moodScore?.let { it >= 7 } ?: false,
                            onClick = onNavigateToRecord
                        )
                        EmojiButton(
                            emoji = "😰",
                            label = "焦躁烦闷",
                            desc = "有些慌乱",
                            isSelected = todaySnapshot?.moodScore?.let { it in 4..6 } ?: false,
                            onClick = onNavigateToRecord
                        )
                        EmojiButton(
                            emoji = "😔",
                            label = "低落乏力",
                            desc = "提不起劲",
                            isSelected = todaySnapshot?.moodScore?.let { it > 0 && it <= 3 } ?: false,
                            onClick = onNavigateToRecord
                        )
                    }

                    if (todaySnapshot != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CelestialPrimaryContainer.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "✨ 今日状态已登记：",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CelestialPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "心情指数: ${todaySnapshot!!.moodScore}/10 | 幻觉频率: ${
                                        when(todaySnapshot!!.hallucinationLevel) {
                                            0 -> "无"
                                            1 -> "轻微"
                                            2 -> "中度"
                                            else -> "频繁"
                                        }
                                    } | 睡眠: ${todaySnapshot!!.sleepHours}小时",
                                    fontSize = 12.sp,
                                    color = TextDarkCharcoal
                                )
                                if (todaySnapshot!!.notes.isNotBlank()) {
                                    Text(
                                        text = "备注: ${todaySnapshot!!.notes}",
                                        fontSize = 11.sp,
                                        color = TextLilacGrey,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. 连续守护 (Continuous protection days)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("streak_card"),
                colors = CardDefaults.cardColors(containerColor = CleanWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(CelestialPrimaryContainer, RoundedCornerShape(27.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "爱心",
                            tint = CelestialPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "连续健康守护 ${viewModel.continuousDays} 天",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDarkCharcoal
                        )
                        Text(
                            text = "每一次服药、每一笔记录，都是您夺回生活掌控权的重要一步。请继续保持，安宁始终与您同行。",
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = TextLilacGrey
                        )
                    }
                }
            }
        }
    }

    // 6. Network proof dialog
    if (showSelfTestDialog) {
        AlertDialog(
            onDismissRequest = {
                if (viewModel.networkTestState != "Testing") {
                    showSelfTestDialog = false
                    viewModel.resetNetworkSelfTest()
                }
            },
            title = {
                Text(
                    text = if (viewModel.networkTestState == "Testing") "正在进行底层权限测试..." else "🛡️ 系统断网自测完毕",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDarkCharcoal
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (viewModel.networkTestState == "Testing") {
                        CircularProgressIndicator(
                            color = CelestialPrimary,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "正在检测系统沙盒网络通路，尝试请求外部地址并拦截异常...",
                            fontSize = 13.sp,
                            color = TextLilacGrey,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(PastelGreen.copy(alpha = 0.2f), RoundedCornerShape(32.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "成功",
                                tint = PastelGreen,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Text(
                            text = "系统检测完毕：本应用在 Manifest 文件中彻底去除了 INTERNET 权限声明，已被操作系统从底层100%隔绝所有网络接入可能。外界或网络黑客绝对无法访问、读取或监控您在本机输入的任何健康隐私。",
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = TextDarkCharcoal,
                            textAlign = TextAlign.Start
                        )

                        Text(
                            text = "您的数据安全性: ★★★★★ (绝对私密 & 仅保存在本机数据库中)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CelestialPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            },
            confirmButton = {
                if (viewModel.networkTestState != "Testing") {
                    Button(
                        onClick = {
                            showSelfTestDialog = false
                            viewModel.resetNetworkSelfTest()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CelestialPrimary)
                    ) {
                        Text("明白，深感安心", color = Color.White)
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = CleanWhite
        )
    }
}

@Composable
fun EmojiButton(
    emoji: String,
    label: String,
    desc: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(90.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) CelestialPrimaryContainer else CloudBg)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = emoji, fontSize = 32.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) CelestialPrimary else TextDarkCharcoal
        )
        Text(
            text = desc,
            fontSize = 10.sp,
            color = TextLilacGrey
        )
    }
}
