package com.noorlearn.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.noorlearn.data.local.OFFLINE_HEART_FAQS
import com.noorlearn.data.local.WorshipContentTranslations
import com.noorlearn.data.speech.SpeechState
import com.noorlearn.ui.components.LanguageQuickChip
import com.noorlearn.ui.components.LanguageSelectionDialog
import com.noorlearn.ui.components.PermissionDeniedSettingsDialog
import com.noorlearn.ui.components.PermissionRationaleDialog
import com.noorlearn.ui.components.findActivity
import com.noorlearn.ui.components.openAppSettings
import com.noorlearn.ui.components.rememberRegionalSpeechController
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen(
    navController: NavController,
    viewModel: ChatbotViewModel = hiltViewModel()
) {
    val messages by viewModel.messages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSignedIn by viewModel.isSignedIn.collectAsState()
    val speechState by viewModel.speechState.collectAsState()
    val appLanguage = LocalAppLanguage.current
    val strings = LocalStrings.current
    var textState by remember { mutableStateOf(TextFieldValue("")) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showMicRationaleDialog by remember { mutableStateOf(false) }
    var showMicSettingsDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    val speechController = rememberRegionalSpeechController()
    val isListening = speechState is SpeechState.Listening ||
        speechState is SpeechState.PartialResult ||
        speechState is SpeechState.Processing

    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopVoiceInput()
            viewModel.resetVoiceInput()
        }
    }

    LaunchedEffect(speechState) {
        when (val s = speechState) {
            is SpeechState.PartialResult -> {
                if (s.text.isNotBlank()) {
                    textState = TextFieldValue(s.text, TextRange(s.text.length))
                }
            }
            is SpeechState.Success -> {
                if (s.text.isNotBlank()) {
                    textState = TextFieldValue(s.text, TextRange(s.text.length))
                }
                viewModel.resetVoiceInput()
            }
            is SpeechState.Error -> {
                if (s.message.isNotBlank()) {
                    Toast.makeText(context, s.message, Toast.LENGTH_SHORT).show()
                }
                viewModel.resetVoiceInput()
            }
            else -> Unit
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                viewModel.startVoiceInput(appLanguage)
            } else {
                val activity = context.findActivity()
                val canAskAgain = activity != null &&
                    ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.RECORD_AUDIO)
                if (canAskAgain) {
                    Toast.makeText(
                        context,
                        "Microphone permission is required for voice questions.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    showMicSettingsDialog = true
                }
            }
        }
    )

    LaunchedEffect(messages.size, isLoading, isImeVisible) {
        if (messages.isNotEmpty()) {
            val targetIdx = (messages.lastIndex + if (isLoading) 1 else 0).coerceAtLeast(0)
            listState.animateScrollToItem(targetIdx)
        }
    }

    val speakToggle = { messageId: String, text: String ->
        val cleanText = text.replace("**", "").replace("*", "")
        speechController.speakTranslation(
            key = messageId,
            text = cleanText,
            language = appLanguage
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0, 0, 0, 0),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(Color.White.copy(alpha = 0.15f), shape = RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.SmartToy,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            OnlinePulseIndicator()
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "NoorLearn AI",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                strings.aiSubtitle,
                                color = Color.White.copy(alpha = 0.72f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    LanguageQuickChip(
                        onClick = { showLanguageDialog = true },
                        modifier = Modifier.padding(end = if (messages.isEmpty()) 12.dp else 4.dp)
                    )
                    if (messages.isNotEmpty()) {
                        IconButton(onClick = { 
                            viewModel.clearChat()
                            speechController.stop()
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Clear Chat",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TwilightDeep
                )
            )
        },
        containerColor = BeigeBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BeigeBackground)
                .gridBackground()
                .padding(padding)
                .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.navigationBars))
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(2.dp, RoundedCornerShape(24.dp))
                                .background(
                                    brush = Brush.linearGradient(listOf(TwilightDeep, TwilightIndigo, PrimaryGreenDark)),
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .padding(24.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.SmartToy,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            "Assalamu Alaikum!",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Text(
                                            "I am Noor, your Islamic AI",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = Color.White.copy(alpha = 0.8f)
                                            )
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                Text(
                                    "Ask me any question about the Qur'an, Hadith, Arabic vocabulary, or daily Islamic practices. I am here to help you learn and grow.",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color.White.copy(alpha = 0.9f),
                                        lineHeight = 20.sp
                                    )
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(28.dp))
                        
                        Text(
                            strings.suggestedQuestionsTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = DarkText,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        SuggestionGrid(suggestions = strings.suggestedQuestions) { suggestion ->
                            if (isSignedIn) {
                                viewModel.sendMessage(suggestion)
                            } else {
                                navController.navigate("auth")
                            }
                        }

                        if (!isSignedIn) {
                            Spacer(modifier = Modifier.height(22.dp))
                            Text(
                                text = tr("Instant Offline Heart & Faith Answers"),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = TwilightDeep,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OFFLINE_HEART_FAQS.forEach { faq ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.showOfflineFaq(faq, appLanguage) },
                                        shape = RoundedCornerShape(16.dp),
                                        color = TwilightSoft,
                                        border = BorderStroke(1.dp, TwilightIndigo.copy(alpha = 0.2f))
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = faq.categoryEn,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TwilightIndigo,
                                                letterSpacing = 0.7.sp
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = WorshipContentTranslations.faqQuestion(faq, appLanguage),
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = DarkText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                items(messages) { message ->
                    ChatBubble(
                        message = message,
                        onCopy = {
                            clipboardManager.setText(AnnotatedString(message.text))
                            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                        },
                        onShare = {
                            val sendIntent: Intent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, message.text)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, null)
                            context.startActivity(shareIntent)
                        },
                        isSpeaking = speechController.activeKey == message.id,
                        onSpeakToggle = {
                            speakToggle(message.id, message.text)
                        }
                    )
                }

                if (isLoading) {
                    item {
                        Row(
                            modifier = Modifier.padding(start = 40.dp, top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = 4.dp,
                                    bottomEnd = 16.dp
                                ),
                                color = CardWhite,
                                border = BorderStroke(1.dp, BorderLight),
                                shadowElevation = 1.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TypingIndicator()
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Thinking...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GrayText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val notice = speechController.speechNotice
            if (notice != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = GoldLight,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.labelSmall,
                            color = DarkText,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { speechController.openInstallVoiceData() },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text("Install Voice", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                        }
                        IconButton(
                            onClick = { speechController.clearNotice() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp), tint = GrayText)
                        }
                    }
                }
            }

            // Floating Input bar or Sign-in Banner for Guest Mode
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BeigeBackground)
                    .gridBackground()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (!isSignedIn) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Quick offline chips stay accessible even while reading chat replies!
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OFFLINE_HEART_FAQS.forEach { faq ->
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = TwilightSoft,
                                    border = BorderStroke(1.dp, TwilightIndigo.copy(alpha = 0.25f)),
                                    modifier = Modifier.clickable { viewModel.showOfflineFaq(faq, appLanguage) }
                                ) {
                                    Text(
                                        text = faq.categoryEn.lowercase().replaceFirstChar { it.uppercase() },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TwilightDeep
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CardWhite,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, TwilightIndigo.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr("Offline answers work instantly"),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = TwilightDeep
                                    )
                                    Text(
                                        text = tr("Sign in to ask open-ended live questions."),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GrayText
                                    )
                                }
                                Button(
                                    onClick = { navController.navigate("auth") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TwilightIndigo),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(strings.signInAction, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = CardWhite,
                        shadowElevation = 3.dp,
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = textState,
                                onValueChange = { textState = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 10.dp),
                                placeholder = {
                                    Text(
                                        if (isListening) "${strings.speakQuestionHint} (${appLanguage.nativeName})..." else strings.typeQuestionHint,
                                        color = if (isListening) PrimaryGreen else LightGrayText,
                                        fontSize = 14.sp,
                                        maxLines = 1
                                    )
                                },
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                                maxLines = 4,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    disabledBorderColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                )
                            )

                            IconButton(
                                onClick = {
                                    if (isListening) {
                                        viewModel.stopVoiceInput()
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            viewModel.startVoiceInput(appLanguage)
                                        } else {
                                            val activity = context.findActivity()
                                            if (activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                                                    activity,
                                                    Manifest.permission.RECORD_AUDIO
                                                )
                                            ) {
                                                showMicRationaleDialog = true
                                            } else {
                                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        color = if (isListening) OrangeAccent.copy(alpha = 0.16f) else LightGreenSoft,
                                        shape = CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                    contentDescription = strings.speakQuestionHint,
                                    tint = if (isListening) OrangeAccent else PrimaryGreen,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            val canSend = textState.text.isNotBlank() && !isLoading
                            IconButton(
                                onClick = {
                                    if (canSend) {
                                        viewModel.sendMessage(textState.text)
                                        textState = TextFieldValue("")
                                    }
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        brush = Brush.linearGradient(
                                            if (canSend) listOf(PrimaryGreen, PrimaryGreenDark)
                                            else listOf(PrimaryGreen.copy(alpha = 0.3f), PrimaryGreenDark.copy(alpha = 0.3f))
                                        ),
                                        shape = CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        LanguageSelectionDialog(onDismiss = { showLanguageDialog = false })
    }

    if (showMicRationaleDialog) {
        PermissionRationaleDialog(
            title = "Microphone Access for Voice Questions",
            message = "NoorLearn uses your microphone to transcribe your question in ${appLanguage.nativeName} or English.",
            confirmLabel = "Allow Microphone",
            onConfirm = {
                showMicRationaleDialog = false
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            },
            onDismiss = { showMicRationaleDialog = false }
        )
    }

    if (showMicSettingsDialog) {
        PermissionDeniedSettingsDialog(
            title = "Enable Microphone in Settings",
            message = "Microphone permission is currently disabled. Open app settings to allow voice input.",
            onOpenSettings = {
                showMicSettingsDialog = false
                openAppSettings(context)
            },
            onDismiss = { showMicSettingsDialog = false }
        )
    }
}

@Composable
fun OnlinePulseIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .offset(x = 2.dp, y = 2.dp)
            .size(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(scaleX = scale, scaleY = scale)
                .background(Color(0xFF0F9D58).copy(alpha = alpha), shape = CircleShape)
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(Color(0xFF0F9D58), shape = CircleShape)
        )
    }
}

@Composable
fun TypingIndicator(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val translationY = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(index * 150L)
                while (true) {
                    translationY.animateTo(
                        targetValue = -8f,
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                    )
                    translationY.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                    )
                    kotlinx.coroutines.delay(300L)
                }
            }
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .graphicsLayer(translationY = translationY.value)
                    .background(PrimaryGreen, shape = CircleShape)
            )
        }
    }
}

