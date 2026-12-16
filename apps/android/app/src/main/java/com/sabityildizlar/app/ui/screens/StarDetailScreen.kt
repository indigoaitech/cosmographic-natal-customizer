package com.sabityildizlar.app.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabityildizlar.app.R
import com.sabityildizlar.app.domain.ContentType
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.domain.LearningListDef
import com.sabityildizlar.app.domain.ZodiacMath
import com.sabityildizlar.app.domain.ZodiacSign
import com.sabityildizlar.app.ui.components.CardBackground
import com.sabityildizlar.app.ui.components.CosmographicStarSeal
import com.sabityildizlar.app.ui.components.OrnateCardFrame
import com.sabityildizlar.app.ui.components.RandomPulseToggle
import com.sabityildizlar.app.ui.components.ZodiacStyle
import com.sabityildizlar.app.ui.theme.CosmoGold
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Full-screen learning card — reference-model layout.
 *
 * Sequential: HorizontalPager owns ↔ (next/prev star in ordered deck).
 * Vertical-only gesture detector owns ↕ (adjacent sign’s first card).
 * Random: ↔ among random picks; ↕ disabled. Overscroll at history ends loads next/prev pick.
 * Tap (clickable, no drag conflict) opens details.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StarDetailScreen(
    deck: List<LearningItem>,
    initialId: String?,
    lists: List<LearningListDef>,
    selectedListId: String,
    randomMode: Boolean = false,
    onSelectList: (String) -> Unit,
    onPageChanged: (String) -> Unit,
    onOpenDetails: (String) -> Unit,
    onToggleRandom: () -> Unit,
    /** Append next random pick without navigating (keeps ↔ working at history end). */
    onRandomPrefetch: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val view = LocalView.current

    if (deck.isEmpty()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(0xFF070B18))
                .statusBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.filter_empty), color = TextMuted)
        }
        return
    }

    val startIndex = remember(deck, initialId) {
        val idx = deck.indexOfFirst { it.id == initialId }
        if (idx >= 0) idx else 0
    }
    val pagerState = rememberPagerState(initialPage = startIndex, pageCount = { deck.size })

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                deck.getOrNull(page)?.id?.let { onPageChanged(it) }
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }
    }

    // Sync only when the caller forces a new id (list change / random toggle),
    // not on every page-changed echo — that would fight the pager mid-swipe.
    LaunchedEffect(initialId, deck.size, randomMode) {
        val idx = deck.indexOfFirst { it.id == initialId }
        if (idx >= 0 && abs(pagerState.currentPage - idx) > 0 && !pagerState.isScrollInProgress) {
            pagerState.scrollToPage(idx)
        }
    }

    // Random history stack: when user lands on (or starts at) the last page,
    // append another pick so left/right swipe always has a next page.
    // Back is just paging through prior history — no vertical jump in random.
    LaunchedEffect(randomMode, pagerState.currentPage, deck.size) {
        if (!randomMode) return@LaunchedEffect
        if (pagerState.isScrollInProgress) return@LaunchedEffect
        if (pagerState.currentPage >= deck.lastIndex) {
            onRandomPrefetch?.invoke()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05080F))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                lists.filter { it.id != "dar-bati" }.forEach { list ->
                    FilterChip(
                        selected = list.id == selectedListId,
                        onClick = { onSelectList(list.id) },
                        label = {
                            Text(list.shortLabel, style = MaterialTheme.typography.labelMedium)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CosmoGold.copy(alpha = 0.28f),
                            labelColor = TextPrimary,
                            selectedLabelColor = CosmoGold
                        )
                    )
                }
            }
            RandomPulseToggle(
                active = randomMode,
                contentDescription = stringResource(R.string.cd_random_toggle),
                onToggle = onToggleRandom,
                modifier = Modifier.padding(start = 8.dp, end = 4.dp)
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            key = { deck[it].id },
            userScrollEnabled = true
        ) { page ->
            val item = deck[page]
            val preload = listOfNotNull(
                deck.getOrNull(page - 1)?.id,
                deck.getOrNull(page + 1)?.id
            )
            ReferenceCardFace(
                item = item,
                cardNumber = page + 1,
                preloadIds = preload,
                onOpenDetails = { onOpenDetails(item.id) },
                verticalSwipe = if (!randomMode) {
                    { deltaSign ->
                        val target = neighborSignIndex(deck, page, deltaSign)
                        if (target != null) scope.launch { pagerState.animateScrollToPage(target) }
                    }
                } else null
            )
        }
    }
}

