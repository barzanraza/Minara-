package com.minra.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ModernBackground(
    modifier: Modifier = Modifier
) {
    // A clean, professional, and user-friendly background inspired by modern apps like Meta's.
    // Uses MaterialTheme.colorScheme.background which is controlled by the app's selected theme mode
    // (Light mode: #F0F2F5, Dark mode: #101010).
    val backgroundColor = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    )
}
