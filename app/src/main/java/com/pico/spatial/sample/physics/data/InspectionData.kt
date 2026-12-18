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
package com.pico.spatial.sample.physics.data

/**
 * 阅读数据模型：内容照搬 FUTURE MAKERS 演示版 v2
 * ((002)儿童虚拟书房-demo.html)，一字不改口径。
 *
 * 阅读发现 id 为 1..12，与演示版 AI 提示词的编号一致；示例场景的预置勾选在
 * 演示版里是 0-based 下标，这里已换算成 id（下标 + 1）。
 * 专属阅读任务的 id 为 101 起，按书籍类型分段编号。
 */

/** 喜爱程度：演示版 v2 的「高 / 中 / 低」。 */
enum class RiskLevel(val label: String) {
    HIGH("高"),
    MEDIUM("中"),
    LOW("低"),
}

/** 12 项阅读发现清单中的一项（或一项专属阅读任务）。 */
data class HazardItem(
    val id: Int,
    val name: String,
    val risk: RiskLevel,
)

/** 一台待阅读书籍（对应演示版 v2 的一个示例场景）。 */
data class InspectionDevice(
    val id: Int,
    val name: String,
    val deviceType: String,
    val location: String,
    val presetChecks: List<Int>,
)

object InspectionCatalog {
    /** 6 类书籍：演示版 v2 书籍类型下拉框，一字不改。 */
    val DEVICE_TYPES: List<String> =
        listOf(
            "书籍",
            "书籍",
            "书籍",
            "书籍桥架 / 进线柜",
            "记录补偿柜",
            "其他",
        )

    /** 12 项阅读发现清单：演示版 v2 的 ITEMS 数组，一字不改。 */
    val HAZARDS: List<HazardItem> =
        listOf(
            HazardItem(1, "认识封面上的主角", RiskLevel.HIGH),
            HazardItem(2, "读出书名和作者", RiskLevel.HIGH),
            HazardItem(3, "找到最喜欢的一页", RiskLevel.HIGH),
            HazardItem(4, "学会一个新词语", RiskLevel.MEDIUM),
            HazardItem(5, "观察插图里的细节", RiskLevel.MEDIUM),
            HazardItem(6, "复述故事的开头", RiskLevel.MEDIUM),
            HazardItem(7, "猜一猜故事的结尾", RiskLevel.MEDIUM),
            HazardItem(8, "找出故事发生的地方", RiskLevel.HIGH),
            HazardItem(9, "说出喜欢的角色", RiskLevel.MEDIUM),
            HazardItem(10, "完成一次朗读打卡", RiskLevel.MEDIUM),
            HazardItem(11, "画下心中的场景", RiskLevel.HIGH),
            HazardItem(12, "和家长分享感受", RiskLevel.LOW),
        )

    /**
     * 专属阅读任务：演示版 v2 的 EXTRA 表，按书籍类型取。
     * key 为书籍类型；「其他」无专属阅读任务。
     */
    val EXTRA_CHECKS: Map<String, List<HazardItem>> =
        mapOf(
            "绘本故事" to
            listOf(
                    HazardItem(101, "找到绘本的色彩", RiskLevel.HIGH),
                    HazardItem(102, "说出图画里的表情", RiskLevel.MEDIUM),
                    HazardItem(103, "猜下一页会发生什么", RiskLevel.MEDIUM),
                ),
            "自然科普" to
            listOf(
                    HazardItem(111, "带电显示异常", RiskLevel.HIGH),
                    HazardItem(112, "记录刀闸位置异常", RiskLevel.HIGH),
                    HazardItem(113, "操作机构卡涩", RiskLevel.MEDIUM),
                ),
            "诗歌朗读" to
            listOf(
                    HazardItem(121, "认识一种昆虫", RiskLevel.HIGH),
                    HazardItem(122, "找到昆虫的翅膀", RiskLevel.MEDIUM),
                    HazardItem(123, "说出昆虫的习性", RiskLevel.MEDIUM),
                ),
            "冒险小说" to
            listOf(
                    HazardItem(131, "读出诗歌的节奏", RiskLevel.MEDIUM),
                    HazardItem(132, "找到押韵的词语", RiskLevel.MEDIUM),
                    HazardItem(133, "背诵一句诗", RiskLevel.HIGH),
                ),
            "记录补偿柜" to
                listOf(
                    HazardItem(141, "找到航海路线", RiskLevel.MEDIUM),
                    HazardItem(142, "认识一种海洋生物", RiskLevel.MEDIUM),
                    HazardItem(143, "说出冒险的勇气", RiskLevel.HIGH),
                ),
        )

