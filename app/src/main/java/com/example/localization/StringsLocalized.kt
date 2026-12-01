package com.example.localization

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.ApplicationStatus
import com.example.data.model.EligibilityStatus
import com.example.data.model.SchemeCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.languageDataStore by preferencesDataStore(name = "shram_suraksha_prefs")

class LanguagePreferenceStore(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("selected_language")

    val languageFlow: Flow<AppLanguage> = context.languageDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[keyLanguage] ?: "en")
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.languageDataStore.edit { prefs ->
            prefs[keyLanguage] = language.code
        }
    }
}

data class LocalizedStrings(
    val appTitle: String,
    val tagline: String,
    val signInWithGoogle: String,
    val privacyPromise: String,
    val tabHome: String,
    val tabSchemes: String,
    val tabEligibility: String,
    val tabApplications: String,
    val tabProfile: String,
    val welcomePrefix: String,
    val checkMyEligibility: String,
    val discoverSchemes: String,
    val myApplications: String,
    val documentChecklist: String,
    val aiAssistant: String,
    val nearbyCentres: String,
    val adminDashboard: String,
    val listenAloud: String,
    val stopListening: String,
    val voiceNavHint: String,
    val eligibleLabel: String,
    val possiblyEligibleLabel: String,
    val notEligibleLabel: String,
    val disclaimerShort: String,
    val manualTrackingNotice: String,
    val categoryAll: String,
    val categoryPension: String,
    val categoryAccident: String,
    val categoryLife: String,
    val categoryHealth: String,
    val categoryWelfare: String,
    val startGuidedEnrolment: String,
    val openOfficialPortal: String,
    val requestCscHelp: String,
    val saveApplication: String,
    val sourceLabel: String,
    val updatedLabel: String,
    val remindersAndAlerts: String,
    val signOutLabel: String
)

