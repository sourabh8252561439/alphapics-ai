package com.example.ui.alphapics.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.alphapics.components.AlphaPicsGlyph
import com.example.ui.alphapics.navigation.AlphaPicsFeature
import com.example.ui.alphapics.navigation.AlphaPicsIcon

@Composable
internal fun HomePhotoEntry(onChoosePhoto: () -> Unit, onCamera: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 600.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                HomeSamplePhoto(Modifier.weight(1.7f).height(190.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HomeEditPhotoButton(onChoosePhoto, Modifier.fillMaxWidth())
                    HomeCameraButton(onCamera, Modifier.fillMaxWidth())
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HomeSamplePhoto(Modifier.fillMaxWidth().aspectRatio(1.65f))
                if (LocalDensity.current.fontScale > 1.2f) {
                    HomeEditPhotoButton(onChoosePhoto, Modifier.fillMaxWidth())
                    HomeCameraButton(onCamera, Modifier.fillMaxWidth())
                } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeEditPhotoButton(onChoosePhoto, Modifier.weight(1.6f))
                    HomeCameraButton(onCamera, Modifier.weight(1f))
                }
                }
            }
        }
    }
}

@Composable
private fun HomeSamplePhoto(modifier: Modifier) {
    var ready by remember { mutableStateOf(false) }
    Box(modifier.clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0C1422)).testTag("alphapics_hero")) {
            AsyncImage(R.drawable.alphapics_studio_portrait, "AlphaPics sample portrait", contentScale = ContentScale.Crop,
                onSuccess = { ready = true }, modifier = Modifier.fillMaxSize().testTag(if (ready) "home_photo_ready" else "home_photo_loading"))
            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = .38f), Color.Transparent))))
            Column(Modifier.align(Alignment.BottomStart).padding(18.dp).fillMaxWidth(.62f),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("YOUR LOCAL PHOTO STUDIO", color = Color(0xFFCADBFF), fontSize = 10.sp, letterSpacing = 1.sp)
                Text("Make it\nyours.", color = Color.White, fontSize = 30.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold)
            }
    }
}

@Composable
private fun HomeEditPhotoButton(onChoosePhoto: () -> Unit, modifier: Modifier) {
    Button(onChoosePhoto, modifier.heightIn(min = 50.dp).testTag("edit_photo_entry"),
        shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3176FF))) {
        Text("Edit Photo", fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun HomeCameraButton(onCamera: () -> Unit, modifier: Modifier) {
    OutlinedButton(onCamera, modifier.heightIn(min = 50.dp).testTag("home_editor_camera"),
        contentPadding = PaddingValues(horizontal = 12.dp), shape = RoundedCornerShape(14.dp)) {
        Icon(Icons.Default.CameraAlt, null, Modifier.size(18.dp), tint = Color.White)
        Spacer(Modifier.width(6.dp))
        Text("Camera", color = Color.White)
    }
}

@Composable
internal fun HomeSectionTitle(title: String) {
    Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

@Composable
internal fun HomeToolAction(title: String, icon: AlphaPicsIcon, onClick: () -> Unit,
    modifier: Modifier, tag: String, contained: Boolean = false) {
    Column(modifier.clip(RoundedCornerShape(14.dp))
        .background(if (contained) Color(0xFF10141D) else Color.Transparent)
        .clickable(role = Role.Button, onClick = onClick).testTag(tag).padding(vertical = 12.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AlphaPicsGlyph(icon, Color(0xFF84AEFF), size = 36.dp)
        Text(title, color = Color.White, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun HomeStudioAction(feature: AlphaPicsFeature, onClick: () -> Unit, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xFF0E1118))
        .border(1.dp, Color(0xFF202631), RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = onClick)
        .testTag("alphapics_feature_${feature.id}").padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(feature.title, color = Color.White, style = MaterialTheme.typography.labelLarge)
        Text(when (feature.id) { "collage" -> "Combine your photos"; "resize" -> "Dimensions & scale";
            "convert" -> "Formats & photo info"; "filters" -> "Local looks & intensity";
            "crop" -> "Crop, rotate & straighten"; "ai-retouch" -> "Face, skin & makeup";
            else -> "Frame, brand & export" },
            color = Color(0xFF99A3B5), style = MaterialTheme.typography.bodySmall)
    }
}
