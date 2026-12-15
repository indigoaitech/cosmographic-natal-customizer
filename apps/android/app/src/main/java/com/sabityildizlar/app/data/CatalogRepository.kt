package com.sabityildizlar.app.data

import android.content.Context
import com.sabityildizlar.app.domain.CatalogTier
import com.sabityildizlar.app.domain.FixedStarCatalog
import com.sabityildizlar.app.domain.ResolvedStar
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
    private var cached: FixedStarCatalog? = null

    private var lastRandomId: String? = null

    fun loadCatalog(): FixedStarCatalog {
        cached?.let { return it }
        val text = context.assets.open("catalog/fixed_stars.json")
            .bufferedReader()
            .use { it.readText() }
        val catalog = json.decodeFromString(FixedStarCatalog.serializer(), text)
        cached = catalog
        return catalog
    }

    fun coreStars(): List<StarRecord> =
        loadCatalog().stars.filter { it.tier == CatalogTier.core }

    fun resolve(star: StarRecord): ResolvedStar {
        val sources = loadCatalog().sources.filter { it.id in star.sourceIds }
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
        return ResolvedStar(
            record = star,
            sources = sources,
            sign = sign,
            degreeInSign = deg,
            positionLabel = label,
            hasVerifiedPosition = star.position.verified && lon != null
        )
    }

    fun resolveAllCore(): List<ResolvedStar> = coreStars().map(::resolve)

    fun findById(id: String): ResolvedStar? =
        loadCatalog().stars.find { it.id == id }?.let(::resolve)

    fun starsForSign(sign: ZodiacSign): List<ResolvedStar> =
        resolveAllCore().filter { it.sign == sign }

    fun countsBySign(): Map<ZodiacSign, Int> =
        ZodiacSign.entries.associateWith { sign -> starsForSign(sign).size }

    fun search(query: String, signFilter: ZodiacSign?): List<ResolvedStar> {
        val q = query.trim().lowercase()
        return resolveAllCore()
            .filter { star ->
                (signFilter == null || star.sign == signFilter) &&
                    (q.isEmpty() ||
                        star.record.nameTr.lowercase().contains(q) ||
                        star.record.nameLatin.lowercase().contains(q) ||
                        star.record.alternateNames.any { it.lowercase().contains(q) } ||
                        (star.record.constellation?.lowercase()?.contains(q) == true))
            }
    }

    fun sortedByName(stars: List<ResolvedStar>): List<ResolvedStar> =
        stars.sortedBy { it.record.nameTr.lowercase() }

    /**
     * Günlük öğrenme kartları: yerel tarihe bağlı deterministik seçim.
     * Yalnızca konum doğrulanmış çekirdek yıldızlardan.
     */
    fun dailyLearningCards(date: LocalDate = LocalDate.now(), count: Int = 3): List<ResolvedStar> {
        val pool = resolveAllCore().filter {
            it.hasVerifiedPosition &&
                it.record.verificationStatus != VerificationStatus.awaiting_source &&
                it.record.verificationStatus != VerificationStatus.unverified
        }
        if (pool.isEmpty()) return emptyList()
        val seed = date.toEpochDay()
        val indices = LinkedHashSet<Int>()
        var i = 0
        while (indices.size < minOf(count, pool.size) && i < pool.size * 4) {
            val idx = abs((seed * 31 + i * 17).toInt()) % pool.size
            indices.add(idx)
            i++
        }
        return indices.map { pool[it] }
    }

    fun randomStar(): ResolvedStar? {
        val pool = resolveAllCore().filter {
            it.record.verificationStatus != VerificationStatus.awaiting_source
        }
        if (pool.isEmpty()) return null
        val candidates = if (lastRandomId != null && pool.size > 1) {
            pool.filter { it.record.id != lastRandomId }
        } else pool
        val pick = candidates.random()
        lastRandomId = pick.record.id
        return pick
    }

    fun settingsSummary(): SettingsSummary {
        val meta = loadCatalog().meta
        return SettingsSummary(
            zodiacSystem = meta.defaultZodiacSystem,
            epoch = meta.defaultEpoch,
            framework = meta.framework,
            disclaimer = meta.disclaimer,
            scopeNote = meta.scopeNote,
            coreCount = meta.coreStarCount,
            deviceDate = LocalDate.now().toString(),
            timeZoneId = Calendar.getInstance().timeZone.id
        )
    }

    fun sourceById(id: String): SourceRef? = loadCatalog().sources.find { it.id == id }
}

data class SettingsSummary(
    val zodiacSystem: String,
    val epoch: String,
    val framework: String,
    val disclaimer: String,
    val scopeNote: String,
    val coreCount: Int,
    val deviceDate: String,
    val timeZoneId: String
)