object StringsLocalized {
    fun get(language: AppLanguage): LocalizedStrings = when (language) {
        AppLanguage.ENGLISH -> LocalizedStrings(
            appTitle = "Shram Suraksha",
            tagline = "Government Insurance & Pension Companion for Workers",
            signInWithGoogle = "Sign in with Google",
            privacyPromise = "Data Minimisation: We never store your Aadhaar number or bank account digits.",
            tabHome = "Home",
            tabSchemes = "Schemes",
            tabEligibility = "Eligibility",
            tabApplications = "Applications",
            tabProfile = "Profile",
            welcomePrefix = "Namaste",
            checkMyEligibility = "Check My Eligibility",
            discoverSchemes = "Discover Schemes",
            myApplications = "My Applications",
            documentChecklist = "Document Checklist",
            aiAssistant = "Scheme AI Guide",
            nearbyCentres = "Nearby CSC & Help Centres",
            adminDashboard = "Admin Portal",
            listenAloud = "Listen",
            stopListening = "Stop Audio",
            voiceNavHint = "Voice Navigate",
            eligibleLabel = "Eligible",
            possiblyEligibleLabel = "Possibly Eligible (Verify)",
            notEligibleLabel = "Not Eligible",
            disclaimerShort = "Disclaimer: Final eligibility and enrolment approval are decided solely by the respective government department or authorised institution.",
            manualTrackingNotice = "Manual Tracking: Record your official portal or CSC reference number here. No direct government API submission is claimed.",
            categoryAll = "All",
            categoryPension = "Pension",
            categoryAccident = "Accident",
            categoryLife = "Life",
            categoryHealth = "Health",
            categoryWelfare = "Welfare",
            startGuidedEnrolment = "Start Guided Enrolment",
            openOfficialPortal = "Open Official Govt Portal",
            requestCscHelp = "Request Assistance",
            saveApplication = "Save & Track Application",
            sourceLabel = "Source",
            updatedLabel = "Rules Updated",
            remindersAndAlerts = "Alerts & Reminders",
            signOutLabel = "Sign Out"
        )

        AppLanguage.KANNADA -> LocalizedStrings(
            appTitle = "ಶ್ರಮ ಸುರಕ್ಷಾ",
            tagline = "ಕಾರ್ಮಿಕರಿಗಾಗಿ ಸರ್ಕಾರಿ ವಿಮೆ ಮತ್ತು ಪಿಂಚಣಿ ಮಾರ್ಗದರ್ಶಿ",
            signInWithGoogle = "Google ಮೂಲಕ ಸೈನ್ ಇನ್ ಮಾಡಿ",
            privacyPromise = "ಗೌಪ್ಯತೆ ಭರವಸೆ: ನಿಮ್ಮ ಆಧಾರ್ ಸಂಖ್ಯೆ ಅಥವಾ ಬ್ಯಾಂಕ್ ಖಾತೆ ಸಂಖ್ಯೆಯನ್ನು ನಾವು ಸಂಗ್ರಹಿಸುವುದಿಲ್ಲ.",
            tabHome = "ಮುಖಪುಟ",
            tabSchemes = "ಯೋಜನೆಗಳು",
            tabEligibility = "ಅರ್ಹತೆ",
            tabApplications = "ಅರ್ಜಿಗಳು",
            tabProfile = "ಪ್ರೊಫೈಲ್",
            welcomePrefix = "ನಮಸ್ಕಾರ",
            checkMyEligibility = "ನನ್ನ ಅರ್ಹತೆ ಪರಿಶೀಲಿಸಿ",
            discoverSchemes = "ಸರ್ಕಾರಿ ಯೋಜನೆಗಳು",
            myApplications = "ನನ್ನ ಅರ್ಜಿಗಳು",
            documentChecklist = "ದಾಖಲೆ ಪಟ್ಟಿ",
            aiAssistant = "AI ಯೋಜನೆ ಸಹಾಯಕ",
            nearbyCentres = "ಹತ್ತಿರದ CSC ಕೇಂದ್ರಗಳು",
            adminDashboard = "ನಿರ್ವಾಹಕ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್",
            listenAloud = "ಕೇಳಿ",
            stopListening = "ನಿಲ್ಲಿಸಿ",
            voiceNavHint = "ಧ್ವನಿ ನ್ಯಾವಿಗೇಶನ್",
            eligibleLabel = "ಅರ್ಹರು",
            possiblyEligibleLabel = "ಪರಿಶೀಲನೆ ಅಗತ್ಯ",
            notEligibleLabel = "ಅರ್ಹರಲ್ಲ",
            disclaimerShort = "ಸೂಚನೆ: ಅಂತಿಮ ಅರ್ಹತೆ ಮತ್ತು ನೋಂದಣಿ ಅನುಮೋದನೆಯನ್ನು ಸಂಬಂಧಿತ ಸರ್ಕಾರಿ ಇಲಾಖೆ ಅಥವಾ ಅಧಿಕೃತ ಸಂಸ್ಥೆಯೇ ನಿರ್ಧರಿಸುತ್ತದೆ.",
            manualTrackingNotice = "ಹಸ್ತಚಾಲಿತ ಟ್ರ್ಯಾಕಿಂಗ್: ಅಧಿಕೃತ ಪೋರ್ಟಲ್ ಅಥವಾ CSC ರೆಫರೆನ್ಸ್ ಸಂಖ್ಯೆಯನ್ನು ಇಲ್ಲಿ ದಾಖಲಿಸಿ.",
            categoryAll = "ಎಲ್ಲಾ",
            categoryPension = "ಪಿಂಚಣಿ",
            categoryAccident = "ಅಪಘಾತ ವಿಮೆ",
            categoryLife = "ಜೀವ ವಿಮೆ",
            categoryHealth = "ಆರೋಗ್ಯ",
            categoryWelfare = "ಕಾರ್ಮಿಕ ಕಲ್ಯಾಣ",
            startGuidedEnrolment = "ನೋಂದಣಿ ಮಾರ್ಗದರ್ಶಿ ಪ್ರಾರಂಭಿಸಿ",
            openOfficialPortal = "ಅಧಿಕೃತ ಸರ್ಕಾರಿ ವೆಬ್‌ಸೈಟ್ ತೆರೆಯಿರಿ",
            requestCscHelp = "ಸಹಾಯ ವಿನಂತಿಸಿ",
            saveApplication = "ಅರ್ಜಿ ಉಳಿಸಿ ಮತ್ತು ಟ್ರ್ಯಾಕ್ ಮಾಡಿ",
            sourceLabel = "ಮೂಲ",
            updatedLabel = "ನವೀಕರಿಸಿದ ದಿನಾಂಕ",
            remindersAndAlerts = "ಸೂಚನೆಗಳು ಮತ್ತು ಜ್ಞಾಪನೆಗಳು",
            signOutLabel = "ಸೈನ್ ಔಟ್"
        )

        AppLanguage.HINDI -> LocalizedStrings(
            appTitle = "श्रम सुरक्षा",
            tagline = "असंगठित श्रमिकों के लिए सरकारी बीमा और पेंशन साथी",
            signInWithGoogle = "Google से साइन इन करें",
            privacyPromise = "डेटा सुरक्षा: हम आपका आधार नंबर या बैंक खाता नंबर कभी सेव नहीं करते।",
            tabHome = "होम",
            tabSchemes = "योजनाएं",
            tabEligibility = "पात्रता",
            tabApplications = "आवेदन",
            tabProfile = "प्रोफ़ाइल",
            welcomePrefix = "नमस्ते",
            checkMyEligibility = "अपनी पात्रता जांचें",
            discoverSchemes = "सरकारी योजनाएं देखें",
            myApplications = "मेरे आवेदन",
            documentChecklist = "दस्तावेज़ सूची",
            aiAssistant = "AI योजना सहायक",
            nearbyCentres = "नज़दीकी CSC केंद्र",
            adminDashboard = "एडमिन डैशबोर्ड",
            listenAloud = "सुनें",
            stopListening = "रोकें",
            voiceNavHint = "बोलकर खोलें",
            eligibleLabel = "पात्र",
            possiblyEligibleLabel = "सत्यापन आवश्यक",
            notEligibleLabel = "पात्र नहीं",
            disclaimerShort = "अस्वीकरण: अंतिम पात्रता और नामांकन स्वीकृति संबंधित सरकारी विभाग या अधिकृत संस्थान द्वारा तय की जाती है।",
            manualTrackingNotice = "मैनुअल ट्रैकिंग: यहां अपना आधिकारिक पोर्टल या CSC संदर्भ नंबर दर्ज करें।",
            categoryAll = "सभी",
            categoryPension = "पेंशन",
            categoryAccident = "दुर्घटना बीमा",
            categoryLife = "जीवन बीमा",
            categoryHealth = "स्वास्थ्य",
            categoryWelfare = "श्रमिक कल्याण",
            startGuidedEnrolment = "आवेदन मार्गदर्शन शुरू करें",
            openOfficialPortal = "आधिकारिक सरकारी पोर्टल खोलें",
            requestCscHelp = "सहायता का अनुरोध करें",
            saveApplication = "आवेदन सेव और ट्रैक करें",
            sourceLabel = "स्रोत",
            updatedLabel = "नियम अपडेट",
            remindersAndAlerts = "सूचनाएं और रिमाइंडर",
            signOutLabel = "साइन आउट"
        )
    }

