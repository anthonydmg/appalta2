package pe.inicteluni.appalta2.data.models


import com.google.gson.annotations.SerializedName

data class CropFieldOverview(
    val id: Long,
    @SerializedName("field_code")
    val fieldCode: String,
    val name: String,
    val department: String?,
    val province: String?,
    val district: String?,
    @SerializedName("latest_field_mapping")
    val latestFieldMapping: LatestFieldMapping?
)

data class LatestFieldMapping(
    val id: Long,
    @SerializedName("field_mapping_id")
    val fieldMappingId: String,
    @SerializedName("field_mapping_name")
    val fieldMappingName: String,
    @SerializedName("flight_date")
    val flightDate: String,
    val status: String
)