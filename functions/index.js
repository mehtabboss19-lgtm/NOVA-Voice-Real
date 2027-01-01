const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { defineSecret } = require("firebase-functions/params");
const { AccessToken } = require("livekit-server-sdk");

initializeApp();

const livekitUrl = defineSecret("LIVEKIT_URL");
const livekitApiKey = defineSecret("LIVEKIT_API_KEY");
const livekitApiSecret = defineSecret("LIVEKIT_API_SECRET");

exports.getLiveKitToken = onCall(
  {
    secrets: [livekitUrl, livekitApiKey, livekitApiSecret],
  },
  async (request) => {
    if (!request.auth) {
      throw new HttpsError("unauthenticated", "Sign in before joining voice rooms.");
    }

    const roomId = request.data?.roomId;
    if (typeof roomId !== "string" || !/^[A-Za-z0-9_-]{1,128}$/.test(roomId)) {
      throw new HttpsError("invalid-argument", "A valid room ID is required.");
    }

    const db = getFirestore();
    const [roomSnapshot, profileSnapshot, seatsSnapshot] = await Promise.all([
      db.collection("rooms").doc(roomId).get(),
      db.collection("users").doc(request.auth.uid).get(),
      db.collection("rooms").doc(roomId).collection("seats")
        .where("uid", "==", request.auth.uid).limit(1).get(),
    ]);

    if (!roomSnapshot.exists || roomSnapshot.get("active") !== true) {
      throw new HttpsError("not-found", "This room is no longer active.");
    }
    if (roomSnapshot.get("private") === true) {
      throw new HttpsError("permission-denied", "Private room access is not enabled.");
    }
    if (!profileSnapshot.exists) {
      throw new HttpsError("failed-precondition", "Your user profile is missing.");
    }

    const canPublish = !seatsSnapshot.empty;
    const participantName = profileSnapshot.get("name") || "NOVA User";
    const token = new AccessToken(livekitApiKey.value(), livekitApiSecret.value(), {
      identity: request.auth.uid,
      name: participantName,
      ttl: "15m",
    });
    token.addGrant({
      roomJoin: true,
      room: roomId,
      canPublish,
      canSubscribe: true,
      canPublishData: true,
    });

    return {
      serverUrl: livekitUrl.value(),
      token: await token.toJwt(),
    };
  },
);
