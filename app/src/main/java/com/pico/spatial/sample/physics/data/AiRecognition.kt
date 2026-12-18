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

import android.os.Handler
import android.os.Looper
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/**
 * AI 故事故事识别接线（路线一第二阶段）。
 *
 * 端点、模型、提示词与请求格式照搬 FUTURE MAKERS 演示版 v2
 * ((002)儿童虚拟书房-demo.html) 的 callAI，一字不改口径。
 * 演示版用 示例 实拍照片实测：AI 检出 1 项「缺标识」，置信度 0.8。
 *
 * API Key 只经调用方传入（使用者在书籍上现填），不写进仓库、不落盘。
 * 无网 / 无 Key / 调用失败时回落到亲子勾选（与演示版 v2 相同），功能不断。
 * 不引入新依赖：联网用 HttpURLConnection，JSON 解析手写（只解析本接口
 * 的固定结构），后台线程用 kotlin.concurrent.thread。
 */

/** 模型返回的 found 数组中的一项（演示版 v2 的 AI 提示词格式）。 */
data class AiFound(
    val id: Int,
    val confidence: Double,
    val note: String,
)

object AiRecognition {
    /** 演示版 v2 的 AI_ENDPOINT。 */
    const val ENDPOINT: String = "https://apihub.agnes-ai.com/v1/chat/completions"

    /** 演示版 v2 的 AI_MODEL。 */
    const val MODEL: String = "agnes-3.0-flash"

    /** 演示版 v2 的 AI_PROMPT，一字不改。 */
    const val PROMPT: String =
        "你是一名儿童阅读陪伴助手。请看这张书页或书架照片，从下面任务清单中找出照片里肉眼可见、已经完成或可以确认的阅读发现，只选确实能从照片上看到的，不要猜测：1 认识封面上的主角；2 读出书名和作者；3 找到最喜欢的一页；4 学会一个新词语；5 观察插图里的细节；6 复述故事的开头；7 猜一猜故事的结尾；8 找出故事发生的地方；9 说出喜欢的角色；10 完成一次朗读打卡；11 画下心中的场景；12 和家长分享感受。只返回 JSON：{\"found\": [{\"id\": 数字, \"confidence\": 0到1, \"note\": \"简述依据\"}]}。如果没有发现，found 为空数组。不要返回其他文字。"found\": [{\"id\": 数字, \"confidence\": 0到1, \"note\": \"简述依据\"}]}。如果没发现阅读发现，found 为空数组。不要返回其他文字。"

    /**
     * 在后台线程调用 Agnes 视觉模型，完成后回调 onResult。
     * 成功时 found 为解析出的列表、error 为 null；失败时 found 为 null、
     * error 为原因（与演示版 v2 的 catch 行为一致）。
     * 回调贴到主线程，调用方可在回调里直接写 Compose 状态。
     */
    fun recognize(
        apiKey: String,
        imageDataUri: String,
        onResult: (List<AiFound>?, String?) -> Unit,
    ) {
        thread {
            var found: List<AiFound>? = null
            var error: String? = null
            try {
                found = callApi(apiKey, imageDataUri)
            } catch (e: Exception) {
                error = e.message ?: e.toString()
            }
            Handler(Looper.getMainLooper()).post { onResult(found, error) }
        }
    }

