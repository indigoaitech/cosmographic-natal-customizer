package com.sabityildizlar.app.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import com.sabityildizlar.app.domain.ZodiacSign
import com.sabityildizlar.app.ui.components.CardBackground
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
 * Sequential: swipe left = next star, right = previous; swipe up = next sign’s first card,
 * down = previous sign’s first card. Random: ↔ only among random picks; ↕ disabled.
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
    onRandomNext: (() -> Unit)? = null,
    onRandomBack: (() -> Unit)? = null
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

    LaunchedEffect(pagerState, deck) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                deck.getOrNull(page)?.id?.let { onPageChanged(it) }
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            }
    }

    LaunchedEffect(deck, initialId) {
        val idx = deck.indexOfFirst { it.id == initialId }.takeIf { it >= 0 } ?: return@LaunchedEffect
        if (pagerState.currentPage != idx) pagerState.scrollToPage(idx)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF05080F))
    ) {
        // TOP ONLY: catalog switcher + tiny random pulse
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
                            Text(
                                list.shortLabel,
                                style = MaterialTheme.typography.labelMedium
                            )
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
                atRandomStart = randomMode && page <= 0,
                atRandomEnd = randomMode && page >= deck.lastIndex,
                onRandomEdgeNext = onRandomNext,
                onRandomEdgeBack = onRandomBack,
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
    atRandomStart: Boolean,
    atRandomEnd: Boolean,
    onRandomEdgeNext: (() -> Unit)?,
    onRandomEdgeBack: (() -> Unit)?,
    verticalSwipe: ((Int) -> Unit)?
) {
    var dragAcc by remember { mutableStateOf(Offset.Zero) }
    val sigil = ZodiacStyle.natureSigil(item.natureText, item.symbol)
    val glyph = ZodiacStyle.glyph(item.sign)
    val fullTeaser = item.interpretation ?: item.interpretationNote ?: item.positionLabel
    val teaser = fullTeaser.take(110).let { if (fullTeaser.length > 110) "$it…" else it }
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
            .pointerInput(item.id, atRandomStart, atRandomEnd) {
                detectDragGestures(
                    onDragEnd = {
                        val dy = dragAcc.y
                        val dx = dragAcc.x
                        dragAcc = Offset.Zero
                        if (verticalSwipe != null && abs(dy) > abs(dx) && abs(dy) > 90f) {
                            verticalSwipe(if (dy < 0) +1 else -1)
                        } else if (abs(dx) > abs(dy) && abs(dx) > 100f) {
                            // At random history edges, load next/prev pick
                            if (dx < 0 && atRandomEnd) onRandomEdgeNext?.invoke()
                            if (dx > 0 && atRandomStart) onRandomEdgeBack?.invoke()
                        }
                    },
                    onDragCancel = { dragAcc = Offset.Zero },
                    onDrag = { change, a ->
                        dragAcc += a
                        // Consume only clearly-vertical moves so HorizontalPager keeps ↔
                        if (verticalSwipe != null &&
                            abs(dragAcc.y) > abs(dragAcc.x) * 1.35f &&
                            abs(dragAcc.y) > 28f
                        ) {
                            change.consume()
                        }
                    }
                )
            }
            .clickable(role = Role.Button, onClick = onOpenDetails)
    ) {
        // Soft mystic wash behind frame
        CardBackground(
            starId = item.id.takeIf { item.contentType == ContentType.fixed_star },
            preloadIds = preloadIds,
            modifier = Modifier.fillMaxSize()
        )

        OrnateCardFrame(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 34.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top: left glyph · number badge · right glyph
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = sigil,
                    color = CosmoGold,
                    fontSize = 28.sp,
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.Center
                )
                NumberBadge(cardNumber)
                Text(
                    text = glyph,
                    color = CosmoGold,
                    fontSize = 28.sp,
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Central illustration panel
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, CosmoGold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            ) {
                CardBackground(
                    starId = item.id.takeIf { item.contentType == ContentType.fixed_star },
                    preloadIds = emptyList(),
                    modifier = Modifier.fillMaxSize()
                )
                // Gentle vignette so art reads as a panel
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color.Transparent, Color(0x6605080F)),
                                radius = 700f
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Big gold title
            Text(
                text = item.nameTr.uppercase(),
                color = CosmoGold,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 36.sp,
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
                    color = NeonCyan.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Short body / hap info
            Text(
                text = teaser,
                color = TextPrimary.copy(alpha = 0.88f),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun NumberBadge(number: Int) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .background(
                Brush.radialGradient(listOf(Color(0xFF3A2E10), Color(0xFF1A1408))),
                CircleShape
            )
            .border(2.dp, CosmoGold, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number.toString(),
            color = CosmoGold,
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
