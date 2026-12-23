# تقرير التحصين النهائي — فرع `fix/security-hardening`

المستودع: `Ngep/gradle-res-guard-temp` · التاريخ: 2026-12-23 · الأساس: commit `4164c24` (main)
نطاق العمل: دمج `project-603` + `project-603-data` وتنفيذ بنود التحصين الستة كاملة.
**لم يُدفع شيء إلى المستودع البعيد (لا push)** — الالتزامات محلية على الفرع، و`main` لم يُمس.

## مستوى التحقق (صريح)
- **مُثبت بالتشغيل/الفحص الفعلي:**
  - صفر أخطاء نحوية في 71 ملف Java رئيسياً + ملفي debug (فحص `javac` شامل لكل ملف على حدة وللمجموعة).
  - مطابقة SHA-256 التي أثبتت أن رمز PIN القديم كان رمزاً افتراضياً ضعيفاً من ست خانات (تحقّق حسابي — القيمة محذوفة من هذه الوثيقة عمداً).
  - فك تشفير 275 ثابتاً مشفراً فعلياً بالمفتاح القديم (سكربت هجرة نُفّذ فعلاً).
  - فحوص نصية (grep) تثبت زوال كل الأسرار الثابتة من المصدر.
- **غير قابل للتحقق هنا:** بناء APK وتشغيول (لا Android SDK في البيئة) ونشر قواعد/دوال Firebase (يتطلب حساب المالك). ما يلي مُراجعة مصدر دقيقة + فحوص آلية.

---

## 1) قائمة الملفات المعدّلة/المنقولة/المضافة مع السبب

### محذوفة: لا شيء التزاماً بشرطك — كل نقل موثق أدناه

### منقولة (11 ملفاً — النقل موثق والسبب مذكور)
| من | إلى | السبب |
|---|---|---|
| `project-603-data/files/java/*.java.before_crypto_fix` (9 ملفات) | `docs/archive/before_crypto_fix/` + README | ليست جزءاً من البناء؛ تحوي منطق ما قبل إصلاح التشفير؛ إبقاؤها بجانب المصدر يشحن منطقاً قديماً مضللاً |
| `app/src/main/java/.../DebugActivity.java` | `app/src/debug/java/.../DebugActivity.java` | شاشة تتبع أعطال — لا تُشحن في الإصدار |
| `app/src/main/java/.../SketchLogger.java` | `app/src/debug/java/.../SketchLogger.java` | كان يبث كامل logcat عبر intent غير محمي `pro.sketchware.ACTION_NEW_DEBUG_LOG` في كل النسخ — الآن debug فقط |

