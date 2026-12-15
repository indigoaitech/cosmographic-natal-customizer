package com.sabityildizlar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sabityildizlar.app.data.AppLanguage
import com.sabityildizlar.app.data.CardBrowseMode
import com.sabityildizlar.app.data.CardFilter
import com.sabityildizlar.app.data.CatalogRepository
import com.sabityildizlar.app.data.UserPreferencesStore
import com.sabityildizlar.app.domain.ContentType
import com.sabityildizlar.app.transit.NullDailyTransitProvider
import com.sabityildizlar.app.tts.StarTtsController
import com.sabityildizlar.app.ui.screens.AboutScreen
import com.sabityildizlar.app.ui.screens.CatalogScreen
import com.sabityildizlar.app.ui.screens.FavoritesScreen
import com.sabityildizlar.app.ui.screens.HomeScreen
import com.sabityildizlar.app.ui.screens.SettingsScreen
import com.sabityildizlar.app.ui.screens.SignExploreScreen
import com.sabityildizlar.app.ui.screens.StarDetailScreen
import com.sabityildizlar.app.ui.screens.StarDetailsPageScreen
import com.sabityildizlar.app.ui.theme.SabitYildizlarTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val catalog = CatalogRepository(applicationContext)
        val prefs = UserPreferencesStore(applicationContext)
        val transit = NullDailyTransitProvider()
        setContent {
            SabitYildizlarTheme {
                SabitYildizlarApp(this, catalog, prefs, transit)
            }
        }
    }
}

