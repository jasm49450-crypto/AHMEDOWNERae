const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_owner_uid";
const BOB_UID = "bob_member_uid";
const MALLORY_UID = "mallory_outsider_uid";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

async function seedFamilyWithAliceAndBob() {
  const now = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("families").doc("fam_1").set({
      name: "عائلة أحمد",
      ownerId: ALICE_UID,
      inviteCode: "BAYT-12345",
      currency: "IQD",
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("familyInvites").doc("BAYT-12345").set({
      familyId: "fam_1",
      familyName: "عائلة أحمد",
      ownerId: ALICE_UID,
      inviteCode: "BAYT-12345",
      active: true,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("familyMembers").doc(`fam_1_${ALICE_UID}`).set({
      familyId: "fam_1",
      userId: ALICE_UID,
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      displayName: "أحمد",
      role: "owner",
      canManageExpenses: true,
      canManageBudgets: true,
      canManageShopping: true,
      canManageBills: true,
      canExportReports: true,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("familyMembers").doc(`fam_1_${BOB_UID}`).set({
      familyId: "fam_1",
      userId: BOB_UID,
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      displayName: "علي",
      role: "member",
      canManageExpenses: true,
      canManageBudgets: false,
      canManageShopping: true,
      canManageBills: true,
      canExportReports: true,
      createdAt: now,
      updatedAt: now,
    });
  });
}

test("Unauthenticated access is denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("families").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(unauthDb.collection("expenses").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(unauthDb.collection("budgets").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(unauthDb.collection("bills").where("memberUids", "array-contains", ALICE_UID).get());
  await assertFails(unauthDb.collection("activityLogs").where("memberUids", "array-contains", ALICE_UID).get());
});

test("User profile PII isolation: only owner can read/write own profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أحمد",
      email: "ahmad@example.com",
      preferredLanguage: "ar",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read Alice's private PII profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked" }));
});

test("Atomic family creation batch (families + familyInvites + familyMembers) succeeds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);
  const batch = aliceDb.batch();

  batch.set(aliceDb.collection("families").doc("fam_new"), {
    name: "بيتنا الجديد",
    ownerId: ALICE_UID,
    inviteCode: "BAYT-99999",
    currency: "IQD",
    memberUids: [ALICE_UID],
    createdAt: now,
    updatedAt: now,
  });
  batch.set(aliceDb.collection("familyInvites").doc("BAYT-99999"), {
    familyId: "fam_new",
    familyName: "بيتنا الجديد",
    ownerId: ALICE_UID,
    inviteCode: "BAYT-99999",
    active: true,
    createdAt: now,
    updatedAt: now,
  });
  batch.set(aliceDb.collection("familyMembers").doc(`fam_new_${ALICE_UID}`), {
    familyId: "fam_new",
    userId: ALICE_UID,
    ownerId: ALICE_UID,
    memberUids: [ALICE_UID],
    displayName: "أحمد",
    role: "owner",
    canManageExpenses: true,
    canManageBudgets: true,
    canManageShopping: true,
    canManageBills: true,
    canExportReports: true,
    createdAt: now,
    updatedAt: now,
  });

  await assertSucceeds(batch.commit());
});

test("Cross-family isolation: Mallory cannot read/list/write fam_1 data", async () => {
  await seedFamilyWithAliceAndBob();
  const now = new Date(Date.now() - 5000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("expenses").doc("exp_1").set({
      familyId: "fam_1",
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      createdByUid: ALICE_UID,
      createdByName: "أحمد",
      title: "مسواك الأسبوع",
      description: "",
      amountIqd: 75000,
      category: "GROCERIES",
      paymentMethod: "CASH",
      expenseDateMillis: Date.now() - 2000,
      monthKey: "2026-12",
      createdAt: now,
      updatedAt: now,
    });
  });

  const malloryDb = testEnv.authenticatedContext(MALLORY_UID).firestore();
  await assertFails(malloryDb.collection("families").doc("fam_1").get());
  await assertFails(malloryDb.collection("expenses").doc("exp_1").get());
  await assertFails(malloryDb.collection("expenses").get());
  await assertFails(
    malloryDb.collection("expenses").doc("exp_evil").set({
      familyId: "fam_1",
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID, MALLORY_UID],
      createdByUid: MALLORY_UID,
      createdByName: "Mallory",
      title: "Evil",
      description: "",
      amountIqd: 1000,
      category: "OTHER",
      paymentMethod: "CASH",
      expenseDateMillis: Date.now(),
      monthKey: "2026-12",
      createdAt: now,
      updatedAt: now,
    })
  );
  // Invite list scraping must fail
  await assertFails(malloryDb.collection("familyInvites").get());
});

