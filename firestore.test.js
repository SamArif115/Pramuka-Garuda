const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DATABASE_ID = "ai-studio-android-pramukag-4f2b4539-856e-40ce-8201-21ae6717bbcb";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTimestamp() {
  return new Date(Date.now() - 2000);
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

test("Unauthenticated user cannot read or write user profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Anon",
      school: "SMP 1",
      gudep: "01.001",
      userLevel: "Siaga",
      isRegistered: true,
      adminAccess: false,
      adsRemoved: false,
      createdAt: pastTimestamp(),
      updatedAt: pastTimestamp(),
    })
  );
});

test("Owner can register profile once and cannot reset isRegistered to false", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      fullName: "Budi Santoso",
      school: "SMA Garuda",
      gudep: "01.023",
      userLevel: "Pembina",
      isRegistered: true,
      adminAccess: false,
      adsRemoved: false,
      createdAt: pastTimestamp(),
      updatedAt: pastTimestamp(),
    })
  );

  await assertSucceeds(
    profileRef.update({
      adminAccess: true,
      adminAccessExpireDate: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000),
      updatedAt: pastTimestamp(),
    })
  );

  await assertFails(
    profileRef.update({
      adminAccessExpireDate: "invalid-date-string",
      updatedAt: pastTimestamp(),
    })
  );

  await assertSucceeds(
    profileRef.update({
      websiteUrl: "https://pramuka-garuda.web.app",
      updatedAt: pastTimestamp(),
    })
  );

  await assertFails(
    profileRef.update({
      websiteUrl: "https://" + "a".repeat(310),
      updatedAt: pastTimestamp(),
    })
  );

  await assertFails(
    profileRef.update({
      isRegistered: false,
      updatedAt: pastTimestamp(),
    })
  );

  await assertFails(
    profileRef.update({
      ghostField: "hack",
      updatedAt: pastTimestamp(),
    })
  );
});

test("Cross-user access to profile, materials, and managed_accounts is rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore(DATABASE_ID);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Pramuka",
      school: "SMP 2",
      gudep: "02.001",
      userLevel: "Penggalang",
      isRegistered: true,
      adminAccess: false,
      adsRemoved: false,
      createdAt: pastTimestamp(),
      updatedAt: pastTimestamp(),
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("materials")
      .doc("mat_01")
      .set({
        userId: ALICE_UID,
        title: "Sandi Morse",
        category: "Sandi",
        targetLevel: "Penggalang",
        content: "Dasar sandi titik dan strip.",
        createdAt: pastTimestamp(),
        updatedAt: pastTimestamp(),
      })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("materials").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("managed_accounts")
      .doc("acc_01")
      .set({
        userId: ALICE_UID,
        fullName: "Pembina Baru",
        school: "SMA 1",
        gudep: "01.010",
        userLevel: "Pembina",
        createdAt: pastTimestamp(),
        updatedAt: pastTimestamp(),
      })
  );
});
