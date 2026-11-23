package pe.inicteluni.appalta2.data.models
import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName

data class AgroclimaticReport(

    @SerializedName("event")
    val event: String,

    @SerializedName("analysis")
    val analysis: AgroclimaticAnalysis,

    @SerializedName("metrics")
    val metrics: AgroclimaticMetrics? = null,

    @SerializedName("model")
    val model: String? = null,

    @SerializedName("done")
    val done: Boolean = false,

    @SerializedName("done_reason")
    val doneReason: String? = null
)

data class AgroclimaticAnalysis(

    @SerializedName("climate_conditions")
    val climateConditions: List<ClimateCondition> = emptyList(),

    @SerializedName("scientific_evidence")
    val scientificEvidence: String? = null,

    @SerializedName("seasonal_geographic_context")
    val seasonalGeographicContext: String? = null,

    @SerializedName("agroclimatic_assessment")
    val agroclimaticAssessment: AgroclimaticAssessment? = null,

    @SerializedName("recommendations")
    val recommendations: List<JsonElement> = emptyList(),

    @SerializedName("limitations")
    val limitations: List<JsonElement> = emptyList(),

    @SerializedName("overall_conclusion")
    val overallConclusion: String? = null
)

data class ClimateCondition(

    @SerializedName("period_days")
    val periodDays: Int,

    @SerializedName("variable")
    val variable: String,

    @SerializedName("mean")
    val mean: Double,

    @SerializedName("minimum")
    val minimum: Double,

    @SerializedName("maximum")
    val maximum: Double,

    @SerializedName("unit")
    val unit: String,

    @SerializedName("interpretation")
    val interpretation: String? = null
)

data class AgroclimaticAssessment(

    @SerializedName("assessment")
    val assessment: String,

    @SerializedName("evidence_strength")
    val evidenceStrength: String,

    @SerializedName("causal_relationship_established")
    val causalRelationshipEstablished: Boolean,

    @SerializedName("justification")
    val justification: String
)

data class AgroclimaticMetrics(

    @SerializedName("prompt_tokens")
    val promptTokens: Long,

    @SerializedName("generated_tokens")
    val generatedTokens: Long,

    @SerializedName("load_duration_ns")
    val loadDurationNs: Long,

    @SerializedName("prompt_eval_duration_ns")
    val promptEvalDurationNs: Long,

    @SerializedName("eval_duration_ns")
    val evalDurationNs: Long,

    @SerializedName("total_duration_ns")
    val totalDurationNs: Long,

    @SerializedName("prompt_tokens_per_second")
    val promptTokensPerSecond: Double,

    @SerializedName("generation_tokens_per_second")
    val generationTokensPerSecond: Double,

    @SerializedName("done_reason")
    val doneReason: String?
)
