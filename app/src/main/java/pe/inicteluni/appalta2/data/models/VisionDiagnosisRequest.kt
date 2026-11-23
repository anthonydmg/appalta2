package pe.inicteluni.appalta2.data.models

data class VisionDiagnosisRequest(
    val diagnosis_id: Long? = null,
    val station_code: String,
    val detected_pests: List<DetectedPestRequest> = emptyList(),
    val detected_damages: List<DetectedDamageRequest> = emptyList()
)

data class DetectedPestRequest(
    val scientific_name: String,
    val common_name: String? = null,
    val confidence: Double? = null,
    val affected_leaf_side: String? = null
)

data class DetectedDamageRequest(
    val damage_name: String,
    val description: String? = null,
    val confidence: Double? = null
)