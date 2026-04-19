package com.radiosport.hamlog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.radiosport.hamlog.data.model.Qso
import com.radiosport.hamlog.data.prefs.PrefsManager
import com.radiosport.hamlog.data.repository.QsoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class SyncUiState(
    val isLoading: Boolean    = false,
    val isSignedIn: Boolean   = false,
    val cloudUser: String     = "",
    val cloudCount: Int       = 0,
    val unsyncedCount: Int    = 0,
    val lastPush: String      = "Never",
    val lastPull: String      = "Never",
    val autoSync: Boolean     = false,
    val message: String?      = null
)

@HiltViewModel
class SyncViewModel @Inject constructor(
    private val qsoRepo: QsoRepository,
    private val prefs: PrefsManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SyncUiState())
    val uiState: StateFlow<SyncUiState> = _uiState.asStateFlow()

    private var owner = ""
    private val db by lazy {
        try { FirebaseFirestore.getInstance() } catch (e: Exception) { null }
    }

    fun setOwner(call: String) {
        owner = call
        viewModelScope.launch {
            // Last push/pull from prefs
            prefs.getLastPushFlow(call).collect { push ->
                _uiState.update { it.copy(lastPush = push) }
            }
        }
        viewModelScope.launch {
            prefs.getLastPullFlow(call).collect { pull ->
                _uiState.update { it.copy(lastPull = pull) }
            }
        }
        viewModelScope.launch {
            prefs.getAutoSyncFlow(call).collect { auto ->
                _uiState.update { it.copy(autoSync = auto) }
            }
        }
        viewModelScope.launch {
            qsoRepo.getUnsyncedQsos(call).let { list ->
                _uiState.update { it.copy(unsyncedCount = list.size) }
            }
        }
        checkFirebaseConnection()
    }

    private fun checkFirebaseConnection() {
        val firestore = db ?: return
        viewModelScope.launch {
            try {
                // Quick ping — check collection exists
                val coll = firestore.collection("logs").document(owner)
                    .collection("qsos").limit(1).get().await()
                _uiState.update { it.copy(
                    isSignedIn = true,
                    cloudUser  = owner,
                    cloudCount = coll.size()
                )}
            } catch (e: Exception) {
                _uiState.update { it.copy(isSignedIn = false, cloudUser = "") }
            }
        }
    }

    // ── PUSH ────────────────────────────────────────────────────────────────

    fun pushToCloud(logVm: LogViewModel) {
        val firestore = db
        if (firestore == null) {
            _uiState.update { it.copy(message = "❌ Firebase not configured. Add google-services.json and rebuild.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = "⬆ Pushing to cloud…") }
            try {
                val qsos = qsoRepo.getAllQsos(owner)
                val coll = firestore.collection("logs").document(owner).collection("qsos")
                var pushed = 0
                qsos.chunked(400).forEach { chunk ->
                    val batch = firestore.batch()
                    chunk.forEach { q ->
                        val doc = coll.document(q.id)
                        batch.set(doc, qsoToMap(q), SetOptions.merge())
                        pushed++
                    }
                    batch.commit().await()
                }
                qsoRepo.markAllSynced(owner)
                val now = nowString()
                prefs.setLastPush(owner, now)
                _uiState.update { it.copy(
                    isLoading = false, lastPush = now, unsyncedCount = 0,
                    cloudCount = pushed,
                    message = "✅ Pushed $pushed QSOs to cloud ($now)"
                )}
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isLoading = false,
                    message = "❌ Push failed: ${e.message}"
                )}
            }
        }
    }

    // ── PULL ────────────────────────────────────────────────────────────────

    fun pullFromCloud(logVm: LogViewModel) {
        val firestore = db
        if (firestore == null) {
            _uiState.update { it.copy(message = "❌ Firebase not configured.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = "⬇ Pulling from cloud…") }
            try {
                val docs = firestore.collection("logs").document(owner)
                    .collection("qsos").get().await()
                val cloudQsos = docs.documents.mapNotNull { mapToQso(it.data ?: return@mapNotNull null, owner) }
                qsoRepo.mergeCloudeData(owner, cloudQsos)
                val now = nowString()
                prefs.setLastPull(owner, now)
                _uiState.update { it.copy(
                    isLoading = false, lastPull = now,
                    cloudCount = cloudQsos.size,
                    message = "✅ Pulled ${cloudQsos.size} QSOs from cloud ($now)"
                )}
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    isLoading = false,
                    message = "❌ Pull failed: ${e.message}"
                )}
            }
        }
    }

    // ── CLEAR CLOUD ──────────────────────────────────────────────────────────

    fun clearCloudData() {
        val firestore = db ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, message = "🗑 Clearing cloud…") }
            try {
                val docs = firestore.collection("logs").document(owner)
                    .collection("qsos").get().await()
                val batch = firestore.batch()
                docs.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
                _uiState.update { it.copy(
                    isLoading = false, cloudCount = 0,
                    message = "✅ Cloud data cleared"
                )}
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, message = "❌ ${e.message}") }
            }
        }
    }

    fun setAutoSync(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setAutoSync(owner, enabled)
            _uiState.update { it.copy(autoSync = enabled) }
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun nowString() =
        SimpleDateFormat("yyyy-MM-dd HH:mm UTC", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date())

    private fun qsoToMap(q: Qso): Map<String, Any?> = mapOf(
        "id" to q.id, "call" to q.call, "date" to q.date, "time" to q.time,
        "band" to q.band, "mode" to q.mode, "freq" to q.freq,
        "rstSent" to q.rstSent, "rstRcvd" to q.rstRcvd,
        "name" to q.name, "qth" to q.qth, "dxcc" to q.dxcc,
        "cqz" to q.cqz, "ituz" to q.ituz, "cont" to q.cont,
        "grid" to q.grid, "power" to q.power, "notes" to q.notes,
        "lotwSent" to q.lotwSent, "lotwConfirmed" to q.lotwConfirmed,
        "qslSentStatus" to q.qslSentStatus, "qslRcvdStatus" to q.qslRcvdStatus,
        "qslVia" to q.qslVia, "qslEmail" to q.qslEmail,
        "qslEmailSent" to q.qslEmailSent, "qslPrinted" to q.qslPrinted,
        "loggedAt" to q.loggedAt, "owner" to q.owner, "synced" to true
    )

    private fun mapToQso(m: Map<String, Any?>, ownerCall: String): Qso? {
        val call = m["call"] as? String ?: return null
        return Qso(
            id    = m["id"] as? String ?: return null,
            call  = call,
            date  = m["date"] as? String ?: "",
            time  = m["time"] as? String ?: "",
            band  = m["band"] as? String ?: "",
            mode  = m["mode"] as? String ?: "",
            freq  = m["freq"] as? String ?: "",
            rstSent = m["rstSent"] as? String ?: "59",
            rstRcvd = m["rstRcvd"] as? String ?: "59",
            name  = m["name"] as? String ?: "",
            qth   = m["qth"] as? String ?: "",
            dxcc  = m["dxcc"] as? String ?: "",
            cqz   = m["cqz"] as? String ?: "",
            ituz  = m["ituz"] as? String ?: "",
            cont  = m["cont"] as? String ?: "",
            grid  = m["grid"] as? String ?: "",
            power = m["power"] as? String ?: "",
            notes = m["notes"] as? String ?: "",
            lotwSent      = m["lotwSent"] as? Boolean ?: false,
            lotwConfirmed = m["lotwConfirmed"] as? Boolean ?: false,
            qslSentStatus = m["qslSentStatus"] as? String ?: "none",
            qslRcvdStatus = m["qslRcvdStatus"] as? String ?: "none",
            qslVia        = m["qslVia"] as? String ?: "",
            qslEmail      = m["qslEmail"] as? String ?: "",
            qslEmailSent  = m["qslEmailSent"] as? Boolean ?: false,
            qslPrinted    = m["qslPrinted"] as? Boolean ?: false,
            loggedAt      = (m["loggedAt"] as? Long) ?: System.currentTimeMillis(),
            owner         = ownerCall,
            synced        = true
        )
    }
}
