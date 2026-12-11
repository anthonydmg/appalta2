package pe.inicteluni.appalta2.data.models


import com.google.gson.annotations.SerializedName




data class LocalDiagnosisSync(
    val diagnosisId: Long,
    val diagnosisUuid: String,
    val imageUuid: String,
    val createdDate: Long,
    val capturedAt: Long,
    val optimizedImagePath: String,
    val latitude: Double?,
    val longitude: Double?,
    val serverDiagnosisId: Long?,
    val serverImageId: Long?,
    val imageSyncStatus: String,
    val diagnosisSyncStatus: String,
    val sideLeaf: String,
    val detectedLeafConditions: List<DetectedLeafConditionSyncItem>
)

data class DiagnosisSyncRequest(
    val diagnoses: List<DiagnosisSyncItem>
)

data class DiagnosisSyncItem(
    val diagnosis_client_uuid: String,
    val image_client_uuid: String,
    val created_date: String,
    val captured_at: String,
    val side_leaf: String,
    val latitude: Double?,
    val longitude: Double?,
    val detectedLeafConditions: List<DetectedLeafConditionSyncItem>
)

data class DetectedLeafConditionSyncItem(
    val id_class_model: Int,
    val probability: Double
)

data class DiagnosisSyncResponse(
    val total_received: Int,
    val total_registered: Int,
    val total_failed: Int,
    val results: List<DiagnosisSyncResult>
)

data class DiagnosisSyncResult(
    val diagnosis_client_uuid: String,
    val image_client_uuid: String,
    val status: String,
    val id_diagnosis: Long?,
    val id_image: Long?,
    val message: String?
)

data class OptimizedImageBatchResponse(
    val total_received: Int,
    val total_uploaded: Int,
    val total_failed: Int,
    val results: List<OptimizedImageResult>
)

data class OptimizedImageResult(
    val image_client_uuid: String,
    val status: String,
    val diagnosis_status: String?,
    val id_image: Long?,
    val id_diagnosis: Long?,
    val storage_path: String?,
    val message: String?
)