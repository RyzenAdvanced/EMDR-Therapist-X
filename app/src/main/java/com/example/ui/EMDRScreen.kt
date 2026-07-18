package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.ASMRSoundType
import com.example.db.SessionLog
import com.example.ui.theme.EMDRStylesList
import com.example.ui.theme.EMDRThemeStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EMDRScreen(viewModel: EMDRViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val currentTheme = viewModel.currentStyle
    
    // Position goes from -1f (left) to 1f (right)
    val positionAnim = remember { Animatable(0f) }
    
    // Animate moving orb
    LaunchedEffect(uiState.isRunning, uiState.speedDurationMs) {
        if (uiState.isRunning) {
            var headingRight = true
            while (isActive) {
                // Determine next target destination
                val target = if (headingRight) 1f else -1f
                
                positionAnim.animateTo(
                    targetValue = target,
                    animationSpec = tween(
                        durationMillis = if (positionAnim.value == 0f) uiState.speedDurationMs / 2 else uiState.speedDurationMs,
                        easing = LinearEasing
                    )
                )
                
                // Trigger localized beep when reaching extreme borders
                viewModel.playBeep(headingRight)
                
                // Reverse direction
                headingRight = !headingRight
            }
        } else {
            positionAnim.snapTo(0f)
        }
    }

    // Continuously report current pan values to the Audio Engine for active 3D panning
    LaunchedEffect(positionAnim.value) {
        viewModel.updateAudioPan(positionAnim.value)
    }

    // Enforce dynamic end-to-end RTL support based on chosen language
    CompositionLocalProvider(LocalLayoutDirection provides uiState.selectedLanguage.direction) {
        if (uiState.activeProfile == null) {
            OnboardingScreen(
                uiState = uiState,
                onCreateProfile = { viewModel.createProfile(it) },
                onRestoreProfile = { viewModel.restoreProfile(it) },
                onQuickSelectProfile = { viewModel.selectProfile(it) },
                onLanguageChange = { viewModel.setLanguage(it) }
            )
        } else {
            var activeTab by remember { mutableStateOf("therapy") } // "therapy", "history", "guide"
            var showSettingsSheet by remember { mutableStateOf(false) }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = currentTheme.background,
                topBar = {
                    EMDRTopBar(
                        profileName = uiState.activeProfile?.name ?: "",
                        token = uiState.activeProfile?.token ?: "",
                        currentTheme = currentTheme,
                        selectedLanguage = uiState.selectedLanguage,
                        onLogout = { viewModel.logoutProfile() },
                        onLanguageChange = { viewModel.setLanguage(it) }
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = currentTheme.surface,
                        contentColor = currentTheme.textPrimary,
                        modifier = Modifier.height(72.dp)
                    ) {
                        NavigationBarItem(
                            selected = activeTab == "therapy",
                            onClick = { activeTab = "therapy" },
                            icon = { Icon(Icons.Default.Spa, contentDescription = "Therapy") },
                            label = { 
                                Text(
                                    text = EMDRLocalization.translate("session", uiState.selectedLanguage), 
                                    fontSize = 11.sp, 
                                    fontWeight = FontWeight.Bold
                                ) 
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = currentTheme.primary,
                                selectedTextColor = currentTheme.primary,
                                indicatorColor = currentTheme.secondary.copy(alpha = 0.3f),
                                unselectedIconColor = currentTheme.textSecondary,
                                unselectedTextColor = currentTheme.textSecondary
                            )
                        )
                        NavigationBarItem(
                            selected = activeTab == "history",
                            onClick = { activeTab = "history" },
                            icon = { Icon(Icons.Default.History, contentDescription = "History") },
                            label = { 
                                Text(
                                    text = EMDRLocalization.translate("relief_logs", uiState.selectedLanguage), 
                                    fontSize = 11.sp, 
                                    fontWeight = FontWeight.Bold
                                ) 
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = currentTheme.primary,
                                selectedTextColor = currentTheme.primary,
                                indicatorColor = currentTheme.secondary.copy(alpha = 0.3f),
                                unselectedIconColor = currentTheme.textSecondary,
                                unselectedTextColor = currentTheme.textSecondary
                            )
                        )
                        NavigationBarItem(
                            selected = activeTab == "guide",
                            onClick = { activeTab = "guide" },
                            icon = { Icon(Icons.Default.MenuBook, contentDescription = "Guide") },
                            label = { 
                                Text(
                                    text = EMDRLocalization.translate("configure", uiState.selectedLanguage), 
                                    fontSize = 11.sp, 
                                    fontWeight = FontWeight.Bold
                                ) 
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = currentTheme.primary,
                                selectedTextColor = currentTheme.primary,
                                indicatorColor = currentTheme.secondary.copy(alpha = 0.3f),
                                unselectedIconColor = currentTheme.textSecondary,
                                unselectedTextColor = currentTheme.textSecondary
                            )
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTab) {
                        "therapy" -> {
                            TherapyTabContent(
                                uiState = uiState,
                                currentTheme = currentTheme,
                                position = positionAnim.value,
                                onOpenSettings = { showSettingsSheet = true },
                                onStartSession = { viewModel.startSudsFlow() },
                                onStopSession = { viewModel.stopEmdrTherapy() },
                                onGoalSelect = { viewModel.setGoal(it) }
                            )
                        }
                        "history" -> {
                            HistoryTabContent(
                                logs = uiState.activeLogs,
                                currentTheme = currentTheme,
                                selectedLanguage = uiState.selectedLanguage,
                                onClearHistory = { viewModel.clearHistory() }
                            )
                        }
                        "guide" -> {
                            GuideTabContent(
                                currentTheme = currentTheme,
                                selectedLanguage = uiState.selectedLanguage
                            )
                        }
                    }
                }
            }

            // Custom Bottom Sheet for Therapy Settings
            if (showSettingsSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showSettingsSheet = false },
                    containerColor = currentTheme.surface,
                    scrimColor = Color.Black.copy(alpha = 0.4f)
                ) {
                    TherapySettingsSheet(
                        uiState = uiState,
                        currentTheme = currentTheme,
                        onSpeedChange = { viewModel.setSpeed(it) },
                        onToggleBeep = { viewModel.toggleBeep() },
                        onToggleVisuals = { viewModel.toggleVisuals() },
                        onSoundTypeChange = { viewModel.setSoundType(it) },
                        onSelectStyle = { viewModel.selectStyle(it) },
                        onGoalSelect = { viewModel.setGoal(it) }
                    )
                }
            }

            // SUDs Therapy Guidance Dialogue Flows
            if (uiState.showSudsPrompt) {
                SudsDialogFlow(
                    uiState = uiState,
                    currentTheme = currentTheme,
                    onPreSudsChanged = { viewModel.setPreSuds(it) },
                    onPostSudsChanged = { viewModel.setPostSuds(it) },
                    onProceedToReady = { viewModel.proceedToReadyToStart() },
                    onStartSession = { viewModel.startEmdrTherapy() },
                    onSaveLog = { viewModel.saveSessionLog() },
                    onDismiss = { viewModel.cancelSudsFlow() }
                )
            }
        }
    }
}

