const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const BUYER_UID = "buyer_101";
const SELLER_UID = "seller_202";
const OTHER_UID = "other_303";
const ADMIN_UID = "admin_999";
const INVITED_ADMIN_UID = "admin_phone_777";
const ADMIN_EMAIL = "imamulmondal871@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function tsPast(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function validUserPayload(uid, role = "BUYER", country = "BD", currency = "BDT", overrides = {}) {
  const now = tsPast(5000);
  return {
    userId: uid,
    displayName: "Tariq Hasan",
    email: `${uid}@example.com`,
    role,
    country,
    currency,
    city: country === "BD" ? "Dhaka" : "Kolkata",
    preferredLanguage: "BN",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validListingPayload(sellerId, overrides = {}) {
  const now = tsPast(5000);
  return {
    sellerId,
    sellerName: "Dhaka Mobile Hub",
    brand: "Samsung",
    model: "Galaxy S24 Ultra",
    condition: "USED",
    listingCategory: "STANDARD",
    country: "BD",
    currency: "BDT",
    price: 115000,
    storageGb: 256,
    ramGb: 12,
    color: "Titanium Gray",
    city: "Dhaka",
    batteryHealthPct: 94,
    warrantyMonths: 6,
    boxIncluded: true,
    negotiable: true,
    description: "Mint condition flagship with original box, cable, and official receipt.",
    imagePreset: "FLAGSHIP",
    status: "PENDING",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validDeadPhonePayload(sellerId, overrides = {}) {
  return validListingPayload(sellerId, {
    listingCategory: "DEAD_PHONE",
    damageType: "MOTHERBOARD_FAULT",
    imei: "356938035643809",
    price: 14000,
    photosBase64: ["aGVsbG8=", "d29ybGQ="],
    description: "Motherboard short circuit after power surge. Display and cameras intact.",
    ...overrides,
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

test("Unauthenticated users are denied on all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(BUYER_UID).get());
  await assertFails(unauthDb.collection("listings").where("status", "==", "APPROVED").get());
  await assertFails(unauthDb.collection("orders").where("buyerId", "==", BUYER_UID).get());
  await assertFails(unauthDb.collection("phone_accounts").doc("8801712345678").get());
});

test("Phone OTP registration prevents duplicate accounts for same verified phone number", async () => {
  const phone1 = "+8801712345678";
  const key1 = "8801712345678";
  const user1Db = testEnv.authenticatedContext(BUYER_UID, { phone_number: phone1 }).firestore();
  const user2SamePhoneDb = testEnv.authenticatedContext(OTHER_UID, { phone_number: phone1 }).firestore();

  // First verified phone user claims phone_accounts and creates BUYER profile
  await assertSucceeds(user1Db.collection("phone_accounts").doc(key1).set({
    uid: BUYER_UID,
    phoneNumber: phone1,
    createdAt: tsPast(3000),
  }));
  await assertSucceeds(user1Db.collection("users").doc(BUYER_UID).set(
    validUserPayload(BUYER_UID, "BUYER", "BD", "BDT", { phoneNumber: phone1 })
  ));

  // Second UID attempting to claim the same verified phone number is rejected
  await assertFails(user2SamePhoneDb.collection("phone_accounts").doc(key1).set({
    uid: OTHER_UID,
    phoneNumber: phone1,
    createdAt: tsPast(2000),
  }));

  // Public user cannot register as ADMIN or create an uninvited /admins doc
  await assertFails(user1Db.collection("users").doc("hacker_1").set(
    validUserPayload("hacker_1", "ADMIN", "BD", "BDT", { phoneNumber: phone1 })
  ));
  await assertFails(user1Db.collection("admins").doc(BUYER_UID).set({
    phoneKey: key1,
    createdAt: tsPast(1000),
  }));
});

test("Admin-created phone invite authorizes Admin account securely", async () => {
  const invitedPhone = "+919876543210";
  const invitedKey = "919876543210";

  const rootAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const invitedUserDb = testEnv.authenticatedContext(INVITED_ADMIN_UID, {
    phone_number: invitedPhone,
  }).firestore();
  const wrongPhoneDb = testEnv.authenticatedContext(OTHER_UID, {
    phone_number: "+919999999999",
  }).firestore();

  // Verified Admin invites a phone number to become Admin
  await assertSucceeds(rootAdminDb.collection("admin_invites").doc(invitedKey).set({
    phoneNumber: invitedPhone,
    phoneKey: invitedKey,
    label: "Ops Admin",
    authorizedBy: ADMIN_UID,
    createdAt: tsPast(3000),
  }));

  // Non-matching phone number cannot claim the admin invite
  await assertFails(wrongPhoneDb.collection("admins").doc(OTHER_UID).set({
    phoneKey: invitedKey,
    createdAt: tsPast(2000),
  }));

  // Matching OTP-verified phone user claims /admins/{uid} and registers as ADMIN
  await assertSucceeds(invitedUserDb.collection("admins").doc(INVITED_ADMIN_UID).set({
    phoneKey: invitedKey,
    createdAt: tsPast(1500),
  }));
  await assertSucceeds(invitedUserDb.collection("users").doc(INVITED_ADMIN_UID).set(
    validUserPayload(INVITED_ADMIN_UID, "ADMIN", "IN", "INR", { phoneNumber: invitedPhone })
  ));
  // Promoted Admin can list pending queue
  await assertSucceeds(invitedUserDb.collection("listings").get());
});

test("Spoofed admin email without email_verified=true is rejected", async () => {
  const spoofedDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(spoofedDb.collection("users").doc(ADMIN_UID).set(validUserPayload(ADMIN_UID, "ADMIN")));
  await assertFails(spoofedDb.collection("listings").get());
});

test("Dead Phone Buy & Sell: seller submits multi-photo IMEI listing; Admin inspects & sets AI price", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BUYER_UID).set(validUserPayload(BUYER_UID, "BUYER"));
    await ctx.firestore().collection("users").doc(SELLER_UID).set(validUserPayload(SELLER_UID, "SELLER"));
  });

  const sellerDb = testEnv.authenticatedContext(SELLER_UID).firestore();
  const buyerDb = testEnv.authenticatedContext(BUYER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertFails(sellerDb.collection("listings").doc("dead_bad").set(
    validDeadPhonePayload(SELLER_UID, { imeiVerified: true })
  ));
  await assertSucceeds(sellerDb.collection("listings").doc("dead_1").set(validDeadPhonePayload(SELLER_UID)));

  await assertSucceeds(adminDb.collection("listings").doc("dead_1").update({
    physicalReceived: true,
    ownershipVerified: true,
    imeiVerified: true,
    featured: true,
    inspectionNotes: "Received in Dhaka hub. Motherboard fault confirmed, OLED intact.",
    geminiSuggestedPrice: 12500,
    geminiPriceNote: "Good salvage value for camera and frame.",
    chatgptSuggestedPrice: 13000,
    chatgptPriceNote: "Market parts demand supports 12k-13.5k BDT.",
    price: 12800,
    adminApprovedPrice: 12800,
    status: "APPROVED",
    reviewedBy: ADMIN_UID,
    updatedAt: tsPast(500),
  }));

  await assertSucceeds(buyerDb.collection("listings").where("status", "==", "APPROVED").get());
});

test("Orders: bKash/PhonePe payment, delivery tracking, buyer return request, and admin refund", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("listings").doc("dead_ok").set(validDeadPhonePayload(SELLER_UID, { status: "APPROVED" }));
  });

  const buyerDb = testEnv.authenticatedContext(BUYER_UID).firestore();
  const sellerDb = testEnv.authenticatedContext(SELLER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(buyerDb.collection("orders").doc("o_bkash").set({
    listingId: "dead_ok",
    listingTitle: "Samsung Galaxy S24 Ultra",
    listingCategory: "DEAD_PHONE",
    buyerId: BUYER_UID,
    buyerName: "Tariq Hasan",
    sellerId: SELLER_UID,
    sellerName: "Dhaka Mobile Hub",
    price: 14000,
    currency: "BDT",
    country: "BD",
    deliveryCity: "Dhaka",
    deliveryAddress: "House 14, Dhanmondi",
    contactPhone: "+8801712345678",
    paymentMethod: "BKASH",
    paymentStatus: "PAID",
    paymentReference: "BKS88991234",
    status: "REQUESTED",
    createdAt: tsPast(4000),
    updatedAt: tsPast(4000),
  }));

  await assertSucceeds(sellerDb.collection("orders").doc("o_bkash").update({
    status: "CONFIRMED",
    updatedAt: tsPast(3000),
  }));
  await assertSucceeds(sellerDb.collection("orders").doc("o_bkash").update({
    status: "SHIPPED",
    trackingNote: "Steadfast #SF99441",
    updatedAt: tsPast(2500),
  }));
  await assertSucceeds(buyerDb.collection("orders").doc("o_bkash").update({
    status: "DELIVERED",
    updatedAt: tsPast(2000),
  }));
  await assertSucceeds(buyerDb.collection("orders").doc("o_bkash").update({
    status: "RETURN_REQUESTED",
    returnReason: "Display ribbon damaged in transit.",
    paymentStatus: "REFUND_PENDING",
    updatedAt: tsPast(1500),
  }));
  await assertSucceeds(adminDb.collection("orders").doc("o_bkash").update({
    status: "REFUNDED",
    paymentStatus: "REFUNDED",
    refundAmount: 14000,
    refundNote: "Refunded via bKash TrxID #RF1102.",
    updatedAt: tsPast(1000),
  }));

  await assertFails(buyerDb.collection("orders").doc("o_bkash").update({ status: "CANCELLED", updatedAt: tsPast(500) }));
});

