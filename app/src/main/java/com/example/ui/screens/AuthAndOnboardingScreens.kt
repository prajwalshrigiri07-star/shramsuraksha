package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.catalog.DefaultSchemesCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.WorkerProfile
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.onGoogleSignInClicked
import com.example.localization.StringsLocalized
import com.example.ui.components.DropdownSelectorField
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.theme.CivicBlue
import com.example.ui.theme.CivicBlueSoft
import com.example.ui.theme.EligibleGreen
import com.example.ui.theme.EligibleGreenBg
import com.example.ui.theme.NotEligibleRed
import com.example.ui.theme.NotEligibleRedBg
import com.example.ui.theme.TrustGreen

@Composable
fun AuthScreen(
    selectedLanguage: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val strings = StringsLocalized.get(selectedLanguage)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CivicBlueSoft, Color.White, Color(0xFFECF9F3))
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = CivicBlue,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Shram Suraksha Shield",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = CivicBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LanguageSelectorRow(
                selected = selectedLanguage,
                onSelect = onLanguageSelected,
                modifier = Modifier.fillMaxWidth()
            )

            Image(
                painter = painterResource(id = R.drawable.img_hero_welfare),
                contentDescription = "Indian unorganised workers protected by Shram Suraksha",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(22.dp))
            )

            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, TrustGreen.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Verified schemes",
                            tint = TrustGreen
                        )
                        Text(
                            text = "PM-SYM • PMSBY • PMJJBY • APY • e-Shram • PM-JAY",
                            style = MaterialTheme.typography.labelLarge,
                            color = TrustGreen
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Privacy",
                            tint = CivicBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.privacyPromise,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Surface(
                    color = NotEligibleRedBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        color = NotEligibleRed,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CivicBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("google_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = strings.signInWithGoogle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
            }

            Text(
                text = strings.disclaimerShort,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ProfileSetupScreen(
    userId: String,
    defaultName: String,
    selectedLanguage: AppLanguage,
    generatedOtp: String?,
    isBusy: Boolean,
    onGenerateOtp: (String) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onSaveProfile: (WorkerProfile) -> Unit
) {
    var fullName by remember { mutableStateOf(defaultName) }
    var ageText by remember { mutableStateOf("28") }
    var mobileText by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var mobileVerified by remember { mutableStateOf(false) }
    var otpStatusMsg by remember { mutableStateOf<String?>(null) }

    var selectedState by remember { mutableStateOf("Karnataka") }
    val districtOptions = DefaultSchemesCatalog.indianStatesAndDistricts[selectedState] ?: listOf("Bengaluru Urban")
    var selectedDistrict by remember { mutableStateOf(districtOptions.first()) }
    var occupation by remember { mutableStateOf(DefaultSchemesCatalog.workerOccupations.first()) }
    var employmentType by remember { mutableStateOf(DefaultSchemesCatalog.employmentTypes.first()) }
    var monthlyIncomeText by remember { mutableStateOf("12000") }

    var hasAadhaar by remember { mutableStateOf(true) }
    var hasBankAccount by remember { mutableStateOf(true) }
    var hasEShram by remember { mutableStateOf(false) }
    var paysIncomeTax by remember { mutableStateOf(false) }
    var hasExistingStatutoryCover by remember { mutableStateOf(false) }
    var privacyConsent by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Worker Registration",
            style = MaterialTheme.typography.headlineMedium,
            color = CivicBlue
        )
        Text(
            text = "Complete your worker profile and mobile verification to get personalised government scheme eligibility results.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        LanguageSelectorRow(selected = selectedLanguage, onSelect = onLanguageSelected)

        // Mobile OTP Verification Card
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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.PhoneAndroid, contentDescription = "Mobile OTP", tint = CivicBlue)
                    Text(
                        text = "Mobile Number & OTP Verification",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                OutlinedTextField(
                    value = mobileText,
                    onValueChange = { input ->
                        mobileText = input.filter { it.isDigit() }.take(10)
                        mobileVerified = false
                    },
                    label = { Text("10-Digit Mobile Number (+91)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_mobile_input")
                )

                if (!mobileVerified) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                otpStatusMsg = null
                                onGenerateOtp(mobileText)
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("send_otp_button")
                        ) {
                            Text(if (generatedOtp == null) "Send OTP" else "Resend OTP")
                        }

                        if (generatedOtp != null) {
                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = { otpInput = it.filter { ch -> ch.isDigit() }.take(6) },
                                label = { Text("6-digit OTP") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("otp_code_input")
                            )
                            Button(
                                onClick = {
                                    if (otpInput == generatedOtp) {
                                        mobileVerified = true
                                        otpStatusMsg = null
                                    } else {
                                        otpStatusMsg = "OTP mismatch. Enter the 6-digit code shown below."
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("verify_otp_button")
                            ) {
                                Text("Verify")
                            }
                        }
                    }

                    if (generatedOtp != null) {
                        Surface(
                            color = CivicBlueSoft,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Verification Code (Prototype SMS): $generatedOtp",
                                style = MaterialTheme.typography.labelLarge,
                                color = CivicBlue,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        color = EligibleGreenBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = EligibleGreen)
                            Text(
                                text = "+91 $mobileText Verified",
                                color = EligibleGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (otpStatusMsg != null) {
                    Text(otpStatusMsg!!, color = NotEligibleRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Personal & Employment Details
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Personal & Work Details", style = MaterialTheme.typography.titleMedium)

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name (as per official ID)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text("Age (Years)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("onboarding_age_input")
                    )
                    OutlinedTextField(
                        value = monthlyIncomeText,
                        onValueChange = { monthlyIncomeText = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Monthly Income (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("onboarding_income_input")
                    )
                }

                DropdownSelectorField(
                    label = "State",
                    selectedValue = selectedState,
                    options = DefaultSchemesCatalog.indianStatesAndDistricts.keys.toList(),
                    onSelected = { newState ->
                        selectedState = newState
                        selectedDistrict = DefaultSchemesCatalog.indianStatesAndDistricts[newState]?.firstOrNull() ?: "Central"
                    },
                    testTag = "onboarding_state_dropdown"
                )

                DropdownSelectorField(
                    label = "District",
                    selectedValue = selectedDistrict,
                    options = DefaultSchemesCatalog.indianStatesAndDistricts[selectedState] ?: listOf("Central"),
                    onSelected = { selectedDistrict = it },
                    testTag = "onboarding_district_dropdown"
                )

                DropdownSelectorField(
                    label = "Occupation",
                    selectedValue = occupation,
                    options = DefaultSchemesCatalog.workerOccupations,
                    onSelected = { occupation = it },
                    testTag = "onboarding_occupation_dropdown"
                )

                DropdownSelectorField(
                    label = "Employment Category",
                    selectedValue = employmentType,
                    options = DefaultSchemesCatalog.employmentTypes,
                    onSelected = { employmentType = it },
                    testTag = "onboarding_employment_dropdown"
                )
            }
        }

        // Availability Flags (No PII stored)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Document & Coverage Status", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Only Yes/No availability is stored — we never ask for your Aadhaar number or bank account number.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                ToggleRow("Aadhaar Card available", hasAadhaar) { hasAadhaar = it }
                ToggleRow("Savings / Jan Dhan Bank Account available", hasBankAccount) { hasBankAccount = it }
                ToggleRow("Already registered on e-Shram portal", hasEShram) { hasEShram = it }
                ToggleRow("Income-Tax Payer", paysIncomeTax) { paysIncomeTax = it }
                ToggleRow("Covered under EPFO / ESIC / NPS", hasExistingStatutoryCover) { hasExistingStatutoryCover = it }
            }
        }

        // Privacy Consent
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = privacyConsent,
                onCheckedChange = { privacyConsent = it },
                modifier = Modifier.testTag("privacy_consent_checkbox")
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "I consent to saving my profile for scheme eligibility & enrolment guidance. No Aadhaar or bank digits are collected.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
        }

        if (validationError != null) {
            Text(validationError!!, color = NotEligibleRed, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = {
                val age = ageText.toIntOrNull()
                val income = monthlyIncomeText.toIntOrNull()
                when {
                    fullName.trim().length < 2 -> validationError = "Please enter your full name."
                    mobileText.length != 10 -> validationError = "Please enter a valid 10-digit mobile number."
                    !mobileVerified -> validationError = "Please complete mobile OTP verification above."
                    age == null || age !in 14..100 -> validationError = "Please enter an age between 14 and 100."
                    income == null || income < 0 -> validationError = "Please enter a valid monthly income."
                    !privacyConsent -> validationError = "Please accept the privacy consent checkbox."
                    else -> {
                        validationError = null
                        onSaveProfile(
                            WorkerProfile(
                                userId = userId,
                                fullName = fullName.trim(),
                                age = age.toLong(),
                                mobileNumber = mobileText,
                                mobileVerified = mobileVerified,
                                state = selectedState,
                                district = selectedDistrict,
                                occupation = occupation,
                                employmentType = employmentType,
                                monthlyIncomeInr = income.toLong(),
                                hasAadhaar = hasAadhaar,
                                hasBankAccount = hasBankAccount,
                                hasEShram = hasEShram,
                                paysIncomeTax = paysIncomeTax,
                                hasExistingStatutoryCover = hasExistingStatutoryCover,
                                preferredLanguage = selectedLanguage.code,
                                privacyConsentAccepted = privacyConsent
                            )
                        )
                    }
                }
            },
            enabled = !isBusy,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .minimumInteractiveComponentSize()
                .testTag("save_onboarding_button")
        ) {
            if (isBusy) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            } else {
                Text("Complete Registration", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
