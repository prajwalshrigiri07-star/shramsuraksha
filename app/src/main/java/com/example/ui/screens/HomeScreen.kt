package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.EligibilityEvaluation
import com.example.data.model.EligibilityStatus
import com.example.data.model.WorkerProfile
import com.example.localization.StringsLocalized
import com.example.ui.components.DisclaimerNoticeCard
import com.example.ui.components.ListenAloudChip
import com.example.ui.components.VoiceActionIconButton
import com.example.ui.theme.CivicBlue
import com.example.ui.theme.CivicBlueSoft
import com.example.ui.theme.EligibleGreen
import com.example.ui.theme.EligibleGreenBg
import com.example.ui.theme.PossiblyAmber
import com.example.ui.theme.PossiblyAmberBg
import com.example.ui.theme.TrustGreen

@Composable
fun HomeScreen(
    profile: WorkerProfile?,
    language: AppLanguage,
    evaluations: List<EligibilityEvaluation>,
    applicationsCount: Int,
    readyDocsCount: Int,
    totalDocsCount: Int,
    pendingAlertsCount: Int,
    isAdmin: Boolean,
    isSpeaking: Boolean,
    onListenSummary: () -> Unit,
    onVoiceNavClick: () -> Unit,
    onOpenNotifications: () -> Unit,
    onNavigateEligibility: () -> Unit,
    onNavigateSchemes: () -> Unit,
    onNavigateApplications: () -> Unit,
    onNavigateChecklist: () -> Unit,
    onNavigateAssistant: () -> Unit,
    onNavigateNearbyCentres: () -> Unit,
    onNavigateAdmin: () -> Unit
) {
    val strings = StringsLocalized.get(language)
    val eligibleCount = evaluations.count { it.status == EligibilityStatus.ELIGIBLE }
    val verifyCount = evaluations.count { it.status == EligibilityStatus.POSSIBLY_ELIGIBLE }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.welcomePrefix}, ${profile?.fullName?.split(" ")?.firstOrNull() ?: "Worker"}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${profile?.occupation ?: "Unorganised Worker"} • ${profile?.district ?: "India"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    ListenAloudChip(
                        isSpeaking = isSpeaking,
                        labelListen = strings.listenAloud,
                        labelStop = strings.stopListening,
                        onClick = onListenSummary
                    )
                    VoiceActionIconButton(
                        contentDescription = strings.voiceNavHint,
                        onClick = onVoiceNavClick
                    )
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("notifications_bell_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (pendingAlertsCount > 0) {
                                    Badge { Text("$pendingAlertsCount") }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = strings.remindersAndAlerts,
                                tint = CivicBlue
                            )
                        }
                    }
                }
            }
        }

        // Hero Banner + Profile Summary + Prominent Check Eligibility CTA
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_welfare),
                            contentDescription = "Worker protection banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, CivicBlue.copy(alpha = 0.78f))
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = EligibleGreenBg,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "$eligibleCount ${strings.eligibleLabel}",
                                    color = EligibleGreen,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (verifyCount > 0) {
                                Surface(
                                    color = PossiblyAmberBg,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "$verifyCount Verify",
                                        color = PossiblyAmber,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MiniStatPill("Age", "${profile?.age ?: 28} yrs")
                            MiniStatPill("Income", "₹${profile?.monthlyIncomeInr ?: 12000}/mo")
                            MiniStatPill("e-Shram", if (profile?.hasEShram == true) "Registered" else "Not Yet")
                        }

                        Button(
                            onClick = onNavigateEligibility,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("home_check_eligibility_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.FactCheck,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.checkMyEligibility,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // 2x2 Action Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardTileCard(
                        title = strings.discoverSchemes,
                        subtitle = "${evaluations.size} Govt Schemes",
                        icon = Icons.Default.Policy,
                        accent = CivicBlue,
                        onClick = onNavigateSchemes,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_discover_schemes_card")
                    )
                    DashboardTileCard(
                        title = strings.myApplications,
                        subtitle = "$applicationsCount Tracked",
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        accent = TrustGreen,
                        onClick = onNavigateApplications,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_applications_card")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardTileCard(
                        title = strings.documentChecklist,
                        subtitle = "$readyDocsCount / $totalDocsCount Ready",
                        icon = Icons.Default.Checklist,
                        accent = Color(0xFF0284C7),
                        onClick = onNavigateChecklist,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_checklist_card")
                    )
                    AssistantTileCard(
                        title = strings.aiAssistant,
                        subtitle = "Ask in ${language.nativeName}",
                        onClick = onNavigateAssistant,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_ai_assistant_card")
                    )
                }
            }
        }

        // Nearby CSCs & Enrolment Centres Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CivicBlue.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateNearbyCentres)
                    .testTag("home_nearby_centres_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = CivicBlueSoft,
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = strings.nearbyCentres,
                                tint = CivicBlue
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.nearbyCentres,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Locate Common Service Centres, Labour Offices & Bank Helpdesks",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Admin Portal Card (only shown to verified admins)
        if (isAdmin) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateAdmin)
                        .testTag("home_admin_portal_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = strings.adminDashboard,
                            tint = Color(0xFF6DD5A6),
                            modifier = Modifier.size(32.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.adminDashboard,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Manage schemes, eligibility rules, announcements & help requests",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                }
            }
        }

        item {
            DisclaimerNoticeCard(text = strings.disclaimerShort)
        }
    }
}

@Composable
private fun MiniStatPill(label: String, value: String) {
    Surface(
        color = CivicBlueSoft,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelLarge, color = CivicBlue, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DashboardTileCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.18f)),
        modifier = modifier
            .height(128.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = accent.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = accent,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun AssistantTileCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFECF9F3)),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, TrustGreen.copy(alpha = 0.25f)),
        modifier = modifier
            .height(128.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.img_assistant_badge),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Icon(Icons.Default.SmartToy, contentDescription = null, tint = TrustGreen, modifier = Modifier.size(18.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TrustGreen, fontWeight = FontWeight.Medium)
            }
        }
    }
}
