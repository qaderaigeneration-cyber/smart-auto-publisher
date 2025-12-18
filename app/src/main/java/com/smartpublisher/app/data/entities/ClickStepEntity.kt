package com.smartpublisher.app.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "click_steps")
data class ClickStepEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val order: Int,
    val imageUri: String,
    val boxX: Float,
    val boxY: Float,
    val boxWidth: Float,
    val boxHeight: Float,
    val keyword: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object
}
