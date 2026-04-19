package com.radiosport.hamlog.util

import android.util.Log
import com.radiosport.hamlog.data.model.CallsignInfo
import com.radiosport.hamlog.data.model.DxSpot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CallsignLookup @Inject constructor() {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    /** Lookup via HamQTH (free, no key needed for basic info) */
    suspend fun lookupHamQth(callsign: String): Result<CallsignInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "https://www.hamqth.com/dxcc.php?callsign=${callsign.uppercase()}"
            val req = Request.Builder().url(url).get().build()
            val resp = client.newCall(req).execute()
            val body = resp.body?.string() ?: throw Exception("Empty response")

            fun tag(t: String) = Regex("<$t>(.*?)</$t>", RegexOption.DOT_MATCHES_ALL)
                .find(body)?.groupValues?.getOrNull(1)?.trim() ?: ""

            CallsignInfo(
                call    = callsign.uppercase(),
                name    = tag("adif"),
                dxcc    = tag("name"),
                cont    = tag("continent"),
                cqz     = tag("cqz"),
                ituz    = tag("ituz"),
                country = tag("name")
            )
        }
    }

    /** Lookup via QRZ.com XML API (requires session key) */
    suspend fun lookupQrz(callsign: String, sessionKey: String): Result<CallsignInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://xmldata.qrz.com/xml/current/?s=$sessionKey;callsign=${callsign.uppercase()}"
                val req = Request.Builder().url(url).get().build()
                val resp = client.newCall(req).execute()
                val body = resp.body?.string() ?: throw Exception("Empty response")

                fun tag(t: String) = Regex("<$t>(.*?)</$t>", RegexOption.DOT_MATCHES_ALL)
                    .find(body)?.groupValues?.getOrNull(1)?.trim() ?: ""

                if (body.contains("<Error>")) throw Exception(tag("Error"))

                CallsignInfo(
                    call    = callsign.uppercase(),
                    name    = "${tag("fname")} ${tag("name")}".trim(),
                    qth     = "${tag("addr2")}, ${tag("state")}".trimEnd(',', ' '),
                    dxcc    = tag("dxcc"),
                    country = tag("country"),
                    cont    = tag("continent"),
                    cqz     = tag("cqzone"),
                    ituz    = tag("ituzone"),
                    grid    = tag("grid"),
                    email   = tag("email")
                )
            }
        }

    /** Authenticate with QRZ.com and retrieve session key */
    suspend fun getQrzSessionKey(user: String, pass: String): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://xmldata.qrz.com/xml/current/?username=$user;password=$pass;agent=RsLog"
                val req = Request.Builder().url(url).get().build()
                val resp = client.newCall(req).execute()
                val body = resp.body?.string() ?: throw Exception("Empty response")
                val key  = Regex("<Key>(.*?)</Key>").find(body)?.groupValues?.getOrNull(1)
                    ?: throw Exception("Auth failed: ${Regex("<Error>(.*?)</Error>").find(body)?.groupValues?.getOrNull(1)}")
                key
            }
        }
}

@Singleton
class DxClusterClient @Inject constructor() {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    /** Fetch recent DX spots from dxwatch.com or similar public API */
    suspend fun fetchSpots(limit: Int = 30): List<DxSpot> = withContext(Dispatchers.IO) {
        try {
            // dx.summit.fi offers JSON spots - fallback to parseable HTML
            val url = "https://dxsummit.fi/dx/1"
            val req = Request.Builder().url(url).get().build()
            val resp = client.newCall(req).execute()
            val body = resp.body?.string() ?: return@withContext emptyList()
            parseDxSummitHtml(body, limit)
        } catch (e: Exception) {
            Log.w("DxCluster", "Spot fetch failed: ${e.message}")
            emptyList()
        }
    }

    private fun parseDxSummitHtml(html: String, limit: Int): List<DxSpot> {
        val spots = mutableListOf<DxSpot>()
        val rowRegex = Regex("""<tr[^>]*>.*?</tr>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val tdRegex  = Regex("""<td[^>]*>(.*?)</td>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val stripHtml = Regex("<[^>]+>")
        for (row in rowRegex.findAll(html).take(limit + 5)) {
            val cells = tdRegex.findAll(row.value).map {
                stripHtml.replace(it.groupValues[1], "").trim()
            }.toList()
            if (cells.size >= 4) {
                val freq    = cells.getOrNull(0) ?: ""
                val dxCall  = cells.getOrNull(1) ?: ""
                val spotter = cells.getOrNull(2) ?: ""
                val info    = cells.getOrNull(3) ?: ""
                val time    = cells.getOrNull(4) ?: ""
                if (dxCall.isNotBlank() && freq.isNotBlank()) {
                    spots.add(DxSpot(
                        dxCall  = dxCall.uppercase(),
                        freq    = freq,
                        spotter = spotter,
                        info    = info,
                        time    = time,
                        band    = AdifUtil::class.java
                            .let { bandFromFreq(freq) }
                    ))
                }
            }
            if (spots.size >= limit) break
        }
        return spots
    }

    private fun bandFromFreq(freq: String): String {
        val f = freq.toDoubleOrNull() ?: return ""
        return when {
            f in 1800.0..2000.0  -> "160m"
            f in 3500.0..4000.0  -> "80m"
            f in 7000.0..7300.0  -> "40m"
            f in 10100.0..10150.0-> "30m"
            f in 14000.0..14350.0-> "20m"
            f in 18068.0..18168.0-> "17m"
            f in 21000.0..21450.0-> "15m"
            f in 24890.0..24990.0-> "12m"
            f in 28000.0..29700.0-> "10m"
            f in 50000.0..54000.0-> "6m"
            // kHz format
            f in 1.8..2.0    -> "160m"
            f in 3.5..4.0    -> "80m"
            f in 7.0..7.3    -> "40m"
            f in 14.0..14.35 -> "20m"
            f in 21.0..21.45 -> "15m"
            f in 28.0..29.7  -> "10m"
            else -> ""
        }
    }
}
