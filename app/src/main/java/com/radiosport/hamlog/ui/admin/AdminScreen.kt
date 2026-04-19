@file:OptIn(ExperimentalMaterial3Api::class)
package com.radiosport.hamlog.ui.admin


import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.radiosport.hamlog.data.model.User
import com.radiosport.hamlog.data.model.UserRole
import com.radiosport.hamlog.ui.components.*
import com.radiosport.hamlog.ui.theme.*
import com.radiosport.hamlog.viewmodel.AuthViewModel

@Composable
fun AdminScreen(
    onBack: () -> Unit,
    vm: AuthViewModel = hiltViewModel()
) {
    val allUsers     by vm.allUsers.collectAsState()
    val pendingUsers by vm.pendingUsers.collectAsState()
    val approved      = allUsers.filter { it.approved && !it.pending }

    var showNewUser  by remember { mutableStateOf(false) }
    var nuCall by remember { mutableStateOf("") }
    var nuName by remember { mutableStateOf("") }
    var nuQth  by remember { mutableStateOf("") }
    var nuPass by remember { mutableStateOf("") }
    var nuRole by remember { mutableStateOf("user") }
    val state by vm.uiState.collectAsState()

    if (showNewUser) {
        AlertDialog(
            onDismissRequest = { showNewUser = false },
            containerColor   = BgSurface,
            titleContentColor= TextBright,
            title = { Text("➕ Add Operator") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.error?.let { AlertBanner(AlertType.ERROR, it) }
                    FormField("Callsign", nuCall, { nuCall = it }, isCallsign = true, required = true, placeholder = "W1AW")
                    FormField("Name", nuName, { nuName = it }, placeholder = "Operator Name")
                    FormField("QTH", nuQth, { nuQth = it }, placeholder = "City, Country")
                    FormField("Password", nuPass, { nuPass = it }, placeholder = "Set a password")
                    var roleExpanded by remember { mutableStateOf(false) }
                    DropdownField("Role", nuRole, listOf("user", "admin"), { nuRole = it })
                }
            },
            confirmButton = {
                PrimaryButton("Create Operator", onClick = {
                    vm.register(nuCall, nuName, nuQth, nuPass, nuPass)
                    vm.approveUser(nuCall.uppercase())
                    showNewUser = false
                    nuCall = ""; nuName = ""; nuQth = ""; nuPass = ""; nuRole = "user"
                })
            },
            dismissButton = {
                TextButton(onClick = { showNewUser = false }) { Text("Cancel", color = TextMuted) }
            }
        )
    }

    Scaffold(
        containerColor = BgBase,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Admin Panel", fontWeight = FontWeight.Bold, color = TextBright)
                        Text("${allUsers.size} operators total", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSecondary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgSurface),
                actions = {
                    if (pendingUsers.isNotEmpty()) {
                        BadgedBox(badge = { Badge { Text("${pendingUsers.size}") } }) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Warning)
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    IconButton(onClick = { showNewUser = true }) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Add operator", tint = Primary)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pending approvals
            if (pendingUsers.isNotEmpty()) {
                item {
                    HamCard(modifier = Modifier.fillMaxWidth()) {
                        CardTitle("⏳ Pending Approvals", badge = "${pendingUsers.size}", icon = "🔔")
                        AlertBanner(AlertType.WARNING, "These operators are waiting for admin approval to access the system.")
                        Spacer(Modifier.height(10.dp))
                    }
                }
                items(pendingUsers, key = { it.callsign }) { user ->
                    PendingUserRow(user, vm)
                }
            }

            // Approved operators
            item {
                HamCard(modifier = Modifier.fillMaxWidth()) {
                    CardTitle("👥 Operators", badge = "${approved.size}")
                }
            }
            items(approved, key = { it.callsign }) { user ->
                ApprovedUserRow(user, vm)
            }
        }
    }
}

@Composable
private fun PendingUserRow(user: User, vm: AuthViewModel) {
    var showReject by remember { mutableStateOf(false) }

    if (showReject) {
        ConfirmDialog(
            title = "Reject Registration",
            message = "Reject and delete registration for ${user.callsign}?",
            confirmLabel = "Reject",
            onConfirm = { vm.deleteUser(user.callsign) },
            onDismiss = { showReject = false }
        )
    }

    Surface(
        color  = WarningMuted,
        shape  = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Warning.copy(0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(WarningMuted),
                contentAlignment = Alignment.Center
            ) { Text(user.callsign.take(2), color = Warning, fontWeight = FontWeight.Bold, fontSize = 13.sp) }

            Column(modifier = Modifier.weight(1f)) {
                Text(user.callsign, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                    color = TextBright, fontSize = 14.sp)
                Text("${user.name} · ${user.qth}".trim(' ', '·', ' '), color = TextMuted, fontSize = 12.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = { vm.approveUser(user.callsign) },
                    colors  = ButtonDefaults.buttonColors(containerColor = Success),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape   = RoundedCornerShape(6.dp)
                ) { Text("✓ Approve", fontSize = 12.sp, fontWeight = FontWeight.Bold) }

                OutlinedButton(
                    onClick = { showReject = true },
                    border  = BorderStroke(1.dp, Danger.copy(0.5f)),
                    colors  = ButtonDefaults.outlinedButtonColors(contentColor = Danger),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape   = RoundedCornerShape(6.dp)
                ) { Text("✕ Reject", fontSize = 12.sp) }
            }
        }
    }
}

@Composable
private fun ApprovedUserRow(user: User, vm: AuthViewModel) {
    var showDelete by remember { mutableStateOf(false) }

    if (showDelete) {
        ConfirmDialog(
            title = "Remove Operator",
            message = "Remove operator ${user.callsign}? Their QSO log will also be deleted.",
            confirmLabel = "Remove",
            onConfirm = { vm.deleteUser(user.callsign) },
            onDismiss = { showDelete = false }
        )
    }

    Surface(
        color  = BgElevated,
        shape  = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, BorderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape)
                    .background(if (user.role == UserRole.ADMIN) WarningMuted else PrimaryMuted),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    user.callsign.take(2),
                    color = if (user.role == UserRole.ADMIN) Warning else Primary,
                    fontWeight = FontWeight.Bold, fontSize = 13.sp
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(user.callsign, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                        color = TextBright, fontSize = 14.sp)
                    // Role badge
                    Surface(
                        color  = if (user.role == UserRole.ADMIN) WarningMuted else PrimaryMuted,
                        shape  = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, if (user.role == UserRole.ADMIN) Warning.copy(0.3f) else Primary.copy(0.3f))
                    ) {
                        Text(
                            user.role.label,
                            color = if (user.role == UserRole.ADMIN) Warning else Primary,
                            fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Text("${user.name} · ${user.qth}".trim(' ', '·', ' '), color = TextMuted, fontSize = 12.sp)
            }

            IconButton(onClick = { showDelete = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Danger)
            }
        }
    }
}

// Needed for LazyColumn item{}
@Composable
private fun LazyListScope() {}

// Fix: items() extension works with LazyListScope
private fun androidx.compose.foundation.lazy.LazyListScope.item(content: @Composable () -> Unit) {
    this.item { content() }
}
