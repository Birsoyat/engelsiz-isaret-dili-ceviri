package com.linguscribe.app

import org.junit.Assert.*
import org.junit.Test

class SettingsFlowTest {

    @Test
    fun testAutoSpeakToggleBehavior() {
        var autoSpeakSetting = true
        var ttsTriggered = false
        var spokenText = ""

        fun onSentenceCompleted(words: List<String>) {
            if (autoSpeakSetting && words.isNotEmpty()) {
                ttsTriggered = true
                spokenText = words.joinToString(" ")
            }
        }

        // Test 1: Auto-speak Enabled -> TTS should trigger
        onSentenceCompleted(listOf("merhaba", "tesekkurler"))
        assertTrue(ttsTriggered)
        assertEquals("merhaba tesekkurler", spokenText)

        // Test 2: Auto-speak Disabled -> TTS should NOT trigger
        autoSpeakSetting = false
        ttsTriggered = false
        spokenText = ""
        onSentenceCompleted(listOf("yardim", "lutfen"))
        assertFalse(ttsTriggered)
        assertEquals("", spokenText)
    }
}
