/*
 * Copyright 2025 - 2026 PICO. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.pico.spatial.sample.physics.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pico.spatial.sample.physics.data.HazardItem
import com.pico.spatial.sample.physics.data.InspectionCatalog
import com.pico.spatial.sample.physics.data.InspectionDevice
import com.pico.spatial.sample.physics.data.RiskLevel
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Checkbox
import com.pico.spatial.ui.design.PicoTheme.colorScheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.windows.Subwindow
import com.pico.spatial.ui.design.windows.SubwindowPlacement

private val PRIMARY_TEXT = Color(0xFFFFF3E0)
private val SECONDARY_TEXT = Color(0xFFB8C9DC)

/**
 * 阅读工作台（路线一第一、二阶段）+ 3D 虚拟书房入口（路线二）。
 *
 * 主窗口：书籍台账（4 台示例书籍，点一台进入阅读），标题行有“3D 虚拟书房”
 * 入口，点开后切换到 DistributionRoomView（SpatialView 加载真实虚拟书房场景）。
 * 右侧子窗口：阅读任务清单（12 项阅读发现逐项勾选 + 喜爱标签 + 专属阅读任务 + AI 故事故事识别）。
 * 左侧子窗口（第二阶段新增）：阅读发现登记与报告（可编辑位置/小读者、阅读发现汇总、
 * 继续探索建议、一键生成阅读报告）。
 * 多窗口用的是设计库的 Subwindow（主窗口两侧各挂一个），Main.kt 外壳未动。
 */
