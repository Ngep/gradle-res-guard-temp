#!/usr/bin/env bash
# فحص mapping.txt: التأكد أن الأصناف الحرجة نجت وأن أسماءها محفوظة للاستدعاء الديناميكي
set -euo pipefail
MAP=project-603/app/build/outputs/mapping/release/mapping.txt
[ -s "$MAP" ] || { echo "FAIL: mapping.txt غير موجود — هل minifyEnabled true؟"; exit 1; }
echo "mapping.txt: $(wc -l < "$MAP") سطراً"

# أصناف يجب أن تحتفظ بأسمائها (تُستدعى بالانعكاس) — إن تشوهت فالقاعدة ناقصة
for cls in com.mhd.absher.MainActivity com.mhd.absher.SplashActivity com.mhd.absher.GuestServicesActivity com.mhd.absher.ActivityHomeActivity com.mhd.absher.BlockedActivity com.mhd.absher.OtpActivity; do
  if grep -q "^$cls -> " "$MAP"; then
    line=$(grep "^$cls -> " "$MAP" | head -1)
    echo "  $line"
    orig=${line%% -> *}; renamed=${line##* -> }; renamed=${renamed%%:*}
    if [ "$orig" != "$renamed" ]; then echo "FAIL: $cls تغيّر اسمه رغم -keepnames!"; exit 1; fi
  else
    echo "  (info) $cls غير موجود في mapping (محذوف بالكامل؟ راجع المانيفست)"
  fi
done

# أصناف يجب أن تنجو (keep كامل) — مسموح بتشويش اسمها لكن وجودها مطلوب
for cls in com.mhd.absher.CryptoHelper com.mhd.absher.SharedAesGcmHelper com.mhd.absher.PinManager com.mhd.absher.SecurePrefs com.mhd.absher.ServerGate; do
  grep -q "^$cls -> " "$MAP" && echo "OK: $cls ناجٍ في mapping" || { echo "FAIL: $cls اختفى من APK!"; exit 1; }
done

cat <<'MSG'
لتتبع أي انهيار من نسخة الإصدار استخدم:
  $ANDROID_HOME/cmdline-tools/latest/bin/retrace.sh mapping.txt stacktrace.txt
(ارفع mapping.txt كسّر Artifact لكل إصدار — موجود مرفقاً في هذا الـworkflow)
MSG
echo "== فحص mapping سليم =="
