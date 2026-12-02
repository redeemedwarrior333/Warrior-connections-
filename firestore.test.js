const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_warrior_1";
const BOB_UID = "bob_warrior_2";
const OWNER_UID = "owner_redeemed_1";
const OWNER_EMAIL = "godsredeemedwarrior@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Elena Vance",
    age: 29,
    cityRegion: "Austin, TX",
    maxDistanceMiles: 50,
    genderIdentity: "Woman",
    interestedIn: ["Men", "Non-binary"],
    relationshipOrientation: "Monogamous",
    relationshipIntention: "Long-term partnership",
    bio: "Looking for honesty, kindness, and deep conversation.",
    interests: ["Hiking", "Coffee", "Jazz"],
    lifestyleSummary: "Active, non-smoker, balanced weeknights",
    personalityTraits: ["Empathetic", "Grounded"],
    communicationStyle: "Direct & warm",
    relationshipValues: ["Loyalty", "Honesty", "Respect"],
    familyPreference: "Open to family",
    faithPreference: "Spiritual",
    photoUris: [],
    videoIntroCaption: "",
    membershipTier: "FREE",
    photoVerified: false,
    identityVerified: false,
    visibility: "visible",
    spotlightActiveUntilMs: 0,
    showcase: false,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validPrivateAccountPayload(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    email: "alice@example.com",
    ageConfirmed18Plus: true,
    membershipTier: "FREE",
    billingCycle: "MONTHLY",
    subscriptionStatus: "ACTIVE",
    autoRenew: false,
    spotlightCredits: 0,
    boostCredits: 0,
    dailyLikesUsed: 0,
    dailyLikesDate: "2026-12-01",
    notifyMatches: true,
    notifyLikes: true,
    notifyMessages: true,
    notifyProfileViews: true,
    notifyBilling: true,
    notifyEvents: true,
    notifySecurity: true,
    hideDistance: false,
    readReceiptsEnabled: true,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("discovery_profiles").where("visibility", "==", "visible").get());
  await assertFails(unauth.collection("discovery_profiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID)));
  await assertFails(unauth.collection("safety_reports").get());
  await assertFails(unauth.collection("community_posts").where("status", "==", "published").get());
});

