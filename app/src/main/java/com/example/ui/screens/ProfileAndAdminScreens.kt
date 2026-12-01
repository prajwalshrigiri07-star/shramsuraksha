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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.catalog.DefaultSchemesCatalog
import com.example.data.model.Announcement
import com.example.data.model.AppLanguage
import com.example.data.model.AssistanceRequest
import com.example.data.model.AssistanceStatus
import com.example.data.model.GovernmentScheme
import com.example.data.model.SchemeApplication
import com.example.data.model.SchemeCategory
import com.example.data.model.WorkerProfile
import com.example.firebase.signOut
import com.example.localization.StringsLocalized
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.theme.CivicBlue
import com.example.ui.theme.CivicBlueSoft
import com.example.ui.theme.EligibleGreen
import com.example.ui.theme.EligibleGreenBg
import com.example.ui.theme.NotEligibleRed
import com.example.ui.theme.PossiblyAmber
import com.example.ui.theme.PossiblyAmberBg
import com.example.ui.theme.TrustGreen
import com.example.ui.theme.TrustGreenSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    profile: WorkerProfile?,
    userEmail: String?,
    language: AppLanguage,
    isAdmin: Boolean,
    isBusy: Boolean,
    onLanguageSelected: (AppLanguage) -> Unit,
    onSaveProfile: (WorkerProfile) -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOutComplete: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val strings = StringsLocalized.get(language)

    var fullName by remember(profile) { mutableStateOf(profile?.fullName ?: "") }
    var ageText by remember(profile) { mutableStateOf((profile?.age ?: 28L).toString()) }
    var mobileText by remember(profile) { mutableStateOf(profile?.mobileNumber ?: "") }
    var selectedState by remember(profile) { mutableStateOf(profile?.state ?: "Karnataka") }
    var selectedDistrict by remember(profile) { mutableStateOf(profile?.district ?: "Bengaluru Urban") }
    var occupation by remember(profile) { mutableStateOf(profile?.occupation ?: DefaultSchemesCatalog.workerOccupations.first()) }
    var employmentType by remember(profile) { mutableStateOf(profile?.employmentType ?: DefaultSchemesCatalog.employmentTypes.first()) }
    var incomeText by remember(profile) { mutableStateOf((profile?.monthlyIncomeInr ?: 12000L).toString()) }
    var hasAadhaar by remember(profile) { mutableStateOf(profile?.hasAadhaar ?: true) }
    var hasBankAccount by remember(profile) { mutableStateOf(profile?.hasBankAccount ?: true) }
    var hasEShram by remember(profile) { mutableStateOf(profile?.hasEShram ?: false) }
    var paysIncomeTax by remember(profile) { mutableStateOf(profile?.paysIncomeTax ?: false) }
    var hasStatutory by remember(profile) { mutableStateOf(profile?.hasExistingStatutoryCover ?: false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CivicBlue),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = profile?.fullName?.ifBlank { "Worker Profile" } ?: "Worker Profile",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = "${profile?.occupation ?: "Unorganised Worker"} • ${profile?.district ?: ""}, ${profile?.state ?: ""}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    if (!userEmail.isNullOrBlank()) {
                        Text(
                            text = "Google Account: $userEmail",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                Button(
                    onClick = onOpenAdmin,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("profile_open_admin_button")
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color(0xFF6DD5A6))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Admin Dashboard", color = Color.White)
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("App Language", style = MaterialTheme.typography.titleMedium, color = CivicBlue)
                    LanguageSelectorRow(selected = language, onSelect = onLanguageSelected)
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Personal & Employment Details", style = MaterialTheme.typography.titleMedium, color = CivicBlue)

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = incomeText,
                            onValueChange = { incomeText = it.filter { c -> c.isDigit() }.take(7) },
                            label = { Text("Monthly Income (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1.5f)
                        )
                    }

                    OutlinedTextField(
                        value = mobileText,
                        onValueChange = { mobileText = it.filter { c -> c.isDigit() }.take(10) },
                        label = { Text("Mobile Number (+91)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    DropdownSelectorField(
                        label = "State",
                        selectedValue = selectedState,
                        options = DefaultSchemesCatalog.indianStatesAndDistricts.keys.toList(),
                        onSelected = { newState ->
                            selectedState = newState
                            selectedDistrict = DefaultSchemesCatalog.indianStatesAndDistricts[newState]?.firstOrNull() ?: "Central"
                        }
                    )

                    DropdownSelectorField(
                        label = "District",
                        selectedValue = selectedDistrict,
                        options = DefaultSchemesCatalog.indianStatesAndDistricts[selectedState] ?: listOf("Central"),
                        onSelected = { selectedDistrict = it }
                    )

                    DropdownSelectorField(
                        label = "Occupation",
                        selectedValue = occupation,
                        options = DefaultSchemesCatalog.workerOccupations,
                        onSelected = { occupation = it }
                    )

                    DropdownSelectorField(
                        label = "Employment Type",
                        selectedValue = employmentType,
                        options = DefaultSchemesCatalog.employmentTypes,
                        onSelected = { employmentType = it }
                    )

                    HorizontalDivider()
                    ToggleRow("Aadhaar Card available", hasAadhaar) { hasAadhaar = it }
                    ToggleRow("Savings / Jan Dhan Bank Account available", hasBankAccount) { hasBankAccount = it }
                    ToggleRow("e-Shram Registered", hasEShram) { hasEShram = it }
                    ToggleRow("Income-Tax Payer", paysIncomeTax) { paysIncomeTax = it }
                    ToggleRow("Covered under EPFO / ESIC / NPS", hasStatutory) { hasStatutory = it }

                    Button(
                        onClick = {
                            if (profile != null) {
                                onSaveProfile(
                                    profile.copy(
                                        fullName = fullName.trim(),
                                        age = (ageText.toLongOrNull() ?: profile.age).coerceIn(14L, 100L),
                                        mobileNumber = mobileText.ifBlank { profile.mobileNumber },
                                        state = selectedState,
                                        district = selectedDistrict,
                                        occupation = occupation,
                                        employmentType = employmentType,
                                        monthlyIncomeInr = (incomeText.toLongOrNull() ?: profile.monthlyIncomeInr).coerceAtLeast(0L),
                                        hasAadhaar = hasAadhaar,
                                        hasBankAccount = hasBankAccount,
                                        hasEShram = hasEShram,
                                        paysIncomeTax = paysIncomeTax,
                                        hasExistingStatutoryCover = hasStatutory,
                                        preferredLanguage = language.code,
                                        privacyConsentAccepted = true
                                    )
                                )
                            }
                        },
                        enabled = !isBusy && profile != null,
                        colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("profile_save_button")
                    ) {
                        Text("Save Profile Updates", color = Color.White)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = TrustGreenSoft),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = TrustGreen)
                    Text(
                        text = strings.privacyPromise,
                        style = MaterialTheme.typography.bodySmall,
                        color = TrustGreen
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = {
                    signOut(credentialManager = credentialManager, scope = scope) {
                        onSignOutComplete()
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = NotEligibleRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.signOutLabel, color = NotEligibleRed)
            }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    allSchemes: List<GovernmentScheme>,
    announcements: List<Announcement>,
    allAssistanceRequests: List<AssistanceRequest>,
    myApplications: List<SchemeApplication>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSeedOfficialCatalog: () -> Unit,
    onSaveScheme: (GovernmentScheme) -> Unit,
    onPublishAnnouncement: (String, String, String, String) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onUpdateAssistanceRequest: (String, AssistanceStatus, String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingScheme by remember { mutableStateOf<GovernmentScheme?>(null) }
    var showSchemeEditor by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = Color(0xFF0F172A)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text("Admin Control Center", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("Schemes", "Alerts", "Requests", "Stats").forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(idx, 4)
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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onSeedOfficialCatalog,
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = CivicBlue),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sync Official 6", maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    editingScheme = GovernmentScheme(
                                        lastUpdatedDate = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date()),
                                        requiredDocuments = listOf("Aadhaar Card", "Bank Passbook"),
                                        applicationSteps = listOf("Visit official portal or CSC")
                                    )
                                    showSchemeEditor = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Scheme", maxLines = 1)
                            }
                        }
                    }

                    val listToShow = allSchemes.ifEmpty { DefaultSchemesCatalog.defaultSchemes }
                    items(listToShow, key = { it.id.ifBlank { it.shortName } }) { scheme ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(scheme.shortName, style = MaterialTheme.typography.titleMedium, color = CivicBlue)
                                        Text(scheme.fullName, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Switch(
                                        checked = scheme.active,
                                        onCheckedChange = { checked ->
                                            onSaveScheme(scheme.copy(active = checked))
                                        }
                                    )
                                }
                                Text(
                                    text = "Age ${scheme.minAge}–${scheme.maxAge} • Max Income: ${if (scheme.maxMonthlyIncomeInr < 0) "No Cap" else "₹${scheme.maxMonthlyIncomeInr}"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedButton(
                                    onClick = {
                                        editingScheme = scheme
                                        showSchemeEditor = true
                                    }
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Edit Rules & Info")
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                var annTitle by remember { mutableStateOf("") }
                var annBody by remember { mutableStateOf("") }
                var annScheme by remember { mutableStateOf("PM-SYM") }
                val today = remember { SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date()) }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Publish Announcement", style = MaterialTheme.typography.titleMedium, color = CivicBlue)
                                OutlinedTextField(
                                    value = annTitle,
                                    onValueChange = { annTitle = it },
                                    label = { Text("Headline") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = annScheme,
                                    onValueChange = { annScheme = it },
                                    label = { Text("Scheme Tag (e.g. PMSBY / ALL)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = annBody,
                                    onValueChange = { annBody = it },
                                    label = { Text("Details") },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        if (annTitle.trim().length >= 3 && annBody.trim().length >= 5) {
                                            onPublishAnnouncement(annTitle, annBody, annScheme, today)
                                            annTitle = ""
                                            annBody = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Publish Alert", color = Color.White)
                                }
                            }
                        }
                    }

                    items(announcements, key = { it.id }) { ann ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(ann.title, style = MaterialTheme.typography.titleSmall)
                                    Text(ann.body, style = MaterialTheme.typography.bodySmall)
                                    Text("${ann.schemeShortName} • ${ann.publishedDateLabel}", style = MaterialTheme.typography.labelSmall, color = CivicBlue)
                                }
                                IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = NotEligibleRed)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (allAssistanceRequests.isEmpty()) {
                        item {
                            Text("No worker assistance requests yet.", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        items(allAssistanceRequests, key = { it.id }) { req ->
                            var noteText by remember(req.id) { mutableStateOf(req.adminNote) }
                            val st = AssistanceStatus.safeParse(req.status)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${req.workerName} (${req.district})", style = MaterialTheme.typography.titleSmall)
                                        Surface(
                                            color = if (st == AssistanceStatus.RESOLVED) EligibleGreenBg else PossiblyAmberBg,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = st.name,
                                                color = if (st == AssistanceStatus.RESOLVED) EligibleGreen else PossiblyAmber,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text("Scheme: ${req.schemeShortName}", style = MaterialTheme.typography.labelMedium, color = CivicBlue)
                                    Text(req.issueSummary, style = MaterialTheme.typography.bodySmall)
                                    OutlinedTextField(
                                        value = noteText,
                                        onValueChange = { noteText = it },
                                        label = { Text("Resolution Note") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onUpdateAssistanceRequest(req.id, AssistanceStatus.IN_PROGRESS, noteText) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("In Progress")
                                        }
                                        Button(
                                            onClick = { onUpdateAssistanceRequest(req.id, AssistanceStatus.RESOLVED, noteText) },
                                            colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Resolve", color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val activeCount = (allSchemes.ifEmpty { DefaultSchemesCatalog.defaultSchemes }).count { it.active }
                val pendingReq = allAssistanceRequests.count { it.status == AssistanceStatus.PENDING.name }
                val resolvedReq = allAssistanceRequests.count { it.status == AssistanceStatus.RESOLVED.name }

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
                                Text("Anonymised Platform Usage Summary", style = MaterialTheme.typography.titleMedium, color = CivicBlue)
                                Text("• Active Welfare Schemes: $activeCount", style = MaterialTheme.typography.bodyMedium)
                                Text("• Active Announcements: ${announcements.count { it.active }}", style = MaterialTheme.typography.bodyMedium)
                                Text("• Assistance Requests (Pending / Resolved): $pendingReq / $resolvedReq", style = MaterialTheme.typography.bodyMedium)
                                Text("• Your Tracked Applications: ${myApplications.size}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSchemeEditor && editingScheme != null) {
        AdminSchemeEditorSheet(
            initialScheme = editingScheme!!,
            onDismiss = { showSchemeEditor = false },
            onSave = { updated ->
                onSaveScheme(updated)
                showSchemeEditor = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminSchemeEditorSheet(
    initialScheme: GovernmentScheme,
    onDismiss: () -> Unit,
    onSave: (GovernmentScheme) -> Unit
) {
    var shortName by remember { mutableStateOf(initialScheme.shortName) }
    var fullName by remember { mutableStateOf(initialScheme.fullName) }
    var category by remember { mutableStateOf(initialScheme.category) }
    var purpose by remember { mutableStateOf(initialScheme.purpose) }
    var benefits by remember { mutableStateOf(initialScheme.benefitsSummary) }
    var premium by remember { mutableStateOf(initialScheme.premiumOrContribution) }
    var url by remember { mutableStateOf(initialScheme.officialPortalUrl.ifBlank { "https://eshram.gov.in" }) }
    var source by remember { mutableStateOf(initialScheme.sourceName.ifBlank { "Govt of India Portal" }) }
    var minAgeText by remember { mutableStateOf(initialScheme.minAge.toString()) }
    var maxAgeText by remember { mutableStateOf(initialScheme.maxAge.toString()) }
    var maxIncomeText by remember { mutableStateOf(initialScheme.maxMonthlyIncomeInr.toString()) }
    var requiresUnorganised by remember { mutableStateOf(initialScheme.requiresUnorganisedWorker) }
    var disqualifyTax by remember { mutableStateOf(initialScheme.disqualifyIfIncomeTaxPayer) }
    var disqualifyStatutory by remember { mutableStateOf(initialScheme.disqualifyIfExistingStatutoryCover) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Edit Scheme & Rules", style = MaterialTheme.typography.headlineSmall, color = CivicBlue)
            OutlinedTextField(value = shortName, onValueChange = { shortName = it }, label = { Text("Short Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Official Name") }, modifier = Modifier.fillMaxWidth())
            DropdownSelectorField(
                label = "Category",
                selectedValue = category,
                options = SchemeCategory.entries.map { it.name },
                onSelected = { category = it }
            )
            OutlinedTextField(value = purpose, onValueChange = { purpose = it }, label = { Text("Purpose") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = benefits, onValueChange = { benefits = it }, label = { Text("Benefits Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = premium, onValueChange = { premium = it }, label = { Text("Premium / Contribution") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Official Portal URL") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Official Source") }, modifier = Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = minAgeText, onValueChange = { minAgeText = it.filter { c -> c.isDigit() } }, label = { Text("Min Age") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = maxAgeText, onValueChange = { maxAgeText = it.filter { c -> c.isDigit() } }, label = { Text("Max Age") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = maxIncomeText, onValueChange = { maxIncomeText = it }, label = { Text("Max Income (-1=None)") }, modifier = Modifier.weight(1.2f))
            }

            ToggleRow("Unorganised Worker Only", requiresUnorganised) { requiresUnorganised = it }
            ToggleRow("Disqualify Income-Tax Payers", disqualifyTax) { disqualifyTax = it }
            ToggleRow("Disqualify EPFO/ESIC/NPS Members", disqualifyStatutory) { disqualifyStatutory = it }

            Button(
                onClick = {
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())
                    onSave(
                        initialScheme.copy(
                            shortName = shortName.trim(),
                            fullName = fullName.trim(),
                            category = category,
                            purpose = purpose.trim(),
                            benefitsSummary = benefits.trim(),
                            premiumOrContribution = premium.trim(),
                            officialPortalUrl = url.trim(),
                            sourceName = source.trim(),
                            lastUpdatedDate = today,
                            minAge = minAgeText.toLongOrNull() ?: 18L,
                            maxAge = maxAgeText.toLongOrNull() ?: 60L,
                            maxMonthlyIncomeInr = maxIncomeText.toLongOrNull() ?: -1L,
                            requiresUnorganisedWorker = requiresUnorganised,
                            disqualifyIfIncomeTaxPayer = disqualifyTax,
                            disqualifyIfExistingStatutoryCover = disqualifyStatutory
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Save Scheme Configuration", color = Color.White)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
