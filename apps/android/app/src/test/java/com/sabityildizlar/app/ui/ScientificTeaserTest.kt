package com.sabityildizlar.app.ui

import com.sabityildizlar.app.domain.ContentType
import com.sabityildizlar.app.domain.LearningItem
import com.sabityildizlar.app.domain.VerificationStatus
import com.sabityildizlar.app.domain.ZodiacSign
import com.sabityildizlar.app.ui.screens.scientificTeaserLines
import org.junit.Assert.assertTrue
import org.junit.Test

class ScientificTeaserTest {

    @Test
    fun fixedStarTeaserIncludesDmsEpochAndBayer() {
        val item = LearningItem(
            id = "diphda",
            contentType = ContentType.fixed_star,
            nameTr = "Difda",
            nameAlt = "Diphda",
            alternateNames = emptyList(),
            positionLabel = "Aries 2°34′ · ref. 2000.0",
            secondaryLabel = null,
            tradition = null,
            keywords = emptyList(),
            interpretation = "Test",
            interpretationNote = null,
            interpretationDifferences = null,
            mythology = null,
            listenText = null,
            dataConfidence = "ok",
            verificationStatus = VerificationStatus.verified,
            lastUpdated = null,
            sources = emptyList(),
            externalLinks = emptyList(),
            bayerFlamsteed = "beCet",
            sign = ZodiacSign.Aries,
            longitudeDegrees = 2.58,
            epoch = "2000.0"
        )
        val lines = scientificTeaserLines(item)
        assertTrue(lines.any { it.contains("Aries") && it.contains("λ") })
        assertTrue(lines.any { it.contains("Epoch 2000.0") && it.contains("beCet") })
    }
}
