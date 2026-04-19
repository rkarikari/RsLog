package com.radiosport.hamlog.ui.auth

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.radiosport.hamlog.ui.components.*
import com.radiosport.hamlog.ui.theme.*
import com.radiosport.hamlog.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
    onLoginSuccess: () -> Unit,
    vm: AuthViewModel = hiltViewModel()
) {
    val state by vm.uiState.collectAsState()
    val userCall by vm.currentUserCall.collectAsState()

    // Navigate when logged in
    LaunchedEffect(state.currentUser) {
        if (state.currentUser != null) onLoginSuccess()
    }
    LaunchedEffect(userCall) {
        if (!userCall.isNullOrBlank() && state.currentUser == null) onLoginSuccess()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgBase),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo
            AuthLogo()
            Spacer(Modifier.height(32.dp))

            // First-run setup or login form
            AnimatedContent(
                targetState = state.isFirstRun,
                transitionSpec = { fadeIn() togetherWith fadeOut() }
            ) { isFirst ->
                if (isFirst) SetupCard(vm, state)
                else LoginCard(vm, state)
            }
        }
    }
}

@Composable
private fun AuthLogo() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(Primary, AccentCyan)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("📡", fontSize = 30.sp)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "RsLog",
            fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextBright
        )
        Text(
            text = "Amateur Radio Station Logger  •  v1.001",
            fontSize = 13.sp, color = TextMuted
        )
    }
}

@Composable
private fun SetupCard(vm: AuthViewModel, state: com.radiosport.hamlog.viewmodel.AuthUiState) {
    var call  by remember { mutableStateOf("") }
    var name  by remember { mutableStateOf("") }
    var pass  by remember { mutableStateOf("") }
    var pass2 by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current

    HamCard(modifier = Modifier.fillMaxWidth()) {
        Text("First-Time Setup", style = MaterialTheme.typography.titleLarge, color = TextBright, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Text("Create the admin account to get started", style = MaterialTheme.typography.bodySmall, color = TextMuted, modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp), textAlign = TextAlign.Center)

        state.error?.let { AlertBanner(AlertType.ERROR, it); Spacer(Modifier.height(12.dp)) }

        FormField("Admin Callsign", call, { call = it }, placeholder = "9G5AR", isCallsign = true, required = true)
        Spacer(Modifier.height(10.dp))
        FormField("Operator Name", name, { name = it }, placeholder = "Your Name")
        Spacer(Modifier.height(10.dp))
        PasswordField("Password", pass, { pass = it }, showPass, { showPass = !showPass })
        Spacer(Modifier.height(10.dp))
        PasswordField("Confirm Password", pass2, { pass2 = it }, showPass, { showPass = !showPass })
        Spacer(Modifier.height(16.dp))

        PrimaryButton(
            text = "🔐 Create Admin Account",
            onClick = { vm.setupAdmin(call, name, pass, pass2) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading
        )
    }
}

@Composable
private fun LoginCard(vm: AuthViewModel, state: com.radiosport.hamlog.viewmodel.AuthUiState) {
    var tab by remember { mutableStateOf(0) }   // 0=SignIn, 1=Register

    HamCard(modifier = Modifier.fillMaxWidth()) {
        // Tabs
        TabRow(
            selectedTabIndex = tab,
            containerColor   = BgSurface,
            contentColor     = Primary,
            indicator        = { tabPositions ->
                TabRowDefaults.PrimaryIndicator(Modifier.tabIndicatorOffset(tabPositions[tab]))
            },
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Tab(selected = tab == 0, onClick = { tab = 0; vm.clearError() },
                text = { Text("Sign In", fontWeight = if (tab == 0) FontWeight.SemiBold else FontWeight.Normal) })
            Tab(selected = tab == 1, onClick = { tab = 1; vm.clearError() },
                text = { Text("New Operator", fontWeight = if (tab == 1) FontWeight.SemiBold else FontWeight.Normal) })
        }

        AnimatedContent(targetState = tab, transitionSpec = { fadeIn() togetherWith fadeOut() }) { t ->
            if (t == 0) SignInPanel(vm, state) else RegisterPanel(vm, state)
        }
    }
}

@Composable
private fun SignInPanel(vm: AuthViewModel, state: com.radiosport.hamlog.viewmodel.AuthUiState) {
    var call     by remember { mutableStateOf("") }
    var pass     by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var remember by remember { mutableStateOf(false) }

    state.error?.let { AlertBanner(AlertType.ERROR, it); Spacer(Modifier.height(10.dp)) }

    FormField("Callsign", call, { call = it }, placeholder = "W1AW", isCallsign = true)
    Spacer(Modifier.height(10.dp))
    PasswordField("Password", pass, { pass = it }, showPass, { showPass = !showPass })
    Spacer(Modifier.height(8.dp))

    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = remember, onCheckedChange = { remember = it },
            colors  = CheckboxDefaults.colors(checkedColor = Primary, uncheckedColor = BorderColor)
        )
        Text("Remember me", color = TextSecondary, fontSize = 13.sp)
    }
    Spacer(Modifier.height(12.dp))

    PrimaryButton(
        text = if (state.isLoading) "Signing in…" else "Sign In →",
        onClick = { vm.login(call, pass, remember) },
        modifier = Modifier.fillMaxWidth(),
        enabled = !state.isLoading
    )
}

@Composable
private fun RegisterPanel(vm: AuthViewModel, state: com.radiosport.hamlog.viewmodel.AuthUiState) {
    var call  by remember { mutableStateOf("") }
    var name  by remember { mutableStateOf("") }
    var qth   by remember { mutableStateOf("") }
    var pass  by remember { mutableStateOf("") }
    var pass2 by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    state.error?.let { AlertBanner(AlertType.ERROR, it); Spacer(Modifier.height(10.dp)) }
    state.successMessage?.let { AlertBanner(AlertType.SUCCESS, it); Spacer(Modifier.height(10.dp)) }

    FormField("Callsign", call, { call = it }, placeholder = "W1AW", isCallsign = true, required = true)
    Spacer(Modifier.height(8.dp))
    FormField("Operator Name", name, { name = it }, placeholder = "Your Name")
    Spacer(Modifier.height(8.dp))
    FormField("QTH", qth, { qth = it }, placeholder = "City, Country")
    Spacer(Modifier.height(8.dp))
    PasswordField("Password", pass, { pass = it }, showPass, { showPass = !showPass })
    Spacer(Modifier.height(8.dp))
    PasswordField("Confirm Password", pass2, { pass2 = it }, showPass, { showPass = !showPass })
    Spacer(Modifier.height(12.dp))

    AlertBanner(AlertType.INFO, "📋 Registration requires admin approval before you can sign in.")
    Spacer(Modifier.height(12.dp))

    PrimaryButton(
        text = if (state.isLoading) "Registering…" else "📋 Register Operator",
        onClick = { vm.register(call, name, qth, pass, pass2) },
        modifier = Modifier.fillMaxWidth(),
        enabled = !state.isLoading
    )
}

@Composable
private fun PasswordField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    visible: Boolean,
    onToggle: () -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
            value    = value,
            onValueChange = onChange,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            trailingIcon = {
                IconButton(onClick = onToggle) {
                    Icon(
                        if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Toggle password",
                        tint = TextMuted
                    )
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor    = Primary,
                unfocusedBorderColor  = BorderColor,
                focusedContainerColor = BgInput,
                unfocusedContainerColor = BgInput,
                focusedTextColor      = TextBright,
                unfocusedTextColor    = TextPrimary,
                cursorColor           = Primary
            ),
            shape = RoundedCornerShape(6.dp)
        )
    }
}
