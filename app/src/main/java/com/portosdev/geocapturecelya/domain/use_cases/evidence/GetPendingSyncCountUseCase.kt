package com.portosdev.geocapturecelya.domain.use_cases.evidence

import com.portosdev.geocapturecelya.domain.repository.EvidenceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetPendingSyncCountUseCase @Inject constructor(
    private val repository: EvidenceRepository,
) {
    operator fun invoke(): Flow<Int> = repository.observePendingSyncCount()
}
