package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assistant_logs")
data class AssistantLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userQuery: String,
    val assistantResponse: String,
    val actionType: String = "CHAT", // ALARM, NOTE, REMINDER, CALL, QNA, CHAT
    val timestamp: Long = System.currentTimeMillis()
)
