package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.DefaultSchemesCatalog
import com.example.data.model.Announcement
import com.example.data.model.AppLanguage
import com.example.data.model.ApplicationStatus
import com.example.data.model.AssistanceCentre
import com.example.data.model.AssistanceRequest
import com.example.data.model.AssistanceStatus
import com.example.data.model.ChatMessage
import com.example.data.model.DocumentChecklistItem
import com.example.data.model.EligibilityEvaluation
import com.example.data.model.EligibilityInput
import com.example.data.model.GovernmentScheme
import com.example.data.model.SchemeApplication
import com.example.data.model.SubmissionChannel
import com.example.data.model.UiState
import com.example.data.model.UserReminder
import com.example.data.model.WorkerProfile
import com.example.data.repository.SchemeAssistantRepository
import com.example.data.repository.ShramRepository
import com.example.domain.eligibility.EligibilityEngine
import com.example.localization.LanguagePreferenceStore
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainViewModel(
    private val repository: ShramRepository,
    private val assistantRepository: SchemeAssistantRepository,
    private val languageStore: LanguagePreferenceStore,
    private val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }

    private fun <T> Flow<T>.toUiStateFlow(
        initialValue: UiState<T> = UiState.Loading
    ): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Stream failure", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load data"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = initialValue
            )

    val selectedLanguage: StateFlow<AppLanguage> = languageStore.languageFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = AppLanguage.ENGLISH
        )

    val profileState: StateFlow<UiState<WorkerProfile?>> =
        repository.observeProfile(currentUserId).toUiStateFlow(UiState.Loading)

    val schemesState: StateFlow<UiState<List<GovernmentScheme>>> =
        repository.observeActiveSchemes()
            .map { cloudSchemes ->
                if (cloudSchemes.isEmpty()) DefaultSchemesCatalog.defaultSchemes else cloudSchemes
            }
            .toUiStateFlow(UiState.Success(DefaultSchemesCatalog.defaultSchemes))

    val applicationsState: StateFlow<UiState<List<SchemeApplication>>> =
        repository.observeApplications(currentUserId).toUiStateFlow(UiState.Loading)

    val documentsState: StateFlow<UiState<List<DocumentChecklistItem>>> =
        repository.observeDocuments(currentUserId)
            .map { cloudDocs ->
                if (cloudDocs.isEmpty()) DefaultSchemesCatalog.defaultDocuments else cloudDocs
            }
            .toUiStateFlow(UiState.Loading)

    val remindersState: StateFlow<UiState<List<UserReminder>>> =
        repository.observeReminders(currentUserId)
            .map { cloudRem ->
                if (cloudRem.isEmpty()) DefaultSchemesCatalog.defaultReminders else cloudRem
            }
            .toUiStateFlow(UiState.Loading)

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeActiveAnnouncements()
            .map { cloudAnn ->
                if (cloudAnn.isEmpty()) DefaultSchemesCatalog.defaultAnnouncements else cloudAnn
            }
            .toUiStateFlow(UiState.Success(DefaultSchemesCatalog.defaultAnnouncements))

    val myAssistanceRequestsState: StateFlow<UiState<List<AssistanceRequest>>> =
        repository.observeMyAssistanceRequests(currentUserId).toUiStateFlow(UiState.Loading)

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    @Suppress("OPT_IN_USAGE")
    val adminAllSchemes: StateFlow<List<GovernmentScheme>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) {
                repository.observeAllSchemesAdmin().catch { emit(DefaultSchemesCatalog.defaultSchemes) }
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    @Suppress("OPT_IN_USAGE")
    val adminAllRequests: StateFlow<List<AssistanceRequest>> = _isAdmin
        .flatMapLatest { admin ->
            if (admin) {
                repository.observeAllAssistanceRequestsAdmin().catch { emit(emptyList()) }
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    // Interactive Eligibility Checker state
    private val _customCheckerInput = MutableStateFlow<EligibilityInput?>(null)
    val activeCheckerInput: StateFlow<EligibilityInput> = combine(
        profileState,
        _customCheckerInput
    ) { pState, override ->
        if (override != null) {
            override
        } else {
            val p = (pState as? UiState.Success)?.data
            EligibilityInput(
                age = (p?.age ?: 28L).toInt(),
                occupation = p?.occupation ?: "Construction Labourer",
                employmentType = p?.employmentType ?: "Unorganised Sector",
                monthlyIncomeInr = (p?.monthlyIncomeInr ?: 12000L).toInt(),
                paysIncomeTax = p?.paysIncomeTax ?: false,
                hasExistingStatutoryCover = p?.hasExistingStatutoryCover ?: false,
                hasAadhaar = p?.hasAadhaar ?: true,
                hasBankAccount = p?.hasBankAccount ?: true,
                hasEShram = p?.hasEShram ?: false
            )
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        EligibilityInput(28, "Construction Labourer", "Unorganised Sector", 12000, false, false, true, true, false)
    )

    val eligibilityResults: StateFlow<List<EligibilityEvaluation>> = combine(
        schemesState,
        activeCheckerInput
    ) { sState, input ->
        val schemes = (sState as? UiState.Success)?.data ?: DefaultSchemesCatalog.defaultSchemes
        EligibilityEngine.evaluateAll(schemes, input)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        EligibilityEngine.evaluateAll(
            DefaultSchemesCatalog.defaultSchemes,
            EligibilityInput(28, "Construction Labourer", "Unorganised Sector", 12000, false, false, true, true, false)
        )
    )

    // OTP simulation state for mobile verification step in onboarding
    private val _generatedOtp = MutableStateFlow<String?>(null)
    val generatedOtp: StateFlow<String?> = _generatedOtp.asStateFlow()

    private val _isActionBusy = MutableStateFlow(false)
    val isActionBusy: StateFlow<Boolean> = _isActionBusy.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    // AI Assistant Chat State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatStreaming = MutableStateFlow(false)
    val isChatStreaming: StateFlow<Boolean> = _isChatStreaming.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    // Location & Nearby Centres State
    private val _userLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    val userLocation: StateFlow<Pair<Double, Double>?> = _userLocation.asStateFlow()

    private val _locationLabel = MutableStateFlow<String?>(null)
    val locationLabel: StateFlow<String?> = _locationLabel.asStateFlow()

    init {
        viewModelScope.launch {
            _isAdmin.value = repository.checkIsAdmin()
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            languageStore.setLanguage(language)
            repository.updatePreferredLanguage(language.code)
        }
    }

    fun generateOtpCode(phoneNumber: String): String? {
        val digits = phoneNumber.filter { it.isDigit() }
        if (digits.length != 10) {
            _actionMessage.value = "Please enter a valid 10-digit Indian mobile number."
            return null
        }
        val code = Random.nextInt(100000, 999999).toString()
        _generatedOtp.value = code
        return code
    }

    fun clearOtp() {
        _generatedOtp.value = null
    }

    fun updateCheckerInput(input: EligibilityInput) {
        _customCheckerInput.value = input
    }

    fun resetCheckerToProfile() {
        _customCheckerInput.value = null
    }

    fun saveWorkerProfile(profile: WorkerProfile, isNewProfile: Boolean, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.saveProfile(profile, isNewProfile)
            _isActionBusy.value = false
            result.onSuccess {
                _actionMessage.value = "Worker profile saved securely."
                onSuccess()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to save profile."
            }
        }
    }

    fun saveApplication(
        existingAppId: String?,
        schemeId: String,
        schemeShortName: String,
        status: ApplicationStatus,
        channel: SubmissionChannel,
        referenceNumber: String,
        notes: String,
        appliedDateLabel: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.saveApplication(
                existingAppId, schemeId, schemeShortName, status, channel, referenceNumber, notes, appliedDateLabel
            )
            _isActionBusy.value = false
            result.onSuccess {
                _actionMessage.value = "$schemeShortName application updated (${status.name.replace('_', ' ')})."
                onSuccess()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not save application."
            }
        }
    }

    fun deleteApplication(applicationId: String) {
        viewModelScope.launch {
            repository.deleteApplication(applicationId).onSuccess {
                _actionMessage.value = "Application record removed."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to delete application."
            }
        }
    }

    fun toggleDocumentItem(item: DocumentChecklistItem, ready: Boolean, notes: String = item.notes) {
        viewModelScope.launch {
            repository.toggleOrUpdateDocument(item, ready, notes).onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not update checklist."
            }
        }
    }

    fun addReminder(title: String, schemeShortName: String, dueDateLabel: String, category: String) {
        viewModelScope.launch {
            repository.addReminder(title, schemeShortName, dueDateLabel, category).onSuccess {
                _actionMessage.value = "Reminder saved."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to save reminder."
            }
        }
    }

    fun toggleReminder(reminder: UserReminder) {
        viewModelScope.launch {
            repository.toggleReminder(reminder).onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to update reminder."
            }
        }
    }

    fun submitAssistanceRequest(
        schemeId: String,
        schemeShortName: String,
        issueSummary: String,
        onSuccess: () -> Unit = {}
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: WorkerProfile(
            userId = currentUserId,
            fullName = "Worker",
            state = "Karnataka",
            district = "Bengaluru Urban",
            preferredLanguage = selectedLanguage.value.code
        )
        viewModelScope.launch {
            _isActionBusy.value = true
            val result = repository.submitAssistanceRequest(profile, schemeId, schemeShortName, issueSummary)
            _isActionBusy.value = false
            result.onSuccess {
                _actionMessage.value = "Assistance request submitted. Track updates in Applications."
                onSuccess()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not submit request."
            }
        }
    }

    // --- AI Assistant ---

    fun sendAssistantQuestion(question: String) {
        val trimmed = question.trim()
        if (trimmed.isBlank() || _isChatStreaming.value) return

        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isFromUser = true,
            text = trimmed
        )
        val assistantMsgId = "a_${System.currentTimeMillis() + 1}"
        val priorHistory = _chatMessages.value.map { it.isFromUser to it.text }

        _chatMessages.value = _chatMessages.value + userMsg + ChatMessage(
            id = assistantMsgId,
            isFromUser = false,
            text = "",
            isStreaming = true
        )
        _isChatStreaming.value = true
        _chatError.value = null

        val profile = (profileState.value as? UiState.Success)?.data
        val schemes = (schemesState.value as? UiState.Success)?.data ?: DefaultSchemesCatalog.defaultSchemes

        viewModelScope.launch {
            try {
                assistantRepository.streamAnswer(
                    userQuestion = trimmed,
                    language = selectedLanguage.value,
                    profile = profile,
                    schemes = schemes,
                    recentHistory = priorHistory
                ).collect { partialText ->
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == assistantMsgId) msg.copy(text = partialText, isStreaming = true) else msg
                    }
                }
                _chatMessages.value = _chatMessages.value.map { msg ->
                    if (msg.id == assistantMsgId) msg.copy(isStreaming = false) else msg
                }
            } catch (e: TimeoutCancellationException) {
                _chatError.value = "Assistant response timed out after 60 seconds. Please try again."
                _chatMessages.value = _chatMessages.value.filterNot { it.id == assistantMsgId && it.text.isBlank() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Assistant stream failed", e)
                _chatError.value = e.localizedMessage ?: "Failed to connect to Scheme AI Assistant."
                _chatMessages.value = _chatMessages.value.filterNot { it.id == assistantMsgId && it.text.isBlank() }
            } finally {
                _isChatStreaming.value = false
            }
        }
    }

    fun clearChatError() {
        _chatError.value = null
    }

    // --- Location Services ---

    @SuppressLint("MissingPermission")
    fun detectDeviceLocation(context: Context) {
        val client = LocationServices.getFusedLocationProviderClient(context)
        _locationLabel.value = "Detecting GPS location..."
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    _userLocation.value = loc.latitude to loc.longitude
                    _locationLabel.value = "GPS active (${String.format("%.2f", loc.latitude)}, ${String.format("%.2f", loc.longitude)})"
                } else {
                    client.lastLocation.addOnSuccessListener { lastLoc ->
                        if (lastLoc != null) {
                            _userLocation.value = lastLoc.latitude to lastLoc.longitude
                            _locationLabel.value = "Using last known GPS location"
                        } else {
                            _locationLabel.value = "GPS unavailable — showing centres by State/District"
                        }
                    }
                }
            }
            .addOnFailureListener {
                _locationLabel.value = "Could not read GPS — showing centres by State/District"
            }
    }

    fun distanceKm(centre: AssistanceCentre): Double? {
        val coords = _userLocation.value ?: return null
        val results = FloatArray(1)
        Location.distanceBetween(coords.first, coords.second, centre.latitude, centre.longitude, results)
        return (results[0] / 1000.0)
    }

    // --- Admin Actions ---

    fun seedDefaultSchemesAdmin() {
        viewModelScope.launch {
            _isActionBusy.value = true
            repository.seedOfficialSchemesAndAnnouncementsAdmin().onSuccess {
                _actionMessage.value = "Official 6-scheme catalog & announcements synced to Firestore."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to sync catalog."
            }
            _isActionBusy.value = false
        }
    }

    fun saveSchemeAdmin(scheme: GovernmentScheme, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isActionBusy.value = true
            repository.saveSchemeAdmin(scheme).onSuccess {
                _actionMessage.value = "Scheme '${scheme.shortName}' saved."
                onSuccess()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to save scheme."
            }
            _isActionBusy.value = false
        }
    }

    fun publishAnnouncementAdmin(title: String, body: String, schemeShortName: String, dateLabel: String) {
        viewModelScope.launch {
            _isActionBusy.value = true
            repository.publishAnnouncementAdmin(title, body, schemeShortName, dateLabel).onSuccess {
                _actionMessage.value = "Announcement published."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to publish announcement."
            }
            _isActionBusy.value = false
        }
    }

    fun deleteAnnouncementAdmin(id: String) {
        viewModelScope.launch {
            repository.deleteAnnouncementAdmin(id).onSuccess {
                _actionMessage.value = "Announcement removed."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to delete announcement."
            }
        }
    }

    fun updateAssistanceRequestAdmin(requestId: String, status: AssistanceStatus, adminNote: String) {
        viewModelScope.launch {
            repository.updateAssistanceRequestAdmin(requestId, status, adminNote).onSuccess {
                _actionMessage.value = "Assistance request marked ${status.name}."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to update request."
            }
        }
    }
}
