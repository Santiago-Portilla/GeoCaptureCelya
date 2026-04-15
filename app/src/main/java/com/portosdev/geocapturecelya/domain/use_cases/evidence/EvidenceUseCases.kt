package com.portosdev.geocapturecelya.domain.use_cases.evidence

/**
 * Agrupador de casos de uso del módulo de evidencias.
 */
data class EvidenceUseCases(
    val saveEvidenceUseCase: SaveEvidenceUseCase,
    val getEvidencesUseCase: GetEvidencesUseCase,
    val getEvidenceByIdUseCase: GetEvidenceByIdUseCase,
    val getPendingSyncCountUseCase: GetPendingSyncCountUseCase,
    val syncPendingEvidencesUseCase: SyncPendingEvidencesUseCase,
)
