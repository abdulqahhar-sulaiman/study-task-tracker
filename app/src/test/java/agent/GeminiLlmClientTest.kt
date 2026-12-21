
package com.fni421.studytasktracker.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiLlmClientTest {

    private val client = GeminiLlmClient(apiKey = "test-key")

    @Test
    fun parseResponse_returnsText_whenGeminiRepliesWithText() {
        val json = """
            {
                "candidates": [
                    {
                        "content": {
                            "parts": [
                                {
                                    "text": "You have three study tasks."
                                }
                            ]
                        }
                    }
                ]
            }
        """.trimIndent()

        val result = client.parseResponse(json)

        assertTrue(result is LlmReply.Text)
        assertEquals(
            "You have three study tasks.",
            (result as LlmReply.Text).text
        )
    }

    @Test
    fun parseResponse_returnsToolCall_whenGeminiRequestsFunction() {
        val json = """
            {
                "candidates": [
                    {
                        "content": {
                            "parts": [
                                {
                                    "functionCall": {
                                        "id": "call-123",
                                        "name": "add_task",
                                        "args": {
                                            "title": "Study algorithms",
                                            "subject": "Computer Science"
                                        }
                                    }
                                }
                            ]
                        }
                    }
                ]
            }
        """.trimIndent()

        val result = client.parseResponse(json)

        assertTrue(result is LlmReply.ToolCalls)

        val call = (result as LlmReply.ToolCalls).calls.first()

        assertEquals("call-123", call.id)
        assertEquals("add_task", call.name)
        assertEquals(
            "Study algorithms",
            org.json.JSONObject(call.argumentsJson).getString("title")
        )
    }
}