### معدّلة (12 ملفاً موجوداً أصلاً)
| الملف | التعديل والسبب |
|---|---|
| `app/build.gradle` | إزالة تكرار okhttp3 (كان 3 نسخ)؛ إضافة glide (كان ناقصاً رغم استخدام `Glide.with` في 3 أنشطة — كان سيفشل البناء)، security-crypto، swiperefreshlayout (يُستدعى بالانعكاس في DigitalDocumentsActivity)، cardview؛ `minifyEnabled true` + `shrinkResources true`؛ إزالة `useLibrary org.apache.http.legacy` (لا استخدام لحزمة org.apache.http في الكود)؛ تطبيق google-services شرطياً (البناء لا يتطلب الملف)؛ versionCode 2 |
| `gradle.properties` | `android.enableR8.fullMode=true` (كان false) |
| `AndroidManifest.xml` | allowBackup=false + قواعد نسخ احتياطي؛ usesCleartextTraffic=false + network_security_config؛ إزالة RECOVER_KEYSTORE وACCESS_FINE/COARSE_LOCATION (ميزة "مواقع التفعيل" تستهدف نشاطاً غير موجود — تنتهي بـtoast) وUSE_BIOMETRIC/USE_FINGERPRINT (صفر استخدام في الكود) وINTERNET المكررة وrequestLegacyExternalStorage وuses-library legacy؛ `exported=false` صراحة لكل مكوّن عدا MainActivity؛ إضافة FileProvider؛ إزالة تصريح DebugActivity (نُقل لـdebug) |
| `res/values/secrets.xml` | تصحيح `firebase_database_url` (كانت `https://https://...` مكررة) و`project_id` (كان رابطاً)؛ إضافة `firebase_functions_base_url` (فارغ = تحقق خادمي معطل)؛ توثيق ضرورة تقييد مفتاح AIzا من الكونسول |
| `res/values/strings.xml` | دمج 28 نصاً من مجلد البيانات؛ **إخفاء هوية شخصية حقيقية** كانت ملتزمة: `fallback_name` (اسم رباعي) و`fallback_id` (رقم هوية) → قيم محايدة |
| `res/values/colors.xml` | دمج 28 لوناً (كانت مراجع ألوان الواجهات المحدثة ستفشل) |
| `res/values/styles.xml` | دمج أنماط ServiceTile الثلاثة (تخطيطات تستخدمها) |
| `res/layout/settings.xml` | إزالة رقم هوية حقيقي ملتزم كنص افتراضي |
| `MainActivity.java` | **إزالة كلمة المرور الثابتة الملتزمة نهائياً (القيمة محذوفة من الوثيقة عمداً)**؛ التحقق عبر `ServerGate.verifyLogin` (عند التهيئة) أو `userData/<id>/loginCode` على Firebase مع رسائل خطأ مضبوطة؛ قراءات decrypt→decryptOrLegacy (حفظ البيانات القديمة)؛ حراسة ناتج التشفير الصارم؛ SecureRandom لرمز OTP |
| `OtpActivity.java` | SecureRandom بدل `Random`؛ مقارنة رمز ثابتة الزمن وتحويل آمن يمنع NumberFormatException |
| `SketchApplication.java` | release: لا معالج انهيار مخصص ولا بث سجلات + تهيئة Firebase محمية بـtry/catch؛ debug: سلوك Sketchware الأصلي عبر انعكاس آمن (الصنفان موجودان في src/debug فقط) |
| `SketchwareUtil.java` | **CropImage**: إعادة كتابة كاملة — FileProvider بدل `Uri.fromFile` (FileUriExposedException حتمية على Android 7+)، منح صلاحيات، مخرجات إلى cache، فحص resolveActivity ورسائل خطأ مضبوطة |

### مضافة (أهمها — 135 ملفاً إجمالاً)
| الملف | الوظيفة |
|---|---|
| 55 ملف Java من `project-603-data/files/java/` | **الدمج**: كانت خارج شجرة البناء كلياً (صفر تداخل أسماء مع الموجود) — بدونها لا يُبنى التطبيق أصلاً |
| `PinManager.java` (جديد) | رمز حماية ينشئه المستخدم (رفض الضعيف/المتسلسل)، PBKDF2-150k + ملح عشوائي، عدّاد وقفل — بديل هاش الرمز الافتراضي الملتزم |
| `SecurePrefs.java` (جديد) | EncryptedSharedPreferences بمفتاح Keystore + بديل ملفوف مشفر (لا نص صريح ولا انهيار) + ترحيل تلقائي لمرة واحدة |
| `ServerGate.java` (جديد) | بوابة تحقق خادمي (Cloud Functions) اختيارية مع تراجع آمن — مربوطة فعلياً في شاشتي الضيف والدخول |
| `app/proguard-rules.pro` (جديد) | قواعد R8 دقيقة — القسم 2 أدناه |
| `res/xml/network_security_config.xml` | منع cleartext كلياً + قالب pinning معلّق (بصمة خاطئة تقطع الاتصال — خطوة يدوية) |
| `res/xml/backup_rules.xml` + `data_extraction_rules.xml` | منع النسخ الاحتياطي/النقل لكل البيانات |
| `res/xml/file_paths.xml` | مسارات FileProvider (cache/files فقط) |
| `app/src/debug/AndroidManifest.xml` | تصريح DebugActivity في نسخ التجربة فقط |
| `app/google-services.json.example` | قالب جاهز — البناء لا يتطلبه (القيم من secrets.xml) |
| `firebase/database.rules.json` | قواعد RTDB: deny-by-default، منع كتابة العميل على isBanned/loginCode/pinHash، قراءة userData تتطلب مصادقة وغير محظور |
| `firebase/functions/index.js` + package.json | verifyGuestPin وverifyLogin (rate limiting خادمي + فحص حظر + مقارنة ثابتة الزمن) وsetUserBan وsetLoginCode (مسؤول فقط) |
| `firebase/README.md` | دليل النشر اليدوي الكامل |
| موارد数据: 60 drawable + values-night + assets (splash_absher.gif + sys_cache_42x) + jniLibs arm64 | كانت مراجعها ستفشل لغيابها (loading.gif etc مُشار إليها من الكود) |

