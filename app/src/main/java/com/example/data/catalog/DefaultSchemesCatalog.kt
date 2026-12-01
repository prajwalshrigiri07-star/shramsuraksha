package com.example.data.catalog

import com.example.data.model.Announcement
import com.example.data.model.AssistanceCentre
import com.example.data.model.DocumentChecklistItem
import com.example.data.model.GovernmentScheme
import com.example.data.model.ReminderCategory
import com.example.data.model.SchemeCategory
import com.example.data.model.UserReminder

object DefaultSchemesCatalog {

    val workerOccupations: List<String> = listOf(
        "Construction Labourer",
        "Agricultural Worker",
        "Street Vendor",
        "Domestic Worker",
        "Auto / Cab Driver",
        "Daily-Wage Labourer",
        "Fisherman",
        "Small Shop Worker",
        "Tailor / Artisan",
        "Self-Employed Worker"
    )

    val employmentTypes: List<String> = listOf(
        "Unorganised Sector",
        "Daily Wage",
        "Self-Employed",
        "Gig / Platform Worker",
        "Formal Salaried (EPFO/ESIC)"
    )

    val indianStatesAndDistricts: Map<String, List<String>> = linkedMapOf(
        "Karnataka" to listOf("Bengaluru Urban", "Mysuru", "Hubballi-Dharwad", "Mangaluru", "Belagavi", "Kalaburagi"),
        "Maharashtra" to listOf("Mumbai", "Pune", "Nagpur", "Nashik", "Thane"),
        "Delhi" to listOf("Central Delhi", "East Delhi", "South Delhi", "West Delhi"),
        "Tamil Nadu" to listOf("Chennai", "Coimbatore", "Madurai", "Tiruchirappalli"),
        "Uttar Pradesh" to listOf("Lucknow", "Varanasi", "Kanpur", "Prayagraj"),
        "Telangana" to listOf("Hyderabad", "Warangal", "Nizamabad"),
        "Rajasthan" to listOf("Jaipur", "Jodhpur", "Udaipur"),
        "West Bengal" to listOf("Kolkata", "Howrah", "Siliguri"),
        "Gujarat" to listOf("Ahmedabad", "Surat", "Vadodara"),
        "Bihar" to listOf("Patna", "Gaya", "Muzaffarpur")
    )

