package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val dateTimeMillis: Long,
    val isCompleted: Boolean = false,
    val category: String = "Personal",
    val createdAt: Long = System.currentTimeMillis()
)
