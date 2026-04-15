package com.portosdev.geocapturecelya.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad local para persistir evidencias en Room.
 */
@Entity(tableName = "evidences")
data class EvidenceEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val description: String,
    val photoUri: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val isSynced: Boolean,
    val distanceToBaseMeters: Int,
)
