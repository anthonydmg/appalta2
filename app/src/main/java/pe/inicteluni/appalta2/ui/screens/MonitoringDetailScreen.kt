package pe.inicteluni.appalta2.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.models.MonitoringLeafLocal
import pe.inicteluni.appalta2.data.models.MonitoringTreeLocal
import pe.inicteluni.appalta2.ui.viewmodels.UserViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun MonitoringDetailScreen(
    cropFieldId: Long,
    dateKey: String,
    parcelName: String,
    userViewModel: UserViewModel,
    onBackClick: () -> Unit,
    onLeafClick: (Long, String) -> Unit
) {
    val context = LocalContext.current
    val dbManager = remember { DatabaseManager(context) }

    val user by userViewModel.user.collectAsState()
    val userId = user?.id ?: -1L

    var trees by remember {
        mutableStateOf<List<MonitoringTreeLocal>>(emptyList())
    }

    var loading by remember {
        mutableStateOf(true)
    }

    var expandedTrees by remember {
        mutableStateOf<Set<Long>>(emptySet())
    }

    LaunchedEffect(userId, cropFieldId, dateKey) {

        if (userId > 0) {
            loading = true

            val result = withContext(Dispatchers.IO) {
                dbManager.getMonitoringDetail(
                    userId = userId,
                    cropFieldId = cropFieldId,
                    dateKey = dateKey
                )
            }

            trees = result
            loading = false
        }
    }

    val totalLeaves = trees.sumOf { it.leaves.size }

    val totalConditions = trees.sumOf { tree ->
        tree.leaves
            .filter { leaf ->
                leaf.conditions.any {
                    it != "Saludable" && it != "Sin resultado"
                }
            }
            .size
    }

    val totalTrees = trees.size

    val dateText = remember(dateKey) {
        try {
            val date = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            ).parse(dateKey)

            date?.let {
                SimpleDateFormat(
                    "d 'de' MMMM 'de' yyyy",
                    Locale("es", "PE")
                ).format(it)
            } ?: dateKey

        } catch (e: Exception) {
            dateKey
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFAFC))
    ) {

        // ENCABEZADO
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = onBackClick) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver"
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    parcelName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )

                Text(
                    "Monitoreo",
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = Color(0xFF07983D),
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(Modifier.width(5.dp))

                    Text(
                        dateText,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.width(40.dp))
        }

        if (loading) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color(0xFF16A34A)
                )
            }

        } else if (trees.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No se encontraron árboles evaluados.",
                    color = Color.Gray
                )
            }

        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 20.dp)
            ) {

                // RESUMEN
                MonitoringSummaryCards(
                    trees = totalTrees,
                    leaves = totalLeaves,
                    conditions = totalConditions
                )

                Spacer(Modifier.height(20.dp))

                // ÁRBOLES EVALUADOS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        "Árboles evaluados",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    TextButton(
                        onClick = {
                            expandedTrees =
                                if (expandedTrees.size == trees.size) {
                                    emptySet()
                                } else {
                                    trees.map { it.treeId }.toSet()
                                }
                        }
                    ) {

                        Text(
                            if (expandedTrees.size == trees.size)
                                "Contraer todos"
                            else
                                "Expandir todos",
                            color = Color(0xFF087D35),
                            fontWeight = FontWeight.Bold
                        )

                        Icon(
                            if (expandedTrees.size == trees.size)
                                Icons.Default.ExpandLess
                            else
                                Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = Color(0xFF087D35)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                trees.forEach { tree ->

                    MonitoringTreeCard(
                        tree = tree,
                        expanded = tree.treeId in expandedTrees,
                        onToggle = {

                            expandedTrees =
                                if (tree.treeId in expandedTrees) {
                                    expandedTrees - tree.treeId
                                } else {
                                    expandedTrees + tree.treeId
                                }
                        },
                        onLeafClick = { leaf ->
                            onLeafClick(
                                leaf.diagnosisId,
                                leaf.imagePath
                            )
                        }
                    )

                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun MonitoringTreeCard(
    tree: MonitoringTreeLocal,
    expanded: Boolean,
    onToggle: () -> Unit,
    onLeafClick: (MonitoringLeafLocal) -> Unit
) {

    val healthyLeaves = tree.leaves.all {
        it.conditions.contains("Saludable")
    }

    val noResults = tree.leaves.all {
        it.conditions.contains("Sin resultado")
    }


    val summaryText = buildString {

        append("${tree.leaves.size} hojas")

        if (healthyLeaves) {
            append(" · Sin daños")
        } else {

            tree.conditionSummaries.forEach { condition ->

                val side = if (condition.sideLeaf.equals("enves", true))
                    "Envés"
                else
                    "Haz"

                append(" · ${condition.leavesCount} ${condition.name} · $side")
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(
            1.dp,
            if (expanded) Color(0xFF16A34A)
            else Color(0xFFE5E5E5)
        )
    ) {

        Column {

            // CABECERA DEL ÁRBOL
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (expanded) Color(0xFFEDF7EC)
                        else Color.White
                    )
                    .clickable(onClick = onToggle)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                if (tree.referenceImagePath != null) {

                    AsyncImage(
                        model = tree.referenceImagePath,
                        contentDescription = "Fotografía del árbol",
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )

                } else {

                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .background(
                                Color(0xFFE7F4E7),
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Park,
                            contentDescription = null,
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        tree.treeCode,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Text(
                        summaryText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Color.DarkGray
                    )
                }

                Icon(
                    if (expanded)
                        Icons.Default.ExpandLess
                    else
                        Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }

            // CONTENIDO DESPLEGABLE
            AnimatedVisibility(visible = expanded) {

                Column(
                    modifier = Modifier.padding(
                        horizontal = 10.dp,
                        vertical = 8.dp
                    )
                ) {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color(0xFFDDF3DF),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(10.dp)
                    ) {

                        Text(
                            "Hojas (${tree.leaves.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    tree.leaves.forEach { leaf ->

                        MonitoringLeafRow(
                            leaf = leaf,
                            onClick = {
                                onLeafClick(leaf)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonitoringSummaryCards(
    trees: Int,
    leaves: Int,
    conditions: Int
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        MonitoringSummaryItem(
            icon = Icons.Default.Park,
            value = trees,
            label = "Árboles",
            modifier = Modifier.weight(1f),
            color = Color(0xFF16A34A)
        )

        MonitoringSummaryItem(
            icon = Icons.Default.Eco,
            value = leaves,
            label = "Hojas",
            modifier = Modifier.weight(1f),
            color = Color(0xFF16A34A)
        )

        MonitoringSummaryItem(
            icon = Icons.Default.WarningAmber,
            value = conditions,
            label = "Con condiciones",
            modifier = Modifier.weight(1f),
            color = Color(0xFFE87518)
        )
    }
}

@Composable
private fun MonitoringSummaryItem(
    icon: ImageVector,
    value: Int,
    label: String,
    modifier: Modifier,
    color: Color
) {

    Column(
        modifier = modifier
            .background(
                Color(0xFFEDF7EC),
                RoundedCornerShape(16.dp)
            )
            .padding(vertical = 12.dp, horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(28.dp)
        )

        Text(
            value.toString(),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            label,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
fun MonitoringLeafRow(
    leaf: MonitoringLeafLocal,
    onClick: () -> Unit
) {

    val healthy = leaf.conditions.all {
        it == "Saludable"
    }

    val side = if (leaf.sideLeaf.equals("enves", true))
        "Envés"
    else
        "Haz"

    val dateText = remember(leaf.capturedAt) {
        SimpleDateFormat(
            "d MMM yyyy",
            Locale("es", "PE")
        ).format(Date(leaf.capturedAt))
    }

    Column {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 8.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            AsyncImage(
                model = leaf.imagePath,
                contentDescription = "Fotografía de hoja",
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    "Hoja ${leaf.diagnosisId}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = Color(0xFF087D35),
                        modifier = Modifier.size(14.dp)
                    )

                    Spacer(Modifier.width(4.dp))

                    Text(
                        "$dateText · $side",
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )
                }

                Spacer(Modifier.height(4.dp))

                leaf.conditions.forEach { condition ->

                    Box(
                        modifier = Modifier
                            .padding(bottom = 3.dp)
                            .background(
                                if (condition == "Saludable")
                                    Color(0xFFE3F5E5)
                                else if (condition == "Sin resultado")
                                    Color(0xFFF0F0F0)
                                else
                                    Color(0xFFFFEBD9),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(
                                horizontal = 8.dp,
                                vertical = 4.dp
                            )
                    ) {

                        Text(
                            condition,
                            color = when (condition) {
                                "Saludable" -> Color(0xFF087D35)
                                "Sin resultado" -> Color.Gray
                                else -> Color(0xFFC34F0A)
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "Ver diagnóstico",
                tint = Color.Black
            )
        }

        HorizontalDivider(
            color = Color(0xFFE8E8E8),
            thickness = 0.7.dp
        )
    }
}
