package com.zeeai.app.data

import kotlinx.serialization.Serializable

@Serializable
data class AiModelOption(
    val id: String,
    val displayName: String
)

@Serializable
data class PhoneAction(
    val type: String, // "OPEN_APP", "PLAY_MEDIA", "SET_ALARM", "TAP", "SCROLL", "TYPE_TEXT", "SYSTEM_SETTING", "SEND_MESSAGE", "NONE"
    val packageName: String? = null,
    val deepLink: String? = null,
    val webFallbackUrl: String? = null,
    val query: String? = null,
    val text: String? = null,
    val x: Float? = null,
    val y: Float? = null,
    val direction: String? = null, // "UP", "DOWN", "LEFT", "RIGHT"
    val hour: Int? = null,
    val minute: Int? = null,
    val targetSetting: String? = null // "WIFI", "BLUETOOTH", "SOUND", "DISPLAY"
)

@Serializable
data class AiChatRequest(
    val message: String,
    val modelId: String,
    val speakingStyle: String,
    val history: List<ChatHistoryItem>,
    val memories: List<String>,
    val saveMemoryEnabled: Boolean
)

@Serializable
data class ChatHistoryItem(
    val role: String, // "user" or "model"
    val text: String
)

@Serializable
data class AiChatResponse(
    val reply: String,
    val action: PhoneAction? = null,
    val newMemories: List<String> = emptyList()
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class SavedMemory(
    val id: String,
    val fact: String,
    val createdAt: Long
)

data class UserSettings(
    val selectedModelId: String = "",
    val selectedModelName: String = "Gemini Flash",
    val speakingStyle: String = "Ramah",
    val appearanceStyle: String = "Neumorphism Monokrom",
    val memoryEnabled: Boolean = true,
    val themeMode: Int = 1 // 0 = Terang, 1 = Sistem, 2 = Gelap
)
