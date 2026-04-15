package com.portosdev.geocapturecelya.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.portosdev.geocapturecelya.data.local.dao.EvidenceDao
import com.portosdev.geocapturecelya.data.local.entity.EvidenceEntity

@Database(
    entities = [EvidenceEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun evidenceDao(): EvidenceDao
}
