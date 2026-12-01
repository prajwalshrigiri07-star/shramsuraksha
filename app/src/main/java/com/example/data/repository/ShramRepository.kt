package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.catalog.DefaultSchemesCatalog
import com.example.data.model.Announcement
import com.example.data.model.ApplicationStatus
import com.example.data.model.AssistanceRequest
import com.example.data.model.AssistanceStatus
import com.example.data.model.DocumentChecklistItem
import com.example.data.model.GovernmentScheme
import com.example.data.model.SchemeApplication
import com.example.data.model.SubmissionChannel
import com.example.data.model.UserReminder
import com.example.data.model.WorkerProfile
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ShramRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> wrapFlow(
        path: String,
        operationType: OperationType,
        uid: String,
        upstream: Flow<T>
    ): Flow<T> = upstream.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val toLog = firestoreError ?: (error as? Exception)
        if (toLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(toLog, operationType, path)
        }
        throw error
    }

    // --- Profile ---

    fun observeProfile(userId: String): Flow<WorkerProfile?> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Profile stream mismatch." }
        val path = "users/$uid"
        emitAll(
            wrapFlow(
                path = path,
                operationType = OperationType.GET,
                uid = uid,
                upstream = db.collection("users").document(uid)
                    .snapshots()
                    .map { snapshot ->
                        if (snapshot.exists()) {
                            snapshot.toObject(WorkerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        } else {
                            null
                        }
                    }
            )
        )
    }

    suspend fun saveProfile(profile: WorkerProfile, isNewProfile: Boolean): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(profile.fullName.trim().length in 2..100) { "Please enter a valid full name (2–100 chars)." }
            require(profile.age in 14L..100L) { "Age must be between 14 and 100." }
            val digitsOnlyPhone = profile.mobileNumber.filter { it.isDigit() }
            require(digitsOnlyPhone.length in 10..15) { "Please enter a valid 10-digit mobile number." }
            require(profile.state.trim().length in 2..60) { "Please select your state." }
            require(profile.district.trim().length in 2..60) { "Please select your district." }
            require(profile.monthlyIncomeInr in 0L..1_000_000L) { "Please enter a valid monthly income." }
            require(profile.privacyConsentAccepted) { "Please accept the privacy and data minimisation notice." }

            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val existingSnapshot = if (!isNewProfile) docRef.get().await() else null
            val shouldCreate = isNewProfile || existingSnapshot?.exists() != true

            if (shouldCreate) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "fullName" to profile.fullName.trim(),
                    "age" to profile.age,
                    "mobileNumber" to digitsOnlyPhone,
                    "mobileVerified" to profile.mobileVerified,
                    "state" to profile.state.trim(),
                    "district" to profile.district.trim(),
                    "occupation" to profile.occupation.trim(),
                    "employmentType" to profile.employmentType.trim(),
                    "monthlyIncomeInr" to profile.monthlyIncomeInr,
                    "hasAadhaar" to profile.hasAadhaar,
                    "hasBankAccount" to profile.hasBankAccount,
                    "hasEShram" to profile.hasEShram,
                    "paysIncomeTax" to profile.paysIncomeTax,
                    "hasExistingStatutoryCover" to profile.hasExistingStatutoryCover,
                    "preferredLanguage" to profile.preferredLanguage,
                    "privacyConsentAccepted" to profile.privacyConsentAccepted,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
                seedInitialDocumentsAndRemindersIfEmpty(uid, profile)
            } else {
                val updatePayload = mapOf(
                    "fullName" to profile.fullName.trim(),
                    "age" to profile.age,
                    "mobileNumber" to digitsOnlyPhone,
                    "mobileVerified" to profile.mobileVerified,
                    "state" to profile.state.trim(),
                    "district" to profile.district.trim(),
                    "occupation" to profile.occupation.trim(),
                    "employmentType" to profile.employmentType.trim(),
                    "monthlyIncomeInr" to profile.monthlyIncomeInr,
                    "hasAadhaar" to profile.hasAadhaar,
                    "hasBankAccount" to profile.hasBankAccount,
                    "hasEShram" to profile.hasEShram,
                    "paysIncomeTax" to profile.paysIncomeTax,
                    "hasExistingStatutoryCover" to profile.hasExistingStatutoryCover,
                    "preferredLanguage" to profile.preferredLanguage,
                    "privacyConsentAccepted" to profile.privacyConsentAccepted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredLanguage(languageCode: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            path = docRef.path
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "preferredLanguage" to languageCode,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun seedInitialDocumentsAndRemindersIfEmpty(uid: String, profile: WorkerProfile) {
        val docsCol = db.collection("users").document(uid).collection("documents")
        val existingDocs = docsCol.limit(1).get().await()
        if (existingDocs.isEmpty) {
            DefaultSchemesCatalog.defaultDocuments.forEach { docItem ->
                val initialReady = when (docItem.docKey) {
                    "aadhaar_card" -> profile.hasAadhaar
                    "bank_passbook" -> profile.hasBankAccount
                    "mobile_number" -> profile.mobileVerified
                    "e_shram_card" -> profile.hasEShram
                    else -> false
                }
                docsCol.document(docItem.docKey).set(
                    mapOf(
                        "docKey" to docItem.docKey,
                        "label" to docItem.label,
                        "ready" to initialReady,
                        "notes" to docItem.notes,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
        val remCol = db.collection("users").document(uid).collection("reminders")
        val existingRem = remCol.limit(1).get().await()
        if (existingRem.isEmpty) {
            DefaultSchemesCatalog.defaultReminders.forEach { reminder ->
                remCol.document(reminder.id).set(
                    mapOf(
                        "title" to reminder.title,
                        "schemeShortName" to reminder.schemeShortName,
                        "dueDateLabel" to reminder.dueDateLabel,
                        "category" to reminder.category,
                        "completed" to reminder.completed,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    // --- Applications ---

    fun observeApplications(userId: String): Flow<List<SchemeApplication>> = flow {
        val uid = requireUserId()
        require(uid == userId) { "Applications stream mismatch." }
        val path = "users/$uid/applications"
        emitAll(
            wrapFlow(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("users").document(uid).collection("applications")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(SchemeApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.updatedAt ?: it.createdAt }
                    }
            )
        )
    }

    suspend fun saveApplication(
        existingAppId: String?,
        schemeId: String,
        schemeShortName: String,
        status: ApplicationStatus,
        channel: SubmissionChannel,
        referenceNumber: String,
        notes: String,
        appliedDateLabel: String
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/applications"
        return try {
            val uid = requireUserId()
            require(schemeId.isNotBlank()) { "Scheme ID is required." }
            val col = db.collection("users").document(uid).collection("applications")
            if (existingAppId.isNullOrBlank()) {
                val docId = "app_${schemeId}_${System.currentTimeMillis()}"
                val docRef = col.document(docId)
                path = docRef.path
                docRef.set(
                    mapOf(
                        "schemeId" to schemeId.take(64),
                        "schemeShortName" to schemeShortName.take(40),
                        "status" to status.name,
                        "submissionChannel" to channel.name,
                        "referenceNumber" to referenceNumber.trim().take(80),
                        "notes" to notes.trim().take(500),
                        "appliedDateLabel" to appliedDateLabel.trim().take(40),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val docRef = col.document(existingAppId)
                path = docRef.path
                docRef.update(
                    mapOf(
                        "schemeShortName" to schemeShortName.take(40),
                        "status" to status.name,
                        "submissionChannel" to channel.name,
                        "referenceNumber" to referenceNumber.trim().take(80),
                        "notes" to notes.trim().take(500),
                        "appliedDateLabel" to appliedDateLabel.trim().take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteApplication(applicationId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/applications/$applicationId"
        return try {
            val uid = requireUserId()
            require(applicationId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("applications").document(applicationId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Documents Checklist ---

    fun observeDocuments(userId: String): Flow<List<DocumentChecklistItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/documents"
        emitAll(
            wrapFlow(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("users").document(uid).collection("documents")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(DocumentChecklistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
            )
        )
    }

    suspend fun toggleOrUpdateDocument(item: DocumentChecklistItem, newReady: Boolean, newNotes: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/documents/${item.docKey}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("documents").document(item.docKey)
            path = docRef.path
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "label" to item.label.take(120),
                        "ready" to newReady,
                        "notes" to newNotes.trim().take(300),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "docKey" to item.docKey.take(64),
                        "label" to item.label.take(120),
                        "ready" to newReady,
                        "notes" to newNotes.trim().take(300),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Reminders ---

    fun observeReminders(userId: String): Flow<List<UserReminder>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/reminders"
        emitAll(
            wrapFlow(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("users").document(uid).collection("reminders")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(UserReminder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
            )
        )
    }

    suspend fun addReminder(title: String, schemeShortName: String, dueDateLabel: String, category: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/reminders"
        return try {
            val uid = requireUserId()
            require(title.trim().length in 2..140) { "Reminder title must be 2–140 characters." }
            val remId = "rem_${System.currentTimeMillis()}"
            val docRef = db.collection("users").document(uid).collection("reminders").document(remId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to title.trim().take(140),
                    "schemeShortName" to schemeShortName.trim().take(40),
                    "dueDateLabel" to dueDateLabel.trim().take(40),
                    "category" to category,
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleReminder(reminder: UserReminder): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/reminders/${reminder.id}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("reminders").document(reminder.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "completed" to !reminder.completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Schemes (Active Catalog + Admin Full Access) ---

    fun observeActiveSchemes(): Flow<List<GovernmentScheme>> = flow {
        val uid = requireUserId()
        val path = "schemes"
        emitAll(
            wrapFlow(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("schemes")
                    .whereEqualTo("active", true)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(GovernmentScheme::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
            )
        )
    }

    fun observeAllSchemesAdmin(): Flow<List<GovernmentScheme>> = flow {
        val uid = requireUserId()
        val path = "schemes"
        emitAll(
            wrapFlow(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("schemes")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(GovernmentScheme::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
            )
        )
    }

    suspend fun saveSchemeAdmin(scheme: GovernmentScheme): Result<Unit> {
        val docId = scheme.id.ifBlank {
            scheme.shortName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "scheme_${System.currentTimeMillis()}" }
        }
        val path = "schemes/$docId"
        return try {
            requireUserId()
            require(scheme.shortName.trim().length in 2..40) { "Short name must be 2–40 chars." }
            require(scheme.fullName.trim().length in 3..160) { "Full name must be 3–160 chars." }
            val docRef = db.collection("schemes").document(docId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "shortName" to scheme.shortName.trim(),
                        "fullName" to scheme.fullName.trim(),
                        "category" to scheme.category,
                        "purpose" to scheme.purpose.trim(),
                        "benefitsSummary" to scheme.benefitsSummary.trim(),
                        "premiumOrContribution" to scheme.premiumOrContribution.trim(),
                        "officialPortalUrl" to scheme.officialPortalUrl.trim(),
                        "sourceName" to scheme.sourceName.trim(),
                        "lastUpdatedDate" to scheme.lastUpdatedDate.trim(),
                        "active" to scheme.active,
                        "minAge" to scheme.minAge,
                        "maxAge" to scheme.maxAge,
                        "maxMonthlyIncomeInr" to scheme.maxMonthlyIncomeInr,
                        "requiresUnorganisedWorker" to scheme.requiresUnorganisedWorker,
                        "disqualifyIfIncomeTaxPayer" to scheme.disqualifyIfIncomeTaxPayer,
                        "disqualifyIfExistingStatutoryCover" to scheme.disqualifyIfExistingStatutoryCover,
                        "requiresAadhaar" to scheme.requiresAadhaar,
                        "requiresBankAccount" to scheme.requiresBankAccount,
                        "requiresEShram" to scheme.requiresEShram,
                        "verificationNote" to scheme.verificationNote.trim(),
                        "requiredDocuments" to scheme.requiredDocuments.take(15),
                        "applicationSteps" to scheme.applicationSteps.take(15),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "shortName" to scheme.shortName.trim(),
                        "fullName" to scheme.fullName.trim(),
                        "category" to scheme.category,
                        "purpose" to scheme.purpose.trim(),
                        "benefitsSummary" to scheme.benefitsSummary.trim(),
                        "premiumOrContribution" to scheme.premiumOrContribution.trim(),
                        "officialPortalUrl" to scheme.officialPortalUrl.trim(),
                        "sourceName" to scheme.sourceName.trim(),
                        "lastUpdatedDate" to scheme.lastUpdatedDate.trim(),
                        "active" to scheme.active,
                        "minAge" to scheme.minAge,
                        "maxAge" to scheme.maxAge,
                        "maxMonthlyIncomeInr" to scheme.maxMonthlyIncomeInr,
                        "requiresUnorganisedWorker" to scheme.requiresUnorganisedWorker,
                        "disqualifyIfIncomeTaxPayer" to scheme.disqualifyIfIncomeTaxPayer,
                        "disqualifyIfExistingStatutoryCover" to scheme.disqualifyIfExistingStatutoryCover,
                        "requiresAadhaar" to scheme.requiresAadhaar,
                        "requiresBankAccount" to scheme.requiresBankAccount,
                        "requiresEShram" to scheme.requiresEShram,
                        "verificationNote" to scheme.verificationNote.trim(),
                        "requiredDocuments" to scheme.requiredDocuments.take(15),
                        "applicationSteps" to scheme.applicationSteps.take(15),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun seedOfficialSchemesAndAnnouncementsAdmin(): Result<Unit> {
        return try {
            requireUserId()
            DefaultSchemesCatalog.defaultSchemes.forEach { scheme ->
                val result = saveSchemeAdmin(scheme)
                if (result.isFailure) return result
            }
            DefaultSchemesCatalog.defaultAnnouncements.forEach { ann ->
                val docRef = db.collection("announcements").document(ann.id)
                if (!docRef.get().await().exists()) {
                    docRef.set(
                        mapOf(
                            "title" to ann.title,
                            "body" to ann.body,
                            "category" to ann.category,
                            "schemeShortName" to ann.schemeShortName,
                            "publishedDateLabel" to ann.publishedDateLabel,
                            "active" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "schemes")
            Result.failure(e)
        }
    }

    // --- Announcements ---

    fun observeActiveAnnouncements(): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        val path = "announcements"
        emitAll(
            wrapFlow(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("announcements")
                    .whereEqualTo("active", true)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }
            )
        )
    }

    suspend fun publishAnnouncementAdmin(title: String, body: String, schemeShortName: String, dateLabel: String): Result<Unit> {
        val id = "ann_${System.currentTimeMillis()}"
        val path = "announcements/$id"
        return try {
            requireUserId()
            require(title.trim().length in 3..140) { "Announcement title must be 3–140 chars." }
            require(body.trim().length in 5..1000) { "Announcement body must be 5–1000 chars." }
            db.collection("announcements").document(id).set(
                mapOf(
                    "title" to title.trim(),
                    "body" to body.trim(),
                    "category" to "UPDATE",
                    "schemeShortName" to schemeShortName.trim().ifBlank { "ALL" }.take(40),
                    "publishedDateLabel" to dateLabel.trim().take(40),
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncementAdmin(announcementId: String): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireUserId()
            db.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Assistance Requests ---

    fun observeMyAssistanceRequests(userId: String): Flow<List<AssistanceRequest>> = flow {
        val uid = requireUserId()
        require(uid == userId)
        val path = "assistance_requests"
        emitAll(
            wrapFlow(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("assistance_requests")
                    .whereEqualTo("userId", uid)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(AssistanceRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt }
                    }
            )
        )
    }

    fun observeAllAssistanceRequestsAdmin(): Flow<List<AssistanceRequest>> = flow {
        val uid = requireUserId()
        val path = "assistance_requests"
        emitAll(
            wrapFlow(
                path = path,
                operationType = OperationType.LIST,
                uid = uid,
                upstream = db.collection("assistance_requests")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(AssistanceRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt }
                    }
            )
        )
    }

    suspend fun submitAssistanceRequest(
        profile: WorkerProfile,
        schemeId: String,
        schemeShortName: String,
        issueSummary: String
    ): Result<Unit> {
        val id = "req_${System.currentTimeMillis()}"
        val path = "assistance_requests/$id"
        return try {
            val uid = requireUserId()
            require(issueSummary.trim().length in 5..600) { "Please describe your question in 5–600 characters." }
            db.collection("assistance_requests").document(id).set(
                mapOf(
                    "userId" to uid,
                    "workerName" to profile.fullName.ifBlank { "Worker" }.take(100),
                    "state" to profile.state.ifBlank { "Karnataka" }.take(60),
                    "district" to profile.district.ifBlank { "Bengaluru Urban" }.take(60),
                    "schemeId" to schemeId.take(64),
                    "schemeShortName" to schemeShortName.take(40),
                    "preferredLanguage" to profile.preferredLanguage,
                    "issueSummary" to issueSummary.trim().take(600),
                    "status" to AssistanceStatus.PENDING.name,
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAssistanceRequestAdmin(
        requestId: String,
        status: AssistanceStatus,
        adminNote: String
    ): Result<Unit> {
        val path = "assistance_requests/$requestId"
        return try {
            requireUserId()
            db.collection("assistance_requests").document(requestId).update(
                mapOf(
                    "status" to status.name,
                    "adminNote" to adminNote.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Admin Role Verification ---

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email == "prajwalshrigiri07@gmail.com" && user.isEmailVerified) {
            return true
        }
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (_: Exception) {
            false
        }
    }
}
