package com.sabityildizlar.app.domain

import kotlinx.serialization.Serializable

@Serializable
enum class VerificationStatus {
    verified,
    partially_verified,
    awaiting_source,
    unverified
}

@Serializable
enum class CatalogTier {
    core,
    extended
}

@Serializable
enum class ContentType {
    fixed_star,
    nakshatra,
    comparative
}

@Serializable
enum class LearningListStatus {
    ready,
    partial,
    awaiting_source
}

@Serializable
enum class ZodiacSign(val turkishName: String, val englishName: String, val order: Int) {
    Aries("Koç", "Aries", 0),
    Taurus("Boğa", "Taurus", 1),
    Gemini("İkizler", "Gemini", 2),
    Cancer("Yengeç", "Cancer", 3),
    Leo("Aslan", "Leo", 4),
    Virgo("Başak", "Virgo", 5),
    Libra("Terazi", "Libra", 6),
    Scorpio("Akrep", "Scorpio", 7),
    Sagittarius("Yay", "Sagittarius", 8),
    Capricorn("Oğlak", "Capricorn", 9),
    Aquarius("Kova", "Aquarius", 10),
    Pisces("Balık", "Pisces", 11);

    companion object {
        fun fromOrder(order: Int): ZodiacSign = entries[order.mod(12)]
    }
}

@Serializable
data class SourceRef(
    val id: String,
    val title: String,
    val author: String? = null,
    val tradition: String? = null,
    val notes: String? = null,
    val page: String? = null,
    val url: String? = null
)

@Serializable
data class ExternalLink(
    val label: String,
    val url: String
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
data class LearningListDef(
    val id: String,
    val nameTr: String,
    val shortLabel: String,
    val contentType: ContentType,
    val status: LearningListStatus,
    val description: String,
    val selectionCriteria: String,
    val zodiacSystem: String,
    val defaultEpoch: String,
    val sourceIds: List<String> = emptyList(),
    val relatedSourceIds: List<String> = emptyList(),
    val claimNote: String? = null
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
    val interpretationDifferences: String? = null,
    val usageContext: String? = null,
    val mythology: String? = null,
    val listenText: String? = null,
    val visualHint: String? = null,
    val dataConfidence: String = "bilgi doğrulanmadı",
    val verificationStatus: VerificationStatus = VerificationStatus.unverified,
    val lastUpdated: String? = null,
    val tier: CatalogTier = CatalogTier.core,
    val coreReason: String? = null,
    val listIds: List<String> = emptyList(),
    val contentType: ContentType = ContentType.fixed_star,
    val bayerFlamsteed: String? = null,
    val symbol: String? = null,
    val symbolNote: String? = null,
    val externalLinks: List<ExternalLink> = emptyList()
)

@Serializable
data class NakshatraRecord(
    val id: String,
    val order: Int,
    val nameTr: String,
    val nameSanskrit: String,
    val alternateNames: List<String> = emptyList(),
    val traditionalDeity: String? = null,
    val spanLabel: String,
    val spanStartDegrees: Double? = null,
    val spanEndDegrees: Double? = null,
    val zodiacNote: String? = null,
    val contentType: ContentType = ContentType.nakshatra,
    val listIds: List<String> = emptyList(),
    val sourceIds: List<String> = emptyList(),
    val tradition: String? = null,
    val keywords: List<String> = emptyList(),
    val interpretation: String? = null,
    val interpretationNote: String? = null,
    val interpretationDifferences: String? = null,
    val mythology: String? = null,
    val listenText: String? = null,
    val dataConfidence: String = "bilgi doğrulanmadı",
    val verificationStatus: VerificationStatus = VerificationStatus.unverified,
    val lastUpdated: String? = null,
    val externalLinks: List<ExternalLink> = emptyList()
)

@Serializable
data class AboutSection(
    val id: String,
    val title: String,
    val paragraphs: List<String>
)

@Serializable
data class AuthorRef(
    val id: String,
    val name: String,
    val work: String,
    val tradition: String,
    val approxScope: String,
    val appMapping: String,
    val url: String? = null
)

@Serializable
data class AboutContent(
    val sections: List<AboutSection> = emptyList(),
    val authors: List<AuthorRef> = emptyList(),
    val offlineNote: String? = null,
    val howToTips: List<String> = emptyList()
)

@Serializable
data class CatalogMeta(
    val catalogVersion: String,
    val appVersionHint: String? = null,
    val defaultLearningListId: String = "karma",
    val defaultZodiacSystem: String,
    val defaultEpoch: String,
    val framework: String,
    val disclaimer: String,
    val scopeNote: String,
    val lastUpdated: String
)

@Serializable
data class LearningContent(
    val meta: CatalogMeta,
    val learningLists: List<LearningListDef>,
    val sources: List<SourceRef>,
    val stars: List<StarRecord>,
    val nakshatras: List<NakshatraRecord> = emptyList(),
    val about: AboutContent = AboutContent()
)

/** UI’da ortak kart/ayrıntı için birleşik görünüm. */
data class LearningItem(
    val id: String,
    val contentType: ContentType,
    val nameTr: String,
    val nameAlt: String,
    val alternateNames: List<String>,
    val positionLabel: String,
    val secondaryLabel: String?,
    val tradition: String?,
    val keywords: List<String>,
    val interpretation: String?,
    val interpretationNote: String?,
    val interpretationDifferences: String?,
    val mythology: String?,
    val listenText: String?,
    val dataConfidence: String,
    val verificationStatus: VerificationStatus,
    val lastUpdated: String?,
    val sources: List<SourceRef>,
    val externalLinks: List<ExternalLink>,
    val coreReason: String? = null,
    val bayerFlamsteed: String? = null,
    val symbol: String? = null,
    val symbolNote: String? = null,
    val natureText: String? = null,
    val constellation: String? = null,
    val sign: ZodiacSign? = null,
    val hasVerifiedPosition: Boolean = false,
    val longitudeDegrees: Double? = null,
    val epoch: String? = null,
    val coordinateSystem: String? = null,
    val starRecord: StarRecord? = null,
    val nakshatraRecord: NakshatraRecord? = null,
    val inCurrentList: Boolean = true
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
