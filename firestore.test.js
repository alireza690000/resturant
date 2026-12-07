const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const CHARLIE_UID = "charlie_courier_789";
const ADMIN_EMAIL = "alireza.ejazi93@gmail.com";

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

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function validRestaurantPayload(ownerId, approvalStatus = "APPROVED") {
  const now = pastDate();
  return {
    ownerId,
    name: "چلوکبابی نایب ساعی",
    category: "کباب",
    city: "تهران",
    district: "ولیعصر",
    address: "خیابان ولیعصر، نرسیده به پارک ساعی",
    description: "اصیل‌ترین کباب‌های ایرانی با برنج هاشمی",
    workingHours: "۱۱:۰۰ تا ۲۳:۳۰",
    rating: 4.8,
    reviewCount: 420,
    deliveryFeeToman: 45000,
    minOrderToman: 250000,
    estimatedMinutes: 35,
    discountPercent: 15,
    commissionPercent: 12,
    acceptingOrders: true,
    approvalStatus,
    imageKey: "kebab",
    createdAt: now,
    updatedAt: now,
  };
}

function validOrderPayload(customerId, restaurantId, restaurantOwnerId, status = "PENDING_RESTAURANT") {
  const now = pastDate();
  return {
    customerId,
    customerName: "سارا محمدی",
    customerPhone: "09123456789",
    restaurantId,
    restaurantName: "چلوکبابی نایب ساعی",
    restaurantOwnerId,
    courierId: "",
    courierName: "",
    deliveryAddress: "تهران، سعادت‌آباد، خیابان سرو غربی، پلاک ۲۴",
    deliveryDistrict: "سعادت‌آباد",
    orderNotes: "نان تازه اضافه شود",
    deliveryTimeSlot: "ارسال فوری (۳۵ دقیقه)",
    paymentMethod: "ONLINE_GATEWAY",
    paymentStatus: "PAID",
    gatewayRef: "ZAR-994821",
    status,
    prepMinutes: 25,
    subtotalToman: 540000,
    deliveryFeeToman: 45000,
    discountToman: 50000,
    totalToman: 535000,
    commissionToman: 64800,
    courierFeeToman: 38000,
    couponCode: "SOFREH20",
    items: [
      {
        itemId: "item_1",
        name: "چلوکباب کوبیده نگینی",
        quantity: 1,
        unitPriceToman: 540000,
        selectedOptions: "برنج ایرانی زعفرانی • دو سیخ",
      },
    ],
    jalaliDate: "۱۴۰۵/۰۹/۱۶",
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("restaurants").where("approvalStatus", "==", "APPROVED").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("orders").where("customerId", "==", ALICE_UID).get());
  await assertFails(
    unauthDb.collection("restaurants").doc("rest_1").set(validRestaurantPayload(ALICE_UID))
  );
});

test("User profile & private subcollections enforce strict owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "علیرضا رضایی",
      phone: "09121112233",
      email: "alice@example.com",
      city: "تهران",
      walletBalanceToman: 500000,
      loyaltyPoints: 120,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Ghost field / @DocumentId injection rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(1000),
    })
  );

  // Address subcollection: owner succeeds, cross-user fails
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").set({
      title: "خانه",
      fullAddress: "تهران، یوسف‌آباد، خیابان جهان‌آرا، پلاک ۱۲",
      district: "یوسف‌آباد",
      pelak: "۱۲",
      unit: "۴",
      latitude: 35.736,
      longitude: 51.409,
      defaultAddress: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("addresses").get());
});

