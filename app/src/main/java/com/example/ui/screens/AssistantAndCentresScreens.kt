package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.catalog.DefaultSchemesCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.AssistanceCentre
import com.example.data.model.ChatMessage
import com.example.localization.StringsLocalized
import com.example.ui.components.DisclaimerNoticeCard
import com.example.ui.components.DropdownSelectorField
import com.example.ui.theme.CivicBlue
import com.example.ui.theme.CivicBlueSoft
import com.example.ui.theme.NotEligibleRed
import com.example.ui.theme.NotEligibleRedBg
import com.example.ui.theme.TrustGreen
import com.example.ui.theme.TrustGreenSoft
import java.util.Locale

@Composable
fun AiAssistantScreen(
    messages: List<ChatMessage>,
    isStreaming: Boolean,
    errorText: String?,
    language: AppLanguage,
    onBack: () -> Unit,
    onSendQuestion: (String) -> Unit,
    onVoiceInputClick: ((String) -> Unit) -> Unit,
    onSpeakMessage: (String) -> Unit,
    onDismissError: () -> Unit
) {
    val strings = StringsLocalized.get(language)
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val starterPrompts = remember(language) {
        when (language) {
            AppLanguage.ENGLISH -> listOf(
                "Which schemes fit my profile?",
                "Explain PM-SYM ₹3,000 pension",
                "Documents needed for e-Shram",
                "Difference between PMSBY & PMJJBY"
            )
            AppLanguage.KANNADA -> listOf(
                "ನನ್ನ ಪ್ರೊಫೈಲ್‌ಗೆ ಯಾವ ಯೋಜನೆಗಳು ಸರಿ?",
                "PM-SYM ಪಿಂಚಣಿ ವಿವರಿಸಿ",
                "e-Shram ನೋಂದಣಿಗೆ ಬೇಕಾದ ದಾಖಲೆಗಳು"
            )
            AppLanguage.HINDI -> listOf(
                "मेरी प्रोफ़ाइल के लिए कौन सी योजनाएं सही हैं?",
                "PM-SYM ₹3,000 पेंशन समझाएं",
                "e-Shram के लिए जरूरी दस्तावेज़"
            )
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Image(
                    painter = painterResource(id = R.drawable.img_assistant_badge),
                    contentDescription = strings.aiAssistant,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.aiAssistant, style = MaterialTheme.typography.titleMedium, color = CivicBlue)
                    Text(
                        "Grounded in verified government scheme rules",
                        style = MaterialTheme.typography.labelSmall,
                        color = TrustGreen
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (messages.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Ask anything about Indian worker insurance & pension schemes",
                                style = MaterialTheme.typography.titleMedium,
                                color = CivicBlue
                            )
                            Text(
                                text = "Answers are strictly grounded in the verified PM-SYM, PMSBY, PMJJBY, APY, e-Shram & PM-JAY catalog. Final eligibility is always verified by government portals.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val align = if (msg.isFromUser) Alignment.End else Alignment.Start
                val bubbleBg = if (msg.isFromUser) CivicBlue else Color.White
                val bubbleFg = if (msg.isFromUser) Color.White else MaterialTheme.colorScheme.onSurface

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = align
                ) {
                    Surface(
                        color = bubbleBg,
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (msg.isFromUser) 18.dp else 4.dp,
                            bottomEnd = if (msg.isFromUser) 4.dp else 18.dp
                        ),
                        border = if (msg.isFromUser) null else BorderStroke(1.dp, CivicBlue.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth(0.88f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (msg.text.isBlank() && msg.isStreaming) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text("Checking verified scheme rules...", style = MaterialTheme.typography.bodySmall)
                                }
                            } else {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = bubbleFg
                                )
                            }

                            if (!msg.isFromUser && msg.text.isNotBlank() && !msg.isStreaming) {
                                Spacer(modifier = Modifier.height(6.dp))
                                AssistChip(
                                    onClick = { onSpeakMessage(msg.text) },
                                    label = { Text(strings.listenAloud) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = strings.listenAloud,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (errorText != null) {
            Surface(
                color = NotEligibleRedBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(errorText, color = NotEligibleRed, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismissError) {
                        Text("OK", color = NotEligibleRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Starter Prompt Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            starterPrompts.forEach { prompt ->
                AssistChip(
                    onClick = { onSendQuestion(prompt) },
                    label = { Text(prompt, maxLines = 1) }
                )
            }
        }

        // Input Composer
        Surface(color = Color.White, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = {
                        onVoiceInputClick { spoken ->
                            inputText = spoken
                        }
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = CivicBlue)
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask in ${language.nativeName}...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("assistant_input")
                )

                Button(
                    onClick = {
                        if (inputText.isNotBlank() && !isStreaming) {
                            val q = inputText.trim()
                            inputText = ""
                            onSendQuestion(q)
                        }
                    },
                    enabled = inputText.isNotBlank() && !isStreaming,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
                    modifier = Modifier
                        .height(52.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("assistant_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun NearbyCentresScreen(
    defaultState: String,
    defaultDistrict: String,
    userLocation: Pair<Double, Double>?,
    locationLabel: String?,
    distanceProvider: (AssistanceCentre) -> Double?,
    onDetectLocation: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedState by remember(defaultState) { mutableStateOf(defaultState.ifBlank { "Karnataka" }) }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val fine = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fine || coarse) {
            permissionDeniedNote = false
            onDetectLocation()
        } else {
            permissionDeniedNote = true
        }
    }

    val centres = remember(selectedState, userLocation) {
        val list = DefaultSchemesCatalog.assistanceCentres
        if (userLocation != null) {
            list.sortedBy { distanceProvider(it) ?: 9999.0 }
        } else {
            list.sortedByDescending {
                (if (it.state == selectedState) 2 else 0) + (if (it.district == defaultDistrict) 1 else 0)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Nearby CSC & Help Centres", style = MaterialTheme.typography.titleLarge, color = CivicBlue)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val hasFine = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                val hasCoarse = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasFine || hasCoarse) {
                                    onDetectLocation()
                                } else {
                                    locationLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CivicBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("detect_gps_centres_button")
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Find Nearest Centres Using GPS", color = Color.White)
                        }

                        if (!locationLabel.isNullOrBlank()) {
                            Text(locationLabel, style = MaterialTheme.typography.bodySmall, color = TrustGreen)
                        }
                        if (permissionDeniedNote) {
                            Text(
                                "Location permission declined. You can still filter centres by State below or search on Google Maps.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NotEligibleRed
                            )
                        }

                        DropdownSelectorField(
                            label = "Filter / Prioritise by State",
                            selectedValue = selectedState,
                            options = DefaultSchemesCatalog.indianStatesAndDistricts.keys.toList(),
                            onSelected = { selectedState = it }
                        )

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    val uri = Uri.parse("geo:0,0?q=Common+Service+Centre+near+$selectedState")
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Map, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Search All CSCs on Google Maps")
                        }
                    }
                }
            }

            items(centres, key = { it.id }) { centre ->
                val distKm = distanceProvider(centre)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CivicBlue.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = CivicBlueSoft, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = centre.type,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CivicBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            if (distKm != null) {
                                Surface(color = TrustGreenSoft, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "${String.format(Locale.ENGLISH, "%.1f", distKm)} km away",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TrustGreen,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Text(centre.name, style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = CivicBlue, modifier = Modifier.size(16.dp))
                            Text("${centre.address} (${centre.district}, ${centre.state})", style = MaterialTheme.typography.bodySmall)
                        }
                        Text("Services: ${centre.services}", style = MaterialTheme.typography.bodySmall, color = TrustGreen)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            Text(centre.timings, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    val encoded = Uri.encode("${centre.name}, ${centre.address}")
                                    val uri = Uri.parse("geo:${centre.latitude},${centre.longitude}?q=$encoded")
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Directions in Maps")
                        }
                    }
                }
            }

            item {
                DisclaimerNoticeCard(
                    text = "Verify CSC timings locally before visiting. Official government registration on e-Shram is free of charge."
                )
            }
        }
    }
}
