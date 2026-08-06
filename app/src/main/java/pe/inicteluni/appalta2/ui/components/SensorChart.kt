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
            HistoryRange.DAYS_7 -> "dd MMM HH:mm"
            HistoryRange.MONTH_1 -> "dd MMM HH:mm"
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
                valueFormatter = bottomFormatter

            )

        ),

        modelProducer = modelProducer,

        modifier = modifier,

        scrollState =
            rememberVicoScrollState(

                initialScroll = Scroll.Absolute.End

            )

    )

}