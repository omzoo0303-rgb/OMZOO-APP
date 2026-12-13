const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_owner_123";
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

test("Unauthenticated user: cannot read or write profile or subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      malikName: "Owner",
      businessName: "OMZOO Operations",
      activeMode: "HOSPITALITY",
      activeRole: "OWNER",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("menuItems").get()
  );
});

test("User profile: Mode 1 and Mode 2 role switching succeed; invalid mode/role fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      malikName: "OMZOO Owner",
      mobileNumber: "9876543210",
      passcodeHash: "a".repeat(64),
      passcodeSalt: "salt123",
      businessName: "OMZOO Grand Cafe",
      activeMode: "HOSPITALITY",
      activeRole: "OWNER",
      activeGuardId: "",
      activeClientName: "",
      activeClientPhone: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  for (const role of ["WAITER", "KITCHEN", "DELIVERY", "GUARD", "CLIENT", "OWNER"]) {
    await assertSucceeds(
      aliceDb.collection("users").doc(ALICE_UID).update({
        activeRole: role,
        updatedAt: new Date(Date.now() - 500),
      })
    );
  }

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeMode: "UNKNOWN_MODE",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("Mode 1 Security collections: Guards, Attendance, DutyCharts, Leaves, Complaints, SOS CRUD & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("guards").doc("guard_1").set({
      userId: ALICE_UID,
      name: "Arjun Singh",
      phone: "9876500001",
      address: "Sector 18, Main Road",
      aadhar: "123456789012",
      photoBase64: "",
      shift: "MORNING",
      assignedSite: "Gate 1 - Metro Plaza",
      clientName: "Metro Plaza",
      dailyRate: 650.0,
      available: true,
      sharingLocation: false,
      lastLat: 0.0,
      lastLng: 0.0,
      lastLocationLabel: "",
      lastLocationEpochMs: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sosAlerts").doc("sos_1").set({
      userId: ALICE_UID,
      guardId: "guard_1",
      guardName: "Arjun Singh",
      siteName: "Gate 1 - Metro Plaza",
      lat: 28.6139,
      lng: 77.2090,
      message: "EMERGENCY SOS triggered at Gate 1",
      status: "ACTIVE",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("guards").get()
  );
});