    val defaultSchemes: List<GovernmentScheme> = listOf(
        GovernmentScheme(
            id = "pm_sym",
            shortName = "PM-SYM",
            fullName = "Pradhan Mantri Shram Yogi Maandhan",
            category = SchemeCategory.PENSION.name,
            purpose = "Voluntary and contributory old-age pension scheme ensuring financial dignity for unorganised-sector workers after age 60.",
            benefitsSummary = "Assured minimum pension of ₹3,000/month after attaining age 60. If the subscriber passes away, the spouse receives 50% family pension (₹1,500/month).",
            premiumOrContribution = "₹55 to ₹200/month depending on entry age (matched 1:1 by the Central Government).",
            officialPortalUrl = "https://maandhan.in",
            sourceName = "Ministry of Labour & Employment, Govt. of India (maandhan.in)",
            lastUpdatedDate = "2026-10-15",
            active = true,
            minAge = 18L,
            maxAge = 40L,
            maxMonthlyIncomeInr = 15000L,
            requiresUnorganisedWorker = true,
            disqualifyIfIncomeTaxPayer = true,
            disqualifyIfExistingStatutoryCover = true,
            requiresAadhaar = true,
            requiresBankAccount = true,
            requiresEShram = false,
            verificationNote = "",
            requiredDocuments = listOf(
                "Aadhaar Card (linked with mobile number)",
                "Savings Bank / Jan Dhan Account Passbook with IFSC",
                "Active Mobile Number for OTP & SMS mandate",
                "e-Shram UAN Card (optional, speeds up CSC verification)"
            ),
            applicationSteps = listOf(
                "Keep your Aadhaar Card, Savings Bank Passbook, and active mobile phone ready.",
                "Visit the nearest Common Service Centre (CSC) or open maandhan.in.",
                "Complete Aadhaar e-KYC and enter your bank account & nominee details.",
                "Pay the first monthly contribution (₹55–₹200) and authorise auto-debit mandate.",
                "Download your Shram Yogi Pension Card and save the enrolment reference number here."
            )
        ),
        GovernmentScheme(
            id = "pmsby",
            shortName = "PMSBY",
            fullName = "Pradhan Mantri Suraksha Bima Yojana",
            category = SchemeCategory.ACCIDENT_INSURANCE.name,
            purpose = "Affordable one-year renewable personal accident insurance scheme providing protection against accidental death and disability.",
            benefitsSummary = "₹2,00,000 cover on accidental death or total permanent disability; ₹1,00,000 cover on partial permanent disability (loss of one eye/limb).",
            premiumOrContribution = "₹20/year (auto-debited annually from your linked bank or post office account).",
            officialPortalUrl = "https://jansuraksha.gov.in",
            sourceName = "Dept. of Financial Services, Ministry of Finance (jansuraksha.gov.in)",
            lastUpdatedDate = "2026-10-15",
            active = true,
            minAge = 18L,
            maxAge = 70L,
            maxMonthlyIncomeInr = -1L,
            requiresUnorganisedWorker = false,
            disqualifyIfIncomeTaxPayer = false,
            disqualifyIfExistingStatutoryCover = false,
            requiresAadhaar = true,
            requiresBankAccount = true,
            requiresEShram = false,
            verificationNote = "",
            requiredDocuments = listOf(
                "Savings Bank or Post Office Account (with Aadhaar KYC)",
                "Aadhaar Card",
                "Active Mobile Number",
                "Nominee Name & Relationship Details"
            ),
            applicationSteps = listOf(
                "Confirm your Savings Bank or Jan Dhan account has at least ₹20 balance.",
                "Visit your bank branch, Bank Mitra (BC), or log in to your bank's net-banking/JanSamarth portal.",
                "Submit the PMSBY consent-cum-auto-debit form with nominee details.",
                "Ensure ₹20 annual renewal balance is maintained before May 31 each year.",
                "Record your bank acknowledgement/certificate number in Shram Suraksha."
            )
        ),
        GovernmentScheme(
            id = "pmjjby",
            shortName = "PMJJBY",
            fullName = "Pradhan Mantri Jeevan Jyoti Bima Yojana",
            category = SchemeCategory.LIFE_INSURANCE.name,
            purpose = "Low-cost one-year renewable life insurance scheme protecting workers' families against death due to any cause.",
            benefitsSummary = "₹2,00,000 life cover payable to the nominee upon death of the insured due to any cause (natural or accidental).",
            premiumOrContribution = "₹436/year (pro-rata premium applies depending on quarter of enrolment; auto-debited annually).",
            officialPortalUrl = "https://jansuraksha.gov.in",
            sourceName = "Dept. of Financial Services, Ministry of Finance (jansuraksha.gov.in)",
            lastUpdatedDate = "2026-10-15",
            active = true,
            minAge = 18L,
            maxAge = 50L,
            maxMonthlyIncomeInr = -1L,
            requiresUnorganisedWorker = false,
            disqualifyIfIncomeTaxPayer = false,
            disqualifyIfExistingStatutoryCover = false,
            requiresAadhaar = true,
            requiresBankAccount = true,
            requiresEShram = false,
            verificationNote = "Cover can be renewed up to age 55 if enrolled before completing age 50.",
            requiredDocuments = listOf(
                "Savings Bank or Post Office Account (Aadhaar seeded)",
                "Aadhaar Card",
                "Active Mobile Number",
                "Nominee Details"
            ),
            applicationSteps = listOf(
                "Check that your bank account is Aadhaar-seeded and has ₹436 balance (or pro-rata amount).",
                "Visit your bank branch, Bank Mitra, or jansuraksha.gov.in.",
                "Complete the PMJJBY enrolment & auto-debit consent form (30-day initial lien applies for non-accidental death).",
                "Save your policy acknowledgement number and set a May renewal reminder."
            )
        ),
        GovernmentScheme(
            id = "apy",
            shortName = "APY",
            fullName = "Atal Pension Yojana",
            category = SchemeCategory.PENSION.name,
            purpose = "Government-backed guaranteed pension scheme helping citizens build a steady monthly retirement income from age 60.",
            benefitsSummary = "Guaranteed monthly pension of ₹1,000, ₹2,000, ₹3,000, ₹4,000, or ₹5,000 from age 60, plus 100% pension corpus return to nominee.",
            premiumOrContribution = "Starts at ₹42/month (at age 18 for ₹1,000 pension) up to ₹1,454/month depending on age and chosen pension slab.",
            officialPortalUrl = "https://npscra.nsdl.co.in/scheme-details.php",
            sourceName = "PFRDA & Ministry of Finance (jansuraksha.gov.in)",
            lastUpdatedDate = "2026-10-15",
            active = true,
            minAge = 18L,
            maxAge = 40L,
            maxMonthlyIncomeInr = -1L,
            requiresUnorganisedWorker = false,
            disqualifyIfIncomeTaxPayer = true,
            disqualifyIfExistingStatutoryCover = false,
            requiresAadhaar = true,
            requiresBankAccount = true,
            requiresEShram = false,
            verificationNote = "Income-tax payers are not eligible to open new APY accounts (effective 1 Oct 2022).",
            requiredDocuments = listOf(
                "Savings Bank or Post Office Account",
                "Aadhaar Card",
                "Active Mobile Number for PRAN SMS alerts",
                "Nominee & Spouse Details"
            ),
            applicationSteps = listOf(
                "Choose your target monthly pension slab (₹1,000 to ₹5,000).",
                "Visit your bank/post office or apply via your bank's mobile app / net banking.",
                "Submit the APY registration form with Aadhaar, mobile number, and nominee details.",
                "Receive your PRAN (Permanent Retirement Account Number) and save it in Applications."
            )
        ),
        GovernmentScheme(
            id = "e_shram",
            shortName = "e-Shram",
            fullName = "e-Shram National Database of Unorganised Workers",
            category = SchemeCategory.WORKER_WELFARE.name,
            purpose = "National worker identity & welfare portal providing a 12-digit Universal Account Number (UAN) and social security linkage.",
            benefitsSummary = "Free e-Shram UAN card, ₹2,00,000 accidental death/disability protection (PMSBY linkage), and direct gateway to central & state welfare schemes.",
            premiumOrContribution = "Free (₹0 registration fee on self-portal and authorised CSCs).",
            officialPortalUrl = "https://eshram.gov.in",
            sourceName = "Ministry of Labour & Employment (eshram.gov.in)",
            lastUpdatedDate = "2026-10-15",
            active = true,
            minAge = 16L,
            maxAge = 59L,
            maxMonthlyIncomeInr = -1L,
            requiresUnorganisedWorker = true,
            disqualifyIfIncomeTaxPayer = true,
            disqualifyIfExistingStatutoryCover = true,
            requiresAadhaar = true,
            requiresBankAccount = true,
            requiresEShram = false,
            verificationNote = "",
            requiredDocuments = listOf(
                "Aadhaar Card (with Aadhaar-linked mobile number for self-registration)",
                "Savings Bank Account Number & IFSC Code",
                "Active Mobile Number",
                "Occupation & Skill Details (NCO code)"
            ),
            applicationSteps = listOf(
                "Open eshram.gov.in or visit your nearest CSC (if mobile is not Aadhaar-linked, use biometric KYC at CSC).",
                "Verify your mobile number and Aadhaar via OTP.",
                "Enter address, educational qualification, occupation category, and bank account details.",
                "Preview and submit to generate your 12-digit UAN e-Shram card."
            )
        ),
        GovernmentScheme(
            id = "pm_jay",
            shortName = "AB PM-JAY",
            fullName = "Ayushman Bharat Pradhan Mantri Jan Arogya Yojana",
            category = SchemeCategory.HEALTH_INSURANCE.name,
            purpose = "World's largest cashless health assurance scheme protecting vulnerable and unorganised families from catastrophic hospital bills.",
            benefitsSummary = "Up to ₹5,00,000 per family per year for secondary & tertiary hospitalisation at empanelled public and private hospitals across India.",
            premiumOrContribution = "₹0 (100% government-funded; no premium charged to eligible beneficiary families).",
            officialPortalUrl = "https://beneficiary.nha.gov.in",
            sourceName = "National Health Authority, MoHFW (pmjay.gov.in)",
            lastUpdatedDate = "2026-10-15",
            active = true,
            minAge = 0L,
            maxAge = 120L,
            maxMonthlyIncomeInr = -1L,
            requiresUnorganisedWorker = false,
            disqualifyIfIncomeTaxPayer = false,
            disqualifyIfExistingStatutoryCover = false,
            requiresAadhaar = true,
            requiresBankAccount = false,
            requiresEShram = false,
            verificationNote = "Requires beneficiary verification via NHA portal (SECC 2011, Ration Card / BPL, BOCW Construction Card, or State scheme linkage).",
            requiredDocuments = listOf(
                "Aadhaar Card",
                "Ration Card / Family ID / State BPL Card",
                "Labour / BOCW Card or e-Shram Card (where integrated by State)",
                "Active Mobile Number"
            ),
            applicationSteps = listOf(
                "Open beneficiary.nha.gov.in or visit an Ayushman Mitra desk / CSC.",
                "Check family inclusion using your Mobile Number, Ration Card, or Aadhaar.",
                "Complete Aadhaar e-KYC and capture photograph for Ayushman Card generation.",
                "Download your Ayushman Card after NHA approval and save the reference number."
            )
        )
    )

