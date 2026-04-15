package com.portosdev.geocapturecelya.domain.use_cases.location

data class LocationUseCases(
    val getCurrentLocationUseCase: GetCurrentLocationUseCase,
    val saveBaseLocationUseCase: SaveBaseLocationUseCase,
    val getBaseLocationUseCase: GetBaseLocationUseCase,
    val validateLocationRadiusUseCase: ValidateLocationRadiusUseCase,
)
