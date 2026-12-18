package pe.inicteluni.appalta2.ui.screens
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.db.RecentMonitoringLocal
import pe.inicteluni.appalta2.ui.viewmodels.UserViewModel

@Composable
fun AllMonitoringScreen(
    userViewModel: UserViewModel,
    onBackClick: () -> Unit,
    onItemClick: (RecentMonitoringLocal) -> Unit
) {
    val context = LocalContext.current
    val dbManager = remember { DatabaseManager(context) }

    val user by userViewModel.user.collectAsState()
    val userId = user?.id ?: -1

    var monitorings by remember {
        mutableStateOf<List<RecentMonitoringLocal>>(emptyList())
    }

    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(userId) {
        if (userId > 0) {
            loading = true

            monitorings = withContext(Dispatchers.IO) {
                dbManager.getRecentMonitoringByUser(
                    userId = userId,
                    limit = Int.MAX_VALUE
                )
            }

            loading = false
        }
    }

    val groupedMonitorings = monitorings
        .groupBy { it.dateKey }
        .toSortedMap(compareByDescending { it })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFAFC))
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver"
                )
            }

            Text(
                "Todos los monitoreos",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        when {
            loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF16A34A)
                    )
                }
            }

            monitorings.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Todavía no tienes monitoreos registrados.",
                        color = Color.Gray
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    groupedMonitorings.forEach { (dateKey, items) ->

                        item(key = "date_$dateKey") {
                            Text(
                                text = formatMonitoringDate(dateKey),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF07983D),
                                modifier = Modifier.padding(
                                    top = 4.dp,
                                    bottom = 2.dp
                                )
                            )
                        }

                        items(
                            items = items,
                            key = { "${it.cropFieldId}_${it.dateKey}" }
                        ) { monitoring ->

                            MonitoringCard(
                                item = monitoring,
                                onClick = {
                                    onItemClick(monitoring)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatMonitoringDate(dateKey: String): String {
    return try {
        val date = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).parse(dateKey)

        date?.let {
            SimpleDateFormat(
                "EEEE, d 'de' MMMM 'de' yyyy",
                Locale("es", "PE")
            ).format(it).replaceFirstChar { c -> c.uppercase() }
        } ?: dateKey

    } catch (e: Exception) {
        dateKey
    }
}

@Composable
fun MonitoringCard(
    item: RecentMonitoringLocal,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(
            1.dp,
            Color(0xFFE8E8E8)
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        item.parcelName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val dateText = remember(item.capturedAt) {
                        SimpleDateFormat(
                            "d 'de' MMMM 'de' yyyy",
                            Locale("es", "PE")
                        ).format(Date(item.capturedAt))
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CalendarToday,
                            null,
                            tint = Color(0xFF07983D),
                            modifier = Modifier.size(17.dp)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text(dateText, fontSize = 13.sp)
                    }
                }

                Icon(
                    Icons.Default.ChevronRight,
                    null,
                    tint = Color.Black
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MonitoringMetric(
                    icon = Icons.Default.Park,
                    value = item.treesCount,
                    label = "Árboles",
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF16B94B)
                )

                MonitoringMetric(
                    icon = Icons.Default.Eco,
                    value = item.leavesCount,
                    label = "Hojas",
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF16B94B)
                )

                MonitoringMetric(
                    icon = Icons.Default.WarningAmber,
                    value = item.conditionsCount,
                    label = "Con condiciones",
                    modifier = Modifier.weight(1f),
                    color = Color(0xFFE66B19)
                )
            }
        }
    }
}