@Composable
fun SuggestionGrid(
    suggestions: List<String> = emptyList(),
    onSuggestionClick: (String) -> Unit
) {
    val q1 = suggestions.getOrNull(0) ?: "Tell me about Surah Al-Fatiha"
    val q2 = suggestions.getOrNull(1) ?: "What are the 5 pillars of Islam?"
    val q3 = suggestions.getOrNull(2) ?: "How to perform Wudu properly?"
    val q4 = suggestions.getOrNull(3) ?: "Share a hadith about patience"
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SuggestionCard(
                    category = "QUR'AN TAFSIR",
                    text = q1,
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    iconBg = GoldLight,
                    iconTint = GoldAccent,
                    onClick = { onSuggestionClick(q1) }
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                SuggestionCard(
                    category = "FIVE PILLARS",
                    text = q2,
                    icon = Icons.Rounded.Star,
                    iconBg = LightGreenSoft,
                    iconTint = PrimaryGreen,
                    onClick = { onSuggestionClick(q2) }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SuggestionCard(
                    category = "PURITY & WUDU",
                    text = q3,
                    icon = Icons.Rounded.Opacity,
                    iconBg = Color(0xFFE8F4FD),
                    iconTint = InfoBlue,
                    onClick = { onSuggestionClick(q3) }
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                SuggestionCard(
                    category = "HADITH & SUNNAH",
                    text = q4,
                    icon = Icons.Rounded.Favorite,
                    iconBg = OrangeLight,
                    iconTint = OrangeAccent,
                    onClick = { onSuggestionClick(q4) }
                )
            }
        }
    }
}

