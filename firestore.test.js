const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_lifter_123";
const BOB_UID = "bob_lifter_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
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

test("Unauthenticated users cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("routines").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("workouts").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("routines")
      .doc("r1")
      .set({
        userId: ALICE_UID,
        folderId: "",
        title: "Push A",
        notes: "",
        dayTag: "Mon",
        sortOrder: 0,
        exercises: [],
        createdAt: pastDate(),
        updatedAt: pastDate(),
      })
  );
});

test("UserProfile: owner can create, read, and partially update; blocks cross-user and shadow fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      weightUnit: "KG",
      distanceUnit: "KM",
      measurementUnit: "CM",
      defaultRestSeconds: 90,
      rpeEnabled: true,
      seededDefaults: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      weightUnit: "LBS",
      defaultRestSeconds: 120,
      updatedAt: pastDate(1000),
    })
  );

  // Reject immutable createdAt tamper
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Reject shadow field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Future Alice",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("RoutineFolders & Unlimited Routines: owner CRUD succeeds; cross-user & @DocumentId 'id' field fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  // Create folder
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("routineFolders")
      .doc("folder_ppl")
      .set({
        userId: ALICE_UID,
        name: "6-Day Push / Pull / Legs",
        sortOrder: 0,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Create 6 routines (proving no artificial limit)
  for (let i = 1; i <= 6; i++) {
    await assertSucceeds(
      aliceDb
        .collection("users")
        .doc(ALICE_UID)
        .collection("routines")
        .doc(`routine_day_${i}`)
        .set({
          userId: ALICE_UID,
          folderId: "folder_ppl",
          title: `Day ${i} Split`,
          notes: "Progressive overload",
          dayTag: `Day ${i}`,
          sortOrder: i - 1,
          exercises: [
            {
              exerciseId: "bench_press_barbell",
              exerciseName: "Bench Press (Barbell)",
              muscleGroup: "Chest",
              equipment: "Barbell",
              notes: "",
              restSeconds: 120,
              supersetId: "",
              sets: [
                {
                  setType: "NORMAL",
                  targetWeightKg: 80,
                  targetReps: 8,
                  targetRpe: 8,
                },
              ],
            },
          ],
          createdAt: created,
          updatedAt: created,
        })
    );
  }

  // Owner list succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("routines").get()
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("routines")
      .doc("routine_day_1")
      .update({
        title: "Day 1 - Push A",
        updatedAt: pastDate(1000),
      })
  );

  // Reject extra 'id' field in payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("routines")
      .doc("routine_bad")
      .set({
        id: "routine_bad",
        userId: ALICE_UID,
        folderId: "",
        title: "Bad Routine",
        notes: "",
        dayTag: "",
        sortOrder: 0,
        exercises: [],
        createdAt: created,
        updatedAt: created,
      })
  );

  // Cross-user read & write denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("routines").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("routines")
      .doc("routine_day_1")
      .delete()
  );
});

test("Workouts, CustomExercises, and BodyMeasurements: owner CRUD succeeds and invalid inputs fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  // WorkoutLog create & list
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workouts")
      .doc("wk_1")
      .set({
        userId: ALICE_UID,
        title: "Push A",
        routineId: "routine_day_1",
        notes: "Felt strong",
        startedAtEpochMs: Date.now() - 3600000,
        durationSeconds: 3200,
        totalVolumeKg: 6420.5,
        totalSets: 18,
        totalReps: 162,
        prCount: 2,
        muscleGroups: ["Chest", "Shoulders", "Triceps"],
        exercises: [
          {
            exerciseId: "bench_press_barbell",
            exerciseName: "Bench Press (Barbell)",
            muscleGroup: "Chest",
            equipment: "Barbell",
            notes: "",
            supersetId: "",
            sets: [
              {
                setType: "NORMAL",
                weightKg: 82.5,
                reps: 8,
                rpe: 8.5,
                completed: true,
                prWeight: true,
                prVolume: false,
                prOneRm: true,
              },
            ],
          },
        ],
        createdAt: created,
        updatedAt: created,
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("workouts")
      .orderBy("startedAtEpochMs", "desc")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("workouts").get()
  );

  // CustomExercise create & update
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customExercises")
      .doc("ex_custom_1")
      .set({
        userId: ALICE_UID,
        name: "Weighted Ring Dip",
        muscleGroup: "Chest",
        secondaryMuscles: ["Triceps", "Shoulders"],
        equipment: "Bodyweight",
        exerciseType: "WEIGHT_REPS",
        instructions: "Control eccentric, full lockout.",
        createdAt: created,
        updatedAt: created,
      })
  );
  // Reject invalid exerciseType enum
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("customExercises")
      .doc("ex_bad")
      .set({
        userId: ALICE_UID,
        name: "Invalid",
        muscleGroup: "Chest",
        secondaryMuscles: [],
        equipment: "Barbell",
        exerciseType: "INVALID_TYPE",
        instructions: "",
        createdAt: created,
        updatedAt: created,
      })
  );

  // BodyMeasurement create with subset of optional numeric fields (nulls filtered out)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("measurements")
      .doc("m_1")
      .set({
        userId: ALICE_UID,
        recordedAtEpochMs: Date.now() - 2000,
        bodyWeightKg: 78.4,
        bodyFatPercent: 13.5,
        waistCm: 81.0,
        notes: "Morning fasted",
        createdAt: created,
        updatedAt: created,
      })
  );
  // Reject out-of-bounds bodyFatPercent
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("measurements")
      .doc("m_bad")
      .set({
        userId: ALICE_UID,
        recordedAtEpochMs: Date.now() - 2000,
        bodyFatPercent: 150,
        createdAt: created,
        updatedAt: created,
      })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("measurements").get()
  );
});
