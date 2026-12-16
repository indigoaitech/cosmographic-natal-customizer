package com.sabityildizlar.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.zIndex
import com.sabityildizlar.app.R
import kotlinx.coroutines.delay

/** Deep-space match to splash art corners / Android 12 splash background. */
val CosmographicSplashBg = Color(0xFF030A1D)

/**
 * Full-screen vertical Cosmographic splash.
 * Stays up for [minDisplayMs] (and until [mainReady]), then soft-fades out.
 */
@Composable
fun CosmographicSplashHost(
    mainReady: Boolean,
    minDisplayMs: Long = 1800L,
    fadeMs: Int = 550,
    onFinished: () -> Unit = {}
) {
    var holding by remember { mutableStateOf(true) }
    var reportedDone by remember { mutableStateOf(false) }

    LaunchedEffect(mainReady) {
        delay(minDisplayMs)
        // If catalog/UI not ready yet, wait a bit more (cap so we never hang).
        val deadline = System.currentTimeMillis() + 2500L
        while (!mainReady && System.currentTimeMillis() < deadline) {
            delay(40)
        }
        holding = false
    }

    val alpha by animateFloatAsState(
        targetValue = if (holding) 1f else 0f,
        animationSpec = tween(durationMillis = fadeMs),
        label = "cosmographicSplashFade",
        finishedListener = {
            if (!holding && !reportedDone) {
                reportedDone = true
                onFinished()
            }
        }
    )

    if (alpha > 0.001f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(100f)
                .alpha(alpha)
                .background(CosmographicSplashBg)
        ) {
            Image(
                painter = painterResource(R.drawable.splash_cosmographic),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
