package com.sabityildizlar.app.ui.screens

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sabityildizlar.app.R
import com.sabityildizlar.app.data.CardFilter
import com.sabityildizlar.app.domain.ContentType
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.domain.ZodiacSign
import com.sabityildizlar.app.ui.components.CardBackground
import com.sabityildizlar.app.ui.components.GestureCoachOverlay
import com.sabityildizlar.app.ui.components.ZodiacStyle
import com.sabityildizlar.app.ui.theme.CosmoGold
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonMint
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StarDetailScreen(
    deck: List<LearningItem>,
    initialId: String?,
    favorites: Set<String>,
    learned: Set<String>,
    cardFilter: CardFilter,
    randomMode: Boolean = false,
    showCoach: Boolean = false,
    onFilterChange: (CardFilter) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleLearned: (String) -> Unit,
    onPageChanged: (String) -> Unit,
    onOpenDetails: (String) -> Unit,
    onRandomNext: (() -> Unit)? = null,
    onRandomBack: (() -> Unit)? = null,
    onExitRandom: (() -> Unit)? = null,
    onDismissCoach: () -> Unit,
    onBack: () -> Unit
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
                .padding(24.dp)
        ) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.back), color = NeonCyan) }
            Text(
                stringResource(R.string.filter_empty),
                color = TextMuted,
                modifier = Modifier.align(Alignment.Center)
            )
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

    // Keep pager in sync if filter/deck rebuilds around current id
    LaunchedEffect(deck, initialId) {
        val idx = deck.indexOfFirst { it.id == initialId }.takeIf { it >= 0 } ?: return@LaunchedEffect
        if (pagerState.currentPage != idx) pagerState.scrollToPage(idx)
    }

    var signMenuOpen by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            key = { deck[it].id },
            userScrollEnabled = true
        ) { page ->
            val item = deck[page]
            val preload = listOfNotNull(
                deck.getOrNull(page - 1)?.id,
                deck.getOrNull(page + 1)?.id
            )
            CardFacePage(
                item = item,
                isFavorite = item.id in favorites,
                isLearned = item.id in learned,
                randomMode = randomMode,
                preloadIds = preload,
                onOpenDetails = { onOpenDetails(item.id) },
                onToggleFavorite = { onToggleFavorite(item.id) },
                onToggleLearned = { onToggleLearned(item.id) },
                verticalSwipe = if (!randomMode) {
                    { deltaSign ->
                        val target = neighborSignIndex(deck, page, deltaSign)
                        if (target != null) scope.launch { pagerState.animateScrollToPage(target) }
                    }
                } else null
            )
        }

        // Top chrome
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            val page = pagerState.currentPage
            val (signName, signPos, signTotal) = signProgressLocal(deck, page)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text(stringResource(R.string.back), color = NeonCyan)
                }
                Spacer(modifier = Modifier.weight(1f))
                if (randomMode) {
                    Text(
                        stringResource(R.string.mode_random),
                        color = CosmoGold,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    onExitRandom?.let { exit ->
                        TextButton(onClick = exit) {
                            Text(stringResource(R.string.mode_sequential), color = NeonCyan)
                        }
                    }
                }
                Text(
                    stringResource(R.string.position_indicator, page + 1, deck.size),
                    color = TextPrimary.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Text(
                text = when {
                    randomMode -> stringResource(R.string.random_progress_hint)
                    signName != null && signTotal > 0 -> stringResource(
                        R.string.sign_progress,
                        localizedSignName(ZodiacSign.entries.find { it.name == signName }),
                        signPos,
                        signTotal
                    )
                    else -> stringResource(R.string.unplaced_section)
                },
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 12.dp, bottom = 4.dp)
            )

            if (!randomMode) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    FilterChipCompact(stringResource(R.string.filter_all), cardFilter == CardFilter.ALL) {
                        onFilterChange(CardFilter.ALL)
                    }
                    FilterChipCompact(stringResource(R.string.filter_favorites), cardFilter == CardFilter.FAVORITES) {
                        onFilterChange(CardFilter.FAVORITES)
                    }
                    FilterChipCompact(stringResource(R.string.filter_learned), cardFilter == CardFilter.LEARNED) {
                        onFilterChange(CardFilter.LEARNED)
                    }
                    Box {
                        TextButton(onClick = { signMenuOpen = true }) {
                            Icon(Icons.Outlined.Menu, contentDescription = stringResource(R.string.cd_sign_jump), tint = CosmoGold)
                            Text(stringResource(R.string.jump_sign), color = CosmoGold, modifier = Modifier.padding(start = 4.dp))
                        }
                        DropdownMenu(expanded = signMenuOpen, onDismissRequest = { signMenuOpen = false }) {
                            ZodiacSign.entries.forEach { sign ->
                                val target = deck.indexOfFirst { it.sign == sign }
                                DropdownMenuItem(
                                    text = { Text(localizedSignName(sign) + if (target < 0) " —" else "") },
                                    enabled = target >= 0,
                                    onClick = {
                                        signMenuOpen = false
                                        if (target >= 0) scope.launch { pagerState.animateScrollToPage(target) }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Visible prev/next for gesture-averse users
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = {
                    if (randomMode) {
                        if (pagerState.currentPage > 0) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        } else {
                            onRandomBack?.invoke()
                        }
                    } else {
                        scope.launch {
                            val p = (pagerState.currentPage - 1).mod(deck.size)
                            pagerState.animateScrollToPage(p)
                        }
                    }
                }
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_prev),
                    tint = NeonCyan
                )
            }
            Text(
                if (randomMode) stringResource(R.string.swipe_hint_random)
                else stringResource(R.string.swipe_hint_short),
                color = TextMuted.copy(alpha = 0.75f),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            IconButton(
                onClick = {
                    if (randomMode) {
                        if (pagerState.currentPage < deck.lastIndex) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            onRandomNext?.invoke()
                        }
                    } else {
                        scope.launch {
                            val p = (pagerState.currentPage + 1).mod(deck.size)
                            pagerState.animateScrollToPage(p)
                        }
                    }
                }
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.cd_next),
                    tint = NeonCyan
                )
            }
        }

        if (showCoach) {
            GestureCoachOverlay(randomMode = randomMode, onDismiss = onDismissCoach)
        }
    }
}

