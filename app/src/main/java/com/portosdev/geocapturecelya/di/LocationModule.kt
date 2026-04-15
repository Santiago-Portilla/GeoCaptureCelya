package com.portosdev.geocapturecelya.di

import android.content.Context
import com.google.android.gms.location.LocationServices
import com.portosdev.geocapturecelya.data.repository.LocationTrackerImpl
import com.portosdev.geocapturecelya.domain.repository.LocationTrackerRepository
import com.portosdev.geocapturecelya.domain.use_cases.location.GetBaseLocationUseCase
import com.portosdev.geocapturecelya.domain.use_cases.location.GetCurrentLocationUseCase
import com.portosdev.geocapturecelya.domain.use_cases.location.LocationUseCases
import com.portosdev.geocapturecelya.domain.use_cases.location.SaveBaseLocationUseCase
import com.portosdev.geocapturecelya.domain.use_cases.location.ValidateLocationRadiusUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocationModule {

    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(
        @ApplicationContext context: Context,
    ) = LocationServices.getFusedLocationProviderClient(context)

    @Provides
    @Singleton
    fun provideLocationTrackerRepository(
        impl: LocationTrackerImpl,
    ): LocationTrackerRepository = impl

    @Provides
    @Singleton
    fun provideLocationUseCases(
        getCurrentLocationUseCase: GetCurrentLocationUseCase,
        saveBaseLocationUseCase: SaveBaseLocationUseCase,
        getBaseLocationUseCase: GetBaseLocationUseCase,
        validateLocationRadiusUseCase: ValidateLocationRadiusUseCase,
    ): LocationUseCases = LocationUseCases(
        getCurrentLocationUseCase = getCurrentLocationUseCase,
        saveBaseLocationUseCase = saveBaseLocationUseCase,
        getBaseLocationUseCase = getBaseLocationUseCase,
        validateLocationRadiusUseCase = validateLocationRadiusUseCase,
    )
}
