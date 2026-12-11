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

function validProfilePayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Alice Rivera",
    email: "alice@example.com",
    favoriteRestaurantIds: ["nonnas_brick_oven"],
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validAddressPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    label: "Home",
    streetAddress: "14, 12th Main Rd, Indiranagar",
    deliveryNote: "Leave with security guard at Gate 2",
    lat: 12.9718,
    lng: 77.6412,
    defaultAddress: true,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validOrderPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    restaurantId: "saffron_tandoor",
    restaurantName: "Saffron & Tandoor",
    restaurantAddress: "100 Feet Rd, Indiranagar",
    restaurantLat: 12.9784,
    restaurantLng: 77.6408,
    deliveryAddress: "14, 12th Main Rd, Indiranagar",
    deliveryNote: "Leave with security guard",
    customerLat: 12.9718,
    customerLng: 77.6412,
    courierName: "Rohan S.",
    courierVehicle: "EV Scooter • Hot Bag",
    courierRating: 4.95,
    courierLat: 12.9784,
    courierLng: 77.6408,
    status: "placed",
    progressPercent: 8,
    etaMinutes: 24,
    itemsSummary: "1x Hyderabadi Dum Biryani, 1x Old Delhi Butter Chicken",
    itemCount: 2,
    items: [
      {
        menuItemId: "hyderabadi_dum_biryani",
        name: "Hyderabadi Dum Biryani",
        quantity: 1,
        unitPriceCents: 34900,
        specialNotes: "",
      },
      {
        menuItemId: "old_delhi_butter_chicken",
        name: "Old Delhi Butter Chicken",
        quantity: 1,
        unitPriceCents: 36900,
        specialNotes: "Extra butter",
      },
    ],
    subtotalCents: 71800,
    deliveryFeeCents: 0,
    tipCents: 2000,
    totalCents: 73800,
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

test("Unauthenticated user cannot read or write profiles, addresses, or orders", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("addresses").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );
});

test("Owner can create and update UserProfile; cross-user and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .set(validProfilePayload(ALICE_UID))
  );

  // Partial update of favorites succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({
        favoriteRestaurantIds: ["nonnas_brick_oven", "kumo_noodle_bar"],
        updatedAt: new Date(Date.now() - 500),
      })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .update({ displayName: "Hijacked" })
  );

  // Ghost field denied
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .update({ isAdmin: true, updatedAt: new Date(Date.now() - 500) })
  );
});

test("Owner can manage saved DeliveryAddresses and list them cleanly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("addresses")
      .doc("addr_1")
      .set(validAddressPayload(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("addresses")
      .doc("addr_1")
      .update({
        deliveryNote: "Leave with concierge",
        updatedAt: new Date(Date.now() - 500),
      })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("addresses").get()
  );
});

test("Order lifecycle: create, live tracking updates, terminal lock, and cancellation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const orderRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("orders")
    .doc("order_1");

  // Create valid order
  await assertSucceeds(orderRef.set(validOrderPayload(ALICE_UID)));

  // Reject creating order with @DocumentId `id` field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("orders")
      .doc("order_bad")
      .set(validOrderPayload(ALICE_UID, { id: "order_bad" }))
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("orders")
      .doc("order_future")
      .set(
        validOrderPayload(ALICE_UID, {
          createdAt: new Date(Date.now() + 60000),
          updatedAt: new Date(Date.now() + 60000),
        })
      )
  );

  // List orders works for owner, fails for Bob
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("orders").get()
  );

  // Valid live tracking progression update
  await assertSucceeds(
    orderRef.update({
      status: "en_route",
      progressPercent: 65,
      etaMinutes: 8,
      courierLat: 37.7688,
      courierLng: -122.4226,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject tampering with order total during tracking update
  await assertFails(
    orderRef.update({
      totalCents: 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Transition to terminal 'delivered' state
  await assertSucceeds(
    orderRef.update({
      status: "delivered",
      progressPercent: 100,
      etaMinutes: 0,
      courierLat: 37.7612,
      courierLng: -122.4218,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Terminal state locking: no further updates allowed after delivered
  await assertFails(
    orderRef.update({
      status: "cancelled",
      etaMinutes: 0,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Deletion of orders forbidden
  await assertFails(orderRef.delete());
});
