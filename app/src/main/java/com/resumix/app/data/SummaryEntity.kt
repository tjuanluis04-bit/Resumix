package com.resumix.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "summaries")
data class SummaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val originalText: String,
    val summaryText: String,
    val originalWordCount: Int,
    val summaryWordCount: Int,
    val reductionPercent: Int,
    val createdAt: Long
)
