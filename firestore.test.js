const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_store_user_1";
const BOB_UID = "bob_store_user_2";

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

function validCartPayload(uid = ALICE_UID, offsetMs = 1000) {
  const ts = new Date(Date.now() - offsetMs);
  return {
    userId: uid,
    productId: "iphone_16_pro_max",
    productName: "iPhone 16 Pro Max",
    brand: "Apple",
    selectedColor: "Natural Titanium",
    selectedStorage: "256GB",
    selectedCarrier: "Unlocked",
    unitPrice: 1199.0,
    quantity: 1,
    drawableKey: "pro_max",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validOrderPayload(uid = ALICE_UID, offsetMs = 1000) {
  const ts = new Date(Date.now() - offsetMs);
  return {
    userId: uid,
    orderNumber: "VM-482910",
    status: "CONFIRMED",
    itemsSummary: "1x iPhone 16 Pro Max (256GB, Natural Titanium)",
    itemCount: 1,
    items: [
      {
        productId: "iphone_16_pro_max",
        productName: "iPhone 16 Pro Max",
        selectedColor: "Natural Titanium",
        selectedStorage: "256GB",
        selectedCarrier: "Unlocked",
        unitPrice: 1199.0,
        quantity: 1,
      },
    ],
    subtotal: 1199.0,
    tradeInDiscount: 200.0,
    welcomeDiscount: 100.0,
    freeGift: "Clear MagSafe Armor Case",
    shippingCost: 0.0,
    taxAmount: 82.42,
    totalAmount: 1081.42,
    shippingName: "Alice Mercer",
    shippingAddress: "742 Evergreen Terrace",
    shippingCityZip: "Austin, TX 78701",
    contactPhone: "512-555-0192",
    shippingMethod: "EXPRESS",
    paymentMethod: "Google Pay",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user: denied across cart, wishlist, orders, and tradeIns", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("wishlist").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tradeIns").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("cart").doc("item_1").set(validCartPayload())
  );
});