@Composable
fun SuggestionCard(
    category: String,
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .shadow(1.dp, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(iconBg, shape = RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = iconTint
                    )
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DarkText,
                    fontWeight = FontWeight.SemiBold
                ),
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun ChatBubble(
    message: ChatMessage,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    isSpeaking: Boolean,
    onSpeakToggle: () -> Unit
) {
    val isUser = message.isUser
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        Brush.linearGradient(listOf(PrimaryGreen, PrimaryGreenDark)),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SmartToy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Surface(
                color = if (isUser) PrimaryGreen else CardWhite,
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isUser) 16.dp else 4.dp,
                    bottomEnd = if (isUser) 4.dp else 16.dp
                ),
                border = if (!isUser) BorderStroke(1.dp, BorderLight) else null,
                shadowElevation = if (isUser) 1.dp else 1.dp,
                modifier = Modifier.widthIn(max = 280.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    if (isUser) {
                        Text(
                            text = message.text,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 21.sp
                        )
                    } else {
                        Text(
                            text = formatChatMessage(message.text),
                            color = DarkText,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 22.sp
                        )
                    }
                }
            }
            
            if (!isUser) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 6.dp)
                ) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy",
                            tint = LightGrayText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    IconButton(
                        onClick = onSpeakToggle,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Read Aloud",
                            tint = if (isSpeaking) OrangeAccent else LightGrayText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share",
                            tint = LightGrayText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        Brush.linearGradient(listOf(OrangeAccent, GoldAccent)),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Color.White
                )
            }
        }
    }
}

