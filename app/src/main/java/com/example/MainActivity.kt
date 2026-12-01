package com.example

import android.app.Activity
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.catalog.DefaultSchemesCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.GovernmentScheme
import com.example.data.model.UiState
import com.example.data.repository.SchemeAssistantRepository
import com.example.data.repository.ShramRepository
import com.example.firebase.configureAppCheck
import com.example.localization.LanguagePreferenceStore
import com.example.localization.StringsLocalized
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.ApplicationsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.EligibilityScreen
import com.example.ui.screens.GuidedEnrolmentSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NearbyCentresScreen
import com.example.ui.screens.NotificationsAndRemindersSheet
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.SchemeDetailScreen
import com.example.ui.screens.SchemesScreen
import com.example.ui.theme.CivicBlue
import com.example.ui.theme.ShramSurakshaTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.voice.VoiceAssistantManager
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val SCHEMES = "schemes"
    const val ELIGIBILITY = "eligibility"
    const val APPLICATIONS = "applications"
    const val PROFILE = "profile"
    const val SCHEME_DETAIL = "scheme_detail/{schemeId}"
    const val ASSISTANT = "assistant"
    const val CENTRES = "centres"
    const val ADMIN = "admin"

    fun schemeDetail(schemeId: String) = "scheme_detail/$schemeId"
}

private data class BottomTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory Step 1: Configure Firebase App Check with launch intent before Compose or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            ShramSurakshaTheme {
                ShramSurakshaRoot()
            }
        }
    }
}

