package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.Announcement
import com.example.data.model.ReminderCategory
import com.example.data.model.UserReminder
import com.example.ui.theme.CivicBlue
import com.example.ui.theme.CivicBlueSoft
import com.example.ui.theme.TrustGreen
import com.example.voice.NotificationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsAndRemindersSheet(
    announcements: List<Announcement>,
    reminders: List<UserReminder>,
    onToggleReminder: (UserReminder) -> Unit,
    onAddReminder: (String, String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var newTitle by remember { mutableStateOf("") }
    var newScheme by remember { mutableStateOf("PM-SYM") }
    var newDueDate by remember { mutableStateOf("10 Dec 2026") }
    var notifyStatus by remember { mutableStateOf<String?>(null) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val pending = reminders.firstOrNull { !it.completed }
            NotificationHelper.showReminderNotification(
                context,
                pending?.schemeShortName ?: "Shram Suraksha Reminder",
                pending?.title ?: "Check your upcoming scheme renewal and contribution dates."
            )
            notifyStatus = "Reminder notification sent!"
        } else {
            notifyStatus = "Notification permission denied. Reminders remain saved in-app."
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Alerts & Personal Reminders", style = MaterialTheme.typography.headlineSmall, color = CivicBlue)

            OutlinedButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        val pending = reminders.firstOrNull { !it.completed }
                        NotificationHelper.showReminderNotification(
                            context,
                            pending?.schemeShortName ?: "Shram Suraksha Reminder",
                            pending?.title ?: "Check your upcoming scheme renewal and contribution dates."
                        )
                        notifyStatus = "Reminder alert sent to your notification tray!"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send Reminder Alert to Phone")
            }

            if (notifyStatus != null) {
                Text(notifyStatus!!, style = MaterialTheme.typography.bodySmall, color = TrustGreen)
            }

            Text("Personal Reminders", style = MaterialTheme.typography.titleMedium, color = CivicBlue)
            reminders.forEach { reminder ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CivicBlueSoft),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = reminder.completed,
                            onCheckedChange = { onToggleReminder(reminder) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reminder.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${reminder.schemeShortName} • Due: ${reminder.dueDateLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Add Reminder Quick Form
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = newTitle,
                    onValueChange = { newTitle = it },
                    label = { Text("Add Reminder") },
                    singleLine = true,
                    modifier = Modifier.weight(1.6f)
                )
                OutlinedTextField(
                    value = newDueDate,
                    onValueChange = { newDueDate = it },
                    label = { Text("Due Date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Button(
                onClick = {
                    if (newTitle.trim().length >= 2) {
                        onAddReminder(newTitle, newScheme, newDueDate, ReminderCategory.PREMIUM_DUE.name)
                        newTitle = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TrustGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Reminder", color = Color.White)
            }

            HorizontalDivider()
            Text("Government Scheme Announcements", style = MaterialTheme.typography.titleMedium, color = CivicBlue)
            announcements.forEach { ann ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(ann.title, style = MaterialTheme.typography.titleSmall)
                        Text(ann.body, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "${ann.schemeShortName} • ${ann.publishedDateLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CivicBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
