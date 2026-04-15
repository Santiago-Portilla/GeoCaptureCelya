package com.portosdev.geocapturecelya.domain.use_cases.evidence

import com.portosdev.geocapturecelya.domain.model.Evidence
import com.portosdev.geocapturecelya.domain.repository.EvidenceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetEvidenceByIdUseCase @Inject constructor(
    private val repository: EvidenceRepository,
) {
    operator fun invoke(evidenceId: String): Flow<Evidence?> {
        return repository.observeEvidenceById(evidenceId)
    }
}
