package com.example.sisampah.ui.screens.dlh

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import com.example.sisampah.data.MySqlHelper
import com.example.sisampah.ui.components.LiveMapData
import com.example.sisampah.ui.components.LiveMapScreen
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@SuppressLint("MissingPermission")
@Composable
fun MapScreen(username: String) {
    var locations by remember { mutableStateOf<List<LiveMapData>>(emptyList()) }
    var myLocation by remember { mutableStateOf<LiveMapData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    fun fetchLocations() {
        scope.launch(Dispatchers.IO) {
            try {
                // Ambil lokasi saya (Admin/DLH) secara berkala
                fusedLocationClient.lastLocation.addOnSuccessListener { loc: Location? ->
                    loc?.let {
                        myLocation = LiveMapData(username, "DLH", it.latitude, it.longitude)
                    }
                }

                val conn = MySqlHelper.getConnection()
                if (conn != null) {
                    val stmtPetugas = conn.prepareStatement("SELECT id, nama, role, latitude, longitude FROM users WHERE role LIKE 'PETUGAS%' AND latitude IS NOT NULL")
                    val rsPetugas = stmtPetugas.executeQuery()
                    val list = mutableListOf<LiveMapData>()

                    while (rsPetugas.next()) {
                        list.add(LiveMapData(
                            rsPetugas.getString("nama"),
                            rsPetugas.getString("role"),
                            rsPetugas.getDouble("latitude"),
                            rsPetugas.getDouble("longitude")
                        ))
                    }
                    rsPetugas.close(); stmtPetugas.close()

                    withContext(Dispatchers.Main) {
                        locations = list
                        isLoading = false
                    }
                    conn.close()
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    LaunchedEffect(Unit) {
        while(true) {
            fetchLocations()
            delay(10000)
        }
    }

    LiveMapScreen(
        title = "Monitoring Seluruh Petugas",
        subtitle = "Panel Pengawasan DLH",
        headerIcon = Icons.Default.AdminPanelSettings,
        locations = locations,
        userLocation = myLocation,
        showBottomCard = true,
        showNavigationButton = true
    )
}