    fun categoryLabel(category: SchemeCategory, language: AppLanguage): String {
        val s = get(language)
        return when (category) {
            SchemeCategory.PENSION -> s.categoryPension
            SchemeCategory.ACCIDENT_INSURANCE -> s.categoryAccident
            SchemeCategory.LIFE_INSURANCE -> s.categoryLife
            SchemeCategory.HEALTH_INSURANCE -> s.categoryHealth
            SchemeCategory.WORKER_WELFARE -> s.categoryWelfare
        }
    }

    fun eligibilityLabel(status: EligibilityStatus, language: AppLanguage): String {
        val s = get(language)
        return when (status) {
            EligibilityStatus.ELIGIBLE -> s.eligibleLabel
            EligibilityStatus.POSSIBLY_ELIGIBLE -> s.possiblyEligibleLabel
            EligibilityStatus.NOT_ELIGIBLE -> s.notEligibleLabel
        }
    }

    fun applicationStatusLabel(status: ApplicationStatus, language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> when (status) {
            ApplicationStatus.NOT_STARTED -> "Not Started"
            ApplicationStatus.APPLICATION_INITIATED -> "Application Initiated"
            ApplicationStatus.SUBMITTED -> "Submitted"
            ApplicationStatus.UNDER_VERIFICATION -> "Under Verification"
            ApplicationStatus.APPROVED -> "Approved"
            ApplicationStatus.REJECTED -> "Rejected"
        }
        AppLanguage.KANNADA -> when (status) {
            ApplicationStatus.NOT_STARTED -> "ಪ್ರಾರಂಭವಾಗಿಲ್ಲ"
            ApplicationStatus.APPLICATION_INITIATED -> "ಅರ್ಜಿ ಪ್ರಾರಂಭಿಸಲಾಗಿದೆ"
            ApplicationStatus.SUBMITTED -> "ಸಲ್ಲಿಸಲಾಗಿದೆ"
            ApplicationStatus.UNDER_VERIFICATION -> "ಪರಿಶೀಲನೆಯಲ್ಲಿದೆ"
            ApplicationStatus.APPROVED -> "ಅನುಮೋದಿಸಲಾಗಿದೆ"
            ApplicationStatus.REJECTED -> "ತಿರಸ್ಕರಿಸಲಾಗಿದೆ"
        }
        AppLanguage.HINDI -> when (status) {
            ApplicationStatus.NOT_STARTED -> "शुरू नहीं हुआ"
            ApplicationStatus.APPLICATION_INITIATED -> "आवेदन शुरू"
            ApplicationStatus.SUBMITTED -> "जमा किया गया"
            ApplicationStatus.UNDER_VERIFICATION -> "सत्यापन में"
            ApplicationStatus.APPROVED -> "स्वीकृत"
            ApplicationStatus.REJECTED -> "अस्वीकृत"
        }
    }
}
