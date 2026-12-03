const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { onCall, onRequest, HttpsError } = require("firebase-functions/v2/https");
const functionsV1 = require("firebase-functions/v1");
const admin = require("firebase-admin");
const crypto = require("crypto");

admin.initializeApp();
const db = admin.firestore();
const messaging = admin.messaging();

/**
 * Helper: Fetch all registered FCM device tokens for a user.
 */
async function getUserTokens(uid) {
  const snap = await db.collection("users").doc(uid).collection("devices").get();
  return snap.docs.map((d) => d.data().token || d.id).filter(Boolean);
}

/**
 * 1. Cross-Device Push Notification on New Chat Message
 */
exports.onChatMessageCreated = onDocumentCreated(
  "conversations/{conversationId}/messages/{messageId}",
  async (event) => {
    const message = event.data?.data();
    if (!message) return;

    const { conversationId } = event.params;
    const convSnap = await db.collection("conversations").doc(conversationId).get();
    if (!convSnap.exists) return;

    const conv = convSnap.data();
    const senderId = message.senderId;
    const senderName = (conv.participantNames && conv.participantNames[senderId]) || "New Message";
    const recipients = (conv.participantIds || []).filter((uid) => uid !== senderId);

    for (const uid of recipients) {
      const tokens = await getUserTokens(uid);
      if (tokens.length === 0) continue;

      await messaging.sendEachForMulticast({
        tokens,
        notification: {
          title: senderName,
          body: message.messageText || "Sent you a message",
        },
        data: {
          type: "chat",
          relatedId: conversationId,
          title: senderName,
          body: message.messageText || "",
        },
      });
    }
  }
);

/**
 * 2. Cross-Device Push Notification on In-App Notification Creation
 * Covers roommate requests, verification updates, report updates, and payment logs.
 */
exports.onUserNotificationCreated = onDocumentCreated(
  "users/{userId}/notifications/{notificationId}",
  async (event) => {
    const notif = event.data?.data();
    if (!notif) return;

    const tokens = await getUserTokens(event.params.userId);
    if (tokens.length === 0) return;

    await messaging.sendEachForMulticast({
      tokens,
      notification: {
        title: notif.title || "RentMate",
        body: notif.message || "",
      },
      data: {
        type: notif.type || "general",
        relatedId: notif.relatedId || "",
        title: notif.title || "RentMate",
        body: notif.message || "",
      },
    });
  }
);

/**
 * 3. Create Razorpay Order (Callable)
 * Configure RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET in Firebase Functions secrets/env.
 */
exports.createRazorpayOrder = onCall(async (request) => {
  if (!request.auth) {
    throw new HttpsError("unauthenticated", "Authentication required.");
  }

  const { amountPaise, householdId, receipt } = request.data || {};
  if (!amountPaise || amountPaise <= 0 || !householdId) {
    throw new HttpsError("invalid-argument", "Valid amountPaise and householdId are required.");
  }

  const keyId = process.env.RAZORPAY_KEY_ID;
  const keySecret = process.env.RAZORPAY_KEY_SECRET;
  if (!keyId || !keySecret) {
    throw new HttpsError("failed-precondition", "Razorpay server credentials are not configured.");
  }

  const authHeader = Buffer.from(`${keyId}:${keySecret}`).toString("base64");
  const resp = await fetch("https://api.razorpay.com/v1/orders", {
    method: "POST",
    headers: {
      Authorization: `Basic ${authHeader}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      amount: Math.round(amountPaise),
      currency: "INR",
      receipt: receipt || `rm_${Date.now()}`,
      notes: { householdId, uid: request.auth.uid },
    }),
  });

  if (!resp.ok) {
    const errText = await resp.text();
    throw new HttpsError("internal", `Razorpay order creation failed: ${errText}`);
  }

  return await resp.json();
});

/**
 * 4. Razorpay Webhook Verification
 */
exports.razorpayWebhook = onRequest(async (req, res) => {
  const secret = process.env.RAZORPAY_WEBHOOK_SECRET;
  if (!secret) {
    res.status(500).send("Webhook secret not configured");
    return;
  }

  const signature = req.headers["x-razorpay-signature"];
  const expected = crypto
    .createHmac("sha256", secret)
    .update(JSON.stringify(req.body))
    .digest("hex");

  if (signature !== expected) {
    res.status(400).send("Invalid signature");
    return;
  }

  const event = req.body?.event;
  if (event === "payment.captured") {
    const payment = req.body.payload?.payment?.entity;
    const householdId = payment?.notes?.householdId;
    const uid = payment?.notes?.uid;
    if (householdId && payment?.id) {
      await db
        .collection("households")
        .doc(householdId)
        .collection("payments")
        .doc(`rzp_${payment.id}`)
        .set({
          paymentId: `rzp_${payment.id}`,
          householdId,
          payerId: uid || "unknown",
          amountInPaise: payment.amount,
          paymentMethod: "Razorpay",
          referenceId: payment.id,
          status: "Completed",
          paymentDate: Date.now(),
        });
    }
  }
  res.status(200).send("OK");
});

/**
 * 5. Cascading Cleanup on Firebase Auth Account Deletion
 */
exports.cleanupDeletedUser = functionsV1.auth.user().onDelete(async (user) => {
  const uid = user.uid;
  const userRef = db.collection("users").doc(uid);

  await db.recursiveDelete(userRef);
  await db.collection("roommates").doc(uid).delete().catch(() => {});

  const bucket = admin.storage().bucket();
  await bucket.deleteFiles({ prefix: `users/${uid}/` }).catch(() => {});
});
