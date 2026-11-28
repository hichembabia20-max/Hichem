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

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("flashcards")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quiz_results")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("flashcards")
      .doc("card_1")
      .set({
        userId: ALICE_UID,
        arabicText: "مَرْحَبًا",
        meaning: "مرحباً / Hello",
        transliteration: "marhaban",
        exampleNote: "",
        category: "greetings",
        masteryLevel: 0,
        reviewCount: 0,
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("UserProgress: owner create, partial update, immutable/bounds/cross-user guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set({
        userId: ALICE_UID,
        displayName: "أحمد",
        xp: 0,
        streakDays: 1,
        quizzesCompleted: 0,
        totalCorrectAnswers: 0,
        masteredLetters: [],
        learnedWords: [],
        lastPracticeDate: "2026-11-28",
        createdAt: past,
        updatedAt: past,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        xp: 50,
        masteredLetters: ["alif", "baa"],
        learnedWords: ["w_marhaban"],
        quizzesCompleted: 1,
        totalCorrectAnswers: 5,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject cross-user read and write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .update({ xp: 999, updatedAt: new Date(Date.now() - 1000) })
  );

  // Reject immutable createdAt modification and ghost fields
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        createdAt: new Date(Date.now() - 500),
        updatedAt: new Date(Date.now() - 500),
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        isAdmin: true,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        xp: 75,
        updatedAt: new Date(Date.now() + 60000),
      })
  );
});

test("Flashcards: owner CRUD, list query, partial updates, and schema validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  const cardsRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("flashcards");

  // Create without @DocumentId `id` field
  await assertSucceeds(
    cardsRef.doc("card_1").set({
      userId: ALICE_UID,
      arabicText: "شُكْرًا",
      meaning: "Thank you / امتنان",
      transliteration: "shukran",
      exampleNote: "شُكْرًا جَزِيلًا",
      category: "greetings",
      masteryLevel: 0,
      reviewCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // List query matching Kotlin repository
  await assertSucceeds(cardsRef.orderBy("createdAt", "desc").get());

  // Partial review update
  await assertSucceeds(
    cardsRef.doc("card_1").update({
      masteryLevel: 3,
      reviewCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial content edit update
  await assertSucceeds(
    cardsRef.doc("card_1").update({
      arabicText: "شُكْرًا جَزِيلًا",
      meaning: "Thank you very much",
      transliteration: "shukran jazeelan",
      exampleNote: "تُقال للشكر الجزيل",
      category: "greetings",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject storing `id` inside payload
  await assertFails(
    cardsRef.doc("card_2").set({
      id: "card_2",
      userId: ALICE_UID,
      arabicText: "كِتَاب",
      meaning: "Book",
      transliteration: "kitaab",
      exampleNote: "",
      category: "school",
      masteryLevel: 0,
      reviewCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject invalid masteryLevel > 5
  await assertFails(
    cardsRef.doc("card_1").update({
      masteryLevel: 6,
      reviewCount: 3,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Cross-user isolation on subcollection
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("flashcards").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("flashcards")
      .doc("card_1")
      .delete()
  );

  await assertSucceeds(cardsRef.doc("card_1").delete());
});

test("QuizResults: owner create/list allowed, update denied, score bounds enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 3000);

  const resultsRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("quiz_results");

  await assertSucceeds(
    resultsRef.doc("quiz_1").set({
      userId: ALICE_UID,
      mode: "letters",
      score: 4,
      totalQuestions: 5,
      xpEarned: 40,
      createdAt: past,
    })
  );

  await assertSucceeds(resultsRef.orderBy("createdAt", "desc").limit(20).get());

  // Quiz results are immutable
  await assertFails(resultsRef.doc("quiz_1").update({ score: 5 }));

  // Reject score > totalQuestions
  await assertFails(
    resultsRef.doc("quiz_2").set({
      userId: ALICE_UID,
      mode: "vocabulary",
      score: 6,
      totalQuestions: 5,
      xpEarned: 60,
      createdAt: past,
    })
  );

  // Reject invalid mode
  await assertFails(
    resultsRef.doc("quiz_3").set({
      userId: ALICE_UID,
      mode: "cheating",
      score: 5,
      totalQuestions: 5,
      xpEarned: 50,
      createdAt: past,
    })
  );

  // Cross-user isolation
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("quiz_results").get()
  );
});
