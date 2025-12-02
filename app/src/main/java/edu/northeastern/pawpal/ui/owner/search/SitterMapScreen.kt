package edu.northeastern.pawpal.ui.owner.search

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.GeoPoint
import edu.northeastern.pawpal.data.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SitterMapScreen(
    sitters: List<User>,
    userLocation: GeoPoint,
    onSitterClick: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sitters Near You") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        AndroidView(
            factory = { context ->
                MapView(context).apply {
                    onCreate(null)
                    onResume()
                    getMapAsync { googleMap ->
                        setupMap(googleMap, userLocation, sitters, onSitterClick)
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        )
    }
}

private fun setupMap(
    googleMap: GoogleMap,
    userLocation: GeoPoint,
    sitters: List<User>,
    onSitterClick: (String) -> Unit
) {
    // Move camera to user location
    val userLatLng = LatLng(userLocation.latitude, userLocation.longitude)
    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 12f))

    // Add user marker
    googleMap.addMarker(
        MarkerOptions()
            .position(userLatLng)
            .title("Your Location")
    )

    // Add sitter markers
    sitters.forEach { sitter ->
        sitter.location?.let { location ->
            val position = LatLng(location.latitude, location.longitude)
            googleMap.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(sitter.name)
                    .snippet("$${sitter.sitterProfile?.pricePerHour ?: 0}/hr - ⭐${sitter.sitterProfile?.rating ?: 0}")
            )?.tag = sitter.id
        }
    }

    // Handle marker clicks
    googleMap.setOnMarkerClickListener { marker ->
        marker.tag?.let { sitterId ->
            onSitterClick(sitterId as String)
            true
        } ?: false
    }
}