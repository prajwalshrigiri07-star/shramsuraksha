package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.ApplicationStatus
import com.example.data.model.AssistanceRequest
import com.example.data.model.AssistanceStatus
import com.example.data.model.DocumentChecklistItem
import com.example.data.model.GovernmentScheme
import com.example.data.model.SchemeApplication
import com.example.data.model.SubmissionChannel
import com.example.localization.StringsLocalized
import com.example.ui.components.ApplicationStatusPill
import com.example.ui.components.DisclaimerNoticeCard
import com.example.ui.components.DropdownSelectorField
import com.example.ui.theme.CivicBlue
import com.example.ui.theme.CivicBlueSoft
import com.example.ui.theme.EligibleGreen
import com.example.ui.theme.EligibleGreenBg
import com.example.ui.theme.PossiblyAmber
import com.example.ui.theme.PossiblyAmberBg
import com.example.ui.theme.TrustGreen
import com.example.ui.theme.TrustGreenSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ApplicationsScreen(
    applications: List<SchemeApplication>,
    documents: List<DocumentChecklistItem>,
    assistanceRequests: List<AssistanceRequest>,
    schemes: List<GovernmentScheme>,
    language: AppLanguage,
    initialSubTab: Int,
    onSaveApplication: (String?, String, String, ApplicationStatus, SubmissionChannel, String, String, String) -> Unit,
    onDeleteApplication: (String) -> Unit,
    onToggleDocument: (DocumentChecklistItem, Boolean, String) -> Unit,
    onOpenEnrolmentForScheme: (GovernmentScheme) -> Unit
) {
    val strings = StringsLocalized.get(language)
    var selectedTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }
    var editingApp by remember { mutableStateOf<SchemeApplication?>(null) }
    var showAddAppSheet by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = {
                        editingApp = null
                        showAddAppSheet = true
                    },
                    containerColor = CivicBlue,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_application_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Track New Application")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            Surface(color = Color.White, shadowElevation = 1.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${strings.myApplications} & ${strings.documentChecklist}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf("Applications", "Documents", "Help Requests").forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(idx, 3),
                                modifier = Modifier.testTag("apps_subtab_$idx")
                            ) {
                                Text(label, maxLines = 1)
                            }
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            DisclaimerNoticeCard(text = strings.manualTrackingNotice)
                        }

                        if (applications.isEmpty()) {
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
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.Assignment,
                                            contentDescription = null,
                                            tint = CivicBlue,
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Text("No Tracked Applications Yet", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "Start guided enrolment from any eligible scheme or tap + to record your application status and reference number.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Button(
                                            onClick = {
                                                schemes.firstOrNull()?.let { onOpenEnrolmentForScheme(it) }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = TrustGreen)
                                        ) {
                                            Text("Start First Enrolment", color = Color.White)
                                        }
                                    }
                                }
                            }
                        } else {
                            items(applications, key = { it.id }) { app ->
                                val status = ApplicationStatus.safeParse(app.status)
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, CivicBlue.copy(alpha = 0.14f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("application_card_${app.id}")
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
                                            Text(app.schemeShortName, style = MaterialTheme.typography.titleLarge, color = CivicBlue)
                                            ApplicationStatusPill(status = status, language = language)
                                        }

                                        if (app.referenceNumber.isNotBlank()) {
                                            Text(
                                                text = "Ref No: ${app.referenceNumber}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = TrustGreen
                                            )
                                        }
                                        Text(
                                            text = "Channel: ${app.submissionChannel.replace('_', ' ')} • Date: ${app.appliedDateLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (app.notes.isNotBlank()) {
                                            Text(app.notes, style = MaterialTheme.typography.bodySmall)
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            IconButton(
                                                onClick = { onDeleteApplication(app.id) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Application")
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    editingApp = app
                                                    showAddAppSheet = true
                                                },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Update Status")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }

                1 -> {
                    val readyCount = documents.count { it.ready }
                    val progress = if (documents.isEmpty()) 0f else readyCount.toFloat() / documents.size.toFloat()

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CivicBlueSoft),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Document Readiness: $readyCount of ${documents.size} Ready",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CivicBlue
                                    )
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = TrustGreen,
                                        trackColor = Color.White,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                    )
                                    Text(
                                        text = "Privacy Reminder: Mark documents ready here. Never type Aadhaar numbers or bank account digits.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        items(documents, key = { it.docKey }) { docItem ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("doc_item_${docItem.docKey}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = docItem.ready,
                                        onCheckedChange = { checked ->
                                            onToggleDocument(docItem, checked, docItem.notes)
                                        },
                                        modifier = Modifier.testTag("doc_checkbox_${docItem.docKey}")
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(docItem.label, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = docItem.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (assistanceRequests.isEmpty()) {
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
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("No Assistance Requests", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "Need help enrolling at a CSC or bank? Open any scheme detail page and tap 'Request Assistance'.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(assistanceRequests, key = { it.id }) { req ->
                                val st = AssistanceStatus.safeParse(req.status)
                                val (bg, fg) = when (st) {
                                    AssistanceStatus.RESOLVED -> EligibleGreenBg to EligibleGreen
                                    AssistanceStatus.IN_PROGRESS -> CivicBlueSoft to CivicBlue
                                    AssistanceStatus.PENDING -> PossiblyAmberBg to PossiblyAmber
                                }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(req.schemeShortName, style = MaterialTheme.typography.titleMedium, color = CivicBlue)
                                            Surface(color = bg, shape = RoundedCornerShape(50)) {
                                                Text(
                                                    text = st.name.replace('_', ' '),
                                                    color = fg,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Text(req.issueSummary, style = MaterialTheme.typography.bodyMedium)
                                        if (req.adminNote.isNotBlank()) {
                                            Surface(color = TrustGreenSoft, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                                Text(
                                                    text = "Officer Note: ${req.adminNote}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TrustGreen,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddAppSheet) {
        val defaultScheme = schemes.firstOrNull()
        val initialScheme = schemes.find { it.id == editingApp?.schemeId } ?: defaultScheme
        if (initialScheme != null) {
            GuidedEnrolmentSheet(
                scheme = initialScheme,
                allSchemes = schemes,
                existingApp = editingApp,
                allowSchemeSwitch = editingApp == null,
                language = language,
                onDismiss = { showAddAppSheet = false },
                onSave = { schemeId, shortName, status, channel, refNo, notes, dateLabel ->
                    onSaveApplication(editingApp?.id, schemeId, shortName, status, channel, refNo, notes, dateLabel)
                    showAddAppSheet = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuidedEnrolmentSheet(
    scheme: GovernmentScheme,
    allSchemes: List<GovernmentScheme>,
    existingApp: SchemeApplication?,
    allowSchemeSwitch: Boolean,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (String, String, ApplicationStatus, SubmissionChannel, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val strings = StringsLocalized.get(language)
    var selectedScheme by remember(scheme) { mutableStateOf(scheme) }
    var status by remember(existingApp) {
        mutableStateOf(
            existingApp?.let { ApplicationStatus.safeParse(it.status) } ?: ApplicationStatus.APPLICATION_INITIATED
        )
    }
    var channel by remember(existingApp) {
        mutableStateOf(
            existingApp?.let { SubmissionChannel.safeParse(it.submissionChannel) } ?: SubmissionChannel.OFFICIAL_PORTAL
        )
    }
    var referenceNumber by remember(existingApp) { mutableStateOf(existingApp?.referenceNumber ?: "") }
    var notes by remember(existingApp) { mutableStateOf(existingApp?.notes ?: "") }
    val todayLabel = remember { SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date()) }
    var dateLabel by remember(existingApp) { mutableStateOf(existingApp?.appliedDateLabel?.ifBlank { todayLabel } ?: todayLabel) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existingApp == null) "Guided Enrolment Assistant" else "Update Application Progress",
                style = MaterialTheme.typography.headlineSmall,
                color = CivicBlue
            )

            if (allowSchemeSwitch && allSchemes.size > 1) {
                DropdownSelectorField(
                    label = "Government Scheme",
                    selectedValue = selectedScheme.shortName,
                    options = allSchemes.map { it.shortName },
                    onSelected = { name ->
                        allSchemes.find { it.shortName == name }?.let { selectedScheme = it }
                    }
                )
            } else {
                Text("${selectedScheme.shortName} — ${selectedScheme.fullName}", style = MaterialTheme.typography.titleMedium)
            }

            // Guided Steps & Portal Redirect
            Surface(color = CivicBlueSoft, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Step-by-Step Guide", style = MaterialTheme.typography.titleSmall, color = CivicBlue)
                    selectedScheme.applicationSteps.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(selectedScheme.officialPortalUrl)))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.openOfficialPortal)
                    }
                }
            }

            DropdownSelectorField(
                label = "Application Status",
                selectedValue = StringsLocalized.applicationStatusLabel(status, language),
                options = ApplicationStatus.entries.map { StringsLocalized.applicationStatusLabel(it, language) },
                onSelected = { chosen ->
                    status = ApplicationStatus.entries.firstOrNull {
                        StringsLocalized.applicationStatusLabel(it, language) == chosen
                    } ?: ApplicationStatus.APPLICATION_INITIATED
                },
                testTag = "enrolment_status_dropdown"
            )

            DropdownSelectorField(
                label = "Submission Channel",
                selectedValue = channel.name.replace('_', ' '),
                options = SubmissionChannel.entries.map { it.name.replace('_', ' ') },
                onSelected = { chosen ->
                    channel = SubmissionChannel.entries.firstOrNull { it.name.replace('_', ' ') == chosen }
                        ?: SubmissionChannel.OFFICIAL_PORTAL
                }
            )

            OutlinedTextField(
                value = referenceNumber,
                onValueChange = { referenceNumber = it },
                label = { Text("Acknowledgement / Reference Number (Optional)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("enrolment_ref_input")
            )

            OutlinedTextField(
                value = dateLabel,
                onValueChange = { dateLabel = it },
                label = { Text("Date") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (e.g., CSC location, bank branch)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            DisclaimerNoticeCard(text = strings.manualTrackingNotice)

            Button(
                onClick = {
                    onSave(
                        selectedScheme.id,
                        selectedScheme.shortName,
                        status,
                        channel,
                        referenceNumber,
                        notes,
                        dateLabel
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("save_enrolment_button")
            ) {
                Text(strings.saveApplication, color = Color.White, style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
