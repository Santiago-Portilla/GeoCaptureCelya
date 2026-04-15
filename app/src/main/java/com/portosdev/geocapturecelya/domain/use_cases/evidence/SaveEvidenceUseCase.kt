package com.portosdev.geocapturecelya.domain.use_cases.evidence

import com.portosdev.geocapturecelya.domain.model.Evidence
import com.portosdev.geocapturecelya.domain.repository.EvidenceRepository
import javax.inject.Inject

/**
 * Caso de uso para guardar una evidencia localmente.
 */
class SaveEvidenceUseCase @Inject constructor(
    private val evidenceRepository: EvidenceRepository,
) {
    suspend operator fun invoke(evidence: Evidence) {
        evidenceRepository.saveEvidence(evidence)
    }
}
