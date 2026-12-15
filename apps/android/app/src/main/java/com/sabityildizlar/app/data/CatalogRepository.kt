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

    private var lastRandomId: String? = null

    fun load(): LearningContent {
        cached?.let { return it }
        val text = context.assets.open("catalog/learning_content.json")
            .bufferedReader()
            .use { it.readText() }
        val content = json.decodeFromString(LearningContent.serializer(), text)
        cached = content
        return content
    }

    fun learningLists(): List<LearningListDef> = load().learningLists

    fun listById(id: String): LearningListDef? = learningLists().find { it.id == id }

    fun defaultListId(): String = load().meta.defaultLearningListId

    fun about(): AboutContent = load().about

    fun sourcesFor(ids: List<String>): List<SourceRef> =
        load().sources.filter { it.id in ids }

    fun resolveStar(star: StarRecord): LearningItem {
        val sources = sourcesFor(star.sourceIds)
        val lon = star.position.longitudeDegrees
        val sign = lon?.let { ZodiacMath.signFromLongitude(it) }
        val deg = lon?.let { ZodiacMath.degreeInSign(it) }
        val label = when {
            lon == null || sign == null || deg == null -> "Burç/derece: bilgi doğrulanmadı"
            else -> {
                val epoch = star.position.epoch ?: "epoch bilinmiyor"
                "${sign.turkishName} ${ZodiacMath.formatDms(deg)} · ref. $epoch"
            }
        }
        return LearningItem(
            id = star.id,
            contentType = ContentType.fixed_star,
            nameTr = star.nameTr,
            nameAlt = star.nameLatin,
            alternateNames = star.alternateNames,
            positionLabel = label,
            secondaryLabel = star.constellation?.let { "Takımyıldız: $it" },
            tradition = star.tradition,
            keywords = star.keywords,
            interpretation = star.interpretation,
            interpretationNote = star.interpretationNote,
            interpretationDifferences = star.interpretationDifferences,
            mythology = star.mythology,
            listenText = star.listenText,
            dataConfidence = star.dataConfidence,
            verificationStatus = star.verificationStatus,
            lastUpdated = star.lastUpdated,
            sources = sources,
            externalLinks = star.externalLinks,
            coreReason = star.coreReason,
            bayerFlamsteed = star.bayerFlamsteed,
            symbol = star.symbol,
            symbolNote = star.symbolNote,
            natureText = star.nature.text,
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
        return LearningItem(
            id = n.id,
            contentType = ContentType.nakshatra,
            nameTr = n.nameTr,
            nameAlt = n.nameSanskrit,
            alternateNames = n.alternateNames,
            positionLabel = n.spanLabel,
            secondaryLabel = "Nakşatra #${n.order} · ay konağı (sabit yıldız değil)",
            tradition = n.tradition,
            keywords = n.keywords,
            interpretation = n.interpretation,
            interpretationNote = n.interpretationNote,
            interpretationDifferences = n.interpretationDifferences,
            mythology = n.mythology,
            listenText = n.listenText,
            dataConfidence = n.dataConfidence,
            verificationStatus = n.verificationStatus,
            lastUpdated = n.lastUpdated,
            sources = sourcesFor(n.sourceIds),
            externalLinks = n.externalLinks,
            nakshatraRecord = n
        )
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

    fun randomItem(listId: String): LearningItem? {
        val pool = itemsForList(listId).filter {
            it.verificationStatus != VerificationStatus.awaiting_source
        }
        if (pool.isEmpty()) return null
        val candidates = if (lastRandomId != null && pool.size > 1) {
            pool.filter { it.id != lastRandomId }
        } else pool
        val pick = candidates.random()
        lastRandomId = pick.id
        return pick
    }

    fun settingsSummary(listId: String): SettingsSummary {
        val meta = load().meta
        val list = listById(listId)
        return SettingsSummary(
            zodiacSystem = list?.zodiacSystem ?: meta.defaultZodiacSystem,
            epoch = list?.defaultEpoch ?: meta.defaultEpoch,
            framework = meta.framework,
            disclaimer = meta.disclaimer,
            scopeNote = meta.scopeNote,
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
        return when (list.status) {
            LearningListStatus.awaiting_source ->
                "Bu listenin birincil kaynağı henüz doğrulanmadı. ${list.claimNote ?: ""}"
            LearningListStatus.partial ->
                "Bu liste kısmen hazır. ${list.claimNote ?: ""}"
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
