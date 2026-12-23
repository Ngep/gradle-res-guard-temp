# خطة الإغلاق الأمني — بعد ثبات البناء (مرتّبة، نفّذها بالترتيب)

## المرحلة 0 — قرار التوقيع (قبل أي توزيع) ⚠️ أهم قرار
ملف `default-apk-signer-keystore.p12` كان في مجلد التنزيلات — أي أنه مكشوف.
- إن وُقّعت به نسخ APK ووصلت لمستخدمين: اعتبر الشهادة **محروقة** — أي شخص معه
  الملف يستطيع توقيع "تحديث" مزور لتطبيقك. الإجراء:
  1. أنشئ keystore جديداً: `keytool -genkeypair -v -keystore absher-release.jks -keyalg RSA -keysize 4096 -validity 10000 -alias absher`
  2. احفظه خارج الهاتق/المستودع، وارفع أسراره إلى GitHub Secrets:
     `ABSHER_KEYSTORE_PATH/PASSWORD/ALIAS/KEY_PASSWORD` (base64 للملف وفكّه في خطوة CI — راجع التعليق في build.gradle).
  3. أول توزيع بالشهادة الجديدة يتطلب من المستخدمين **إزالة النسخة القديمة ثم التثبيت**
     (فشل INSTALL_FAILED_UPDATE_INCOMPATIBLE مقصود — وقع ذلك في بيان التحديث).
- إن لم يوقَّع به شيء وصل لمستخدمين: اعزله في مكان آمن واعتبره تجريبياً وابدأ keystore جديداً على أي حال.

## المرحلة 1 — قاعدة البيانات (أهم خطوة أمنية)
1. Firebase Console → Realtime Database → Rules → الصق `firebase/database.rules.json` → Publish.
2. تحقق فوراً أنه لم يعد مفتوحاً:
```bash
curl -s "https://absher-b01bb-default-rtdb.europe-west1.firebasedatabase.app/userData.json"
# المتوقع: {"error":"Permission denied"} — إن رجع بيانات فالقواعد لم تُنشر!
```
3. راجع البيانات الحالية: أي بيانات مخزنة بنص واضح من قبل → احذفها/أعد إدخالها.
4. عيّن `loginCode` لكل مستخدم.

## المرحلة 2 — مفتاح Firebase API
1. Console → Project settings → API keys → مفتاح `AIza...`:
   Application restrictions → Android apps → أضف `com.mhd.absher` + SHA-1 لشهادة التوقيع **الجديدة** + SHA-1 لشهادة debug.
2. API restrictions → قصّره على الـ APIs المستخدمة (Realtime Database, Identity Toolkit).
3. (اختياري تدوير كامل) أنشئ مفتاحاً جديداً مقيداً واحذف القديم، وحدّث `secrets.xml`/`google-services.json`.

## المرحلة 3 — App Check
Console → App Check → Realtime Database → Play Integrity (أو Debug provider للتجربة).

## المرحلة 4 — المستودع القديم العام Ngep/gradle-res-guard-temp
1. Settings → General → Danger Zone → **Change visibility → Private** (أو Delete إن لم تحتجه).
2. تذكير: تاريخه يحوي الأسرار القديمة — خصخصته تمنع الانكشاف؛ إن كان له forks أو
   نسخ مخبأة لدى GitHub فاطلب من GitHub Support إخلاء الكاش (اختياري، متاح).
3. أي بيانات/أسرار كانت فيه اعتبرها منشورة: المفتاح قُيّد (مرحلة 2)، والرموز القديمة
   أُلغيت من الكود، والبيانات الشخصية أُبلغ صاحبها.

## المرحلة 5 — تنظيف مجلد التنزيلات في الهاتف/Termux
```bash
cd ~/storage/downloads 2>/dev/null || cd /sdcard/Download
mkdir -p ~/secure-vault && chmod 700 ~/secure-vault
# انقل (لا تحذف قبل قرار التوقيع في المرحلة 0):
mv default-apk-signer-keystore.p12 ~/secure-vault/ 2>/dev/null
rm -f keystore_base64.txt          # نسخة نصية مكشوفة من مفتاح — تُتلف فوراً
rm -f nafath_db.json               # إن كانت بيانات حقيقية: انقلها للمخزن الآمن بدل الحذف
rm -f *.apk                        # النسخ التجريبية — أعد بناء نظيفة من CI
ls -la ~/secure-vault              # تحقق
```
قاعدة دائمة: لا keystore ولا json بيانات ولا APK في Downloads ولا في أي مستودع.

## المرحلة 6 — ما بعد الإغلاق
1. شغّل CI وتأكد أن الفحوص الثلاثة خضراء في أول تشغيل حقيقي.
2. جرّب سيناريوهات MIGRATION_AND_QA.md التسعة على نسخة release.
3. فعّل تنبيهات Firebase (Budget alerts) وراجع Usage أسبوعياً أول شهر.
4. دوّن بصمة SHA-1 الجديدة وسياسة التوقيع في README خاص.
