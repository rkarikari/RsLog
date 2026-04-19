package com.radiosport.hamlog.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.radiosport.hamlog.data.model.Qso

@Entity(
    tableName = "qsos",
    indices = [
        Index(value = ["owner"]),
        Index(value = ["call"]),
        Index(value = ["date"]),
        Index(value = ["band"]),
        Index(value = ["mode"])
    ]
)
data class QsoEntity(
    @PrimaryKey val id: String,
    val call: String,
    val date: String,
    val time: String,
    val band: String,
    val mode: String,
    val freq: String,
    @ColumnInfo(name = "rst_sent")    val rstSent: String,
    @ColumnInfo(name = "rst_rcvd")    val rstRcvd: String,
    val name: String,
    val qth: String,
    val dxcc: String,
    val cqz: String,
    val ituz: String,
    val cont: String,
    val grid: String,
    val power: String,
    val notes: String,
    @ColumnInfo(name = "lotw_sent")       val lotwSent: Boolean,
    @ColumnInfo(name = "lotw_confirmed")  val lotwConfirmed: Boolean,
    @ColumnInfo(name = "qsl_sent_status") val qslSentStatus: String,
    @ColumnInfo(name = "qsl_rcvd_status") val qslRcvdStatus: String,
    @ColumnInfo(name = "qsl_via")         val qslVia: String,
    @ColumnInfo(name = "qsl_email")       val qslEmail: String,
    @ColumnInfo(name = "qsl_email_sent")  val qslEmailSent: Boolean,
    @ColumnInfo(name = "qsl_printed")     val qslPrinted: Boolean,
    @ColumnInfo(name = "logged_at")       val loggedAt: Long,
    val owner: String,
    val synced: Boolean
)

fun QsoEntity.toModel() = Qso(
    id = id, call = call, date = date, time = time, band = band, mode = mode,
    freq = freq, rstSent = rstSent, rstRcvd = rstRcvd, name = name, qth = qth,
    dxcc = dxcc, cqz = cqz, ituz = ituz, cont = cont, grid = grid, power = power,
    notes = notes, lotwSent = lotwSent, lotwConfirmed = lotwConfirmed,
    qslSentStatus = qslSentStatus, qslRcvdStatus = qslRcvdStatus,
    qslVia = qslVia, qslEmail = qslEmail, qslEmailSent = qslEmailSent,
    qslPrinted = qslPrinted, loggedAt = loggedAt, owner = owner, synced = synced
)

fun Qso.toEntity() = QsoEntity(
    id = id, call = call, date = date, time = time, band = band, mode = mode,
    freq = freq, rstSent = rstSent, rstRcvd = rstRcvd, name = name, qth = qth,
    dxcc = dxcc, cqz = cqz, ituz = ituz, cont = cont, grid = grid, power = power,
    notes = notes, lotwSent = lotwSent, lotwConfirmed = lotwConfirmed,
    qslSentStatus = qslSentStatus, qslRcvdStatus = qslRcvdStatus,
    qslVia = qslVia, qslEmail = qslEmail, qslEmailSent = qslEmailSent,
    qslPrinted = qslPrinted, loggedAt = loggedAt, owner = owner, synced = synced
)
