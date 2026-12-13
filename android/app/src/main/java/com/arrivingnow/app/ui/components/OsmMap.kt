package com.arrivingnow.app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

/**
 * خريطة OpenStreetMap حقيقية عبر osmdroid (بدون مفتاح Google Maps)،
 * مع صلاحية الموقع وعرض موقع المستخدم الحالي.
 */
@Composable
fun OsmMap(
    modifier: Modifier = Modifier,
    height: Dp = 220.dp,
    centerLat: Double = 15.3694,
    centerLon: Double = 44.1910,
    zoom: Double = 14.0,
    markerTitle: String? = null,
) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it }
    LaunchedEffect(Unit) {
        if (!granted) launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    AndroidView(
        modifier = modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(20.dp)),
        factory = { ctx ->
            Configuration.getInstance().userAgentValue = ctx.packageName
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(zoom)
                controller.setCenter(GeoPoint(centerLat, centerLon))
                if (markerTitle != null) {
                    overlays.add(
                        Marker(this).apply {
                            position = GeoPoint(centerLat, centerLon)
                            title = markerTitle
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        }
                    )
                }
                onResume()
            }
        },
        update = { map ->
            if (granted && map.overlays.none { it is MyLocationNewOverlay }) {
                val location = MyLocationNewOverlay(GpsMyLocationProvider(context), map)
                location.enableMyLocation()
                map.overlays.add(location)
                map.invalidate()
            }
        },
        onRelease = { map ->
            map.onPause()
            map.onDetach()
        },
    )
}
