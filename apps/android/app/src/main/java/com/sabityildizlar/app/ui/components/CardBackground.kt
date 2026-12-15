package com.sabityildizlar.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.sabityildizlar.app.ui.theme.CosmoGold
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.SpaceBg
import com.sabityildizlar.app.ui.theme.SpaceBgAlt

private val FallbackBrush = Brush.verticalGradient(
    listOf(
        SpaceBg,
        Color(0xFF0B1536),
        SpaceBgAlt,
        Color(0xFF15204A),
        SpaceBg
    )
)

@Composable
fun CardBackground(starId: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap = remember(starId) {
        if (starId.isNullOrBlank()) return@remember null
        val path = "catalog/card_backgrounds/$starId.webp"
        runCatching {
            context.assets.open(path).use { BitmapFactory.decodeStream(it) }
        }.getOrNull()
    }
    Box(modifier = modifier.fillMaxSize().background(FallbackBrush)) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Vector-like gradient fallback with cyan/gold wash when asset missing
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                NeonCyan.copy(alpha = 0.22f),
                                Color.Transparent,
                                CosmoGold.copy(alpha = 0.12f)
                            )
                        )
                    )
            )
        }
        // Readability scrim — stronger mid/lower wash so framed art doesn't hide text
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xD1070B18),
                            Color(0x73070B18),
                            Color(0x99070B18),
                            Color(0xC2070B18),
                            Color(0xEE070B18)
                        )
                    )
                )
        )
    }
}