@Composable
fun MainScreen(viewModel: InspectionViewModel = viewModel()) {
    val selectedDevice by remember { viewModel.selectedDevice }
    val checkedHazards by remember { viewModel.checkedHazards }
    val checkedExtras by remember { viewModel.checkedExtras }
    val location by remember { viewModel.location }
    val inspector by remember { viewModel.inspector }
    val apiKey by remember { viewModel.apiKey }
    val aiStatus by remember { viewModel.aiStatus }
    val aiNotes by remember { viewModel.aiNotes }
    val aiRunning by remember { viewModel.aiRunning }
    val reportText by remember { viewModel.reportText }
    val showRoom3d by remember { viewModel.showRoom3d }

    if (showRoom3d) {
        DistributionRoomView(onClose = { viewModel.showRoom3d.value = false })
        return
    }

    Box(
        modifier = Modifier.size(MAIN_WIDTH, MAIN_HEIGHT)
            .background(Brush.verticalGradient(listOf(Color(0xFF071629), Color(0xFF102C4A)))),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(36.dp).verticalScroll(rememberScrollState())) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(Color(0xAA163655)).border(1.dp, Color(0x8835D5E8), RoundedCornerShape(24.dp))
                    .padding(28.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Box(Modifier.width(64.dp).height(5.dp).background(Color(0xFFFF8A3D), RoundedCornerShape(2.dp)))
                        Spacer(Modifier.height(8.dp))
                        Text(text = "儿童虚拟书房", fontSize = 40.sp, color = PRIMARY_TEXT)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Button(modifier = Modifier.heightIn(min = 56.dp), onClick = { viewModel.showRoom3d.value = true }) {
                        Text(text = "3D 虚拟书房", fontSize = 20.sp, color = PRIMARY_TEXT)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "儿童虚拟书房 · 演示版",
                    fontSize = 20.sp,
                    color = SECONDARY_TEXT,
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(Color(0x772A5273)).border(1.dp, Color(0x6635D5E8), RoundedCornerShape(24.dp))
                    .padding(24.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("书籍台账")
                    Spacer(Modifier.weight(1f))
                    Text(text = "共 ${viewModel.devices.size} 本书籍", fontSize = 20.sp, color = SECONDARY_TEXT)
                }
                Spacer(modifier = Modifier.height(20.dp))
                viewModel.devices.forEach { device ->
                    DeviceRow(
                        device = device,
                        selected = device == selectedDevice,
                        onSelect = { viewModel.selectDevice(device) },
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            selectedDevice?.let { device ->
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xAA174A67))
                    .border(2.dp, Color(0xFFFF8A3D), RoundedCornerShape(20.dp)).padding(24.dp)) {
                    Text(text = "当前书籍", fontSize = 20.sp, color = SECONDARY_TEXT)
                    Spacer(Modifier.height(8.dp))
                    Text(text = device.name, fontSize = 30.sp, color = PRIMARY_TEXT)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "位置：$location　小读者：$inspector",
                        fontSize = 18.sp,
                        color = SECONDARY_TEXT,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    RiskMetrics(viewModel.totalCount, viewModel.highCount, viewModel.mediumCount)
                    Spacer(Modifier.height(12.dp))
                    Text(text = "完成进度 ${viewModel.totalCount * 100 / 12}%（${viewModel.totalCount}/12）", fontSize = 18.sp, color = SECONDARY_TEXT)
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)).background(Color(0xFF1E2A3A))) { Box(Modifier.fillMaxWidth(viewModel.totalCount / 12f).height(14.dp).clip(RoundedCornerShape(7.dp)).background(Color(0xFFFFC456))) }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "总体结论：${InspectionCatalog.overallConclusion(viewModel.highCount, viewModel.totalCount)}",
                        fontSize = 20.sp,
                        color = PRIMARY_TEXT,
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = InspectionCatalog.PAGE_DISCLAIMER,
                fontSize = 18.sp,
                color = SECONDARY_TEXT,
            )
        }
    }

    Subwindow(placement = SubwindowPlacement.Right) {
        Column(
            modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0A1D32), Color(0xFF0E7C86))))
                .padding(24.dp).verticalScroll(rememberScrollState()),
        ) {
            SectionTitle("阅读任务清单")
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = selectedDevice?.name ?: "未选择书籍",
                fontSize = 24.sp,
                color = SECONDARY_TEXT,
            )
            Spacer(modifier = Modifier.height(20.dp))
            InspectionCatalog.HAZARDS.forEach { hazard ->
                HazardRow(
                    hazard = hazard,
                    checked = checkedHazards.contains(hazard.id),
                    onToggle = { viewModel.toggleHazard(hazard.id) },
                    aiNote = aiNotes[hazard.id],
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            val extras = viewModel.extraChecksForCurrentDevice()
            if (extras.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "专属阅读任务（${selectedDevice?.deviceType}）",
                    fontSize = 20.sp,
                    color = PRIMARY_TEXT,
                )
                Spacer(modifier = Modifier.height(8.dp))
                extras.forEach { extra ->
                    HazardRow(
                        hazard = extra,
                        checked = checkedExtras.contains(extra.id),
                        onToggle = { viewModel.toggleExtra(extra.id) },
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row {
                Button(modifier = Modifier.heightIn(min = 56.dp), onClick = { viewModel.resetToPreset() }) {
                    Text(text = "恢复预置勾选", fontSize = 20.sp, color = PRIMARY_TEXT)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(modifier = Modifier.heightIn(min = 56.dp), onClick = { viewModel.clearChecks() }) {
                    Text(text = "清空勾选", fontSize = 20.sp, color = PRIMARY_TEXT)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "AI 故事故事识别", fontSize = 24.sp, color = PRIMARY_TEXT)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "模型：Agnes agnes-3.0-flash（演示版 v2 实测示例：示例 照片检出 1 项「缺标识」，置信度 0.8）",
                fontSize = 16.sp,
                color = SECONDARY_TEXT,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LabeledField(
                label = "API Key（Agnes）",
                value = apiKey,
                onValueChange = { viewModel.apiKey.value = it },
                visualTransformation = PasswordVisualTransformation(),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Key 只放内存，不写进应用；无 Key / 无网时亲子勾选照常出报告。",
                fontSize = 16.sp,
                color = SECONDARY_TEXT,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row {
                Button(modifier = Modifier.heightIn(min = 56.dp), onClick = { viewModel.runAiRecognition() }) {
                    Text(text = if (aiRunning) "故事识别中…" else "AI 故事故事识别", fontSize = 20.sp, color = PRIMARY_TEXT)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(modifier = Modifier.heightIn(min = 56.dp), onClick = { viewModel.clearApiKey() }) {
                    Text(text = "清除 Key", fontSize = 20.sp, color = PRIMARY_TEXT)
                }
            }
            if (aiStatus.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = aiStatus, fontSize = 18.sp, color = PRIMARY_TEXT)
            }
        }
    }

    Subwindow(placement = SubwindowPlacement.Left) {
        Column(
            modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0A1D32), Color(0xFF0E7C86))))
                .padding(24.dp).verticalScroll(rememberScrollState()),
        ) {
            SectionTitle("阅读发现登记与报告")
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = selectedDevice?.name ?: "未选择书籍",
                fontSize = 24.sp,
                color = SECONDARY_TEXT,
            )
            Spacer(modifier = Modifier.height(20.dp))
            LabeledField(
                label = "位置",
                value = location,
                onValueChange = { viewModel.location.value = it },
            )
            Spacer(modifier = Modifier.height(12.dp))
            LabeledField(
                label = "小读者",
                value = inspector,
                onValueChange = { viewModel.inspector.value = it },
            )
            Spacer(modifier = Modifier.height(16.dp))
            RiskMetrics(viewModel.totalCount, viewModel.highCount, viewModel.mediumCount)
            Spacer(modifier = Modifier.height(8.dp))
            val items = viewModel.checkedItems()
            if (items.isEmpty()) {
                Text(
                    text = "无可见阅读发现。",
                    fontSize = 18.sp,
                    color = SECONDARY_TEXT,
                )
            } else {
                items.forEachIndexed { index, item ->
                    Text(
                        text = "${index + 1}. ${item.name}（${item.risk.label}喜爱）：${InspectionCatalog.adviceFor(item.risk)}",
                        fontSize = 18.sp,
                        color = PRIMARY_TEXT,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "总体结论：${InspectionCatalog.overallConclusion(viewModel.highCount, viewModel.totalCount)}",
                fontSize = 20.sp,
                color = PRIMARY_TEXT,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(modifier = Modifier.heightIn(min = 56.dp), onClick = { viewModel.generateReport() }) {
                Text(text = "生成阅读报告", fontSize = 20.sp, color = PRIMARY_TEXT)
            }
            if (reportText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = reportText, fontSize = 20.sp, color = PRIMARY_TEXT)
            }
        }
    }
}

@Composable
private fun DeviceRow(
    device: InspectionDevice,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(if (selected) Color(0xAA174A67) else Color(0x552A5273))
            .border(if (selected) 2.dp else 1.dp, if (selected) Color(0xFFFF8A3D) else Color(0x6635D5E8), RoundedCornerShape(16.dp)).padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = device.name, fontSize = 24.sp, color = PRIMARY_TEXT)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "${device.deviceType} · ${device.location}",
                fontSize = 18.sp,
                color = SECONDARY_TEXT,
            )
        }
        if (selected) {
            Text(text = "阅读中", fontSize = 18.sp, color = Color(0xFF91E5C0))
            Spacer(modifier = Modifier.width(16.dp))
        }
        Button(modifier = Modifier.heightIn(min = 56.dp), onClick = onSelect) {
            Text(text = if (selected) "重新阅读" else "开始阅读", fontSize = 20.sp, color = PRIMARY_TEXT)
        }
    }
}

