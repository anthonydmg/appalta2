package pe.inicteluni.appalta2.data

import pe.inicteluni.appalta2.network.ApiService
import pe.inicteluni.appalta2.network.SensorMeasurementHistoryResponse
import pe.inicteluni.appalta2.network.StationResponse

class StationRepository(
    private val api: ApiService
){
    suspend fun getStations(): Result<List<StationResponse>> {

        return try {

            val response = api.getStations()

            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }

        } catch (e: Exception) {

            Result.failure(e)

        }
    }

    suspend fun getLatestMeasurementsStation(
        stationCode: String
    ): Result<StationResponse> {

        return try {

            val response = api.getLatestStation(stationCode)

            if (response.isSuccessful) {

                Result.success(response.body()!!)

            } else {

                Result.failure(Exception("Error ${response.code()}"))

            }

        } catch (e: Exception) {

            Result.failure(e)

        }
    }

    suspend fun getSensorHistory(
        stationCode: String,
        sensorCode: String,
        startTime: Long? = null,
        endTime: Long? = null,
        limit: Int? = 100
    ): Result<SensorMeasurementHistoryResponse> {

        return try {

            val response = api.getSensorHistory(stationCode, sensorCode, startTime, endTime, limit)

            if (response.isSuccessful) {

                Result.success(response.body()!!)

            } else {

                Result.failure(Exception("Error ${response.code()}"))

            }

        } catch (e: Exception) {

            Result.failure(e)

        }
    }
}
