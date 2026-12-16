const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_cloud_123";
const BOB_UID = "bob_cloud_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validPhonePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    name: "Primary iPhone",
    profileId: "iphone_16_pro_max",
    osFamily: "IOS",
    deviceModel: "iPhone 16 Pro Max",
    osVersion: "iOS 18.4",
    region: "Singapore",
    ramGb: 12,
    storageGb: 256,
    refreshHz: 120,
    status: "RUNNING",
    foreverMode: true,
    darkAppearance: true,
    wallpaperIndex: 0,
    installedApps: ["Browser", "Terminal", "Notes", "Calculator", "App Library", "Settings"],
    notesText: "Cloud phone ready forever.",
    uptimeMinutes: 42,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validSnapshotPayload(uid, phoneId, overrides = {}) {
  const now = new Date(Date.now() - 1000);
  return {
    userId: uid,
    phoneId,
    phoneName: "Primary iPhone",
    deviceModel: "iPhone 16 Pro Max",
    osFamily: "IOS",
    label: "Clean iOS 18 State",
    installedApps: ["Browser", "Terminal", "Notes"],
    notesText: "Snapshot notes",
    sizeMb: 480,
    createdAt: now,
    updatedAt: now,
    ...overrides,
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

test("Unauthenticated user: cannot read or write cloud_phones or snapshots", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cloud_phones").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("cloud_phones").doc("phone_1").set(validPhonePayload(ALICE_UID))
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("snapshots").get());
});

test("Authenticated owner: valid CloudPhone create, partial updates, list, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const phonesCol = aliceDb.collection("users").doc(ALICE_UID).collection("cloud_phones");

  // Empty list query succeeds (no existing() dependency in allow list)
  await assertSucceeds(phonesCol.get());

  // Create
  await assertSucceeds(phonesCol.doc("phone_1").set(validPhonePayload(ALICE_UID)));

  // Action 1: Power / status / uptime / forever toggle
  await assertSucceeds(
    phonesCol.doc("phone_1").update({
      status: "STANDBY",
      foreverMode: true,
      uptimeMinutes: 120,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Action 2: Rename / region / specs
  await assertSucceeds(
    phonesCol.doc("phone_1").update({
      name: "Work iPhone 16",
      region: "Tokyo",
      ramGb: 16,
      storageGb: 512,
      refreshHz: 144,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Action 3: Virtual OS state
  await assertSucceeds(
    phonesCol.doc("phone_1").update({
      darkAppearance: false,
      wallpaperIndex: 2,
      installedApps: ["Browser", "Terminal", "Notes", "Chess"],
      notesText: "Updated cloud notes",
      updatedAt: new Date(Date.now() - 100),
    })
  );

  await assertSucceeds(phonesCol.get());
  await assertSucceeds(phonesCol.doc("phone_1").delete());
});

test("Security bounds: rejects ghost fields, id field, future timestamps, invalid osFamily, and cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const alicePhones = aliceDb.collection("users").doc(ALICE_UID).collection("cloud_phones");

  await assertSucceeds(alicePhones.doc("phone_1").set(validPhonePayload(ALICE_UID)));

  // Ghost field / Shadow update rejected
  await assertFails(
    alicePhones.doc("phone_2").set(validPhonePayload(ALICE_UID, { isVip: true }))
  );

  // @DocumentId `id` field inside body rejected
  await assertFails(
    alicePhones.doc("phone_3").set(validPhonePayload(ALICE_UID, { id: "phone_3" }))
  );

  // Future timestamp rejected
  await assertFails(
    alicePhones.doc("phone_4").set(validPhonePayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );

  // Invalid osFamily rejected
  await assertFails(
    alicePhones.doc("phone_5").set(validPhonePayload(ALICE_UID, { osFamily: "WINDOWS" }))
  );

  // Immutable createdAt mutation rejected
  await assertFails(
    alicePhones.doc("phone_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cloud_phones").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cloud_phones").doc("phone_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cloud_phones").doc("phone_1").update({
      name: "Hijacked",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Snapshots: requires existing parent phoneId, supports create/rename/delete, blocks cross-user", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const alicePhones = aliceDb.collection("users").doc(ALICE_UID).collection("cloud_phones");
  const aliceSnaps = aliceDb.collection("users").doc(ALICE_UID).collection("snapshots");

  // Orphan snapshot (non-existent phoneId) rejected
  await assertFails(aliceSnaps.doc("snap_orphan").set(validSnapshotPayload(ALICE_UID, "missing_phone")));

  // Create parent phone then snapshot
  await assertSucceeds(alicePhones.doc("phone_1").set(validPhonePayload(ALICE_UID)));
  await assertSucceeds(aliceSnaps.doc("snap_1").set(validSnapshotPayload(ALICE_UID, "phone_1")));

  // Rename snapshot
  await assertSucceeds(
    aliceSnaps.doc("snap_1").update({
      label: "Gaming Backup",
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Cross-user snapshot read denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("snapshots").get());

  // Delete snapshot
  await assertSucceeds(aliceSnaps.doc("snap_1").delete());
});
