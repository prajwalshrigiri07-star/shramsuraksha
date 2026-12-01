package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.EligibilityEvaluation
import com.example.data.model.GovernmentScheme
import com.example.data.model.SchemeCategory
import com.example.localization.StringsLocalized
import com.example.ui.components.DisclaimerNoticeCard
import com.example.ui.components.EligibilityStatusPill
import com.example.ui.components.ListenAloudChip
import com.example.ui.theme.CivicBlue
import com.example.ui.theme.CivicBlueSoft
import com.example.ui.theme.TrustGreen
import com.example.ui.theme.TrustGreenSoft

@Composable
fun SchemesScreen(
    schemes: List<GovernmentScheme>,
    evaluations: List<EligibilityEvaluation>,
    language: AppLanguage,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onVoiceSearchClick: () -> Unit,
    onSchemeClick: (String) -> Unit
) {
    val strings = StringsLocalized.get(language)
    var selectedCategory by remember { mutableStateOf<SchemeCategory?>(null) }

    val evalMap = remember(evaluations) {
        evaluations.associateBy { it.scheme.id }
    }

    val filtered = remember(schemes, selectedCategory, searchQuery) {
        schemes.filter { scheme ->
            val matchesCat = selectedCategory == null || SchemeCategory.safeParse(scheme.category) == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isBlank() ||
                scheme.shortName.lowercase().contains(q) ||
                scheme.fullName.lowercase().contains(q) ||
                scheme.purpose.lowercase().contains(q) ||
                scheme.benefitsSummary.lowercase().contains(q)
            matchesCat && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = strings.discoverSchemes,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search PM-SYM, PMSBY, pension, health...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    Row {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                        IconButton(onClick = onVoiceSearchClick) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice search", tint = CivicBlue)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("schemes_search_input")
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text(strings.categoryAll) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CivicBlue,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
                SchemeCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(StringsLocalized.categoryLabel(cat, language)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CivicBlue,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("scheme_cat_${cat.name}")
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (filtered.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = CivicBlue, modifier = Modifier.size(36.dp))
                            Text("No schemes matched your filter", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Try clearing the search query or selecting 'All' categories.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id.ifBlank { it.shortName } }) { scheme ->
                    val eval = evalMap[scheme.id]
                    val cat = SchemeCategory.safeParse(scheme.category)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, CivicBlue.copy(alpha = 0.14f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSchemeClick(scheme.id) }
                            .testTag("scheme_card_${scheme.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = CivicBlueSoft,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = StringsLocalized.categoryLabel(cat, language),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CivicBlue,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                if (eval != null) {
                                    EligibilityStatusPill(status = eval.status, language = language)
                                }
                            }

                            Column {
                                Text(
                                    text = scheme.shortName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CivicBlue
                                )
                                Text(
                                    text = scheme.fullName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                text = scheme.benefitsSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Surface(
                                color = TrustGreenSoft,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Contribution / Premium: ${scheme.premiumOrContribution}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TrustGreen,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Age: ${scheme.minAge}–${scheme.maxAge} yrs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${strings.updatedLabel}: ${scheme.lastUpdatedDate}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SchemeDetailScreen(
    scheme: GovernmentScheme,
    evaluation: EligibilityEvaluation?,
    language: AppLanguage,
    isSpeaking: Boolean,
    onListenAloud: (String) -> Unit,
    onBack: () -> Unit,
    onStartGuidedEnrolment: (GovernmentScheme) -> Unit,
    onSubmitAssistanceRequest: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    val strings = StringsLocalized.get(language)
    var showAssistDialog by remember { mutableStateOf(false) }
    var issueText by remember { mutableStateOf("") }

    val speechSummary = buildString {
        append("${scheme.shortName}, ${scheme.fullName}. ")
        append("Purpose: ${scheme.purpose}. ")
        append("Benefits: ${scheme.benefitsSummary}. ")
        append("Contribution: ${scheme.premiumOrContribution}. ")
        if (evaluation != null) {
            append("Your current status: ${StringsLocalized.eligibilityLabel(evaluation.status, language)}. ")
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
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("scheme_detail_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = scheme.shortName,
                        style = MaterialTheme.typography.titleLarge,
                        color = CivicBlue
                    )
                }
                ListenAloudChip(
                    isSpeaking = isSpeaking,
                    labelListen = strings.listenAloud,
                    labelStop = strings.stopListening,
                    onClick = { onListenAloud(speechSummary) }
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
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
                        Text(scheme.fullName, style = MaterialTheme.typography.headlineSmall)
                        if (evaluation != null) {
                            EligibilityStatusPill(status = evaluation.status, language = language)
                            evaluation.reasons.forEach { reason ->
                                Text("• $reason", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        HorizontalDivider()
                        Text("Purpose", style = MaterialTheme.typography.titleSmall, color = CivicBlue)
                        Text(scheme.purpose, style = MaterialTheme.typography.bodyMedium)

                        Text("Key Benefits", style = MaterialTheme.typography.titleSmall, color = TrustGreen)
                        Text(scheme.benefitsSummary, style = MaterialTheme.typography.bodyMedium)

                        Surface(color = TrustGreenSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Premium / Contribution", style = MaterialTheme.typography.labelMedium, color = TrustGreen)
                                Text(scheme.premiumOrContribution, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Eligibility Rules", style = MaterialTheme.typography.titleMedium, color = CivicBlue)
                        Text("• Age range: ${scheme.minAge} to ${scheme.maxAge} years", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = if (scheme.maxMonthlyIncomeInr >= 0) "• Monthly income: Up to ₹${scheme.maxMonthlyIncomeInr}" else "• Income cap: None",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (scheme.requiresUnorganisedWorker) {
                            Text("• Reserved for unorganised-sector workers", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (scheme.disqualifyIfIncomeTaxPayer) {
                            Text("• Income-tax payers are excluded", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (scheme.disqualifyIfExistingStatutoryCover) {
                            Text("• Not open to existing EPFO / ESIC / NPS members", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (scheme.verificationNote.isNotBlank()) {
                            Text("• Verification note: ${scheme.verificationNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Required Documents", style = MaterialTheme.typography.titleMedium, color = CivicBlue)
                        scheme.requiredDocuments.forEach { doc ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = TrustGreen, modifier = Modifier.size(18.dp))
                                Text(doc, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text("How to Apply (Step-by-Step)", style = MaterialTheme.typography.titleMedium, color = CivicBlue)
                        scheme.applicationSteps.forEachIndexed { idx, step ->
                            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onStartGuidedEnrolment(scheme) },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("start_guided_enrolment_button")
                    ) {
                        Text(strings.startGuidedEnrolment, color = Color.White, style = MaterialTheme.typography.titleMedium)
                    }

                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(scheme.officialPortalUrl)))
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("open_official_portal_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${strings.openOfficialPortal} (${scheme.officialPortalUrl})")
                    }

                    OutlinedButton(
                        onClick = { showAssistDialog = true },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("request_csc_help_button")
                    ) {
                        Icon(Icons.Default.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.requestCscHelp)
                    }
                }
            }

            item {
                DisclaimerNoticeCard(
                    text = "${strings.sourceLabel}: ${scheme.sourceName}\n${strings.updatedLabel}: ${scheme.lastUpdatedDate}\n\n${strings.disclaimerShort}"
                )
            }
        }
    }

    if (showAssistDialog) {
        AlertDialog(
            onDismissRequest = { showAssistDialog = false },
            title = { Text("Request Enrolment Assistance") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Describe what help you need for ${scheme.shortName} (e.g., CSC guidance, bank passbook linking, e-KYC).",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = issueText,
                        onValueChange = { issueText = it },
                        label = { Text("Your question or issue") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (issueText.trim().length >= 5) {
                            onSubmitAssistanceRequest(scheme.id, scheme.shortName, issueText.trim())
                            issueText = ""
                            showAssistDialog = false
                        }
                    }
                ) {
                    Text("Submit Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAssistDialog = false }) { Text("Cancel") }
            }
        )
    }
}
