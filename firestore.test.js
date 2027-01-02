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
const ADMIN_UID = "admin_uid_999";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("alerts").get());
  await assertFails(unauthDb.collection("site_alerts").where("published", "==", true).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anon",
      fcmToken: "tok_123",
      topicNewContent: true,
      topicSiteUpdates: true,
      topicGiftAlerts: true,
      alertsEnabled: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Authenticated owner: valid FCM subscription create & partial update succeed; cross-user PII and spoofing fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const created = new Date(Date.now() - 10000);

  // Mirror Kotlin create payload (NO @DocumentId `id` field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      fcmToken: "fcm_token_alice_v1",
      topicNewContent: true,
      topicSiteUpdates: true,
      topicGiftAlerts: true,
      alertsEnabled: true,
      giftInterests: "Coffee, Stickers",
      birthdayDayMonth: "19.12",
      postalHint: "Kyiv NP #12",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fcmToken: "fcm_token_alice_v2",
      topicSiteUpdates: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot read or list Alice's PII subscription doc
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fcmToken: "hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field & future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      fcmToken: "tok",
      topicNewContent: true,
      topicSiteUpdates: true,
      topicGiftAlerts: true,
      alertsEnabled: true,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Email spoofing with unverified admin email is rejected", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      fcmToken: "tok",
      topicNewContent: true,
      topicSiteUpdates: true,
      topicGiftAlerts: true,
      alertsEnabled: true,
      createdAt: created,
      updatedAt: created,
    });
  });

  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "waveyaro@gmail.com",
    email_verified: false,
  }).firestore();
  await assertFails(spoofedAdminDb.collection("users").doc(ALICE_UID).get());

  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "waveyaro@gmail.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(verifiedAdminDb.collection("users").doc(ALICE_UID).get());
});

