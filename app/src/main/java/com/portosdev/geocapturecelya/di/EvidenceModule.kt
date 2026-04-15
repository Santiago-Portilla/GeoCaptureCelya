package com.portosdev.geocapturecelya.di

import com.portosdev.geocapturecelya.domain.use_cases.evidence.EvidenceUseCases
import com.portosdev.geocapturecelya.domain.use_cases.evidence.GetEvidenceByIdUseCase
import com.portosdev.geocapturecelya.domain.use_cases.evidence.GetEvidencesUseCase
import com.portosdev.geocapturecelya.domain.use_cases.evidence.GetPendingSyncCountUseCase
import com.portosdev.geocapturecelya.domain.use_cases.evidence.SaveEvidenceUseCase
import com.portosdev.geocapturecelya.domain.use_cases.evidence.SyncPendingEvidencesUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo de casos de uso de evidencias.
 */
@Module
@InstallIn(SingletonComponent::class)
object EvidenceModule {

    @Provides
    @Singleton
    fun provideEvidenceUseCases(
        saveEvidenceUseCase: SaveEvidenceUseCase,
        getEvidencesUseCase: GetEvidencesUseCase,
        getEvidenceByIdUseCase: GetEvidenceByIdUseCase,
        getPendingSyncCountUseCase: GetPendingSyncCountUseCase,
        syncPendingEvidencesUseCase: SyncPendingEvidencesUseCase,
    ): EvidenceUseCases {
        return EvidenceUseCases(
            saveEvidenceUseCase = saveEvidenceUseCase,
            getEvidencesUseCase = getEvidencesUseCase,
            getEvidenceByIdUseCase = getEvidenceByIdUseCase,
            getPendingSyncCountUseCase = getPendingSyncCountUseCase,
            syncPendingEvidencesUseCase = syncPendingEvidencesUseCase,
        )
    }
}