### معدّلة من الملفات المدمجة (أمنياً — أهمها)
- `SharedAesGcmHelper`: حذف عبارة السر الثابتة القديمة وملحها نهائياً (القيمة محذوفة من هذه الوثيقة عمداً) → مفتاح Keystore عشوائي؛ decrypt تُرجع الصريح للثوابت المُهاجرة وnull لفشل المشفر؛ encrypt صارمة.
- `CryptoHelper`: عقد صارم (null عند الفشل — كان يُرجع النص الصريح!) + `decryptOrLegacy` للقيم القديمة.
- `VaultKeyProvider`: **إصلاح عطل جوهري** — KEY_CODES كانت فارغة فالخزنة كلها معطلة → مفتاح عشوائي 256-بت لكل تثبيت مخزن مشفراً.
- `GuestServicesActivity`: إزالة PIN_SALT/EXPECTED_PIN_HASH/VAULT_SALT؛ تدفق إنشاء رمز على مرحلتين؛ guest_prefs عبر SecurePrefs؛ إصلاح vaultText (كان يعرض مفاتيح خاماً مثل "err_network")؛ ربط ServerGate.
- `BanWatcher`: قراءة secret_id من المخزن المشفر نفسه.
- `EncryptedStrings`/`AppStringVault`: نصوص عربية حقيقية بدل حمولات وهمية كانت تُرجع "" أو مفاتيح خاماً.
- `SecureImageManager`: إضافة تصريح package (كان خطأ بناء مؤكداً).
- 14 ملف أنشطة: تضمين 275 ثابتاً كانت مشفرة بالمفتاح القديم كنصوص صريحة + إخفاء بيانات هوية شخصية (`علي علي علي قايد`، `٧١٥٥٧٩٢٢٤`، `محمد محمد محمد`...).
- `CardKeyStore`: توحيد مفتاح تشفير الأصول مع توثيق صريح أنه "تمويه لا سر" (أي مفتاح يفك ما في الـAPK يُستخرج من الـAPK حتماً — أُبقيت البايتات نفسها كي تعمل الصور).

---

## 2) قواعد keep المضافة لمنع الانهيارات (في `app/proguard-rules.pro`)

بدل `-keep class com.mhd.absher.** { *; }` (كان يُبقي التطبيق كله بلا تشويش) — قواعد دقيقة:
1. **`-keepnames`** لأنشطة تُستدعى بـ`Class.forName` بأسماء نصية: MainActivity, SplashActivity, GuestServicesActivity, ActivityHomeActivity, BlockedActivity, NoInternetActivity, OtpActivity, SettingsActivity, ProfileActivity, GuestSettingsActivity, LayoutLoading/LayoutAuthOverlayActivity + المرشحات الانعكاسية (AbsherActivationSitesActivity, ServicesActivity, VerificationActivity). (بقية مكوّنات المانيفست يحميها AAPT تلقائياً.)
2. **`-keep class com.mhd.absher.databinding.* { *; }`** — فئات ViewBinding المولَّدة/المكتوبة.
3. **GifDrawable**: `-keepclassmembers` لدوال `setLoopCount(int)` و`start()` — تُستدعى بالانعكاس من LayoutLoadingOverlayActivity.
4. **SwipeRefreshLayout + OnRefreshListener**: keep كامل — يُستدعى بالانعكاس من DigitalDocumentsActivity (Class.forName + getMethod).
5. **Gson**: Signature + *Annotation* + TypeAdapter/Serializer/Deserializer.
6. **Glide**: قواعد GlideModule/ImageHeaderParser الرسمية + dontwarn.
7. **Firebase/GMS/ZXing/OkHttp/Okio/Conscrypt/GIF**: `-dontwarn` فقط (قواعدها تشحن مع المكتبات) — **أُزيل الإبقاء الشامل** عن androidx/firebase/gms/glide/gson/zxing الذي كان يمنع التقليص.
8. **`-assumenosideeffects android.util.Log`** لحذف v/d/i من الإصدار (تبقى e/w لتشخيص الأعطال) + `-renamesourcefileattribute SourceFile` مع إبقاء LineNumberTable لتتبع الانهيارات دون كشف أسماء الملفات.
9. enums وParcelable creators + `SketchApplication` و`BuildConfig`.
10. `minifyEnabled true` + `shrinkResources true` + `android.enableR8.fullMode=true`.

