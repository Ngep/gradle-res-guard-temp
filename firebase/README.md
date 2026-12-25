# التحصين الخادمي — Firebase (قواعد + دوال + Cloudflare Worker)

هذا المجلد هو المصدر الخادمي الذي ينقل التحقق وقرارات الحظر من العميل إلى الخادم.
**لم يُنشر شيء تلقائياً** — الخطوات يدوية من حسابك.

## ترتيب النشر الإلزامي (المرحلة الثالثة — مهم جداً)

القواعد في `database.rules.json` الآن **صارمة**: العميل لا يقرأ إلا بياناته هو،
و`loginCode/pinHash` لا يقرأها أي عميل إطلاقاً. لذلك **يجب** نشر الـWorker أولاً
وإلا توقف تسجيل الدخول. الترتيب الصحيح:

1. **انشر Cloudflare Worker (absher-auth)** — القسم 1 أدناه.
2. **ضع رابط الـWorker في التطبيق** — القسم 2.
3. **انشر القواعد الصارمة** — القسم 3 (وتحقق بـ curl كما في القسم 3).
4. **وزّع الـAPK** — القسم 6 من docs/CONTROL_PANEL_CONTRACT.md.

> سبب هذا الترتيب: بعد نشر القواعد الصارمة، التحقق من المعرف وكلمة المرور يتم
> حصرياً عبر الخادم (الـWorker)، والعميل يأخذ توكن Firebase مخصصاً uid=secretId
> فتسمح له القواعد بقراءة بياناته فقط. أي نشر للقواعد قبل الـWorker = شاشة
> "خطأ في كلمة المرور أو رقم الهوية" للجميع.

## 1) نشر Cloudflare Worker (absher-auth) — مجاني على خطة Cloudflare المجانية

المصدر: `worker/absher-auth.js`

```bash
cd firebase/worker
npx wrangler login
npx wrangler init --from-dash   # أو أنشئ wrangler.toml:
# name = "absher-auth"
# main = "absher-auth.js"
# compatibility_date = "2026-01-01"
npx wrangler deploy
npx wrangler secret put FIREBASE_DB_URL    # مثال: https://absher-b01bb-default-rtdb.europe-west1.firebasedatabase.app
npx wrangler secret put SA_EMAIL           # بريد حساب الخدمة
npx wrangler secret put SA_PRIVATE_KEY     # المفتاح الخاص PKCS8 كاملاً
```

حساب الخدمة: Firebase Console → إعدادات المشروع → حسابات الخدمة →
"إنشاء مفتاح خاص" (JSON). خذ `client_email` و`private_key` منه.
**لا ترفع ملف الـJSON إلى المستودع ولا تشاركه.**

نقاط النهاية بعد النشر:
- `POST https://absher-auth.<حسابك>.workers.dev/verifyLogin   {secretId, password}` → `{ok, token}`
- `POST .../verifyGuestPin {secretId, pin}` → `{ok}`
- `POST .../checkId        {secretId}` → `{exists, banned}`
- `POST .../logout         {secretId}` → `{ok}`

## 2) ربط التطبيق بالـWorker

في `app/src/main/res/values/secrets.xml`:
```xml
<string name="worker_base_url" translatable="false">https://absher-auth.حسابك.workers.dev</string>
```
عندها يفضّل العميل الـWorker تلقائياً على Cloud Functions (ServerGate).

## 3) نشر قواعد قاعدة البيانات (الصارمة)

1. Firebase Console → Realtime Database → Rules.
2. الصق محتوى `database.rules.json` مكان القواعد الحالية ثم Publish.

ماذا تفعل القواعد (v2):
- كل شيء ممنوع افتراضياً (deny-by-default) بما فيه الجذر.
- `userData/<secretId>`: قراءة لصاحب البيانات فقط — عبر توكن الـWorker
  (`auth.uid === $secretId` أو `auth.token.secretId === $secretId`) أو المسؤول
  (`auth.token.admin === true`). **لا يستطيع أي عميل قراءة بيانات غيره.**
- `loginCode / passwordHash / pinHash`: لا قراءة من أي عميل ولا كتابة إلا للمسؤول —
  التحقق يتم على الخادم فقط.
- `isBanned / phoneLast4`: قراءة لصاحبها والمسؤول فقط، والكتابة للمسؤول فقط —
  لا يستطيع أحد غير الخادم/لوحة التحكم تعديل الحظر أو البيانات.
- `appConfig`: قراءة لأي مستخدم مصادق، والكتابة للمسؤول فقط (إعدادات عامة من لوحة التحكم).

تحقق بعد النشر (يجب أن يرفض):
```bash
curl "https://absher-b01bb-default-rtdb.europe-west1.firebasedatabase.app/userData.json"
# المتوقع: {"error" : "Permission denied"}
```

## 4) بديل: نشر Cloud Functions (يتطلب خطة Blazer)

المصدر: `functions/index.js`
```bash
cd firebase/functions && npm install
firebase login && firebase use absher-b01bb
firebase deploy --only functions
```
ثم ضع الرابط في `secrets.xml` → `firebase_functions_base_url`.
(الـWorker أفضل: مجاني، ويمنح التوكن المخصص الذي تحتاجه القواعد الصارمة —
دوال Functions الحالية لا تمنح توكناً، فمع القواعد الصارمة استخدم الـWorker.)

## 5) تعيين بيانات الدخول للمستخدمين (من لوحة التحكم/الكونسول)

لكل مستخدم، في `userData/<secretId>`:
- `loginCode` = كلمة مرور شاشة الدخول (6 خانات فأكثر) — لوحة التحكم تغيرها متى شاءت.
- `phoneLast4` = آخر 4 أرقام الجوال (تظهر في شاشة OTP فور تغييرها).
- `isBanned` = true/false — الحظر من الخادم/لوحة التحكم فقط.
- اختيارياً `pinHash` بصيغة `150000:<saltB64>:<hashB64>`.

العقد الكامل لحقول لوحة التحكم وأمثلة JSON: `docs/CONTROL_PANEL_CONTRACT.md`.

## 6) منح صلاحية المسؤول (لتطبيق لوحة التحكم)

حساب لوحة التحكم يُمنح ادعاء `admin: true` مرة واحدة من Admin SDK:
```js
admin.auth().setCustomUserClaims(ADMIN_UID, { admin: true });
```
عندها يقرأ ويكتب كل شيء بالتوكن العادي — دون أي سر عشوائي في الكود.
