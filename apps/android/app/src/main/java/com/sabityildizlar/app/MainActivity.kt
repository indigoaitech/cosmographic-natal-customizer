package com.sabityildizlar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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
                SabitYildizlarApp(catalog, prefs, transit)
            }
        }
    }
}

@Composable
private fun SabitYildizlarApp(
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
    val forceTips = remember { mutableStateOf(false) }

    val listId = storedListId ?: catalog.defaultListId()
    val lists = remember { catalog.learningLists() }
    val listDef = catalog.listById(listId)

    val context = androidx.compose.ui.platform.LocalContext.current
    val tts = remember { StarTtsController(context) }
    var speaking by remember { mutableStateOf(false) }
    var ttsMessage by remember { mutableStateOf<String?>(null) }
    var fromRandom by remember { mutableStateOf(false) }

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

    val counts = remember(listId) { catalog.countsBySign(listId) }
    val daily = remember(listId) { catalog.dailyLearningCards(listId) }
    val settings = remember(listId) { catalog.settingsSummary(listId) }
    val about = remember { catalog.about() }
    val banner = remember(listId) { catalog.listStatusBanner(listId) }
    val itemCount = remember(listId) { catalog.itemsForList(listId).size }
    val showTips = (!tipsDismissed) || forceTips.value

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
                onDismissTips = {
                    forceTips.value = false
                    scope.launch { prefs.setTipsDismissed(true) }
                },
                onShowTips = { forceTips.value = true },
                onOpenItem = {
                    fromRandom = false
                    tts.stop()
                    nav.navigate("item/$it")
                },
                onExplore = { tts.stop(); nav.navigate("explore") },
                onRandom = {
                    fromRandom = true
                    tts.stop()
                    catalog.randomItem(listId)?.let { nav.navigate("item/${it.id}") }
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
                    val list = catalog.search(listId, q, if (listDef?.contentType == ContentType.nakshatra) null else sign)
                    if (sortName) catalog.sortedByName(list) else list
                },
                onOpenItem = { fromRandom = false; tts.stop(); nav.navigate("item/$it") },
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
                epochNote = "Sistem: ${listDef?.zodiacSystem ?: "?"} · Epoch: ${listDef?.defaultEpoch ?: "?"}. Dereceler tarihsiz sabit değildir.",
                onOpenItem = { fromRandom = false; tts.stop(); nav.navigate("item/$it") },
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
                onOpenItem = { fromRandom = false; tts.stop(); nav.navigate("item/$it") },
                onBack = { tts.stop(); nav.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(settings = settings, onBack = { tts.stop(); nav.popBackStack() })
        }
        composable("about") {
            AboutScreen(about = about, onBack = { tts.stop(); nav.popBackStack() })
        }
        composable(
            route = "item/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("id")
            val item = id?.let {
                catalog.findById(it)?.copy(inCurrentList = catalog.isInList(it, listId))
            }
            StarDetailScreen(
                item = item,
                isFavorite = id != null && id in favorites,
                isLearned = id != null && id in learned,
                isSpeaking = speaking,
                ttsMessage = ttsMessage,
                onToggleFavorite = { id?.let { scope.launch { prefs.toggleFavorite(it) } } },
                onToggleLearned = { id?.let { scope.launch { prefs.toggleLearned(it) } } },
                onListen = {
                    val text = item?.listenText ?: item?.interpretation ?: "Bu kart için okunacak metin yok."
                    tts.speak(text)
                },
                onStop = { tts.stop() },
                onAnotherRandom = if (fromRandom) {
                    {
                        catalog.randomItem(listId)?.let {
                            nav.navigate("item/${it.id}") {
                                popUpTo("item/{id}") { inclusive = true }
                            }
                        }
                    }
                } else null,
                onBack = { tts.stop(); nav.popBackStack() }
            )
        }
    }
}
