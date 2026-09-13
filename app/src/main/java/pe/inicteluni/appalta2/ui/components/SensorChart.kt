package pe.inicteluni.appalta2.ui.components

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import pe.inicteluni.appalta2.network.SensorMeasurementHistoryItem
import androidx.compose.ui.Modifier
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.Scroll
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.lineModel
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.common.Fill

import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.ColumnCartesianLayerModel
import com.patrykandpatrick.vico.compose.cartesian.data.columnModel
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.patrykandpatrick.vico.compose.cartesian.Zoom
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import pe.inicteluni.appalta2.ui.viewmodels.HistoryRange

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChartPoint(

    val x: Float,

    val y: Float,

    val timestamp: Long

)


fun Long.toChartHour(): String {

    return SimpleDateFormat(

        "HH:mm",

        Locale.getDefault()

    ).format(

        Date(this * 1000)

    )

}


@Composable
fun SensorChart(
    measurements: List<SensorMeasurementHistoryItem>,
    themeColor: Color,
    unit: String,
    modifier: Modifier = Modifier,
    range: HistoryRange
) {
    val axisLabel = rememberTextComponent(
        style = TextStyle(
            color = Color.Black,
            fontSize = 12.sp
        )
    )
    val modelProducer = remember {
        CartesianChartModelProducer()
    }

    LaunchedEffect(measurements) {

        if (measurements.isNotEmpty()) {
            val minTime = measurements.minOf { it.timestamp }
            val maxTime = measurements.maxOf { it.timestamp }
            val diffSeconds = maxTime - minTime
            val diffHours = diffSeconds / 3600.0

            android.util.Log.d("SensorChartDebug", "Total de mediciones: ${measurements.size}")
            android.util.Log.d("SensorChartDebug", "Primer timestamp: $minTime | Último timestamp: $maxTime")
            android.util.Log.d("SensorChartDebug", "Rango de tiempo cubierto: ~${String.format("%.2f", diffHours)} horas")
        } else {
            android.util.Log.d("SensorChartDebug", "La lista de mediciones está vacía.")
        }

        modelProducer.runTransaction {

            lineModel {

                series(
                    x = measurements.map { it.timestamp.toDouble() },
                    y = measurements.map { it.value }
                )

            }

        }

    }

    val startAxisFormatter =
        remember(unit) {

            CartesianValueFormatter.decimal(
                decimalCount = 1,
                suffix = " $unit"
            )

        }

    val bottomFormatter = remember(range) {

        val pattern = when (range) {
            HistoryRange.HOURS_24 -> "HH:mm"
            HistoryRange.DAYS_7 -> "dd/MM HH:mm"     // Hora cerrada, ej: "mié 3, 14h"
            HistoryRange.MONTH_1 -> "dd/MM HH'h'"
            HistoryRange.MONTH_2 -> "dd/MM HH'h'"
        }

        val sdf = SimpleDateFormat(
            pattern,
            Locale.forLanguageTag("es-PE")
        )

        CartesianValueFormatter { _, value, _ ->
            Log.d("AXIS", "Pattern = $pattern")
            sdf.format(Date(value.toLong() * 1000))
        }
    }

    val xSpacing = remember(range) {
        when (range) {
            HistoryRange.HOURS_24 -> 4 * 3600 // 4 horas en segundos
            HistoryRange.DAYS_7 -> 24 * 3600  // 24 horas (1 día)
            HistoryRange.MONTH_1 -> 5 * 24 * 3600 // 5 días
            HistoryRange.MONTH_2 -> 10 * 24 * 3600 // 10 días
        }
    }


    CartesianChartHost(

        chart = rememberCartesianChart(

            rememberLineCartesianLayer(),

            startAxis =
                VerticalAxis.rememberStart(
                    label = axisLabel,
                    valueFormatter = startAxisFormatter

                ),

            bottomAxis = HorizontalAxis.rememberBottom(
                label = axisLabel,
                valueFormatter = bottomFormatter,
                // Inclinamos el texto 45 o 90 grados para que no choque
                labelRotationDegrees = 45f,
                // Usamos itemPlacer para forzar la separación temporal
                itemPlacer = remember(xSpacing) {
                    HorizontalAxis.ItemPlacer.aligned(
                        //spacing = { xSpacing }, // <--- AQUÍ ESTÁ LA MAGIA,
                        addExtremeLabelPadding = true
                    )
                }

            )

        ),

        modelProducer = modelProducer,

        modifier = modifier,
        zoomState = rememberVicoZoomState(
            initialZoom = Zoom.Content
        )
//        scrollState =
//            rememberVicoScrollState(
//
//                initialScroll = Scroll.Absolute.End
//
//            )

    )

}