test("RBAC & Kotlin queries: Bob can create expenses, cannot edit budgets without permission, and cannot escalate role", async () => {
  await seedFamilyWithAliceAndBob();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 4000);

  // Bob can create & query expenses in fam_1
  await assertSucceeds(
    bobDb.collection("expenses").doc("exp_bob").set({
      familyId: "fam_1",
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      createdByUid: BOB_UID,
      createdByName: "علي",
      title: "مولدة الكهرباء",
      description: "اشتراك الشهر",
      amountIqd: 120000,
      category: "ELECTRICITY",
      paymentMethod: "ZAIN_CASH",
      expenseDateMillis: Date.now(),
      monthKey: "2026-12",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(bobDb.collection("expenses").where("memberUids", "array-contains", BOB_UID).get());

  // Unfiltered expenses query fails
  await assertFails(bobDb.collection("expenses").get());

  // Bob lacks canManageBudgets (false), so creating budget fails
  await assertFails(
    bobDb.collection("budgets").doc("fam_1_2026-12").set({
      familyId: "fam_1",
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      monthKey: "2026-12",
      totalLimitIqd: 1500000,
      categoryLimits: { GROCERIES: 400000 },
      updatedByUid: BOB_UID,
      updatedByName: "علي",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice (owner) creates budget -> succeeds
  await assertSucceeds(
    aliceDb.collection("budgets").doc("fam_1_2026-12").set({
      familyId: "fam_1",
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      monthKey: "2026-12",
      totalLimitIqd: 1500000,
      categoryLimits: { GROCERIES: 400000 },
      updatedByUid: ALICE_UID,
      updatedByName: "أحمد",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot self-escalate role or permissions
  await assertFails(
    bobDb.collection("familyMembers").doc(`fam_1_${BOB_UID}`).update({
      role: "owner",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("familyMembers").doc(`fam_1_${BOB_UID}`).update({
      canManageBudgets: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Audit logs are strictly immutable: members and owner cannot edit content or delete logs", async () => {
  await seedFamilyWithAliceAndBob();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 4000);

  await assertSucceeds(
    bobDb.collection("activityLogs").doc("log_1").set({
      familyId: "fam_1",
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      actorUid: BOB_UID,
      actorName: "علي",
      actionType: "EXPENSE_ADDED",
      targetTitle: "خبز",
      details: "5000 IQD",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot edit log details or delete
  await assertFails(
    bobDb.collection("activityLogs").doc("log_1").update({
      details: "tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("activityLogs").doc("log_1").delete());
  await assertFails(aliceDb.collection("activityLogs").doc("log_1").delete());
});

test("Shopping lists/items and Bills lifecycle with Kotlin payloads", async () => {
  await seedFamilyWithAliceAndBob();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 4000);

  await assertSucceeds(
    bobDb.collection("shoppingLists").doc("list_1").set({
      familyId: "fam_1",
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      title: "مسواك الجمعة",
      note: "",
      archived: false,
      createdByUid: BOB_UID,
      createdByName: "علي",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("shoppingItems").doc("item_1").set({
      familyId: "fam_1",
      listId: "list_1",
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      name: "طماطة",
      quantityText: "3 كغم",
      estimatedPriceIqd: 4500,
      purchased: false,
      addedByUid: BOB_UID,
      addedByName: "علي",
      completedByUid: "",
      completedByName: "",
      completedAtMillis: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("shoppingItems").doc("item_1").update({
      purchased: true,
      completedByUid: BOB_UID,
      completedByName: "علي",
      completedAtMillis: Date.now(),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    bobDb.collection("bills").doc("bill_1").set({
      familyId: "fam_1",
      ownerId: ALICE_UID,
      memberUids: [ALICE_UID, BOB_UID],
      title: "اشتراك الإنترنت",
      billType: "INTERNET",
      amountIqd: 35000,
      dueDateMillis: Date.now() + 86400000,
      paid: false,
      paidAtMillis: 0,
      paidByUid: "",
      paidByName: "",
      recurringMonthly: true,
      notes: "",
      createdByUid: BOB_UID,
      createdByName: "علي",
      createdAt: now,
      updatedAt: now,
    })
  );
});
