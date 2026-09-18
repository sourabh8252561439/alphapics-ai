package com.example.ui.alphapics.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.alphapics.theme.AlphaPicsTheme

/** A gesture boundary is shared by sliders and direct canvas input, not by render jobs. */
@Composable
fun AlphaPicsInteractionTheme(onStarted: () -> Unit, onFinished: () -> Unit, content: @Composable () -> Unit) {
    AlphaPicsTheme {
        CompositionLocalProvider(LocalAlphaPicsInteractionStarted provides onStarted,
            LocalAlphaPicsInteractionFinished provides onFinished, content = content)
    }
}
