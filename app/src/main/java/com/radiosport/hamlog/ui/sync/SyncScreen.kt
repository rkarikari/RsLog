@file:OptIn(ExperimentalMaterial3Api::class)
package com.radiosport.hamlog.ui.sync


import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.radiosport.hamlog.ui.components.*
import com.radiosport.hamlog.ui.theme.*
import com.radiosport.hamlog.viewmodel.AuthViewModel
import com.radiosport.hamlog.viewmodel.LogViewModel
import com.radiosport.hamlog.viewmodel.SyncViewModel

@Composable
fun SyncScreen(
    onBack: () -> Unit,
    syncVm: SyncViewModel  = hiltViewModel(),
    authVm: AuthViewModel  = hiltViewModel(),
    logVm: LogViewModel    = hiltViewModel()
) {
    val syncState by syncVm.uiState.collectAsState()
    val userCall  by authVm.currentUserCall.collectAsState()
    val qsoCount  by logVm.qsoCount.collectAsState()

    LaunchedEffect(userCall) {
        userCall?.let { syncVm.setOwner(it) }
    }

    Scaffold(
        containerColor = BgBase,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Cloud Sync", fontWeight = FontWeight.Bold, color = TextBright)
                        Text("Firebase Firestore", style = MaterialTheme.typography.bodySmall, color = TextMuted)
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

            // Cloud status card
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("☁ Sync Status")

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(
                                    if (syncState.isSignedIn) Success else TextMuted,
                                    shape = androidx.compose.foundation.shape.CircleShape
                                )
                        )
                        Text(
                            if (syncState.isSignedIn) "Connected — ${syncState.cloudUser}"
                            else "Not signed in to Firebase",
                            color = if (syncState.isSignedIn) Success else TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("$qsoCount", "Local QSOs", Primary, Modifier.weight(1f))
                    StatCard(syncState.cloudCount.toString(), "Cloud QSOs", AccentCyan, Modifier.weight(1f))
                    StatCard(syncState.unsyncedCount.toString(), "Unsynced", Warning, Modifier.weight(1f))
                }
            }

            // Last sync info
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("🕐 Sync History")
                SyncInfoRow("Last Push", syncState.lastPush)
                SyncInfoRow("Last Pull", syncState.lastPull)
                SyncInfoRow("Auto-sync", if (syncState.autoSync) "Enabled (hourly)" else "Disabled")
            }

            // Manual sync actions
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("⬆⬇ Manual Sync")

                syncState.message?.let {
                    AlertBanner(
                        type = if (it.startsWith("✅")) AlertType.SUCCESS
                               else if (it.startsWith("❌")) AlertType.ERROR
                               else AlertType.INFO,
                        message = it
                    )
                    Spacer(Modifier.height(10.dp))
                }

                if (syncState.isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = Primary, trackColor = BgElevated
                    )
                    Spacer(Modifier.height(10.dp))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(
                        text = if (syncState.isLoading) "Pushing…" else "⬆ Push to Cloud",
                        onClick = { syncVm.pushToCloud(logVm) },
                        modifier = Modifier.weight(1f),
                        enabled = !syncState.isLoading && syncState.isSignedIn,
                        icon = Icons.Default.CloudUpload
                    )
                    OutlineButton(
                        text = if (syncState.isLoading) "Pulling…" else "⬇ Pull from Cloud",
                        onClick = { syncVm.pullFromCloud(logVm) },
                        modifier = Modifier.weight(1f),
                        enabled = !syncState.isLoading && syncState.isSignedIn,
                        icon = Icons.Default.CloudDownload
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Switch(
                        checked = syncState.autoSync,
                        onCheckedChange = { syncVm.setAutoSync(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Primary,
                            checkedTrackColor = PrimaryMuted
                        )
                    )
                    Text(
                        "Auto-sync every hour",
                        color = TextSecondary, fontSize = 13.sp
                    )
                }
            }

            // Firebase info
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("ℹ Firebase Setup")
                AlertBanner(AlertType.INFO,
                    "Cloud Sync requires a Firebase project. Add your google-services.json " +
                    "to app/ and enable Firestore in your Firebase Console. " +
                    "Each callsign's QSOs are stored at /logs/{callsign}/qsos/{id}.")
                Spacer(Modifier.height(10.dp))

                SyncSetupStep(1, "Create Firebase project at console.firebase.google.com")
                SyncSetupStep(2, "Enable Firestore Database (start in test mode)")
                SyncSetupStep(3, "Download google-services.json and place in app/ folder")
                SyncSetupStep(4, "Rebuild the app to activate cloud sync")
            }

            // Danger zone
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("⚠ Danger Zone")
                var showConfirm by remember { mutableStateOf(false) }
                AlertBanner(AlertType.WARNING, "Clearing cloud data is permanent. Your local data is not affected.")
                Spacer(Modifier.height(10.dp))
                DangerButton(
                    text = "🗑 Clear Cloud Data",
                    onClick = { showConfirm = true },
                    modifier = Modifier.fillMaxWidth()
                )
                if (showConfirm) {
                    ConfirmDialog(
                        title = "Clear Cloud Data",
                        message = "Delete ALL cloud QSOs for ${userCall}? Local data is safe.",
                        confirmLabel = "Clear Cloud",
                        onConfirm = { syncVm.clearCloudData(); showConfirm = false },
                        onDismiss = { showConfirm = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun SyncInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextMuted, fontSize = 13.sp)
        Text(value, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
    HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
}

@Composable
private fun SyncSetupStep(num: Int, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            color  = PrimaryMuted, shape = androidx.compose.foundation.shape.CircleShape,
            border = BorderStroke(1.dp, Primary.copy(0.3f)),
            modifier = Modifier.size(22.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("$num", color = Primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(text, color = TextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f), lineHeight = 18.sp)
    }
}
