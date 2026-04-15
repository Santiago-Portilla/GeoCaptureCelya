package com.portosdev.geocapturecelya.data.repository

import android.annotation.SuppressLint
import com.portosdev.geocapturecelya.core.session.AppSessionManager
import com.portosdev.geocapturecelya.data.local.dao.EvidenceDao
import com.portosdev.geocapturecelya.data.local.entity.EvidenceEntity
import com.portosdev.geocapturecelya.data.remote.api.GeoCaptureApi
import com.portosdev.geocapturecelya.data.remote.dto.CreateEvidenceRequestDto
import com.portosdev.geocapturecelya.domain.model.Evidence
import com.portosdev.geocapturecelya.domain.repository.EvidenceRepository
import java.io.File
import java.io.IOException
import java.time.Instant
import javax.inject.Inject
import javax.inject.Named
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.HttpException

class EvidenceRepositoryImpl @Inject constructor(
    private val evidenceDao: EvidenceDao,
    private val geoCaptureApi: GeoCaptureApi,
    private val appSessionManager: AppSessionManager,
    @Named("io_dispatcher") private val ioDispatcher: CoroutineDispatcher,
) : EvidenceRepository {

    override fun observeEvidences(query: String): Flow<List<Evidence>> = flow {
        val userId = requireUserId()
        emitAll(
            evidenceDao.observeEvidences(userId, query.trim()).map { entities ->
                entities.map { it.toDomain() }
            },
        )
    }

    override fun observeEvidenceById(evidenceId: String): Flow<Evidence?> = flow {
        val userId = requireUserId()
        emitAll(evidenceDao.observeEvidenceById(userId, evidenceId).map { it?.toDomain() })
    }

    override fun observePendingSyncCount(): Flow<Int> = flow {
        val userId = requireUserId()
        emitAll(evidenceDao.observePendingSyncCount(userId))
    }

    override suspend fun saveEvidence(evidence: Evidence) {
        val userId = requireUserId()
        evidenceDao.insertEvidence(evidence.copy(userId = userId).toEntity())
    }

    override suspend fun syncPendingEvidences(): Result<Int> = withContext(ioDispatcher) {
        runCatching {
            val userId = requireUserId()
            val pending = evidenceDao.getPendingSyncEvidences(userId)
            if (pending.isEmpty()) return@runCatching 0

            var syncedCount = 0
            pending.forEach { entity ->
                syncSingleEvidence(entity)
                evidenceDao.updateSyncStatus(userId, entity.id, true)
                syncedCount++
            }
            syncedCount
        }.recoverCatching { throwable ->
            throw when (throwable) {
                is IOException -> IOException("No hay conexión con el servidor para sincronizar evidencias.")
                is HttpException -> IllegalStateException(
                    throwable.message() ?: "El servidor rechazó la sincronización de evidencias.",
                )
                else -> throwable
            }
        }
    }

    private suspend fun requireUserId(): String {
        return appSessionManager.getUserId()
            ?: throw IllegalStateException("No hay una sesión activa para asociar evidencias.")
    }

    private suspend fun syncSingleEvidence(entity: EvidenceEntity) {
        val imagePart = entity.photoFileToMultipartPart()
        val uploadResponse = geoCaptureApi.uploadEvidenceImage(imagePart)
        geoCaptureApi.createEvidence(
            entity.toCreateEvidenceRequest(uploadedImageUrl = uploadResponse.data.imageUrl),
        )
    }
}

private fun Evidence.toEntity(): EvidenceEntity {
    return EvidenceEntity(
        id = id,
        userId = userId,
        title = title,
        description = description,
        photoUri = photoUri,
        latitude = latitude,
        longitude = longitude,
        timestamp = timestamp,
        isSynced = isSynced,
        distanceToBaseMeters = distanceToBaseMeters,
    )
}

private fun EvidenceEntity.toDomain(): Evidence {
    return Evidence(
        id = id,
        userId = userId,
        title = title,
        description = description,
        photoUri = photoUri,
        latitude = latitude,
        longitude = longitude,
        timestamp = timestamp,
        isSynced = isSynced,
        distanceToBaseMeters = distanceToBaseMeters,
    )
}

private fun EvidenceEntity.photoFileToMultipartPart(): MultipartBody.Part {
    val file = File(photoUri)
    require(file.exists()) {
        "No se encontró el archivo de imagen local para la evidencia $id."
    }

    val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
    return MultipartBody.Part.createFormData(
        name = "image",
        filename = file.name,
        body = requestBody,
    )
}

@SuppressLint("NewApi")
private fun EvidenceEntity.toCreateEvidenceRequest(
    uploadedImageUrl: String,
): CreateEvidenceRequestDto {
    return CreateEvidenceRequestDto(
        title = title,
        description = description,
        imageUrl = uploadedImageUrl,
        latitude = latitude,
        longitude = longitude,
        distanceToBaseMeters = distanceToBaseMeters,
        capturedAt = Instant.ofEpochMilli(timestamp).toString(),
    )
}
