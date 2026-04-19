@file:OptIn(ExperimentalMaterial3Api::class)
package com.radiosport.hamlog.ui.adif


import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.radiosport.hamlog.ui.components.*
import com.radiosport.hamlog.ui.theme.*
import com.radiosport.hamlog.viewmodel.LogViewModel
import kotlinx.coroutines.launch

@Composable
fun AdifScreen(
    onBack: () -> Unit,
    vm: LogViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope   = rememberCoroutineScope()
    val state   by vm.uiState.collectAsState()
    val count   by vm.qsoCount.collectAsState()

    var adifPreview   by remember { mutableStateOf("") }
    var pasteText     by remember { mutableStateOf("") }
    var showImportMsg by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                vm.importAdifFromUri(context, uri)
                showImportMsg = true
            }
        }
    }

    Scaffold(
        containerColor = BgBase,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("ADIF Import / Export", fontWeight = FontWeight.Bold, color = TextBright)
                        Text("$count QSOs in log", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                },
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
            // ── EXPORT ──────────────────────────────────────────────────────
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("⬆ Export", icon = "📤")

                AlertBanner(AlertType.INFO, "Exports your entire log in ADIF 3.1.4 format, including all LoTW and QSL fields. Use 'LoTW ADIF' for uploading to Logbook of The World via TQSL.")
                Spacer(Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(
                        text = "📥 Share ADIF",
                        onClick = { vm.shareAdif(context, lotwMode = false) },
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Share
                    )
                    OutlineButton(
                        text = "🔐 LoTW ADIF",
                        onClick = { vm.shareAdif(context, lotwMode = true) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(8.dp))
                OutlineButton(
                    text = "📊 Share CSV",
                    onClick = {
                        scope.launch {
                            val csv = vm.generateCsvText()
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_TEXT, csv)
                                putExtra(Intent.EXTRA_SUBJECT, "Ham Log CSV Export")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share CSV"))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Default.TableChart
                )

                SectionDivider("ADIF PREVIEW")
                OutlineButton(
                    text = "Generate Preview",
                    onClick = {
                        scope.launch { adifPreview = vm.generateAdifText() }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (adifPreview.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = adifPreview.take(3000) + if (adifPreview.length > 3000) "\n…" else "",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor  = BorderColor,
                            focusedBorderColor    = Primary,
                            unfocusedContainerColor = BgInput,
                            focusedContainerColor   = BgInput,
                            unfocusedTextColor    = TextSecondary,
                            focusedTextColor      = TextSecondary
                        ),
                        shape = RoundedCornerShape(6.dp)
                    )
                }
            }

            // ── IMPORT ──────────────────────────────────────────────────────
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("⬇ Import", icon = "📂")

                // File picker
                SectionDivider("FROM FILE")
                Surface(
                    color  = BgInput,
                    shape  = RoundedCornerShape(8.dp),
                    border = BorderStroke(2.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth().clickable {
                        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                            type = "*/*"
                            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("text/plain", "application/octet-stream"))
                        }
                        filePickerLauncher.launch(intent)
                    }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                    ) {
                        Text("📂", fontSize = 28.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Tap to select ADIF file", color = TextPrimary, fontWeight = FontWeight.Medium)
                        Text(".adi / .adif / .txt supported", color = TextMuted, fontSize = 12.sp)
                    }
                }

                if (showImportMsg && state.importMsg.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    AlertBanner(
                        type = if (state.importMsg.startsWith("✅")) AlertType.SUCCESS else AlertType.ERROR,
                        message = state.importMsg
                    )
                }

                SectionDivider("PASTE ADIF DATA")
                OutlinedTextField(
                    value = pasteText,
                    onValueChange = { pasteText = it },
                    placeholder = { Text("Paste raw ADIF data here…", color = TextMuted, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor  = BorderColor,
                        focusedBorderColor    = Primary,
                        unfocusedContainerColor = BgInput,
                        focusedContainerColor   = BgInput,
                        unfocusedTextColor    = TextSecondary,
                        focusedTextColor      = TextBright
                    ),
                    shape = RoundedCornerShape(6.dp)
                )
                Spacer(Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(
                        text = "⇪ Import Pasted ADIF",
                        onClick = {
                            if (pasteText.isNotBlank()) {
                                vm.importAdif(pasteText)
                                showImportMsg = true
                                pasteText = ""
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = pasteText.isNotBlank()
                    )
                    OutlineButton(
                        text = "Clear",
                        onClick = { pasteText = "" },
                        enabled = pasteText.isNotBlank()
                    )
                }
            }

            // ── DATA MANAGEMENT ────────────────────────────────────────────
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("⚠ Data Management", icon = "🗑")
                var showClearConfirm by remember { mutableStateOf(false) }

                AlertBanner(AlertType.WARNING, "Clearing QSOs is permanent and cannot be undone. Export your log first as a backup.")
                Spacer(Modifier.height(12.dp))

                DangerButton(
                    text = "🗑 Clear All $count QSOs",
                    onClick = { showClearConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                )

                if (showClearConfirm) {
                    ConfirmDialog(
                        title = "Clear All QSOs",
                        message = "Delete ALL $count QSOs? Export first! This cannot be undone.",
                        confirmLabel = "Delete All",
                        onConfirm = { vm.deleteAllQsos() },
                        onDismiss = { showClearConfirm = false }
                    )
                }
            }
        }
    }
}
