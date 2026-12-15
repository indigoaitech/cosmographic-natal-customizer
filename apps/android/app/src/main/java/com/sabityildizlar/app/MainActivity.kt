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
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sabityildizlar.app.data.CatalogRepository
import com.sabityildizlar.app.data.UserPreferencesStore
import com.sabityildizlar.app.transit.NullDailyTransitProvider
import com.sabityildizlar.app.tts.StarTtsController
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
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                tts.stop()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val counts = remember { catalog.countsBySign() }
    val daily = remember { catalog.dailyLearningCards() }
    val settings = remember { catalog.settingsSummary() }

    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                dailyCards = daily,
                transit = transitProvider.currentTransit(),
                coreCount = settings.coreCount,
                onOpenStar = {
                    fromRandom = false
                    tts.stop()
                    nav.navigate("star/$it")
                },
                onExploreBySign = {
                    tts.stop()
                    nav.navigate("signs")
                },
                onRandom = {
                    fromRandom = true
                    tts.stop()
                    catalog.randomStar()?.let { nav.navigate("star/${it.record.id}") }
                },
                onCatalog = {
                    tts.stop()
                    nav.navigate("catalog")
                },
                onFavorites = {
                    tts.stop()
                    nav.navigate("favorites")
                },
                onSettings = {
                    tts.stop()
                    nav.navigate("settings")
                }
            )
        }
        composable("catalog") {
            CatalogScreen(
                counts = counts,
                queryProvider = { q, sign, sortName ->
                    val list = catalog.search(q, sign)
                    if (sortName) catalog.sortedByName(list) else list
                },
                onOpenStar = {
                    fromRandom = false
                    tts.stop()
                    nav.navigate("star/$it")
                },
                onBack = {
                    tts.stop()
                    nav.popBackStack()
                }
            )
        }
        composable("signs") {
            SignExploreScreen(
                counts = counts,
                starsFor = { catalog.starsForSign(it) },
                onOpenStar = {
                    fromRandom = false
                    tts.stop()
                    nav.navigate("star/$it")
                },
                onBack = {
                    tts.stop()
                    nav.popBackStack()
                }
            )
        }
        composable("favorites") {
            FavoritesScreen(
                favorites = favorites.mapNotNull { catalog.findById(it) },
                learned = learned.mapNotNull { catalog.findById(it) },
                onOpenStar = {
                    fromRandom = false
                    tts.stop()
                    nav.navigate("star/$it")
                },
                onBack = {
                    tts.stop()
                    nav.popBackStack()
                }
            )
        }
        composable("settings") {
            SettingsScreen(settings = settings, onBack = {
                tts.stop()
                nav.popBackStack()
            })
        }
        composable(
            route = "star/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("id")
            val star = id?.let { catalog.findById(it) }
            StarDetailScreen(
                star = star,
                isFavorite = id != null && id in favorites,
                isLearned = id != null && id in learned,
                isSpeaking = speaking,
                ttsMessage = ttsMessage,
                onToggleFavorite = {
                    id?.let { scope.launch { prefs.toggleFavorite(it) } }
                },
                onToggleLearned = {
                    id?.let { scope.launch { prefs.toggleLearned(it) } }
                },
                onListen = {
                    val text = star?.record?.listenText
                        ?: star?.record?.interpretation
                        ?: "Bu kart için okunacak metin yok."
                    tts.speak(text)
                },
                onStop = { tts.stop() },
                onAnotherRandom = if (fromRandom) {
                    {
                        catalog.randomStar()?.let {
                            nav.navigate("star/${it.record.id}") {
                                popUpTo("star/{id}") { inclusive = true }
                            }
                        }
                    }
                } else null,
                onBack = {
                    tts.stop()
                    nav.popBackStack()
                }
            )
        }
    }
}
