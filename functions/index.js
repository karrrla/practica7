const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

/**
 * Firestore trigger: cuando se crea una nueva notificación para un usuario,
 * envía el push notification via FCM automáticamente.
 */
exports.sendPushOnNotification = functions.firestore
  .document("users/{userId}/notifications/{notificationId}")
  .onCreate(async (snap, context) => {
    const { userId } = context.params;
    const { title, body } = snap.data();

    if (!title || !body) return null;

    const userDoc = await admin
      .firestore()
      .collection("users")
      .doc(userId)
      .get();

    if (!userDoc.exists) return null;

    const fcmToken = userDoc.data().fcmToken;
    if (!fcmToken) return null;

    try {
      await admin.messaging().send({
        token: fcmToken,
        notification: { title, body },
        android: {
          priority: "high",
          notification: { channelId: "practica7_notifications" },
        },
      });
      functions.logger.info(`Notificación enviada a usuario ${userId}`);
    } catch (error) {
      functions.logger.error(`Error enviando FCM a ${userId}:`, error);
    }

    return null;
  });
