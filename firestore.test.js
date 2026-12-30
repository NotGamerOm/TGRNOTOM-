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
const ADMIN_UID = "admin_789";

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

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: "omwalimbe001@gmail.com",
    email_verified: true,
  });
}

function unverifiedAdminSpoofContext() {
  return testEnv.authenticatedContext("spoof_999", {
    email: "omwalimbe001@gmail.com",
    email_verified: false,
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("devices").get());
  await assertFails(unauthDb.collection("communityPosts").get());
  await assertFails(unauthDb.collection("appContent").doc("hub_config").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("savedProfiles").get());
});

test("User profile PII isolation and shadow-field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "AliceFF",
      email: "alice@example.com",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject ghost role escalation field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject Bob reading Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  // Allow verified admin reading Alice's profile
  await assertSucceeds(adminContext().firestore().collection("users").doc(ALICE_UID).get());
});

test("Saved sensitivity profiles scoped to owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const validProfile = {
    userId: ALICE_UID,
    label: "One Tap Preset",
    deviceId: "poco_x6_pro",
    deviceName: "POCO X6 Pro",
    brand: "POCO",
    ramGb: 12,
    refreshRateHz: 120,
    touchSamplingHz: 480,
    playstyle: "ONE_TAP",
    general: 185,
    redDot: 170,
    scope2x: 155,
    scope4x: 138,
    sniperScope: 92,
    freeLook: 120,
    notes: "Starting point for 120Hz",
    favorite: true,
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedProfiles").doc("prof_1").set(validProfile)
  );
  // Owner list succeeds on user subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedProfiles").get()
  );
  // Reject cross-user read and write
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("savedProfiles").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("savedProfiles").doc("prof_1").delete()
  );
  // Reject sensitivity out of bounds (> 200)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedProfiles").doc("prof_bad").set({
      ...validProfile,
      general: 250,
    })
  );
  // Reject @DocumentId `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedProfiles").doc("prof_id").set({
      ...validProfile,
      id: "prof_id",
    })
  );
  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedProfiles").doc("prof_future").set({
      ...validProfile,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
  // Partial update preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedProfiles").doc("prof_1").update({
      label: "Updated One Tap",
      favorite: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin-only devices catalog & appContent; unverified spoof rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofDb = unverifiedAdminSpoofContext().firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  const device = {
    brand: "Samsung",
    model: "Galaxy S24 Ultra",
    ramOptionsGb: [12],
    refreshRateHz: 120,
    touchSamplingHz: 240,
    screenInches: 6.8,
    chipset: "Snapdragon 8 Gen 3",
    dpiHint: 500,
    baseGeneralOffset: 6,
    releaseYear: 2024,
    createdAt: now,
    updatedAt: now,
  };

  await assertFails(aliceDb.collection("devices").doc("s24_ultra").set(device));
  await assertFails(spoofDb.collection("devices").doc("s24_ultra").set(device));
  await assertSucceeds(adminDb.collection("devices").doc("s24_ultra").set(device));
  await assertSucceeds(aliceDb.collection("devices").get());

  const content = {
    headline: "OB50 Sensitivity Hub",
    announcement: "New flagship specs added.",
    featuredTip: "Start low and adjust by 5 points.",
    creatorNote: "By TGRNOTOM",
    updatedBy: ADMIN_UID,
    updatedAt: now,
  };
  await assertFails(aliceDb.collection("appContent").doc("hub_config").set(content));
  await assertFails(spoofDb.collection("appContent").doc("hub_config").set(content));
  await assertSucceeds(adminDb.collection("appContent").doc("hub_config").set(content));
  await assertSucceeds(aliceDb.collection("appContent").doc("hub_config").get());
});

test("Community posts, atomic likes, comments, and admin moderation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  const post = {
    authorId: ALICE_UID,
    authorName: "AliceFF",
    deviceName: "OnePlus 12",
    brand: "OnePlus",
    ramGb: 16,
    playstyle: "RUSHER",
    title: "Smooth Rusher Setup",
    body: "Balanced starting point for close range SMGs.",
    general: 178,
    redDot: 164,
    scope2x: 148,
    scope4x: 128,
    sniperScope: 86,
    freeLook: 118,
    likesCount: 0,
    commentsCount: 0,
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(aliceDb.collection("communityPosts").doc("post_1").set(post));
  // Spoofing initial likesCount fails
  await assertFails(aliceDb.collection("communityPosts").doc("post_2").set({ ...post, likesCount: 99 }));

  // Bob likes post_1 via atomic batch
  const likeBatch = bobDb.batch();
  likeBatch.set(
    bobDb.collection("communityPosts").doc("post_1").collection("likes").doc(BOB_UID),
    { userId: BOB_UID, createdAt: new Date(Date.now() - 1000) }
  );
  likeBatch.update(
    bobDb.collection("communityPosts").doc("post_1"),
    { likesCount: 1, updatedAt: new Date(Date.now() - 1000) }
  );
  await assertSucceeds(likeBatch.commit());

  // Bob cannot delete Alice's post
  await assertFails(bobDb.collection("communityPosts").doc("post_1").delete());

  // Bob can comment
  const commentBatch = bobDb.batch();
  commentBatch.set(
    bobDb.collection("communityPosts").doc("post_1").collection("comments").doc("c1"),
    { authorId: BOB_UID, authorName: "Bob", body: "Works nicely!", createdAt: new Date(Date.now() - 1000) }
  );
  commentBatch.update(
    bobDb.collection("communityPosts").doc("post_1"),
    { commentsCount: 1, updatedAt: new Date(Date.now() - 1000) }
  );
  await assertSucceeds(commentBatch.commit());

  // Admin can delete inappropriate post
  await assertSucceeds(adminDb.collection("communityPosts").doc("post_1").delete());
});

test("Device submissions enforce owner scoping and admin review", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  const submission = {
    userId: ALICE_UID,
    authorName: "AliceFF",
    brand: "iQOO",
    model: "iQOO Neo 10",
    ramGb: 12,
    refreshRateHz: 144,
    touchSamplingHz: 480,
    notes: "Please add 12GB variant",
    status: "PENDING",
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(aliceDb.collection("deviceSubmissions").doc("sub_1").set(submission));
  await assertFails(aliceDb.collection("deviceSubmissions").doc("sub_bad").set({ ...submission, status: "APPROVED" }));

  // Alice's scoped query succeeds; unfiltered query fails
  await assertSucceeds(aliceDb.collection("deviceSubmissions").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("deviceSubmissions").get());
  await assertFails(bobDb.collection("deviceSubmissions").doc("sub_1").get());

  // Admin can list all and approve
  await assertSucceeds(adminDb.collection("deviceSubmissions").get());
  await assertSucceeds(
    adminDb.collection("deviceSubmissions").doc("sub_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
