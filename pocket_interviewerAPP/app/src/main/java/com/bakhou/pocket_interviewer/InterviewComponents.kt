// Camera + Maps composables - ready to copy

package com.bakhou.pocket_interviewer

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

// Google Maps Compose imports
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.MapProperties
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.CameraPosition
import androidx.compose.ui.Modifier.Companion

// ---------- Camera composable ----------

@Composable
fun CameraCaptureComposable(
    imageSize: Dp = 120.dp,
    borderWidth: Dp = 3.dp,
    onImageCaptured: (Bitmap?) -> Unit = {}
) {
    // Holds the captured Bitmap
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Launcher for the native camera that returns a small Bitmap (preview)
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        capturedBitmap = bitmap
        onImageCaptured(bitmap)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontallyr
    ) {
        Button(onClick = { takePictureLauncher.launch(null) }) {
            Text(text = "Take Profile Photo")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // If we have a bitmap, show it as a circular profile image with border
        if (capturedBitmap != null) {
            Image(
                bitmap = capturedBitmap!!.asImageBitmap(),
                contentDescription = "Captured profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(imageSize)
                    .clip(CircleShape)
                    .border(borderWidth, MaterialTheme.colorScheme.primary, CircleShape)
            )
        } else {
            // Placeholder: an empty circular surface to indicate where the photo will appear
            Box(
                modifier = Modifier
                    .size(imageSize)
                    .clip(CircleShape)
                    .border(borderWidth, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "No photo", color = Color.Gray)
            }
        }
    }
}


// ---------- Maps composable ----------

/**
 * Fullscreen Google Map centered on Casablanca, Morocco with a single marker.
 *
 * Requirements:
 *  - Add the maps-compose dependency and Play Services Maps to your module build.gradle:
 *      implementation "com.google.maps.android:maps-compose:<latest-version>"
 *      implementation "com.google.android.gms:play-services-maps:<latest-version>"
 *
 *  - Add your Google Maps API key to AndroidManifest.xml (meta-data) and enable Maps SDK for Android.
 */
@Composable
fun InterviewLocationMap(modifier: Modifier = Modifier.fillMaxSize()) {
    val casablancaLatLng = LatLng(33.5415, -7.6390)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(casablancaLatLng, 15f)
    }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = MapProperties(
            // set other properties as needed, e.g., isMyLocationEnabled = true (requires permission)
        )
    ) {
        Marker(
            state = MarkerState(position = casablancaLatLng),
            title = "Technopark Casablanca",
            snippet = "Interview Center"
        )
    }
}