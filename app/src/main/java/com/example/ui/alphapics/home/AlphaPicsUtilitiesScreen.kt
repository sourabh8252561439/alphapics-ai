package com.example.ui.alphapics.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.alphapics.navigation.AlphaPicsFeature
import com.example.ui.alphapics.theme.AlphaPicsTheme

/** A gateway destination reuses the same registry-backed catalog as the Tools tab. */
@Composable
fun AlphaPicsUtilitiesScreen(onOpenFeature: (AlphaPicsFeature) -> Unit, onBack: () -> Unit) {
    AlphaPicsTheme {
        Surface(color = Color.Black) {
            Column(Modifier.fillMaxSize().systemBarsPadding()) {
                TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) { Text("Back") }
                DiscoveryToolLibrary(onOpenFeature)
            }
        }
    }
}
