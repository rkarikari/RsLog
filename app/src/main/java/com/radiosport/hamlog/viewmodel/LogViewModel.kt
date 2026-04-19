package com.radiosport.hamlog.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.radiosport.hamlog.data.model.*
import com.radiosport.hamlog.data.prefs.PrefsManager
import com.radiosport.hamlog.data.repository.QsoRepository
import com.radiosport.hamlog.util.AdifUtil
import com.radiosport.hamlog.util.CallsignLookup
import com.radiosport.hamlog.util.DxccData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class LogUiState(
    // Form state
    val call: String      = "",
    val date: String      = todayDate(),
    val time: String      = currentUtcTime(),
    val band: String      = "20m",
    val mode: String      = "SSB",
    val freq: String      = "14.225",
    val rstSent: String   = "59",
    val rstRcvd: String   = "59",
    val name: String      = "",
    val qth: String       = "",
    val dxcc: String      = "",
    val cqz: String       = "",
    val ituz: String      = "",
    val cont: String      = "",
    val grid: String      = "",
    val power: String     = "100",
    val notes: String     = "",
    // UI
    val isLogging: Boolean       = false,
    val toast: String?           = null,
    val lookupInfo: CallsignInfo?= null,
    val isLooking: Boolean       = false,
    val editingQso: Qso?         = null,
    val showDeleteConfirm: Boolean = false,
    val qsoToDelete: Qso?        = null,
    // Filter
    val searchQuery: String = "",
    val filterBand: String  = "All",
    val filterMode: String  = "All",
    // Import
    val importMsg: String   = "",
    val adifPreview: String = "",
)

