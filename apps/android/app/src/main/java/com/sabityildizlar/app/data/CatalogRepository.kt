package com.sabityildizlar.app.data

import android.content.Context
import com.sabityildizlar.app.domain.AboutContent
import com.sabityildizlar.app.domain.ContentType
import com.sabityildizlar.app.domain.LearningContent
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.domain.LearningListDef
import com.sabityildizlar.app.domain.LearningListStatus
import com.sabityildizlar.app.domain.NakshatraRecord
import com.sabityildizlar.app.domain.SourceRef
import com.sabityildizlar.app.domain.StarRecord
import com.sabityildizlar.app.domain.VerificationStatus
import com.sabityildizlar.app.domain.ZodiacMath
import com.sabityildizlar.app.domain.ZodiacSign
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.Calendar
import kotlin.math.abs

class CatalogRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Volatile
    private var cached: LearningContent? = null

    @Volatile
    private var enOverlay: EnOverlay? = null

    @Volatile
    private var languageCode: String = "en"

    private var lastRandomId: String? = null
    private val recentRandomIds: ArrayDeque<String> = ArrayDeque()

    fun load(): LearningContent {
        cached?.let { return it }
        val text = context.assets.open("catalog/learning_content.json")
            .bufferedReader()
            .use { it.readText() }
        val content = json.decodeFromString(LearningContent.serializer(), text)
        cached = content
        return content
    }

    fun setLanguageCode(code: String) {
        languageCode = if (code == "en") "en" else "tr"
    }

    fun languageCode(): String = languageCode

    private fun overlay(): EnOverlay? {
        if (languageCode != "en") return null
        enOverlay?.let { return it }
        return try {
            val text = context.assets.open("catalog/i18n/en.json")
                .bufferedReader()
                .use { it.readText() }
            json.decodeFromString(EnOverlay.serializer(), text).also { enOverlay = it }
        } catch (_: Exception) {
            null
        }
    }

    fun learningLists(): List<LearningListDef> {
        val base = load().learningLists
        val ov = overlay() ?: return base
        return base.map { list ->
            val e = ov.learningLists[list.id] ?: return@map list
            list.copy(
                nameTr = e.nameTr ?: list.nameTr,
                shortLabel = e.shortLabel ?: list.shortLabel,
                description = e.description ?: list.description,
                selectionCriteria = e.selectionCriteria ?: list.selectionCriteria,
                claimNote = e.claimNote ?: list.claimNote,
                zodiacSystem = e.zodiacSystem ?: list.zodiacSystem,
                defaultEpoch = e.defaultEpoch ?: list.defaultEpoch
            )
        }
    }

    fun listById(id: String): LearningListDef? = learningLists().find { it.id == id }

    fun defaultListId(): String = load().meta.defaultLearningListId

    fun about(): AboutContent {
        val base = load().about
        val ov = overlay()?.about ?: return base
        return AboutContent(
            sections = ov.sections.ifEmpty { base.sections },
            authors = if (ov.authors.isNotEmpty()) {
                ov.authors.map { a ->
                    val src = base.authors.find { it.id == a.id }
                    com.sabityildizlar.app.domain.AuthorRef(
                        id = a.id,
                        name = a.name,
                        work = a.work,
                        tradition = a.tradition,
                        approxScope = a.approxScope,
                        appMapping = a.appMapping,
                        url = src?.url
                    )
                }
            } else base.authors,
            offlineNote = ov.offlineNote ?: base.offlineNote,
            howToTips = ov.howToTips.ifEmpty { base.howToTips }
        )
    }

    fun sourcesFor(ids: List<String>): List<SourceRef> =
        load().sources.filter { it.id in ids }

    fun resolveStar(star: StarRecord): LearningItem {
        val sources = sourcesFor(star.sourceIds)
        val ov = overlay()?.stars?.get(star.id)
        val lon = star.position.longitudeDegrees
        val sign = lon?.let { ZodiacMath.signFromLongitude(it) }
        val deg = lon?.let { ZodiacMath.degreeInSign(it) }
        val signName = sign?.let { localizedSignName(it) }
        val label = when {
            lon == null || signName == null || deg == null ->
                if (languageCode == "en") "Sign/degree: unverified" else "Burç/derece: bilgi doğrulanmadı"
            else -> {
                val epoch = star.position.epoch ?: if (languageCode == "en") "epoch unknown" else "epoch bilinmiyor"
                "$signName ${ZodiacMath.formatDms(deg)} · ref. $epoch"
            }
        }
        val secondary = star.constellation?.let {
            if (languageCode == "en") "Constellation: $it" else "Takımyıldız: $it"
        }
        val primaryName = if (languageCode == "en") star.nameLatin else star.nameTr
        val altName = if (languageCode == "en") star.nameTr else star.nameLatin
        return LearningItem(
            id = star.id,
            contentType = ContentType.fixed_star,
            nameTr = primaryName,
            nameAlt = altName,
            alternateNames = star.alternateNames,
            positionLabel = label,
            secondaryLabel = secondary,
            tradition = star.tradition,
            keywords = star.keywords,
            interpretation = ov?.interpretation ?: star.interpretation,
            interpretationNote = ov?.interpretationNote ?: star.interpretationNote,
            interpretationDifferences = ov?.interpretationDifferences ?: star.interpretationDifferences,
            mythology = ov?.mythology ?: star.mythology,
            listenText = ov?.listenText ?: star.listenText,
            dataConfidence = ov?.dataConfidence ?: star.dataConfidence,
            verificationStatus = star.verificationStatus,
            lastUpdated = star.lastUpdated,
            sources = sources,
            externalLinks = star.externalLinks,
            coreReason = ov?.coreReason ?: star.coreReason,
            bayerFlamsteed = star.bayerFlamsteed,
            symbol = star.symbol,
            symbolNote = ov?.symbolNote ?: star.symbolNote,
            natureText = ov?.natureText ?: star.nature.text,
            constellation = star.constellation,
            sign = sign,
            hasVerifiedPosition = star.position.verified && lon != null,
            longitudeDegrees = lon,
            epoch = star.position.epoch,
            coordinateSystem = star.position.coordinateSystem,
            starRecord = star
        )
    }

    fun resolveNakshatra(n: NakshatraRecord): LearningItem {
        val ov = overlay()?.nakshatras?.get(n.id)
        val secondary = if (languageCode == "en") {
            "Nakshatra #${n.order} · lunar mansion (not a fixed star)"
        } else {
            "Nakşatra #${n.order} · ay konağı (sabit yıldız değil)"
        }
        val primaryName = if (languageCode == "en") n.nameSanskrit else n.nameTr
        val altName = if (languageCode == "en") n.nameTr else n.nameSanskrit
        return LearningItem(
            id = n.id,
            contentType = ContentType.nakshatra,
            nameTr = primaryName,
            nameAlt = altName,
            alternateNames = n.alternateNames,
            positionLabel = ov?.spanLabel ?: n.spanLabel,
            secondaryLabel = secondary,
            tradition = n.tradition,
            keywords = n.keywords,
            interpretation = ov?.interpretation ?: n.interpretation,
            interpretationNote = ov?.interpretationNote ?: n.interpretationNote,
            interpretationDifferences = ov?.interpretationDifferences ?: n.interpretationDifferences,
            mythology = ov?.mythology ?: n.mythology,
            listenText = ov?.listenText ?: n.listenText,
            dataConfidence = ov?.dataConfidence ?: n.dataConfidence,
            verificationStatus = n.verificationStatus,
            lastUpdated = n.lastUpdated,
            sources = sourcesFor(n.sourceIds),
            externalLinks = n.externalLinks,
            nakshatraRecord = n
        )
    }

    private fun localizedSignName(sign: ZodiacSign): String {
        if (languageCode != "en") return sign.turkishName
        return when (sign) {
            ZodiacSign.Aries -> "Aries"
            ZodiacSign.Taurus -> "Taurus"
            ZodiacSign.Gemini -> "Gemini"
            ZodiacSign.Cancer -> "Cancer"
            ZodiacSign.Leo -> "Leo"
            ZodiacSign.Virgo -> "Virgo"
            ZodiacSign.Libra -> "Libra"
            ZodiacSign.Scorpio -> "Scorpio"
            ZodiacSign.Sagittarius -> "Sagittarius"
            ZodiacSign.Capricorn -> "Capricorn"
            ZodiacSign.Aquarius -> "Aquarius"
            ZodiacSign.Pisces -> "Pisces"
        }
    }

    fun itemsForList(listId: String): List<LearningItem> {
        val list = listById(listId) ?: return emptyList()
        return when (list.contentType) {
            ContentType.fixed_star ->
                load().stars.filter { listId in it.listIds }.map(::resolveStar)
            ContentType.nakshatra ->
                load().nakshatras.filter { listId in it.listIds }
                    .sortedBy { it.order }
                    .map(::resolveNakshatra)
            ContentType.comparative -> {
                val stars = load().stars.filter { "orta" in it.listIds }.map(::resolveStar)
                val naks = load().nakshatras.filter { "vedik-naksatra" in it.listIds }
                    .sortedBy { it.order }
                    .map(::resolveNakshatra)
                stars + naks
            }
        }
    }

    fun findById(id: String, listId: String? = null): LearningItem? {
        load().stars.find { it.id == id }?.let {
            val item = resolveStar(it)
            return if (listId == null) item
            else item.copy(inCurrentList = listId in it.listIds || listId == "karma" && "orta" in it.listIds)
        }
        load().nakshatras.find { it.id == id }?.let {
            val item = resolveNakshatra(it)
            return if (listId == null) item
            else item.copy(
                inCurrentList = listId in it.listIds ||
                    (listId == "karma" && "vedik-naksatra" in it.listIds)
            )
        }
        return null
    }

    fun isInList(itemId: String, listId: String): Boolean {
        val list = listById(listId) ?: return false
        return when (list.contentType) {
            ContentType.fixed_star ->
                load().stars.any { it.id == itemId && listId in it.listIds }
            ContentType.nakshatra ->
                load().nakshatras.any { it.id == itemId && listId in it.listIds }
            ContentType.comparative ->
                load().stars.any { it.id == itemId && "orta" in it.listIds } ||
                    load().nakshatras.any { it.id == itemId && "vedik-naksatra" in it.listIds }
        }
    }

    fun starsForSign(listId: String, sign: ZodiacSign): List<LearningItem> =
        itemsForList(listId)
            .filter { it.contentType == ContentType.fixed_star && it.sign == sign }

    fun countsBySign(listId: String): Map<ZodiacSign, Int> =
        ZodiacSign.entries.associateWith { sign -> starsForSign(listId, sign).size }

    fun nakshatras(listId: String): List<LearningItem> =
        itemsForList(listId).filter { it.contentType == ContentType.nakshatra }

    fun search(listId: String, query: String, signFilter: ZodiacSign?): List<LearningItem> {
        val q = query.trim().lowercase()
        return itemsForList(listId).filter { item ->
            val signOk = signFilter == null || item.sign == signFilter ||
                item.contentType == ContentType.nakshatra
            val textOk = q.isEmpty() ||
                item.nameTr.lowercase().contains(q) ||
                item.nameAlt.lowercase().contains(q) ||
                item.alternateNames.any { it.lowercase().contains(q) } ||
                (item.constellation?.lowercase()?.contains(q) == true)
            signOk && textOk
        }
    }

    fun sortedByName(items: List<LearningItem>): List<LearningItem> =
        items.sortedBy { it.nameTr.lowercase() }

    fun dailyLearningCards(
        listId: String,
        date: LocalDate = LocalDate.now(),
        count: Int = 3
    ): List<LearningItem> {
        val pool = itemsForList(listId).filter {
            when (it.contentType) {
                ContentType.fixed_star ->
                    it.hasVerifiedPosition &&
                        it.verificationStatus != VerificationStatus.awaiting_source &&
                        it.verificationStatus != VerificationStatus.unverified
                ContentType.nakshatra ->
                    it.verificationStatus != VerificationStatus.awaiting_source
                else -> true
            }
        }
        if (pool.isEmpty()) return emptyList()
        val seed = date.toEpochDay() + listId.hashCode().toLong()
        val indices = LinkedHashSet<Int>()
        var i = 0
        while (indices.size < minOf(count, pool.size) && i < pool.size * 4) {
            val idx = abs((seed * 31 + i * 17).toInt()) % pool.size
            indices.add(idx)
            i++
        }
        return indices.map { pool[it] }
    }

    fun randomItem(listId: String, avoidIds: Collection<String> = emptyList()): LearningItem? {
        val pool = itemsForList(listId).filter {
            it.verificationStatus != VerificationStatus.awaiting_source
        }
        if (pool.isEmpty()) return null
        val recent = (recentRandomIds + avoidIds + listOfNotNull(lastRandomId)).toSet()
        val fresh = pool.filter { it.id !in recent }
        val candidates = when {
            fresh.isNotEmpty() -> fresh
            pool.size > 1 && lastRandomId != null -> pool.filter { it.id != lastRandomId }
            else -> pool
        }
        val pick = candidates.random()
        lastRandomId = pick.id
        recentRandomIds.addLast(pick.id)
        while (recentRandomIds.size > 8) recentRandomIds.removeFirst()
        return pick
    }

    /** First ordered tropical-Aries card, else first placed, else first deck card. */
    fun firstAriesCardId(listId: String): String? {
        val deck = cardDeck(listId)
        return deck.firstOrNull { it.sign == ZodiacSign.Aries }?.id
            ?: deck.firstOrNull { it.longitudeDegrees != null }?.id
            ?: deck.firstOrNull()?.id
    }

    /** Ordered deck for card swiping: placed stars by longitude, then unplaced by name. */
    fun cardDeck(listId: String): List<LearningItem> {
        val items = itemsForList(listId).filter { it.contentType == ContentType.fixed_star }
        val placed = items.filter { it.longitudeDegrees != null }
            .sortedBy { it.longitudeDegrees }
        val unplaced = items.filter { it.longitudeDegrees == null }
            .sortedBy { it.nameTr.lowercase() }
        val stars = placed + unplaced
        if (stars.isNotEmpty()) return stars
        // Nakshatra / comparative decks keep list order
        return itemsForList(listId)
    }

    fun filteredCardDeck(
        listId: String,
        filter: CardFilter,
        favorites: Set<String>,
        learned: Set<String>
    ): List<LearningItem> {
        val base = cardDeck(listId)
        return when (filter) {
            CardFilter.ALL -> base
            CardFilter.FAVORITES -> base.filter { it.id in favorites }
            CardFilter.LEARNED -> base.filter { it.id in learned }
        }
    }

    fun firstIdForSign(deck: List<LearningItem>, sign: ZodiacSign): String? =
        deck.firstOrNull { it.sign == sign }?.id

    fun signProgress(deck: List<LearningItem>, index: Int): Triple<String?, Int, Int> {
        if (deck.isEmpty() || index !in deck.indices) return Triple(null, 0, 0)
        val sign = deck[index].sign
        val inSign = deck.withIndex().filter { it.value.sign == sign }
        val pos = inSign.indexOfFirst { it.index == index }.let { if (it < 0) 0 else it + 1 }
        return Triple(sign?.name, pos, inSign.size)
    }

    fun neighborId(listId: String, currentId: String, delta: Int): String? {
        val deck = cardDeck(listId)
        if (deck.isEmpty()) return null
        val idx = deck.indexOfFirst { it.id == currentId }
        if (idx < 0) return deck.first().id
        val next = (idx + delta).mod(deck.size)
        return deck[next].id
    }

    fun neighborSignId(listId: String, currentId: String, delta: Int): String? {
        val deck = cardDeck(listId)
        val current = deck.find { it.id == currentId } ?: return neighborId(listId, currentId, delta)
        if (current.contentType != ContentType.fixed_star) return neighborId(listId, currentId, delta)

        val currentSign = current.sign
        if (currentSign == null) {
            // Jump toward first placed star of next/prev sign that exists in deck
            val placedSigns = deck.mapNotNull { it.sign }.distinct().sortedBy { it.order }
            if (placedSigns.isEmpty()) return neighborId(listId, currentId, delta)
            val target = if (delta > 0) placedSigns.first() else placedSigns.last()
            return deck.firstOrNull { it.sign == target }?.id
        }
        var order = currentSign.order
        repeat(12) {
            order = (order + delta).mod(12)
            val sign = ZodiacSign.fromOrder(order)
            val hit = deck.firstOrNull { it.sign == sign }
            if (hit != null) return hit.id
        }
        return null
    }

    fun settingsSummary(listId: String): SettingsSummary {
        val meta = load().meta
        val list = listById(listId)
        val metaOv = overlay()?.meta
        return SettingsSummary(
            zodiacSystem = list?.zodiacSystem ?: meta.defaultZodiacSystem,
            epoch = list?.defaultEpoch ?: meta.defaultEpoch,
            framework = metaOv?.framework ?: meta.framework,
            disclaimer = metaOv?.disclaimer ?: meta.disclaimer,
            scopeNote = metaOv?.scopeNote ?: meta.scopeNote,
            listName = list?.nameTr ?: listId,
            listStatus = list?.status?.name ?: "?",
            itemCount = itemsForList(listId).size,
            deviceDate = LocalDate.now().toString(),
            timeZoneId = Calendar.getInstance().timeZone.id,
            catalogVersion = meta.catalogVersion
        )
    }

    fun listStatusBanner(listId: String): String? {
        val list = listById(listId) ?: return null
        val awaiting = if (languageCode == "en") {
            "This list’s primary source is not verified yet."
        } else {
            "Bu listenin birincil kaynağı henüz doğrulanmadı."
        }
        val partial = if (languageCode == "en") {
            "This list is only partially ready."
        } else {
            "Bu liste kısmen hazır."
        }
        return when (list.status) {
            LearningListStatus.awaiting_source ->
                listOf(awaiting, list.claimNote).filter { !it.isNullOrBlank() }.joinToString(" ")
            LearningListStatus.partial ->
                listOf(partial, list.claimNote).filter { !it.isNullOrBlank() }.joinToString(" ")
            LearningListStatus.ready -> list.claimNote
        }
    }
}

data class SettingsSummary(
    val zodiacSystem: String,
    val epoch: String,
    val framework: String,
    val disclaimer: String,
    val scopeNote: String,
    val listName: String,
    val listStatus: String,
    val itemCount: Int,
    val deviceDate: String,
    val timeZoneId: String,
    val catalogVersion: String
)
