# NOVA Voice

NOVA Voice is a new Android project (`com.nova.voice`) built with Kotlin and Jetpack Compose. It now includes account entry, a dark design system, Home/Moment/Message/Mine navigation, room creation and room-layout screens, gift catalog, wallet/recharge/withdrawal views, profile and social sections, store/family/task/rank views, settings and role-panel layouts. Features that require a connected service deliberately show empty or setup states; no fake users, rooms, balances, posts or messages are seeded.

## Build a debug APK

The GitHub Actions workflow builds `assembleDebug` on pushes to `main`, pull requests and manual dispatch. Its downloadable artifact is named **NOVA-Voice-New**. The checked-in `app/google-services.json` is only a build placeholder; it cannot connect to Firebase. A build artifact does not imply live backend credentials or deployed services.

For a local build, install JDK 17 and Android SDK platform/build tools 35, then run `gradle assembleDebug` with Gradle 8.9 or use Android Studio.

## Firebase setup (Roman Urdu)

1. Firebase Console (`console.firebase.google.com`) par apna naya project banayein.
2. Android app add karein aur package name bilkul `com.nova.voice` rakhein.
3. Firebase se asli `google-services.json` download karke `app/google-services.json` ko replace karein. Placeholder file se app Firebase se connect nahi hogi. Asli config ko public repo me commit na karein; file ko base64 encode karke repository secret `GOOGLE_SERVICES_JSON_BASE64` set karein, jise Actions build me safely write karta hai.
4. Authentication > Sign-in method me **Email/Password** enable karein. Is build me login email se hota hai; phone-based login aur har mobile par account limit abhi implemented nahi hain.
5. Firestore Database create karein, phir Firebase Console ke Rules tab me repository ki `firestore.rules` policy publish karein. Yeh policy sirf signed-in user ko apna profile banane aur parhne deti hai. Profile update/delete aur doosre tamam collections band hain.
6. Firebase Storage aur Cloud Messaging is build me abhi wired nahi hain; sirf unhein enable karna kaafi nahi hoga. Photo upload, push notifications aur room/chat/social data ke liye implementation aur alag least-privilege rules zaroori hain.
7. Emulator/test account par registration, login aur password reset test karein. Public launch se pehle privacy policy, terms, support process, moderation, account deletion aur production security review tayyar karein.

## Voice provider configuration

`NovaConfig.kt` me LiveKit endpoint placeholders rakhe gaye hain. Actual LiveKit/ZEGOCLOUD connection, room tokens, microphone permissions and audio transport implement nahi hue. Provider secrets ko repository ya APK me na rakhein; provider credentials secure backend/token service se dein.

## Scope and launch status

The profile identifier is a stable derivation of the Firebase Auth UID. Economy rates and gift prices are centralized in `NovaConfig.kt`; the app does not execute money/coin/diamond transactions offline. There is no live room/media transport, photo upload, persistent Moment/chat/social feed, payment verification, withdrawal processing, remote notification delivery, role assignment/permission enforcement, audit log backend or app-store release pipeline. Those need Firebase rules/functions, Storage/FCM setup and a trusted server. The PDF/video audit assets were not present in this repository, so no external-app audit of NEXi, OneR, EParty, Nady or Masa has been performed.
