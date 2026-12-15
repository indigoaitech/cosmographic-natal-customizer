package com.sabityildizlar.app.transit

/**
 * Gelecekte gerçek transit/efemeris verisi için ayrı modül.
 * Sağlayıcı yoksa örnek veri üretmez; UI bu durumu açıkça gösterir.
 */
interface DailyTransitProvider {
    fun currentTransit(): TransitSnapshot?
}

data class TransitSnapshot(
    val sourceName: String,
    val method: String,
    val timeZoneId: String,
    val date: String,
    val updatedAt: String,
    val summary: String
)

/** v1: gerçek transit yok. */
class NullDailyTransitProvider : DailyTransitProvider {
    override fun currentTransit(): TransitSnapshot? = null
}
