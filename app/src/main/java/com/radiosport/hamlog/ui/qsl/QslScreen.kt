@file:OptIn(ExperimentalMaterial3Api::class)
package com.radiosport.hamlog.ui.qsl


import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.radiosport.hamlog.data.model.Qso
import com.radiosport.hamlog.ui.components.*
import com.radiosport.hamlog.ui.theme.*
import com.radiosport.hamlog.viewmodel.LogViewModel

@Composable
fun QslScreen(
    onBack: () -> Unit,
    vm: LogViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val allQsos by vm.qsos.collectAsState()

    val qslPending   = allQsos.count { it.qslSentStatus == "none" }
    val qslSent      = allQsos.count { it.qslSentStatus == "sent" }
    val qslConfirmed = allQsos.count { it.qslSentStatus == "confirmed" }
    val qslRcvd      = allQsos.count { it.qslRcvdStatus != "none" }

    var searchQuery  by remember { mutableStateOf("") }
    var filterStatus by remember { mutableStateOf("All") }
    var showMarkAll  by remember { mutableStateOf(false) }

    val filtered = allQsos.filter { q ->
        val matchQ = searchQuery.isBlank() || q.call.contains(searchQuery, true) || q.dxcc.contains(searchQuery, true)
        val matchS = filterStatus == "All" ||
            (filterStatus == "Pending"   && q.qslSentStatus == "none") ||
            (filterStatus == "Sent"      && q.qslSentStatus == "sent") ||
            (filterStatus == "Confirmed" && q.qslSentStatus == "confirmed")
        matchQ && matchS
    }

    if (showMarkAll) {
        ConfirmDialog(
            title = "Mark All as Sent",
            message = "Mark all pending QSOs as QSL sent?",
            confirmLabel = "Mark All",
            isDanger = false,
            onConfirm = { vm.markAllQslSent(); showMarkAll = false },
            onDismiss = { showMarkAll = false }
        )
    }

    Scaffold(
        containerColor = BgBase,
        topBar = {
            TopAppBar(
                title = { Text("QSL Manager", fontWeight = FontWeight.Bold, color = TextBright) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgSurface),
                actions = {
                    OutlineButton("Mark All Sent", onClick = { showMarkAll = true })
                    Spacer(Modifier.width(8.dp))
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // Stats bar
            Row(
                modifier = Modifier.fillMaxWidth().background(BgSurface).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QslStatChip("Pending", qslPending, Warning, Modifier.weight(1f))
                QslStatChip("Sent",    qslSent,    AccentCyan, Modifier.weight(1f))
                QslStatChip("Conf.",   qslConfirmed, Success, Modifier.weight(1f))
                QslStatChip("Rcvd",   qslRcvd,    Primary, Modifier.weight(1f))
            }

            // Search + filter
            Column(
                modifier = Modifier.background(BgSurface).padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("🔍 Search callsign, DXCC…", color = TextMuted, fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor    = Primary, unfocusedBorderColor = BorderColor,
                        focusedContainerColor = BgInput, unfocusedContainerColor = BgInput,
                        focusedTextColor = TextBright, unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Pending", "Sent", "Confirmed").forEach { status ->
                        FilterPill(status, filterStatus == status) { filterStatus = status }
                    }
                }
            }

            HorizontalDivider(color = BorderSubtle)

            // QSL table
            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📬", fontSize = 32.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("No QSOs match the filter", color = TextMuted)
                    }
                }
            } else {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth().background(BgElevated)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    listOf("Callsign" to 0.2f, "Date" to 0.15f, "Band" to 0.10f,
                        "Mode" to 0.10f, "Name" to 0.13f, "Sent" to 0.12f,
                        "Rcvd" to 0.12f, "Email" to 0.08f).forEach { (h, w) ->
                        Text(h, color = TextMuted, fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(w))
                    }
                }
                HorizontalDivider(color = BorderColor)

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filtered, key = { it.id }) { qso ->
                        QslRow(
                            qso     = qso,
                            onStatusChange = { q, sent, rcvd -> vm.updateQslStatus(q, sent, rcvd) },
                            onEmailSend = { q ->
                                val subject = "QSL Card from ${q.owner}"
                                val body    = "Hello,\n\nThanks for the QSO on ${q.date} at ${q.time}z on ${q.band} ${q.mode}.\nRST: ${q.rstSent}/${q.rstRcvd}\n\n73 de ${q.owner}"
                                val intent  = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${q.qslEmail}")).apply {
                                    putExtra(Intent.EXTRA_SUBJECT, subject)
                                    putExtra(Intent.EXTRA_TEXT, body)
                                }
                                try { context.startActivity(intent) } catch (e: Exception) {}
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
private fun QslStatChip(label: String, count: Int, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Surface(
        color  = color.copy(alpha = 0.1f),
        shape  = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("$count", color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, color = color.copy(0.8f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color  = if (selected) PrimaryMuted else BgElevated,
        shape  = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (selected) Primary.copy(0.4f) else BorderColor),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            label, color = if (selected) Primary else TextSecondary,
            fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun QslRow(
    qso: Qso,
    onStatusChange: (Qso, String, String) -> Unit,
    onEmailSend: (Qso) -> Unit
) {
    var sentStatus by remember(qso.id) { mutableStateOf(qso.qslSentStatus) }
    var rcvdStatus by remember(qso.id) { mutableStateOf(qso.qslRcvdStatus) }
    var expandSent by remember { mutableStateOf(false) }
    var expandRcvd by remember { mutableStateOf(false) }

    val statusOpts = listOf("none", "sent", "confirmed")

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(qso.call, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
            fontSize = 13.sp, color = TextBright, modifier = Modifier.weight(0.2f))
        Text(qso.displayDate, fontSize = 11.sp, color = TextSecondary,
            fontFamily = FontFamily.Monospace, modifier = Modifier.weight(0.15f))
        Text(qso.band, fontSize = 12.sp, color = Primary, fontFamily = FontFamily.Monospace,
            modifier = Modifier.weight(0.10f))
        Text(qso.mode, fontSize = 12.sp, color = AccentCyan, fontFamily = FontFamily.Monospace,
            modifier = Modifier.weight(0.10f))
        Text(qso.name.take(10), fontSize = 11.sp, color = TextSecondary, modifier = Modifier.weight(0.13f))

        // Sent status
        Box(modifier = Modifier.weight(0.12f)) {
            QslStatusBadge(sentStatus) { expandSent = true }
            DropdownMenu(expanded = expandSent, onDismissRequest = { expandSent = false },
                modifier = Modifier.background(BgCard)) {
                statusOpts.forEach { opt ->
                    DropdownMenuItem(text = { Text(opt.replaceFirstChar { it.uppercase() }, color = TextPrimary) },
                        onClick = {
                            sentStatus = opt; expandSent = false
                            onStatusChange(qso, opt, rcvdStatus)
                        })
                }
            }
        }

        // Rcvd status
        Box(modifier = Modifier.weight(0.12f)) {
            QslStatusBadge(rcvdStatus) { expandRcvd = true }
            DropdownMenu(expanded = expandRcvd, onDismissRequest = { expandRcvd = false },
                modifier = Modifier.background(BgCard)) {
                statusOpts.forEach { opt ->
                    DropdownMenuItem(text = { Text(opt.replaceFirstChar { it.uppercase() }, color = TextPrimary) },
                        onClick = {
                            rcvdStatus = opt; expandRcvd = false
                            onStatusChange(qso, sentStatus, opt)
                        })
                }
            }
        }

        // Email
        if (qso.qslEmail.isNotBlank()) {
            IconButton(
                onClick = { onEmailSend(qso) },
                modifier = Modifier.weight(0.08f).size(28.dp)
            ) {
                Icon(Icons.Default.Email, contentDescription = "Send email",
                    tint = Primary, modifier = Modifier.size(18.dp))
            }
        } else {
            Spacer(Modifier.weight(0.08f))
        }
    }
}

@Composable
private fun QslStatusBadge(status: String, onClick: () -> Unit) {
    val (label, color) = when (status) {
        "sent"      -> "Sent"      to AccentCyan
        "confirmed" -> "Conf."     to Success
        else        -> "None"      to TextMuted
    }
    Surface(
        color  = color.copy(0.1f), shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, color.copy(0.3f)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
    }
}
