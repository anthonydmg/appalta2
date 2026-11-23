
package pe.inicteluni.appalta2.data.mappers

import pe.inicteluni.appalta2.data.db.LeafConditionUI
import pe.inicteluni.appalta2.data.models.VisionDiagnosisRequest
import pe.inicteluni.appalta2.data.models.DetectedPestRequest
import pe.inicteluni.appalta2.data.models.DetectedDamageRequest

fun buildAgroclimaticRequest(
    diagnosisId: Long,
    symptoms: List<LeafConditionUI>
): VisionDiagnosisRequest {

    val detectedPests = symptoms
        .filter { symptom ->
            symptom.clase.idModelClass != 0 &&
                    !symptom.clase.pest_taxonomy.isNullOrBlank() && symptom.clase.pest_taxonomy == "Fiorinia fioriniae"
        }
        .map { symptom ->
            DetectedPestRequest(
                scientific_name = symptom.clase.pest_taxonomy!!,
                common_name = symptom.clase.name,
                confidence = symptom.probabilidad.toDouble(),
                affected_leaf_side = "underside"
            )
        }

    val detectedDamages = symptoms
        .filter { symptom ->
            symptom.clase.idModelClass != 0 &&
                    symptom.clase.pest_taxonomy.isNullOrBlank()
        }
        .map { symptom ->
            DetectedDamageRequest(
                damage_name = symptom.clase.name,
                description = symptom.clase.description,
                confidence = symptom.probabilidad.toDouble()
            )
        }

    return VisionDiagnosisRequest(
        diagnosis_id = diagnosisId,
        station_code = "EST002-PALTAS",
        detected_pests = detectedPests,
        detected_damages = detectedDamages
    )
}
