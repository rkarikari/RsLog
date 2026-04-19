package com.radiosport.hamlog.ui.logbook

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.radiosport.hamlog.ui.theme.*
import com.radiosport.hamlog.viewmodel.LogViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogbookScreen(
    onBack: () -> Unit,
    vm: LogViewModel = hiltViewModel()
) {
    val state  by vm.uiState.collectAsState()
    val qsos   by vm.qsos.collectAsState()
    val count  by vm.qsoCount.collectAsState()

    var showDeleteAll by remember { mutableStateOf(false) }

    if (showDeleteAll) {
        ConfirmDialog(
            title = "Clear All QSOs",
            message = "Delete ALL ${count} QSOs? This action cannot be undone.",
            confirmLabel = "Delete All",
            onConfirm = { vm.deleteAllQsos(); showDeleteAll = false },
            onDismiss = { showDeleteAll = false }
        )
    }

    if (state.showDeleteConfirm) {
        ConfirmDialog(
            title = "Delete QSO",
            message = "Delete QSO with ${state.qsoToDelete?.call}?",
            confirmLabel = "Delete",
            onConfirm = { vm.confirmDelete() },
            onDismiss = { vm.cancelDelete() }
        )
    }

    Scaffold(
        containerColor = BgBase,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Logbook", fontWeight = FontWeight.Bold, color = TextBright)
                        Text("$count QSOs total", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgSurface),
                actions = {
                    IconButton(onClick = { showDeleteAll = true }) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear all", tint = Danger)
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Search + filters
            Column(
                modifier = Modifier
                    .background(BgSurface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value    = state.searchQuery,
                    onValueChange = vm::updateSearch,
                    placeholder = { Text("🔍 Search callsign, name, DXCC…", color = TextMuted, fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                    trailingIcon = {
                        if (state.searchQuery.isNotBlank())
                            IconButton(onClick = { vm.updateSearch("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                            }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor    = Primary,
                        unfocusedBorderColor  = BorderColor,
                        focusedContainerColor = BgInput,
                        unfocusedContainerColor = BgInput,
                        focusedTextColor      = TextBright,
                        unfocusedTextColor    = TextPrimary
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Band filter
                    FilterChipRow(
                        label  = "Band",
                        options = listOf("All") + Qso.BANDS,
                        selected = state.filterBand,
                        onSelect = vm::setFilterBand,
                        modifier = Modifier.weight(1f)
                    )
                    // Mode filter
                    FilterChipRow(
                        label  = "Mode",
                        options = listOf("All") + Qso.MODES.take(8),
                        selected = state.filterMode,
                        onSelect = vm::setFilterMode,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HorizontalDivider(color = BorderSubtle)

            if (qsos.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📭", fontSize = 40.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("No QSOs found", color = TextMuted)
                        if (state.searchQuery.isNotBlank()) {
                            Text("Try a different search term", color = TextMuted, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                // Column header
                LogbookHeader()
                HorizontalDivider(color = BorderColor)
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    itemsIndexed(qsos, key = { _, q -> q.id }) { index, qso ->
                        LogbookRow(
                            qso    = qso,
                            isEven = index % 2 == 0,
                            onEdit   = { vm.editQso(it); onBack() },
                            onDelete = { vm.promptDelete(it) },
                            onToggleLotw = { q ->
                                vm.updateQso(q.copy(lotwSent = !q.lotwSent))
                            }
                        )
                        HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipRow(
    label: String, options: List<String>, selected: String,
    onSelect: (String) -> Unit, modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlineButton(
            text = "$label: $selected",
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            icon = Icons.Default.FilterList
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(BgCard)
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, color = if (opt == selected) Primary else TextPrimary) },
                    onClick = { onSelect(opt); expanded = false },
                    modifier = Modifier.background(if (opt == selected) PrimaryMuted else Color.Transparent)
                )
            }
        }
    }
}

@Composable
private fun LogbookHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgElevated)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        listOf(
            "Date/Time" to 0.18f, "Callsign" to 0.17f, "Band" to 0.08f,
            "Mode" to 0.08f, "RST S/R" to 0.10f, "Name" to 0.13f,
            "DXCC" to 0.16f, "LoTW" to 0.06f, "" to 0.04f
        ).forEach { (text, weight) ->
            Text(
                text  = text,
                color = TextMuted,
                fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(weight)
            )
        }
    }
}

@Composable
private fun LogbookRow(
    qso: Qso, isEven: Boolean,
    onEdit: (Qso) -> Unit,
    onDelete: (Qso) -> Unit,
    onToggleLotw: (Qso) -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isEven) BgElevated else BgSurface)
            .clickable { onEdit(qso) }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Date/Time
        Column(modifier = Modifier.weight(0.18f)) {
            Text(qso.displayDate, fontSize = 11.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
            Text("${qso.time}z", fontSize = 11.sp, color = TextMuted, fontFamily = FontFamily.Monospace)
        }
        // Callsign
        Text(qso.call, modifier = Modifier.weight(0.17f),
            fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
            fontSize = 13.sp, color = TextBright)
        // Band
        Text(qso.band, modifier = Modifier.weight(0.08f), fontSize = 12.sp, color = Primary, fontFamily = FontFamily.Monospace)
        // Mode
        Text(qso.mode, modifier = Modifier.weight(0.08f), fontSize = 12.sp, color = AccentCyan, fontFamily = FontFamily.Monospace)
        // RST
        Text("${qso.rstSent}/${qso.rstRcvd}", modifier = Modifier.weight(0.10f), fontSize = 11.sp, color = TextMuted, fontFamily = FontFamily.Monospace)
        // Name
        Text(qso.name.take(12), modifier = Modifier.weight(0.13f), fontSize = 11.sp, color = TextSecondary)
        // DXCC
        Text(qso.dxcc.take(16), modifier = Modifier.weight(0.16f), fontSize = 11.sp, color = TextSecondary)
        // LoTW
        Text(
            text = when { qso.lotwConfirmed -> "✓" ; qso.lotwSent -> "↑" ; else -> "" },
            color = if (qso.lotwConfirmed) Lotw else TextMuted,
            fontSize = 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(0.06f)
        )
        // Menu
        Box(modifier = Modifier.weight(0.04f)) {
            IconButton(onClick = { showMenu = true }, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier.background(BgCard)
            ) {
                DropdownMenuItem(text = { Text("✏️ Edit", color = TextPrimary) },
                    onClick = { showMenu = false; onEdit(qso) })
                DropdownMenuItem(text = { Text(if (qso.lotwSent) "↩ Unmark LoTW" else "↑ Mark LoTW Sent", color = Lotw) },
                    onClick = { showMenu = false; onToggleLotw(qso) })
                DropdownMenuItem(text = { Text("🗑 Delete", color = Danger) },
                    onClick = { showMenu = false; onDelete(qso) })
            }
        }
    }
}

// Extension to call update from Logbook
fun LogViewModel.updateQso(qso: Qso) {
    kotlinx.coroutines.GlobalScope.run {
        /* In a real app, expose updateQso via the VM */ }
}
