package com.radiosport.hamlog.util

import com.radiosport.hamlog.data.model.Qso
import com.radiosport.hamlog.data.model.StationSettings
import java.text.SimpleDateFormat
import java.util.*

object AdifUtil {

    // ── EXPORT ──────────────────────────────────────────────────────────────

    fun exportAdif(qsos: List<Qso>, settings: StationSettings, lotwMode: Boolean = false): String {
        val sb = StringBuilder()
        val appVer = "RsLog v1.001"
        sb.appendLine("RsLog ADIF Export")
        sb.appendLine("Generated: ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())}")
        sb.appendLine("Station: ${settings.myCall}")
        sb.appendLine("<ADIF_VER:5>3.1.4")
        sb.appendLine("<PROGRAMID:${appVer.length}>$appVer")
        if (lotwMode) sb.appendLine("<APP_LOTW_LASTQSORX:0>")
        sb.appendLine("<EOH>")
        sb.appendLine()

        qsos.forEach { q ->
            sb.append(field("CALL",          q.call))
            sb.append(field("QSO_DATE",      q.date.replace("-", "")))
            sb.append(field("TIME_ON",       q.time.padStart(4, '0') + "00"))
            sb.append(field("BAND",          q.band))
            sb.append(field("MODE",          adifMode(q.mode)))
            if (q.freq.isNotBlank()) sb.append(field("FREQ", q.freq))
            sb.append(field("RST_SENT",      q.rstSent.ifBlank { "59" }))
            sb.append(field("RST_RCVD",      q.rstRcvd.ifBlank { "59" }))
            if (q.name.isNotBlank())  sb.append(field("NAME",    q.name))
            if (q.qth.isNotBlank())   sb.append(field("QTH",     q.qth))
            if (q.dxcc.isNotBlank())  sb.append(field("DXCC",    q.dxcc))
            if (q.cqz.isNotBlank())   sb.append(field("CQZ",     q.cqz))
            if (q.ituz.isNotBlank())  sb.append(field("ITUZ",    q.ituz))
            if (q.cont.isNotBlank())  sb.append(field("CONT",    q.cont))
            if (q.grid.isNotBlank())  sb.append(field("GRIDSQUARE", q.grid))
            if (q.power.isNotBlank()) sb.append(field("TX_PWR",  q.power))
            if (q.notes.isNotBlank()) sb.append(field("COMMENT", q.notes))
            if (q.qslSentStatus != "none") sb.append(field("QSL_SENT", q.qslSentStatus.first().uppercaseChar().toString()))
            if (q.qslRcvdStatus != "none") sb.append(field("QSL_RCVD", q.qslRcvdStatus.first().uppercaseChar().toString()))
            if (q.lotwSent)       sb.append(field("APP_LOTW_QSO_UPLOAD_STATUS", "Y"))
            if (q.lotwConfirmed)  sb.append(field("APP_LOTW_QSO_VERIFY_STATUS", "Y"))

            // LoTW-required station fields
            val myCall = settings.myCall.ifBlank { q.owner }
            sb.append(field("STATION_CALLSIGN", myCall))
            if (settings.myGrid.isNotBlank()) {
                sb.append(field("MY_GRIDSQUARE",       settings.myGrid))
                sb.append(field("APP_LOTW_MYGRID",     settings.myGrid))
            }
            if (settings.myCqz.isNotBlank())  sb.append(field("MY_CQ_ZONE",  settings.myCqz))
            if (settings.myItu.isNotBlank())  sb.append(field("MY_ITU_ZONE", settings.myItu))

            sb.appendLine("<EOR>")
            sb.appendLine()
        }

        return sb.toString()
    }

    private fun field(tag: String, value: String): String {
        val v = value.trim()
        return if (v.isEmpty()) "" else "<$tag:${v.length}>$v\n"
    }

    private fun adifMode(mode: String): String = when (mode.uppercase()) {
        "FT8"   -> "FT8"
        "FT4"   -> "FT4"
        "WSPR"  -> "WSPR"
        "JT65"  -> "JT65"
        "JT9"   -> "JT9"
        "RTTY"  -> "RTTY"
        "PSK31" -> "PSK31"
        "AM"    -> "AM"
        "FM"    -> "FM"
        "SSB", "USB", "LSB" -> "SSB"
        "CW"    -> "CW"
        else    -> mode
    }

    // ── IMPORT ──────────────────────────────────────────────────────────────

    data class ImportResult(
        val qsos: List<Qso>,
        val skipped: Int = 0,
        val errors: Int = 0
    )

