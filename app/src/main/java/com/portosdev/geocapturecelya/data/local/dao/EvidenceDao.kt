package com.portosdev.geocapturecelya.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.portosdev.geocapturecelya.data.local.entity.EvidenceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EvidenceDao {

    @Query(
        """
        SELECT * FROM evidences
        WHERE userId = :userId
          AND (title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%')
        ORDER BY timestamp DESC
        """
    )
    fun observeEvidences(userId: String, query: String): Flow<List<EvidenceEntity>>

    @Query("SELECT * FROM evidences WHERE userId = :userId AND id = :evidenceId LIMIT 1")
    fun observeEvidenceById(userId: String, evidenceId: String): Flow<EvidenceEntity?>

    @Query("SELECT COUNT(*) FROM evidences WHERE userId = :userId AND isSynced = 0")
    fun observePendingSyncCount(userId: String): Flow<Int>

    @Query("SELECT * FROM evidences WHERE userId = :userId AND isSynced = 0 ORDER BY timestamp ASC")
    suspend fun getPendingSyncEvidences(userId: String): List<EvidenceEntity>

    @Query("UPDATE evidences SET isSynced = :isSynced WHERE userId = :userId AND id = :evidenceId")
    suspend fun updateSyncStatus(userId: String, evidenceId: String, isSynced: Boolean)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvidence(evidence: EvidenceEntity)
}
