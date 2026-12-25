# سجل المرحلة الثالثة — التنفيذ المنهجي لمتطلبات المالك

كل بند: ما تغيّر، أين، ولماذا. مستوى الإثبات مذكور في الرد التسليم.

## 1) خطأ كلمة المرور/الهوية — رسالة موحدة + تحكم لوحة التحكم
- `MainActivity.java`: كل رسائل الخطأ (خطأ اسم المستخدم/كلمة المرور، لم يتم تعيين
  رمز، تعذر التحقق) استُبدلت برسالة واحدة: **«خطأ في كلمة المرور أو رقم الهوية.»**
  (`res/values/strings.xml` → `login_error_unified`). لا تفاصيل خادم أو نظام.
- عدّاد محاولات: بعد 5 محاولات فاشلة قفل 30 ثانية (تخفيف تخمين + حماية الخطة).
- كلمة مرور الدخول تُضبط من لوحة التحكم: `userData/<secretId>/loginCode`،
  والتحقق عبر الخادم/Worker أولاً (`ServerGate.verifyLoginWithToken`) ثم قاعدة
  البيانات احتياطاً. عند نجاح الـWorker يُرقّى العميل بتوكن مخصص
  (signInWithCustomToken) فتعمل القواعد الصارمة.

## 2) مسار التنقل وتسجيل الدخول
- Splash → GuestServices → main (هوية+كلمة مرور) → OTP (4 خانات) → ActivityHome — قائم ومثبّت.
- "عدم تسجيل الخروج" (`cbRememberMe`) أصبح مفعّلاً فعلياً: يُمرَّر REMEMBER_ME
  إلى OtpActivity الذي يثبت الجلسة عبر `SessionKeepAliveHelper.setLoginSession`.
- الإعدادات: تفعيل "معرف الوجه" أو "تعتيم الصورة" يُبقي وضع تسجيل الدخول
  (مع إصلاح: لم تعد الإعدادات "تحيي" جلسة ملغاة — فُصلت مفاتيح الجلسة عن التفضيلات).

## 3) ربط آخر 4 أرقام في OTP
- `OtpActivity.java`: النص يُبنى من `otp_message_format` بآخر 4 أرقام من
  `userData/<secretId>/phoneLast4` مع مستمع حي أثناء ظهور الشاشة فقط —
  أي تغيير من لوحة التحكم ينعكس فوراً. القيمة تُخزن مشفرة محلياً (SecurePrefs)
  وتظهر فوراً عند الفتح حتى دون انتظار الشبكة.

## 4) تسجيل الخروج
- `SettingsActivity.java` (زر أسفل شاشة الإعدادات): `SessionKeepAliveHelper.logoutCompletely`
  يمسح الجلسة والكاش الشخصي ويُبقي ربط الحساب المششف (وإلا استحالت إعادة الدخول —
  كان هذا عطل الخروج القديم)، إشعار `/logout` للخادم أفضل جهد، ثم العودة من الصفر
  إلى شاشة الدخول main (هوية + كلمة مرور) بـ CLEAR_TASK.

## 5) انعدام الإنترنت
- **إصلاح جوهري**: `NetworkGuard.init(this)` لم تكن تُستدعى من أي مكان — حارس
  الشبكة العام كله كان معطلاً. فُعّلت في `SketchApplication`.
- `SplashActivity`: فحص قبل أي شيء → NoInternetActivity مباشرة فوق شاشة الخدمات.
- `GuestServicesActivity.resumeNormal`: لا نداءات ولا شاشة معرف سري بلا اتصال.
- `MainActivity`: فحص قبل التحقق → NoInternetActivity بدل رسائل الخادم.
- `ServerGate`: فحص اتصال سريع قبل أي نداء (لا انتظار ولا استهلاك).
- `SketchApplication`: تفعيل Firebase disk persistence + خفض السجلات،
  وإزالة مستمع Firebase الدائم في MainActivity (كان يُستنزف ولا يُزال)،
  وإزالة keepSynced(true) في SettingsActivity.

## 6) شاشة القفل (6 خانات)
- النص المطلوب: **«إدخال كلمة مرور شاشة القفل»** (مع بقاء الدوائر الست كما هي) —
  `GuestServicesActivity` + strings.
- `PinManager`: ختم HMAC-SHA256 على (hash|salt) بمفتاح مشتق من مفتاح الخزنة داخل
  AndroidKeyStore — أي عبث بملفات التخزين (Termux/MT Manager) يُكشف ويُمسح الرمز
  (`RESULT_TAMPERED` + رسالة `pin_tampered` + إعادة إنشاء). الترحيل للتثبيتات
  القديمة تلقائي. PBKDF2-150k + ملح عشوائي + قفل المحاولات + FLAG_SECURE كما هي.

## 7) واجهة GuestServicesActivity
- أُزيلت FLAG_SECURE عن شاشة الخدمات العامة (بقيت في الشاشات الحساسة:
  شاشة القفل، MainActivity، OtpActivity — أُضيفت لها في هذه المرحلة).
- حركة البطاقات: تثبيت عند السحب من اليمين لليسار، وحركة عند السحب من اليسار
  لليمين — ميكانيكا حتمية (مرساة يمينية) لا تعتمد على تقلب RTL بين إصدارات أندرويد.
- "عرض الكل": يعرض البطاقات التسع كاملة (قائمة رأسية بنفس النمط) و"عرض أقل" للطي.
- أُضيفت البطاقة الناقصة **"موثق أبشر"** (tile9 + أيقونة apsherverify) إلى التخطيط.

## 8) الفحص الشامل والقواعد
- `firebase/database.rules.json` v2: قواعد صارمة — قراءة البيانات لصاحبها فقط
  (uid/secretId من توكن الـWorker) أو المسؤول؛ loginCode/pinHash لا تُقرأ من أي
  عميل؛ الكتابة كلها للمسؤول فقط؛ appConfig للقراءة العامة والكتابة للمسؤول.
- `firebase/worker/absher-auth.js`: Cloudflare Worker كامل (verifyLogin + منح
  توكن مخصص، verifyGuestPin، checkId، logout) بحساب خدمة ومقارنة ثابتة الزمن.
- `ServerGate`: دعم worker_base_url (مفضل على Functions) + checkId + notifyLogout
  + توكن مخصص + فحص اتصال مسبق.
- **إخفاء الروابط**: لا يوجد رابط قاعدة بيانات صريح في أي ملف مصدري الآن —
  `SecretUrls` يفك حمولة معماة وقت التشغيل (MainActivity/GuestServices/Settings/OTP).
- `docs/CONTROL_PANEL_CONTRACT.md`: عقد لوحة التحكم الكامل.
- `firebase/README.md`: ترتيب النشر الإلزامي (Worker ← الرابط ← القواعد ← APK).

## ملاحظات توافق مقصودة
- القواعد الصارمة تتطلب نشر الـWorker قبلها (وإلا توقف الدخول) — الترتيب موثق.
- في الوضع القديم (بلا Worker وبقواعد قديمة) يستمر التطبيق بالعمل كما كان:
  تحقق محلي/قاعدة بيانات + دخول مجهول — لكن دون مزايا المنع الصارمة.
- Google API key وgoogle_app_id تبقى موارد إلزامية لتشغيل Firebase (لا تعمل
  التهيئة بدونها) — تقييدها من Firebase Console (قيود تطبيق + SHA-1) موثق في
  SECURITY_CLOSURE_CHECKLIST.md.