    val defaultDocuments: List<DocumentChecklistItem> = listOf(
        DocumentChecklistItem(
            id = "aadhaar_card",
            docKey = "aadhaar_card",
            label = "Aadhaar Card (Mobile Linked)",
            ready = false,
            notes = "Needed for PM-SYM, PMSBY, PMJJBY, APY, e-Shram, PM-JAY"
        ),
        DocumentChecklistItem(
            id = "bank_passbook",
            docKey = "bank_passbook",
            label = "Bank Passbook & IFSC Code",
            ready = false,
            notes = "Savings or Jan Dhan account for DBT & auto-debit"
        ),
        DocumentChecklistItem(
            id = "mobile_number",
            docKey = "mobile_number",
            label = "Active Mobile Number",
            ready = false,
            notes = "Used for OTP verification and SMS policy alerts"
        ),
        DocumentChecklistItem(
            id = "income_proof",
            docKey = "income_proof",
            label = "Income Certificate / Self-Declaration",
            ready = false,
            notes = "Supports PM-SYM (<= ₹15,000/month) & state welfare"
        ),
        DocumentChecklistItem(
            id = "occupation_proof",
            docKey = "occupation_proof",
            label = "Occupation / Labour / Ration Card",
            ready = false,
            notes = "Helpful for BOCW, Street Vendor & PM-JAY family verification"
        ),
        DocumentChecklistItem(
            id = "passport_photos",
            docKey = "passport_photos",
            label = "2 Passport-Size Photographs",
            ready = false,
            notes = "Helpful at bank branches and CSC counters"
        ),
        DocumentChecklistItem(
            id = "e_shram_card",
            docKey = "e_shram_card",
            label = "e-Shram UAN Card",
            ready = false,
            notes = "Speeds up PM-SYM and state social security linkage"
        )
    )

