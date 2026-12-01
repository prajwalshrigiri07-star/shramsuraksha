const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const WORKER_A_UID = "worker_a_101";
const WORKER_B_UID = "worker_b_202";
const ADMIN_UID = "admin_user_001";
const ADMIN_EMAIL = "prajwalshrigiri07@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    fullName: "Ramesh Kumar",
    age: 32,
    mobileNumber: "9876543210",
    mobileVerified: true,
    state: "Karnataka",
    district: "Bengaluru Urban",
    occupation: "Construction Labourer",
    employmentType: "Daily Wage",
    monthlyIncomeInr: 12000,
    hasAadhaar: true,
    hasBankAccount: true,
    hasEShram: false,
    paysIncomeTax: false,
    hasExistingStatutoryCover: false,
    preferredLanguage: "kn",
    privacyConsentAccepted: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validSchemePayload() {
  const now = new Date(Date.now() - 2000);
  return {
    shortName: "PM-SYM",
    fullName: "Pradhan Mantri Shram Yogi Maandhan",
    category: "PENSION",
    purpose: "Voluntary and contributory pension scheme for unorganised workers.",
    benefitsSummary: "Assured monthly pension of Rs 3,000 after age 60.",
    premiumOrContribution: "Rs 55 to Rs 200 per month depending on entry age.",
    officialPortalUrl: "https://maandhan.in",
    sourceName: "Ministry of Labour & Employment",
    lastUpdatedDate: "2026-10-15",
    active: true,
    minAge: 18,
    maxAge: 40,
    maxMonthlyIncomeInr: 15000,
    requiresUnorganisedWorker: true,
    disqualifyIfIncomeTaxPayer: true,
    disqualifyIfExistingStatutoryCover: true,
    requiresAadhaar: true,
    requiresBankAccount: true,
    requiresEShram: false,
    verificationNote: "Requires Aadhaar and Savings Bank Account.",
    requiredDocuments: ["Aadhaar Card", "Bank Passbook"],
    applicationSteps: ["Visit maandhan.in or CSC", "Complete e-KYC"],
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write profiles, schemes, or applications", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(WORKER_A_UID).get());
  await assertFails(unauthDb.collection("users").doc(WORKER_A_UID).set(validProfilePayload(WORKER_A_UID)));
  await assertFails(unauthDb.collection("schemes").where("active", "==", true).get());
  await assertFails(unauthDb.collection("announcements").where("active", "==", true).get());
});

