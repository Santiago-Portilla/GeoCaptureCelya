package com.portosdev.geocapturecelya.data.remote.dto

import com.google.gson.annotations.SerializedName

data class UploadImageResponseDto(
    @SerializedName("ok") val ok: Boolean,
    @SerializedName("data") val data: UploadImagePayloadDto,
)

data class UploadImagePayloadDto(
    @SerializedName("imageUrl") val imageUrl: String,
    @SerializedName("filename") val filename: String,
)

data class CreateEvidenceRequestDto(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("imageUrl") val imageUrl: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("distanceToBaseMeters") val distanceToBaseMeters: Int,
    @SerializedName("capturedAt") val capturedAt: String,
)

data class CreateEvidenceResponseDto(
    @SerializedName("ok") val ok: Boolean,
    @SerializedName("data") val data: RemoteEvidenceDto,
)

data class RemoteEvidenceDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("imageUrl") val imageUrl: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("distanceToBaseMeters") val distanceToBaseMeters: Int,
    @SerializedName("capturedAt") val capturedAt: String,
    @SerializedName("isSynced") val isSynced: Boolean,
)
