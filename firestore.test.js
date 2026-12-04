const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");
const nowTs = () => new Date(Date.now() - 1000);

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const DATABASE_ID = "ai-studio-android-allgamei-865c7ce7-95fd-487c-a2a2-5626e5ee3e01";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const ADMIN_UID = "admin_001";
const ADMIN_EMAIL = "sgwhsgshsb@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_999", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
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

test("Unauthenticated caller: denied reading game_ids, orders, users, banners", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
  await assertFails(unauthDb.collection("game_ids").get());
  await assertFails(unauthDb.collection("orders").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("banners").get());
});

test("User profile isolation: owner can create/read/update, cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@test.com", email_verified: true }).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@test.com", email_verified: true }).firestore(DATABASE_ID);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Gamer",
      email: "alice@test.com",
      phone: "9876543210",
      createdAt: nowTs(),
      updatedAt: nowTs(),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked" })
  );
  // Ghost field test
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ isAdmin: true, updatedAt: nowTs() })
  );
});

test("Game IDs: only verified admin can create/update/delete; normal customer and spoofed email denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@test.com", email_verified: true }).firestore(DATABASE_ID);
  const spoofDb = spoofedAdminContext().firestore(DATABASE_ID);
  const adminDb = adminContext().firestore(DATABASE_ID);

  const productPayload = {
    name: "BGMI Conqueror S19 M416 Glacier",
    priceInr: 4999,
    description: "Level 75 account with M416 Glacier Max and Mythic Fashion.",
    tierInfo: "Conqueror • Lv 75",
    status: "available",
    featured: true,
    imageBase64: "",
    createdBy: ADMIN_UID,
    createdAt: nowTs(),
    updatedAt: nowTs(),
  };

  await assertFails(aliceDb.collection("game_ids").doc("prod_1").set({ ...productPayload, createdBy: ALICE_UID }));
  await assertFails(spoofDb.collection("game_ids").doc("prod_1").set({ ...productPayload, createdBy: "spoof_999" }));
  await assertSucceeds(adminDb.collection("game_ids").doc("prod_1").set(productPayload));

  // Authenticated customer can browse game_ids
  await assertSucceeds(aliceDb.collection("game_ids").get());
  // Customer cannot mutate price or status
  await assertFails(aliceDb.collection("game_ids").doc("prod_1").update({ priceInr: 1, updatedAt: nowTs() }));
  // Admin can mark sold
  await assertSucceeds(adminDb.collection("game_ids").doc("prod_1").update({ status: "sold", updatedAt: nowTs() }));
});

test("Orders: customer creates pending order for existing product, cannot see others' orders or self-accept", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@test.com", email_verified: true }).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@test.com", email_verified: true }).firestore(DATABASE_ID);
  const adminDb = adminContext().firestore(DATABASE_ID);

  await assertSucceeds(
    adminDb.collection("game_ids").doc("prod_1").set({
      name: "BGMI Ace Dominator ID",
      priceInr: 2499,
      description: "Clean account",
      status: "available",
      featured: false,
      createdBy: ADMIN_UID,
      createdAt: nowTs(),
      updatedAt: nowTs(),
    })
  );

  // Non-existent product rejected
  await assertFails(
    aliceDb.collection("orders").doc("ord_bad").set({
      userId: ALICE_UID,
      productId: "missing_prod",
      productName: "Fake",
      productPriceInr: 100,
      customerName: "Alice",
      customerPhone: "9876543210",
      screenshotBase64: "abc123base64",
      status: "pending",
      createdAt: nowTs(),
      updatedAt: nowTs(),
    })
  );

  // Customer cannot create order already accepted
  await assertFails(
    aliceDb.collection("orders").doc("ord_cheat").set({
      userId: ALICE_UID,
      productId: "prod_1",
      productName: "BGMI Ace Dominator ID",
      productPriceInr: 2499,
      customerName: "Alice",
      customerPhone: "9876543210",
      screenshotBase64: "abc123base64",
      status: "accepted",
      createdAt: nowTs(),
      updatedAt: nowTs(),
    })
  );

  // Valid customer order
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_1").set({
      userId: ALICE_UID,
      productId: "prod_1",
      productName: "BGMI Ace Dominator ID",
      productPriceInr: 2499,
      customerName: "Alice",
      customerPhone: "9876543210",
      screenshotBase64: "abc123base64",
      status: "pending",
      createdAt: nowTs(),
      updatedAt: nowTs(),
    })
  );

  // Query alignment: Alice can query her own orders; unfiltered query fails for Alice; Bob denied
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("orders").get());
  await assertFails(bobDb.collection("orders").doc("ord_1").get());

  // Customer cannot self-approve order
  await assertFails(aliceDb.collection("orders").doc("ord_1").update({ status: "accepted", updatedAt: nowTs() }));

  // Admin can list all orders and accept order
  await assertSucceeds(adminDb.collection("orders").get());
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_1").update({
      status: "accepted",
      adminNote: "Verified screenshot, ID credentials sent.",
      updatedAt: nowTs(),
    })
  );
});

test("Banners, advertisements, support config, and support messages enforce strict RBAC", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@test.com", email_verified: true }).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@test.com", email_verified: true }).firestore(DATABASE_ID);
  const adminDb = adminContext().firestore(DATABASE_ID);

  await assertFails(aliceDb.collection("banners").doc("b1").set({
    title: "Unauthorized Banner",
    active: true,
    sortOrder: 0,
    createdAt: nowTs(),
    updatedAt: nowTs(),
  }));

  await assertSucceeds(adminDb.collection("banners").doc("b1").set({
    title: "BGMI Mythic Drop",
    subtitle: "Instant Verified Transfer",
    ctaText: "Explore",
    active: true,
    sortOrder: 1,
    createdAt: nowTs(),
    updatedAt: nowTs(),
  }));

  await assertSucceeds(adminDb.collection("advertisements").doc("ad1").set({
    title: "Season C7S20 Rank Push Accounts",
    description: "Safe & verified IDs available now",
    badgeText: "FEATURED",
    active: true,
    createdAt: nowTs(),
    updatedAt: nowTs(),
  }));

  await assertSucceeds(adminDb.collection("app_config").doc("support").set({
    supportPhone: "9547277994",
    telegramId: "BLACK HAT",
    updatedAt: nowTs(),
  }));

  await assertSucceeds(aliceDb.collection("banners").get());
  await assertSucceeds(aliceDb.collection("advertisements").get());
  await assertSucceeds(aliceDb.collection("app_config").doc("support").get());

  // Support messages isolation
  await assertSucceeds(aliceDb.collection("support_messages").doc("msg_1").set({
    userId: ALICE_UID,
    customerName: "Alice",
    customerPhone: "9876543210",
    subject: "Order inquiry",
    message: "Please confirm availability of Glacier ID.",
    status: "open",
    createdAt: nowTs(),
    updatedAt: nowTs(),
  }));

  await assertSucceeds(aliceDb.collection("support_messages").where("userId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("support_messages").doc("msg_1").get());
  await assertSucceeds(adminDb.collection("support_messages").doc("msg_1").update({
    status: "resolved",
    adminReply: "Yes, it is available!",
    updatedAt: nowTs(),
  }));
});