test("Worker can create and update own profile, and cannot read or modify another worker's profile", async () => {
  const workerADb = testEnv.authenticatedContext(WORKER_A_UID).firestore();
  const workerBDb = testEnv.authenticatedContext(WORKER_B_UID).firestore();

  await assertSucceeds(
    workerADb.collection("users").doc(WORKER_A_UID).set(validProfilePayload(WORKER_A_UID))
  );

  // Partial update preserving userId & createdAt succeeds
  await assertSucceeds(
    workerADb.collection("users").doc(WORKER_A_UID).update({
      monthlyIncomeInr: 13500,
      hasEShram: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    workerADb.collection("users").doc(WORKER_A_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    workerADb.collection("users").doc(WORKER_A_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user isolation
  await assertFails(workerBDb.collection("users").doc(WORKER_A_UID).get());
  await assertFails(
    workerBDb.collection("users").doc(WORKER_A_UID).update({
      fullName: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Worker subcollections: applications, documents, and reminders enforce owner isolation and reject @DocumentId id key", async () => {
  const workerADb = testEnv.authenticatedContext(WORKER_A_UID).firestore();
  const workerBDb = testEnv.authenticatedContext(WORKER_B_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Applications
  await assertSucceeds(
    workerADb.collection("users").doc(WORKER_A_UID).collection("applications").doc("app_1").set({
      schemeId: "pm_sym",
      schemeShortName: "PM-SYM",
      status: "APPLICATION_INITIATED",
      submissionChannel: "CSC_CENTRE",
      referenceNumber: "REF-2026-001",
      notes: "Submitted at Bengaluru One CSC",
      appliedDateLabel: "30 Nov 2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject @DocumentId `id` inside payload
  await assertFails(
    workerADb.collection("users").doc(WORKER_A_UID).collection("applications").doc("app_2").set({
      id: "app_2",
      schemeId: "pmsby",
      schemeShortName: "PMSBY",
      status: "SUBMITTED",
      submissionChannel: "BANK_BRANCH",
      referenceNumber: "",
      notes: "",
      appliedDateLabel: "30 Nov 2026",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    workerADb.collection("users").doc(WORKER_A_UID).collection("applications").get()
  );
  await assertFails(
    workerBDb.collection("users").doc(WORKER_A_UID).collection("applications").get()
  );

  // Documents
  await assertSucceeds(
    workerADb.collection("users").doc(WORKER_A_UID).collection("documents").doc("aadhaar").set({
      docKey: "aadhaar",
      label: "Aadhaar Card (Mobile Linked)",
      ready: true,
      notes: "Verified with mobile",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    workerADb.collection("users").doc(WORKER_A_UID).collection("documents").get()
  );

  // Reminders
  await assertSucceeds(
    workerADb.collection("users").doc(WORKER_A_UID).collection("reminders").doc("rem_1").set({
      title: "PMSBY Annual Auto-Debit Check",
      schemeShortName: "PMSBY",
      dueDateLabel: "25 May 2027",
      category: "PREMIUM_DUE",
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    workerADb.collection("users").doc(WORKER_A_UID).collection("reminders").get()
  );
});

test("Schemes & Announcements: non-admin cannot mutate or list inactive schemes; verified admin can", async () => {
  const workerDb = testEnv.authenticatedContext(WORKER_A_UID, {
    email: "worker@example.com",
    email_verified: true,
  }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext(WORKER_B_UID, {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Regular worker and unverified email spoof cannot create schemes
  await assertFails(workerDb.collection("schemes").doc("pm_sym").set(validSchemePayload()));
  await assertFails(spoofedAdminDb.collection("schemes").doc("pm_sym").set(validSchemePayload()));

  // Verified admin creates active & inactive schemes
  await assertSucceeds(verifiedAdminDb.collection("schemes").doc("pm_sym").set(validSchemePayload()));
  await assertSucceeds(
    verifiedAdminDb.collection("schemes").doc("draft_scheme").set({
      ...validSchemePayload(),
      shortName: "DRAFT",
      active: false,
    })
  );

  // Worker filtered query for active == true succeeds; unfiltered query fails
  await assertSucceeds(workerDb.collection("schemes").where("active", "==", true).get());
  await assertFails(workerDb.collection("schemes").get());
  await assertFails(workerDb.collection("schemes").doc("draft_scheme").get());

  // Admin unfiltered query succeeds
  await assertSucceeds(verifiedAdminDb.collection("schemes").get());

  // Announcements
  const now = new Date(Date.now() - 1000);
  await assertFails(
    workerDb.collection("announcements").doc("ann_1").set({
      title: "Fake Alert",
      body: "Unauthorized",
      category: "DEADLINE",
      schemeShortName: "PMSBY",
      publishedDateLabel: "30 Nov 2026",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    verifiedAdminDb.collection("announcements").doc("ann_1").set({
      title: "PMSBY Renewal Window",
      body: "Keep Rs 20 balance in bank account before May 31.",
      category: "DEADLINE",
      schemeShortName: "PMSBY",
      publishedDateLabel: "30 Nov 2026",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(workerDb.collection("announcements").where("active", "==", true).get());
});

test("Assistance requests enforce scoped queries, initial PENDING state, and admin resolution", async () => {
  const workerADb = testEnv.authenticatedContext(WORKER_A_UID).firestore();
  const workerBDb = testEnv.authenticatedContext(WORKER_B_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 2000);

  // Worker A creates valid request
  await assertSucceeds(
    workerADb.collection("assistance_requests").doc("req_1").set({
      userId: WORKER_A_UID,
      workerName: "Ramesh Kumar",
      state: "Karnataka",
      district: "Bengaluru Urban",
      schemeId: "pm_sym",
      schemeShortName: "PM-SYM",
      preferredLanguage: "kn",
      issueSummary: "Need help linking bank passbook at nearby CSC.",
      status: "PENDING",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cannot create directly as RESOLVED
  await assertFails(
    workerADb.collection("assistance_requests").doc("req_2").set({
      userId: WORKER_A_UID,
      workerName: "Ramesh Kumar",
      state: "Karnataka",
      district: "Bengaluru Urban",
      schemeId: "pm_sym",
      schemeShortName: "PM-SYM",
      preferredLanguage: "kn",
      issueSummary: "Attempted shortcut",
      status: "RESOLVED",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Worker A scoped query succeeds; unfiltered query fails
  await assertSucceeds(
    workerADb.collection("assistance_requests").where("userId", "==", WORKER_A_UID).get()
  );
  await assertFails(workerADb.collection("assistance_requests").get());

  // Worker B cannot read or modify Worker A's request
  await assertFails(workerBDb.collection("assistance_requests").doc("req_1").get());

  // Admin can list all and resolve
  await assertSucceeds(adminDb.collection("assistance_requests").get());
  await assertSucceeds(
    adminDb.collection("assistance_requests").doc("req_1").update({
      status: "RESOLVED",
      adminNote: "Guided to Bengaluru One CSC Koramangala.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