    /** 4 个示例场景：演示版 v2 的 SAMPLES 数组，预置勾选已换算成阅读发现 id。 */
    val DEVICES: List<InspectionDevice> =
        listOf(
            InspectionDevice(
                id = 1,
                name = "示例 1：《小王子》",
            deviceType = "绘本故事",
            location = "儿童书房 · 故事书架",
                presetChecks = listOf(1, 5, 9),
            ),
            InspectionDevice(
                id = 2,
                name = "示例 2：《昆虫记》",
            deviceType = "自然科普",
            location = "儿童书房 · 科普书架",
                presetChecks = listOf(4, 9),
            ),
            InspectionDevice(
                id = 3,
                name = "示例 3：《唐诗三百首》",
            deviceType = "诗歌朗读",
            location = "儿童书房 · 诗歌角",
                presetChecks = listOf(2, 6, 10),
            ),
            InspectionDevice(
                id = 4,
                name = "示例 4：《海底两万里》",
            deviceType = "冒险小说",
            location = "儿童书房 · 冒险书架",
                presetChecks = listOf(5),
            ),
        )

    /** 默认小读者：演示版 v2 的 inspector 默认值。 */
    const val DEFAULT_INSPECTOR: String = "小读者"

    /** 记录方式（第一阶段只有亲子勾选；AI 故事故事识别接线是第二阶段）。 */
    const val RECOGNITION_MODE_MANUAL: String = "亲子勾选"

    /** 记录方式（AI 故事故事识别成功后，演示版 v2 的 aiMode）。 */
    const val RECOGNITION_MODE_AI: String = "AI 故事故事识别 + 家长核对"

    /** 记录方式（AI 调用失败后，演示版 v2 的 aiMode）。 */
    const val RECOGNITION_MODE_AI_FAILED: String = "亲子勾选（AI 未接通）"

    /**
     * 阅读发现建议：演示版 v2 的 genReport 规则。
     * 最喜欢值得反复重读并分享；中、想再读加入阅读计划、记录留档。
     */
    fun adviceFor(risk: RiskLevel): String =
        when (risk) {
            RiskLevel.HIGH -> "值得反复重读并分享"
            RiskLevel.MEDIUM, RiskLevel.LOW -> "加入阅读计划、记录留档"
        }

    /**
     * 总体结论：演示版 v2 的 genReport 规则。
     * 有最喜欢建议尽快重读；只有中想再读为一般阅读发现；无阅读发现为还没有记录阅读发现。
     */
    fun overallConclusion(highCount: Int, totalCount: Int): String =
        when {
            highCount > 0 -> "建议尽快重读"
            totalCount > 0 -> "一般阅读发现，建议继续探索"
            else -> "还没有记录阅读发现"
        }

    fun hazardById(id: Int): HazardItem? = HAZARDS.find { it.id == id }

    fun extraChecksFor(deviceType: String?): List<HazardItem> =
        if (deviceType == null) emptyList() else EXTRA_CHECKS[deviceType] ?: emptyList()

    /** 报告免责：演示版 v2 的报告末尾，一字不改。 */
    const val REPORT_DISCLAIMER: String =
        "本报告由儿童虚拟书房辅助生成，仅记录亲子阅读过程；请家长陪同使用并注意用眼休息。"

    /** 页面免责：演示版 v2 页面底部的免责，一字不改。 */
    const val PAGE_DISCLAIMER: String =
        "本报告由儿童虚拟书房辅助生成，仅记录亲子阅读过程；请家长陪同使用并注意用眼休息。"
}