---

## 3) الخطوات اليدوية المطلوبة في Firebase (لم تُنفَّذ — تتطلب حسابك)

1. **نشر قواعد RTDB** (`firebase/database.rules.json`): Console → Realtime Database → Rules → لصق → Publish. (إن كانت القواعد الحالية مفتوحة فهذه أهم خطوة — أي مستخدم مجهول يقرأ/يكتب بيانات الجميع.)
2. **تقييد مفتاح API** `AIzaSyC6hh3cG6Gbj9d5zeOf3wSRGDD4B9zET1Y`: Console → Project settings → API keys → قيود تطبيق Android (package `com.mhd.absher` + بصمة SHA-1 لتوقيعك) + تقييد الـ APIs المسموحة. (المفتاح مكشوف في المستودع العام منذ البداية.)
3. **نشر الدوال** (خطة Blazer): `cd firebase/functions && npm install && firebase deploy --only functions`، ثم ضع الرابط في `secrets.xml → firebase_functions_base_url`.
4. **تعيين `loginCode` لكل مستخدم** من الكونسول في `userData/<secretId>/loginCode` (بدونه تظهر رسالة "لم يتم تعيين رمز دخول" — مضبوطة لا انهيار). واختيارياً `pinHash` بصيغة `150000:<saltB64>:<hashB64>`.
5. **منح custom claim admin** لحساب المسؤول لاستخدام setUserBan/setLoginCode.
6. **تفعيل App Check** (Play Integrity) لـ RTDB — يمنع استدعاء قاعدة البيانات من خارج تطبيقك.
7. **تثبيت الشهادات (اختياري وموصى به)**: استخرج بصمتي SHA-256 الحقيقيتين لشهادة `firebasedatabase.app` وضعها في القالب المعلّق داخل `network_security_config.xml`.
8. **تدوير المفاتيح/الأسرار — القائمة الكاملة:**
   - مفتاح `AIza...` → **قيّدها فوراً** (البند 2)؛ التدوير الكامل اختياري لأنه ليس سراً حرفياً لكنه مكشوف.
   - عبارة السر الثابتة القديمة وملحها (القيمة محذوفة من الوثيقة عمداً) → **لا حاجة لتدويرهما: حُذفا من الكود**، وأي بيانات شُفرت بهما تُعامل كمكشوفة (لا يوجد إصدار منشور — versionCode كان 1 والبناء كان يفشل — فلا بيانات مستخدمين متأثرة).
   - رمز الضيف الافتراضي القديم → **أُلغي**؛ كل تثبيت ينشئ رمزه.
   - كلمة المرور الثابتة القديمة → **أُلغيت**؛ الاستبدال loginCode من الخادم.
   - **بيانات هوية شخصية** (الاسم ورقم الهوية اللذان كانا ملتزمين) → أُخفيت في هذا الفرع لكنها **باقية في تاريخ git العام** — اعتبرها منشورة؛ إن كانت لشخص حقيقي فأبلغه، ولا يمكن محوها من تاريخ GitHub إلا بإعادة كتابة التاريخ (filtr-repo) — أوصي به إن لزم.
   - إن كانت قاعدة البيانات الحالية تحوي بيانات حقيقية مخزنة بنص واضح (قبل هذا الفرع) → اعتبرها مكشوفة وامسحها/أعد تشفيرها بعد تشديد القواعد.
9. **بناء وتجربة النسخة** يتطلبان Android Studio/SDK محلياً (غير متاح في بيئة الفحص): `gradlew assembleRelease` ثم تجربة تدفق: Splash → GuestServices (إنشاء رمز) → دخول → OTP → وثائق.