    val defaultAnnouncements: List<Announcement> = listOf(
        Announcement(
            id = "ann_pmsby_renewal",
            title = "PMSBY & PMJJBY Annual Renewal Reminder",
            body = "Ensure your linked bank account keeps sufficient balance (₹20 for PMSBY, ₹436 for PMJJBY) before the annual May 31 auto-debit window.",
            category = "DEADLINE",
            schemeShortName = "PMSBY / PMJJBY",
            publishedDateLabel = "15 Nov 2026",
            active = true
        ),
        Announcement(
            id = "ann_eshram_csc",
            title = "Free e-Shram & PM-SYM Camps at District CSCs",
            body = "Unorganised workers can update occupation & bank details for free on e-Shram or enrol in PM-SYM at authorised Common Service Centres.",
            category = "CAMP",
            schemeShortName = "e-Shram",
            publishedDateLabel = "20 Nov 2026",
            active = true
        ),
        Announcement(
            id = "ann_pmjay_ekyc",
            title = "AB PM-JAY Beneficiary e-KYC Drive",
            body = "Verify your Ration Card or BOCW worker linkage on beneficiary.nha.gov.in or at any Ayushman Mitra hospital helpdesk.",
            category = "HEALTH",
            schemeShortName = "AB PM-JAY",
            publishedDateLabel = "25 Nov 2026",
            active = true
        )
    )

