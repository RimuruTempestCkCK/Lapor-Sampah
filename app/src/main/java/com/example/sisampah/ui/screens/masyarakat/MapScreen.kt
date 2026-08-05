package com.example.sisampah.ui.screens.masyarakat

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.sisampah.data.MySqlHelper
import com.example.sisampah.ui.components.LiveMapData
import com.example.sisampah.ui.components.LiveMapScreen
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@SuppressLint("MissingPermission")
@Composable
fun MapScreen(username: String) {
    val context = LocalContext.current
    var locations by remember { mutableStateOf<List<LiveMapData>>(emptyList()) }
    var myLocation by remember { mutableStateOf<LiveMapData?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                      permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            Toast.makeText(context, "Izin lokasi diberikan", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Izin lokasi ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    fun isGpsEnabled(): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }

    fun updateCurrentLocation(onResult: (Location?) -> Unit = {}) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
            if (lastLoc != null) {
                myLocation = LiveMapData(username, "MASYARAKAT", lastLoc.latitude, lastLoc.longitude)
                onResult(lastLoc)
            }

            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { currentLoc ->
                    if (currentLoc != null) {
                        myLocation = LiveMapData(username, "MASYARAKAT", currentLoc.latitude, currentLoc.longitude)
                        if (lastLoc == null) onResult(currentLoc)
                    } else if (lastLoc == null) {
                        onResult(null)
                    }
                }
                .addOnFailureListener {
                    if (lastLoc == null) onResult(null)
                }
        }
    }

    LaunchedEffect(Unit) {
        updateCurrentLocation()
    }

    fun fetchPetugasLocations() {
        scope.launch(Dispatchers.IO) {
            try {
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
            fetchPetugasLocations()
            updateCurrentLocation()
            delay(10000) // Update setiap 10 detik
        }
    }

    LiveMapScreen(
        title = "Peta Live Petugas",
        subtitle = "Monitoring Armada LPS",
        headerIcon = Icons.Default.Map,
        locations = locations,
        userLocation = myLocation,
        showBottomCard = true,
        showNavigationButton = true
    )
}
