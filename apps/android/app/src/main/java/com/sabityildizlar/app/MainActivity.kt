package com.sabityildizlar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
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
import com.sabityildizlar.app.data.WikipediaCache
import com.sabityildizlar.app.tts.StarTtsController
import com.sabityildizlar.app.ui.components.CosmographicSplashHost
import com.sabityildizlar.app.ui.screens.AboutScreen
import com.sabityildizlar.app.ui.screens.StarDetailScreen
import com.sabityildizlar.app.ui.screens.StarDetailsPageScreen
import com.sabityildizlar.app.ui.theme.SabitYildizlarTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Android 12+ system splash → hands off to Compose full-bleed splash.
        val splash = installSplashScreen()
        var keepSystemSplash = true
        splash.setKeepOnScreenCondition { keepSystemSplash }

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val catalog = CatalogRepository(applicationContext)
        val prefs = UserPreferencesStore(applicationContext)
        val wikipedia = WikipediaCache(applicationContext)
        setContent {
            // Drop system splash as soon as Compose is composing — Compose overlay takes over.
            LaunchedEffect(Unit) { keepSystemSplash = false }

            SabitYildizlarTheme {
                SabitYildizlarApp(this, catalog, prefs, wikipedia)
            }
        }
    }
}

@Composable
private fun SabitYildizlarApp(
    activity: ComponentActivity,
    catalog: CatalogRepository,
    prefs: UserPreferencesStore,
    wikipedia: WikipediaCache
) {
    val nav = rememberNavController()
    val scope = rememberCoroutineScope()
    val favorites by prefs.favorites.collectAsState(initial = emptySet())
    val learned by prefs.learned.collectAsState(initial = emptySet())
    val storedListId by prefs.learningListId.collectAsState(initial = null)
    val languagePref by prefs.languagePref.collectAsState(initial = AppLanguage.SYSTEM)

    val effectiveLang = remember(languagePref) {
        AppLanguage.effectiveCode(languagePref, activity)
    }

    LaunchedEffect(languagePref) {
        AppLanguage.applyAppLocales(languagePref)
        catalog.setLanguageCode(AppLanguage.effectiveCode(languagePref, activity))
    }

    val listId = storedListId ?: catalog.defaultListId()
    catalog.setLanguageCode(effectiveLang)
    val lists = remember(effectiveLang) { catalog.learningLists() }

    val tts = remember { StarTtsController(activity) }
    var speaking by remember { mutableStateOf(false) }
    var ttsMessage by remember { mutableStateOf<String?>(null) }
    var randomMode by remember { mutableStateOf(false) }
    val randomHistory = remember { mutableStateListOf<String>() }
    var currentCardId by remember {
        mutableStateOf(catalog.firstAriesCardId(listId) ?: catalog.cardDeck(listId).firstOrNull()?.id)
    }
    var mainReady by remember { mutableStateOf(false) }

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

    val noListen = stringResource(R.string.no_listen_text)

    val sequentialDeck = remember(listId, effectiveLang) {
        catalog.filteredCardDeck(listId, CardFilter.ALL, emptySet(), emptySet())
            .ifEmpty { catalog.cardDeck(listId) }
    }

    // Always land on first Aries card when list changes (deterministic launch rule).
    LaunchedEffect(listId, effectiveLang) {
        randomMode = false
        randomHistory.clear()
        val first = catalog.firstAriesCardId(listId) ?: sequentialDeck.firstOrNull()?.id
        currentCardId = first
        first?.let { prefs.setLastCardSession(it, CardBrowseMode.BROWSE) }
        mainReady = first != null || sequentialDeck.isNotEmpty()
    }

    fun activeDeck() = if (randomMode) {
        randomHistory.mapNotNull { catalog.findById(it, listId) }
            .ifEmpty { sequentialDeck.take(1) }
    } else sequentialDeck

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(navController = nav, startDestination = "cards") {
            composable("cards") {
                val deck = activeDeck()
                val initial = currentCardId ?: deck.firstOrNull()?.id
                StarDetailScreen(
                    deck = deck,
                    initialId = initial,
                    lists = lists,
                    selectedListId = listId,
                    randomMode = randomMode,
                    onSelectList = { id ->
                        scope.launch { prefs.setLearningListId(id) }
                    },
                    onPageChanged = { starId ->
                        currentCardId = starId
                        scope.launch {
                            prefs.setLastCardSession(
                                starId,
                                if (randomMode) CardBrowseMode.RANDOM else CardBrowseMode.BROWSE
                            )
                        }
                    },
                    onOpenDetails = { starId ->
                        tts.stop()
                        nav.navigate("item/$starId/details")
                    },
                    onToggleRandom = {
                        if (randomMode) {
                            randomMode = false
                            randomHistory.clear()
                            currentCardId = catalog.firstAriesCardId(listId) ?: sequentialDeck.firstOrNull()?.id
                        } else {
                            randomMode = true
                            randomHistory.clear()
                            catalog.randomItem(listId)?.let {
                                randomHistory.add(it.id)
                                currentCardId = it.id
                            }
                            // Prefetch one ahead so ↔ works immediately (pager needs ≥2 pages).
                            catalog.randomItem(listId, avoidIds = randomHistory.takeLast(8))?.let { next ->
                                if (next.id !in randomHistory) randomHistory.add(next.id)
                            }
                        }
                    },
                    onRandomPrefetch = {
                        catalog.randomItem(listId, avoidIds = randomHistory.takeLast(8))?.let { next ->
                            if (next.id !in randomHistory) randomHistory.add(next.id)
                        }
                    },
                    onAbout = {
                        tts.stop()
                        nav.navigate("about")
                    }
                )
            }
            composable("about") {
                AboutScreen(
                    about = catalog.about(),
                    onBack = { nav.popBackStack() }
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
                val wiki = id?.let { wikipedia.summaryFor(it, effectiveLang) }
                StarDetailsPageScreen(
                    item = item,
                    isFavorite = id != null && id in favorites,
                    isLearned = id != null && id in learned,
                    isSpeaking = speaking,
                    ttsMessage = ttsMessage,
                    wikipedia = wiki,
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

        CosmographicSplashHost(
            mainReady = mainReady,
            minDisplayMs = 1800L,
            fadeMs = 550
        )
    }
}
