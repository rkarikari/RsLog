@file:OptIn(ExperimentalMaterial3Api::class)
package com.radiosport.hamlog.ui.settings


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
import com.radiosport.hamlog.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToAdmin: () -> Unit,
    vm: SettingsViewModel = hiltViewModel(),
    authVm: AuthViewModel = hiltViewModel()
) {
    val userCall by authVm.currentUserCall.collectAsState()
    val authState by authVm.uiState.collectAsState()
    val settings by vm.settings.collectAsState()
    val saved    by vm.saved.collectAsState()
    val isAdmin  = authState.currentUser?.role?.name == "ADMIN"

    LaunchedEffect(userCall) {
        userCall?.let { vm.setCallsign(it) }
    }

    var showChangePass by remember { mutableStateOf(false) }
    var changePassCall by remember { mutableStateOf("") }
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var newPass2 by remember { mutableStateOf("") }

    if (showChangePass) {
        AlertDialog(
            onDismissRequest = { showChangePass = false },
            containerColor   = BgSurface,
            titleContentColor= TextBright,
            title = { Text("🔑 Change Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    authState.error?.let { AlertBanner(AlertType.ERROR, it) }
                    if (!isAdmin) {
                        PasswordFieldSimple("Current Password", oldPass) { oldPass = it }
                    }
                    PasswordFieldSimple("New Password", newPass) { newPass = it }
                    PasswordFieldSimple("Confirm New Password", newPass2) { newPass2 = it }
                }
            },
            confirmButton = {
                PrimaryButton("Update Password", onClick = {
                    authVm.changePassword(changePassCall, oldPass, newPass, newPass2, isAdmin)
                    if (authState.error == null) showChangePass = false
                })
            },
            dismissButton = {
                TextButton(onClick = { showChangePass = false }) { Text("Cancel", color = TextMuted) }
            }
        )
    }

    Scaffold(
        containerColor = BgBase,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Settings", fontWeight = FontWeight.Bold, color = TextBright)
                        Text("Station configuration", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgSurface),
                actions = {
                    if (saved) {
                        Text("✓ Saved", color = Success, fontSize = 13.sp, modifier = Modifier.padding(end = 8.dp))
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

            // Station Information
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("📡 Station Information")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormField("My Callsign", settings.myCall, { vm.update { copy(myCall = it) } },
                        placeholder = "W1AW", isCallsign = true, required = true, modifier = Modifier.weight(1f))
                    FormField("Operator Name", settings.myName, { vm.update { copy(myName = it) } },
                        placeholder = "Your Name", modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormField("QTH", settings.myQth, { vm.update { copy(myQth = it) } },
                        placeholder = "City, Country", modifier = Modifier.weight(1f))
                    FormField("Grid Square", settings.myGrid, { vm.update { copy(myGrid = it) } },
                        placeholder = "FN31", isCallsign = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormField("DXCC Entity", settings.myDxcc, { vm.update { copy(myDxcc = it) } },
                        placeholder = "United States", modifier = Modifier.weight(2f))
                    FormField("CQ Zone", settings.myCqz, { vm.update { copy(myCqz = it) } },
                        placeholder = "5", modifier = Modifier.weight(1f))
                    FormField("ITU Zone", settings.myItu, { vm.update { copy(myItu = it) } },
                        placeholder = "8", modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                FormField("Default Power (W)", settings.defPower, { vm.update { copy(defPower = it) } },
                    placeholder = "100")
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton("💾 Save Station Settings", onClick = { vm.save() }, modifier = Modifier.weight(1f))
                    OutlineButton("🔑 Change Password", onClick = {
                        changePassCall = userCall ?: ""; showChangePass = true
                    })
                }
            }

            // Equipment
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("🔧 Equipment")
                FormField("Transceiver", settings.rig, { vm.update { copy(rig = it) } }, placeholder = "Yaesu FT-991A")
                Spacer(Modifier.height(8.dp))
                FormField("Antenna", settings.antenna, { vm.update { copy(antenna = it) } }, placeholder = "G5RV @ 30ft")
                Spacer(Modifier.height(8.dp))
                FormField("Software / Interface", settings.software, { vm.update { copy(software = it) } }, placeholder = "WSJT-X, N1MM+, etc.")
                Spacer(Modifier.height(12.dp))
                OutlineButton("Save Equipment", onClick = { vm.save() }, modifier = Modifier.fillMaxWidth())
            }

            // LoTW Account
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("🔐 LoTW Account")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormField("LoTW Username", settings.lotwUser, { vm.update { copy(lotwUser = it) } },
                        placeholder = "Your LoTW username", modifier = Modifier.weight(1f))
                    FormField("Station Location", settings.lotwLoc, { vm.update { copy(lotwLoc = it) } },
                        placeholder = "Location label", modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                OutlineButton("Save LoTW Settings", onClick = { vm.save() }, modifier = Modifier.fillMaxWidth())
            }

            // QSL Defaults
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("📬 QSL Defaults")
                FormField("QSL Message", settings.qslMessage, { vm.update { copy(qslMessage = it) } },
                    placeholder = "Thanks for the QSO! 73", singleLine = false, maxLines = 3)
                Spacer(Modifier.height(8.dp))
                FormField("Email From Address", settings.qslEmailFrom, { vm.update { copy(qslEmailFrom = it) } },
                    placeholder = "you@example.com")
                Spacer(Modifier.height(10.dp))
                OutlineButton("Save QSL Settings", onClick = { vm.save() }, modifier = Modifier.fillMaxWidth())
            }

            // Admin section
            if (isAdmin) {
                HamCard(modifier = Modifier.fillMaxWidth()) {
                    CardTitle("👥 Administration")
                    AlertBanner(AlertType.INFO, "Manage operator accounts, approve pending registrations, and set permissions.")
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(
                        text = "🔧 Open Admin Panel",
                        onClick = onNavigateToAdmin,
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Default.AdminPanelSettings
                    )
                }
            }

            // App info
            HamCard(modifier = Modifier.fillMaxWidth()) {
                CardTitle("ℹ About")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("RsLog", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text("v1.001", color = TextMuted, fontSize = 13.sp)
                }
                Text("9G5AR | R.N.K 9G5AR RadioSport", color = TextMuted, fontSize = 12.sp)
                Text("Amateur Radio Station Logger", color = TextMuted, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Logged in as", color = TextMuted, fontSize = 12.sp)
                    Text(userCall ?: "—", color = Primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Logout
            DangerButton(
                text = "🚪 Sign Out",
                onClick = { authVm.logout() },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PasswordFieldSimple(label: String, value: String, onChange: (String) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value = value, onValueChange = onChange,
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Primary, unfocusedBorderColor = BorderColor,
                focusedContainerColor = BgInput, unfocusedContainerColor = BgInput,
                focusedTextColor = TextBright, unfocusedTextColor = TextPrimary
            ),
            shape = RoundedCornerShape(6.dp)
        )
    }
}
