
package pe.inicteluni.appalta2.ui.components.agroclimatic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import pe.inicteluni.appalta2.data.models.ClimateCondition
import java.util.Locale

@Composable
fun ClimateConditionsSection(
    conditions: List<ClimateCondition>,
    modifier: Modifier = Modifier
) {
    var selectedPeriod by remember { mutableIntStateOf(7) }

    val periodConditions = conditions.filter {
        it.periodDays == selectedPeriod
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // Selector de periodo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    RoundedCornerShape(14.dp)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(7, 15, 30).forEach { period ->

                val selected = selectedPeriod == period

                Surface(
                    onClick = { selectedPeriod = period },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        Color.Transparent
                    }
                ) {
                    Text(
                        text = if (period == 7) "Últimos 7 días"
                        else "$period días",
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 9.dp
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }

        // Tarjetas de humedad y temperatura
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            periodConditions.forEach { condition ->

                val isHumidity = condition.variable.contains(
                    "humedad",
                    ignoreCase = true
                )

                ClimateMetricCard(
                    condition = condition,
                    isHumidity = isHumidity,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Interpretaciones debajo de las tarjetas
        if (periodConditions.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = 0.35f
                        ),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                periodConditions.forEach { condition ->

                    val interpretation = condition.interpretation
                        ?.takeIf { it.isNotBlank() }
                        ?: "No se generó una interpretación para esta variable. Las estadísticas corresponden a las mediciones originales de la estación."

                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "${condition.variable}:",
                            style = MaterialTheme.typography.labelMedium
                        )

                        Text(
                            text = interpretation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            Text(
                text = "No hay mediciones disponibles para este periodo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ClimateMetricCard(
    condition: ClimateCondition,
    isHumidity: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isHumidity) {
        Color(0xFFF1F7F1)
    } else {
        Color(0xFFFFF5E8)
    }

    val accentColor = if (isHumidity) {
        Color(0xFF2563EB)
    } else {
        Color(0xFFEA8A00)
    }

    val icon = if (isHumidity) "💧" else "🌡️"

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        border = androidx.compose.foundation.BorderStroke(
            0.7.dp,
            accentColor.copy(alpha = 0.12f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = condition.variable,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelMedium
                )

                Text(text = icon)
            }

            Text(
                text = String.format(
                    Locale.getDefault(),
                    "%.2f %s",
                    condition.mean,
                    condition.unit
                ),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Indicador visual decorativo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        accentColor.copy(alpha = 0.15f),
                        RoundedCornerShape(4.dp)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height(4.dp)
                        .background(
                            accentColor,
                            RoundedCornerShape(4.dp)
                        )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MÍNIMO",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = String.format(
                            Locale.getDefault(),
                            "%.1f %s",
                            condition.minimum,
                            condition.unit
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MÁXIMO",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = String.format(
                            Locale.getDefault(),
                            "%.1f %s",
                            condition.maximum,
                            condition.unit
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
