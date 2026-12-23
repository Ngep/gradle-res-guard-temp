#!/usr/bin/env bash
# تحقق آلي بعد البناء: بنية APK + منع تسرب الأسرار/الملفات القديمة
set -euo pipefail

APK=$(ls project-603/app/build/outputs/apk/release/*.apk 2>/dev/null | head -1 || true)
if [ -z "$APK" ]; then echo "FAIL: لا يوجد release APK"; exit 1; fi
echo "APK: $APK"

unzip -l "$APK" | grep -q "classes.dex"      || { echo "FAIL: classes.dex غائب"; exit 1; }
unzip -l "$APK" | grep -q "resources.arsc"   || { echo "FAIL: resources.arsc غائب"; exit 1; }
unzip -l "$APK" | grep -q "AndroidManifest.xml" || { echo "FAIL: AndroidManifest.xml غائب"; exit 1; }
echo "OK: البنية (dex + resources.arsc + manifest)"

if unzip -l "$APK" | grep -qi "before_crypto_fix"; then
  echo "FAIL: ملفات before_crypto_fix تسربت إلى APK"; exit 1
fi
echo "OK: لا before_crypto_fix في الحزمة"

# الأسرار القديمة الممنوعة داخل dex (نصوص MUTF-8 يقرأها grep -a)
FORBIDDEN='ChangeThisToYourStrongProjectSecret|absher_pin_v1_|2dfe1277b679ad9b95ca70146b4523384e75424ea17007f4e56e20e824c4583c|Aa123456'
for dex in $(unzip -l "$APK" | awk '{print $4}' | grep -E '^classes[0-9]*\.dex$'); do
  if unzip -p "$APK" "$dex" | grep -aE "$FORBIDDEN" >/dev/null; then
    echo "FAIL: ثابت/سر قديم موجود داخل $dex"; exit 1
  fi
done
echo "OK: لا أسرار قديمة داخل dex"

if unzip -p "$APK" classes.dex | grep -a "pro.sketchware.ACTION_NEW_DEBUG_LOG" >/dev/null; then
  echo "FAIL: بث SketchLogger موجود في نسخة الإصدار"; exit 1
fi
echo "OK: SketchLogger معزول عن الإصدار"

MAP=project-603/app/build/outputs/mapping/release/mapping.txt
[ -s "$MAP" ] || { echo "FAIL: mapping.txt غائب أو فارغ (R8 لم يعمل؟)"; exit 1; }
echo "OK: mapping.txt موجود ($(wc -l < "$MAP") سطراً)"
echo "== كل فحوص الإصدار نجحت =="
