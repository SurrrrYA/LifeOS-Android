package com.lifeos.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
@Entity(tableName = "holidays", indices = [Index("date")])
data class HolidayEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val date: Long,
    val category: String = "Nasional",
    val isNational: Boolean = true
)
