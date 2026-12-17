const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const HOST_UID = "host_teacher_1";
const STUDENT_UID = "student_team_2";
const OUTSIDER_UID = "outsider_3";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validRoomPayload(hostUid, roomCode, timestamp) {
  return {
    hostUid,
    roomCode,
    title: "Sfida 2B - I Narratori",
    status: "waiting",
    currentQuestionIndex: 0,
    totalQuestions: 8,
    secondsPerQuestion: 25,
    teamCount: 2,
    teamRedName: "Squadra Rossa",
    teamBlueName: "Squadra Blu",
    teamGreenName: "Squadra Verde",
    teamAmberName: "Squadra Oro",
    teamRedScore: 0,
    teamBlueScore: 0,
    teamGreenScore: 0,
    teamAmberScore: 0,
    roundOpen: false,
    lastAnswerTeam: "",
    lastAnswerCorrect: false,
    memberUids: [hostUid],
    createdAt: timestamp,
    updatedAt: timestamp,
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

test("Unauthenticated user cannot read or write classroom_games or user progress", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("classroom_games").doc("NAR202").get());
  await assertFails(
    unauthDb
      .collection("classroom_games")
      .doc("NAR202")
      .set(validRoomPayload(HOST_UID, "NAR202", now))
  );
  await assertFails(
    unauthDb.collection("users").doc(HOST_UID).collection("progress").doc("main").get()
  );
});

test("Host creates room, student joins, host starts round, member answers, and finished room locks", async () => {
  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const outsiderDb = testEnv.authenticatedContext(OUTSIDER_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Host creates room (no @DocumentId 'id' field)
  await assertSucceeds(
    hostDb
      .collection("classroom_games")
      .doc("NAR202")
      .set(validRoomPayload(HOST_UID, "NAR202", created))
  );

  // Reject ghost field on create
  await assertFails(
    hostDb
      .collection("classroom_games")
      .doc("NAR203")
      .set({
        ...validRoomPayload(HOST_UID, "NAR203", created),
        isAdmin: true,
      })
  );

  // Reject future timestamp
  await assertFails(
    hostDb
      .collection("classroom_games")
      .doc("NAR204")
      .set(validRoomPayload(HOST_UID, "NAR204", new Date(Date.now() + 60000)))
  );

  // Student joins room by adding own UID
  await assertSucceeds(
    studentDb
      .collection("classroom_games")
      .doc("NAR202")
      .update({
        memberUids: [HOST_UID, STUDENT_UID],
        updatedAt: new Date(Date.now() - 5000),
      })
  );

  // Student cannot start game or hijack host controls
  await assertFails(
    studentDb
      .collection("classroom_games")
      .doc("NAR202")
      .update({
        status: "active",
        roundOpen: true,
        updatedAt: new Date(Date.now() - 4000),
      })
  );

  // Host starts round
  await assertSucceeds(
    hostDb
      .collection("classroom_games")
      .doc("NAR202")
      .update({
        status: "active",
        roundOpen: true,
        updatedAt: new Date(Date.now() - 3000),
      })
  );

  // Joined student submits team answer during open round
  await assertSucceeds(
    studentDb
      .collection("classroom_games")
      .doc("NAR202")
      .update({
        teamBlueScore: 150,
        roundOpen: false,
        lastAnswerTeam: "Squadra Blu",
        lastAnswerCorrect: true,
        updatedAt: new Date(Date.now() - 2000),
      })
  );

  // Outsider (not in memberUids) cannot submit team answer
  await assertFails(
    outsiderDb
      .collection("classroom_games")
      .doc("NAR202")
      .update({
        teamRedScore: 999,
        roundOpen: false,
        lastAnswerTeam: "Squadra Rossa",
        lastAnswerCorrect: true,
        updatedAt: new Date(Date.now() - 1500),
      })
  );

  // Host finishes game
  await assertSucceeds(
    hostDb
      .collection("classroom_games")
      .doc("NAR202")
      .update({
        status: "finished",
        roundOpen: false,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Terminal state locking: nobody can mutate finished game
  await assertFails(
    hostDb
      .collection("classroom_games")
      .doc("NAR202")
      .update({
        teamRedScore: 500,
        updatedAt: new Date(Date.now() - 500),
      })
  );
});

test("Filtered memberUids list query succeeds while unfiltered list query fails", async () => {
  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const created = new Date(Date.now() - 5000);
  await assertSucceeds(
    hostDb
      .collection("classroom_games")
      .doc("LAB123")
      .set(validRoomPayload(HOST_UID, "LAB123", created))
  );

  await assertSucceeds(
    hostDb
      .collection("classroom_games")
      .where("memberUids", "array-contains", HOST_UID)
      .get()
  );

  await assertFails(hostDb.collection("classroom_games").get());
});

test("User progress sync is strictly scoped to owner UID", async () => {
  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const studentDb = testEnv.authenticatedContext(STUDENT_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    hostDb
      .collection("users")
      .doc(HOST_UID)
      .collection("progress")
      .doc("main")
      .set({
        userId: HOST_UID,
        totalXp: 350,
        completedSections: 4,
        bestFinalScore: 90,
        updatedAt: now,
      })
  );

  await assertSucceeds(
    hostDb.collection("users").doc(HOST_UID).collection("progress").get()
  );

  await assertFails(
    studentDb.collection("users").doc(HOST_UID).collection("progress").doc("main").get()
  );

  await assertFails(
    studentDb
      .collection("users")
      .doc(HOST_UID)
      .collection("progress")
      .doc("main")
      .update({ totalXp: 9999, updatedAt: now })
  );
});
