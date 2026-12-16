package com.sabityildizlar.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.LruCache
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.sabityildizlar.app.ui.theme.CosmoGold
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.SpaceBg
import com.sabityildizlar.app.ui.theme.SpaceBgAlt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

private val FallbackBrush = Brush.verticalGradient(
    listOf(SpaceBg, Color(0xFF0B1536), SpaceBgAlt, Color(0xFF15204A), SpaceBg)
)

/** WCAG-oriented scrim: keep light text readable without crushing brighter sign washes. */
private val ReadabilityScrim = Brush.verticalGradient(
    listOf(
        Color(0xD9070B18),
        Color(0x80070B18),
        Color(0x90070B18),
        Color(0xB8070B18),
        Color(0xE8070B18)
    )
)

object CardBackgroundCache {
    private val cache = object : LruCache<String, Bitmap>((8 * 1024 * 1024)) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun get(id: String): Bitmap? = synchronized(cache) { cache.get(id) }

    fun put(id: String, bitmap: Bitmap) {
        synchronized(cache) { cache.put(id, bitmap) }
    }

    fun decodeAsset(context: Context, starId: String, maxWidth: Int = 720): Bitmap? {
        get(starId)?.let { return it }
        val path = "catalog/card_backgrounds/$starId.webp"
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(path).use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            var w = bounds.outWidth.coerceAtLeast(1)
            while (w / sample > maxWidth * 2) sample *= 2
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
                inSampleSize = sample
            }
            context.assets.open(path).use { BitmapFactory.decodeStream(it, null, opts) }
        }.getOrNull()
            ?.let { neutralizeChartHub(it) }
            ?.also { put(starId, it) }
    }

    /**
     * Natal-map WebPs share a pale central hub/dot. Soft-cover it so every card
     * background loses that mysterious mid-frame logo without regenerating assets.
     */
    internal fun neutralizeChartHub(src: Bitmap): Bitmap {
        val bmp = if (src.isMutable && src.config == Bitmap.Config.ARGB_8888) {
            src
        } else {
            src.copy(Bitmap.Config.ARGB_8888, true) ?: return src
        }
        val cx = bmp.width / 2f
        val cy = bmp.height / 2f
        val base = min(bmp.width, bmp.height).toFloat()
        val radius = base * 0.045f
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx,
                cy,
                radius * 2.4f,
                intArrayOf(
                    android.graphics.Color.argb(230, 6, 10, 22),
                    android.graphics.Color.argb(160, 6, 10, 22),
                    android.graphics.Color.argb(0, 6, 10, 22)
                ),
                floatArrayOf(0f, 0.42f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius * 2.4f, paint)
        return bmp
    }

    fun preload(context: Context, ids: List<String>) {
        ids.forEach { id -> if (get(id) == null) decodeAsset(context, id) }
    }
}

@Composable
fun CardBackground(
    starId: String?,
    preloadIds: List<String> = emptyList(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmap by remember(starId) { mutableStateOf(starId?.let { CardBackgroundCache.get(it) }) }

    LaunchedEffect(starId, preloadIds) {
        if (starId != null) {
            bitmap = withContext(Dispatchers.IO) { CardBackgroundCache.decodeAsset(context, starId) }
        }
        if (preloadIds.isNotEmpty()) {
            withContext(Dispatchers.IO) { CardBackgroundCache.preload(context, preloadIds) }
        }
    }

    Box(modifier = modifier.fillMaxSize().background(FallbackBrush)) {
        val bmp = bitmap
        if (bmp != null && !bmp.isRecycled) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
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
        Box(Modifier.fillMaxSize().background(ReadabilityScrim))
    }
}
