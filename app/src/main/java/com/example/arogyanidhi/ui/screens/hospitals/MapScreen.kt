package com.example.arogyanidhi.ui.screens.hospitals

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen() {
    val defaultLocation = LatLng(28.6139, 77.2090) // New Delhi placeholder
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLocation, 10f)
    }

    val hospitals = remember {
        listOf(
            HospitalUiModel("1", "City Hospital", LatLng(28.6139, 77.2090), listOf("Ayushman Bharat Yojana", "State BPL Health Scheme")),
            HospitalUiModel("2", "District Care", LatLng(28.6200, 77.2100), listOf("Chief Minister's Health Relief Fund"))
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Nearby Empanelled Hospitals") })
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState
            ) {
                hospitals.forEach { hospital ->
                    Marker(
                        state = MarkerState(position = hospital.location),
                        title = hospital.name,
                        snippet = "Schemes: ${hospital.schemes.joinToString(", ")}"
                    )
                }
            }
        }
    }
}

data class HospitalUiModel(
    val id: String,
    val name: String,
    val location: LatLng,
    val schemes: List<String>
)