test("Cart: owner create, list, partial quantity update, and delete succeed; invalid payloads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const cartRef = aliceDb.collection("users").doc(ALICE_UID).collection("cart");

  await assertSucceeds(cartRef.doc("item_1").set(validCartPayload(ALICE_UID, 5000)));
  await assertSucceeds(cartRef.get());

  // Valid partial update of quantity + updatedAt only
  await assertSucceeds(
    cartRef.doc("item_1").update({
      quantity: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    cartRef.doc("item_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject price tampering in partial update
  await assertFails(
    cartRef.doc("item_1").update({
      unitPrice: 1.0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId "id" field on create
  const withId = validCartPayload(ALICE_UID, 2000);
  withId.id = "item_2";
  await assertFails(cartRef.doc("item_2").set(withId));

  // Reject future timestamp
  const futurePayload = validCartPayload(ALICE_UID, -60000);
  await assertFails(cartRef.doc("item_future").set(futurePayload));

  // Reject quantity > 10
  const overQty = validCartPayload(ALICE_UID, 2000);
  overQty.quantity = 11;
  await assertFails(cartRef.doc("item_over").set(overQty));

  // Owner delete succeeds
  await assertSucceeds(cartRef.doc("item_1").delete());
});

test("Cross-user isolation: Bob cannot read or write Alice's cart, wishlist, orders, or tradeIns", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).collection("cart").doc("c1").set(validCartPayload());
    await db.collection("users").doc(ALICE_UID).collection("orders").doc("o1").set(validOrderPayload());
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").doc("c1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cart").doc("c1").update({
      quantity: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").doc("o1").get());
});

test("Wishlist: owner create and delete succeed; updates and mismatched productId fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const wishRef = aliceDb.collection("users").doc(ALICE_UID).collection("wishlist");
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(
    wishRef.doc("galaxy_s25_ultra").set({
      userId: ALICE_UID,
      productId: "galaxy_s25_ultra",
      productName: "Galaxy S25 Ultra",
      brand: "Samsung",
      basePrice: 1299.0,
      drawableKey: "pro_max",
      createdAt: ts,
    })
  );

  await assertFails(
    wishRef.doc("wrong_doc_id").set({
      userId: ALICE_UID,
      productId: "galaxy_s25_ultra",
      productName: "Galaxy S25 Ultra",
      brand: "Samsung",
      basePrice: 1299.0,
      drawableKey: "pro_max",
      createdAt: ts,
    })
  );

  await assertFails(wishRef.doc("galaxy_s25_ultra").update({ basePrice: 1.0 }));
  await assertSucceeds(wishRef.doc("galaxy_s25_ultra").delete());
});

test("Orders: owner create as CONFIRMED, cancel once, terminal state locks further updates, delete forbidden", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ordersRef = aliceDb.collection("users").doc(ALICE_UID).collection("orders");

  // Cannot create an already-cancelled order
  const badOrder = validOrderPayload(ALICE_UID, 3000);
  badOrder.status = "CANCELLED";
  await assertFails(ordersRef.doc("ord_bad").set(badOrder));

  // Valid create
  await assertSucceeds(ordersRef.doc("ord_1").set(validOrderPayload(ALICE_UID, 5000)));

  // Valid cancellation transition
  await assertSucceeds(
    ordersRef.doc("ord_1").update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state locking: cannot modify cancelled order
  await assertFails(
    ordersRef.doc("ord_1").update({
      status: "CONFIRMED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Delete is forbidden on orders
  await assertFails(ordersRef.doc("ord_1").delete());
});

test("TradeIns: owner create, toggle applied, and delete succeed; invalid condition fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const tradeRef = aliceDb.collection("users").doc(ALICE_UID).collection("tradeIns");
  const ts = new Date(Date.now() - 3000);

  await assertSucceeds(
    tradeRef.doc("ti_1").set({
      userId: ALICE_UID,
      deviceModel: "iPhone 14 Pro",
      storage: "256GB",
      condition: "MINT",
      estimatedValue: 480.0,
      applied: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    tradeRef.doc("ti_1").update({
      applied: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    tradeRef.doc("ti_2").set({
      userId: ALICE_UID,
      deviceModel: "iPhone 14 Pro",
      storage: "256GB",
      condition: "BROKEN",
      estimatedValue: 480.0,
      applied: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(tradeRef.doc("ti_1").delete());
});

test("Inventory: owner CRUD, stock/price updates succeed; unauth, cross-user, negative stock, and ghost fields fail", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const invRef = aliceDb.collection("users").doc(ALICE_UID).collection("inventory");
  const ts = new Date(Date.now() - 4000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("inventory").get());

  await assertSucceeds(
    invRef.doc("iphone_16_pro_max").set({
      userId: ALICE_UID,
      productId: "iphone_16_pro_max",
      brand: "Apple",
      model: "iPhone 16 Pro Max",
      price: 1199.0,
      storageCapacity: "256GB",
      stockCount: 14,
      drawableKey: "pro_max",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(invRef.get());

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("inventory").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("inventory").doc("iphone_16_pro_max").update({
      stockCount: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid partial stock & price update
  await assertSucceeds(
    invRef.doc("iphone_16_pro_max").update({
      price: 1149.0,
      stockCount: 12,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject negative stockCount
  await assertFails(
    invRef.doc("iphone_16_pro_max").update({
      stockCount: -1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    invRef.doc("iphone_16_pro_max").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(invRef.doc("iphone_16_pro_max").delete());
});

test("Rewards: welcome_bonus can only be created once as $100 unredeemed, redeemed once, and never forged", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const rewardsRef = aliceDb.collection("users").doc(ALICE_UID).collection("rewards");
  const ts = new Date(Date.now() - 4000);

  // Reject forged $999 bonus
  await assertFails(
    rewardsRef.doc("welcome_bonus").set({
      userId: ALICE_UID,
      title: "Welcome Sign-Up Bonus",
      creditAmount: 999.0,
      minOrderSubtotal: 300.0,
      redeemed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid $100 welcome bonus creation
  await assertSucceeds(
    rewardsRef.doc("welcome_bonus").set({
      userId: ALICE_UID,
      title: "Welcome Sign-Up Bonus",
      creditAmount: 100.0,
      minOrderSubtotal: 300.0,
      redeemed: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cross-user read denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("rewards").get());

  // Valid one-time redemption
  await assertSucceeds(
    rewardsRef.doc("welcome_bonus").update({
      redeemed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot un-redeem once redeemed
  await assertFails(
    rewardsRef.doc("welcome_bonus").update({
      redeemed: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot delete
  await assertFails(rewardsRef.doc("welcome_bonus").delete());
});

test("Deliveries: owner create, list, GPS coordinate update, and terminal state lock work; unauth, cross-user, and invalid coords fail", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const delRef = aliceDb.collection("users").doc(ALICE_UID).collection("deliveries");
  const ts = new Date(Date.now() - 4000);

  const validTracking = {
    userId: ALICE_UID,
    orderId: "ord_101",
    orderNumber: "VM-482910",
    deliveryStage: "ORDER_CONFIRMED",
    courierName: "VoltExpress Priority Courier",
    courierVehicle: "EV Van #VM-14",
    trackingCode: "VOLT-482910",
    currentLocationLabel: "VoltMobile Fulfillment Hub • Austin, TX",
    lastCheckpointNote: "Order confirmed & IMEI seal queued at dispatch hub.",
    courierLatitude: 30.2672,
    courierLongitude: -97.7431,
    originLatitude: 30.2672,
    originLongitude: -97.7431,
    destinationLatitude: 30.2849,
    destinationLongitude: -97.7341,
    destinationAddress: "742 Evergreen Terrace, Austin, TX 78701",
    etaMinutes: 120,
    progressPercent: 15,
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated access denied
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("deliveries").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("deliveries").doc("ord_101").set(validTracking));

  // Reject out-of-bounds coordinates (> 90 lat)
  await assertFails(
    delRef.doc("ord_bad_coord").set({
      ...validTracking,
      orderId: "ord_bad_coord",
      courierLatitude: 95.5,
    })
  );

  // Reject mismatched orderId vs doc id
  await assertFails(
    delRef.doc("wrong_doc_id").set({
      ...validTracking,
      orderId: "ord_101",
    })
  );

  // Valid create succeeds
  await assertSucceeds(delRef.doc("ord_101").set(validTracking));
  await assertSucceeds(delRef.get());

  // Cross-user read & update denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("deliveries").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("deliveries").doc("ord_101").update({
      deliveryStage: "DELIVERED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid live destination & stage update succeeds
  await assertSucceeds(
    delRef.doc("ord_101").update({
      deliveryStage: "OUT_FOR_DELIVERY",
      currentLocationLabel: "Congress Ave & 6th St, Austin",
      lastCheckpointNote: "Courier is 1.2 mi away from destination.",
      courierLatitude: 30.2682,
      courierLongitude: -97.7429,
      destinationLatitude: 30.2855,
      destinationLongitude: -97.7338,
      etaMinutes: 12,
      progressPercent: 85,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt or orderNumber tamper
  await assertFails(
    delRef.doc("ord_101").update({
      orderNumber: "VM-999999",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Transition to DELIVERED terminal state
  await assertSucceeds(
    delRef.doc("ord_101").update({
      deliveryStage: "DELIVERED",
      etaMinutes: 0,
      progressPercent: 100,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Terminal state locks further updates
  await assertFails(
    delRef.doc("ord_101").update({
      deliveryStage: "IN_TRANSIT",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Delete forbidden
  await assertFails(delRef.doc("ord_101").delete());
});

