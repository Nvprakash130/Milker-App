package com.example.presentation.screens.voice

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.MilkerApplication
import com.example.ui.theme.SkyBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun VoiceScreen(navController: NavController, viewModel: VoiceViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val appContainer = (context.applicationContext as com.example.MilkerApplication).container

    val voiceState by viewModel.voiceState.collectAsState()
    val recognizedText by viewModel.recognizedText.collectAsState()
    val parsedResponse by viewModel.parsedResponse.collectAsState()
    val errorMsg by viewModel.errorMsg.collectAsState()

    val settingsFlow = remember { appContainer.repository.getSettings() }
    val settings by settingsFlow.collectAsState(initial = com.example.data.preferences.AppSettings())

    var backupInputText by remember { mutableStateOf("") }
    var showBackupInput by remember { mutableStateOf(false) }

    // Init speech and audio capture
    LaunchedEffect(Unit) {
        viewModel.initSpeech(context)
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startListening(settings.tamilVoiceEnabled)
        }
    }

    fun handleMicTap() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            if (voiceState == VoiceState.LISTENING) {
                viewModel.stopListening()
            } else {
                viewModel.startListening(settings.tamilVoiceEnabled)
            }
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Infinite transition for cosmic pulse effects
    val infiniteTransition = rememberInfiniteTransition(label = "voiceRipple")
    val pulseSize by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseSize"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF020617),
                        Color(0xFF0F172A),
                        Color(0xFF1E3A5F)
                    )
                )
            )
            .padding(24.dp)
    ) {
        // Back Navigation cheveron
        Box(
            modifier = Modifier
                .padding(top = 16.dp)
                .size(40.dp)
                .background(Color.White.copy(alpha = 0.08f), shape = CircleShape)
                .clickable { navController.popBackStack() }
                .align(Alignment.TopStart),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "←", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        // Top State Caption labels
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = when (voiceState) {
                    VoiceState.LISTENING -> "● LISTENING..."
                    VoiceState.PROCESSING -> "● PROCESSING AI..."
                    VoiceState.SUCCESS -> "● DEEPLY UNDERSTOOD ✓"
                    VoiceState.ERROR -> "● ASSISTANCE PAUSED"
                    VoiceState.IDLE -> "● ASSISTANT READY"
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = when (voiceState) {
                    VoiceState.LISTENING -> SkyBlue
                    VoiceState.SUCCESS -> Color(0xFF4ADE80)
                    VoiceState.ERROR -> Color(0xFFF87171)
                    else -> Color.White.copy(alpha = 0.6f)
                },
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Speak your delivery details naturally",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.4f)
            )
        }

        // Concentric animated circles behind the center element
        if (voiceState == VoiceState.LISTENING) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2, size.height / 2 - 40.dp.toPx())
                drawCircle(
                    color = SkyBlue.copy(alpha = pulseAlpha),
                    radius = 80.dp.toPx() * pulseSize,
                    center = center
                )
                drawCircle(
                    color = SkyBlue.copy(alpha = pulseAlpha * 0.7f),
                    radius = 120.dp.toPx() * (pulseSize + 0.3f),
                    center = center
                )
            }
        }

        // Central elements (Mic circle button & feedback cards)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-30).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Big mic circle button with state transition animations
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = when (voiceState) {
                                VoiceState.SUCCESS -> listOf(Color(0xFF10B981), Color(0xFF059669))
                                VoiceState.ERROR -> listOf(Color(0xFFEF4444), Color(0xFFDC2626))
                                else -> listOf(Color(0xFF1D4ED8), Color(0xFF3B82F6))
                            }
                        )
                    )
                    .clickable { handleMicTap() }
                    .testTag("voice_screen_mic_btn"),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = voiceState,
                    transitionSpec = {
                        scaleIn() + fadeIn() with scaleOut() + fadeOut()
                    },
                    label = "mic_state_icon"
                ) { state ->
                    Text(
                        text = when (state) {
                            VoiceState.LISTENING -> "🔊"
                            VoiceState.PROCESSING -> "⏳"
                            VoiceState.SUCCESS -> "✓"
                            VoiceState.ERROR -> "❌"
                            VoiceState.IDLE -> "🎤"
                        },
                        fontSize = 42.sp,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Waveform bar charts (Random oscillation row)
            AnimatedVisibility(
                visible = voiceState == VoiceState.LISTENING,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(12) { i ->
                        val barHeightFactor by infiniteTransition.animateFloat(
                            initialValue = 0.3f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(
                                    durationMillis = 400 + (i * 60) % 300,
                                    easing = EaseInOutSine
                                ),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "wbar_$i"
                        )
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(36.dp * barHeightFactor)
                                .background(SkyBlue, shape = RoundedCornerShape(2.dp))
                        )
                    }
                }
            }

            // Glass-morphic result caption card
            Spacer(modifier = Modifier.height(20.dp))
            if (recognizedText.isNotEmpty() || errorMsg.isNotEmpty() || parsedResponse.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(
                            1.dp,
                            if (voiceState == VoiceState.SUCCESS) Color(0xFF10B981).copy(alpha = 0.4f)
                            else if (voiceState == VoiceState.ERROR) Color(0xFFEF4444).copy(alpha = 0.4f)
                            else Color.White.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .widthIn(max = 280.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (voiceState == VoiceState.ERROR) "ERROR FEEDBACK" else "I UNDERSTOOD",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (voiceState == VoiceState.ERROR) Color(0xFFF87171) else SkyBlue
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (voiceState == VoiceState.ERROR) errorMsg else recognizedText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("recognized_voice_text")
                        )

                        if (parsedResponse.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = Color.White.copy(alpha = 0.1f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = parsedResponse,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF4ADE80),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Keyboard input fallback if voice recognizer fails or is unavailable in emulator!
            Spacer(modifier = Modifier.height(16.dp))
            if (!showBackupInput) {
                Text(
                    text = "Can't speak? Type command",
                    fontSize = 12.sp,
                    color = SkyBlue,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable { showBackupInput = true }
                        .padding(8.dp)
                )
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = backupInputText,
                            onValueChange = { backupInputText = it },
                            placeholder = { Text("e.g. 1.5 litre morning", color = Color.White.copy(alpha = 0.6f)) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = SkyBlue,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voice_backup_input")
                        )
                        Button(
                            onClick = {
                                if (backupInputText.isNotBlank()) {
                                    viewModel.processVoiceCommand(backupInputText)
                                    backupInputText = ""
                                    showBackupInput = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("GO", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Bottom section: examples list of speaking instructions
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (settings.tamilVoiceEnabled) "இப்படி சொல்லிப் பாருங்கள்" else "TRY SAYING",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.4f),
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val suggestions = if (settings.tamilVoiceEnabled) listOf(
                    "அரை லிட்டர் காலை",
                    "ஒரு லிட்டர் மாலை",
                    "நேற்று மாலை ஒரு லிட்டராக மாற்று"
                ) else listOf(
                    "Half litre morning",
                    "1 litre evening",
                    "Edit yesterday evening to 1 litre"
                )

                suggestions.forEach { suggest ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(99.dp))
                            .clickable {
                                viewModel.processVoiceCommand(suggest)
                            }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = suggest,
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