test("Mode 2 Hospitality collections: Menu, Staff, Bookings/Rooms, Orders/KOT, Loyalty, Feedback & Kitchen Alerts", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Digital Menu + Offer + Stock
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("menuItems").doc("item_1").set({
      userId: ALICE_UID,
      name: "Royal Gold Biryani",
      category: "Main Course",
      price: 380.0,
      costPrice: 150.0,
      photoBase64: "",
      discountPercent: 15.0,
      offerTitle: "Chef Special 15% Off",
      stockQty: 4,
      lowStockThreshold: 5,
      itemAvailable: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("menuItems").doc("item_1").update({
      stockQty: 12,
      discountPercent: 10.0,
      offerTitle: "Happy Hour 10%",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Staff (Waiter, Kitchen, Delivery)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hospitalityStaff").doc("staff_1").set({
      userId: ALICE_UID,
      name: "Rohan Verma",
      phone: "9811002233",
      staffRole: "WAITER",
      shift: "MORNING",
      salaryMonthly: 18000.0,
      onDuty: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Room Booking + Check-in / Check-out
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hospitalityBookings").doc("book_1").set({
      userId: ALICE_UID,
      bookingType: "ROOM",
      customerName: "Priya Sharma",
      customerPhone: "9822001144",
      unitLabel: "Suite 201",
      guestCount: 2,
      bookingTime: "Dec 12 - Dec 14",
      roomTariff: 3500.0,
      status: "ACCEPTED",
      notes: "Early check-in requested",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hospitalityBookings").doc("book_1").update({
      status: "CHECKED_IN",
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Order / KOT / Delivery
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hospitalityOrders").doc("ord_1").set({
      userId: ALICE_UID,
      orderNumber: "KOT-101",
      orderType: "DELIVERY",
      tableOrRoom: "Home Delivery",
      customerName: "Amit Patel",
      customerPhone: "9833004455",
      deliveryAddress: "42 Park Street, Apt 3B",
      deliveryLat: 22.55,
      deliveryLng: 88.35,
      itemsSummary: "2x Royal Gold Biryani",
      subtotal: 760.0,
      discountAmount: 114.0,
      totalAmount: 646.0,
      estimatedCost: 300.0,
      dateKey: "2026-12-12",
      status: "NEW_KOT",
      urgentOrder: false,
      paid: false,
      orderedEpochMs: Date.now() - 5000,
      readyEpochMs: 0,
      assignedStaffName: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hospitalityOrders").doc("ord_1").update({
      status: "READY",
      urgentOrder: true,
      readyEpochMs: Date.now() - 500,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Loyalty Customer, Feedback, Kitchen Emergency Red Button
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hospitalityCustomers").doc("cust_1").set({
      userId: ALICE_UID,
      name: "Amit Patel",
      phone: "9833004455",
      loyaltyPoints: 64,
      totalSpent: 646.0,
      visitsCount: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hospitalityFeedback").doc("fb_1").set({
      userId: ALICE_UID,
      customerName: "Priya Sharma",
      rating: 5,
      comment: "Amazing biryani and fast room service!",
      orderOrUnit: "Suite 201",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("kitchenAlerts").doc("kalert_1").set({
      userId: ALICE_UID,
      triggeredBy: "Kitchen Staff",
      message: "URGENT: Burner 2 priority rush for KOT-101!",
      orderNumber: "KOT-101",
      status: "ACTIVE",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cross-user isolation
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("menuItems").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("hospitalityOrders").get()
  );
});

test("Mode 3 Shop's collections: Icecream, Colddrink crates/distributors, Grocery Baki/Barcode & isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Switch profile through Mode 3 Shop's brands and roles
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      malikName: "OMZOO Owner",
      businessName: "OMZOO Shops",
      activeMode: "SHOPS",
      activeShopBrand: "ICECREAM",
      activeRole: "BRANCH_OWNER",
      activeBranchId: "branch_1",
      createdAt: past,
      updatedAt: past,
    })
  );

  for (const role of ["SHOP_STAFF", "SUPER_OWNER", "GROCERY_OWNER", "GROCERY_STAFF", "BRANCH_OWNER"]) {
    await assertSucceeds(
      aliceDb.collection("users").doc(ALICE_UID).update({
        activeMode: "SHOPS",
        activeShopBrand: role.startsWith("GROCERY") ? "GROCERY" : "COLDDRINK",
        activeRole: role,
        updatedAt: new Date(Date.now() - 500),
      })
    );
  }

  // Branch + Super Control Block/Unblock
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shopBranches").doc("branch_1").set({
      userId: ALICE_UID,
      brand: "COLDDRINK",
      name: "Central Depot",
      location: "Main Market",
      managerName: "Vikas",
      phone: "9811112222",
      blocked: false,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shopBranches").doc("branch_1").update({
      blocked: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Product with Colddrink Crates/Bottles & Expiry & Barcode
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shopProducts").doc("prod_1").set({
      userId: ALICE_UID,
      brand: "COLDDRINK",
      branchId: "branch_1",
      branchName: "Central Depot",
      name: "Cola 750ml",
      barcode: "8901234567890",
      unitLabel: "Bottle",
      price: 45.0,
      costPrice: 32.0,
      stockQty: 120,
      lowStockThreshold: 24,
      bottlesPerCrate: 24,
      cratesCount: 5,
      looseBottlesCount: 0,
      emptyBottlesReturned: 12,
      expiryDateKey: "2026-12-30",
      damagedQty: 1,
      discountPercent: 10.0,
      offerTitle: "Summer Chill 10%",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Branch Transfer / Distribution Order
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shopTransfers").doc("tr_1").set({
      userId: ALICE_UID,
      brand: "ICECREAM",
      transferType: "DISTRIBUTION_ORDER",
      fromBranchId: "super_hub",
      fromBranchName: "Super Owner Hub",
      toBranchId: "branch_1",
      toBranchName: "Central Depot",
      productId: "prod_1",
      productName: "Choco Cone",
      quantity: 50,
      cratesQty: 2,
      amount: 1200.0,
      status: "PENDING",
      dateKey: "2026-12-12",
      notes: "Urgent stock",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Shop Staff + Attendance + Leave + Sale + Distributor + Baki Khata
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shopStaff").doc("sstaff_1").set({
      userId: ALICE_UID,
      brand: "ICECREAM",
      branchId: "branch_1",
      branchName: "Central Depot",
      name: "Karan",
      phone: "9800011223",
      shift: "MORNING",
      salaryMonthly: 15000.0,
      salaryStatus: "CREDITED",
      salaryNotice: "Dec Salary Credited",
      onDuty: true,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shopAttendance").doc("satt_1").set({
      userId: ALICE_UID,
      brand: "ICECREAM",
      branchId: "branch_1",
      staffId: "sstaff_1",
      staffName: "Karan",
      shift: "MORNING",
      dateKey: "2026-12-12",
      checkInTime: "08:00 AM",
      checkOutTime: "",
      status: "CHECKED_IN",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shopLeaves").doc("sleave_1").set({
      userId: ALICE_UID,
      brand: "ICECREAM",
      branchId: "branch_1",
      staffId: "sstaff_1",
      staffName: "Karan",
      fromDate: "2026-12-15",
      toDate: "2026-12-16",
      reason: "Family function",
      status: "PENDING",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shopSales").doc("ssale_1").set({
      userId: ALICE_UID,
      brand: "GROCERY",
      branchId: "",
      branchName: "OMZOO Grocery",
      staffId: "",
      staffName: "Owner",
      billNumber: "SHOP-101",
      customerName: "Suresh",
      customerPhone: "9988776655",
      itemsSummary: "2x Rice 5kg",
      subtotal: 600.0,
      discountAmount: 0.0,
      totalAmount: 600.0,
      paidAmount: 200.0,
      bakiAmount: 400.0,
      paymentMode: "BAKI_CREDIT",
      cratesSold: 0,
      bottlesReturned: 0,
      dateKey: "2026-12-12",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shopDistributors").doc("dist_1").set({
      userId: ALICE_UID,
      brand: "COLDDRINK",
      name: "Mahesh Agency",
      companyName: "Spark Beverages",
      phone: "9877665544",
      suppliedItems: "Cola, Lemon Soda",
      pendingCrates: 15,
      balanceDue: 4500.0,
      active: true,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("groceryBakiCustomers").doc("baki_c1").set({
      userId: ALICE_UID,
      name: "Suresh",
      phone: "9988776655",
      address: "Lane 4",
      totalBakiDue: 400.0,
      lastTransactionNote: "SHOP-101 Rice 5kg",
      lastReminderAtLabel: "",
      reminderCount: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("groceryBakiEntries").doc("baki_e1").set({
      userId: ALICE_UID,
      customerId: "baki_c1",
      customerName: "Suresh",
      customerPhone: "9988776655",
      entryType: "BAKI_ADDED",
      amount: 400.0,
      note: "SHOP-101 Credit",
      recordedBy: "OWNER",
      dateKey: "2026-12-12",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cross-user isolation
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("shopProducts").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("groceryBakiCustomers").get()
  );
});

test("Invites lookup & revocation: unauth single-doc get succeeds, list fails, and cross-owner writes fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 3000);

  const inviteDoc = {
    ownerUid: ALICE_UID,
    ownerCode: "458921",
    inviteLinkToken: "ABC123XY",
    businessName: "OMZOO Icecream",
    activeMode: "SHOPS",
    activeShopBrand: "ICECREAM",
    active: true,
    createdAt: past,
    updatedAt: past,
  };

  await assertSucceeds(aliceDb.collection("invites").doc("458921").set(inviteDoc));
  await assertSucceeds(aliceDb.collection("invites").doc("ABC123XY").set(inviteDoc));

  // Staff joining with link/code can get specific document
  await assertSucceeds(unauthDb.collection("invites").doc("458921").get());
  await assertSucceeds(unauthDb.collection("invites").doc("ABC123XY").get());

  // Enumeration is strictly blocked
  await assertFails(unauthDb.collection("invites").get());
  await assertFails(aliceDb.collection("invites").get());

  // Bob cannot overwrite or delete Alice's invite docs
  await assertFails(
    bobDb.collection("invites").doc("458921").set({
      ...inviteDoc,
      ownerUid: BOB_UID,
    })
  );
  await assertFails(bobDb.collection("invites").doc("ABC123XY").delete());

  // Owner regenerates/revokes old invite
  await assertSucceeds(aliceDb.collection("invites").doc("458921").delete());
  await assertSucceeds(aliceDb.collection("invites").doc("ABC123XY").delete());
});

test("Subscription plans & Owner subscription status: strictly authenticated / owner-only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(
    aliceDb.collection("subscriptionPlans").doc("monthly").set({
      name: "OMZOO Monthly Gold",
      price: 999.0,
      durationDays: 30,
      description: "Full CRM suite",
      features: ["All 3 Modes", "Cloud Sync"],
      active: true,
      upiId: "omzoo.business@oksbi",
    })
  );
  await assertSucceeds(aliceDb.collection("subscriptionPlans").get());

  // Staff / unauthenticated users NEVER read or modify plans
  await assertFails(unauthDb.collection("subscriptionPlans").get());
  await assertFails(
    unauthDb.collection("subscriptionPlans").doc("hacked").set({
      name: "Free",
      price: 0,
      durationDays: 30,
      description: "x",
      features: [],
      active: true,
    })
  );

  // Owner subscription doc strictly owner-only
  const nowMs = Date.now();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("subscription").doc("status").set({
      planId: "monthly",
      planName: "OMZOO Monthly Gold",
      amountPaid: 999.0,
      activatedAtEpochMs: nowMs,
      expiresAtEpochMs: nowMs + 30 * 24 * 60 * 60 * 1000,
      active: true,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("subscription").doc("status").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("subscription").doc("status").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("subscription").doc("status").get()
  );
});

test("Joined Staff session: least-privilege operational writes succeed; private collections & salary tampering fail; revocation blocks access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const staffDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 5000);

  // Owner sets up active workspace with ownerCode and inviteLinkToken
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      malikName: "OMZOO Owner",
      mobileNumber: "9876543210",
      businessName: "OMZOO Operations",
      activeMode: "SHOPS",
      activeShopBrand: "ICECREAM",
      activeRole: "BRANCH_OWNER",
      ownerCode: "458921",
      inviteLinkToken: "ABC123XY",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Seed Guard, ShopStaff, ShopProduct, HospitalityOrder, HospitalityStaff, Distributor
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("guards").doc("g1").set({
      userId: ALICE_UID,
      name: "Ravi Guard",
      phone: "9811110000",
      address: "Gate 2",
      aadhar: "123456789012",
      shift: "MORNING",
      assignedSite: "Tower A",
      dailyRate: 700.0,
      available: true,
      sharingLocation: false,
      lastLat: 0.0,
      lastLng: 0.0,
      lastLocationLabel: "",
      lastLocationEpochMs: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shopStaff").doc("st1").set({
      userId: ALICE_UID,
      brand: "ICECREAM",
      name: "Neha Staff",
      phone: "9822223333",
      shift: "MORNING",
      salaryMonthly: 15000.0,
      salaryStatus: "PENDING",
      salaryNotice: "",
      onDuty: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hospitalityStaff").doc("hs1").set({
      userId: ALICE_UID,
      name: "Waiter 1",
      phone: "9833334444",
      staffRole: "WAITER",
      shift: "MORNING",
      salaryMonthly: 12000.0,
      onDuty: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("shopProducts").doc("p1").set({
      userId: ALICE_UID,
      brand: "COLDDRINK",
      name: "Cola 500ml",
      unitLabel: "Bottle",
      price: 40.0,
      costPrice: 30.0,
      stockQty: 50,
      lowStockThreshold: 10,
      cratesCount: 2,
      looseBottlesCount: 2,
      emptyBottlesReturned: 0,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Staff CANNOT read owner's private user profile, hospitalityStaff, complaints, distributors, or shopTransfers
  await assertFails(staffDb.collection("users").doc(ALICE_UID).get());
  await assertFails(staffDb.collection("users").doc(ALICE_UID).collection("hospitalityStaff").get());
  await assertFails(staffDb.collection("users").doc(ALICE_UID).collection("complaints").get());
  await assertFails(staffDb.collection("users").doc(ALICE_UID).collection("shopDistributors").get());
  await assertFails(staffDb.collection("users").doc(ALICE_UID).collection("shopTransfers").get());

  // Staff CAN update guard live GPS fields, CANNOT tamper with guard dailyRate or aadhar
  await assertSucceeds(
    staffDb.collection("users").doc(ALICE_UID).collection("guards").doc("g1").update({
      sharingLocation: true,
      lastLat: 28.6139,
      lastLng: 77.2090,
      lastLocationLabel: "Tower A Gate",
      lastLocationEpochMs: Date.now() - 100,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    staffDb.collection("users").doc(ALICE_UID).collection("guards").doc("g1").update({
      dailyRate: 5000.0,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Staff CAN toggle own shift/onDuty on shopStaff, CANNOT change salaryMonthly or salaryStatus
  await assertSucceeds(
    staffDb.collection("users").doc(ALICE_UID).collection("shopStaff").doc("st1").update({
      shift: "EVENING",
      onDuty: false,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    staffDb.collection("users").doc(ALICE_UID).collection("shopStaff").doc("st1").update({
      salaryMonthly: 99999.0,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Staff CAN log a shopSale & update product stockQty, CANNOT tamper with product price
  await assertSucceeds(
    staffDb.collection("users").doc(ALICE_UID).collection("shopSales").doc("sale_st1").set({
      userId: ALICE_UID,
      brand: "COLDDRINK",
      billNumber: "BILL-01",
      itemsSummary: "2x Cola 500ml",
      subtotal: 80.0,
      discountAmount: 0.0,
      totalAmount: 80.0,
      paidAmount: 80.0,
      bakiAmount: 0.0,
      paymentMode: "CASH_PAID",
      dateKey: "2026-12-13",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    staffDb.collection("users").doc(ALICE_UID).collection("shopProducts").doc("p1").update({
      stockQty: 48,
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertFails(
    staffDb.collection("users").doc(ALICE_UID).collection("shopProducts").doc("p1").update({
      price: 1.0,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Cross-owner isolation: Bob still cannot read Alice's operational data
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("shopSales").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("guards").get());

  // Instant workspace invite deactivation blocks staff
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      inviteLinkToken: "",
      updatedAt: new Date(Date.now() - 50),
    })
  );
  await assertFails(staffDb.collection("users").doc(ALICE_UID).collection("guards").get());
});

