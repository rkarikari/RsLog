package com.radiosport.hamlog.data.model

import java.util.UUID

data class Qso(
    val id: String = UUID.randomUUID().toString(),
    val call: String = "",
    val date: String = "",          // YYYY-MM-DD
    val time: String = "",          // HHmm UTC
    val band: String = "",          // e.g. "20m"
    val mode: String = "",          // e.g. "SSB"
    val freq: String = "",          // e.g. "14.225"
    val rstSent: String = "59",
    val rstRcvd: String = "59",
    val name: String = "",
    val qth: String = "",
    val dxcc: String = "",
    val cqz: String = "",
    val ituz: String = "",
    val cont: String = "",          // continent
    val grid: String = "",
    val power: String = "",
    val notes: String = "",
    // LoTW
    val lotwSent: Boolean = false,
    val lotwConfirmed: Boolean = false,
    // QSL
    val qslSentStatus: String = "none",   // none | sent | confirmed
    val qslRcvdStatus: String = "none",
    val qslVia: String = "",
    val qslEmail: String = "",
    val qslEmailSent: Boolean = false,
    val qslPrinted: Boolean = false,
    // Metadata
    val loggedAt: Long = System.currentTimeMillis(),
    val owner: String = "",         // callsign of the logged-in user
    val synced: Boolean = false
) {
    val displayDate: String get() = date.replace("-", "/")

    val bandFreqDisplay: String get() = if (freq.isNotBlank()) "$freq MHz" else band

    companion object {
        val BANDS = listOf(
            "160m", "80m", "60m", "40m", "30m", "20m", "17m", "15m",
            "12m", "10m", "6m", "4m", "2m", "70cm", "23cm", "SAT"
        )
        val MODES = listOf(
            "SSB", "CW", "FT8", "FT4", "RTTY", "PSK31", "AM", "FM",
            "DSTAR", "DMR", "C4FM", "JS8", "WSPR", "JT65", "JT9",
            "OLIVIA", "MFSK", "SSTV", "ATV", "PACKET", "OTHER"
        )
        val RST_PHONE  = listOf("59","58","57","56","55","54","53","52","51")
        val RST_CW     = listOf("599","589","579","569","559","549","539")
        val BAND_FREQS = mapOf(
            "160m" to "1.900", "80m" to "3.750", "60m" to "5.357",
            "40m" to "7.150", "30m" to "10.125", "20m" to "14.225",
            "17m" to "18.118", "15m" to "21.300", "12m" to "24.940",
            "10m" to "28.500", "6m" to "50.125", "4m" to "70.200",
            "2m" to "144.200", "70cm" to "432.200"
        )
    }
}
