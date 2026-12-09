package com.accidentguard.hospitalmodule.ui.components

import android.content.Context
import android.graphics.Color as AndroidColor
import android.graphics.drawable.GradientDrawable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.accidentguard.R
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@Composable
fun HospitalOsmMapView(
    accidentLat: Double,
    accidentLon: Double,
    accidentTitle: String,
    accidentSnippet: String,
    hospitalLat: Double,
    hospitalLon: Double,
    hospitalTitle: String,
    modifier: Modifier = Modifier,
    showRoute: Boolean = true,
    interactive: Boolean = true,
    onMapReady: ((MapView) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        Configuration.getInstance().load(
            context,
            context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
        )
        Configuration.getInstance().userAgentValue = context.packageName
    }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(interactive)
            setBuiltInZoomControls(false)
            isClickable = interactive
            controller.setZoom(14.5)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(
        accidentLat,
        accidentLon,
        hospitalLat,
        hospitalLon,
        accidentTitle,
        hospitalTitle,
        showRoute
    ) {
        mapView.overlays.clear()

        val accidentPoint = GeoPoint(accidentLat, accidentLon)
        val hospitalPoint = GeoPoint(hospitalLat, hospitalLon)

        if (showRoute) {
            val routeLine = Polyline().apply {
                addPoint(hospitalPoint)
                addPoint(accidentPoint)
                outlinePaint.color = AndroidColor.parseColor("#1976D2")
                outlinePaint.strokeWidth = 11f
            }
            mapView.overlays.add(routeLine)

            val hospMarker = Marker(mapView).apply {
                position = hospitalPoint
                title = hospitalTitle
                snippet = "Hospital Location"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                val bg = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(AndroidColor.parseColor("#10243A"))
                    setStroke(4, AndroidColor.WHITE)
                    setSize(52, 52)
                }
                icon = bg
            }
            mapView.overlays.add(hospMarker)
        }

        val accidentMarker = Marker(mapView).apply {
            position = accidentPoint
            title = accidentTitle
            snippet = accidentSnippet
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            icon = ContextCompat.getDrawable(context, R.drawable.ic_emergency)
                ?: GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(AndroidColor.parseColor("#EF4444"))
                    setStroke(4, AndroidColor.WHITE)
                    setSize(52, 52)
                }
        }
        mapView.overlays.add(accidentMarker)

        if (showRoute) {
            val latDiff = kotlin.math.abs(accidentLat - hospitalLat)
            val lonDiff = kotlin.math.abs(accidentLon - hospitalLon)
            if (latDiff > 0.001 || lonDiff > 0.001) {
                val box = BoundingBox.fromGeoPoints(listOf(accidentPoint, hospitalPoint))
                mapView.post {
                    mapView.zoomToBoundingBox(box, true, 120)
                }
            } else {
                mapView.controller.setCenter(accidentPoint)
                mapView.controller.setZoom(15.5)
            }
        } else {
            mapView.controller.setCenter(accidentPoint)
            mapView.controller.setZoom(15.5)
        }

        mapView.invalidate()
        onMapReady?.invoke(mapView)
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier.clip(RoundedCornerShape(16.dp)),
        update = { view ->
            view.setMultiTouchControls(interactive)
        }
    )
}
