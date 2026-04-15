package com.portosdev.geocapturecelya.di

import android.content.Context
import androidx.room.Room
import com.portosdev.geocapturecelya.data.local.AppDatabase
import com.portosdev.geocapturecelya.data.local.dao.EvidenceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Named
import javax.inject.Singleton

/**
 * Dependencias base de infraestructura.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    @Named("io_dispatcher")
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "geocapture_db",
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideEvidenceDao(
        appDatabase: AppDatabase,
    ): EvidenceDao = appDatabase.evidenceDao()
}