@Composable
private fun HazardRow(
    hazard: HazardItem,
    checked: Boolean,
    onToggle: () -> Unit,
    aiNote: String? = null,
) {
    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
        .background(Color(0x44213F5D)).border(1.dp, Color(0x5535D5E8), RoundedCornerShape(12.dp)).padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = hazard.name,
                modifier = Modifier.weight(1f),
                fontSize = 18.sp,
                color = PRIMARY_TEXT,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(Modifier.clip(RoundedCornerShape(20.dp)).background(riskColor(hazard.risk).copy(alpha = 0.22f))
                .border(1.dp, riskColor(hazard.risk).copy(alpha = 0.7f), RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text(text = "${hazard.risk.label}喜爱", fontSize = 16.sp, color = riskColor(hazard.risk))
            }
        }
        if (aiNote != null) {
            Text(
                text = aiNote,
                fontSize = 16.sp,
                color = Color(0xFF91E5C0),
            )
        }
    }
}

/** 带标签的单行输入框（位置、小读者、API Key 共用；Key 用密文显示）。 */
@Composable
private fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    Text(text = label, fontSize = 18.sp, color = PRIMARY_TEXT)
    Spacer(modifier = Modifier.height(12.dp))
    Box(
        modifier = Modifier.fillMaxWidth().border(1.dp, SECONDARY_TEXT).background(Color(0xFF102C43)).padding(12.dp),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = visualTransformation,
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = PRIMARY_TEXT, fontSize = 20.sp),
        )
    }
}

@Composable
private fun riskColor(risk: RiskLevel): Color =
    when (risk) {
        RiskLevel.HIGH -> colorScheme.error
        RiskLevel.MEDIUM -> colorScheme.alert
        RiskLevel.LOW -> colorScheme.passable
    }

@Composable
private fun SectionTitle(title: String) {
    Column {
        Box(Modifier.width(42.dp).height(3.dp).background(Color(0xFFFF8A3D), RoundedCornerShape(2.dp)))
        Spacer(Modifier.height(10.dp))
        Text(text = title, fontSize = 32.sp, color = PRIMARY_TEXT)
    }
}

@Composable
private fun RiskMetrics(total: Int, high: Int, medium: Int) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0x552A5273)).padding(16.dp)) {
        Text(text = "已勾选 $total 项（最喜欢 $high 项，很喜欢 $medium 项）", fontSize = 18.sp, color = PRIMARY_TEXT)
        Spacer(Modifier.height(12.dp))
        MetricBar("已勾选", total, total, Color(0xFFFF8A3D))
        MetricBar("最喜欢", high, total, Color(0xFFFF667A))
        MetricBar("很喜欢", medium, total, Color(0xFFFFC45C))
    }
}

@Composable
private fun MetricBar(label: String, value: Int, total: Int, color: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(text = "$label $value", fontSize = 16.sp, color = SECONDARY_TEXT, modifier = Modifier.width(110.dp))
        Box(Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(4.dp)).background(Color(0x553D5870))) {
            Box(Modifier.fillMaxWidth(if (total == 0) 0f else (value.toFloat() / total).coerceIn(0f, 1f))
                .height(6.dp).background(color, RoundedCornerShape(4.dp)))
        }
    }
    Spacer(Modifier.height(10.dp))
}

private val MAIN_WIDTH = 1500.dp
private val MAIN_HEIGHT = 1200.dp
