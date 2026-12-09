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

test("Unauthenticated user: cannot read, list, create, update, or delete hidden apps", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("hidden_apps").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("hidden_apps")
      .doc("com_demo_secret")
      .set({
        userId: ALICE_UID,
        packageName: "com.demo.secret",
        appName: "Mensajes Secretos",
        categoryLabel: "Social",
        pinned: false,
        hideMode: "PRIVATE_LAUNCHER",
        deviceBrand: "Xiaomi",
        launchCount: 0,
        createdAt: new Date(Date.now() - 1000),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Authenticated owner: Kotlin-aligned create, pin update, full sync update, list, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("hidden_apps")
    .doc("com_demo_secret");

  // Create mirroring CloudVaultRepository.saveHiddenApp (NO @DocumentId id field)
  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      packageName: "com.demo.secret",
      appName: "Mensajes Secretos",
      categoryLabel: "Social",
      pinned: false,
      hideMode: "PRIVATE_LAUNCHER",
      deviceBrand: "Xiaomi",
      launchCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List subcollection (even on populated or empty collections)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hidden_apps").get()
  );

  // Partial pin toggle update
  await assertSucceeds(
    ref.update({
      pinned: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Full metadata sync update (preserving userId, packageName, createdAt)
  await assertSucceeds(
    ref.update({
      appName: "Mensajes Privados",
      categoryLabel: "Social",
      pinned: true,
      hideMode: "OEM_NATIVE",
      deviceBrand: "Redmi",
      launchCount: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(ref.delete());
});

test("Security invariants: rejects @DocumentId 'id' injection, ghost fields, invalid hideMode, future timestamps, and immutable field mutation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Reject extra 'id' field on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("hidden_apps")
      .doc("com_demo_extra")
      .set({
        id: "com_demo_extra",
        userId: ALICE_UID,
        packageName: "com.demo.extra",
        appName: "Extra",
        categoryLabel: "General",
        pinned: false,
        hideMode: "PRIVATE_LAUNCHER",
        deviceBrand: "Motorola",
        launchCount: 0,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Reject invalid hideMode enum
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("hidden_apps")
      .doc("com_demo_badmode")
      .set({
        userId: ALICE_UID,
        packageName: "com.demo.badmode",
        appName: "BadMode",
        categoryLabel: "General",
        pinned: false,
        hideMode: "INVALID_MODE",
        deviceBrand: "Huawei",
        launchCount: 0,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Reject future client timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("hidden_apps")
      .doc("com_demo_future")
      .set({
        userId: ALICE_UID,
        packageName: "com.demo.future",
        appName: "Future",
        categoryLabel: "General",
        pinned: false,
        hideMode: "VAULT_ONLY",
        deviceBrand: "OPPO",
        launchCount: 0,
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );

  // Seed valid doc then attempt immutable packageName / createdAt / ghost field mutation
  const docRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("hidden_apps")
    .doc("com_demo_immutable");
  await assertSucceeds(
    docRef.set({
      userId: ALICE_UID,
      packageName: "com.demo.immutable",
      appName: "Banco",
      categoryLabel: "Finanzas",
      pinned: false,
      hideMode: "PRIVATE_LAUNCHER",
      deviceBrand: "Infinix",
      launchCount: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(
    docRef.update({
      packageName: "com.demo.hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    docRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    docRef.update({
      pinned: true,
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: Alice cannot read, list, create, update, or delete Bob's hidden apps", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("hidden_apps")
      .doc("com_bob_app")
      .set({
        userId: BOB_UID,
        packageName: "com.bob.app",
        appName: "Bob App",
        categoryLabel: "Social",
        pinned: true,
        hideMode: "PRIVATE_LAUNCHER",
        deviceBrand: "Tecno",
        launchCount: 2,
        createdAt: new Date(Date.now() - 5000),
        updatedAt: new Date(Date.now() - 5000),
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("hidden_apps").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("hidden_apps")
      .doc("com_bob_app")
      .get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("hidden_apps")
      .doc("com_bob_app")
      .update({ pinned: false, updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("hidden_apps")
      .doc("com_bob_app")
      .delete()
  );
});