@Composable
private fun CardFacePage(
    item: LearningItem,
    isFavorite: Boolean,
    isLearned: Boolean,
    randomMode: Boolean,
    preloadIds: List<String>,
    onOpenDetails: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleLearned: () -> Unit,
    verticalSwipe: ((Int) -> Unit)?
) {
    var dragAcc by remember { mutableStateOf(Offset.Zero) }
    val cdOpen = stringResource(R.string.cd_open_details)
    val cdPrev = stringResource(R.string.cd_prev)
    val cdNext = stringResource(R.string.cd_next)
    val cardCd = stringResource(R.string.cd_card_face, item.nameTr)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics(mergeDescendants = false) {
                contentDescription = cardCd
                customActions = listOf(
                    CustomAccessibilityAction(cdOpen) { onOpenDetails(); true },
                    CustomAccessibilityAction(cdPrev) { true },
                    CustomAccessibilityAction(cdNext) { true }
                )
            }
            .then(
                if (verticalSwipe != null) {
                    Modifier.pointerInput(item.id) {
                        detectDragGestures(
                            onDragEnd = {
                                val dy = dragAcc.y
                                val dx = dragAcc.x
                                dragAcc = Offset.Zero
                                if (abs(dy) > abs(dx) && abs(dy) > 90f) {
                                    verticalSwipe(if (dy < 0) +1 else -1)
                                }
                            },
                            onDragCancel = { dragAcc = Offset.Zero },
                            onDrag = { c, a -> c.consume(); dragAcc += a }
                        )
                    }
                } else Modifier
            )
            .clickable(role = Role.Button) { onOpenDetails() }
    ) {
        CardBackground(
            starId = item.id.takeIf { item.contentType == ContentType.fixed_star },
            preloadIds = preloadIds
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(top = 108.dp, bottom = 56.dp)
        ) {
            Spacer(modifier = Modifier.weight(0.12f))

            val sigil = ZodiacStyle.natureSigil(item.natureText, item.symbol)
            val glyph = ZodiacStyle.glyph(item.sign)
            val element = ZodiacStyle.element(item.sign)

            Text(
                text = sigil,
                color = CosmoGold,
                fontSize = 56.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.nameTr,
                color = TextPrimary,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 44.sp,
                    lineHeight = 48.sp,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().semantics { heading() }
            )
            Text(
                text = item.nameAlt,
                color = NeonCyan.copy(alpha = 0.9f),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(glyph, color = CosmoGold, fontSize = 48.sp, modifier = Modifier.padding(end = 12.dp))
                Column {
                    Text(
                        item.sign?.let { localizedSignName(it) } ?: stringResource(R.string.unplaced_sign),
                        color = TextPrimary,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp)
                    )
                    element?.let {
                        Text(stringResource(it.labelRes), color = NeonMint, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            // Favorite / learned on-card (compact)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (isFavorite) CosmoGold else TextMuted
                    )
                }
                IconButton(onClick = onToggleLearned) {
                    Icon(
                        if (isLearned) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = stringResource(R.string.cd_learned),
                        tint = if (isLearned) NeonMint else TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.28f))

            val teaser = item.interpretation ?: item.interpretationNote ?: item.positionLabel
            Text(
                text = teaser.take(90) + if (teaser.length > 90) "…" else "",
                color = TextMuted.copy(alpha = 0.75f),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            TapHintGlow(
                label = stringResource(R.string.tap_for_details),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun FilterChipCompact(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = CosmoGold.copy(alpha = 0.28f),
            labelColor = TextPrimary
        )
    )
}

@Composable
private fun TapHintGlow(label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .shadow(10.dp, CircleShape, ambientColor = CosmoGold.copy(alpha = 0.4f), spotColor = NeonCyan.copy(alpha = 0.35f))
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(CosmoGold.copy(alpha = 0.22f), NeonCyan.copy(alpha = 0.08f), Color.Transparent)
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .border(1.dp, CosmoGold.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(7.dp).background(CosmoGold.copy(alpha = 0.85f), CircleShape))
            Text(label, color = TextPrimary.copy(alpha = 0.88f), style = MaterialTheme.typography.labelMedium)
        }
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

private fun signProgressLocal(deck: List<LearningItem>, index: Int): Triple<String?, Int, Int> {
    if (deck.isEmpty() || index !in deck.indices) return Triple(null, 0, 0)
    val sign = deck[index].sign
    val inSign = deck.withIndex().filter { it.value.sign == sign }
    val pos = inSign.indexOfFirst { it.index == index }.let { if (it < 0) 0 else it + 1 }
    return Triple(sign?.name, pos, inSign.size)
}

@Composable
private fun localizedSignName(sign: ZodiacSign?): String {
    if (sign == null) return stringResource(R.string.unplaced_sign)
    return stringResource(
        when (sign) {
            ZodiacSign.Aries -> R.string.sign_aries
            ZodiacSign.Taurus -> R.string.sign_taurus
            ZodiacSign.Gemini -> R.string.sign_gemini
            ZodiacSign.Cancer -> R.string.sign_cancer
            ZodiacSign.Leo -> R.string.sign_leo
            ZodiacSign.Virgo -> R.string.sign_virgo
            ZodiacSign.Libra -> R.string.sign_libra
            ZodiacSign.Scorpio -> R.string.sign_scorpio
            ZodiacSign.Sagittarius -> R.string.sign_sagittarius
            ZodiacSign.Capricorn -> R.string.sign_capricorn
            ZodiacSign.Aquarius -> R.string.sign_aquarius
            ZodiacSign.Pisces -> R.string.sign_pisces
        }
    )
}
