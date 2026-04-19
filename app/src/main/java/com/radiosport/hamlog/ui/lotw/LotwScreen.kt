@file:OptIn(ExperimentalMaterial3Api::class)
package com.radiosport.hamlog.ui.lotw


import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.radiosport.hamlog.ui.components.*
import com.radiosport.hamlog.ui.theme.*
import com.radiosport.hamlog.viewmodel.LogViewModel

@Composable
fun LotwScreen(
    onBack: () -> Unit,
    vm: LogViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val allQsos by vm.qsos.collectAsState()
    val qsoCount by vm.qsoCount.collectAsState()

    val lotwSentCount = allQsos.count { it.lotwSent }
    val lotwConfCount = allQsos.count { it.lotwConfirmed }
    val lotwPending   = qsoCount - lotwSentCount
    val confRate = if (lotwSentCount > 0) "${(lotwConfCount * 100 / lotwSentCount)}%" else "0%"

    var showResetConfirm by remember { mutableStateOf(false) }
    var importResult by remember { mutableStateOf("") }

    val filePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                try {
                    val raw = context.contentResolver.openInputStream(uri)?.reader()?.readText() ?: ""
                    vm.importLotwConfirmations(raw)
                    importResult = "✅ LoTW confirmation ADIF imported"
                } catch (e: Exception) {
                    importResult = "❌ Failed: ${e.message}"
                }
            }
        }
    }

    if (showResetConfirm) {
        ConfirmDialog(
            title = "Reset LoTW Status",
            message = "Clear LoTW sent/confirmed status for all QSOs? The QSOs themselves are not deleted.",
            confirmLabel = "Reset",
            onConfirm = { vm.resetLotwStatus(); showResetConfirm = false },
            onDismiss = { showResetConfirm = false }
        )
    }

    Scaffold(
        containerColor = BgBase,
        topBar = {
            TopAppBar(
                title = { Text("Logbook of The World", fontWeight = FontWeight.Bold, color = TextBright) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgSurface),
                actions = {
                    TextButton(onClick = {
                        val intent = Intent(Intent.ACTION_VIEW,
                            android.net.Uri.parse("https://lotw.arrl.org"))
                        context.startActivity(intent)
                    }) {
                        Text("ARRL LoTW →", color = Lotw, fontSize = 12.sp)
                    }
                }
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
            // Status banner
            Surface(
                color  = LotwMuted,
                shape  = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Lotw.copy(0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("✅", fontSize = 24.sp)
                    Column {
                        Text("LoTW Full Support", fontWeight = FontWeight.Bold, color = Lotw, fontSize = 15.sp)
                        Text(
                            "RsLog provides ADIF export in LoTW-compatible format, per-QSO upload tracking, and confirmation import. All required ADIF fields are included.",
                            color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp
                        )
                    }
                }
            }

            // Stats
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("🔐 LoTW Activity Summary")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("$qsoCount",     "Total QSOs",   Primary,  Modifier.weight(1f))
                    StatCard("$lotwSentCount","Uploaded",      Lotw,    Modifier.weight(1f))
                    StatCard("$lotwConfCount","Confirmed",     Success,  Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("$lotwPending", "Pending Upload", Warning,  Modifier.weight(1f))
                    StatCard(confRate,       "Conf. Rate",     Primary,  Modifier.weight(1f))
                }
            }

            // Upload to LoTW
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("⬆ Upload to LoTW", icon = "🔐")
                AlertBanner(AlertType.LOTW, "LoTW requires QSOs to be signed by TQSL before upload. Export ADIF → open in TQSL → sign & upload.")
                Spacer(Modifier.height(12.dp))

                LotwStepCard(num = 1, title = "Get LoTW Certificate",
                    desc = "Request a TLS certificate from ARRL at lotw.arrl.org (may take a few days).")
                LotwStepCard(num = 2, title = "Install TQSL",
                    desc = "Download free TQSL from ARRL. Available for Windows, Mac, and Linux.")
                LotwStepCard(num = 3, title = "Export ADIF from RsLog",
                    desc = "Use 'Export LoTW ADIF' below. Includes all required fields: STATION_CALLSIGN, MY_GRIDSQUARE, QSO_DATE, TIME_ON, BAND, MODE, CALL.")
                LotwStepCard(num = 4, title = "Sign & Upload with TQSL",
                    desc = "Open the ADIF in TQSL, sign with your certificate, upload to LoTW.")
                LotwStepCard(num = 5, title = "Import Confirmations",
                    desc = "Download confirmation ADIF from lotw.arrl.org → My Record → Confirmations, then import below.")

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick  = { vm.shareAdif(context, lotwMode = true) },
                        modifier = Modifier.weight(1f),
                        colors   = ButtonDefaults.buttonColors(containerColor = Lotw),
                        shape    = RoundedCornerShape(6.dp)
                    ) { Text("🔐 Export LoTW ADIF (Unsent)", fontWeight = FontWeight.SemiBold) }
                }
                Spacer(Modifier.height(6.dp))
                OutlineButton(
                    text = "Export All as LoTW ADIF",
                    onClick = { vm.shareAdif(context, lotwMode = true) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Import confirmations
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("✅ Import LoTW Confirmations", icon = "📥")
                Text(
                    "After LoTW processes your QSOs, download the confirmation ADIF from lotw.arrl.org and import here. RsLog will match and update each confirmed QSO automatically.",
                    color = TextSecondary, fontSize = 13.sp, lineHeight = 18.sp
                )
                Spacer(Modifier.height(12.dp))

                Surface(
                    color  = BgInput,
                    shape  = RoundedCornerShape(8.dp),
                    border = BorderStroke(2.dp, Lotw.copy(0.4f)),
                    modifier = Modifier.fillMaxWidth().clickable {
                        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                            type = "*/*"
                            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("text/plain", "application/octet-stream"))
                        }
                        filePickerLauncher.launch(intent)
                    }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🔐", fontSize = 28.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Drop LoTW Confirmation ADIF", color = TextPrimary, fontWeight = FontWeight.Medium)
                        Text("Download from: My Record → Confirmations on lotw.arrl.org", color = TextMuted, fontSize = 12.sp)
                    }
                }

                if (importResult.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    AlertBanner(
                        type = if (importResult.startsWith("✅")) AlertType.SUCCESS else AlertType.ERROR,
                        message = importResult
                    )
                }

                SectionDivider("BULK MANAGEMENT")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlineButton(
                        text = "Mark All as Sent",
                        onClick = { vm.markAllLotwSent() },
                        modifier = Modifier.weight(1f)
                    )
                    DangerButton(
                        text = "Reset Status",
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LotwStepCard(num: Int, title: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color  = LotwMuted,
            shape  = androidx.compose.foundation.shape.CircleShape,
            border = BorderStroke(1.dp, Lotw.copy(0.35f)),
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("$num", color = Lotw, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = TextBright, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(desc, color = TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
    HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
}
