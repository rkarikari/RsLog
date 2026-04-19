package com.radiosport.hamlog.data.model

data class User(
    val callsign: String,
    val name: String = "",
    val qth: String = "",
    val role: UserRole = UserRole.USER,
    val passwordHash: String = "",
    val googleSub: String = "",
    val googleEmail: String = "",
    val googlePicUrl: String = "",
    val approved: Boolean = false,
    val pending: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

enum class UserRole {
    ADMIN, USER;

    val label get() = when (this) {
        ADMIN -> "Admin"
        USER  -> "Operator"
    }
}

data class StationSettings(
    val myCall: String    = "",
    val myName: String    = "",
    val myQth: String     = "",
    val myGrid: String    = "",
    val myDxcc: String    = "",
    val myCqz: String     = "",
    val myItu: String     = "",
    val defPower: String  = "100",
    val rig: String       = "",
    val antenna: String   = "",
    val software: String  = "",
    val lotwUser: String  = "",
    val lotwLoc: String   = "",
    // QSL defaults
    val qslMyCall: String      = "",
    val qslMyName: String      = "",
    val qslMyQth: String       = "",
    val qslMyGrid: String      = "",
    val qslMessage: String     = "Thanks for the QSO! 73",
    val qslEmailFrom: String   = "",
    val qslEmailSubject: String= "QSL Card from {MYCALL}",
    // Sync
    val autoSync: Boolean = false,
    val autoPull: Boolean = false,
    // Callsign lookup
    val qrzUser: String   = "",
    val qrzPass: String   = "",
    val lookupSource: String = "qrz" // qrz | hamqth
)

data class DxSpot(
    val dxCall: String,
    val freq: String,
    val spotter: String,
    val info: String,
    val time: String,
    val band: String = "",
    val mode: String = ""
)

data class CallsignInfo(
    val call: String,
    val name: String = "",
    val qth: String  = "",
    val dxcc: String = "",
    val cqz: String  = "",
    val ituz: String = "",
    val grid: String = "",
    val cont: String = "",
    val email: String= "",
    val country: String = ""
)
