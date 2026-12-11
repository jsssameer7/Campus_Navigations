const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "jss.shameena@gmail.com";
const STUDENT_UID = "student_uid_002";
const OTHER_STUDENT_UID = "student_uid_003";
const CAMPUS_ID = "REVA001";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("facilities").where("campusId", "==", CAMPUS_ID).get()
  );
  await assertFails(
    unauthDb.collection("announcements").where("campusId", "==", CAMPUS_ID).get()
  );
  await assertFails(unauthDb.collection("users").doc(STUDENT_UID).get());
  await assertFails(
    unauthDb.collection("facilities").doc("fac_test").set({
      campusId: CAMPUS_ID,
      name: "Fake Block",
      category: "Academic",
      building: "Block",
      locationLabel: "Label",
      description: "Desc",
      operatingHours: "9-5",
      amenitiesCsv: "WiFi",
      mapX: 0.5,
      mapY: 0.5,
      popular: false,
      sampleData: false,
      deleted: false,
      updatedBy: STUDENT_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Email spoofing defense: unverified admin email is rejected for admin writes", async () => {
  const spoofAdminDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();

  const ts = pastDate();
  await assertFails(
    spoofAdminDb.collection("facilities").doc("fac_spoof").set({
      campusId: CAMPUS_ID,
      name: "Spoof Block",
      category: "Academic",
      building: "Block",
      locationLabel: "North",
      description: "Attempt",
      operatingHours: "9-5",
      amenitiesCsv: "WiFi",
      mapX: 0.2,
      mapY: 0.3,
      popular: false,
      sampleData: false,
      deleted: false,
      updatedBy: "spoof_uid",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Bootstrapped verified Admin can create, update, and sync facilities, events, construction, photos, departments, faqs, and map config", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();

  const created = pastDate(10000);
  const updated = pastDate(1000);

  // 1. Facility create & partial update (matching Kotlin toCreateMap / toUpdateMap without `id`)
  await assertSucceeds(
    adminDb.collection("facilities").doc("fac_new_block").set({
      campusId: CAMPUS_ID,
      name: "Innovation Hub",
      category: "Laboratories",
      building: "Innovation Block",
      locationLabel: "East Wing",
      description: "Robotics & AI Lab",
      operatingHours: "9:00 AM - 6:00 PM",
      amenitiesCsv: "Robotics|AI Lab|WiFi",
      mapX: 0.42,
      mapY: 0.38,
      latitude: 13.115,
      longitude: 77.635,
      popular: true,
      sampleData: false,
      deleted: false,
      updatedBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    adminDb.collection("facilities").doc("fac_new_block").update({
      name: "Innovation Hub v2",
      mapX: 0.48,
      mapY: 0.41,
      updatedBy: ADMIN_UID,
      updatedAt: updated,
    })
  );

  // Reject immutable createdAt modification or ghost field
  await assertFails(
    adminDb.collection("facilities").doc("fac_new_block").update({
      createdAt: updated,
      updatedBy: ADMIN_UID,
      updatedAt: updated,
    })
  );
  await assertFails(
    adminDb.collection("facilities").doc("fac_ghost").set({
      id: "fac_ghost", // forbidden @DocumentId field in payload
      campusId: CAMPUS_ID,
      name: "Ghost",
      category: "Academic",
      building: "B",
      locationLabel: "L",
      description: "D",
      operatingHours: "9-5",
      amenitiesCsv: "",
      mapX: 0.5,
      mapY: 0.5,
      popular: false,
      sampleData: false,
      deleted: false,
      updatedBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // 2. Announcement / Notice Board event with Base64 poster
  await assertSucceeds(
    adminDb.collection("announcements").doc("evt_hackathon_1").set({
      campusId: CAMPUS_ID,
      title: "REVA Hack 2026",
      category: "Hackathons",
      summary: "24-hour campus coding marathon",
      details: "Held at Swami Vivekananda Block Auditorium",
      dateLabel: "Dec 15",
      timeLabel: "9:00 AM",
      locationName: "Swami Vivekananda Block",
      facilityId: "fac_vivekananda_block",
      featured: true,
      runningNow: true,
      posterBase64: "dGVzdF9wb3N0ZXJfYmFzZTY0",
      mapX: 0.25,
      mapY: 0.35,
      deleted: false,
      updatedBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // 3. Construction Zone
  await assertSucceeds(
    adminDb.collection("construction_zones").doc("zone_1").set({
      campusId: CAMPUS_ID,
      title: "North Walkway Repaving",
      description: "Use Central Park shaded trail",
      severity: "BLOCKED",
      mapX: 0.3,
      mapY: 0.4,
      expectedEndDate: "Dec 30",
      active: true,
      deleted: false,
      updatedBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // 4. Campus Photo with exact place pin
  await assertSucceeds(
    adminDb.collection("campus_photos").doc("photo_cloud_1").set({
      campusId: CAMPUS_ID,
      title: "Main Entrance Dome",
      caption: "Morning view of REVA Gate",
      facilityId: "fac_main_gate",
      placeName: "Main Gate",
      mapX: 0.12,
      mapY: 0.16,
      imageBase64: "c2FtcGxlX2NhbXB1c19waG90bw==",
      deleted: false,
      updatedBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // 5. Department, FAQ & Map Config
  await assertSucceeds(
    adminDb.collection("departments").doc("dept_cloud_1").set({
      campusId: CAMPUS_ID,
      name: "School of Computing",
      schoolBlock: "CV Raman Block",
      description: "CSE & AI programs",
      coursesCsv: "B.Tech CSE|M.Tech AI",
      facultyCsv: "Dr. Rao",
      buildingLocation: "Block A",
      contactInfo: "cse@reva.edu.in",
      facilityId: "fac_cv_raman",
      sampleData: false,
      deleted: false,
      updatedBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    adminDb.collection("faqs").doc("faq_cloud_1").set({
      campusId: CAMPUS_ID,
      category: "Library",
      question: "What are library timings?",
      answer: "8:00 AM to 8:00 PM",
      keywords: "library timing hours",
      deleted: false,
      updatedBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    adminDb.collection("campus_map_config").doc("default").set({
      campusId: CAMPUS_ID,
      blueprintAspectRatio: 0.914,
      mapTitle: "REVA University Campus Blueprint 2026",
      updatedBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Signed-in Student on another phone can read synced campus collections via filtered queries, but CANNOT mutate them", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const ts = pastDate(5000);
  await adminDb.collection("facilities").doc("fac_synced").set({
    campusId: CAMPUS_ID,
    name: "Synced Admin Facility",
    category: "Academic",
    building: "Block C",
    locationLabel: "Center",
    description: "Synced across phones",
    operatingHours: "9-5",
    amenitiesCsv: "AC",
    mapX: 0.5,
    mapY: 0.5,
    popular: true,
    sampleData: false,
    deleted: false,
    updatedBy: ADMIN_UID,
    createdAt: ts,
    updatedAt: ts,
  });

  const studentDb = testEnv
    .authenticatedContext(STUDENT_UID, {
      email: "friend@reva.edu.in",
      email_verified: true,
    })
    .firestore();

  // Filtered Kotlin query succeeds
  await assertSucceeds(
    studentDb.collection("facilities").where("campusId", "==", CAMPUS_ID).get()
  );
  // Unfiltered query rejected (no blanket read)
  await assertFails(studentDb.collection("facilities").get());

  // Student CANNOT create, update, or delete campus facilities or events
  await assertFails(
    studentDb.collection("facilities").doc("fac_synced").update({
      name: "Hacked Name",
      updatedBy: STUDENT_UID,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(studentDb.collection("facilities").doc("fac_synced").delete());
  await assertFails(
    studentDb.collection("announcements").doc("evt_bad").set({
      campusId: CAMPUS_ID,
      title: "Unauthorized Event",
      category: "College Events",
      summary: "Summary",
      details: "Details",
      dateLabel: "Today",
      timeLabel: "Now",
      locationName: "Gate",
      facilityId: "fac_main_gate",
      featured: false,
      runningNow: true,
      deleted: false,
      updatedBy: STUDENT_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("User profiles, RBAC escalation guard, bookmarks & search history isolation", async () => {
  const studentDb = testEnv
    .authenticatedContext(STUDENT_UID, {
      email: "friend@reva.edu.in",
      email_verified: true,
    })
    .firestore();
  const otherDb = testEnv
    .authenticatedContext(OTHER_STUDENT_UID, {
      email: "other@reva.edu.in",
      email_verified: true,
    })
    .firestore();
  const ts = pastDate(5000);

  // Student CANNOT self-assign ADMIN role
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      email: "friend@reva.edu.in",
      fullName: "Friend",
      role: "ADMIN",
      languageCode: "en",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student creates STUDENT profile & updates language
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      email: "friend@reva.edu.in",
      fullName: "Friend Student",
      role: "STUDENT",
      languageCode: "en",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).update({
      languageCode: "kn",
      updatedAt: pastDate(1000),
    })
  );
  // Cannot self-promote via update
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      role: "ADMIN",
      updatedAt: pastDate(500),
    })
  );

  // Cross-user PII read & bookmark write denied
  await assertFails(otherDb.collection("users").doc(STUDENT_UID).get());
  await assertSucceeds(
    studentDb
      .collection("users")
      .doc(STUDENT_UID)
      .collection("bookmarks")
      .doc("fac_library")
      .set({
        facilityId: "fac_library",
        createdAt: ts,
      })
  );
  await assertSucceeds(
    studentDb
      .collection("users")
      .doc(STUDENT_UID)
      .collection("bookmarks")
      .get()
  );
  await assertFails(
    otherDb
      .collection("users")
      .doc(STUDENT_UID)
      .collection("bookmarks")
      .get()
  );
});

test("Admin grant propagation allows newly promoted user to edit campus data", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const ts = pastDate(4000);

  await assertSucceeds(
    adminDb.collection("admins").doc(STUDENT_UID).set({
      uid: STUDENT_UID,
      email: "friend@reva.edu.in",
      grantedBy: ADMIN_UID,
      createdAt: ts,
    })
  );

  const promotedDb = testEnv
    .authenticatedContext(STUDENT_UID, {
      email: "friend@reva.edu.in",
      email_verified: true,
    })
    .firestore();

  await assertSucceeds(
    promotedDb.collection("faqs").doc("faq_promoted").set({
      campusId: CAMPUS_ID,
      category: "Admissions",
      question: "Where is admissions?",
      answer: "Administration Block",
      keywords: "admissions office",
      deleted: false,
      updatedBy: STUDENT_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Regression: Admin check-before-write (get on missing doc then set + partial update) succeeds across shared collections", async () => {
  const adminDb = testEnv
    .authenticatedContext("ZMdrPLgokoWk9wKwkKWffd6BizP2", {
      email: "JSS.Shameena@gmail.com",
      email_verified: true,
    })
    .firestore();

  const studentDb = testEnv
    .authenticatedContext(STUDENT_UID, {
      email: "friend@reva.edu.in",
      email_verified: true,
    })
    .firestore();

  // Mirror CloudCampusRepository.upsertAnnouncement exact get() -> set() -> get() -> update() sequence
  const annRef = adminDb.collection("announcements").doc("ann_674d071e");
  const missingSnap = await assertSucceeds(annRef.get());
  if (missingSnap.exists) {
    throw new Error("Expected missing document before initial create");
  }

  // Signed-in student checking non-existent campus doc get() is safe, but still cannot write or get invalid campusId doc
  const studentMissingSnap = await assertSucceeds(
    studentDb.collection("announcements").doc("ann_674d071e").get()
  );
  if (studentMissingSnap.exists) {
    throw new Error("Expected missing document for student get()");
  }

  const created = pastDate(10000);
  await assertSucceeds(
    annRef.set({
      campusId: CAMPUS_ID,
      title: "REVA Sports & Hackathon Notice",
      category: "Hackathons",
      summary: "Live event on campus",
      details: "Main Auditorium",
      dateLabel: "Dec 18",
      timeLabel: "10:00 AM",
      locationName: "Swami Vivekananda Block",
      facilityId: "fac_vivekananda_block",
      featured: true,
      runningNow: true,
      mapX: 0.31,
      mapY: 0.44,
      deleted: false,
      updatedBy: "ZMdrPLgokoWk9wKwkKWffd6BizP2",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    annRef.update({
      title: "Updated REVA Hackathon Notice",
      category: "Hackathons",
      summary: "Updated live event summary",
      details: "Main Auditorium Hall B",
      dateLabel: "Dec 18",
      timeLabel: "11:00 AM",
      locationName: "Swami Vivekananda Block",
      facilityId: "fac_vivekananda_block",
      featured: true,
      runningNow: false,
      posterBase64: "dGVzdF9wb3N0ZXJfYmFzZTY0",
      mapX: 0.35,
      mapY: 0.45,
      deleted: false,
      updatedBy: "ZMdrPLgokoWk9wKwkKWffd6BizP2",
      updatedAt: pastDate(1000),
    })
  );

  // Verify pre-write get() on missing docs across all other shared collections
  for (const col of [
    "facilities",
    "departments",
    "faqs",
    "construction_zones",
    "campus_photos",
    "campus_map_config",
  ]) {
    await assertSucceeds(adminDb.collection(col).doc("missing_doc_check").get());
  }

  // Existing document belonging to another campusId must still be denied on get()
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("announcements").doc("ann_other_campus").set({
      campusId: "OTHER999",
      title: "Other Campus Event",
      category: "College Events",
      summary: "S",
      details: "D",
      dateLabel: "Today",
      timeLabel: "Now",
      locationName: "Other",
      facilityId: "fac_1",
      featured: false,
      runningNow: false,
      deleted: false,
      updatedBy: "other_admin",
      createdAt: created,
      updatedAt: created,
    });
  });
  await assertFails(studentDb.collection("announcements").doc("ann_other_campus").get());
});

test("Email-based admin invites pre-approve friend, allow claiming admins/{uid}, block spoofed unverified emails, and support revocation", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();

  const friendEmail = "basavarajbgowda0@gmail.com";
  const friendUid = "FriendUidMixedCase123";
  const ts = pastDate(5000);

  // Non-admin cannot create an invite
  const studentDb = testEnv
    .authenticatedContext(STUDENT_UID, {
      email: "regular@reva.edu.in",
      email_verified: true,
    })
    .firestore();
  await assertFails(
    studentDb.collection("admin_invites").doc(friendEmail).set({
      email: friendEmail,
      grantedBy: STUDENT_UID,
      createdAt: ts,
    })
  );

  // Admin creates verified email admin invite
  await assertSucceeds(
    adminDb.collection("admin_invites").doc(friendEmail).set({
      email: friendEmail,
      grantedBy: ADMIN_UID,
      createdAt: ts,
    })
  );

  // Unverified spoof account with friend's email cannot claim or act as admin
  const spoofFriendDb = testEnv
    .authenticatedContext("spoof_friend_uid", {
      email: friendEmail,
      email_verified: false,
    })
    .firestore();
  await assertFails(spoofFriendDb.collection("admin_invites").doc(friendEmail).get());
  await assertFails(
    spoofFriendDb.collection("faqs").doc("faq_spoof_friend").set({
      campusId: CAMPUS_ID,
      category: "General",
      question: "Q",
      answer: "A",
      keywords: "k",
      deleted: false,
      updatedBy: "spoof_friend_uid",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Verified friend signs in, reads their invite, creates ADMIN user profile, claims admins/{uid}, and writes campus FAQ
  const friendDb = testEnv
    .authenticatedContext(friendUid, {
      email: "BasavarajBGowda0@gmail.com",
      email_verified: true,
    })
    .firestore();

  const inviteSnap = await assertSucceeds(friendDb.collection("admin_invites").doc(friendEmail).get());
  if (!inviteSnap.exists) {
    throw new Error("Expected admin_invites document to be readable by invited verified friend");
  }

  await assertSucceeds(
    friendDb.collection("users").doc(friendUid).set({
      userId: friendUid,
      email: friendEmail,
      fullName: "Basavaraj B gowda",
      role: "ADMIN",
      languageCode: "en",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    friendDb.collection("admins").doc(friendUid).set({
      uid: friendUid,
      email: friendEmail,
      grantedBy: friendUid,
      createdAt: ts,
    })
  );

  // Idempotent update on admins/{uid} succeeds when admin re-syncs grant
  await assertSucceeds(
    adminDb.collection("admins").doc(friendUid).set({
      uid: friendUid,
      email: friendEmail,
      grantedBy: ADMIN_UID,
      createdAt: pastDate(2000),
    })
  );

  await assertSucceeds(
    friendDb.collection("faqs").doc("faq_friend_admin").set({
      campusId: CAMPUS_ID,
      category: "General",
      question: "Friend admin FAQ?",
      answer: "Verified works across devices",
      keywords: "friend admin",
      deleted: false,
      updatedBy: friendUid,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin revokes friend's admin privileges -> friend loses admin write access
  await assertSucceeds(adminDb.collection("admins").doc(friendUid).delete());
  await assertSucceeds(adminDb.collection("admin_invites").doc(friendEmail).delete());
  await assertSucceeds(
    adminDb.collection("users").doc(friendUid).update({
      role: "STUDENT",
      updatedAt: pastDate(1000),
    })
  );

  await assertFails(
    friendDb.collection("faqs").doc("faq_after_revoke").set({
      campusId: CAMPUS_ID,
      category: "General",
      question: "Revoked?",
      answer: "Should fail",
      keywords: "revoked",
      deleted: false,
      updatedBy: friendUid,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});


