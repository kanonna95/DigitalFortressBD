# Digital Fortress BD — V1.0 Foundation

এটি Native Android (Kotlin + Jetpack Compose) ভিত্তিক প্রথম প্রজেক্ট ফাউন্ডেশন।

## এই build-এ যা আছে
- Premium dark security dashboard
- Local device security audit: screen-lock status, Android API level এবং reported security patch date
- Local encrypted note demo: Android Keystore-এ AES-GCM key
- Home / Audit / Vault navigation
- No internet permission, no SMS permission, no contacts permission, no banking credential collection

## গুরুত্বপূর্ণ সীমাবদ্ধতা
- এটি পূর্ণাঙ্গ antivirus নয় এবং সব malware শনাক্ত করতে পারে না।
- অন্য অ্যাপের private data, banking PIN, OTP বা Gmail password পড়তে পারে না।
- Security score একটি সীমিত basic-check score; এটি device safety certification নয়।
- Vault অংশটি prototype foundation; production password manager হিসেবে ব্যবহার করবেন না।
- Patch freshness threshold 180 দিন একটি সাধারণ সতর্কতা-নীতি, সব Android OEM update policy-র জন্য উপযুক্ত নাও হতে পারে।

## Build করার জন্য
1. কম্পিউটারে Android Studio (JDK 17 support সহ) ইনস্টল করুন।
2. Android Studio → Open → এই `DigitalFortressBD` folder নির্বাচন করুন।
3. Gradle sync সম্পন্ন হতে দিন।
4. Android SDK Platform 35 এবং Android SDK Build-Tools ইনস্টল করুন।
5. Emulator অথবা নিজের Android ফোনে Run চাপুন।
6. APK বানাতে: Build → Build Bundle(s) / APK(s) → Build APK(s)।

Debug APK সাধারণত এখানে পাওয়া যাবে:
`app/build/outputs/apk/debug/app-debug.apk`

## Release সতর্কতা
Play Store বা production release-এর আগে:
- Independent security review ও penetration test করতে হবে।
- Vault-এ biometric gating, data lifecycle, backup policy এবং key invalidation handling সম্পূর্ণ করতে হবে।
- Security patch scoring device/OEM-aware করতে হবে।
- Privacy policy, threat model, abuse cases ও incident response লিখতে হবে।
- Release signing key নিরাপদে সংরক্ষণ করতে হবে।

## Project identity
- App name: Digital Fortress BD
- Application ID: `bd.digitalfortress.app`
- Version: `1.0.0`
- Minimum Android: 8.0 (API 26)
- Compile / Target SDK: 35
