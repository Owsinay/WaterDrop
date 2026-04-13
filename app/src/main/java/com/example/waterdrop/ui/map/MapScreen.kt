package com.example.waterdrop.ui.map

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

/**
 * Screen displaying an interactive Google Map with water points in Wrocław.
 * Includes runtime permission handling for user location.
 */
@Composable
fun MapScreen() {
    val context = LocalContext.current
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            hasLocationPermission = isGranted
        }
    )

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val wroclaw = LatLng(51.1079, 17.0385)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(wroclaw, 13f)
    }

    // Example water points in Wrocław
    val waterPoints = listOf(
        LatLng(51.1095, 17.0335), // Rynek
        LatLng(51.1130, 17.0545), // Plac Grunwaldzki
        LatLng(51.0945, 17.0365), // Dworzec Główny
        LatLng(51.1072, 17.0592)  // Politechnika Wrocławska
    )

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
        uiSettings = MapUiSettings(myLocationButtonEnabled = true)
    ) {
        Marker(
            state = rememberMarkerState(position = wroclaw),
            title = "Wrocław University of Science and Technology",
            snippet = "Main location"
        )

        waterPoints.forEachIndexed { index, point ->
            Marker(
                state = rememberMarkerState(position = point),
                title = "Water Point #${index + 1}",
                snippet = "Free drinking water"
            )
        }
    }
}
