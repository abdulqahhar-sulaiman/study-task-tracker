
package com.fni421.studytasktracker.agent


import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

class GeminiLlmClient(
    private val apiKey: String = com.fni421.studytasktracker.BuildConfig.LLM_API_KEY,
    private val model: String = "gemini-2.5-flash"
) : LlmClient {

    private val thoughtSignatures = mutableMapOf<String, String>()

    override suspend fun chat(
        messages: List<ChatMessage>,
        tools: List<ToolSpec>
    ): LlmReply = withContext(Dispatchers.IO) {

        if (apiKey.isBlank()) {
            throw IOException("Gemini API key is missing. Check local.properties.")
        }

        val systemText = messages
            .filter { it.role == "system" }
            .joinToString("\n") { it.content }

        val requestBody = JSONObject()
        val contents = JSONArray()

        for (message in messages) {
            when (message.role) {

                "system" -> Unit

                "user" -> {
                    contents.put(
                        JSONObject()
                            .put("role", "user")
                            .put(
                                "parts",
                                JSONArray().put(
                                    JSONObject().put("text", message.content)
                                )
                            )
                    )
                }

                "assistant" -> {
                    val parts = JSONArray()

                    if (message.content.isNotBlank()) {
                        parts.put(
                            JSONObject().put("text", message.content)
                        )
                    }

                    for (call in message.toolCalls) {
                        val functionCall = JSONObject()
                            .put("name", call.name)
                            .put("args", JSONObject(call.argumentsJson))

                        val signature = thoughtSignatures[call.id]
                        val part = JSONObject()
                            .put("functionCall", functionCall)

                        if (signature != null) {
                            part.put("thoughtSignature", signature)
                        }

                        parts.put(part)
                    }

                    if (parts.length() > 0) {
                        contents.put(
                            JSONObject()
                                .put("role", "model")
                                .put("parts", parts)
                        )
                    }
                }

                "tool" -> {
                    val call = messages
                        .asSequence()
                        .flatMap { it.toolCalls.asSequence() }
                        .firstOrNull { it.id == message.toolCallId }
                        ?: throw IOException(
                            "Could not find the tool call for ${message.toolCallId}"
                        )

                    val functionResponse = JSONObject()
                        .put("name", call.name)
                        .put(
                            "response",
                            JSONObject().put("result", message.content)
                        )

                    contents.put(
                        JSONObject()
                            .put("role", "user")
                            .put(
                                "parts",
                                JSONArray().put(
                                    JSONObject().put(
                                        "functionResponse",
                                        functionResponse
                                    )
                                )
                            )
                    )
                }
            }
        }

        requestBody.put("contents", contents)

        if (systemText.isNotBlank()) {
            requestBody.put(
                "systemInstruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(
                        JSONObject().put("text", systemText)
                    )
                )
            )
        }

        if (tools.isNotEmpty()) {
            val declarations = JSONArray()

            for (tool in tools) {
                declarations.put(
                    JSONObject()
                        .put("name", tool.name)
                        .put("description", tool.description)
                        .put(
                            "parameters",
                            convertSchema(JSONObject(tool.parametersJson))
                        )
                )
            }

            requestBody.put(
                "tools",
                JSONArray().put(
                    JSONObject().put(
                        "functionDeclarations",
                        declarations
                    )
                )
            )
        }

        val endpoint =
            "https://generativelanguage.googleapis.com/v1beta/models/" +
                    "$model:generateContent?key=$apiKey"

        val connection = URL(endpoint).openConnection()
                as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 30000
            connection.doOutput = true
            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            connection.outputStream.use {
                it.write(requestBody.toString().toByteArray(Charsets.UTF_8))
            }

            val status = connection.responseCode

            val responseText = (
                    if (status in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }
                    )?.bufferedReader()?.use { it.readText() }
                ?: throw IOException("Gemini returned an empty response.")

            if (status !in 200..299) {
                val errorMessage = try {
                    JSONObject(responseText)
                        .optJSONObject("error")
                        ?.optString("message")
                        ?: responseText
                } catch (_: Exception) {
                    responseText
                }

                throw IOException("Gemini API error ($status): $errorMessage")
            }

            parseResponse(responseText)

        } finally {
            connection.disconnect()
        }
    }

    internal fun parseResponse(responseText: String): LlmReply {
        val response = JSONObject(responseText)

        val candidate = response
            .optJSONArray("candidates")
            ?.optJSONObject(0)
            ?: throw IOException("Gemini returned no response candidates.")

        val parts = candidate
            .optJSONObject("content")
            ?.optJSONArray("parts")
            ?: throw IOException("Gemini returned no response parts.")

        val text = StringBuilder()
        val calls = mutableListOf<ToolCall>()

        for (i in 0 until parts.length()) {
            val part = parts.optJSONObject(i) ?: continue

            val textPart = part.optString("text", "")
            if (textPart.isNotBlank()) {
                text.append(textPart)
            }

            val functionCall = part.optJSONObject("functionCall")

            if (functionCall != null) {
                val id = functionCall.optString("id")
                    .takeIf { it.isNotBlank() }
                    ?: UUID.randomUUID().toString()

                val name = functionCall.optString("name")

                if (name.isBlank()) {
                    throw IOException("Gemini returned a tool call without a name.")
                }

                val arguments = functionCall.optJSONObject("args")
                    ?: JSONObject()

                val signature = part.optString("thoughtSignature", "")
                if (signature.isNotBlank()) {
                    thoughtSignatures[id] = signature
                }

                calls.add(
                    ToolCall(
                        id = id,
                        name = name,
                        argumentsJson = arguments.toString()
                    )
                )
            }
        }

        return if (calls.isNotEmpty()) {
            LlmReply.ToolCalls(calls)
        } else {
            LlmReply.Text(text.toString())
        }
    }

    private fun convertSchema(schema: JSONObject): JSONObject {
        val converted = JSONObject()
        val keys = schema.keys()

        while (keys.hasNext()) {
            val key = keys.next()
            val value = schema.get(key)

            when {
                key == "type" && value is String -> {
                    converted.put(key, value.uppercase())
                }

                value is JSONObject -> {
                    converted.put(key, convertSchema(value))
                }

                value is JSONArray -> {
                    val array = JSONArray()

                    for (i in 0 until value.length()) {
                        val item = value.get(i)

                        array.put(
                            if (item is JSONObject) {
                                convertSchema(item)
                            } else {
                                item
                            }
                        )
                    }

                    converted.put(key, array)
                }

                else -> converted.put(key, value)
            }
        }

        return converted
    }
}