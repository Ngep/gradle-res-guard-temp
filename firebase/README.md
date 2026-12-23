# التحصين الخادمي — Firebase (قواعد + دوال)

هذا المجلد هو المصدر الخادمي الذي ينقل التحقق وقرارات الحظر من العميل إلى الخادم.
**لم يُنشر شيء تلقائياً** — الخطوات يدوية من حسابك في Firebase:

## 1) نشر قواعد قاعدة البيانات
1. Firebase Console → Realtime Database → Rules.
2. الصق محتوى `database.rules.json` مكان القواعد الحالية (التي — إن كانت مفتوحة —
   تسمح لأي مستخدم مجهول بقراءة/كتابة `userData` للجميع: هذا أخطر ثغرة متبقية).
3. Publish.

ماذا تفعل القواعد:
- كل شيء ممنوع افتراضياً (deny-by-default).
- قراءة `userData/<secretId>` تتطلب مصادقة + ألا يكون المستخدم محظوراً.
- **الكتابة من العميل ممنوعة كلياً** على `isBanned` و`loginCode` و`pinHash`
  و`passwordHash` — الحظر وتعيين الرموز من الخادم/الكونسول فقط.
- عقدة `bans/<uid>`: المستخدم يقرأ حالة نفسه فقط، والكتابة للخادم فقط.

## 2) نشر الدوال (يتطلب خطة Blazer — الدفع حسب الاستخدام)
```bash
cd firebase/functions
npm install
firebase login          # بحساب مالك المشروع absher-b01bb
firebase use absher-b01bb
firebase deploy --only functions
```
بعد النشر ستحصل على روابط مثل:
`https://europe-west1-absher-b01bb.cloudfunctions.net/verifyGuestPin`

## 3) ربط التطبيق بالدوال
ضع الرابط الأساسي (بدون اسم الدالة) في
`app/src/main/res/values/secrets.xml`:
```xml
<string name="firebase_functions_base_url" translatable="false">https://europe-west1-absher-b01bb.cloudfunctions.net</string>
```
عندها يفعّل العميل تلقائياً التحقق الخادمي في شاشة الضيف (ServerGate).

## 4) تعيين بيانات الدخول للمستخدمين (خطوة يدوية لكل مستخدم)
من الكونسول أو عبر دالة `setLoginCode` (للمسؤول):
- `userData/<secretId>/loginCode` = رمز الدخول (6 خانات فأكثر).
- اختيارياً `userData/<secretId>/pinHash` بصيغة `150000:<saltB64>:<hashB64>`
  للتحقق الخادمي من رمز الضيف.
بدون `loginCode` ستظهر للمستخدم رسالة "لم يتم تعيين رمز دخول لهذا الحساب"
(رسالة مضبوطة — لا انهيار).

## 5) منح صلاحية المسؤول (لدوال setUserBan/setLoginCode)
من Admin SDK أو سكربت لمرة واحدة:
```js
admin.auth().setCustomUserClaims(ADMIN_UID, { admin: true });
```

## ملاحظة معمارية صادقة
النموذج الحالي يربط العقد بـ secretId يختاره المستخدم لا بـ Firebase UID؛
التحصين الأقوى (مرحلة قادمة موثقة في تقرير التحصين): نقل `userData` ليكون
`users/<uid>` وربط كل قاعدة بـ `auth.uid` — يتطلب ترحيل بيانات وتعديل العميل.