@Composable
private fun ReferenceCardFace(
    item: LearningItem,
    cardNumber: Int,
    preloadIds: List<String>,
    onOpenDetails: () -> Unit,
    verticalSwipe: ((Int) -> Unit)?
) {
    var dragY by remember { mutableFloatStateOf(0f) }
    val sigil = ZodiacStyle.natureSigil(item.natureText, item.symbol)
    val glyph = ZodiacStyle.glyph(item.sign)
    val frameColors = remember(item.sign) { ZodiacStyle.frameColors(item.sign) }
    val elementAccent = remember(item.sign) { ZodiacStyle.elementAccent(item.sign) }
    val scienceLines = remember(item.id, item.longitudeDegrees, item.epoch, item.bayerFlamsteed, item.sign) {
        scientificTeaserLines(item)
    }
    val blurb = (item.interpretation ?: item.interpretationNote)
        ?.take(72)
        ?.let { raw -> if ((item.interpretation ?: item.interpretationNote)?.length ?: 0 > 72) "$raw…" else raw }
    val cardCd = stringResource(R.string.cd_card_face, item.nameTr)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0E1C), Color(0xFF12182C), Color(0xFF0A0E1C))
                )
            )
            .semantics { contentDescription = cardCd }
            // Vertical-only detector — does NOT claim horizontal, so HorizontalPager keeps ↔
            .then(
                if (verticalSwipe != null) {
                    Modifier.pointerInput(item.id) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                val dy = dragY
                                dragY = 0f
                                if (abs(dy) > 90f) {
                                    verticalSwipe(if (dy < 0) +1 else -1)
                                }
                            },
                            onDragCancel = { dragY = 0f },
                            onVerticalDrag = { change, amount ->
                                dragY += amount
                                change.consume()
                            }
                        )
                    }
                } else Modifier
            )
            .clickable(role = Role.Button, onClick = onOpenDetails)
    ) {
        // Natal-map art is full-bleed BACKGROUND — text overlays it; no mid art block.
        CardBackground(
            starId = item.id.takeIf { item.contentType == ContentType.fixed_star },
            preloadIds = preloadIds,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xCC05080F),
                            Color(0x5505080F),
                            Color(0x9905080F),
                            Color(0xDD05080F)
                        )
                    )
                )
        )

        OrnateCardFrame(modifier = Modifier.fillMaxSize(), sign = item.sign)

        // Full-surface text stack: name+seal TOP · science MID · glyph BOTTOM.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // —— TOP chrome ——
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = sigil,
                    color = elementAccent,
                    fontSize = 28.sp,
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.Center
                )
                NumberBadge(cardNumber, accent = frameColors.primary)
                // Small rectangular element frame (not circular) for a compact glyph cue
                ElementGlyphPlaque(
                    glyph = glyph,
                    accent = elementAccent,
                    glyphSize = 22.sp,
                    modifier = Modifier.width(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // —— PRIMARY identity (rises toward top, large) ——
            if (item.contentType == ContentType.fixed_star) {
                CosmographicStarSeal(
                    item = item,
                    sealSize = 120.dp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            } else {
                Text(
                    text = sigil,
                    color = CosmoGold,
                    fontSize = 64.sp,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }

            Text(
                text = item.nameTr.uppercase(),
                color = CosmoGold,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                lineHeight = 44.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() }
            )

            if (item.nameAlt.isNotBlank() && !item.nameAlt.equals(item.nameTr, ignoreCase = true)) {
                Text(
                    text = item.nameAlt,
                    color = NeonCyan,
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }

            // Flexible mid: science floats over the map background
            Spacer(modifier = Modifier.weight(0.45f))

            scienceLines.forEachIndexed { i, line ->
                Text(
                    text = line,
                    color = if (i == 0) TextPrimary.copy(alpha = 0.95f) else NeonCyan.copy(alpha = 0.85f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = if (i == 0) 14.sp else 12.sp,
                    lineHeight = if (i == 0) 18.sp else 15.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (blurb != null) {
                Text(
                    text = blurb,
                    color = TextPrimary.copy(alpha = 0.78f),
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 4.dp, end = 4.dp)
                )
            }

            Spacer(modifier = Modifier.weight(0.55f))

            // —— BOTTOM: large free glyph (no circle) + ornate rectangular element plaque ——
            Text(
                text = glyph,
                color = elementAccent,
                fontSize = 72.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            ElementGlyphPlaque(
                glyph = glyph,
                accent = elementAccent,
                glyphSize = 42.sp,
                ornate = true,
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(72.dp)
            )
        }
    }
}

/** Element-colored rectangular (optionally ornate) frame for the zodiac glyph — never circular. */
@Composable
private fun ElementGlyphPlaque(
    glyph: String,
    accent: Color,
    glyphSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier,
    ornate: Boolean = false
) {
    val shape = RoundedCornerShape(if (ornate) 8.dp else 4.dp)
    Box(
        modifier = modifier
            .border(if (ornate) 2.5.dp else 1.5.dp, accent, shape)
            .background(Color(0xAA05080F), shape)
            .then(
                if (ornate) {
                    Modifier.padding(5.dp).border(1.dp, CosmoGold.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                } else Modifier
            )
            .padding(horizontal = if (ornate) 14.dp else 6.dp, vertical = if (ornate) 8.dp else 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = glyph,
            color = accent,
            fontSize = glyphSize,
            textAlign = TextAlign.Center
        )
    }
}

/** Compact scientific face lines from catalog fields (no invented coords). */
internal fun scientificTeaserLines(item: LearningItem): List<String> {
    if (item.contentType != ContentType.fixed_star) {
        return listOfNotNull(item.positionLabel.takeIf { it.isNotBlank() }, item.secondaryLabel)
    }
    val lines = mutableListOf<String>()
    val lon = item.longitudeDegrees
    val signName = item.sign?.englishName
    if (lon != null && signName != null) {
        val dms = ZodiacMath.formatDms(ZodiacMath.degreeInSign(lon))
        lines += "$signName $dms  ·  λ ${"%.2f".format(lon)}°"
    } else if (item.positionLabel.isNotBlank()) {
        lines += item.positionLabel
    }
    val meta = buildList {
        item.epoch?.let { add("Epoch $it") }
        item.bayerFlamsteed?.let { add(it) }
            ?: add("#${item.id}")
    }
    if (meta.isNotEmpty()) lines += meta.joinToString("  ·  ")
    return lines
}

@Composable
private fun NumberBadge(number: Int, accent: Color = CosmoGold) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .background(
                Brush.radialGradient(listOf(accent.copy(alpha = 0.35f), Color(0xFF1A1408))),
                CircleShape
            )
            .border(2.dp, accent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number.toString(),
            color = accent,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}

private fun neighborSignIndex(deck: List<LearningItem>, index: Int, delta: Int): Int? {
    if (deck.isEmpty()) return null
    val current = deck[index]
    val currentSign = current.sign
    if (currentSign == null) {
        val placed = deck.mapIndexedNotNull { i, it -> it.sign?.let { s -> i to s } }
        if (placed.isEmpty()) return (index + delta).mod(deck.size)
        return if (delta > 0) placed.first().first else placed.last().first
    }
    var order = currentSign.order
    repeat(12) {
        order = (order + delta).mod(12)
        val sign = ZodiacSign.fromOrder(order)
        val hit = deck.indexOfFirst { it.sign == sign }
        if (hit >= 0) return hit
    }
    return null
}
