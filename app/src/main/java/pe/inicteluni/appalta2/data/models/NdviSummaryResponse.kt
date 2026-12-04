package pe.inicteluni.appalta2.data.models


data class NdviSummaryResponse(
    val storage_id: String,
    val total_trees: Int,
    val valid_ndvi_count: Int,
    val excluded_trees: Int,
    val ndvi_statistics: NdviStatistics,
    val distribution: NdviDistribution
)

data class NdviStatistics(
    val mean: Double?,
    val min: Double?,
    val max: Double?
)

data class NdviDistribution(
    val optimal: NdviCategory,
    val moderate: NdviCategory,
    val low: NdviCategory
)

data class NdviCategory(
    val count: Int,
    val percentage: Double
)