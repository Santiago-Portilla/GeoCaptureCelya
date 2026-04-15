package com.portosdev.geocapturecelya.domain.use_cases.evidence

import com.portosdev.geocapturecelya.domain.model.Evidence
import com.portosdev.geocapturecelya.domain.repository.EvidenceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Caso de uso para observar evidencias con filtro opcional.
 */
class GetEvidencesUseCase @Inject constructor(
    private val evidenceRepository: EvidenceRepository,
) {
    operator fun invoke(query: String): Flow<List<Evidence>> {
        return evidenceRepository.observeEvidences(query)
    }
}
