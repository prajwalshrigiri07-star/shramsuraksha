package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.catalog.DefaultSchemesCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.EligibilityEvaluation
import com.example.data.model.EligibilityInput
import com.example.data.model.EligibilityStatus
import com.example.data.model.GovernmentScheme
import com.example.localization.StringsLocalized
import com.example.ui.components.DisclaimerNoticeCard
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.EligibilityStatusPill
import com.example.ui.components.ListenAloudChip
import com.example.ui.theme.CivicBlue
import com.example.ui.theme.EligibleGreen
import com.example.ui.theme.EligibleGreenBg
import com.example.ui.theme.NotEligibleRed
import com.example.ui.theme.NotEligibleRedBg
import com.example.ui.theme.PossiblyAmber
import com.example.ui.theme.PossiblyAmberBg
import com.example.ui.theme.TrustGreen

@Composable
fun EligibilityScreen(
    currentInput: EligibilityInput,
    evaluations: List<EligibilityEvaluation>,
    language: AppLanguage,
    isSpeaking: Boolean,
    onListenResults: (String) -> Unit,
    onEvaluateInput: (EligibilityInput) -> Unit,
    onResetToProfile: () -> Unit,
    onOpenSchemeDetail: (String) -> Unit,
    onStartEnrolment: (GovernmentScheme) -> Unit
) {
    val strings = StringsLocalized.get(language)
    var ageText by remember(currentInput) { mutableStateOf(currentInput.age.toString()) }
    var incomeText by remember(currentInput) { mutableStateOf(currentInput.monthlyIncomeInr.toString()) }
    var occupation by remember(currentInput) { mutableStateOf(currentInput.occupation) }
    var employmentType by remember(currentInput) { mutableStateOf(currentInput.employmentType) }
    var paysIncomeTax by remember(currentInput) { mutableStateOf(currentInput.paysIncomeTax) }
    var hasStatutoryCover by remember(currentInput) { mutableStateOf(currentInput.hasExistingStatutoryCover) }
    var hasAadhaar by remember(currentInput) { mutableStateOf(currentInput.hasAadhaar) }
    var hasBankAccount by remember(currentInput) { mutableStateOf(currentInput.hasBankAccount) }
    var hasEShram by remember(currentInput) { mutableStateOf(currentInput.hasEShram) }
    var showForm by remember { mutableStateOf(true) }

    val eligible = evaluations.filter { it.status == EligibilityStatus.ELIGIBLE }
    val possibly = evaluations.filter { it.status == EligibilityStatus.POSSIBLY_ELIGIBLE }
    val notEligible = evaluations.filter { it.status == EligibilityStatus.NOT_ELIGIBLE }

    val ttsSummary = buildString {
        append("Eligibility check complete. ")
        append("You are eligible for ${eligible.size} schemes: ${eligible.joinToString { it.scheme.shortName }}. ")
        if (possibly.isNotEmpty()) {
            append("${possibly.size} schemes need verification: ${possibly.joinToString { it.scheme.shortName }}. ")
        }
        append("${notEligible.size} schemes are not eligible.")
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.checkMyEligibility, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Rule-based screening against official criteria",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ListenAloudChip(
                    isSpeaking = isSpeaking,
                    labelListen = strings.listenAloud,
                    labelStop = strings.stopListening,
                    onClick = { onListenResults(ttsSummary) }
                )
            }
        }

        // Summary Counts Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResultCountCard(
                    count = eligible.size,
                    label = strings.eligibleLabel,
                    bg = EligibleGreenBg,
                    fg = EligibleGreen,
                    modifier = Modifier.weight(1f)
                )
                ResultCountCard(
                    count = possibly.size,
                    label = "Verify",
                    bg = PossiblyAmberBg,
                    fg = PossiblyAmber,
                    modifier = Modifier.weight(1f)
                )
                ResultCountCard(
                    count = notEligible.size,
                    label = strings.notEligibleLabel,
                    bg = NotEligibleRedBg,
                    fg = NotEligibleRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Questionnaire Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CivicBlue.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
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
                        Text("Your Eligibility Answers", style = MaterialTheme.typography.titleMedium, color = CivicBlue)
                        TextButton(onClick = { showForm = !showForm }) {
                            Text(if (showForm) "Hide Form" else "Edit Answers")
                        }
                    }

                    if (showForm) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(3) },
                                label = { Text("Age") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("eligibility_age_input")
                            )
                            OutlinedTextField(
                                value = incomeText,
                                onValueChange = { incomeText = it.filter { c -> c.isDigit() }.take(7) },
                                label = { Text("Monthly Income (₹)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1.5f)
                                    .testTag("eligibility_income_input")
                            )
                        }

                        DropdownSelectorField(
                            label = "Occupation",
                            selectedValue = occupation,
                            options = DefaultSchemesCatalog.workerOccupations,
                            onSelected = { occupation = it },
                            testTag = "eligibility_occupation_dropdown"
                        )

                        DropdownSelectorField(
                            label = "Employment Category",
                            selectedValue = employmentType,
                            options = DefaultSchemesCatalog.employmentTypes,
                            onSelected = { employmentType = it },
                            testTag = "eligibility_employment_dropdown"
                        )

                        ToggleRow("Pays Income Tax", paysIncomeTax) { paysIncomeTax = it }
                        ToggleRow("Covered under EPFO / ESIC / NPS", hasStatutoryCover) { hasStatutoryCover = it }
                        ToggleRow("Has Aadhaar Card", hasAadhaar) { hasAadhaar = it }
                        ToggleRow("Has Savings / Jan Dhan Bank Account", hasBankAccount) { hasBankAccount = it }
                        ToggleRow("Has e-Shram Registration", hasEShram) { hasEShram = it }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onResetToProfile,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sync Profile")
                            }
                            Button(
                                onClick = {
                                    val age = (ageText.toIntOrNull() ?: currentInput.age).coerceIn(14, 100)
                                    val income = (incomeText.toIntOrNull() ?: currentInput.monthlyIncomeInr).coerceAtLeast(0)
                                    onEvaluateInput(
                                        EligibilityInput(
                                            age = age,
                                            occupation = occupation,
                                            employmentType = employmentType,
                                            monthlyIncomeInr = income,
                                            paysIncomeTax = paysIncomeTax,
                                            hasExistingStatutoryCover = hasStatutoryCover,
                                            hasAadhaar = hasAadhaar,
                                            hasBankAccount = hasBankAccount,
                                            hasEShram = hasEShram
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CivicBlue),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .minimumInteractiveComponentSize()
                                    .testTag("run_eligibility_check_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.FactCheck, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Run Check", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Grouped Evaluation Cards
        items(evaluations, key = { it.scheme.id.ifBlank { it.scheme.shortName } }) { eval ->
            EvaluationResultCard(
                eval = eval,
                language = language,
                onViewDetails = { onOpenSchemeDetail(eval.scheme.id) },
                onStartEnrolment = { onStartEnrolment(eval.scheme) }
            )
        }

        item {
            DisclaimerNoticeCard(text = strings.disclaimerShort)
        }
    }
}

@Composable
private fun ResultCountCard(
    count: Int,
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.headlineSmall,
                color = fg,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EvaluationResultCard(
    eval: EligibilityEvaluation,
    language: AppLanguage,
    onViewDetails: () -> Unit,
    onStartEnrolment: () -> Unit
) {
    val borderColor = when (eval.status) {
        EligibilityStatus.ELIGIBLE -> EligibleGreen.copy(alpha = 0.35f)
        EligibilityStatus.POSSIBLY_ELIGIBLE -> PossiblyAmber.copy(alpha = 0.35f)
        EligibilityStatus.NOT_ELIGIBLE -> NotEligibleRed.copy(alpha = 0.25f)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("eligibility_card_${eval.scheme.id}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(eval.scheme.shortName, style = MaterialTheme.typography.titleLarge, color = CivicBlue)
                    Text(eval.scheme.fullName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                EligibilityStatusPill(status = eval.status, language = language)
            }

            eval.reasons.forEach { reason ->
                Text("• $reason", style = MaterialTheme.typography.bodySmall)
            }

            if (eval.missingPrerequisites.isNotEmpty()) {
                Text(
                    text = "Missing prerequisites: ${eval.missingPrerequisites.joinToString(", ")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = PossiblyAmber
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Text("Scheme Info")
                }
                if (eval.status != EligibilityStatus.NOT_ELIGIBLE) {
                    Button(
                        onClick = onStartEnrolment,
                        colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text("Enrol Guide", color = Color.White)
                    }
                }
            }

            Text(
                text = "Source: ${eval.scheme.sourceName} (Updated ${eval.scheme.lastUpdatedDate})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