test("User-scoped personalized gift alerts: owner reads/acknowledges, admin dispatches, cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "waveyaro@gmail.com",
    email_verified: true,
  }).firestore();
  const created = new Date(Date.now() - 10000);

  // Admin creates personalized gift alert for Alice
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).collection("alerts").doc("gift_alert_1").set({
      userId: ALICE_UID,
      senderUid: ADMIN_UID,
      category: "GIFT_INFO",
      title: "You won a New Year Coffee Box!",
      body: "Shipping to Kyiv NP #12 is scheduled.",
      dealId: 0,
      promoCode: "GIFT2026",
      giftTag: "Giveaway Winner",
      acknowledged: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice lists her own alerts and marks acknowledged
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("alerts").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("gift_alert_1").update({
      acknowledged: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice cannot tamper with alert title/giftTag (only acknowledged/updatedAt allowed for non-admin owner)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("alerts").doc("gift_alert_1").update({
      title: "Give me 100 iPhones",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read or write Alice's alerts
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("alerts").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("alerts").doc("fake_1").set({
      userId: ALICE_UID,
      senderUid: BOB_UID,
      category: "GIFT_INFO",
      title: "Fake",
      body: "Fake",
      acknowledged: false,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Site broadcast alerts: filtered published query succeeds, unfiltered fails, author isolation holds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("site_alerts").doc("site_alert_1").set({
      authorUid: ALICE_UID,
      category: "NEW_CONTENT",
      title: "Fresh yarprint.pp.ua Freebies",
      body: "New promo codes added today!",
      dealId: 3,
      promoCode: "YARFREE",
      targetUrl: "https://yarprint.pp.ua",
      published: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Filtered query matching rule succeeds
  await assertSucceeds(
    bobDb.collection("site_alerts").where("published", "==", true).get()
  );

  // Unfiltered list query fails
  await assertFails(bobDb.collection("site_alerts").get());

  // Bob cannot overwrite Alice's site alert
  await assertFails(
    bobDb.collection("site_alerts").doc("site_alert_1").update({
      title: "Hacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice can update her own alert
  await assertSucceeds(
    aliceDb.collection("site_alerts").doc("site_alert_1").update({
      title: "Updated Freebies Alert",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Feedback collection: unauthenticated denied, owner creates/reads own, cross-user denied, admin reviews", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_admin", {
    email: "waveyaro@gmail.com",
    email_verified: false,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "waveyaro@gmail.com",
    email_verified: true,
  }).firestore();
  const created = new Date(Date.now() - 10000);

  // Unauthenticated read/write fails
  await assertFails(unauthDb.collection("feedback").get());
  await assertFails(
    unauthDb.collection("feedback").doc("fb_unauth").set({
      userId: ALICE_UID,
      authorName: "Anon",
      type: "ISSUE",
      category: "UI_UX",
      title: "Broken button",
      message: "Cannot tap button on home screen.",
      status: "NEW",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner cannot pre-set RESOLVED status, adminNote, @DocumentId id, or future timestamp
  await assertFails(
    aliceDb.collection("feedback").doc("fb_bad_status").set({
      userId: ALICE_UID,
      authorName: "Alice",
      type: "ISSUE",
      category: "DEALS",
      title: "Bad status",
      message: "Trying to skip status workflow.",
      status: "RESOLVED",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("feedback").doc("fb_bad_note").set({
      userId: ALICE_UID,
      authorName: "Alice",
      type: "FEATURE",
      category: "ALERTS",
      title: "Pre-filled adminNote",
      message: "Trying to spoof adminNote on create.",
      status: "NEW",
      adminNote: "Approved by myself",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("feedback").doc("fb_bad_id").set({
      id: "fb_bad_id",
      userId: ALICE_UID,
      authorName: "Alice",
      type: "ISSUE",
      category: "OTHER",
      title: "Has document id key",
      message: "Must reject payload containing @DocumentId id field.",
      status: "NEW",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("feedback").doc("fb_future").set({
      userId: ALICE_UID,
      authorName: "Alice",
      type: "ISSUE",
      category: "OTHER",
      title: "Future time",
      message: "Timestamp in future must fail.",
      status: "NEW",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Valid Kotlin-mirrored create payload succeeds (NO id, optional fields omitted when blank)
  await assertSucceeds(
    aliceDb.collection("feedback").doc("fb_1").set({
      userId: ALICE_UID,
      authorName: "Alice",
      authorEmail: "alice@example.com",
      type: "FEATURE",
      category: "DEALS",
      title: "Add price history graph",
      message: "Would love to see how deal discounts changed over the last 30 days.",
      appVersion: "1.0",
      status: "NEW",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Owner filtered query succeeds; unfiltered query fails
  await assertSucceeds(
    aliceDb.collection("feedback").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("feedback").get());

  // Cross-user read & write fail (protects authorEmail PII)
  await assertFails(bobDb.collection("feedback").doc("fb_1").get());
  await assertFails(bobDb.collection("feedback").where("userId", "==", ALICE_UID).get());
  await assertFails(
    bobDb.collection("feedback").doc("fb_1").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Owner cannot escalate status or edit adminNote
  await assertFails(
    aliceDb.collection("feedback").doc("fb_1").update({
      status: "PLANNED",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Owner can edit content while status is NEW
  await assertSucceeds(
    aliceDb.collection("feedback").doc("fb_1").update({
      title: "Add 30-day deal price chart",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Unverified admin email spoof rejected
  await assertFails(spoofedAdminDb.collection("feedback").get());
  await assertFails(
    spoofedAdminDb.collection("feedback").doc("fb_1").update({
      status: "IN_REVIEW",
      adminNote: "Spoofed review",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Verified admin can list all feedback and update review status + adminNote
  await assertSucceeds(adminDb.collection("feedback").get());
  await assertSucceeds(
    adminDb.collection("feedback").doc("fb_1").update({
      status: "PLANNED",
      adminNote: "Scheduled for next release!",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Once status is no longer NEW, owner cannot overwrite submitted content
  await assertFails(
    aliceDb.collection("feedback").doc("fb_1").update({
      message: "Retroactively changing approved message.",
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Halyava Hunter Quiz badges: owner reads empty list, unlocks/equips valid archetypes, invalid & cross-user rejected", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const created = new Date(Date.now() - 10000);

  // Unauthenticated access denied
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("hunter_badges").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("hunter_badges").doc("sparfuchs").set({
      userId: ALICE_UID,
      archetypeKey: "sparfuchs",
      germanTitle: "Der Turbo-Sparfuchs",
      badgeLabel: "Schnäppchen-Fuchs",
      badgeEmoji: "🦊",
      germanMotto: "Kein Cent wird verschenkt!",
      timesEarned: 1,
      equipped: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Authenticated owner can list an empty hunter_badges subcollection
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("hunter_badges").get());

  // Cross-user list/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("hunter_badges").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("hunter_badges").doc("sparfuchs").set({
      userId: ALICE_UID,
      archetypeKey: "sparfuchs",
      germanTitle: "Der Turbo-Sparfuchs",
      badgeLabel: "Schnäppchen-Fuchs",
      badgeEmoji: "🦊",
      germanMotto: "Kein Cent wird verschenkt!",
      timesEarned: 1,
      equipped: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Invalid archetype / mismatched badgeId / @DocumentId `id` key / future timestamp denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("hunter_badges").doc("unknown_badge").set({
      userId: ALICE_UID,
      archetypeKey: "unknown_badge",
      germanTitle: "Falscher Titel",
      badgeLabel: "Fake",
      badgeEmoji: "❓",
      germanMotto: "Ungültig",
      timesEarned: 1,
      equipped: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("hunter_badges").doc("sparfuchs").set({
      id: "sparfuchs",
      userId: ALICE_UID,
      archetypeKey: "sparfuchs",
      germanTitle: "Der Turbo-Sparfuchs",
      badgeLabel: "Schnäppchen-Fuchs",
      badgeEmoji: "🦊",
      germanMotto: "Kein Cent wird verschenkt!",
      timesEarned: 1,
      equipped: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("hunter_badges").doc("sparfuchs").set({
      userId: ALICE_UID,
      archetypeKey: "sparfuchs",
      germanTitle: "Der Turbo-Sparfuchs",
      badgeLabel: "Schnäppchen-Fuchs",
      badgeEmoji: "🦊",
      germanMotto: "Kein Cent wird verschenkt!",
      timesEarned: 1,
      equipped: true,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Valid Kotlin-mirrored create payload succeeds for sparfuchs and rabatt_ritter
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hunter_badges").doc("sparfuchs").set({
      userId: ALICE_UID,
      archetypeKey: "sparfuchs",
      germanTitle: "Der Turbo-Sparfuchs",
      badgeLabel: "Schnäppchen-Fuchs",
      badgeEmoji: "🦊",
      germanMotto: "Kein Cent wird verschenkt, jeder Gutschein wird gejagt!",
      timesEarned: 1,
      equipped: true,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hunter_badges").doc("rabatt_ritter").set({
      userId: ALICE_UID,
      archetypeKey: "rabatt_ritter",
      germanTitle: "Ritter vom Rabatt-Orden",
      badgeLabel: "Rabatt-Ritter",
      badgeEmoji: "🛡️",
      germanMotto: "Mit Schwert und Kassenbon gegen den Vollpreis!",
      timesEarned: 1,
      equipped: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Equip swap & timesEarned increment succeed via partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hunter_badges").doc("sparfuchs").update({
      equipped: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("hunter_badges").doc("rabatt_ritter").update({
      equipped: true,
      timesEarned: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable fields & ghost fields fail on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("hunter_badges").doc("rabatt_ritter").update({
      archetypeKey: "gratis_guru",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("hunter_badges").doc("rabatt_ritter").update({
      adminOverride: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Portal Content OTA sync: admin can publish & update; signed-in users read published only; unverified/non-admin writes fail", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "waveyaro@gmail.com",
    email_verified: false,
  }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "waveyaro@gmail.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 5000);

  // Unauthenticated cannot read or write
  await assertFails(unauthDb.collection("portal_content").where("published", "==", true).get());

  // Non-admin & unverified admin cannot create OTA portal content
  await assertFails(
    aliceDb.collection("portal_content").doc("cloud_deal_1").set({
      syncKey: "cloud_deal_1",
      itemType: "DEAL",
      authorUid: ALICE_UID,
      title: "Fake Deal",
      summary: "No permission",
      body: "Blocked",
      published: true,
      featured: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    spoofAdminDb.collection("portal_content").doc("cloud_deal_1").set({
      syncKey: "cloud_deal_1",
      itemType: "DEAL",
      authorUid: "spoof_uid",
      title: "Spoof Deal",
      summary: "Unverified email",
      body: "Blocked",
      published: true,
      featured: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Real verified admin creates live published deal and unpublished draft
  await assertSucceeds(
    realAdminDb.collection("portal_content").doc("cloud_deal_1").set({
      syncKey: "cloud_deal_1",
      itemType: "DEAL",
      authorUid: ADMIN_UID,
      title: "YaHalyava Live Deal",
      summary: "Synced without APK re-download",
      body: "Fresh content straight to devices!",
      published: true,
      featured: true,
      category: "GUTSCHEINE",
      badge: "HOT",
      brandName: "YaHalyava Live",
      promoCode: "LIVE100",
      targetUrl: "https://yarprint.pp.ua",
      imageUri: "drawable:img_hero_promo",
      expiresAtLabel: "Live OTA",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    realAdminDb.collection("portal_content").doc("cloud_draft_2").set({
      syncKey: "cloud_draft_2",
      itemType: "MENU_INFO",
      authorUid: ADMIN_UID,
      title: "Draft Guide",
      summary: "Hidden draft",
      body: "Not published yet",
      published: false,
      featured: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Signed-in user can query published == true and read published doc
  await assertSucceeds(aliceDb.collection("portal_content").where("published", "==", true).get());
  await assertSucceeds(aliceDb.collection("portal_content").doc("cloud_deal_1").get());

  // Signed-in user cannot run unfiltered list or read unpublished draft or update/delete
  await assertFails(aliceDb.collection("portal_content").get());
  await assertFails(aliceDb.collection("portal_content").doc("cloud_draft_2").get());
  await assertFails(
    aliceDb.collection("portal_content").doc("cloud_deal_1").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Admin can update published deal and reject ghost fields
  await assertSucceeds(
    realAdminDb.collection("portal_content").doc("cloud_deal_1").update({
      title: "YaHalyava Live Deal v2",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    realAdminDb.collection("portal_content").doc("cloud_deal_1").update({
      ghostFlag: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User Cloud Bookmarks: owner can create, list, update, and delete; cross-user and invalid writes fail", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("promoter_coffee_1").set({
      userId: ALICE_UID,
      bookmarkKey: "promoter_coffee_1",
      dealId: 42,
      title: "Free Espresso at YaHalyava Partner",
      brandName: "YaHalyava x Coffee",
      promoCode: "COFFEE0",
      targetUrl: "https://yarprint.pp.ua",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("promoter_coffee_1").update({
      title: "Free Espresso Updated",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("promoter_coffee_1").delete()
  );

  // Immutable bookmarkKey cannot change
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("promoter_coffee_1").update({
      bookmarkKey: "other_key",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("promoter_coffee_1").delete()
  );
});

test("Security Center: public zero-PII config get, append-only visitor_logs, immutable audit, admin-only manual_bans", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "waveyaro@gmail.com",
    email_verified: false,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "waveyaro@gmail.com",
    email_verified: true,
  }).firestore();
  const nowMs = Date.now() - 2000;
  const nowTs = new Date(nowMs);
  const hashId = "a".repeat(64);

  // Admin writes security_config/global; unauth & non-admin cannot write or list
  await assertFails(
    aliceDb.collection("security_config").doc("global").set({
      loggingEnabled: false,
      countryBlockEnabled: false,
      fullScreenBlock: false,
      allowSearchBots: true,
      blockedCountries: "",
    })
  );
  await assertFails(
    spoofAdminDb.collection("security_config").doc("global").set({
      loggingEnabled: false,
      countryBlockEnabled: false,
      fullScreenBlock: false,
      allowSearchBots: true,
      blockedCountries: "",
    })
  );
  await assertSucceeds(
    adminDb.collection("security_config").doc("global").set({
      loggingEnabled: true,
      countryBlockEnabled: true,
      fullScreenBlock: true,
      allowSearchBots: true,
      blockedCountries: "RU,BY",
      blockMessage: "Доступ з вашого регіону обмежено.",
      updatedAtMillis: nowMs,
      updatedAt: nowTs,
    })
  );
  await assertSucceeds(unauthDb.collection("security_config").doc("global").get());
  await assertFails(unauthDb.collection("security_config").get());

  // Unauthenticated visitor can ONLY create a valid visitor_log, cannot read/list/update/delete
  await assertSucceeds(
    unauthDb.collection("visitor_logs").doc("v_test_001").set({
      visitId: "v_test_001",
      eventType: "VISIT",
      platform: "WEB",
      isRegistered: false,
      wasBlocked: false,
      ip: "203.0.113.42",
      countryCode: "UA",
      countryName: "Ukraine",
      city: "Kyiv",
      isp: "Example Telecom",
      asn: "AS64512",
      userAgent: "Mozilla/5.0 Chrome/109",
      deviceLabel: "Chrome 109 / Windows 7",
      deviceId: "web_abc12345",
      createdAtMillis: nowMs,
      createdAt: nowTs,
    })
  );
  await assertFails(unauthDb.collection("visitor_logs").doc("v_test_001").get());
  await assertFails(unauthDb.collection("visitor_logs").get());
  await assertFails(aliceDb.collection("visitor_logs").get());
  await assertFails(
    adminDb.collection("visitor_logs").doc("v_test_001").update({ city: "Tampered" })
  );
  await assertFails(
    unauthDb.collection("visitor_logs").doc("v_bad").set({
      visitId: "v_bad",
      eventType: "VISIT",
      platform: "WEB",
      ghostField: "hack",
      createdAtMillis: nowMs,
    })
  );
  await assertSucceeds(adminDb.collection("visitor_logs").get());
  await assertSucceeds(adminDb.collection("visitor_logs").doc("v_test_001").delete());

  // security_audit: strictly admin-only immutable log
  await assertFails(
    aliceDb.collection("security_audit").doc("ev_1").set({
      eventId: "ev_1",
      action: "ADMIN_LOGIN",
      createdAtMillis: nowMs,
    })
  );
  await assertSucceeds(
    adminDb.collection("security_audit").doc("ev_1").set({
      eventId: "ev_1",
      action: "BAN_ADD",
      actorEmail: "waveyaro@gmail.com",
      actorUid: ADMIN_UID,
      target: "203.0.113.99",
      details: "Manual IP ban",
      platform: "WEB",
      createdAtMillis: nowMs,
      createdAt: nowTs,
    })
  );
  await assertFails(aliceDb.collection("security_audit").get());
  await assertFails(adminDb.collection("security_audit").doc("ev_1").update({ action: "LOGS_PURGE" }));
  await assertSucceeds(adminDb.collection("security_audit").get());

  // manual_bans: strictly admin-only raw value registry
  await assertFails(unauthDb.collection("manual_bans").doc(hashId).get());
  await assertFails(aliceDb.collection("manual_bans").get());
  await assertSucceeds(
    adminDb.collection("manual_bans").doc(hashId).set({
      hashId,
      kind: "IP",
      rawValue: "203.0.113.99",
      active: true,
      blockedUntilMillis: 0,
      reason: "Spam bot",
      createdAtMillis: nowMs,
      createdBy: "waveyaro@gmail.com",
    })
  );
  await assertSucceeds(adminDb.collection("manual_bans").get());
  await assertSucceeds(adminDb.collection("manual_bans").doc(hashId).delete());
});

test("Growth & YaTech Affiliate Program: admin-only 0-100% rates and sales ledger, owner read-only balances, retention streak, and deal voting", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "waveyaro@gmail.com",
    email_verified: true,
  }).firestore();
  const nowMs = Date.now() - 2000;
  const nowTs = new Date(nowMs);

  // Global affiliate_config: public get, admin-only write, percent bounded 0..100
  await assertFails(
    aliceDb.collection("affiliate_config").doc("global").set({
      enabled: true,
      defaultPercent: 50,
      attributionDays: 30,
    })
  );
  await assertFails(
    adminDb.collection("affiliate_config").doc("global").set({
      enabled: true,
      defaultPercent: 105,
      attributionDays: 30,
    })
  );
  await assertSucceeds(
    adminDb.collection("affiliate_config").doc("global").set({
      enabled: true,
      defaultPercent: 5,
      attributionDays: 30,
      payoutNote: "Виплати погоджуються з адміном YaTech",
      updatedAtMillis: nowMs,
      updatedAt: nowTs,
    })
  );
  await assertSucceeds(unauthDb.collection("affiliate_config").doc("global").get());

  // Partner self-enrollment: cannot spoof customPercent or balances
  await assertFails(
    aliceDb.collection("affiliate_partners").doc(ALICE_UID).set({
      userId: ALICE_UID,
      refCode: "YH-ALICE1",
      partnerEnabled: true,
      customPercent: 100,
      clicksCount: 0,
      ordersCount: 0,
      pendingUah: 0,
      approvedUah: 0,
      paidOutUah: 0,
      totalEarnedUah: 0,
    })
  );
  await assertFails(
    aliceDb.collection("affiliate_partners").doc(ALICE_UID).set({
      userId: ALICE_UID,
      refCode: "YH-ALICE1",
      partnerEnabled: true,
      clicksCount: 0,
      ordersCount: 0,
      pendingUah: 0,
      approvedUah: 5000,
      paidOutUah: 0,
      totalEarnedUah: 5000,
    })
  );
  await assertSucceeds(
    aliceDb.collection("affiliate_partners").doc(ALICE_UID).set({
      userId: ALICE_UID,
      refCode: "YH-ALICE1",
      partnerEnabled: true,
      displayName: "Alice Partner",
      email: "alice@example.com",
      clicksCount: 0,
      ordersCount: 0,
      pendingUah: 0,
      approvedUah: 0,
      paidOutUah: 0,
      totalEarnedUah: 0,
      createdAtMillis: nowMs,
      updatedAtMillis: nowMs,
      updatedAt: nowTs,
    })
  );
  // Owner can update payoutContact, cannot tamper with rates or money
  await assertSucceeds(
    aliceDb.collection("affiliate_partners").doc(ALICE_UID).update({
      payoutContact: "@alice_tg",
      updatedAtMillis: nowMs + 100,
    })
  );
  await assertFails(
    aliceDb.collection("affiliate_partners").doc(ALICE_UID).update({
      customPercent: 90,
      updatedAtMillis: nowMs + 200,
    })
  );
  await assertFails(
    aliceDb.collection("affiliate_partners").doc(ALICE_UID).update({
      approvedUah: 9999,
      updatedAtMillis: nowMs + 200,
    })
  );
  await assertFails(bobDb.collection("affiliate_partners").doc(ALICE_UID).get());

  // Admin can assign any custom rate 0..100 (e.g. 12.5 or 100 or 0) and update balances
  await assertSucceeds(
    adminDb.collection("affiliate_partners").doc(ALICE_UID).update({
      useCustomPercent: true,
      customPercent: 12.5,
      ordersCount: 1,
      approvedUah: 4375,
      totalEarnedUah: 4375,
      updatedAtMillis: nowMs + 300,
    })
  );
  await assertFails(
    adminDb.collection("affiliate_partners").doc(ALICE_UID).update({
      customPercent: -1,
      updatedAtMillis: nowMs + 400,
    })
  );
  await assertSucceeds(
    adminDb.collection("affiliate_partners").doc(ALICE_UID).update({
      customPercent: 100,
      updatedAtMillis: nowMs + 450,
    })
  );

  // Zero-PII ref_codes lookup + append-only guest clicks
  await assertSucceeds(
    aliceDb.collection("ref_codes").doc("YH-ALICE1").set({
      refCode: "YH-ALICE1",
      partnerUid: ALICE_UID,
      active: true,
      createdAtMillis: nowMs,
      createdAt: nowTs,
    })
  );
  await assertSucceeds(unauthDb.collection("ref_codes").doc("YH-ALICE1").get());
  await assertSucceeds(
    unauthDb.collection("affiliate_clicks").doc("clk_1").set({
      clickId: "clk_1",
      refCode: "YH-ALICE1",
      platform: "WEB",
      scope: "YATECH_PRODUCT",
      itemRef: "yt_ecoflow_d2",
      createdAtMillis: nowMs,
      createdAt: nowTs,
    })
  );
  await assertFails(unauthDb.collection("affiliate_clicks").get());
  await assertSucceeds(adminDb.collection("affiliate_clicks").get());

  // affiliate_sales: owner reads own only; admin writes & updates status
  await assertFails(
    aliceDb.collection("affiliate_sales").doc("sale_fake").set({
      saleId: "sale_fake",
      partnerUid: ALICE_UID,
      refCode: "YH-ALICE1",
      itemTitle: "EcoFlow DELTA 2",
      orderAmountUah: 35000,
      commissionPercent: 100,
      commissionAmountUah: 35000,
      status: "APPROVED",
      createdAtMillis: nowMs,
    })
  );
  await assertSucceeds(
    adminDb.collection("affiliate_sales").doc("sale_1").set({
      saleId: "sale_1",
      partnerUid: ALICE_UID,
      refCode: "YH-ALICE1",
      itemTitle: "EcoFlow DELTA 2",
      brandName: "EcoFlow",
      categoryId: "energy",
      orderAmountUah: 35000,
      commissionPercent: 12.5,
      commissionAmountUah: 4375,
      status: "PENDING",
      buyerNote: "Telegram @buyer",
      createdAtMillis: nowMs,
      updatedAtMillis: nowMs,
      createdAt: nowTs,
      updatedAt: nowTs,
    })
  );
  await assertSucceeds(
    aliceDb.collection("affiliate_sales").where("partnerUid", "==", ALICE_UID).get()
  );
  await assertFails(
    bobDb.collection("affiliate_sales").where("partnerUid", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    adminDb.collection("affiliate_sales").doc("sale_1").update({
      status: "PAID",
      updatedAtMillis: nowMs + 500,
    })
  );

  // Retention state (daily streak, freeze, watchTags, immutable referredByCode)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("retention").doc("state").set({
      userId: ALICE_UID,
      currentStreak: 1,
      longestStreak: 1,
      totalCheckIns: 1,
      lastCheckInDay: "2026-12-31",
      freezeCharges: 0,
      bonusPoints: 10,
      totalSavedUah: 250,
      watchTags: "EcoFlow,Deye,АТБ",
      referredByCode: "YH-BOB99",
      updatedAtMillis: nowMs,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("retention").doc("state").update({
      referredByCode: "YH-OTHER",
      updatedAtMillis: nowMs + 100,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("retention").doc("state").get()
  );

  // Deal freshness voting & bounded stats delta (+-1 for signed-in users)
  await assertSucceeds(
    aliceDb.collection("deal_votes").doc("deal_1__" + ALICE_UID).set({
      userId: ALICE_UID,
      dealKey: "deal_1",
      dealTitle: "Promo Test",
      vote: "WORKS",
      updatedAtMillis: nowMs,
    })
  );
  await assertSucceeds(
    aliceDb.collection("deal_vote_stats").doc("deal_1").set({
      dealKey: "deal_1",
      dealTitle: "Promo Test",
      worksCount: 1,
      expiredCount: 0,
      updatedAtMillis: nowMs,
    })
  );
  await assertSucceeds(unauthDb.collection("deal_vote_stats").doc("deal_1").get());
  await assertFails(
    bobDb.collection("deal_vote_stats").doc("deal_1").update({
      worksCount: 50,
      updatedAtMillis: nowMs + 100,
    })
  );
  await assertSucceeds(
    bobDb.collection("deal_vote_stats").doc("deal_1").update({
      expiredCount: 1,
      updatedAtMillis: nowMs + 100,
    })
  );
});

test("Support Project config: public get, admin-only write, invalid values rejected", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "waveyaro@gmail.com",
    email_verified: true,
  }).firestore();
  const nowMs = Date.now() - 1500;
  const nowTs = new Date(nowMs);

  // Non-admin write denied
  await assertFails(
    aliceDb.collection("support_config").doc("global").set({
      enabled: true,
      heroBannerEnabled: true,
      feedCardEnabled: true,
      title: "Fake Support",
      subtitle: "Hack",
      goalAmountUah: 1000,
      raisedAmountUah: 0,
    })
  );

  // Negative amount rejected even for admin
  await assertFails(
    adminDb.collection("support_config").doc("global").set({
      enabled: true,
      heroBannerEnabled: true,
      feedCardEnabled: true,
      title: "Bad Amount",
      subtitle: "Test",
      goalAmountUah: 1000,
      raisedAmountUah: -50,
    })
  );

  // Valid admin write succeeds (full parity with Web & Android)
  await assertSucceeds(
    adminDb.collection("support_config").doc("global").set({
      enabled: true,
      heroBannerEnabled: true,
      feedCardEnabled: true,
      title: "Підтримай YaHalyava та Україну",
      subtitle: "Щоб єнот не переключився на моркву, а сервери працювали без перерв!",
      goalLabel: "На сервери, каву єноту та допомогу",
      goalAmountUah: 10000,
      raisedAmountUah: 1500,
      currencyLabel: "₴",
      paypalEmail: "family-radio@ua.fm",
      paypalUrl: "https://www.paypal.com/donate",
      monobankUrl: "https://send.monobank.ua/jar/example",
      cardNumber: "4441 1111 2222 3333",
      cardHolder: "Yarovoy Studio",
      cryptoLabel: "USDT TRC20",
      cryptoAddress: "TExampleAddress1234567890",
      extraMethodsJson: JSON.stringify([
        { id: "m1", name: "LiqPay", url: "https://www.liqpay.ua/api/3/checkout", details: "", note: "Visa/MC", enabled: true }
      ]),
      updatedAtMillis: nowMs,
      updatedAt: nowTs,
    })
  );

  // Public get succeeds; public list denied
  await assertSucceeds(unauthDb.collection("support_config").doc("global").get());
  await assertFails(unauthDb.collection("support_config").get());

  // Private admin-only donation ledger
  await assertFails(unauthDb.collection("support_donations").get());
  await assertFails(aliceDb.collection("support_donations").get());
  await assertFails(
    aliceDb.collection("support_donations").doc("don_1").set({
      amountUah: 500,
      currency: "₴",
      provider: "PayPal",
      donorLabel: "Alice",
      note: "Spoof",
      createdAtMillis: nowMs,
      updatedAtMillis: nowMs,
      updatedAt: nowTs,
    })
  );
  await assertSucceeds(
    adminDb.collection("support_donations").doc("don_1").set({
      amountUah: 500,
      currency: "₴",
      provider: "LiqPay",
      donorLabel: "Гість",
      note: "На каву єноту",
      createdAtMillis: nowMs,
      updatedAtMillis: nowMs,
      updatedAt: nowTs,
    })
  );
  await assertSucceeds(adminDb.collection("support_donations").get());
  await assertSucceeds(
    adminDb.collection("support_donations").doc("don_1").update({
      amountUah: 750,
      note: "Оновлено",
      updatedAtMillis: nowMs,
      updatedAt: nowTs,
    })
  );
  await assertSucceeds(adminDb.collection("support_donations").doc("don_1").delete());
});

test("Banner Carousel config: public get, admin-only write, timer bounds enforced", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "waveyaro@gmail.com",
    email_verified: true,
  }).firestore();
  const nowMs = Date.now() - 1500;
  const nowTs = new Date(nowMs);
  const slidesJson = JSON.stringify([
    { id: "dark_hub", title: "YaHalyava", imageKey: "dark_hub", imageUrl: "", actionType: "HOTSPOTS", targetUrl: "", showInHero: true, showInFeed: true, enabled: true }
  ]);

  await assertFails(
    aliceDb.collection("banner_config").doc("global").set({
      autoPlay: true,
      rotationSeconds: 7,
      heroCarouselEnabled: true,
      feedCarouselEnabled: true,
      feedAfterCard: 2,
      adGuardEnabled: true,
      slidesJson,
    })
  );

  // rotationSeconds out of 3..60 bounds rejected
  await assertFails(
    adminDb.collection("banner_config").doc("global").set({
      autoPlay: true,
      rotationSeconds: 1,
      heroCarouselEnabled: true,
      feedCarouselEnabled: true,
      feedAfterCard: 2,
      adGuardEnabled: true,
      slidesJson,
    })
  );

  await assertSucceeds(
    adminDb.collection("banner_config").doc("global").set({
      autoPlay: true,
      rotationSeconds: 7,
      heroCarouselEnabled: true,
      feedCarouselEnabled: true,
      feedAfterCard: 2,
      adGuardEnabled: true,
      slidesJson,
      updatedAtMillis: nowMs,
      updatedAt: nowTs,
    })
  );

  await assertSucceeds(unauthDb.collection("banner_config").doc("global").get());
  await assertFails(unauthDb.collection("banner_config").get());
});

test("Media CDN config: public get allowed, admin writes validated, non-admin and invalid fields rejected", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "waveyaro@gmail.com",
    email_verified: true,
  }).firestore();
  const nowMs = Date.now();
  const nowTs = new Date(nowMs - 500);

  // Non-admin cannot write media_config
  await assertFails(
    aliceDb.collection("media_config").doc("global").set({
      provider: "CLOUDINARY",
      cloudinaryCloudName: "demo_cloud",
      cloudinaryUploadPreset: "yh_unsigned",
      autoOptimize: true,
      defaultMaxWidth: 1280,
    })
  );

  // Reject invalid provider or secret-like field
  await assertFails(
    adminDb.collection("media_config").doc("global").set({
      provider: "CLOUDINARY",
      cloudinaryCloudName: "demo_cloud",
      cloudinaryUploadPreset: "yh_unsigned",
      apiSecret: "forbidden_secret",
      autoOptimize: true,
      defaultMaxWidth: 1280,
    })
  );

  // Reject uppercase/invalid cloud name or out-of-range max width
  await assertFails(
    adminDb.collection("media_config").doc("global").set({
      provider: "CLOUDINARY",
      cloudinaryCloudName: "BAD CLOUD!",
      cloudinaryUploadPreset: "yh_unsigned",
      autoOptimize: true,
      defaultMaxWidth: 1280,
    })
  );
  await assertFails(
    adminDb.collection("media_config").doc("global").set({
      provider: "CLOUDINARY",
      cloudinaryCloudName: "demo_cloud",
      cloudinaryUploadPreset: "yh_unsigned",
      autoOptimize: true,
      defaultMaxWidth: 4000,
    })
  );

  // Valid admin write succeeds
  await assertSucceeds(
    adminDb.collection("media_config").doc("global").set({
      provider: "CLOUDINARY",
      cloudinaryCloudName: "demo_cloud",
      cloudinaryUploadPreset: "yh_unsigned",
      imagekitEndpoint: "https://ik.imagekit.io/demo",
      autoOptimize: true,
      defaultMaxWidth: 1280,
      updatedAtMillis: nowMs,
      updatedAt: nowTs,
    })
  );

  // Public get works; list is admin-only
  await assertSucceeds(unauthDb.collection("media_config").doc("global").get());
  await assertFails(unauthDb.collection("media_config").get());
});




