package com.portosdev.geocapturecelya.di

import com.portosdev.geocapturecelya.data.repository.AuthRepositoryImpl
import com.portosdev.geocapturecelya.data.repository.EvidenceRepositoryImpl
import com.portosdev.geocapturecelya.domain.repository.AuthRepository
import com.portosdev.geocapturecelya.domain.repository.EvidenceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo de bindings de repositorios.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindEvidenceRepository(
        evidenceRepositoryImpl: EvidenceRepositoryImpl,
    ): EvidenceRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl,
    ): AuthRepository
}