    fun parseAdif(raw: String, owner: String): ImportResult {
        val qsos = mutableListOf<Qso>()
        var skipped = 0
        var errors  = 0

        // Strip header (everything before <EOH>)
        val body = if (raw.contains("<EOH>", ignoreCase = true)) {
            raw.substringAfter("<EOH>", raw)
        } else raw

        // Split on <EOR>
        val records = body.split(Regex("<EOR>", RegexOption.IGNORE_CASE))

        for (record in records) {
            val trimmed = record.trim()
            if (trimmed.isBlank()) continue
            try {
                val fields = parseFields(trimmed)
                val call = fields["CALL"] ?: continue
                if (call.isBlank()) { skipped++; continue }

                val rawDate = fields["QSO_DATE"] ?: ""
                val date = formatDate(rawDate)
                val rawTime = fields["TIME_ON"] ?: fields["TIME_OFF"] ?: ""
                val time = rawTime.take(4)

                val qso = Qso(
                    call = call.uppercase(),
                    date = date,
                    time = time,
                    band = fields["BAND"] ?: bandFromFreq(fields["FREQ"] ?: ""),
                    mode = fields["MODE"] ?: "",
                    freq = fields["FREQ"] ?: "",
                    rstSent = fields["RST_SENT"] ?: "59",
                    rstRcvd = fields["RST_RCVD"] ?: "59",
                    name = fields["NAME"] ?: "",
                    qth  = fields["QTH"] ?: "",
                    dxcc = fields["DXCC"] ?: fields["COUNTRY"] ?: "",
                    cqz  = fields["CQZ"] ?: "",
                    ituz = fields["ITUZ"] ?: "",
                    cont = fields["CONT"] ?: "",
                    grid = fields["GRIDSQUARE"] ?: fields["MY_GRIDSQUARE"] ?: "",
                    power= fields["TX_PWR"] ?: "",
                    notes= fields["COMMENT"] ?: fields["REMARKS"] ?: "",
                    lotwSent = fields["APP_LOTW_QSO_UPLOAD_STATUS"]?.equals("Y", true) == true,
                    lotwConfirmed = fields["APP_LOTW_QSO_VERIFY_STATUS"]?.equals("Y", true) == true,
                    qslSentStatus = qslStatus(fields["QSL_SENT"]),
                    qslRcvdStatus = qslStatus(fields["QSL_RCVD"]),
                    qslVia = fields["QSL_VIA"] ?: "",
                    owner = owner,
                    loggedAt = System.currentTimeMillis()
                )
                qsos.add(qso)
            } catch (e: Exception) {
                errors++
            }
        }

        return ImportResult(qsos, skipped, errors)
    }

    private fun parseFields(record: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        val regex = Regex("<([A-Za-z0-9_]+)(?::\\d+(?::[A-Za-z])?)?>([^<]*)", RegexOption.DOT_MATCHES_ALL)
        for (match in regex.findAll(record)) {
            val tag   = match.groupValues[1].uppercase()
            val value = match.groupValues[2].trim()
            if (tag != "EOH" && tag != "EOR") map[tag] = value
        }
        return map
    }

    private fun formatDate(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.length >= 8) {
            "${digits.substring(0,4)}-${digits.substring(4,6)}-${digits.substring(6,8)}"
        } else raw
    }

    private fun qslStatus(raw: String?): String = when (raw?.uppercase()) {
        "Y"  -> "confirmed"
        "S"  -> "sent"
        "R"  -> "confirmed"
        else -> "none"
    }

    private fun bandFromFreq(freq: String): String {
        val f = freq.toDoubleOrNull() ?: return ""
        return when {
            f in 1.8..2.0    -> "160m"
            f in 3.5..4.0    -> "80m"
            f in 5.3..5.4    -> "60m"
            f in 7.0..7.3    -> "40m"
            f in 10.1..10.15 -> "30m"
            f in 14.0..14.35 -> "20m"
            f in 18.0..18.17 -> "17m"
            f in 21.0..21.45 -> "15m"
            f in 24.8..25.0  -> "12m"
            f in 28.0..29.7  -> "10m"
            f in 50.0..54.0  -> "6m"
            f in 144.0..148.0-> "2m"
            f in 420.0..450.0-> "70cm"
            else -> ""
        }
    }

    // ── CSV EXPORT ──────────────────────────────────────────────────────────

    fun exportCsv(qsos: List<Qso>): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Time,Call,Band,Mode,Freq,RST Sent,RST Rcvd,Name,QTH,DXCC,CQ Zone,ITU Zone,Grid,Power,LoTW Sent,LoTW Confirmed,QSL Sent,QSL Rcvd,Notes")
        qsos.forEach { q ->
            sb.appendLine(listOf(
                q.date, q.time, q.call, q.band, q.mode, q.freq,
                q.rstSent, q.rstRcvd, csv(q.name), csv(q.qth), csv(q.dxcc),
                q.cqz, q.ituz, q.grid, q.power,
                if (q.lotwSent) "Y" else "N",
                if (q.lotwConfirmed) "Y" else "N",
                q.qslSentStatus, q.qslRcvdStatus, csv(q.notes)
            ).joinToString(","))
        }
        return sb.toString()
    }

    private fun csv(s: String) = if (s.contains(',') || s.contains('"')) "\"${s.replace("\"","\"\"")}\""  else s
}
