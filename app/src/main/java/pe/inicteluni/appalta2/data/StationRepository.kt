package pe.inicteluni.appalta2.data

import pe.inicteluni.appalta2.network.ApiService
import pe.inicteluni.appalta2.network.StationResponse

class StationRepository(
    private val api: ApiService
){
    suspend fun getStations(): List<StationResponse> {
        val response = api.getStations()
        if (!response.isSuccessful)
            throw Exception("Error obteniendo estaciones")

        return response.body() ?: emptyList()
    }
}