fun isArabicChar(c: Char): Boolean {
    return c in '\u0600'..'\u06FF' || 
           c in '\u0750'..'\u077F' || 
           c in '\u08A0'..'\u08FF' || 
           c in '\uFB50'..'\uFDFF' || 
           c in '\uFE70'..'\uFEFF'
}

fun formatChatMessage(text: String): AnnotatedString {
    val builder = AnnotatedString.Builder()
    var i = 0
    val length = text.length
    
    while (i < length) {
        if (i < length - 2 && text[i] == '*' && text[i + 1] == '*') {
            val endIdx = text.indexOf("**", i + 2)
            if (endIdx != -1) {
                builder.pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = PrimaryGreenDark))
                val boldText = text.substring(i + 2, endIdx)
                appendWithArabicHighlighting(builder, boldText)
                builder.pop()
                i = endIdx + 2
                continue
            }
        }
        if (text[i] == '*') {
            val endIdx = text.indexOf('*', i + 1)
            if (endIdx != -1) {
                builder.pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = PrimaryGreen))
                val italicText = text.substring(i + 1, endIdx)
                appendWithArabicHighlighting(builder, italicText)
                builder.pop()
                i = endIdx + 1
                continue
            }
        }
        
        if (isArabicChar(text[i])) {
            var endIdx = i
            while (endIdx < length && (isArabicChar(text[endIdx]) || text[endIdx] == ' ' || text[endIdx] == 'ؐ' || text[endIdx] == 'ؑ' || text[endIdx] == 'ؒ' || text[endIdx] == 'ؓ')) {
                endIdx++
            }
            while (endIdx > i && text[endIdx - 1] == ' ') {
                endIdx--
            }
            val arabicText = text.substring(i, endIdx)
            builder.pushStyle(SpanStyle(
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreenDark
            ))
            builder.append(arabicText)
            builder.pop()
            i = endIdx
        } else {
            builder.append(text[i])
            i++
        }
    }
    return builder.toAnnotatedString()
}

private fun appendWithArabicHighlighting(builder: AnnotatedString.Builder, text: String) {
    var i = 0
    val length = text.length
    while (i < length) {
        if (isArabicChar(text[i])) {
            var endIdx = i
            while (endIdx < length && (isArabicChar(text[endIdx]) || text[endIdx] == ' ' || text[endIdx] == 'ؐ' || text[endIdx] == 'ؑ' || text[endIdx] == 'ؒ' || text[endIdx] == 'ؓ')) {
                endIdx++
            }
            while (endIdx > i && text[endIdx - 1] == ' ') {
                endIdx--
            }
            val arabicText = text.substring(i, endIdx)
            builder.pushStyle(SpanStyle(
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreenDark
            ))
            builder.append(arabicText)
            builder.pop()
            i = endIdx
        } else {
            builder.append(text[i])
            i++
        }
    }
}
