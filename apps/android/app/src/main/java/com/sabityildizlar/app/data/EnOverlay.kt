package com.sabityildizlar.app.data

import com.sabityildizlar.app.domain.AboutSection
import kotlinx.serialization.Serializable

@Serializable
data class EnOverlay(
    val language: String = "en",
    val meta: EnMetaOverlay = EnMetaOverlay(),
    val learningLists: Map<String, EnListOverlay> = emptyMap(),
    val stars: Map<String, EnStarOverlay> = emptyMap(),
    val nakshatras: Map<String, EnNakOverlay> = emptyMap(),
    val about: EnAboutOverlay = EnAboutOverlay()
)

@Serializable
data class EnMetaOverlay(
    val framework: String? = null,
    val disclaimer: String? = null,
    val scopeNote: String? = null
)

@Serializable
data class EnListOverlay(
    val nameTr: String? = null,
    val shortLabel: String? = null,
    val description: String? = null,
    val selectionCriteria: String? = null,
    val claimNote: String? = null,
    val zodiacSystem: String? = null,
    val defaultEpoch: String? = null
)

@Serializable
data class EnStarOverlay(
    val interpretation: String? = null,
    val interpretationNote: String? = null,
    val interpretationDifferences: String? = null,
    val mythology: String? = null,
    val listenText: String? = null,
    val usageContext: String? = null,
    val dataConfidence: String? = null,
    val coreReason: String? = null,
    val symbolNote: String? = null,
    val natureText: String? = null
)

@Serializable
data class EnNakOverlay(
    val interpretation: String? = null,
    val interpretationNote: String? = null,
    val interpretationDifferences: String? = null,
    val mythology: String? = null,
    val listenText: String? = null,
    val dataConfidence: String? = null,
    val spanLabel: String? = null,
    val zodiacNote: String? = null
)

@Serializable
data class EnAboutOverlay(
    val sections: List<AboutSection> = emptyList(),
    val authors: List<EnAuthorOverlay> = emptyList(),
    val offlineNote: String? = null,
    val howToTips: List<String> = emptyList()
)

@Serializable
data class EnAuthorOverlay(
    val id: String,
    val name: String,
    val work: String,
    val tradition: String,
    val approxScope: String,
    val appMapping: String
)
