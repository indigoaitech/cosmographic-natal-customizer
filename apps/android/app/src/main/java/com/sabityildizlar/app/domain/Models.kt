package com.sabityildizlar.app.domain

import kotlinx.serialization.Serializable

@Serializable
enum class VerificationStatus {
    verified,
    partially_verified,
    awaiting_source,
    unverified
}

/** Katalog katmanı: v1 arayüzde yalnızca core gösterilir. */
@Serializable
enum class CatalogTier {
    core,
    extended
}

@Serializable
enum class ZodiacSign(val turkishName: String, val order: Int) {
    Aries("Koç", 0),
    Taurus("Boğa", 1),
    Gemini("İkizler", 2),
    Cancer("Yengeç", 3),
    Leo("Aslan", 4),
    Virgo("Başak", 5),
    Libra("Terazi", 6),
    Scorpio("Akrep", 7),
    Sagittarius("Yay", 8),
    Capricorn("Oğlak", 9),
    Aquarius("Kova", 10),
    Pisces("Balık", 11);

    companion object {
        fun fromOrder(order: Int): ZodiacSign = entries[order.mod(12)]
        fun fromTurkish(name: String): ZodiacSign? =
            entries.find { it.turkishName.equals(name, ignoreCase = true) }
    }
}

@Serializable
data class SourceRef(
    val id: String,
    val title: String,
    val author: String? = null,
    val tradition: String? = null,
    val notes: String? = null,
    val page: String? = null
)

@Serializable
data class EclipticPosition(
    val longitudeDegrees: Double? = null,
    val epoch: String? = null,
    val coordinateSystem: String = "tropikal zodyak, jeosentrik",
    val referenceNote: String? = null,
    val verified: Boolean = false
)

@Serializable
data class NatureAnalogy(
    val text: String? = null,
    val sourceIds: List<String> = emptyList(),
    val verified: Boolean = false
)

@Serializable
data class StarRecord(
    val id: String,
    val nameTr: String,
    val nameLatin: String,
    val alternateNames: List<String> = emptyList(),
    val constellation: String? = null,
    val position: EclipticPosition = EclipticPosition(),
    val sourceIds: List<String> = emptyList(),
    val tradition: String? = null,
    val nature: NatureAnalogy = NatureAnalogy(),
    val keywords: List<String> = emptyList(),
    val interpretation: String? = null,
    val interpretationNote: String? = null,
    /** Farklı ekollerdeki yorum farkları — kısaca. */
    val interpretationDifferences: String? = null,
    val usageContext: String? = null,
    val mythology: String? = null,
    val listenText: String? = null,
    val visualHint: String? = null,
    val dataConfidence: String = "bilgi doğrulanmadı",
    val verificationStatus: VerificationStatus = VerificationStatus.unverified,
    val lastUpdated: String? = null,
    /** core | extended — v1 yalnızca core gösterir. */
    val tier: CatalogTier = CatalogTier.core,
    /** Neden çekirdek sete alındığı (kısa). */
    val coreReason: String? = null
)

@Serializable
data class CatalogMeta(
    val catalogVersion: String,
    val defaultZodiacSystem: String,
    val defaultEpoch: String,
    val framework: String,
    val disclaimer: String,
    val scopeNote: String,
    val coreStarCount: Int,
    val extendedStarCount: Int,
    val lastUpdated: String
)

@Serializable
data class FixedStarCatalog(
    val meta: CatalogMeta,
    val sources: List<SourceRef>,
    val stars: List<StarRecord>
)

data class ResolvedStar(
    val record: StarRecord,
    val sources: List<SourceRef>,
    val sign: ZodiacSign?,
    val degreeInSign: Double?,
    val positionLabel: String,
    val hasVerifiedPosition: Boolean
)

object ZodiacMath {
    fun signFromLongitude(longitudeDegrees: Double): ZodiacSign {
        val normalized = ((longitudeDegrees % 360.0) + 360.0) % 360.0
        return ZodiacSign.fromOrder((normalized / 30.0).toInt())
    }

    fun degreeInSign(longitudeDegrees: Double): Double {
        val normalized = ((longitudeDegrees % 360.0) + 360.0) % 360.0
        return normalized % 30.0
    }

    fun formatDms(degreesInSign: Double): String {
        val deg = degreesInSign.toInt()
        val minutes = ((degreesInSign - deg) * 60.0).toInt().coerceIn(0, 59)
        return "%d°%02d′".format(deg, minutes)
    }
}