@Composable
fun ShramSurakshaRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val languageStore = remember { LanguagePreferenceStore(context.applicationContext) }
    val preAuthLanguage by languageStore.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.ENGLISH)

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            selectedLanguage = preAuthLanguage,
            onLanguageSelected = { lang -> scope.launch { languageStore.setLanguage(lang) } },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: MainViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        MainViewModel(
                            repository = ShramRepository(db),
                            assistantRepository = SchemeAssistantRepository(),
                            languageStore = LanguagePreferenceStore(app),
                            currentUserId = uid
                        )
                    }
                }
            )
            AuthenticatedAppShell(
                uid = uid,
                userDisplayName = user.displayName ?: "",
                userEmail = user.email,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(
    uid: String,
    userDisplayName: String,
    userEmail: String?,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val voiceManager = remember { VoiceAssistantManager(context) }
    DisposableEffect(Unit) {
        onDispose { voiceManager.shutdown() }
    }

    val isSpeaking by voiceManager.isSpeaking.collectAsStateWithLifecycle()
    val language by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val schemesState by viewModel.schemesState.collectAsStateWithLifecycle()
    val appsState by viewModel.applicationsState.collectAsStateWithLifecycle()
    val docsState by viewModel.documentsState.collectAsStateWithLifecycle()
    val remindersState by viewModel.remindersState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val myRequestsState by viewModel.myAssistanceRequestsState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val adminSchemes by viewModel.adminAllSchemes.collectAsStateWithLifecycle()
    val adminRequests by viewModel.adminAllRequests.collectAsStateWithLifecycle()
    val checkerInput by viewModel.activeCheckerInput.collectAsStateWithLifecycle()
    val evaluations by viewModel.eligibilityResults.collectAsStateWithLifecycle()
    val generatedOtp by viewModel.generatedOtp.collectAsStateWithLifecycle()
    val isBusy by viewModel.isActionBusy.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatStreaming by viewModel.isChatStreaming.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val userLocation by viewModel.userLocation.collectAsStateWithLifecycle()
    val locationLabel by viewModel.locationLabel.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearActionMessage()
        }
    }

    when (val pState = profileState) {
        UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CivicBlue)
            }
        }

        is UiState.Error -> {
            ProfileSetupScreen(
                userId = uid,
                defaultName = userDisplayName,
                selectedLanguage = language,
                generatedOtp = generatedOtp,
                isBusy = isBusy,
                onGenerateOtp = { viewModel.generateOtpCode(it) },
                onLanguageSelected = { viewModel.setLanguage(it) },
                onSaveProfile = { profile -> viewModel.saveWorkerProfile(profile, isNewProfile = true) }
            )
        }

        is UiState.Success -> {
            val profile = pState.data
            if (profile == null) {
                ProfileSetupScreen(
                    userId = uid,
                    defaultName = userDisplayName,
                    selectedLanguage = language,
                    generatedOtp = generatedOtp,
                    isBusy = isBusy,
                    onGenerateOtp = { viewModel.generateOtpCode(it) },
                    onLanguageSelected = { viewModel.setLanguage(it) },
                    onSaveProfile = { newProfile -> viewModel.saveWorkerProfile(newProfile, isNewProfile = true) }
                )
            } else {
                val navController = rememberNavController()
                val backStack by navController.currentBackStackEntryAsState()
                val currentRoute = backStack?.destination?.route

                val strings = StringsLocalized.get(language)
                val schemes = (schemesState as? UiState.Success)?.data ?: DefaultSchemesCatalog.defaultSchemes
                val applications = (appsState as? UiState.Success)?.data ?: emptyList()
                val documents = (docsState as? UiState.Success)?.data ?: DefaultSchemesCatalog.defaultDocuments
                val reminders = (remindersState as? UiState.Success)?.data ?: DefaultSchemesCatalog.defaultReminders
                val announcements = (announcementsState as? UiState.Success)?.data ?: DefaultSchemesCatalog.defaultAnnouncements
                val myRequests = (myRequestsState as? UiState.Success)?.data ?: emptyList()

                var appsInitialSubTab by remember { mutableIntStateOf(0) }
                var schemesSearchQuery by remember { mutableStateOf("") }
                var enrolmentSheetScheme by remember { mutableStateOf<GovernmentScheme?>(null) }
                var showNotificationsSheet by remember { mutableStateOf(false) }
                var speechCallback by remember { mutableStateOf<((String) -> Unit)?>(null) }

                val speechLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == Activity.RESULT_OK) {
                        val spoken = result.data
                            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                            ?.firstOrNull()
                            .orEmpty()
                        if (spoken.isNotBlank()) {
                            val customHandler = speechCallback
                            if (customHandler != null) {
                                customHandler(spoken)
                            } else {
                                val target = VoiceAssistantManager.resolveVoiceNavigationRoute(spoken)
                                if (target != null) {
                                    navController.navigate(target) {
                                        launchSingleTop = true
                                    }
                                } else {
                                    schemesSearchQuery = spoken
                                    navController.navigate(Routes.SCHEMES) { launchSingleTop = true }
                                }
                            }
                        }
                    }
                    speechCallback = null
                }

                fun launchSpeech(onResult: ((String) -> Unit)? = null) {
                    speechCallback = onResult
                    runCatching {
                        val intent = VoiceAssistantManager.createSpeechIntent(
                            language,
                            "Speak a command or scheme name"
                        )
                        speechLauncher.launch(intent)
                    }
                }

                val bottomTabs = listOf(
                    BottomTabItem(Routes.HOME, strings.tabHome, Icons.Default.Home, "nav_home"),
                    BottomTabItem(Routes.SCHEMES, strings.tabSchemes, Icons.Default.Policy, "nav_schemes"),
                    BottomTabItem(Routes.ELIGIBILITY, strings.tabEligibility, Icons.AutoMirrored.Filled.FactCheck, "nav_eligibility"),
                    BottomTabItem(Routes.APPLICATIONS, strings.tabApplications, Icons.AutoMirrored.Filled.Assignment, "nav_applications"),
                    BottomTabItem(Routes.PROFILE, strings.tabProfile, Icons.Default.Person, "nav_profile")
                )

                val showTopLevelNav = currentRoute in bottomTabs.map { it.route }

                fun navigateTab(route: String) {
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 600.dp

                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            if (showTopLevelNav && !useNavRail) {
                                NavigationBar(containerColor = Color.White) {
                                    bottomTabs.forEach { tab ->
                                        NavigationBarItem(
                                            selected = currentRoute == tab.route,
                                            onClick = {
                                                if (tab.route == Routes.APPLICATIONS) appsInitialSubTab = 0
                                                navigateTab(tab.route)
                                            },
                                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                                            label = { Text(tab.label, maxLines = 1) },
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (showTopLevelNav && useNavRail) {
                                NavigationRail(containerColor = Color.White) {
                                    bottomTabs.forEach { tab ->
                                        NavigationRailItem(
                                            selected = currentRoute == tab.route,
                                            onClick = {
                                                if (tab.route == Routes.APPLICATIONS) appsInitialSubTab = 0
                                                navigateTab(tab.route)
                                            },
                                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                                            label = { Text(tab.label, maxLines = 1) },
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }

                            NavHost(
                                navController = navController,
                                startDestination = Routes.HOME,
                                modifier = Modifier.weight(1f)
                            ) {
                                composable(Routes.HOME) {
                                    val readyDocs = documents.count { it.ready }
                                    val pendingAlerts = reminders.count { !it.completed } + announcements.size
                                    HomeScreen(
                                        profile = profile,
                                        language = language,
                                        evaluations = evaluations,
                                        applicationsCount = applications.size,
                                        readyDocsCount = readyDocs,
                                        totalDocsCount = documents.size,
                                        pendingAlertsCount = pendingAlerts,
                                        isAdmin = isAdmin,
                                        isSpeaking = isSpeaking,
                                        onListenSummary = {
                                            if (isSpeaking) {
                                                voiceManager.stop()
                                            } else {
                                                val eligibleNames = evaluations
                                                    .filter { it.status == com.example.data.model.EligibilityStatus.ELIGIBLE }
                                                    .joinToString(", ") { it.scheme.shortName }
                                                voiceManager.speak(
                                                    "${strings.welcomePrefix} ${profile.fullName}. You are eligible for $eligibleNames. Tap Check My Eligibility or Discover Schemes to continue.",
                                                    language
                                                )
                                            }
                                        },
                                        onVoiceNavClick = { launchSpeech(null) },
                                        onOpenNotifications = { showNotificationsSheet = true },
                                        onNavigateEligibility = { navigateTab(Routes.ELIGIBILITY) },
                                        onNavigateSchemes = { navigateTab(Routes.SCHEMES) },
                                        onNavigateApplications = {
                                            appsInitialSubTab = 0
                                            navigateTab(Routes.APPLICATIONS)
                                        },
                                        onNavigateChecklist = {
                                            appsInitialSubTab = 1
                                            navigateTab(Routes.APPLICATIONS)
                                        },
                                        onNavigateAssistant = { navController.navigate(Routes.ASSISTANT) },
                                        onNavigateNearbyCentres = { navController.navigate(Routes.CENTRES) },
                                        onNavigateAdmin = { navController.navigate(Routes.ADMIN) }
                                    )
                                }

                                composable(Routes.SCHEMES) {
                                    SchemesScreen(
                                        schemes = schemes,
                                        evaluations = evaluations,
                                        language = language,
                                        searchQuery = schemesSearchQuery,
                                        onSearchQueryChange = { schemesSearchQuery = it },
                                        onVoiceSearchClick = {
                                            launchSpeech { spoken -> schemesSearchQuery = spoken }
                                        },
                                        onSchemeClick = { schemeId ->
                                            navController.navigate(Routes.schemeDetail(schemeId))
                                        }
                                    )
                                }

                                composable(
                                    route = Routes.SCHEME_DETAIL,
                                    arguments = listOf(navArgument("schemeId") { type = NavType.StringType })
                                ) { entry ->
                                    val schemeId = entry.arguments?.getString("schemeId") ?: ""
                                    val scheme = schemes.find { it.id == schemeId } ?: schemes.first()
                                    val eval = evaluations.find { it.scheme.id == scheme.id }
                                    SchemeDetailScreen(
                                        scheme = scheme,
                                        evaluation = eval,
                                        language = language,
                                        isSpeaking = isSpeaking,
                                        onListenAloud = { text ->
                                            if (isSpeaking) voiceManager.stop() else voiceManager.speak(text, language)
                                        },
                                        onBack = { navController.popBackStack() },
                                        onStartGuidedEnrolment = { enrolmentSheetScheme = it },
                                        onSubmitAssistanceRequest = { sId, sName, issue ->
                                            viewModel.submitAssistanceRequest(sId, sName, issue)
                                        }
                                    )
                                }

                                composable(Routes.ELIGIBILITY) {
                                    EligibilityScreen(
                                        currentInput = checkerInput,
                                        evaluations = evaluations,
                                        language = language,
                                        isSpeaking = isSpeaking,
                                        onListenResults = { summary ->
                                            if (isSpeaking) voiceManager.stop() else voiceManager.speak(summary, language)
                                        },
                                        onEvaluateInput = { viewModel.updateCheckerInput(it) },
                                        onResetToProfile = { viewModel.resetCheckerToProfile() },
                                        onOpenSchemeDetail = { id -> navController.navigate(Routes.schemeDetail(id)) },
                                        onStartEnrolment = { enrolmentSheetScheme = it }
                                    )
                                }

                                composable(Routes.APPLICATIONS) {
                                    ApplicationsScreen(
                                        applications = applications,
                                        documents = documents,
                                        assistanceRequests = myRequests,
                                        schemes = schemes,
                                        language = language,
                                        initialSubTab = appsInitialSubTab,
                                        onSaveApplication = { appId, sId, sName, status, ch, ref, notes, date ->
                                            viewModel.saveApplication(appId, sId, sName, status, ch, ref, notes, date)
                                        },
                                        onDeleteApplication = { viewModel.deleteApplication(it) },
                                        onToggleDocument = { item, ready, notes ->
                                            viewModel.toggleDocumentItem(item, ready, notes)
                                        },
                                        onOpenEnrolmentForScheme = { enrolmentSheetScheme = it }
                                    )
                                }

                                composable(Routes.PROFILE) {
                                    ProfileScreen(
                                        profile = profile,
                                        userEmail = userEmail,
                                        language = language,
                                        isAdmin = isAdmin,
                                        isBusy = isBusy,
                                        onLanguageSelected = { viewModel.setLanguage(it) },
                                        onSaveProfile = { updated ->
                                            viewModel.saveWorkerProfile(updated, isNewProfile = false)
                                        },
                                        onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                                        onSignOutComplete = {}
                                    )
                                }

                                composable(Routes.ASSISTANT) {
                                    AiAssistantScreen(
                                        messages = chatMessages,
                                        isStreaming = isChatStreaming,
                                        errorText = chatError,
                                        language = language,
                                        onBack = { navController.popBackStack() },
                                        onSendQuestion = { viewModel.sendAssistantQuestion(it) },
                                        onVoiceInputClick = { callback -> launchSpeech(callback) },
                                        onSpeakMessage = { msg ->
                                            if (isSpeaking) voiceManager.stop() else voiceManager.speak(msg, language)
                                        },
                                        onDismissError = { viewModel.clearChatError() }
                                    )
                                }

                                composable(Routes.CENTRES) {
                                    NearbyCentresScreen(
                                        defaultState = profile.state,
                                        defaultDistrict = profile.district,
                                        userLocation = userLocation,
                                        locationLabel = locationLabel,
                                        distanceProvider = { viewModel.distanceKm(it) },
                                        onDetectLocation = { viewModel.detectDeviceLocation(context) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }

                                composable(Routes.ADMIN) {
                                    AdminDashboardScreen(
                                        allSchemes = adminSchemes,
                                        announcements = announcements,
                                        allAssistanceRequests = adminRequests,
                                        myApplications = applications,
                                        isBusy = isBusy,
                                        onBack = { navController.popBackStack() },
                                        onSeedOfficialCatalog = { viewModel.seedDefaultSchemesAdmin() },
                                        onSaveScheme = { viewModel.saveSchemeAdmin(it) },
                                        onPublishAnnouncement = { t, b, s, d ->
                                            viewModel.publishAnnouncementAdmin(t, b, s, d)
                                        },
                                        onDeleteAnnouncement = { viewModel.deleteAnnouncementAdmin(it) },
                                        onUpdateAssistanceRequest = { id, status, note ->
                                            viewModel.updateAssistanceRequestAdmin(id, status, note)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (enrolmentSheetScheme != null) {
                        GuidedEnrolmentSheet(
                            scheme = enrolmentSheetScheme!!,
                            allSchemes = schemes,
                            existingApp = null,
                            allowSchemeSwitch = false,
                            language = language,
                            onDismiss = { enrolmentSheetScheme = null },
                            onSave = { sId, sName, status, ch, ref, notes, date ->
                                viewModel.saveApplication(null, sId, sName, status, ch, ref, notes, date) {
                                    enrolmentSheetScheme = null
                                    appsInitialSubTab = 0
                                    navigateTab(Routes.APPLICATIONS)
                                }
                            }
                        )
                    }

                    if (showNotificationsSheet) {
                        NotificationsAndRemindersSheet(
                            announcements = announcements,
                            reminders = reminders,
                            onToggleReminder = { viewModel.toggleReminder(it) },
                            onAddReminder = { t, s, d, c -> viewModel.addReminder(t, s, d, c) },
                            onDismiss = { showNotificationsSheet = false }
                        )
                    }
                }
            }
        }
    }
}