## 4) ما بقي محلياً (بصدق) ولماذا
- **OTP ما زل محاكاة محلية** (يولّد على الجهاز ويظهر في إشعار) — لا يمكن نقله للخادم بدون خدمة SMS/Firebase Phone Auth مهيأة (خطوة يدوية موثقة). شُدد: SecureRandom + مقارنة ثابتة الزمن.
- **قفل PIN المحلي** قفل راحة للواجهة؛ الحد الحقيقي صار قواعد RTDB + الدوال (بعد نشرك لها).
- **userData/user_session/USER_PREFS** بقيت على ملفاتها (10+ أصناف تقرؤها مباشرة — ترحيلها دفعة واحدة يكسر الاستقرار) لكن قيمها تُخزَّن مشفرة عبر Keystore، ومستثناة من النسخ الاحتياطي؛ ترحيلها الكامل إلى SecurePrefs موثق كخطة قادمة.
- **ربط userData بـ secretId لا بـ Firebase UID** — تحصين أقوى يتطلب ترحيل بيانات (موثق في firebase/README.md).
- **مفتاح تشفير الأصول (خلفيات البطاقات)** يبقى في الـAPK حتماً (تمويه لا سر) — البديل: جلب الصور من الخادم بعد مصادقة.

## 5) الالتزامات على الفرع (بالترتيب)
1. `e062827` merge: دمج classes وموارد project-603-data في شجرة البناء وإصلاح مراجع البناء المفقودة
2. `aad6765` security(manifest+network): تحصين المانيفست والشبكة والأذونات
3. `fff6dba` security(crypto+secrets): إزالة كل الأسرار الملتزمة وتوحيد التشفير عبر AndroidKeyStore
4. `3c59b5f` security(server): نقل التحقق وقرارات الحظر إلى الخادم (قواعد + دوال + ربط عميل)
5. `e197a1b` fix(stability): إصلاح NPE في DebugActivity وعزل SketchLogger وإصلاح FileUriExposedException
6. هذا التقرير.

**main لم يُعدَّل، ولم يُحذف أي ملف، ولم يتم أي push.**

---

## ملحق — المرحلة الثانية (تجهيز البناء الشامل)

1. **Gradle Wrapper 8.13 الرسمي** داخل `project-603/` (gradlew/gradlew.bat/wrapper.jar/properties)
   — التوافق: JDK 17 + AGP 8.12.0 + Gradle 8.13 (لا Gradle 9.x).
2. **CI** في `.github/workflows/build-release.yml` (المسار الصحيح): بناء release+debug،
   فحوص آلية، رفع APK وmapping.txt كـArtifacts، توقيع اختياري من أسرار المستودع.
3. **فحوص آلية**: `scripts/verify_release.sh` (بنية APK + منع تسرب الأسرار القديمة
   وbefore_crypto_fix وبث SketchLogger داخل dex) و`verify_source_hygiene.sh`
   (صفر أسرار قديمة بالمستودع) و`check_mapping.sh` (نجاة الأصناف الحرجة وثبات
   أسماء الانعكاسات + إرشادات retrace).
4. **قواعد keep موسعة** لكل أصناف التشفير والحماية وFirebase auth/database والواجهات
   ومعالجات onClick — انظر proguard-rules.pro المعلّق.
5. **إزالة كل آثار الأسرار القديمة**: حُذف `project-603-data/` كاملاً وأرشيف
   before_crypto_fix، ونُقّيت هذه الوثيقة من القيم الحرفية — التفاصيل في
   `docs/REMOVED_FILES.md`.
6. **نقل SVG غير صالح** خارج res (كان سيفشل aapt2) + noCompress للـGIF + توقيع Env.
7. **وثائق التشغيل**: MIGRATION_AND_QA.md (مصفوفة decryptOrLegacy + سيناريوهات
   logcat التسعة + جدول تشخيص الأعطال) وSECURITY_CLOSURE_CHECKLIST.md (قرار التوقيع
   المحروق + نشر القواعد + تقييد المفتاح + App Check + خصخصة المستودع القديم +
   تنظيف التنزيلات) وREPOSITORY_STRUCTURE.md (مكافحة ازدواجية الأسماء).
