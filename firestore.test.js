const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

function validProfilePayload(uid, overrides = {}) {
  const past = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Alice Star",
    email: "alice@example.com",
    zodiacSign: "LIBRA",
    subscriptionStatus: "free",
    subscriptionPlanId: "",
    singleCredits: 0,
    weeklySixSpreadUsed: 0,
    weeklyResetEpochMs: 0,
    renewalEpochMs: 0,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validReadingPayload(uid, overrides = {}) {
  const past = new Date(Date.now() - 2000);
  return {
    userId: uid,
    spreadId: "starlight_compass",
    spreadTitle: "Starlight Compass",
    cardCount: 6,
    intention: "Inner Growth",
    paymentSource: "single_299",
    drawnCards: [
      {
        cardId: "major_17",
        cardName: "The Star",
        arcana: "Major Arcana",
        suit: "Major",
        numeral: "XVII",
        positionLabel: "Core Energy",
        reversed: false,
        keywords: "Hope, Renewal",
        meaning: "A luminous season of restoration.",
      },
    ],
    summaryHeadline: "Quiet Renewal Ahead",
    summaryTheme: "Clear perspective emerges from stillness.",
    summaryInterplay: "The Star anchors every shift toward healing.",
    summaryGuidance: "Trust one calm decision before nightfall.",
    positionInsights: ["Core Energy: Renewed clarity."],
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validHoroscopePayload(uid, overrides = {}) {
  const past = new Date(Date.now() - 2000);
  return {
    userId: uid,
    dateKey: "2026-12-29",
    zodiacSign: "LIBRA",
    moonPhase: "Waning Gibbous",
    headline: "Equilibrium Under Silver Light",
    overview: "Harmony returns to unfinished conversations.",
    loveInsight: "Listen beyond spoken words.",
    careerInsight: "Refine one key proposal.",
    wellnessInsight: "Prioritize deep rest.",
    luckyElement: "Air",
    luckyNumber: 7,
    mantra: "I meet change with calm grace.",
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validPaymentPayload(uid, overrides = {}) {
  const past = new Date(Date.now() - 2000);
  return {
    userId: uid,
    itemType: "single_reading",
    description: "Single Tarot Reading (Starlight Compass)",
    amountCents: 299,
    currency: "USD",
    status: "succeeded",
    paymentMode: "play_billing_sandbox",
    referenceId: "gpa_test_123456",
    createdAt: past,
    ...overrides,
  };
}

test("Unauthenticated users cannot read or write any user documents", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("readings").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("horoscopes").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("payments").get()
  );
});

test("Owner can create and update profile; ghost fields and immutable mutations fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(ref.set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(ref.get());
  await assertSucceeds(
    ref.update({
      zodiacSign: "SCORPIO",
      singleCredits: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field rejected on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .set(validProfilePayload(BOB_UID, { isAdmin: true }))
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Tampered future timestamp rejected
  await assertFails(
    ref.update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // List on /users denied
  await assertFails(aliceDb.collection("users").get());
});

test("Cross-user reads and writes are strictly denied across all subcollections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("readings")
      .doc("r1")
      .set(validReadingPayload(BOB_UID));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("horoscopes")
      .doc("2026-12-29_LIBRA")
      .set(validHoroscopePayload(BOB_UID));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("payments")
      .doc("p1")
      .set(validPaymentPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("readings").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("horoscopes").doc("2026-12-29_LIBRA").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("payments").doc("p1").get()
  );
});

test("Owner can CRUD readings and horoscopes, and list empty subcollections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const readingsCol = aliceDb.collection("users").doc(ALICE_UID).collection("readings");
  const horoscopesCol = aliceDb.collection("users").doc(ALICE_UID).collection("horoscopes");

  // Empty list queries must succeed
  await assertSucceeds(readingsCol.get());
  await assertSucceeds(horoscopesCol.get());

  // Reading create/read/update/delete
  await assertSucceeds(readingsCol.doc("reading_1").set(validReadingPayload(ALICE_UID)));
  await assertSucceeds(readingsCol.orderBy("createdAt", "desc").get());
  await assertSucceeds(
    readingsCol.doc("reading_1").update({
      summaryHeadline: "Updated Guidance",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(readingsCol.doc("reading_1").delete());

  // Reject extra `id` field matching @DocumentId rule
  await assertFails(
    readingsCol.doc("reading_2").set(validReadingPayload(ALICE_UID, { id: "reading_2" }))
  );

  // Horoscope create/read/delete
  await assertSucceeds(
    horoscopesCol.doc("2026-12-29_LIBRA").set(validHoroscopePayload(ALICE_UID))
  );
  await assertSucceeds(horoscopesCol.doc("2026-12-29_LIBRA").get());
  await assertFails(
    horoscopesCol
      .doc("2026-12-29_INVALID")
      .set(validHoroscopePayload(ALICE_UID, { dateKey: "bad-date" }))
  );
  await assertSucceeds(horoscopesCol.doc("2026-12-29_LIBRA").delete());
});

test("Payment receipts are append-only and cannot be modified or deleted", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const paymentsCol = aliceDb.collection("users").doc(ALICE_UID).collection("payments");

  await assertSucceeds(paymentsCol.doc("pay_1").set(validPaymentPayload(ALICE_UID)));
  await assertSucceeds(paymentsCol.get());
  await assertFails(paymentsCol.doc("pay_1").update({ amountCents: 0 }));
  await assertFails(paymentsCol.doc("pay_1").delete());
});
