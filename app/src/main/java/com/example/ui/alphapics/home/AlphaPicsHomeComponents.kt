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
                HomeSamplePhoto(Modifier.weight(1.7f).height(150.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    HomeEditPhotoButton(onChoosePhoto, Modifier.fillMaxWidth())
                    HomeCameraButton(onCamera, Modifier.fillMaxWidth())
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HomeSamplePhoto(Modifier.fillMaxWidth().height(144.dp))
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
    val images = listOf(R.drawable.curated_golden_together, R.drawable.curated_london_edit, R.drawable.curated_golden_paws)
    val descriptions = listOf("Couple in warm sunlight", "Camel coat street style", "Golden puppy")
    val ready = remember { mutableStateListOf(false, false, false) }
    Row(modifier.testTag("alphapics_hero"), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        images.forEachIndexed { index, resource ->
            AsyncImage(resource, descriptions[index], contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter, onSuccess = { ready[index] = true },
                modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(12.dp)))
        }
        // A semantic readiness marker lets screenshots wait for all three actual photos.
        Box(Modifier.size(0.dp).testTag(if (ready.all { it }) "home_photo_ready" else "home_photo_loading"))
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
        .background(if (contained) Color(0xFF101010) else Color.Transparent)
        .clickable(role = Role.Button, onClick = onClick).testTag(tag).padding(vertical = 12.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AlphaPicsGlyph(icon, Color(0xFF84AEFF), size = 36.dp)
        Text(title, color = Color.White, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun HomeStudioAction(feature: AlphaPicsFeature, onClick: () -> Unit, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xFF101010))
        .border(1.dp, Color(0xFF252525), RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = onClick)
        .testTag("alphapics_feature_${feature.id}").padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(feature.title, color = Color.White, style = MaterialTheme.typography.labelLarge)
        Text(when (feature.id) { "collage" -> "Combine your photos"; "resize" -> "Dimensions & scale";
            "convert" -> "Formats & photo info"; "filters" -> "Color looks & intensity";
            "crop" -> "Crop, rotate & straighten"; "ai-retouch" -> "Face, skin & makeup";
            else -> "Frame, brand & export" },
            color = Color(0xFF99A3B5), style = MaterialTheme.typography.bodySmall)
    }
}