test("Restaurants & menu items enforce owner writes, approved queries, and reject self-approval escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("restaurants").doc("rest_1").set(validRestaurantPayload(ALICE_UID, "PENDING"))
  );

  // Customer (Bob) can list APPROVED restaurants, cannot list unfiltered all
  await assertSucceeds(
    bobDb.collection("restaurants").where("approvalStatus", "==", "APPROVED").get()
  );
  await assertFails(bobDb.collection("restaurants").get());

  // Owner cannot self-approve or alter commissionPercent
  await assertFails(
    aliceDb.collection("restaurants").doc("rest_1").update({
      approvalStatus: "APPROVED",
      updatedAt: pastDate(1000),
    })
  );

  // Admin with verified email can approve and adjust commission
  await assertSucceeds(
    adminDb.collection("restaurants").doc("rest_1").update({
      approvalStatus: "APPROVED",
      commissionPercent: 10,
      updatedAt: pastDate(1000),
    })
  );

  // Spoofed unverified admin email must fail
  const spoofAdminDb = testEnv.authenticatedContext("spoof_1", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofAdminDb.collection("restaurants").doc("rest_1").update({
      commissionPercent: 0,
      updatedAt: pastDate(500),
    })
  );

  // Menu item creation requires existing restaurant & matching ownerId
  const now = pastDate();
  await assertSucceeds(
    aliceDb.collection("menu_items").doc("menu_1").set({
      restaurantId: "rest_1",
      ownerId: ALICE_UID,
      name: "چلوکباب کوبیده مخصوص",
      description: "دو سیخ کوبیده گوسفندی با برنج ایرانی",
      ingredients: "گوشت گوسفندی، پیاز، زعفران، برنج هاشمی",
      category: "کباب",
      priceToman: 480000,
      promoPriceToman: 420000,
      stockCount: 30,
      available: true,
      bestSeller: true,
      imageKey: "kebab",
      optionSpecs: ["نوع برنج|برنج ایرانی:0,برنج زعفرانی ویژه:35000"],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("menu_items").doc("menu_1").update({
      priceToman: 1000,
      updatedAt: pastDate(500),
    })
  );
});

test("End-to-end order lifecycle enforces customer -> restaurant -> courier transitions and terminal lock", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("restaurants").doc("rest_1").set(validRestaurantPayload(ALICE_UID, "APPROVED"));
  });

  const aliceRestaurantDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobCustomerDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieCourierDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  // Bob creates order
  await assertSucceeds(
    bobCustomerDb.collection("orders").doc("order_1").set(
      validOrderPayload(BOB_UID, "rest_1", ALICE_UID, "PENDING_RESTAURANT")
    )
  );

  // Bob cannot accept his own order as restaurant
  await assertFails(
    bobCustomerDb.collection("orders").doc("order_1").update({
      status: "CONFIRMED",
      updatedAt: pastDate(1000),
    })
  );

  // Alice (restaurant owner) accepts and prepares, then marks READY_FOR_COURIER
  await assertSucceeds(
    aliceRestaurantDb.collection("orders").doc("order_1").update({
      status: "CONFIRMED",
      prepMinutes: 20,
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    aliceRestaurantDb.collection("orders").doc("order_1").update({
      status: "READY_FOR_COURIER",
      updatedAt: pastDate(800),
    })
  );

  // Courier lists READY_FOR_COURIER and claims order
  await assertSucceeds(
    charlieCourierDb.collection("orders").where("status", "==", "READY_FOR_COURIER").get()
  );
  await assertSucceeds(
    charlieCourierDb.collection("orders").doc("order_1").update({
      courierId: CHARLIE_UID,
      courierName: "حسین کریمی",
      status: "COURIER_PICKED_UP",
      updatedAt: pastDate(600),
    })
  );
  await assertSucceeds(
    charlieCourierDb.collection("orders").doc("order_1").update({
      status: "DELIVERED",
      updatedAt: pastDate(400),
    })
  );

  // Terminal state lock: once DELIVERED, non-admin cannot mutate
  await assertFails(
    aliceRestaurantDb.collection("orders").doc("order_1").update({
      status: "CANCELLED",
      updatedAt: pastDate(200),
    })
  );
});

test("Future timestamp tampering fails temporal integrity check", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const futureDate = new Date(Date.now() + 120000);
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "علی",
      city: "تهران",
      walletBalanceToman: 0,
      createdAt: futureDate,
      updatedAt: futureDate,
    })
  );
});
