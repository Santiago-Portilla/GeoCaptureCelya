package com.portosdev.geocapturecelya.domain.use_cases.evidence

import com.portosdev.geocapturecelya.domain.repository.EvidenceRepository
import javax.inject.Inject

class SyncPendingEvidencesUseCase @Inject constructor(
    private val repository: EvidenceRepository,
) {
    suspend operator fun invoke(): Result<Int> = repository.syncPendingEvidences()
}
