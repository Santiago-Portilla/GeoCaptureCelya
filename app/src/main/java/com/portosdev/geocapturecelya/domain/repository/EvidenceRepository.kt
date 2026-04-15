package com.portosdev.geocapturecelya.domain.repository

import com.portosdev.geocapturecelya.domain.model.Evidence
import kotlinx.coroutines.flow.Flow

/**
 * Contrato del módulo de evidencias.
 */
interface EvidenceRepository {
    fun observeEvidences(query: String): Flow<List<Evidence>>
    fun observeEvidenceById(evidenceId: String): Flow<Evidence?>
    fun observePendingSyncCount(): Flow<Int>
    suspend fun saveEvidence(evidence: Evidence)
    suspend fun syncPendingEvidences(): Result<Int>
}
