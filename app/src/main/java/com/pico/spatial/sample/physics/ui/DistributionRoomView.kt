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

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.sample.physics.data.assetBundle
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.material.backgroundMaterial
import com.pico.spatial.ui.platform.Material
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.isActive

/**
 * 3D 虚拟书房（路线二）。
 *
 * 主窗口的“3D 虚拟书房”入口打开本视图：SpatialView 加载
 * DistributionRoom.usda（真实虚拟书房场景，6 个模型，两排摆位），
 * 附件按钮返回工作台。接法照搬样本的 SpatialView 结构
 * （initial 里 addEntity + loadModel，attachments 里挂按钮）。
 *
 * 位置与缩放（按虚拟书房场景自身的尺寸定，不复用骨牌参数）：
 * 场景地面在局部 y=0，房间外壳中心约 y=0.23，整体高约 0.46 米，
 * 根节点下移 0.23 米，让房间垂直居中于视图体；z=0 保持前后居中；
 * 缩放 1 保留场景文件里已验过的摆位（两排、互不重叠、都落地面）。
 * 位置是按场景尺寸估的，未在真机上验证过。
 */
@Composable
fun DistributionRoomView(onClose: () -> Unit) {
    val rootEntity = remember { Entity() }
    val scope = rememberCoroutineScope()
    SpatialView(
        modifier = Modifier.size(ROOM_WIDTH, ROOM_HEIGHT),
        initial = { content, attachments ->
            content.addEntity(rootEntity)
            scope.launch {
                try {
                    val model =
                        withContext(Dispatchers.IO) {
                            assetBundle.await().loadModel(ROOM_SCENE_NAME)
                        }
                    // The view can be closed while the asset is loading. Avoid
                    // mutating an entity after the SpatialView has been torn down.
                    if (!scope.coroutineContext.isActive) return@launch
                    rootEntity.addChild(model)
                    rootEntity.components[TransformComponent::class.java]?.apply {
                        setPosition(ROOM_POSITION)
                        setScaleVector(ROOM_SCALE)
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Throwable) {
                    // Keep the SpatialView and close attachment usable when an
                    // optional scene asset is unavailable on the device.
                }
            }
            attachments.entity(ATTACHMENT_ID_CLOSE_BUTTON)?.let {
                it.components.get<TransformComponent>()?.setPosition(CLOSE_BUTTON_POSITION)
                content.addEntity(it)
            }
        },
        attachments = {
            AttachmentPanel(id = ATTACHMENT_ID_CLOSE_BUTTON) {
                RoomCloseButton(
                    semanticsText = "close room button",
                    text = "返回工作台",
                ) {
                    onClose()
                }
            }
        },
    )
}

@Composable
private fun RoomCloseButton(
    semanticsText: String,
    text: String,
    onClick: () -> Unit,
) {
    Button(
        modifier =
            Modifier.semantics { contentDescription = semanticsText }
                .size(BUTTON_WIDTH, BUTTON_HEIGHT)
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(2.dp, Color(0xFFFF8A3D), RoundedCornerShape(18.dp))
                .backgroundMaterial(true, Material.Thin),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = Color(0xFFFFF3E0)
            ),
        onClick = onClick,
    ) {
        Text(text = text, fontSize = FONT_SIZE, color = Color(0xFFFFF3E0))
    }
}

private const val ROOM_SCENE_NAME = "DistributionRoom"
private val ROOM_POSITION = Vector3(0f, -0.23f, 0f)
private val ROOM_SCALE = Vector3(1f)
private val CLOSE_BUTTON_POSITION = Vector3(0f, -0.36f, 0.28f)
private val ROOM_WIDTH = 2000.dp
private val ROOM_HEIGHT = 1440.dp
private const val ATTACHMENT_ID_CLOSE_BUTTON = "attachment_id_close_button"
private val BUTTON_WIDTH = 240.dp
private val BUTTON_HEIGHT = 72.dp
private val FONT_SIZE = 20.sp