    private fun callApi(apiKey: String, imageDataUri: String): List<AiFound> {
        val conn = URL(ENDPOINT).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Authorization", "Bearer $apiKey")
            conn.connectTimeout = 30_000
            conn.readTimeout = 120_000
            conn.doOutput = true
            val body = buildRequestBody(imageDataUri)
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(body) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val response =
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            if (code !in 200..299) {
                val detail = response.take(200)
                throw IllegalStateException("接口返回 $code：$detail")
            }
            val content = extractMessageContent(response)
                ?: throw IllegalStateException("接口返回内容为空")
            return parseFound(content)
        } finally {
            conn.disconnect()
        }
    }

    /** 请求体：演示版 v2 的 callAI 结构（temperature 0.2，max_tokens 800）。 */
    private fun buildRequestBody(imageDataUri: String): String {
        val prompt = jsonEscape(PROMPT)
        val image = jsonEscape(imageDataUri)
        return "{\"model\":\"$MODEL\",\"messages\":[{\"role\":\"user\",\"content\":[{\"type\":\"text\",\"text\":\"$prompt\"},{\"type\":\"image_url\",\"image_url\":{\"url\":\"$image\"}}]}],\"temperature\":0.2,\"max_tokens\":800}"
    }

    /** JSON 字符串转义（中文原样保留）。 */
    fun jsonEscape(value: String): String {
        val out = StringBuilder(value.length + 16)
        for (ch in value) {
            when (ch) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                '\b' -> out.append("\\b")
                '\u000C' -> out.append("\\f")
                else -> if (ch < ' ') out.append(String.format("\\u%04x", ch.code)) else out.append(ch)
            }
        }
        return out.toString()
    }

    /** 从 chat completions 响应里取出 choices[0].message.content（JSON 字符串值）。 */
    fun extractMessageContent(response: String): String? {
        val keyIndex = response.indexOf("\"content\"")
        if (keyIndex < 0) return null
        var i = response.indexOf(':', keyIndex + 9)
        if (i < 0) return null
        i++
        while (i < response.length && response[i].isWhitespace()) i++
        if (i >= response.length || response[i] != '"') return null
        i++
        val out = StringBuilder()
        while (i < response.length) {
            val ch = response[i]
            if (ch == '"') return out.toString()
            if (ch == '\\' && i + 1 < response.length) {
                when (val next = response[i + 1]) {
                    '"' -> out.append('"')
                    '\\' -> out.append('\\')
                    '/' -> out.append('/')
                    'n' -> out.append('\n')
                    'r' -> out.append('\r')
                    't' -> out.append('\t')
                    'b' -> out.append('\b')
                    'f' -> out.append('\u000C')
                    'u' -> {
                        if (i + 5 < response.length) {
                            val code = response.substring(i + 2, i + 6).toIntOrNull(16)
                            if (code != null) out.append(code.toChar())
                            i += 4
                        }
                    }
                    else -> out.append(next)
                }
                i += 2
            } else {
                out.append(ch)
                i++
            }
        }
        return null
    }

    /**
     * 解析模型返回的 {\"found\": [{\"id\": n, \"confidence\": x, "note": "..."}]}。
     * 演示版 v2 的做法：先去掉可能的代码块围栏，再取首尾大括号之间的 JSON。
     * 各字段按字段名独立解析，不依赖 id、confidence、note 的出现顺序；
     * found 数组非空却一项都解析不出时按解析失败处理（调用方回落亲子模式）。
     */
    fun parseFound(content: String): List<AiFound> {
        var text = content.trim()
        if (text.startsWith("```")) {
            text = text.removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        }
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        if (start < 0 || end <= start) return emptyList()
        val json = text.substring(start, end + 1)
        val idPattern = Regex(""""id"\s*:\s*(\d+)""")
        val confidencePattern = Regex(""""confidence"\s*:\s*([0-9.]+)""")
        val notePattern = Regex(""""note"\s*:\s*"((?:[^"\\]|\\.)*)"""")
        val found = mutableListOf<AiFound>()
        for (obj in Regex("""\{[^{}]*\}""").findAll(json)) {
            val objText = obj.value
            val id = idPattern.find(objText)?.groupValues?.get(1)?.toIntOrNull() ?: continue
            val confidence =
                confidencePattern.find(objText)?.groupValues?.get(1)?.toDoubleOrNull() ?: 0.0
            val noteRaw = notePattern.find(objText)?.groupValues?.get(1) ?: continue
            found.add(AiFound(id, confidence, unescapeJsonString(noteRaw)))
        }
        if (found.isEmpty()) {
            val foundKey = json.indexOf("\"found\"")
            val arrayStart = if (foundKey >= 0) json.indexOf('[', foundKey) else -1
            val arrayEnd = if (arrayStart >= 0) json.indexOf(']', arrayStart) else -1
            if (arrayStart >= 0 && arrayEnd > arrayStart + 1) {
                throw IllegalStateException("AI 返回内容无法解析")
            }
        }
        return found
    }

    private fun unescapeJsonString(value: String): String {
        val out = StringBuilder(value.length)
        var i = 0
        while (i < value.length) {
            val ch = value[i]
            if (ch == '\\' && i + 1 < value.length) {
                when (val next = value[i + 1]) {
                    '"' -> out.append('"')
                    '\\' -> out.append('\\')
                    '/' -> out.append('/')
                    'n' -> out.append('\n')
                    'r' -> out.append('\r')
                    't' -> out.append('\t')
                    'b' -> out.append('\b')
                    'f' -> out.append('\u000C')
                    'u' -> {
                        if (i + 5 < value.length) {
                            val code = value.substring(i + 2, i + 6).toIntOrNull(16)
                            if (code != null) out.append(code.toChar())
                            i += 4
                        }
                    }
                    else -> out.append(next)
                }
                i += 2
            } else {
                out.append(ch)
                i++
            }
        }
        return out.toString()
    }
}
