package com.example.sisampah.ui.components

import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex

private val GreenPrimary = Color(0xFF2E7D32)
private val GreenLight = Color(0xFF4CAF50)
private val BlueStat = Color(0xFF1565C0)

data class LiveMapData(
    val name: String,
    val role: String,
    val latitude: Double,
    val longitude: Double
)

@Composable
fun LiveMapScreen(
    title: String,
    subtitle: String,
    headerIcon: androidx.compose.ui.graphics.vector.ImageVector,
    locations: List<LiveMapData>,
    userLocation: LiveMapData? = null,
    showBottomCard: Boolean = true,
    showNavigationButton: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            // Header
            Surface(
                modifier = Modifier.fillMaxWidth().zIndex(10f),
                shadowElevation = 8.dp
            ) {
                Box(
                    Modifier.background(Brush.horizontalGradient(listOf(GreenPrimary, GreenLight))).padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(0.2f)),
                            contentAlignment = Alignment.Center
                        ) { Icon(headerIcon, null, tint = Color.White) }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text(subtitle, color = Color.White.copy(0.8f), fontSize = 12.sp)
                        }
                    }
                }
            }

            // Map View
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            webViewClient = WebViewClient()
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                useWideViewPort = true
                                loadWithOverviewMode = true
                            }

                            val mapHtml = buildUnifiedMapHtml(locations, userLocation)
                            loadDataWithBaseURL(null, mapHtml, "text/html", "UTF-8", null)
                        }
                    },
                    update = { webView ->
                        val mapHtml = buildUnifiedMapHtml(locations, userLocation)
                        webView.loadDataWithBaseURL(null, mapHtml, "text/html", "UTF-8", null)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Bottom Card (optional)
            if (showBottomCard && locations.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().height(220.dp).zIndex(10f),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(16.dp)
                ) {
                    Column(Modifier.padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Armada Aktif", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.DarkGray)
                            Spacer(Modifier.weight(1f))
                            Surface(color = GreenPrimary.copy(0.1f), shape = RoundedCornerShape(12.dp)) {
                                Text("${locations.size} Petugas", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), fontSize = 11.sp, color = GreenPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(locations.size) { index ->
                                val loc = locations[index]
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(GreenPrimary.copy(0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) { Icon(Icons.Default.LocalShipping, null, tint = GreenPrimary, modifier = Modifier.size(20.dp)) }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(loc.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(loc.role, fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // FAB Lokasi Saya (optional)
        if (showNavigationButton && userLocation != null) {
            FloatingActionButton(
                onClick = {
                    // Navigate within app - don't open external app
                    // This will be handled by the WebView's internal navigation
                },
                modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = if (showBottomCard) 240.dp else 20.dp, end = 20.dp).zIndex(15f),
                containerColor = Color.White,
                contentColor = BlueStat,
                shape = CircleShape
            ) { Icon(Icons.Default.MyLocation, "Center Location") }
        }
    }
}

private fun buildUnifiedMapHtml(locations: List<LiveMapData>, userLocation: LiveMapData?): String {
    val centerLat = userLocation?.latitude ?: (locations.firstOrNull()?.latitude ?: -0.947)
    val centerLng = userLocation?.longitude ?: (locations.firstOrNull()?.longitude ?: 100.417)

    // Build markers JSON array for JavaScript
    val markersJson = StringBuilder()
    markersJson.append("[")
    locations.forEachIndexed { index, loc ->
        if (index > 0) markersJson.append(",")
        markersJson.append("{\"lat\":${loc.latitude},\"lng\":${loc.longitude},\"name\":\"${loc.name}\",\"type\":\"petugas\"}")
    }
    userLocation?.let {
        if (locations.isNotEmpty()) markersJson.append(",")
        markersJson.append("{\"lat\":${it.latitude},\"lng\":${it.longitude},\"name\":\"${it.name}\",\"type\":\"user\"}")
    }
    markersJson.append("]")

    return """
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
            <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
            <style>
                body, html, #map { margin:0; padding:0; height:100%; width:100%; }
            </style>
        </head>
        <body>
            <div id="map"></div>
            <script>
                var map = L.map('map').setView([$centerLat, $centerLng], 15);

                // Add OpenStreetMap tiles
                L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
                }).addTo(map);

                var markers = $markersJson;

                function createMarkerIcon(type) {
                    // Truck icon SVG for petugas
                    var truckSvg = '<svg xmlns="http://www.w3.org/2000/svg" width="40" height="50" viewBox="0 0 40 50">' +
                        '<path d="M20 0 C8.954 0 0 8.954 0 20 C0 31.046 8.954 40 20 40 L20 50 L25 40 C36.046 40 45 31.046 45 20 C45 8.954 36.046 0 25 0 Z" fill="#2E7D32" stroke="#ffffff" stroke-width="2"/>' +
                        '<circle cx="22.5" cy="20" r="10" fill="#ffffff"/>' +
                        '<rect x="15" y="14" width="15" height="12" rx="2" fill="#2E7D32"/>' +
                        '<rect x="25" y="18" width="10" height="8" rx="2" fill="#2E7D32"/>' +
                        '<circle cx="18" cy="28" r="3" fill="#333333"/>' +
                        '<circle cx="30" cy="28" r="3" fill="#333333"/>' +
                        '</svg>';

                    // User location icon SVG
                    var userSvg = '<svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 40 40">' +
                        '<circle cx="20" cy="20" r="18" fill="#1565C0" fill-opacity="0.3" stroke="#1565C0" stroke-width="2"/>' +
                        '<circle cx="20" cy="20" r="8" fill="#1565C0" stroke="#ffffff" stroke-width="2"/>' +
                        '</svg>';

                    var svg = type === 'petugas' ? truckSvg : userSvg;
                    return L.icon({
                        iconUrl: 'data:image/svg+xml;charset=UTF-8,' + encodeURIComponent(svg),
                        iconSize: [40, type === 'petugas' ? 50 : 40],
                        iconAnchor: [20, type === 'petugas' ? 50 : 40]
                    });
                }

                // Add markers for each petugas
                markers.forEach(function(data) {
                    var marker = L.marker([data.lat, data.lng], {
                        icon: createMarkerIcon(data.type)
                    }).addTo(map);

                    marker.bindPopup('<div style="padding: 8px;"><strong>' + data.name + '</strong></div>');
                });

                // Auto-zoom to fit all markers
                if (markers.length > 1) {
                    var bounds = L.latLngBounds(markers.map(function(data) {
                        return [data.lat, data.lng];
                    }));
                    map.fitBounds(bounds);
                } else if (markers.length === 1) {
                    map.setView([markers[0].lat, markers[0].lng], 15);
                }
            </script>
        </body>
        </html>
    """.trimIndent()
}
