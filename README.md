# NOVA Voice Real

Fresh Android project (`com.nova.voice`) using Kotlin, Jetpack Compose, Firebase and LiveKit. Firebase credentials and LiveKit server secrets are not included in this repository.

## What is implemented in this branch

- Email/password registration and login, password reset, anonymous guest sign-in, persistent Firebase UID, and Firestore user profile with zero starting coins/diamonds.
- Live Firestore room list/search, public room creation, host seat, configurable 5/10/15/20/25/30 seat layouts, real-time seat occupancy and room text chat.
- LiveKit microphone publishing in rooms. The Firebase callable `getLiveKitToken` issues short-lived room tokens on the server and only grants microphone publishing to a user who has a seat.
- Photo/caption moments stored in Firebase Storage and Firestore, real-time feed, and transactional like/unlike updates.
- Direct one-to-one text chats stored in Firestore; profile name/photo editing, profile ID display, wallet balance display, room list and wallet history empty states, notification preference setting and sign out.
- Firestore/Storage rules, Firebase Functions source, and a GitHub Actions debug APK artifact named `NOVA-Voice-Real`.

The APK compiles without Firebase config so CI can produce an artifact. It will show a configuration prompt until a real `google-services.json` is installed. There is no fake Firebase project or seeded test data.

## Firebase setup (Roman Urdu)

1. Firebase Console par naya project banayein. Android app add karte waqt package name bilkul `com.nova.voice` dein.
2. Firebase se `google-services.json` download karke apne project ke `app/` folder mein rakhein. Is file ko public repository mein commit na karein; `.gitignore` isay ignore karta hai.
3. Firebase Console → Authentication → Sign-in method mein **Email/Password** aur **Anonymous** dono enable karein.
4. Firestore Database banayein. Firebase CLI install/login karne ke baad project ko select karein (`firebase use --add`) aur repository root se `firebase deploy --only firestore:rules,storage` chalayein. Is se is repo ke restrictive rules deploy honge.
5. Firebase Console → Storage mein bucket create/enable karein. Storage rules bhi upar wale deploy command se publish hongi. Moment/profile images ke liye billing plan ki zaroorat par sakti hai.
6. Firebase Console mein Cloud Functions enable karein. Terminal mein `cd functions`, `npm install`, phir LiveKit server credentials ko Firebase Secret Manager mein alag alag set karein:

   ```sh
   firebase functions:secrets:set LIVEKIT_URL
   firebase functions:secrets:set LIVEKIT_API_KEY
   firebase functions:secrets:set LIVEKIT_API_SECRET
   ```

   Har prompt par LiveKit Cloud project ka URL/API key/API secret dein. **API secret sirf Functions Secret Manager mein rahe; Android app, README, GitHub Actions ya `VoiceConfig.kt` mein kabhi na daalein.**
7. Project root par `firebase deploy --only functions` chalayein. Android app `getLiveKitToken` callable se authenticated short-lived token leti hai. LiveKit Cloud account/project aur mic permission ki zaroorat hai.
8. Android Studio mein project khol kar `google-services.json` ke saath APK rebuild aur reinstall karein. Firebase project banane ke baad JSON badalne se purana APK configure nahi hota.

## Build and APK

GitHub Actions workflow `.github/workflows/build-apk.yml` har push, pull request aur manual trigger par debug APK build karke `NOVA-Voice-Real` artifact publish karta hai. `google-services.json` Actions secret ke baghair build ho sakta hai; us build ka APK Firebase se connect nahi hoga jab tak app mein apna config install na karein.

Local build (Android SDK + Java 17 + Gradle 8.9):

```sh
gradle :app:assembleDebug
```

## Important scope / production blockers

Yeh abhi complete launch-ready product nahi hai. Is branch mein private-room password verification ko intentionally disable rakha gaya hai jab tak server-side verification/member grants na hon. Coin/diamond top-up, gift transfers and splits, screenshots/recharge approvals, withdrawal processing, payment-provider integrations, VIP/store/family/task/rank/role-management panels, FCM delivery, moment comments/sharing/saving, moderation, and the full settings/permissions matrix are not implemented. Wallet balances are initialized to zero and the Firestore client rules prohibit changing them; financial flows must be added as audited server-side Functions before users can transact. The requested country conversion values are not applied by this prototype.

No source-level audit of NEXi, OneR, EParty, Nady, or Masa is included: those apps' complete screens/behavior are not available from this repository, and this project does not copy their proprietary assets or implementation.
