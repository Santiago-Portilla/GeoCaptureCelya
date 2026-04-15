package com.portosdev.geocapturecelya.di

import com.portosdev.geocapturecelya.domain.use_cases.auth.AuthUseCases
import com.portosdev.geocapturecelya.domain.use_cases.auth.CheckActiveSessionUseCase
import com.portosdev.geocapturecelya.domain.use_cases.auth.LoginWithEmailUseCase
import com.portosdev.geocapturecelya.domain.use_cases.auth.LoginWithGoogleUseCase
import com.portosdev.geocapturecelya.domain.use_cases.auth.LogoutUseCase
import com.portosdev.geocapturecelya.domain.use_cases.auth.RegisterWithEmailUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideAuthUseCases(
        loginWithEmailUseCase: LoginWithEmailUseCase,
        registerWithEmailUseCase: RegisterWithEmailUseCase,
        loginWithGoogleUseCase: LoginWithGoogleUseCase,
        checkActiveSessionUseCase: CheckActiveSessionUseCase,
        logoutUseCase: LogoutUseCase,
    ): AuthUseCases {
        return AuthUseCases(
            loginWithEmailUseCase = loginWithEmailUseCase,
            registerWithEmailUseCase = registerWithEmailUseCase,
            loginWithGoogleUseCase = loginWithGoogleUseCase,
            checkActiveSessionUseCase = checkActiveSessionUseCase,
            logoutUseCase = logoutUseCase,
        )
    }
}