test("Stock management and GST/discount invoices ledger enforce seller/issuer ownership", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(SELLER_UID).set(validUserPayload(SELLER_UID, "SELLER"));
    await ctx.firestore().collection("users").doc(BUYER_UID).set(validUserPayload(BUYER_UID, "BUYER"));
  });

  const sellerDb = testEnv.authenticatedContext(SELLER_UID).firestore();
  const buyerDb = testEnv.authenticatedContext(BUYER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Seller creates phone with purchasePrice, selling price, discount, GST, and stockQty
  await assertSucceeds(sellerDb.collection("listings").doc("stock_1").set(
    validListingPayload(SELLER_UID, {
      purchasePrice: 95000,
      price: 115000,
      discountAmount: 5000,
      gstRatePct: 18,
      stockQty: 4,
      lowStockThreshold: 2,
    })
  ));

  // Admin approves listing
  await assertSucceeds(adminDb.collection("listings").doc("stock_1").update({
    status: "APPROVED",
    reviewedBy: ADMIN_UID,
    updatedAt: tsPast(2000),
  }));

  // Seller can adjust stockQty and discount on approved listing; Buyer cannot
  await assertSucceeds(sellerDb.collection("listings").doc("stock_1").update({
    stockQty: 3,
    discountAmount: 3000,
    updatedAt: tsPast(1500),
  }));
  await assertFails(buyerDb.collection("listings").doc("stock_1").update({
    stockQty: 0,
    updatedAt: tsPast(1000),
  }));

  // Seller issues an invoice with customer name, phone, discount, and GST
  await assertSucceeds(sellerDb.collection("invoices").doc("inv_1").set({
    invoiceNumber: "MB-2026-0001",
    issuerId: SELLER_UID,
    issuerName: "Dhaka Mobile Hub",
    shopName: "Dhaka Mobile Hub",
    listingId: "stock_1",
    brand: "Samsung",
    model: "Galaxy S24 Ultra",
    customerName: "Arif Rahman",
    customerPhone: "+8801711112222",
    customerAddress: "Banani, Dhaka",
    country: "BD",
    currency: "BDT",
    quantity: 1,
    purchasePrice: 95000,
    unitPrice: 115000,
    subtotal: 115000,
    discountAmount: 3000,
    gstRatePct: 18,
    gstAmount: 20160,
    finalTotal: 132160,
    paymentMethod: "BKASH",
    paymentStatus: "PAID",
    paymentReference: "BKS77441122",
    createdAt: tsPast(1000),
  }));

  // Buyer/other user cannot read or tamper with seller's private walk-in invoice
  await assertFails(buyerDb.collection("invoices").doc("inv_1").get());
  await assertSucceeds(sellerDb.collection("invoices").where("issuerId", "==", SELLER_UID).get());
});