test("Discovery profiles enforce 18+, privilege boundaries, query parity, and PII isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Valid creation succeeds
  await assertSucceeds(
    aliceDb.collection("discovery_profiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );

  // Under 18 rejected
  await assertFails(
    bobDb.collection("discovery_profiles").doc(BOB_UID).set(validProfilePayload(BOB_UID, { age: 17 }))
  );

  // Regular user cannot create showcase profile or spoof tier on create
  await assertFails(
    bobDb.collection("discovery_profiles").doc(BOB_UID).set(validProfilePayload(BOB_UID, { isShowcase: true }))
  );
  await assertFails(
    bobDb.collection("discovery_profiles").doc(BOB_UID).set(validProfilePayload(BOB_UID, { membershipTier: "ROYAL" }))
  );

  // Unfiltered list on discovery_profiles fails; filtered visibility == 'visible' succeeds
  await assertFails(bobDb.collection("discovery_profiles").get());
  await assertSucceeds(bobDb.collection("discovery_profiles").where("visibility", "==", "visible").get());

  // Cross-user update fails
  await assertFails(
    bobDb.collection("discovery_profiles").doc(ALICE_UID).update({ bio: "Hijacked", updatedAt: new Date(Date.now() - 500) })
  );

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("discovery_profiles").doc(ALICE_UID).update({
      bio: "Updated bio with honesty.",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Private account settings are isolated to owner or verified admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("private").doc("account").set(validPrivateAccountPayload(ALICE_UID))
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("private").doc("account").get()
  );
});

test("Block enforcement prevents messaging blocked users", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const matchId = `${ALICE_UID}_${BOB_UID}`;
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("matches").doc(matchId).set({
      participantUids: [ALICE_UID, BOB_UID],
      participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      compatibilityScore: 88,
      compatibilitySummary: "Strong shared values",
      lastMessagePreview: "",
      status: "active",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Message succeeds before block
  await assertSucceeds(
    bobDb.collection("matches").doc(matchId).collection("messages").doc("msg1").set({
      participantUids: [ALICE_UID, BOB_UID],
      senderId: BOB_UID,
      recipientId: ALICE_UID,
      text: "Hello Alice!",
      messageType: "TEXT",
      readByRecipient: false,
      flaggedHarassment: false,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Alice blocks Bob
  await assertSucceeds(
    aliceDb.collection("blocks").doc(`${ALICE_UID}_${BOB_UID}`).set({
      blockerId: ALICE_UID,
      blockedId: BOB_UID,
      blockedName: "Bob",
      reason: "Unwanted messages",
      createdAt: new Date(Date.now() - 800),
    })
  );

  // Bob can no longer message Alice
  await assertFails(
    bobDb.collection("matches").doc(matchId).collection("messages").doc("msg2").set({
      participantUids: [ALICE_UID, BOB_UID],
      senderId: BOB_UID,
      recipientId: ALICE_UID,
      text: "Are you there?",
      messageType: "TEXT",
      readByRecipient: false,
      flaggedHarassment: false,
      createdAt: new Date(Date.now() - 500),
    })
  );

  // Filtered message query succeeds; unfiltered fails
  await assertSucceeds(
    aliceDb.collection("matches").doc(matchId).collection("messages").where("participantUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(
    aliceDb.collection("matches").doc(matchId).collection("messages").get()
  );
});

test("Admin-only resources reject regular users & unverified email spoofing, allow verified owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofedOwnerDb = testEnv.authenticatedContext(ALICE_UID, { email: OWNER_EMAIL, email_verified: false }).firestore();
  const verifiedOwnerDb = testEnv.authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true }).firestore();

  const now = new Date(Date.now() - 1000);
  const configPayload = {
    plusMonthlyUsd: 9.99,
    plusAnnualUsd: 89.99,
    eliteMonthlyUsd: 19.99,
    eliteAnnualUsd: 179.99,
    royalMonthlyUsd: 34.99,
    royalAnnualUsd: 299.99,
    freeTrialDays: 7,
    gracePeriodDays: 3,
    freeDailyLikeLimit: 10,
    freeDailyCoachLimit: 5,
    updatedAt: now,
  };

  // Ordinary user and unverified email spoof cannot write app_config or promo_codes
  await assertFails(aliceDb.collection("app_config").doc("membership_plans").set(configPayload));
  await assertFails(spoofedOwnerDb.collection("app_config").doc("membership_plans").set(configPayload));
  await assertFails(aliceDb.collection("promo_codes").doc("WARRIOR50").set({
    code: "WARRIOR50",
    grantTier: "ELITE",
    discountPercent: 50,
    durationDays: 30,
    active: true,
    redemptionCount: 0,
    createdAt: now,
    updatedAt: now,
  }));

  // Verified owner succeeds
  await assertSucceeds(verifiedOwnerDb.collection("app_config").doc("membership_plans").set(configPayload));
  await assertSucceeds(verifiedOwnerDb.collection("promo_codes").doc("WARRIOR50").set({
    code: "WARRIOR50",
    grantTier: "ELITE",
    discountPercent: 50,
    durationDays: 30,
    active: true,
    redemptionCount: 0,
    createdAt: now,
    updatedAt: now,
  }));

  // Regular user can read exact config doc and exact promo code doc, but cannot list all promo_codes
  await assertSucceeds(aliceDb.collection("app_config").doc("membership_plans").get());
  await assertSucceeds(aliceDb.collection("promo_codes").doc("WARRIOR50").get());
  await assertFails(aliceDb.collection("promo_codes").get());
  await assertSucceeds(verifiedOwnerDb.collection("promo_codes").get());
});