private fun todayDate(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun currentUtcTime(): String =
    SimpleDateFormat("HHmm", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date())

@HiltViewModel
class LogViewModel @Inject constructor(
    private val qsoRepo: QsoRepository,
    private val prefs: PrefsManager,
    private val lookup: CallsignLookup
) : ViewModel() {

    private val _uiState = MutableStateFlow(LogUiState())
    val uiState: StateFlow<LogUiState> = _uiState.asStateFlow()

    private val _owner = MutableStateFlow("")
    val owner: StateFlow<String> = _owner.asStateFlow()

    private val _settings = MutableStateFlow(StationSettings())
    val settings: StateFlow<StationSettings> = _settings.asStateFlow()

    private var _allQsos = MutableStateFlow<List<Qso>>(emptyList())

    val qsos: StateFlow<List<Qso>> = combine(
        _allQsos,
        _uiState.map { it.searchQuery },
        _uiState.map { it.filterBand },
        _uiState.map { it.filterMode }
    ) { all, query, band, mode ->
        all.filter { q ->
            val matchQ = query.isBlank() || listOf(q.call, q.name, q.qth, q.dxcc, q.notes)
                .any { it.contains(query, ignoreCase = true) }
            val matchB = band == "All" || q.band == band
            val matchM = mode == "All" || q.mode == mode
            matchQ && matchB && matchM
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentQsos: StateFlow<List<Qso>> =
        _allQsos.map { it.take(20) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val qsoCount: StateFlow<Int> = _allQsos.map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val dxccCount: StateFlow<Int> = _allQsos.map { list ->
        list.map { it.dxcc }.filter { it.isNotBlank() }.toSet().size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun setOwner(call: String) {
        _owner.value = call
        viewModelScope.launch {
            qsoRepo.getQsos(call).collect { list ->
                _allQsos.value = list
            }
        }
        viewModelScope.launch {
            prefs.getSettingsFlow(call).collect { s ->
                _settings.value = s
                _uiState.update { it.copy(
                    power = s.defPower,
                    rstSent = "59",
                    rstRcvd = "59"
                )}
            }
        }
    }

    // ── Form Update ──────────────────────────────────────────────────────────

    fun updateCall(v: String)    = _uiState.update { it.copy(call = v.uppercase()) }
    fun updateDate(v: String)    = _uiState.update { it.copy(date = v) }
    fun updateTime(v: String)    = _uiState.update { it.copy(time = v) }
    fun updateBand(v: String)    {
        val freq = Qso.BAND_FREQS[v] ?: _uiState.value.freq
        _uiState.update { it.copy(band = v, freq = freq) }
    }
    fun updateMode(v: String)    = _uiState.update { it.copy(mode = v) }
    fun updateFreq(v: String)    = _uiState.update { it.copy(freq = v) }
    fun updateRstSent(v: String) = _uiState.update { it.copy(rstSent = v) }
    fun updateRstRcvd(v: String) = _uiState.update { it.copy(rstRcvd = v) }
    fun updateName(v: String)    = _uiState.update { it.copy(name = v) }
    fun updateQth(v: String)     = _uiState.update { it.copy(qth = v) }
    fun updateDxcc(v: String)    = _uiState.update { it.copy(dxcc = v) }
    fun updateGrid(v: String)    = _uiState.update { it.copy(grid = v) }
    fun updatePower(v: String)   = _uiState.update { it.copy(power = v) }
    fun updateNotes(v: String)   = _uiState.update { it.copy(notes = v) }
    fun updateSearch(v: String)  = _uiState.update { it.copy(searchQuery = v) }
    fun setFilterBand(v: String) = _uiState.update { it.copy(filterBand = v) }
    fun setFilterMode(v: String) = _uiState.update { it.copy(filterMode = v) }

    fun setTimeNow() = _uiState.update { it.copy(time = currentUtcTime()) }
    fun setDateToday() = _uiState.update { it.copy(date = todayDate()) }

    // ── Callsign Lookup ──────────────────────────────────────────────────────

    fun lookupCallsign() {
        val call = _uiState.value.call.uppercase().trim()
        if (call.length < 3) return
        // Try DXCC from local data first
        val dxcc = DxccData.lookup(call)
        if (dxcc != null) {
            _uiState.update { it.copy(
                dxcc = dxcc.name, cqz = dxcc.cq.toString(), ituz = dxcc.itu.toString(), cont = dxcc.cont
            )}
        }
        // Fetch full info from network
        viewModelScope.launch {
            _uiState.update { it.copy(isLooking = true) }
            val result = lookup.lookupHamQth(call)
            result.onSuccess { info ->
                _uiState.update { it.copy(
                    isLooking  = false,
                    lookupInfo = info,
                    name  = info.name.ifBlank { it.name },
                    qth   = info.qth.ifBlank  { it.qth },
                    dxcc  = info.dxcc.ifBlank { it.dxcc },
                    cqz   = info.cqz.ifBlank  { it.cqz },
                    ituz  = info.ituz.ifBlank { it.ituz },
                    cont  = info.cont.ifBlank { it.cont },
                    grid  = info.grid.ifBlank { it.grid }
                )}
            }
            result.onFailure {
                _uiState.update { it.copy(isLooking = false) }
            }
        }
    }

    // ── Log QSO ─────────────────────────────────────────────────────────────

    fun logQso() {
        val s = _uiState.value
        if (s.call.isBlank()) { showToast("Callsign is required"); return }
        if (s.band.isBlank()) { showToast("Band is required"); return }
        if (s.mode.isBlank()) { showToast("Mode is required"); return }

        viewModelScope.launch {
            _uiState.update { it.copy(isLogging = true) }
            val qso = Qso(
                call = s.call.uppercase(), date = s.date, time = s.time,
                band = s.band, mode = s.mode, freq = s.freq,
                rstSent = s.rstSent, rstRcvd = s.rstRcvd,
                name = s.name, qth = s.qth, dxcc = s.dxcc,
                cqz = s.cqz, ituz = s.ituz, cont = s.cont,
                grid = s.grid, power = s.power, notes = s.notes,
                owner = _owner.value
            )
            if (s.editingQso != null) {
                qsoRepo.updateQso(qso.copy(id = s.editingQso.id))
                showToast("QSO updated ✓")
            } else {
                qsoRepo.insertQso(qso)
                showToast("QSO logged: ${qso.call} on ${qso.band} ${qso.mode} ✓")
            }
            clearForm()
        }
    }

    private fun clearForm() {
        val s = _settings.value
        _uiState.update { it.copy(
            isLogging  = false,
            call = "", name = "", qth = "", dxcc = "", cqz = "",
            ituz = "", cont = "", grid = "", notes = "",
            rstSent = "59", rstRcvd = "59",
            date = todayDate(), time = currentUtcTime(),
            power = s.defPower, editingQso = null, lookupInfo = null
        )}
    }

    fun editQso(qso: Qso) {
        _uiState.update { it.copy(
            editingQso = qso, call = qso.call, date = qso.date, time = qso.time,
            band = qso.band, mode = qso.mode, freq = qso.freq,
            rstSent = qso.rstSent, rstRcvd = qso.rstRcvd, name = qso.name,
            qth = qso.qth, dxcc = qso.dxcc, cqz = qso.cqz, ituz = qso.ituz,
            cont = qso.cont, grid = qso.grid, power = qso.power, notes = qso.notes
        )}
    }

    fun cancelEdit() = clearForm()

    fun promptDelete(qso: Qso) = _uiState.update { it.copy(showDeleteConfirm = true, qsoToDelete = qso) }
    fun cancelDelete()          = _uiState.update { it.copy(showDeleteConfirm = false, qsoToDelete = null) }
    fun confirmDelete() {
        val q = _uiState.value.qsoToDelete ?: return
        viewModelScope.launch {
            qsoRepo.deleteQso(q)
            showToast("QSO deleted")
            _uiState.update { it.copy(showDeleteConfirm = false, qsoToDelete = null) }
        }
    }

    fun deleteAllQsos() {
        viewModelScope.launch {
            qsoRepo.deleteAllQsos(_owner.value)
            showToast("All QSOs cleared")
        }
    }

    // ── ADIF Export ──────────────────────────────────────────────────────────

    suspend fun generateAdifText(lotwMode: Boolean = false): String {
        val qsos = qsoRepo.getAllQsos(_owner.value)
        return AdifUtil.exportAdif(qsos, _settings.value, lotwMode)
    }

    suspend fun generateCsvText(): String {
        val qsos = qsoRepo.getAllQsos(_owner.value)
        return AdifUtil.exportCsv(qsos)
    }

    fun shareAdif(context: Context, lotwMode: Boolean = false) {
        viewModelScope.launch {
            val text = generateAdifText(lotwMode)
            val fileName = "${_owner.value}_${SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())}.adi"
            val file = File(context.cacheDir, fileName)
            file.writeText(text)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "ADIF Log Export - ${_owner.value}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share ADIF File"))
        }
    }

    // ── ADIF Import ──────────────────────────────────────────────────────────

    fun importAdif(raw: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(importMsg = "Importing…") }
            val result = AdifUtil.parseAdif(raw, _owner.value)
            qsoRepo.importQsos(result.qsos)
            val msg = "✅ Imported ${result.qsos.size} QSOs" +
                (if (result.skipped > 0) " | Skipped: ${result.skipped}" else "") +
                (if (result.errors > 0) " | Errors: ${result.errors}" else "")
            _uiState.update { it.copy(importMsg = msg) }
            showToast(msg)
        }
    }

    fun importAdifFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val raw = context.contentResolver.openInputStream(uri)?.reader()?.readText() ?: ""
                importAdif(raw)
            } catch (e: Exception) {
                _uiState.update { it.copy(importMsg = "❌ Failed to read file: ${e.message}") }
            }
        }
    }

    // ── LoTW ─────────────────────────────────────────────────────────────────

    fun markAllLotwSent() {
        viewModelScope.launch {
            qsoRepo.markAllLotwSent(_owner.value)
            showToast("All QSOs marked as LoTW sent")
        }
    }

    fun resetLotwStatus() {
        viewModelScope.launch {
            qsoRepo.resetLotwStatus(_owner.value)
            showToast("LoTW status reset")
        }
    }

    fun importLotwConfirmations(raw: String) {
        viewModelScope.launch {
            val result = AdifUtil.parseAdif(raw, _owner.value)
            var matched = 0
            val all = qsoRepo.getAllQsos(_owner.value)
            result.qsos.forEach { confirmed ->
                val local = all.firstOrNull { q ->
                    q.call == confirmed.call &&
                    q.date == confirmed.date &&
                    q.band == confirmed.band
                }
                if (local != null) {
                    qsoRepo.updateQso(local.copy(lotwConfirmed = true, lotwSent = true))
                    matched++
                }
            }
            showToast("LoTW: $matched confirmations matched")
        }
    }

    // ── QSL ──────────────────────────────────────────────────────────────────

    fun updateQslStatus(qso: Qso, sent: String, rcvd: String) {
        viewModelScope.launch {
            qsoRepo.updateQso(qso.copy(qslSentStatus = sent, qslRcvdStatus = rcvd))
        }
    }

    fun markAllQslSent() {
        viewModelScope.launch {
            val all = qsoRepo.getAllQsos(_owner.value)
            all.forEach { q ->
                if (q.qslSentStatus == "none")
                    qsoRepo.updateQso(q.copy(qslSentStatus = "sent"))
            }
            showToast("All QSOs marked as QSL sent")
        }
    }

    // ── Statistics ────────────────────────────────────────────────────────────

    suspend fun getBandBreakdown()  = qsoRepo.getBandBreakdown(_owner.value)
    suspend fun getModeBreakdown()  = qsoRepo.getModeBreakdown(_owner.value)
    suspend fun getTopDxcc()        = qsoRepo.getTopDxcc(_owner.value)
    suspend fun getContinents()     = qsoRepo.getContinentBreakdown(_owner.value)

    // ── Helpers ──────────────────────────────────────────────────────────────

    fun showToast(msg: String) = _uiState.update { it.copy(toast = msg) }
    fun clearToast() = _uiState.update { it.copy(toast = null) }
}
