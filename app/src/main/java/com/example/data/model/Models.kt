package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String) {
    ENGLISH("en", "English", "English"),
    KANNADA("kn", "Kannada", "ಕನ್ನಡ"),
    HINDI("hi", "Hindi", "हिन्दी");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class SchemeCategory {
    PENSION,
    ACCIDENT_INSURANCE,
    LIFE_INSURANCE,
    HEALTH_INSURANCE,
    WORKER_WELFARE;

    companion object {
        fun safeParse(raw: String): SchemeCategory =
            entries.firstOrNull { it.name == raw } ?: WORKER_WELFARE
    }
}

enum class ApplicationStatus {
    NOT_STARTED,
    APPLICATION_INITIATED,
    SUBMITTED,
    UNDER_VERIFICATION,
    APPROVED,
    REJECTED;

    companion object {
        fun safeParse(raw: String): ApplicationStatus =
            entries.firstOrNull { it.name == raw } ?: NOT_STARTED
    }
}

enum class SubmissionChannel {
    OFFICIAL_PORTAL,
    CSC_CENTRE,
    BANK_BRANCH,
    OTHER;

    companion object {
        fun safeParse(raw: String): SubmissionChannel =
            entries.firstOrNull { it.name == raw } ?: OFFICIAL_PORTAL
    }
}

enum class ReminderCategory {
    PREMIUM_DUE,
    PENSION_CONTRIBUTION,
    APPLICATION_FOLLOWUP,
    DOCUMENT_UPDATE;

    companion object {
        fun safeParse(raw: String): ReminderCategory =
            entries.firstOrNull { it.name == raw } ?: APPLICATION_FOLLOWUP
    }
}

enum class AssistanceStatus {
    PENDING,
    IN_PROGRESS,
    RESOLVED;

    companion object {
        fun safeParse(raw: String): AssistanceStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class EligibilityStatus {
    ELIGIBLE,
    POSSIBLY_ELIGIBLE,
    NOT_ELIGIBLE
}

@Keep
@IgnoreExtraProperties
data class WorkerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val age: Long = 28L,
    val mobileNumber: String = "",
    val mobileVerified: Boolean = false,
    val state: String = "Karnataka",
    val district: String = "Bengaluru Urban",
    val occupation: String = "Construction Labourer",
    val employmentType: String = "Unorganised Sector",
    val monthlyIncomeInr: Long = 12000L,
    val hasAadhaar: Boolean = true,
    val hasBankAccount: Boolean = true,
    val hasEShram: Boolean = false,
    val paysIncomeTax: Boolean = false,
    val hasExistingStatutoryCover: Boolean = false,
    val preferredLanguage: String = "en",
    val privacyConsentAccepted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GovernmentScheme(
    @DocumentId val id: String = "",
    val shortName: String = "",
    val fullName: String = "",
    val category: String = SchemeCategory.WORKER_WELFARE.name,
    val purpose: String = "",
    val benefitsSummary: String = "",
    val premiumOrContribution: String = "",
    val officialPortalUrl: String = "",
    val sourceName: String = "",
    val lastUpdatedDate: String = "",
    val active: Boolean = true,
    val minAge: Long = 18L,
    val maxAge: Long = 60L,
    val maxMonthlyIncomeInr: Long = -1L,
    val requiresUnorganisedWorker: Boolean = false,
    val disqualifyIfIncomeTaxPayer: Boolean = false,
    val disqualifyIfExistingStatutoryCover: Boolean = false,
    val requiresAadhaar: Boolean = true,
    val requiresBankAccount: Boolean = true,
    val requiresEShram: Boolean = false,
    val verificationNote: String = "",
    val requiredDocuments: List<String> = emptyList(),
    val applicationSteps: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SchemeApplication(
    @DocumentId val id: String = "",
    val schemeId: String = "",
    val schemeShortName: String = "",
    val status: String = ApplicationStatus.NOT_STARTED.name,
    val submissionChannel: String = SubmissionChannel.OFFICIAL_PORTAL.name,
    val referenceNumber: String = "",
    val notes: String = "",
    val appliedDateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DocumentChecklistItem(
    @DocumentId val id: String = "",
    val docKey: String = "",
    val label: String = "",
    val ready: Boolean = false,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserReminder(
    @DocumentId val id: String = "",
    val title: String = "",
    val schemeShortName: String = "",
    val dueDateLabel: String = "",
    val category: String = ReminderCategory.APPLICATION_FOLLOWUP.name,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "UPDATE",
    val schemeShortName: String = "",
    val publishedDateLabel: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AssistanceRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workerName: String = "",
    val state: String = "",
    val district: String = "",
    val schemeId: String = "",
    val schemeShortName: String = "",
    val preferredLanguage: String = "en",
    val issueSummary: String = "",
    val status: String = AssistanceStatus.PENDING.name,
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class EligibilityInput(
    val age: Int,
    val occupation: String,
    val employmentType: String,
    val monthlyIncomeInr: Int,
    val paysIncomeTax: Boolean,
    val hasExistingStatutoryCover: Boolean,
    val hasAadhaar: Boolean,
    val hasBankAccount: Boolean,
    val hasEShram: Boolean
)

data class EligibilityEvaluation(
    val scheme: GovernmentScheme,
    val status: EligibilityStatus,
    val reasons: List<String>,
    val missingPrerequisites: List<String>
)

data class AssistanceCentre(
    val id: String,
    val name: String,
    val type: String,
    val state: String,
    val district: String,
    val address: String,
    val services: String,
    val timings: String,
    val latitude: Double,
    val longitude: Double
)

data class ChatMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
