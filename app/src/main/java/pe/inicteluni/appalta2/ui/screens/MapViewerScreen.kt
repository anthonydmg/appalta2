
package pe.inicteluni.appalta2.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.sources.TileSet
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.layers.PropertyFactory
import pe.inicteluni.appalta2.data.models.TileJsonResponse
import pe.inicteluni.appalta2.network.GeoMapConfig
import pe.inicteluni.appalta2.network.RetrofitClient
import java.net.URI
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.expressions.Expression
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import pe.inicteluni.appalta2.data.models.TreeNdviInfo
import org.maplibre.android.style.layers.LineLayer
private const val TAG = "MapViewer"

/**
 * Estilo base de imágenes satelitales de Esri.
 */

private val ARC_GIS_STYLE = """
{
  "version": 8,
  "sources": {
    "arcgis-satellite": {
      "type": "raster",
      "tiles": [
        "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
      ],
      "tileSize": 256,
      "minzoom": 0,
      "maxzoom": 17,
      "attribution": "Tiles © Esri"
    }
  },
  "layers": [
    {
      "id": "satellite-layer",
      "type": "raster",
      "source": "arcgis-satellite"
    }
  ]
}
""".trimIndent()


@Composable
fun MapViewerScreen(
    flightId: String,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    var tileJson by remember {
        mutableStateOf<TileJsonResponse?>(null)
    }

    var mapLibreMap by remember {
        mutableStateOf<MapLibreMap?>(null)
    }

    var baseStyleReady by remember {
        mutableStateOf(false)
    }

    var cogAdded by remember {
        mutableStateOf(false)
    }

    var selectedTree by remember {
        mutableStateOf<TreeNdviInfo?>(null)
    }

    var treesLayerReady by remember {
        mutableStateOf(false)
    }
    // Inicializar MapLibre.
    LaunchedEffect(Unit) {
        MapLibre.getInstance(context)
    }

    // Obtener el TileJSON desde FastAPI.
    LaunchedEffect(flightId) {
        tileJson = null
        cogAdded = false

        try {
            Log.d(TAG, "Solicitando TileJSON para vuelo: $flightId")

            val response = withContext(Dispatchers.IO) {
                RetrofitClient.mapsApi.getRgbTileJson(flightId)
            }

            if (!response.isSuccessful) {
                throw Exception("Error TileJSON: ${response.code()}")
            }

            tileJson = response.body()
                ?: throw Exception("TileJSON vacío")

            Log.d(TAG, "TileJSON recibido correctamente")
            Log.d(TAG, "Tiles: ${tileJson?.tiles}")
        } catch (e: Exception) {
            Log.e(TAG, "Error obteniendo TileJSON", e)
        }
    }


    DisposableEffect(mapLibreMap, treesLayerReady) {

        val map = mapLibreMap

        if (map == null || !treesLayerReady) {
            onDispose {}
        } else {

            val listener = org.maplibre.android.maps.MapLibreMap.OnMapClickListener { latLng ->

                // Convertir coordenadas geográficas a coordenadas de pantalla.
                val screenPoint = map.projection.toScreenLocation(latLng)

                // Consultar los polígonos visibles en el punto seleccionado.
                val features = map.queryRenderedFeatures(
                    screenPoint,
                    "trees-ndvi-layer"
                )

                if (features.isNotEmpty()) {

                    val feature = features.first()

                    try {
                        val treeId = feature
                            .getProperty("tree_id")
                            ?.asString ?: "Sin identificador"

                        val avgNdvi = feature
                            .getNumberProperty("avg_ndvi")
                            .toDouble()

                        val ndviState = feature
                            .getStringProperty("ndvi_state")

                        val treeInfo = TreeNdviInfo(
                            treeId = treeId,
                            avgNdvi = avgNdvi,
                            ndviState = ndviState
                        )

                        selectedTree = treeInfo

                        highlightSelectedTree(map, treeInfo.treeId)

                        Log.d(
                            TAG,
                            "Árbol seleccionado: $treeId, NDVI: $avgNdvi"
                        )

                    } catch (e: Exception) {
                        Log.e(TAG, "Error leyendo propiedades del árbol", e)
                        selectedTree = null
                    }

                    true

                } else {
                    selectedTree = null
                    highlightSelectedTree(map, null)
                    false
                }
            }

            map.addOnMapClickListener(listener)

            onDispose {
                map.removeOnMapClickListener(listener)
            }
        }
    }

    // Agregar el COG cuando estén disponibles el mapa,
    // el estilo base y el TileJSON.
//    LaunchedEffect(tileJson, baseStyleReady, mapLibreMap) {
//        val map = mapLibreMap ?: return@LaunchedEffect
//        val tiles = tileJson ?: return@LaunchedEffect
//
//        if (!baseStyleReady || cogAdded) {
//            return@LaunchedEffect
//        }
//
//        try {
//            // Posicionar el mapa donde se encuentra el mosaico.
//            moveCameraToMosaic(map, tiles)
//
//            // Agregar el mosaico RGB.
//            addCogRasterLayer(
//                map = map,
//                tileData = tiles,
//                titilerBaseUrl = GeoMapConfig.TITILER_BASE_URL
//            )
//
//            cogAdded = true
//
//            Log.d(TAG, "Mosaico RGB agregado correctamente")
//
//        } catch (e: Exception) {
//            Log.e(TAG, "Error agregando la capa COG", e)
//        }
//    }
//

    LaunchedEffect(tileJson, baseStyleReady, mapLibreMap) {

        val map = mapLibreMap ?: return@LaunchedEffect
        val tiles = tileJson ?: return@LaunchedEffect

        if (!baseStyleReady || cogAdded) {
            return@LaunchedEffect
        }

        try {
            // Ajustar el zoom a toda la extensión del mosaico.
            moveCameraToMosaic(map, tiles)

            // Incorporar el mosaico RGB.
            addCogRasterLayer(
                map = map,
                tileData = tiles,
                titilerBaseUrl = GeoMapConfig.TITILER_BASE_URL
            )

            addTreesNdviLayer(
                map = map,
                flightId = flightId
            )

            addTreesNdviLayer(
                map = map,
                flightId = flightId
            )

            treesLayerReady = true

            cogAdded = true

            Log.d(TAG, "Mosaico RGB agregado correctamente")

        } catch (e: Exception) {
            Log.e(TAG, "Error agregando la capa COG", e)
        }
    }

    val mapView = rememberMapViewWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {

        AndroidView(
            modifier = Modifier.fillMaxSize(),

            factory = {
                mapView.apply {

                    getMapAsync { map ->

                        // Guardar la instancia del mapa.
                        mapLibreMap = map

                        Log.d(TAG, "MapLibreMap inicializado")

                        // Cargar el estilo base de ArcGIS.
                        map.setStyle(
                            Style.Builder().fromJson(ARC_GIS_STYLE)
                        ) {

                            Log.d(TAG, "Estilo ArcGIS cargado")

                            baseStyleReady = true
                        }

                        map.uiSettings.isLogoEnabled = false
                        map.uiSettings.isAttributionEnabled = false
                    }
                }
            },

            update = {}
        )

        Text(
            text = "Imágenes satelitales © Esri",
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
            color = Color.White,
            fontSize = 11.sp
        )

        selectedTree?.let { tree ->

            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Árbol #${tree.treeId}",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = {
                                selectedTree = null
                            }
                        ) {
                            Text("Cerrar")
                        }
                    }

                    Text(
                        text = "NDVI promedio",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "%.3f".format(tree.avgNdvi),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Estado: ${tree.ndviState}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

/**
 * Agrega el raster RGB COG como una capa sobre ArcGIS.
 */
private fun addCogRasterLayer(
    map: MapLibreMap,
    tileData: TileJsonResponse,
    titilerBaseUrl: String
) {
    Log.d(TAG, "Iniciando incorporación del COG")

    val style = map.style

    if (style == null) {
        throw IllegalStateException("El estilo del mapa no está disponible")
    }

    if (tileData.tiles.isEmpty()) {
        throw IllegalStateException("El TileJSON no contiene URLs de tiles")
    }

    // Reemplazar localhost por la IP accesible desde el celular.
    // No reconstruir las URLs con java.net.URI porque puede
    // modificar los caracteres {z}, {x}, {y}.
    val publicBase = titilerBaseUrl.trimEnd('/')

    val publicTileUrls = tileData.tiles.map { tileUrl ->
        tileUrl
            .replace("http://localhost:8001", publicBase)
            .replace("http://127.0.0.1:8001", publicBase)
    }

    Log.d(TAG, "URL original: ${tileData.tiles}")
    Log.d(TAG, "URL Android: $publicTileUrls")

    // Construir TileSet usando la versión recibida del TileJSON.
    val tileSet = TileSet(
        tileData.tileJson ?: "3.0.0",
        *publicTileUrls.toTypedArray()
    )


    /*tileData.minZoom?.let {
        tileSet.setMinZoom(it.toFloat())
    }*/

    tileSet.setMinZoom(0f)

    tileData.maxZoom?.let {
        tileSet.setMaxZoom(it.toFloat())
    }

    // Crear fuente raster.
    val rasterSource = RasterSource(
        "cog-rgb-source",
        tileSet,
        512
    )

    if (style.getSource("cog-rgb-source") == null) {
        style.addSource(rasterSource)
        Log.d(TAG, "Fuente COG agregada")
    }

    // Crear capa raster encima de la imagen satelital.
    if (style.getLayer("cog-rgb-layer") == null) {

        val rasterLayer = RasterLayer(
            "cog-rgb-layer",
            "cog-rgb-source"
        ).withProperties(
            PropertyFactory.rasterOpacity(1f)
        )

        style.addLayer(rasterLayer)

        Log.d(TAG, "Capa cog-rgb-layer agregada correctamente")
    }
}

private fun moveCameraToMosaic(
    map: MapLibreMap,
    tileData: TileJsonResponse
) {
    val bounds = tileData.bounds

    if (bounds == null || bounds.size != 4) {
        Log.e(TAG, "No hay bounds válidos en el TileJSON")
        return
    }

    val mosaicBounds = LatLngBounds.Builder()
        .include(
            LatLng(
                bounds[1], // Sur
                bounds[0]  // Oeste
            )
        )
        .include(
            LatLng(
                bounds[3], // Norte
                bounds[2]  // Este
            )
        )
        .build()

    // Ajustar la cámara para mostrar todo el mosaico.
    map.animateCamera(
        CameraUpdateFactory.newLatLngBounds(
            mosaicBounds,
            80
        ),
        1000
    )

    Log.d(TAG, "Cámara ajustada a los límites del mosaico")
}


private fun addTreesNdviLayer(
    map: MapLibreMap,
    flightId: String
) {
    val style = map.style
        ?: throw IllegalStateException("Estilo no disponible")

    val geoJsonUrl =
        "http://10.154.137.122:8000/api/v1/maps/flights/$flightId/trees/ndvi"

    // Fuente GeoJSON remota.
    if (style.getSource("trees-ndvi-source") == null) {
        val source = GeoJsonSource(
            "trees-ndvi-source",
            URI(geoJsonUrl)
        )

        style.addSource(source)
    }

    // Colorear cada polígono según avg_ndvi.
    if (style.getLayer("trees-ndvi-layer") == null) {

        val ndviColor = Expression.interpolate(
            Expression.linear(),
            Expression.toNumber(
                Expression.get("avg_ndvi")
            ),

            Expression.stop(
                0.00,
                Expression.color(android.graphics.Color.parseColor("#D7191C"))
            ),
            Expression.stop(
                0.30,
                Expression.color(android.graphics.Color.parseColor("#FF8500"))
            ),
            Expression.stop(
                0.55,
                Expression.color(android.graphics.Color.parseColor("#F4D000"))
            ),
            Expression.stop(
                0.70,
                Expression.color(android.graphics.Color.parseColor("#A8C900"))
            ),
            Expression.stop(
                0.85,
                Expression.color(android.graphics.Color.parseColor("#43A500"))
            ),
            Expression.stop(
                1.00,
                Expression.color(android.graphics.Color.parseColor("#145A00"))
            )
        )

        val treesLayer = FillLayer(
            "trees-ndvi-layer",
            "trees-ndvi-source"
        ).withProperties(
            PropertyFactory.fillColor(ndviColor),
            PropertyFactory.fillOpacity(0.75f),
            PropertyFactory.fillOutlineColor(
                android.graphics.Color.DKGRAY
            )
        )

        style.addLayer(treesLayer)

        Log.d(TAG, "Capa de árboles NDVI agregada")
    }
}

private fun addSelectedTreeLayer(map: MapLibreMap) {
    val style = map.style ?: return

    if (style.getLayer("selected-tree-layer") != null) return

    val selectedLayer = LineLayer(
        "selected-tree-layer",
        "trees-ndvi-source"
    ).withProperties(
        // Mostrar únicamente el árbol seleccionado.
        PropertyFactory.lineColor(
            Expression.color(android.graphics.Color.WHITE)
        ),
        PropertyFactory.lineWidth(3.5f),
        PropertyFactory.lineOpacity(1f),
        PropertyFactory.lineGapWidth(0f)
    ).withFilter(
        Expression.eq(
            Expression.get("tree_id"),
            Expression.literal("__none__")
        )
    )

    style.addLayer(selectedLayer)
}

private fun highlightSelectedTree(
    map: MapLibreMap,
    treeId: String?
) {
    val style = map.style ?: return

    // Eliminar el resaltado anterior
    style.removeLayer("selected-tree-layer")

    // Si no hay árbol seleccionado, no crear otra capa
    if (treeId == null) return

    val selectedLayer = LineLayer(
        "selected-tree-layer",
        "trees-ndvi-source"
    ).withProperties(
            PropertyFactory.lineColor(android.graphics.Color.WHITE),
        PropertyFactory.lineWidth(3.5f),
        PropertyFactory.lineOpacity(1f)
    ).withFilter(
        Expression.eq(
            Expression.get("tree_id"),
            Expression.literal(treeId)
        )
    )

    style.addLayer(selectedLayer)
}
/*
private fun moveCameraToMosaic(
    map: MapLibreMap,
    tileData: TileJsonResponse
) {
    val center = tileData.center ?: return

    if (center.size < 3) return

    map.cameraPosition = CameraPosition.Builder()
        .target(
            LatLng(
                center[1],
                center[0]
            )
        )
        .zoom(center[2])
        .build()
}*/
