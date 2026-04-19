@file:OptIn(ExperimentalMaterial3Api::class)
package com.radiosport.hamlog.ui.log


import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.radiosport.hamlog.data.model.Qso
import com.radiosport.hamlog.ui.components.*
import com.radiosport.hamlog.ui.navigation.Route
import com.radiosport.hamlog.ui.theme.*
import com.radiosport.hamlog.viewmodel.AuthViewModel
import com.radiosport.hamlog.viewmodel.LogViewModel
import com.radiosport.hamlog.viewmodel.currentUtcTime
import kotlinx.coroutines.delay

@Composable
fun LogScreen(
    onNavigate: (String) -> Unit,
    logVm: LogViewModel  = hiltViewModel(),
    authVm: AuthViewModel = hiltViewModel()
) {
    val state   by logVm.uiState.collectAsState()
    val userCall by authVm.currentUserCall.collectAsState()
    val recent  by logVm.recentQsos.collectAsState()
    val count   by logVm.qsoCount.collectAsState()
    val dxcc    by logVm.dxccCount.collectAsState()
    val authState by authVm.uiState.collectAsState()

    // Live UTC clock
    var utcTime by remember { mutableStateOf(currentUtcTime()) }
    LaunchedEffect(Unit) {
        while (true) { utcTime = currentUtcTime(); delay(1000) }
    }

    // Set owner when user logs in
    LaunchedEffect(userCall) {
        userCall?.let { logVm.setOwner(it) }
    }

    // Toast
    state.toast?.let { msg ->
        LaunchedEffect(msg) {
            delay(2800)
            logVm.clearToast()
        }
    }

    Scaffold(
        containerColor = BgBase,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("📡", fontSize = 18.sp)
                        Column {
                            Text("RsLog", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextBright)
                            Text(userCall ?: "", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgSurface),
                actions = {
                    UtcClockDisplay("🕐 $utcTime UTC")
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = { authVm.logout() }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = TextMuted)
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(onNavigate = onNavigate, currentRoute = Route.Log.path,
                pendingCount = authState.pendingUsers.size)
        },
        snackbarHost = {
            state.toast?.let {
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    containerColor = BgElevated,
                    contentColor   = TextPrimary
                ) { Text(it) }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Stats row
            item { StatsRow(count, dxcc) }

            // Delete confirm
            if (state.showDeleteConfirm) {
                item {
                    ConfirmDialog(
                        title = "Delete QSO",
                        message = "Delete QSO with ${state.qsoToDelete?.call}? This cannot be undone.",
                        confirmLabel = "Delete",
                        onConfirm = { logVm.confirmDelete() },
                        onDismiss = { logVm.cancelDelete() }
                    )
                }
            }

            // QSO Entry form
            item {
                QsoEntryCard(
                    state   = state,
                    onCallChange  = logVm::updateCall,
                    onDateChange  = logVm::updateDate,
                    onTimeChange  = logVm::updateTime,
                    onBandChange  = logVm::updateBand,
                    onModeChange  = logVm::updateMode,
                    onFreqChange  = logVm::updateFreq,
                    onRstSentChange = logVm::updateRstSent,
                    onRstRcvdChange = logVm::updateRstRcvd,
                    onNameChange  = logVm::updateName,
                    onQthChange   = logVm::updateQth,
                    onDxccChange  = logVm::updateDxcc,
                    onGridChange  = logVm::updateGrid,
                    onPowerChange = logVm::updatePower,
                    onNotesChange = logVm::updateNotes,
                    onLookup      = logVm::lookupCallsign,
                    onLog         = logVm::logQso,
                    onCancelEdit  = logVm::cancelEdit,
                    onTimeNow     = logVm::setTimeNow
                )
            }

            // Recent QSOs
            item {
                HamCard(modifier = Modifier.fillMaxWidth()) {
                    CardTitle(text = "Recent QSOs", badge = "${recent.size}", icon = "🕐")
                }
            }
            items(recent, key = { it.id }) { qso ->
                RecentQsoItem(
                    qso      = qso,
                    onEdit   = { logVm.editQso(it) },
                    onDelete = { logVm.promptDelete(it) }
                )
            }
            if (recent.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📭", fontSize = 32.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("No QSOs logged yet", color = TextMuted)
                            Text("Log your first contact above", color = TextMuted, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsRow(count: Int, dxcc: Int) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatCard("$count", "Total QSOs", color = Primary, modifier = Modifier.weight(1f))
        StatCard("$dxcc", "DXCC", color = AccentCyan, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun QsoEntryCard(
    state: com.radiosport.hamlog.viewmodel.LogUiState,
    onCallChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onBandChange: (String) -> Unit,
    onModeChange: (String) -> Unit,
    onFreqChange: (String) -> Unit,
    onRstSentChange: (String) -> Unit,
    onRstRcvdChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onQthChange: (String) -> Unit,
    onDxccChange: (String) -> Unit,
    onGridChange: (String) -> Unit,
    onPowerChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onLookup: () -> Unit,
    onLog: () -> Unit,
    onCancelEdit: () -> Unit,
    onTimeNow: () -> Unit,
) {
    HamCard(modifier = Modifier.fillMaxWidth()) {
        CardTitle(
            text = if (state.editingQso != null) "Edit QSO" else "Log QSO",
            icon = if (state.editingQso != null) "✏️" else "+"
        )

        // Callsign row with lookup
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormField(
                label = "Callsign", value = state.call, onValueChange = onCallChange,
                placeholder = "W1AW", isCallsign = true, required = true,
                modifier = Modifier.weight(1f)
            )
            OutlineButton(
                text = if (state.isLooking) "🔍…" else "🔍 Lookup",
                onClick = onLookup,
                enabled = !state.isLooking && state.call.length >= 3
            )
        }

        // Lookup info card
        AnimatedVisibility(visible = state.lookupInfo != null) {
            state.lookupInfo?.let { info ->
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = BgElevated, shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, BorderColor), modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(10.dp)) {
                        if (info.name.isNotBlank())  Row { Text("Name: ", color = TextMuted, fontSize = 12.sp); Text(info.name, color = TextBright, fontSize = 12.sp) }
                        if (info.country.isNotBlank()) Row { Text("Country: ", color = TextMuted, fontSize = 12.sp); Text(info.country, color = TextBright, fontSize = 12.sp) }
                        if (info.cqz.isNotBlank())   Row { Text("CQ: ${info.cqz}  ITU: ${info.ituz}  Cont: ${info.cont}", color = TextSecondary, fontSize = 12.sp) }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Date / Time row
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormField("Date", state.date, onDateChange, placeholder = "YYYY-MM-DD", modifier = Modifier.weight(1f))
            Column(modifier = Modifier.weight(1f)) {
                FormField("Time UTC", state.time, onTimeChange, placeholder = "1234")
                TextButton(onClick = onTimeNow, contentPadding = PaddingValues(0.dp)) {
                    Text("Now", color = Primary, fontSize = 11.sp)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Band / Mode / Freq
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DropdownField("Band", state.band, Qso.BANDS, onBandChange, modifier = Modifier.weight(1f))
            DropdownField("Mode", state.mode, Qso.MODES, onModeChange, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        FormField("Frequency (MHz)", state.freq, onFreqChange, placeholder = "14.225")

        Spacer(Modifier.height(8.dp))

        // RST
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormField("RST Sent", state.rstSent, onRstSentChange, placeholder = "59", modifier = Modifier.weight(1f))
            FormField("RST Rcvd", state.rstRcvd, onRstRcvdChange, placeholder = "59", modifier = Modifier.weight(1f))
            FormField("Power (W)", state.power, onPowerChange, placeholder = "100", modifier = Modifier.weight(1f))
        }

        SectionDivider("Station Info")

        // Name / QTH
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormField("Operator Name", state.name, onNameChange, placeholder = "John", modifier = Modifier.weight(1f))
            FormField("QTH", state.qth, onQthChange, placeholder = "City", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))

        // DXCC / Grid
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FormField("DXCC / Country", state.dxcc, onDxccChange, placeholder = "United States", modifier = Modifier.weight(2f))
            FormField("Grid", state.grid, onGridChange, placeholder = "FN31", isCallsign = true, modifier = Modifier.weight(1f))
        }

        Spacer(Modifier.height(8.dp))
        FormField("Notes / Comments", state.notes, onNotesChange, placeholder = "Any notes…", singleLine = false, maxLines = 3)
        Spacer(Modifier.height(14.dp))

        // Action buttons
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrimaryButton(
                text = if (state.isLogging) "Logging…" else if (state.editingQso != null) "💾 Update QSO" else "📝 Log QSO",
                onClick = onLog,
                enabled = !state.isLogging,
                modifier = Modifier.weight(1f)
            )
            if (state.editingQso != null) {
                OutlineButton("Cancel", onClick = onCancelEdit)
            }
        }
    }
}

@Composable
private fun RecentQsoItem(qso: Qso, onEdit: (Qso) -> Unit, onDelete: (Qso) -> Unit) {
    var showMenu by remember { mutableStateOf(false) }
    Surface(
        color  = BgElevated,
        shape  = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth().clickable { onEdit(qso) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CallsignText(qso.call, fontSize = 15)
                    BandChip(qso.band)
                    ModeChip(qso.mode)
                    if (qso.lotwConfirmed || qso.lotwSent) {
                        LotwBadge(qso.lotwSent, qso.lotwConfirmed)
                    }
                }
                Spacer(Modifier.height(3.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${qso.displayDate} ${qso.time}z", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    if (qso.dxcc.isNotBlank()) Text(qso.dxcc, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    if (qso.name.isNotBlank()) Text(qso.name, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = TextMuted)
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.background(BgCard)
                ) {
                    DropdownMenuItem(
                        text = { Text("✏️ Edit", color = TextPrimary) },
                        onClick = { showMenu = false; onEdit(qso) }
                    )
                    DropdownMenuItem(
                        text = { Text("🗑 Delete", color = Danger) },
                        onClick = { showMenu = false; onDelete(qso) }
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavBar(onNavigate: (String) -> Unit, currentRoute: String, pendingCount: Int = 0) {
    NavigationBar(containerColor = BgSurface, tonalElevation = 0.dp) {
        val items = listOf(
            Triple(Route.Log.path,      "Log",      Icons.Default.Edit),
            Triple(Route.Logbook.path,  "Logbook",  Icons.Default.List),
            Triple(Route.Stats.path,    "Stats",    Icons.Default.BarChart),
            Triple(Route.Lotw.path,     "LoTW",     Icons.Default.Verified),
            Triple(Route.Qsl.path,      "QSL",      Icons.Default.Email),
            Triple(Route.Adif.path,     "ADIF",     Icons.Default.ImportExport),
            Triple(Route.Sync.path,     "Sync",     Icons.Default.Cloud),
            Triple(Route.Settings.path, "Settings", Icons.Default.Settings),
        )
        items.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick  = { onNavigate(route) },
                icon = {
                    BadgedBox(badge = {
                        if (route == Route.Settings.path && pendingCount > 0)
                            Badge { Text("$pendingCount") }
                    }) {
                        Icon(icon, contentDescription = label)
                    }
                },
                label    = { Text(label, fontSize = 10.sp) },
                colors   = NavigationBarItemDefaults.colors(
                    selectedIconColor   = Primary,
                    selectedTextColor   = Primary,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted,
                    indicatorColor      = PrimaryMuted
                )
            )
        }
    }
}
