package pe.inicteluni.appalta2.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.inicteluni.appalta2.data.StationRepository
import pe.inicteluni.appalta2.network.SensorMeasurementHistoryResponse
import pe.inicteluni.appalta2.network.StationResponse

enum class HistoryRange {
    HOURS_24,
    DAYS_7,
    MONTH_1,
    MONTH_2,
}

class StationViewModel(
    private val repository: StationRepository
) : ViewModel() {

    private val _stations = MutableStateFlow<List<StationResponse>>(emptyList())
    val stations = _stations.asStateFlow()

    private val _selectedStation = MutableStateFlow<StationResponse?>(null)
    val selectedStation = _selectedStation.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing = _refreshing.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _historyRange =
        MutableStateFlow(HistoryRange.HOURS_24)

    val historyRange =
        _historyRange.asStateFlow()

    private val _sensorHistory =
        MutableStateFlow<SensorMeasurementHistoryResponse?>(null)

    val sensorHistory =
        _sensorHistory.asStateFlow()

    private val _historyLoading =
        MutableStateFlow(false)

    val historyLoading =
        _historyLoading.asStateFlow()

    private val _historyError =
        MutableStateFlow<String?>(null)

    val historyError =
        _historyError.asStateFlow()

    init {
        loadStations()
    }

    fun loadStations() {

        viewModelScope.launch {

            _loading.value = true

            repository.getStations()
                .onSuccess {

                    _stations.value = it
                    _error.value = null

                }
                .onFailure {

                    _error.value = it.message

                }

            _loading.value = false
        }
    }

    fun selectStation(station: StationResponse){
        _selectedStation.value = station

        refreshSelectedStation()
    }

    fun refreshSelectedStation() {

        val station = _selectedStation.value ?: return

        viewModelScope.launch {

            _refreshing.value = true

            repository
                .getLatestMeasurementsStation(station.station_code)
                .onSuccess { latest ->

                    _selectedStation.value = latest

                    //También actualizamos la lista
                    _stations.value =
                        _stations.value.map {

                            if (it.station_code == latest.station_code)
                                latest
                            else
                                it

                        }

                    _error.value = null

                }
                .onFailure {

                    _error.value = it.message

                }

            _refreshing.value = false

        }

    }

    fun loadSensorHistory(
        sensorCode: String,
        startTime: Long? = null,
        endTime: Long? = null,
        limit: Int? = 100
    ) {

        val station = _selectedStation.value ?: return

        viewModelScope.launch {

            _historyLoading.value = true

            repository
                .getSensorHistory(
                    station.station_code,
                    sensorCode,
                    startTime,
                    endTime,
                    limit
                )
                .onSuccess {

                    _sensorHistory.value = it

                    _historyError.value = null

                }
                .onFailure {

                    _historyError.value = it.message

                }

            _historyLoading.value = false

        }

    }

    fun changeHistoryRange(
        sensorCode: String,
        range: HistoryRange
    ) {

        _historyRange.value = range

        val endTime = System.currentTimeMillis() / 1000

        val startTime = when (range) {

            HistoryRange.HOURS_24 ->
                endTime - 24 * 60 * 60

            HistoryRange.DAYS_7 ->
                endTime - 7 * 24 * 60 * 60

            HistoryRange.MONTH_1 ->
                endTime - 30 * 24 * 60 * 60

            HistoryRange.MONTH_2 ->
                endTime - 60 * 24 * 60 * 60
        }

        loadSensorHistory(
            sensorCode = sensorCode,
            startTime = startTime,
            endTime = endTime,
            limit = null
        )
    }
}