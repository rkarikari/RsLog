@file:OptIn(ExperimentalMaterial3Api::class)
package com.radiosport.hamlog.ui.stats


import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import com.radiosport.hamlog.data.db.dao.BandCount
import com.radiosport.hamlog.data.db.dao.ContCount
import com.radiosport.hamlog.data.db.dao.DxccCount
import com.radiosport.hamlog.data.db.dao.ModeCount
import com.radiosport.hamlog.data.model.Qso
import com.radiosport.hamlog.ui.components.*
import com.radiosport.hamlog.ui.theme.*
import com.radiosport.hamlog.viewmodel.LogViewModel

@Composable
fun StatsScreen(
    onBack: () -> Unit,
    vm: LogViewModel = hiltViewModel()
) {
    val qsoCount  by vm.qsoCount.collectAsState()
    val dxccCount by vm.dxccCount.collectAsState()

    var bands  by remember { mutableStateOf<List<BandCount>>(emptyList()) }
    var modes  by remember { mutableStateOf<List<ModeCount>>(emptyList()) }
    var topDxcc by remember { mutableStateOf<List<DxccCount>>(emptyList()) }
    var conts  by remember { mutableStateOf<List<ContCount>>(emptyList()) }

    LaunchedEffect(Unit) {
        bands   = vm.getBandBreakdown()
        modes   = vm.getModeBreakdown()
        topDxcc = vm.getTopDxcc()
        conts   = vm.getContinents()
    }

    val allQsos by vm.qsos.collectAsState()
    val lotwSentCount  = allQsos.count { it.lotwSent }
    val lotwConfCount  = allQsos.count { it.lotwConfirmed }
    val qslSentCount   = allQsos.count { it.qslSentStatus != "none" }

    Scaffold(
        containerColor = BgBase,
        topBar = {
            TopAppBar(
                title = { Text("Statistics", fontWeight = FontWeight.Bold, color = TextBright) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgSurface)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Overall stats
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("📊 Overview")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("$qsoCount",     "Total QSOs",   Primary,   Modifier.weight(1f))
                    StatCard("$dxccCount",    "DXCC",         AccentCyan, Modifier.weight(1f))
                    StatCard("$lotwSentCount","LoTW Sent",    Lotw,      Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("$lotwConfCount","LoTW Conf.",   Success,    Modifier.weight(1f))
                    StatCard("$qslSentCount", "QSL Sent",    Warning,   Modifier.weight(1f))
                    val rate = if (lotwSentCount > 0) "${(lotwConfCount * 100 / lotwSentCount)}%" else "—"
                    StatCard(rate,            "Conf. Rate",  Primary,   Modifier.weight(1f))
                }
            }

            // Awards progress
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("🏆 Award Progress")
                AwardProgress("DXCC (100 needed)", dxccCount, 100, AccentCyan)
                AwardProgress("DXCC (250 total)",  dxccCount, 250, Lotw)
                AwardProgress("LoTW Confirmed",    lotwConfCount, 100, Success)
                AwardProgress("Total QSOs (1000)", qsoCount, 1000, Primary)
            }

            // Band breakdown
            if (bands.isNotEmpty()) {
                HamCard(modifier = Modifier.fillMaxWidth()) {
                    CardTitle("📡 By Band")
                    val maxBand = bands.maxOf { it.cnt }.coerceAtLeast(1)
                    bands.forEach { (band, cnt) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                band.padStart(5),
                                fontFamily = FontFamily.Monospace, fontSize = 12.sp,
                                color = Primary, fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(44.dp)
                            )
                            Box(
                                modifier = Modifier.weight(1f).height(14.dp)
                                    .clip(RoundedCornerShape(3.dp)).background(BgElevated)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(cnt.toFloat() / maxBand)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Primary)
                                )
                            }
                            Text("$cnt", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.width(36.dp))
                        }
                    }
                }
            }

            // Mode breakdown
            if (modes.isNotEmpty()) {
                HamCard(modifier = Modifier.fillMaxWidth()) {
                    CardTitle("📻 By Mode")
                    val maxMode = modes.maxOf { it.cnt }.coerceAtLeast(1)
                    val modeColors = listOf(Primary, AccentCyan, Success, Warning, Lotw, Danger)
                    modes.forEachIndexed { idx, (mode, cnt) ->
                        val color = modeColors[idx % modeColors.size]
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                mode.padEnd(6),
                                fontFamily = FontFamily.Monospace, fontSize = 12.sp,
                                color = color, fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(50.dp)
                            )
                            Box(
                                modifier = Modifier.weight(1f).height(14.dp)
                                    .clip(RoundedCornerShape(3.dp)).background(BgElevated)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(cnt.toFloat() / maxMode)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(color)
                                )
                            }
                            Text("$cnt", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.width(36.dp))
                        }
                    }
                }
            }

            // Continent breakdown
            if (conts.isNotEmpty()) {
                HamCard(modifier = Modifier.fillMaxWidth()) {
                    CardTitle("🌍 By Continent")
                    val maxCont = conts.maxOf { it.cnt }.coerceAtLeast(1)
                    val contColors = mapOf(
                        "EU" to Color(0xFF3B82F6), "NA" to Color(0xFF10B981),
                        "SA" to Color(0xFFF59E0B), "AS" to Color(0xFF8B5CF6),
                        "AF" to Color(0xFFEF4444), "OC" to Color(0xFF06B6D4),
                        "AN" to Color(0xFF64748B)
                    )
                    conts.forEach { (cont, cnt) ->
                        val color = contColors[cont] ?: Primary
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(cont, fontFamily = FontFamily.Monospace, fontSize = 12.sp,
                                color = color, fontWeight = FontWeight.Bold, modifier = Modifier.width(30.dp))
                            Box(modifier = Modifier.weight(1f).height(14.dp)
                                .clip(RoundedCornerShape(3.dp)).background(BgElevated)) {
                                Box(modifier = Modifier.fillMaxWidth(cnt.toFloat() / maxCont)
                                    .height(14.dp).clip(RoundedCornerShape(3.dp)).background(color))
                            }
                            Text("$cnt", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.width(36.dp))
                        }
                    }
                }
            }

            // Top DXCC
            if (topDxcc.isNotEmpty()) {
                HamCard(modifier = Modifier.fillMaxWidth()) {
                    CardTitle("🌐 Top DXCC Entities", badge = "${topDxcc.size}")
                    topDxcc.forEachIndexed { idx, (dxcc, cnt) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${idx + 1}.", fontSize = 11.sp, color = TextMuted, modifier = Modifier.width(22.dp))
                                Text(dxcc, fontSize = 13.sp, color = TextPrimary)
                            }
                            Surface(
                                color = PrimaryMuted, shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(1.dp, Primary.copy(0.3f))
                            ) {
                                Text("$cnt", color = Primary, fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.clip(shape: RoundedCornerShape) = this.then(
    Modifier.background(Color.Transparent, shape).then(Modifier)
)
