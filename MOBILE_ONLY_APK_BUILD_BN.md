# শুধু Android মোবাইল দিয়ে APK Build করার গাইড

এই প্রজেক্টে GitHub Actions workflow যোগ করা হয়েছে। এতে ফোনের ব্রাউজার থেকেই cloud-এ Android build চালিয়ে APK নামানো যাবে। ফোনে Android Studio বা Android SDK ইনস্টল করার প্রয়োজন নেই।

## যা লাগবে
- GitHub account
- Chrome বা অন্য browser
- এই ZIP ফাইল

## ধাপ ১ — GitHub repository তৈরি
1. ফোনে https://github.com খুলে sign in করুন।
2. `+` → `New repository` চাপুন।
3. Repository name দিন `DigitalFortressBD`।
4. Private নির্বাচন করতে পারেন।
5. `Create repository` চাপুন।

## ধাপ ২ — ZIP-এর ফাইল আপলোড
1. Repository-এর `Add file` → `Upload files` খুলুন।
2. ZIP আগে ফোনে Extract করুন।
3. Extract করা ফোল্ডারের ভেতরের সব ফাইল ও `.github` hidden folder-সহ repository-তে আপলোড করুন।
4. Commit changes করুন।

নোট: `.github/workflows/build-apk.yml` ফাইলটি অবশ্যই `.github/workflows/` পথেই থাকতে হবে। মোবাইলের file picker hidden folder না দেখালে GitHub-এর web upload-এ সমস্যা হতে পারে; সে ক্ষেত্রে GitHub mobile app বা browser-এর Desktop site ব্যবহার করুন।

## ধাপ ৩ — Cloud build চালানো
1. Repository-এর `Actions` tab খুলুন।
2. `Build Digital Fortress BD APK` workflow নির্বাচন করুন।
3. `Run workflow` চাপুন।
4. Build শেষ হওয়া পর্যন্ত অপেক্ষা করুন। প্রথমবার কয়েক মিনিট লাগতে পারে।

## ধাপ ৪ — APK ডাউনলোড
1. সফল workflow run খুলুন।
2. নিচে `Artifacts` অংশে `DigitalFortressBD-debug-apk` চাপুন।
3. ZIP artifact ডাউনলোড ও extract করুন।
4. `app-debug.apk` ফোনে ইনস্টল করুন।
5. Android অনুমতি চাইলে কেবল পরিচিত উৎসের APK ইনস্টল করার অনুমতি দিন।

## গুরুত্বপূর্ণ
- এই workflow Debug APK তৈরি করে; এটি Play Store release build নয়।
- GitHub Actions build সফল না হওয়া পর্যন্ত APK আছে বলে ধরে নেবেন না।
- APK install করার আগে source repository ও workflow যাচাই করুন।
- Production release-এর আগে independent security review, signing-key management, privacy review এবং device testing আবশ্যক।
- এই V1.0 foundation পূর্ণাঙ্গ antivirus নয়; অন্য অ্যাপের private data, bank PIN, OTP বা Gmail password পড়ে না।
- GitHub account-এ source code রাখা হলে repository visibility সম্পর্কে সচেতন থাকুন। Public repository করলে source code সবার কাছে দৃশ্যমান হবে।
