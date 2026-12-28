const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_selva_123";
const BOB_UID = "bob_other_456";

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

function makeSettings(userId, now) {
  return {
    userId,
    subscribedYouTube: true,
    instagramConnected: true,
    instagramHandle: "selvasbytecode",
    igAutoReel: true,
    igAutoStory: false,
    igDefaultHashtags: "#selvasbytecode #python #tamilcoding",
    notifyNewVideos: true,
    notifyAutoPost: true,
    notifyEbooks: true,
    notifyEvents: true,
    notifyInstagram: false,
    createdAt: now,
    updatedAt: now,
  };
}

function makeVideoPost(userId, now) {
  return {
    userId,
    title: "Python Functions Explained in Tamil",
    description: "Complete breakdown of parameters, return values, and scope.",
    category: "PYTHON_TAMIL",
    status: "SCHEDULED",
    scheduledAtMillis: Date.now() + 86400000,
    tags: ["python", "tamil", "bytecode"],
    crosspostInstagram: true,
    notifySubscribers: true,
    thumbnailKey: "python",
    createdAt: now,
    updatedAt: now,
  };
}

function makeEvent(userId, now) {
  return {
    userId,
    title: "Live Python ByteCode Q&A",
    description: "Ask coding questions live on stream.",
    eventType: "LIVE_STREAM",
    eventTimeMillis: Date.now() + 172800000,
    locationOrLink: "https://www.youtube.com/@selvasbytecode",
    reminderEnabled: true,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/profile/settings`).get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/profile/settings`).set(makeSettings(ALICE_UID, past)));
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/video_posts`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/events`).get());
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/ebook_downloads`).get());
});

test("Owner can create, update, and list settings, posts, events, and ebook downloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 10000);
  const later = new Date(Date.now() - 1000);

  // Profile settings
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/profile/settings`).set(makeSettings(ALICE_UID, past))
  );
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/profile/settings`).update({
      instagramHandle: "selvas_bytecode_dev",
      updatedAt: later,
    })
  );

  // Video post CRUD + list
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/video_posts/post_1`).set(makeVideoPost(ALICE_UID, past))
  );
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/video_posts/post_1`).update({
      status: "PUBLISHED",
      youtubeUrl: "https://www.youtube.com/@selvasbytecode",
      updatedAt: later,
    })
  );
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/video_posts`).get());
  await assertSucceeds(aliceDb.doc(`users/${ALICE_UID}/video_posts/post_1`).delete());

  // Channel event CRUD + list
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/events/event_1`).set(makeEvent(ALICE_UID, past))
  );
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/events/event_1`).update({
      reminderEnabled: false,
      updatedAt: later,
    })
  );
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/events`).get());

  // Ebook download tracking
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/ebook_downloads/py_tamil_guide`).set({
      userId: ALICE_UID,
      ebookKey: "py_tamil_guide",
      title: "Python Foundations in Tamil",
      downloadCount: 1,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/ebook_downloads/py_tamil_guide`).update({
      downloadCount: 2,
      updatedAt: later,
    })
  );
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/ebook_downloads`).get());
});

test("Cross-user access, extra ghost fields, @DocumentId id key, future timestamps, and immutable edits are rejected", async () => {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().doc(`users/${BOB_UID}/video_posts/bob_post`).set(makeVideoPost(BOB_UID, past));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  // Cross-user denied
  await assertFails(aliceDb.doc(`users/${BOB_UID}/video_posts/bob_post`).get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/video_posts`).get());
  await assertFails(
    aliceDb.doc(`users/${BOB_UID}/video_posts/bob_post`).update({ title: "Hijacked" })
  );

  // Ghost field & forbidden id field rejected
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/video_posts/bad_id`).set({
      ...makeVideoPost(ALICE_UID, past),
      id: "bad_id",
    })
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/video_posts/bad_ghost`).set({
      ...makeVideoPost(ALICE_UID, past),
      isAdmin: true,
    })
  );

  // Tampered future timestamp rejected
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/events/bad_time`).set(
      makeEvent(ALICE_UID, new Date(Date.now() + 60000))
    )
  );

  // Invalid enum rejected
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/video_posts/bad_enum`).set({
      ...makeVideoPost(ALICE_UID, past),
      status: "HACKED",
    })
  );

  // Immutable createdAt mutation rejected
  await assertSucceeds(
    aliceDb.doc(`users/${ALICE_UID}/video_posts/imm_test`).set(makeVideoPost(ALICE_UID, past))
  );
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/video_posts/imm_test`).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
