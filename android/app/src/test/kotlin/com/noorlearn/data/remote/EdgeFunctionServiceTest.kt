package com.noorlearn.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EdgeFunctionServiceTest {

    @Test
    fun `extractAssistantContent parses ai-proxy content field`() {
        val raw = """{"content":"Wa Alaikum Assalam! How can I help?","model":"nvidia/nemotron-3.5-lightning:free"}"""
        assertEquals(
            "Wa Alaikum Assalam! How can I help?",
            EdgeFunctionService.extractAssistantContent(raw)
        )
    }

    @Test
    fun `extractAssistantContent parses OpenRouter choices message string`() {
        val raw = """
            {
              "choices": [
                {
                  "message": {
                    "role": "assistant",
                    "content": "  Read with Tartil and consistency.  "
                  }
                }
              ]
            }
        """.trimIndent()
        assertEquals(
            "Read with Tartil and consistency.",
            EdgeFunctionService.extractAssistantContent(raw)
        )
    }

    @Test
    fun `extractAssistantContent rejects null content when reasoning exhausts tokens`() {
        val raw = """
            {
              "choices": [
                {
                  "message": {
                    "role": "assistant",
                    "content": null,
                    "reasoning": "thinking..."
                  }
                }
              ]
            }
        """.trimIndent()
        assertNull(EdgeFunctionService.extractAssistantContent(raw))
    }

    @Test
    fun `extractAssistantContent parses Gemini generateContent candidates`() {
        val raw = """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      { "text": "Surah Al-Fatiha has seven verses." }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()
        assertEquals(
            "Surah Al-Fatiha has seven verses.",
            EdgeFunctionService.extractAssistantContent(raw)
        )
    }

    @Test
    fun `extractAssistantContent returns null for blank or malformed input`() {
        assertNull(EdgeFunctionService.extractAssistantContent(""))
        assertNull(EdgeFunctionService.extractAssistantContent("not json"))
    }
}
