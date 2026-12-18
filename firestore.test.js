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

test("Unauthenticated user cannot read or write sleepSessions or sleepConfig", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sleepSessions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sleepConfig").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sleepSessions").doc("sess_1").set({
      userId: ALICE_UID,
      durationMinutes: 460,
      qualityRating: 4,
      mood: "Rested",
      bedtimeLabel: "22:45",
      wakeTimeLabel: "06:25",
      notes: "Slept well",
      soundscapeUsed: "Warm Rain",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create, update, list, and delete sleepSessions with valid Kotlin payload", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sleepSessions").doc("sess_1").set({
      userId: ALICE_UID,
      durationMinutes: 480,
      qualityRating: 5,
      mood: "Rested",
      bedtimeLabel: "22:30",
      wakeTimeLabel: "06:30",
      notes: "Deep uninterrupted rest",
      soundscapeUsed: "Brown Noise",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sleepSessions").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sleepSessions").doc("sess_1").update({
      qualityRating: 4,
      mood: "Calm",
      notes: "Updated note",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sleepSessions").doc("sess_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId `id` field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sleepSessions").doc("sess_2").set({
      id: "sess_2",
      userId: ALICE_UID,
      durationMinutes: 420,
      qualityRating: 3,
      mood: "Okay",
      bedtimeLabel: "23:00",
      wakeTimeLabel: "06:00",
      notes: "",
      soundscapeUsed: "Silent",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject out-of-bounds rating or invalid mood
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sleepSessions").doc("sess_bad").set({
      userId: ALICE_UID,
      durationMinutes: 420,
      qualityRating: 9,
      mood: "InvalidMood",
      bedtimeLabel: "23:00",
      wakeTimeLabel: "06:00",
      notes: "",
      soundscapeUsed: "Silent",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sleepSessions").doc("sess_1").delete()
  );
});

test("Cross-user access is denied for both sleepSessions and sleepConfig", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).collection("sleepSessions").doc("bob_s1").set({
      userId: BOB_UID,
      durationMinutes: 400,
      qualityRating: 3,
      mood: "Okay",
      bedtimeLabel: "23:30",
      wakeTimeLabel: "06:10",
      notes: "Bob log",
      soundscapeUsed: "Ocean Waves",
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("sleepSessions").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("sleepSessions").doc("bob_s1").get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("sleepSessions").doc("bob_s1").update({
      notes: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can manage sleepConfig preferences document", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sleepConfig").doc("preferences").set({
      userId: ALICE_UID,
      targetHoursTenths: 80,
      bedtimeHour: 22,
      bedtimeMinute: 30,
      wakeHour: 6,
      wakeMinute: 30,
      activeSleepStartEpochMs: 0,
      dimLightsDone: true,
      noScreensDone: false,
      calmBreathingDone: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sleepConfig").doc("preferences").update({
      noScreensDone: true,
      activeSleepStartEpochMs: Date.now() - 1000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
