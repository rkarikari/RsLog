package com.radiosport.hamlog.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.radiosport.hamlog.data.model.User
import com.radiosport.hamlog.data.model.UserRole

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val callsign: String,
    val name: String,
    val qth: String,
    val role: String,           // "admin" or "user"
    @ColumnInfo(name = "password_hash") val passwordHash: String,
    @ColumnInfo(name = "google_sub")    val googleSub: String,
    @ColumnInfo(name = "google_email")  val googleEmail: String,
    @ColumnInfo(name = "google_pic")    val googlePicUrl: String,
    val approved: Boolean,
    val pending: Boolean,
    @ColumnInfo(name = "created_at")    val createdAt: Long
)

fun UserEntity.toModel() = User(
    callsign = callsign, name = name, qth = qth,
    role = if (role == "admin") UserRole.ADMIN else UserRole.USER,
    passwordHash = passwordHash, googleSub = googleSub,
    googleEmail = googleEmail, googlePicUrl = googlePicUrl,
    approved = approved, pending = pending, createdAt = createdAt
)

fun User.toEntity() = UserEntity(
    callsign = callsign, name = name, qth = qth,
    role = role.name.lowercase(), passwordHash = passwordHash,
    googleSub = googleSub, googleEmail = googleEmail,
    googlePicUrl = googlePicUrl, approved = approved,
    pending = pending, createdAt = createdAt
)
