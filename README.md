# NOVA Voice

Fresh Android app (`com.nova.voice`) using Kotlin, Jetpack Compose, Firebase and LiveKit. No legacy PANDE/NOVA source, seeded users, rooms, posts, messages, coins or gifts are included.

## Implemented

- Firebase email/password registration and login, password reset, guest sign-in, persistent Firebase UID, editable profile and zero-start Coin/Diamond balances.
- Firestore room list/search, public room creation, 5/10/15/20/25/30 seat layouts, real-time seat occupancy and room text chat.
- LiveKit microphone publishing through the Firebase callable `getLiveKitToken`; server tokens grant microphone publishing only to seated users.
- Photo/caption Moment uploads to Firebase Storage, real-time feed, transactional like/unlike, and direct one-to-one text chats.
- Firebase Functions source, Firestore and Storage rules, and GitHub Actions debug APK build with artifact `NOVA-Voice-Real`.

The app prompts for Firebase setup if `google-services.json` is absent. The owner account display is Dark Moon (`mehtabboss19@gmail.com`), but an email address is not a password, does not create an account, and does not grant Owner permissions. Use Firebase password reset for an existing account. Owner role must be assigned by a trusted backend only after verifying control of the mailbox; do not grant it from an editable profile field. Login currently supports Firebase email/password and guest sign-in only; Google, phone/SMS, Facebook and Apple providers need separate Firebase/provider-console configuration and client implementations.

## Firebase setup (Roman Urdu)

1. Firebase Console par apna project banayein. Android app add karte waqt package name bilkul `com.nova.voice` rakhein.
2. `google-services.json` download karke `app/` folder mein rakhein. Isay public repository mein commit na karein; `.gitignore` is file ko ignore karta hai.
3. Authentication → Sign-in method mein **Email/Password** aur **Anonymous** enable karein. Google, Phone, Facebook aur Apple providers ko Firebase console aur unke apne OAuth credentials ke saath alag configure karna hoga; app filhaal email/password aur guest login support karta hai.
4. Firestore Database banayein. Firebase CLI se project select karein (`firebase use --add`), phir repository root se `firebase deploy --only firestore:rules,storage` chalayein.
5. Firebase Console mein Storage bucket create/enable karein. Profile aur Moment images isi Storage rules se protected hain.
6. Firebase Console mein Cloud Functions enable karein. `cd functions && npm install` ke baad LiveKit credentials ko Secret Manager mein set karein:

   ```sh
   firebase functions:secrets:set LIVEKIT_URL
   firebase functions:secrets:set LIVEKIT_API_KEY
   firebase functions:secrets:set LIVEKIT_API_SECRET
   ```

   API secret sirf Functions Secret Manager mein rahe; Android app ya repository mein kabhi na rakhein.
7. Repository root se `firebase deploy --only functions` chalayein. `getLiveKitToken` authenticated, short-lived room token deta hai.
8. Apne Firebase project ke `google-services.json` ke saath APK rebuild/reinstall karein; JSON add karne ke baad pehle se bana APK automatically configure nahi hota.

## Build

GitHub Actions workflow `.github/workflows/build-apk.yml` har push, pull request aur manual run par debug APK artifact `NOVA-Voice-Real` publish karta hai. Local build ke liye Android SDK, JDK 17 aur Gradle 8.9 chahiye:

```sh
gradle :app:assembleDebug
```

## Remaining before launch

This is not yet a complete A-to-Z product. Private-room password verification, Coin/Diamond purchases/transfers and splits, screenshot duplicate prevention and recharge approvals, withdrawal processing, payment-provider integrations, FCM delivery, Moments comments/share/save/gifts, voice notes, moderation/reporting, full profile and account settings, VIP/store/backpack/family/tasks/ranks, staff panels and permission hierarchy, and immutable audit records remain unimplemented. Wallet balances are server-owned and rules prohibit client writes. These financial and authorization features require audited server-side implementation before use.

The requested exchange values and gift catalog are documented in `NovaConfig.kt` but are not yet wired into wallet transactions. No PDF/video audit assets were available in the repository; the external apps NEXi, OneR, EParty, Nady and Masa have not been independently audited here.