@Composable
private fun SabitYildizlarApp(
    activity: ComponentActivity,
    catalog: CatalogRepository,
    prefs: UserPreferencesStore,
    transitProvider: NullDailyTransitProvider
) {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    val favorites by prefs.favorites.collectAsState(initial = emptySet())
    val learned by prefs.learned.collectAsState(initial = emptySet())
    val storedListId by prefs.learningListId.collectAsState(initial = null)
    val tipsDismissed by prefs.tipsDismissed.collectAsState(initial = false)
    val languagePref by prefs.languagePref.collectAsState(initial = AppLanguage.SYSTEM)
    val coachDismissed by prefs.gestureCoachDismissed.collectAsState(initial = false)
    val lastCardId by prefs.lastCardId.collectAsState(initial = null)
    val lastBrowseMode by prefs.lastBrowseMode.collectAsState(initial = CardBrowseMode.BROWSE)
    val cardFilter by prefs.cardFilter.collectAsState(initial = CardFilter.ALL)
    val forceTips = remember { mutableStateOf(false) }
    val forceCoach = remember { mutableStateOf(false) }
    val context = LocalContext.current

    val effectiveLang = remember(languagePref, context) {
        AppLanguage.effectiveCode(languagePref, context)
    }

    LaunchedEffect(languagePref) {
        AppLanguage.applyAppLocales(languagePref)
        catalog.setLanguageCode(AppLanguage.effectiveCode(languagePref, activity))
    }

    val listId = storedListId ?: catalog.defaultListId()
    catalog.setLanguageCode(effectiveLang)
    val lists = remember(effectiveLang) { catalog.learningLists() }
    val listDef = remember(listId, effectiveLang) { catalog.listById(listId) }

    val tts = remember { StarTtsController(context) }
    var speaking by remember { mutableStateOf(false) }
    var ttsMessage by remember { mutableStateOf<String?>(null) }
    var fromRandom by remember { mutableStateOf(false) }
    val randomHistory = remember { mutableStateListOf<String>() }

    LaunchedEffect(effectiveLang) { tts.setLanguageCode(effectiveLang) }

    DisposableEffect(tts) {
        tts.onSpeakingChanged = { speaking = it }
        tts.onAvailabilityMessage = { ttsMessage = it }
        onDispose { tts.shutdown() }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, tts) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) tts.stop()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val counts = remember(listId, effectiveLang) { catalog.countsBySign(listId) }
    val daily = remember(listId, effectiveLang) { catalog.dailyLearningCards(listId) }
    val settings = remember(listId, effectiveLang) { catalog.settingsSummary(listId) }
    val about = remember(effectiveLang) { catalog.about() }
    val banner = remember(listId, effectiveLang) { catalog.listStatusBanner(listId) }
    val itemCount = remember(listId, effectiveLang) { catalog.itemsForList(listId).size }
    val showTips = (!tipsDismissed) || forceTips.value
    val showCoach = (!coachDismissed) || forceCoach.value
    val noListen = stringResource(R.string.no_listen_text)
    val epochNote = stringResource(
        R.string.epoch_note,
        listDef?.zodiacSystem ?: "?",
        listDef?.defaultEpoch ?: "?"
    )

    val deck = remember(listId, effectiveLang, cardFilter, favorites, learned) {
        catalog.filteredCardDeck(listId, cardFilter, favorites, learned)
    }

    fun openItem(id: String, random: Boolean) {
        fromRandom = random
        if (!random) randomHistory.clear()
        tts.stop()
        scope.launch {
            prefs.setLastCardSession(
                id,
                if (random) CardBrowseMode.RANDOM else CardBrowseMode.BROWSE
            )
        }
        nav.navigate("item/$id")
    }

    fun replaceItem(id: String) {
        tts.stop()
        scope.launch {
            prefs.setLastCardSession(
                id,
                if (fromRandom) CardBrowseMode.RANDOM else CardBrowseMode.BROWSE
            )
        }
        nav.navigate("item/$id") {
            popUpTo("item/{id}") { inclusive = true }
        }
    }

    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                lists = lists,
                selectedListId = listId,
                onSelectList = { id -> scope.launch { prefs.setLearningListId(id) } },
                listBanner = banner,
                dailyCards = daily,
                transit = transitProvider.currentTransit(),
                itemCount = itemCount,
                showTips = showTips,
                tips = about.howToTips,
                lastCardId = lastCardId,
                onResumeLast = {
                    lastCardId?.let { id ->
                        openItem(id, random = lastBrowseMode == CardBrowseMode.RANDOM)
                    }
                },
                onDismissTips = {
                    forceTips.value = false
                    scope.launch { prefs.setTipsDismissed(true) }
                },
                onShowTips = { forceTips.value = true },
                onOpenItem = { openItem(it, random = false) },
                onBrowseCards = {
                    // Deterministic start: first ordered Aries placement (not last-session).
                    fromRandom = false
                    randomHistory.clear()
                    catalog.firstAriesCardId(listId)?.let { openItem(it, random = false) }
                },
                onExplore = { tts.stop(); nav.navigate("explore") },
                onRandom = {
                    fromRandom = true
                    randomHistory.clear()
                    tts.stop()
                    catalog.randomItem(listId)?.let {
                        randomHistory.add(it.id)
                        scope.launch { prefs.setLastCardSession(it.id, CardBrowseMode.RANDOM) }
                        nav.navigate("item/${it.id}")
                    }
                },
                onCatalog = { tts.stop(); nav.navigate("catalog") },
                onFavorites = { tts.stop(); nav.navigate("favorites") },
                onAbout = { tts.stop(); nav.navigate("about") },
                onSettings = { tts.stop(); nav.navigate("settings") }
            )
        }
        composable("catalog") {
            CatalogScreen(
                listDef = listDef,
                counts = counts,
                queryProvider = { q, sign, sortName ->
                    val list = catalog.search(
                        listId,
                        q,
                        if (listDef?.contentType == ContentType.nakshatra) null else sign
                    )
                    if (sortName) catalog.sortedByName(list) else list
                },
                onOpenItem = { openItem(it, random = false) },
                onBack = { tts.stop(); nav.popBackStack() }
            )
        }
        composable("explore") {
            SignExploreScreen(
                listDef = listDef,
                counts = counts,
                starsFor = { catalog.starsForSign(listId, it) },
                nakshatras = catalog.nakshatras(
                    if (listDef?.contentType == ContentType.comparative) "vedik-naksatra" else listId
                ),
                epochNote = epochNote,
                onOpenItem = { openItem(it, random = false) },
                onBack = { tts.stop(); nav.popBackStack() }
            )
        }
        composable("favorites") {
            FavoritesScreen(
                favorites = favorites.mapNotNull { id ->
                    catalog.findById(id, listId)?.copy(inCurrentList = catalog.isInList(id, listId))
                },
                learned = learned.mapNotNull { id ->
                    catalog.findById(id, listId)?.copy(inCurrentList = catalog.isInList(id, listId))
                },
                onOpenItem = { openItem(it, random = false) },
                onBack = { tts.stop(); nav.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                settings = settings,
                language = languagePref,
                onLanguageChange = { lang ->
                    scope.launch {
                        prefs.setLanguage(lang)
                        AppLanguage.applyAppLocales(lang)
                        activity.recreate()
                    }
                },
                onShowGestureCoach = {
                    forceCoach.value = true
                    scope.launch { prefs.setGestureCoachDismissed(false) }
                    val id = catalog.firstAriesCardId(listId)
                    if (id != null) openItem(id, random = false)
                    else nav.popBackStack()
                },
                onBack = { tts.stop(); nav.popBackStack() }
            )
        }
        composable("about") {
            AboutScreen(about = about, onBack = { tts.stop(); nav.popBackStack() })
        }
        composable(
            route = "item/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("id")
            val activeDeck = if (fromRandom) {
                randomHistory.mapNotNull { hid ->
                    catalog.findById(hid, listId)
                }.ifEmpty {
                    catalog.cardDeck(listId).take(1)
                }
            } else deck.ifEmpty { catalog.cardDeck(listId) }

            StarDetailScreen(
                deck = activeDeck,
                initialId = id,
                favorites = favorites,
                learned = learned,
                cardFilter = if (fromRandom) CardFilter.ALL else cardFilter,
                randomMode = fromRandom,
                showCoach = showCoach,
                onFilterChange = { f ->
                    scope.launch { prefs.setCardFilter(f) }
                },
                onToggleFavorite = { starId -> scope.launch { prefs.toggleFavorite(starId) } },
                onToggleLearned = { starId -> scope.launch { prefs.toggleLearned(starId) } },
                onPageChanged = { starId ->
                    scope.launch {
                        prefs.setLastCardSession(
                            starId,
                            if (fromRandom) CardBrowseMode.RANDOM else CardBrowseMode.BROWSE
                        )
                    }
                },
                onOpenDetails = { starId ->
                    tts.stop()
                    nav.navigate("item/$starId/details")
                },
                onRandomNext = if (fromRandom) {
                    {
                        catalog.randomItem(listId, avoidIds = randomHistory.takeLast(8))?.let { next ->
                            randomHistory.add(next.id)
                            replaceItem(next.id)
                        }
                    }
                } else null,
                onRandomBack = if (fromRandom) {
                    {
                        if (randomHistory.size > 1) {
                            // Move to previous history card without dropping the chain
                            val prev = randomHistory[randomHistory.lastIndex - 1]
                            replaceItem(prev)
                        }
                    }
                } else null,
                onExitRandom = if (fromRandom) {
                    {
                        fromRandom = false
                        randomHistory.clear()
                        catalog.firstAriesCardId(listId)?.let { openItem(it, random = false) }
                    }
                } else null,
                onDismissCoach = {
                    forceCoach.value = false
                    scope.launch { prefs.setGestureCoachDismissed(true) }
                },
                onBack = {
                    tts.stop()
                    fromRandom = false
                    randomHistory.clear()
                    nav.popBackStack()
                }
            )
        }
        composable(
            route = "item/{id}/details",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("id")
            val item = id?.let {
                catalog.findById(it)?.copy(inCurrentList = catalog.isInList(it, listId))
            }
            StarDetailsPageScreen(
                item = item,
                isFavorite = id != null && id in favorites,
                isLearned = id != null && id in learned,
                isSpeaking = speaking,
                ttsMessage = ttsMessage,
                onToggleFavorite = { id?.let { scope.launch { prefs.toggleFavorite(it) } } },
                onToggleLearned = { id?.let { scope.launch { prefs.toggleLearned(it) } } },
                onListen = {
                    val text = item?.listenText ?: item?.interpretation ?: noListen
                    tts.speak(text)
                },
                onStop = { tts.stop() },
                onBack = { tts.stop(); nav.popBackStack() }
            )
        }
    }
}