// ---------------- WELCOME ONBOARDING & RESTORE VIEWS ----------------

@Composable
fun OnboardingScreen(
    uiState: EMDRState,
    onCreateProfile: (String) -> Unit,
    onRestoreProfile: (String) -> Unit,
    onQuickSelectProfile: (String) -> Unit,
    onLanguageChange: (EMDRLanguage) -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var tokenInput by remember { mutableStateOf("") }
    var isRestoring by remember { mutableStateOf(false) }
    val lang = uiState.selectedLanguage

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F13)) // Deep atmospheric start screen
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Atmospheric Ambient Background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFF2D4F4F).copy(alpha = 0.2f),
                radius = 400.dp.toPx(),
                center = Offset(size.width * 0.2f, size.height * 0.3f)
            )
            drawCircle(
                color = Color(0xFF7C4DFF).copy(alpha = 0.15f),
                radius = 350.dp.toPx(),
                center = Offset(size.width * 0.8f, size.height * 0.7f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            
            // End-to-end language selector at the very top of onboarding
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                EMDRLanguage.values().forEach { l ->
                    val isSelected = l == lang
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFF00E5FF) else Color(0xFF1F1F2E))
                            .clickable { onLanguageChange(l) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = l.displayName,
                            color = if (isSelected) Color.Black else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Animated Zen Icon Logo
            val infiniteTransition = rememberInfiniteTransition()
            val scale by infiniteTransition.animateFloat(
                initialValue = 0.95f,
                targetValue = 1.05f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2500, easing = EaseInOutSine),
                    repeatMode = RepeatMode.Reverse
                )
            )

            Box(
                modifier = Modifier
                    .size(70.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .background(
                        Brush.radialGradient(listOf(Color(0xFF00E5FF).copy(alpha = 0.3f), Color.Transparent)),
                        CircleShape
                    )
                    .border(2.dp, Color(0xFF00E5FF).copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Spa,
                    contentDescription = "Zen Logo",
                    tint = Color(0xFF00E5FF),
                    modifier = Modifier.size(36.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = EMDRLocalization.translate("app_title", lang),
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = EMDRLocalization.translate("app_subtitle", lang),
                    color = Color(0xFFAAAAAA),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }

            // Card container for Onboarding Form
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A24)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (!isRestoring) {
                        Text(
                            text = EMDRLocalization.translate("create_profile", lang),
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text(EMDRLocalization.translate("name_label", lang), color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF00E5FF),
                                unfocusedBorderColor = Color.DarkGray
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("name_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        Button(
                            onClick = { onCreateProfile(nameInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("generate_profile_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(EMDRLocalization.translate("generate_token", lang), color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        TextButton(
                            onClick = { isRestoring = true },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(EMDRLocalization.translate("or_restore", lang), color = Color(0xFFD1C4E9))
                        }
                    } else {
                        Text(
                            text = EMDRLocalization.translate("restore_profile", lang),
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = tokenInput,
                            onValueChange = { tokenInput = it },
                            label = { Text(EMDRLocalization.translate("token_label", lang), color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF00E5FF),
                                unfocusedBorderColor = Color.DarkGray
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("token_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            isError = uiState.tokenInputError != null
                        )

                        if (uiState.tokenInputError != null) {
                            Text(
                                text = EMDRLocalization.translate("token_not_found", lang),
                                color = Color.Red,
                                fontSize = 12.sp
                            )
                        }

                        Button(
                            onClick = { onRestoreProfile(tokenInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD1C4E9)),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("restore_profile_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(EMDRLocalization.translate("verify_token", lang), color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        TextButton(
                            onClick = { isRestoring = false },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(EMDRLocalization.translate("back_to_create", lang), color = Color(0xFF00E5FF))
                        }
                    }
                }
            }

            // Export APK Button
            val context = LocalContext.current
            Button(
                onClick = { shareApk(context) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333344)),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(18.dp))
                    Text("Export & Share APK", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // Quick Selection list of Profiles already saved on device
            if (uiState.availableProfiles.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = EMDRLocalization.translate("recent_profiles", lang),
                        color = Color.Gray,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    uiState.availableProfiles.forEach { profile ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onQuickSelectProfile(profile.token) },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2A)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Icon(Icons.Default.AccountCircle, contentDescription = "User", tint = Color(0xFFD1C4E9))
                                    Column {
                                        Text(profile.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(profile.token, color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    }
                                }
                                Icon(
                                    imageVector = if (lang.direction == LayoutDirection.Rtl) Icons.Default.ArrowBackIos else Icons.Default.ArrowForwardIos, 
                                    contentDescription = "Select", 
                                    tint = Color.Gray, 
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------- HEADER APP BAR ----------------

@Composable
fun EMDRTopBar(
    profileName: String,
    token: String,
    currentTheme: EMDRThemeStyle,
    selectedLanguage: EMDRLanguage,
    onLogout: () -> Unit,
    onLanguageChange: (EMDRLanguage) -> Unit
) {
    val context = LocalContext.current
    var langDropdownExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(currentTheme.background)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(currentTheme.secondary.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Spa,
                    contentDescription = "Spa Icon",
                    tint = currentTheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = EMDRLocalization.translate("app_title", selectedLanguage),
                    color = currentTheme.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("EMDR Token", token)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, EMDRLocalization.translate("token_copied", selectedLanguage), Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text(
                        text = "$profileName • $token",
                        color = currentTheme.textSecondary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Token",
                        tint = currentTheme.textSecondary,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Live language change button in toolbar
            Box {
                Button(
                    onClick = { langDropdownExpanded = true },
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.surfaceVariant),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Language, contentDescription = "Language", tint = currentTheme.primary, modifier = Modifier.size(14.dp))
                        Text(selectedLanguage.displayName, color = currentTheme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                DropdownMenu(
                    expanded = langDropdownExpanded,
                    onDismissRequest = { langDropdownExpanded = false },
                    modifier = Modifier.background(currentTheme.surface)
                ) {
                    EMDRLanguage.values().forEach { l ->
                        DropdownMenuItem(
                            text = { Text(l.displayName, color = currentTheme.textPrimary, fontSize = 13.sp) },
                            onClick = {
                                onLanguageChange(l)
                                langDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            IconButton(
                onClick = onLogout,
                colors = IconButtonDefaults.iconButtonColors(contentColor = currentTheme.textSecondary)
            ) {
                Icon(imageVector = Icons.Default.Logout, contentDescription = "Log Out", modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ---------------- THERAPY SESSION VIEW TAB ----------------

@Composable
fun TherapyTabContent(
    uiState: EMDRState,
    currentTheme: EMDRThemeStyle,
    position: Float,
    onOpenSettings: () -> Unit,
    onStartSession: () -> Unit,
    onStopSession: () -> Unit,
    onGoalSelect: (EMDRGoal) -> Unit
) {
    val lang = uiState.selectedLanguage
    val goalContent = EMDRLocalization.getGoals(lang)[uiState.selectedGoal]

    // Cycle cognitive affirmations / interweaves every 6 seconds to reprogram traumatic neural loops
    var activeInterweaveIdx by remember { mutableStateOf(0) }
    LaunchedEffect(uiState.isRunning, uiState.selectedGoal) {
        if (uiState.isRunning) {
            activeInterweaveIdx = 0
            while (isActive) {
                delay(6000)
                val total = goalContent?.cognitiveInterweaves?.size ?: 1
                activeInterweaveIdx = (activeInterweaveIdx + 1) % total
            }
        } else {
            activeInterweaveIdx = 0
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        
        // Horizontal goal preset quick select buttons when session is NOT running
        if (!uiState.isRunning) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = EMDRLocalization.translate("select_goal", lang),
                    color = currentTheme.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EMDRGoal.values().forEach { goal ->
                        val isSelected = uiState.selectedGoal == goal
                        val info = EMDRLocalization.getGoals(lang)[goal]
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) currentTheme.primary else currentTheme.surface)
                                .border(1.dp, currentTheme.border, RoundedCornerShape(12.dp))
                                .clickable { onGoalSelect(goal) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = info?.title ?: goal.name,
                                color = if (isSelected) currentTheme.background else currentTheme.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Clinical bilateral stimulation board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(currentTheme.surface)
                .border(1.dp, currentTheme.border, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            // Visual Ambient Glow Layer
            if (uiState.asmrVisualsEnabled) {
                ASMRBackground(currentTheme.primary, uiState.isRunning, position)
            }

            // Symmetrical guide track line
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(2.dp)
                    .background(currentTheme.primary.copy(alpha = 0.12f))
            )

            // Dynamic moving focus orb
            BoxWithConstraints(modifier = Modifier.fillMaxWidth(0.92f)) {
                val orbSize = 52.dp
                val halfTravelRange = (maxWidth - orbSize) / 2
                
                Box(
                    modifier = Modifier
                        .offset(x = halfTravelRange * position + halfTravelRange)
                        .size(orbSize)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    currentTheme.primary,
                                    currentTheme.primary.copy(alpha = 0.5f),
                                    Color.Transparent
                                )
                            ),
                            CircleShape
                        )
                        .blur(if (uiState.asmrVisualsEnabled) 3.dp else 0.dp)
                        .testTag("visual_orb")
                ) {
                    // Center bright solid target for precision visual lock
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.Center)
                            .background(Color.White, CircleShape)
                    )
                }
            }

            // Instructional text inside empty sweep area
            if (!uiState.isRunning) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = EMDRLocalization.translate("follow_with_eyes", lang),
                        color = currentTheme.textSecondary.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(top = 100.dp)
                    )
                }
            } else {
                // Elapsed counter showing duration safely
                val min = uiState.sessionDurationSeconds / 60
                val sec = uiState.sessionDurationSeconds % 60
                val timeString = String.format(Locale.getDefault(), "%02d:%02d", min, sec)
                
                Text(
                    text = timeString,
                    color = currentTheme.textPrimary.copy(alpha = 0.7f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 20.dp)
                )
            }
        }

        // Active Theme Style Name Indicator & Cognitive Focus Panel
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = EMDRLocalization.translate("style", lang), color = currentTheme.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(text = currentTheme.name, color = currentTheme.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = currentTheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.clickable { onOpenSettings() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = currentTheme.primary, modifier = Modifier.size(16.dp))
                    Text(EMDRLocalization.translate("configure", lang), color = currentTheme.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // DYNAMIC PREPARATORY GUIDE OR CYCLING COGNITIVE INTERWEAVE statements based on NLP Goal
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = currentTheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = borderStrokeForTheme(currentTheme)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!uiState.isRunning) {
                    Text(
                        text = goalContent?.title ?: "",
                        color = currentTheme.primary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = goalContent?.description ?: "",
                        color = currentTheme.textPrimary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = goalContent?.setupInstructions ?: "",
                        color = currentTheme.textSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                } else {
                    Text(
                        text = if (lang == EMDRLanguage.HEBREW) "מיקוד קוגניטיבי (NLP)" else if (lang == EMDRLanguage.RUSSIAN) "Рефрейминг (NLP)" else "Cognitive Focus Affirmation (NLP)",
                        color = currentTheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    // Smoothly animate the cross-fade of statements
                    AnimatedContent(
                        targetState = activeInterweaveIdx,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(500)) togetherWith fadeOut(animationSpec = tween(500))
                        }
                    ) { index ->
                        val affirmation = goalContent?.cognitiveInterweaves?.getOrNull(index) ?: ""
                        Text(
                            text = affirmation,
                            color = currentTheme.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 20.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Action Deck
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!uiState.isRunning) {
                Button(
                    onClick = onStartSession,
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(54.dp)
                        .testTag("start_session_button"),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = currentTheme.background, modifier = Modifier.size(24.dp))
                        Text(
                            text = EMDRLocalization.translate("begin_sweep", lang),
                            color = currentTheme.background,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            } else {
                Button(
                    onClick = onStopSession,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(54.dp)
                        .testTag("stop_session_button"),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop", tint = Color.White, modifier = Modifier.size(24.dp))
                        Text(
                            text = EMDRLocalization.translate("complete_session", lang),
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

// ---------------- THERAPY CONFIGURATION SHEET ----------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TherapySettingsSheet(
    uiState: EMDRState,
    currentTheme: EMDRThemeStyle,
    onSpeedChange: (Int) -> Unit,
    onToggleBeep: () -> Unit,
    onToggleVisuals: () -> Unit,
    onSoundTypeChange: (ASMRSoundType) -> Unit,
    onSelectStyle: (Int) -> Unit,
    onGoalSelect: (EMDRGoal) -> Unit
) {
    val lang = uiState.selectedLanguage

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = EMDRLocalization.translate("therapy_settings", lang),
            color = currentTheme.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold
        )

        // Goal selector in configuration panel
        Column {
            Text(
                text = EMDRLocalization.translate("select_goal", lang),
                color = currentTheme.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EMDRGoal.values().forEach { goal ->
                    val isSelected = uiState.selectedGoal == goal
                    val info = EMDRLocalization.getGoals(lang)[goal]
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) currentTheme.primary else currentTheme.surfaceVariant)
                            .border(1.dp, currentTheme.border, RoundedCornerShape(12.dp))
                            .clickable { onGoalSelect(goal) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = info?.title ?: goal.name,
                            color = if (isSelected) currentTheme.background else currentTheme.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Divider(color = currentTheme.border)

        // 1. Theme style selector (20 different Styles)
        Column {
            Text(
                text = EMDRLocalization.translate("select_style", lang),
                color = currentTheme.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EMDRStylesList.forEachIndexed { idx, style ->
                    val isSelected = uiState.styleIndex == idx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) currentTheme.primary else currentTheme.surfaceVariant)
                            .border(1.dp, style.primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable { onSelectStyle(idx) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(style.primary, CircleShape)
                            )
                            Text(
                                text = style.name,
                                color = if (isSelected) currentTheme.background else currentTheme.textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Divider(color = currentTheme.border)

        // 2. Speed Slider
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = EMDRLocalization.translate("sweep_speed", lang), color = currentTheme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    text = "${uiState.speedDurationMs} ms",
                    color = currentTheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp
                )
            }
            Text(
                text = EMDRLocalization.translate("speed_desc", lang),
                color = currentTheme.textSecondary,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
            )
            Slider(
                value = uiState.speedDurationMs.toFloat(),
                onValueChange = { onSpeedChange(it.toInt()) },
                valueRange = 400f..3500f,
                colors = SliderDefaults.colors(
                    thumbColor = currentTheme.primary,
                    activeTrackColor = currentTheme.primary,
                    inactiveTrackColor = currentTheme.border
                )
            )
        }

        Divider(color = currentTheme.border)

        // 3. Audio ASMR controls
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = EMDRLocalization.translate("asmr_sound", lang), color = currentTheme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ASMRSoundType.values().forEach { soundType ->
                    val isSelected = uiState.soundType == soundType
                    val label = when (soundType) {
                        ASMRSoundType.NONE -> EMDRLocalization.translate("silent", lang)
                        ASMRSoundType.BINAURAL_BEAT -> EMDRLocalization.translate("sound_healing", lang)
                        ASMRSoundType.OCEAN_TIDES -> EMDRLocalization.translate("sound_ocean", lang)
                        ASMRSoundType.SOFT_RAIN -> EMDRLocalization.translate("sound_rain", lang)
                    }
                    
                    val icon = when (soundType) {
                        ASMRSoundType.NONE -> Icons.Default.VolumeOff
                        ASMRSoundType.BINAURAL_BEAT -> Icons.Default.Hearing
                        ASMRSoundType.OCEAN_TIDES -> Icons.Default.Waves
                        ASMRSoundType.SOFT_RAIN -> Icons.Default.WaterDrop
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) currentTheme.primary else currentTheme.surfaceVariant)
                            .clickable { onSoundTypeChange(soundType) }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, contentDescription = label, tint = if (isSelected) currentTheme.background else currentTheme.textPrimary, modifier = Modifier.size(16.dp))
                            Text(label, color = if (isSelected) currentTheme.background else currentTheme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Alternating border beeps
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = EMDRLocalization.translate("edge_beep", lang), color = currentTheme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(text = EMDRLocalization.translate("edge_beep_desc", lang), color = currentTheme.textSecondary, fontSize = 11.sp)
                }
                Switch(
                    checked = uiState.beepSoundEnabled,
                    onCheckedChange = { onToggleBeep() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = currentTheme.primary,
                        checkedTrackColor = currentTheme.primary.copy(alpha = 0.5f),
                        uncheckedTrackColor = currentTheme.surfaceVariant
                    )
                )
            }
        }

        Divider(color = currentTheme.border)

        // 4. Visuals Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = EMDRLocalization.translate("glow_effects", lang), color = currentTheme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = EMDRLocalization.translate("glow_effects_desc", lang), color = currentTheme.textSecondary, fontSize = 11.sp)
            }
            Switch(
                checked = uiState.asmrVisualsEnabled,
                onCheckedChange = { onToggleVisuals() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = currentTheme.primary,
                    checkedTrackColor = currentTheme.primary.copy(alpha = 0.5f),
                    uncheckedTrackColor = currentTheme.surfaceVariant
                )
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ---------------- TREATMENT DIALOGS (SUDs PROTOCOL) ----------------

@Composable
fun SudsDialogFlow(
    uiState: EMDRState,
    currentTheme: EMDRThemeStyle,
    onPreSudsChanged: (Int) -> Unit,
    onPostSudsChanged: (Int) -> Unit,
    onProceedToReady: () -> Unit,
    onStartSession: () -> Unit,
    onSaveLog: () -> Unit,
    onDismiss: () -> Unit
) {
    val lang = uiState.selectedLanguage
    val goalContent = EMDRLocalization.getGoals(lang)[uiState.selectedGoal]

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = currentTheme.surface,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .widthIn(max = 480.dp),
        confirmButton = {},
        dismissButton = {},
        title = {
            Text(
                text = when (uiState.currentStep) {
                    SudsStep.PRE_SESSION -> EMDRLocalization.translate("assess_distress_pre", lang)
                    SudsStep.READY_TO_START -> EMDRLocalization.translate("preparation_guide", lang)
                    SudsStep.POST_SESSION -> EMDRLocalization.translate("assess_distress_post", lang)
                    else -> ""
                },
                color = currentTheme.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (uiState.currentStep) {
                    SudsStep.PRE_SESSION -> {
                        Text(
                            text = EMDRLocalization.translate("suds_pre_desc", lang),
                            color = currentTheme.textSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        
                        Text(
                            text = EMDRLocalization.translate("suds_pre_question", lang),
                            color = currentTheme.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .background(currentTheme.primary.copy(alpha = 0.15f), CircleShape)
                                .border(2.dp, currentTheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${uiState.preSudsValue}",
                                color = currentTheme.primary,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Slider(
                            value = uiState.preSudsValue.toFloat(),
                            onValueChange = { onPreSudsChanged(it.toInt()) },
                            valueRange = 0f..10f,
                            steps = 9,
                            colors = SliderDefaults.colors(
                                thumbColor = currentTheme.primary,
                                activeTrackColor = currentTheme.primary,
                                inactiveTrackColor = currentTheme.border
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(EMDRLocalization.translate("suds_0", lang), color = currentTheme.textSecondary, fontSize = 11.sp)
                            Text(EMDRLocalization.translate("suds_10", lang), color = currentTheme.textSecondary, fontSize = 11.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = currentTheme.textPrimary)
                            ) {
                                Text(EMDRLocalization.translate("cancel", lang))
                            }
                            Button(
                                onClick = onProceedToReady,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.5f).testTag("proceed_to_ready_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary)
                            ) {
                                Text(EMDRLocalization.translate("next_step", lang), color = currentTheme.background, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    SudsStep.READY_TO_START -> {
                        Text(
                            text = goalContent?.setupInstructions ?: EMDRLocalization.translate("prep_instruction", lang),
                            color = currentTheme.textPrimary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )

                        Text(
                            text = EMDRLocalization.translate("prep_breath", lang),
                            color = currentTheme.primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = currentTheme.textPrimary)
                            ) {
                                Text(EMDRLocalization.translate("back", lang))
                            }
                            Button(
                                onClick = onStartSession,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.5f).testTag("start_therapy_now_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary)
                            ) {
                                Text(EMDRLocalization.translate("begin_sweep", lang), color = currentTheme.background, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    SudsStep.POST_SESSION -> {
                        val distressDrop = uiState.preSudsValue - uiState.postSudsValue
                        val reliefPercentage = if (uiState.preSudsValue > 0) {
                            (distressDrop.toFloat() / uiState.preSudsValue.toFloat() * 100).toInt()
                        } else {
                            0
                        }

                        Text(
                            text = goalContent?.postSessionPrompt ?: EMDRLocalization.translate("assess_distress_post", lang),
                            color = currentTheme.textSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )

                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .background(currentTheme.primary.copy(alpha = 0.15f), CircleShape)
                                .border(2.dp, currentTheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${uiState.postSudsValue}",
                                color = currentTheme.primary,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Slider(
                            value = uiState.postSudsValue.toFloat(),
                            onValueChange = { onPostSudsChanged(it.toInt()) },
                            valueRange = 0f..10f,
                            steps = 9,
                            colors = SliderDefaults.colors(
                                thumbColor = currentTheme.primary,
                                activeTrackColor = currentTheme.primary,
                                inactiveTrackColor = currentTheme.border
                            )
                        )

                        if (distressDrop > 0) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = currentTheme.secondary.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.TrendingDown, contentDescription = "Distress Drop", tint = currentTheme.primary)
                                    Text(
                                        text = "${EMDRLocalization.translate("relief_percentage", lang)}: $reliefPercentage%.",
                                        color = currentTheme.textPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = EMDRLocalization.translate("suds_0", lang),
                                color = currentTheme.textSecondary,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }

                        Button(
                            onClick = onSaveLog,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_log_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primary)
                        ) {
                            Text(EMDRLocalization.translate("save_session", lang), color = currentTheme.background, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {}
                }
            }
        }
    )
}

// ---------------- HISTORY TAB CONTENT ----------------

@Composable
fun HistoryTabContent(
    logs: List<SessionLog>,
    currentTheme: EMDRThemeStyle,
    selectedLanguage: EMDRLanguage,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = EMDRLocalization.translate("relief_logs", selectedLanguage),
                    color = currentTheme.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            if (logs.isNotEmpty()) {
                IconButton(onClick = onClearHistory) {
                    Icon(Icons.Default.DeleteForever, contentDescription = "Clear Logs", tint = Color.Red.copy(alpha = 0.7f))
                }
            }
        }

        if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(currentTheme.surface)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.History, contentDescription = "No Logs", tint = currentTheme.textSecondary, modifier = Modifier.size(48.dp))
                    Text(
                        text = EMDRLocalization.translate("no_logs", selectedLanguage),
                        color = currentTheme.textPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(logs) { log ->
                    val dateFormat = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())
                    val dateStr = dateFormat.format(Date(log.timestamp))
                    
                    val change = log.preSuds - log.postSuds
                    val progressColor = if (change > 0) Color(0xFF66BB6A) else if (change < 0) Color(0xFFEF5350) else currentTheme.textSecondary
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = currentTheme.surface),
                        border = borderStrokeForTheme(currentTheme),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Timer, contentDescription = "Duration", tint = currentTheme.primary, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "${log.durationSeconds} ${EMDRLocalization.translate("duration", selectedLanguage)}",
                                        color = currentTheme.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                                Text(
                                    text = dateStr,
                                    color = currentTheme.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(EMDRLocalization.translate("pre_suds", selectedLanguage) + " -> " + EMDRLocalization.translate("post_suds", selectedLanguage), color = currentTheme.textSecondary, fontSize = 11.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("${log.preSuds}", color = currentTheme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                        Icon(
                                            imageVector = if (selectedLanguage.direction == LayoutDirection.Rtl) Icons.Default.ArrowBack else Icons.Default.ArrowForward, 
                                            contentDescription = "to", 
                                            tint = currentTheme.textSecondary, 
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text("${log.postSuds}", color = progressColor, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                    }
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(progressColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (change > 0) "+$change" else if (change < 0) "Reprocess" else "Flat",
                                        color = progressColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${EMDRLocalization.translate("style", selectedLanguage)}: ${log.styleName}",
                                    color = currentTheme.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Helper to provide a theme-specific card border
@Composable
fun borderStrokeForTheme(currentTheme: EMDRThemeStyle): androidx.compose.foundation.BorderStroke? {
    return androidx.compose.foundation.BorderStroke(1.dp, currentTheme.border)
}

// ---------------- HOW TO TREATMENT GUIDE ----------------

@Composable
fun GuideTabContent(currentTheme: EMDRThemeStyle, selectedLanguage: EMDRLanguage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = EMDRLocalization.translate("how_to_guide", selectedLanguage),
            color = currentTheme.textPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Text(
            text = EMDRLocalization.translate("guide_p1", selectedLanguage),
            color = currentTheme.textPrimary,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = currentTheme.surface),
            border = borderStrokeForTheme(currentTheme)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Bilateral Stimulation Protocol",
                    color = currentTheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                
                GuideStepItem("1", "Identify target memory", "Hold in mind a troubling memory, a negative self-belief, or active anxiety.", currentTheme)
                GuideStepItem("2", "Rate pre-SUDs level", "Note your distress level from 0 (complete peace) to 10 (extreme disturbance).", currentTheme)
                GuideStepItem("3", "Follow the orb", "Keep your head stationary. Follow the moving orb visually from side to side. Listen to panned ASMR soundscapes.", currentTheme)
                GuideStepItem("4", "Allow processing", "Let any physical sensations, memories, or feelings arise without judgment. Let them go.", currentTheme)
                GuideStepItem("5", "Evaluate progress", "After stopping, rate distress levels again to track progress.", currentTheme)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = currentTheme.surface),
            border = borderStrokeForTheme(currentTheme)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "ASMR & Healing Sounds",
                    color = currentTheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = EMDRLocalization.translate("guide_p2", selectedLanguage) + " " + EMDRLocalization.translate("guide_p3", selectedLanguage),
                    color = currentTheme.textPrimary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun GuideStepItem(num: String, title: String, desc: String, currentTheme: EMDRThemeStyle) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(currentTheme.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(num, color = currentTheme.background, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = currentTheme.textPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(desc, color = currentTheme.textSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
fun ASMRBackground(orbColor: Color, isRunning: Boolean, orbPosition: Float) {
    val gradientBrush = Brush.radialGradient(
        colors = listOf(orbColor.copy(alpha = 0.22f), Color.Transparent),
        center = Offset(
            x = 500f + (orbPosition * 450f),
            y = 800f
        ),
        radius = 1200f
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBrush)
            .alpha(if (isRunning) 1f else 0.5f)
    )
}

fun shareApk(context: Context) {
    try {
        val app = context.applicationInfo
        val filePath = app.sourceDir
        val file = java.io.File(filePath)
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(android.content.Intent.createChooser(intent, "Share APK"))
    } catch (e: Exception) {
        Toast.makeText(context, "Failed to share APK: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}