    val defaultReminders: List<UserReminder> = listOf(
        UserReminder(
            id = "rem_pmsby",
            title = "Maintain ₹20 balance for PMSBY renewal",
            schemeShortName = "PMSBY",
            dueDateLabel = "25 May 2027",
            category = ReminderCategory.PREMIUM_DUE.name,
            completed = false
        ),
        UserReminder(
            id = "rem_pmsym",
            title = "Check monthly PM-SYM auto-debit SMS",
            schemeShortName = "PM-SYM",
            dueDateLabel = "05 Dec 2026",
            category = ReminderCategory.PENSION_CONTRIBUTION.name,
            completed = false
        )
    )

    val assistanceCentres: List<AssistanceCentre> = listOf(
        AssistanceCentre(
            id = "csc_blr_koramangala",
            name = "Bengaluru One & CSC Seva Kendra (Koramangala)",
            type = "Common Service Centre (CSC)",
            state = "Karnataka",
            district = "Bengaluru Urban",
            address = "3rd Block, Koramangala BDA Complex, Bengaluru 560034",
            services = "e-Shram Registration, PM-SYM Pension, Ayushman e-KYC",
            timings = "Mon–Sat, 9:00 AM – 6:00 PM",
            latitude = 12.9352,
            longitude = 77.6245
        ),
        AssistanceCentre(
            id = "labour_blr_dairy",
            name = "Karnataka Labour Welfare & BOCW Helpdesk",
            type = "Government Labour Office",
            state = "Karnataka",
            district = "Bengaluru Urban",
            address = "Karmika Bhavana, Dairy Circle, Bannerghatta Rd, Bengaluru 560029",
            services = "Construction Worker Card, e-Shram Grievance, Social Security",
            timings = "Mon–Fri, 10:00 AM – 5:30 PM",
            latitude = 12.9389,
            longitude = 77.6012
        ),
        AssistanceCentre(
            id = "ayushman_blr_victoria",
            name = "Ayushman Mitra Helpdesk – Victoria Hospital",
            type = "Health Enrolment Desk",
            state = "Karnataka",
            district = "Bengaluru Urban",
            address = "Fort Rd, New Tharagupet, Bengaluru 560002",
            services = "AB PM-JAY Card Verification, Cashless Admission Help",
            timings = "Daily, 8:00 AM – 8:00 PM",
            latitude = 12.9634,
            longitude = 77.5736
        ),
        AssistanceCentre(
            id = "csc_mysuru_central",
            name = "Mysuru Grama One / CSC Centre",
            type = "Common Service Centre (CSC)",
            state = "Karnataka",
            district = "Mysuru",
            address = "Sayyaji Rao Road, Near K.R. Circle, Mysuru 570001",
            services = "e-Shram, PM-SYM, Aadhaar Mobile Update Guidance",
            timings = "Mon–Sat, 9:30 AM – 6:00 PM",
            latitude = 12.3052,
            longitude = 76.6552
        ),
        AssistanceCentre(
            id = "csc_hubballi",
            name = "Hubballi-Dharwad CSC Digital Seva",
            type = "Common Service Centre (CSC)",
            state = "Karnataka",
            district = "Hubballi-Dharwad",
            address = "Lamington Road, Opp. Corporation Office, Hubballi 580020",
            services = "e-Shram, PM-SYM, Jan Dhan / Bank Scheme Forms",
            timings = "Mon–Sat, 9:30 AM – 6:00 PM",
            latitude = 15.3647,
            longitude = 75.1240
        ),
        AssistanceCentre(
            id = "csc_mumbai_dadar",
            name = "Maha e-Seva & CSC Kendra (Dadar)",
            type = "Common Service Centre (CSC)",
            state = "Maharashtra",
            district = "Mumbai",
            address = "Dr. Annie Besant Road, Dadar West, Mumbai 400028",
            services = "e-Shram, PM-SYM, PMSBY/PMJJBY Guidance",
            timings = "Mon–Sat, 9:30 AM – 6:30 PM",
            latitude = 19.0178,
            longitude = 72.8478
        ),
        AssistanceCentre(
            id = "csc_pune_shivajinagar",
            name = "Pune Labour & Maha e-Seva Centre",
            type = "Government Labour Office",
            state = "Maharashtra",
            district = "Pune",
            address = "Wakdewadi, Shivajinagar, Pune 411005",
            services = "Construction Worker Welfare, e-Shram, PM-SYM",
            timings = "Mon–Fri, 10:00 AM – 5:30 PM",
            latitude = 18.5314,
            longitude = 73.8446
        ),
        AssistanceCentre(
            id = "csc_delhi_ito",
            name = "Delhi e-District & CSC Seva Kendra",
            type = "Common Service Centre (CSC)",
            state = "Delhi",
            district = "Central Delhi",
            address = "Vikas Bhawan, IP Estate, ITO, New Delhi 110002",
            services = "e-Shram, PM-SYM, Construction Board & PM-JAY Desk",
            timings = "Mon–Sat, 9:30 AM – 5:30 PM",
            latitude = 28.6289,
            longitude = 77.2425
        ),
        AssistanceCentre(
            id = "bank_chennai_lead",
            name = "Lead Bank Jan Suraksha Helpdesk",
            type = "Authorised Bank Branch",
            state = "Tamil Nadu",
            district = "Chennai",
            address = "Rajaji Salai, George Town, Chennai 600001",
            services = "PMSBY, PMJJBY, Atal Pension Yojana (APY) Enrolment",
            timings = "Mon–Fri & 1st/3rd Sat, 10:00 AM – 4:00 PM",
            latitude = 13.0929,
            longitude = 80.2895
        ),
        AssistanceCentre(
            id = "csc_lucknow_hazratganj",
            name = "UP Jan Seva Kendra (CSC) Hazratganj",
            type = "Common Service Centre (CSC)",
            state = "Uttar Pradesh",
            district = "Lucknow",
            address = "Mahatma Gandhi Marg, Hazratganj, Lucknow 226001",
            services = "e-Shram, PM-SYM, Ayushman Bharat e-KYC",
            timings = "Mon–Sat, 9:30 AM – 6:00 PM",
            latitude = 26.8467,
            longitude = 80.9462
        ),
        AssistanceCentre(
            id = "csc_hyderabad_abids",
            name = "MeeSeva & CSC Worker Facilitation Centre",
            type = "Common Service Centre (CSC)",
            state = "Telangana",
            district = "Hyderabad",
            address = "Abids Road, Near GPO, Hyderabad 500001",
            services = "e-Shram, PM-SYM, Bank & Pension Enrolment Guidance",
            timings = "Mon–Sat, 9:30 AM – 6:00 PM",
            latitude = 17.3910,
            longitude = 78.4767
        )
    )
}
