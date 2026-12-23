#!/usr/bin/env bash
# نظافة المصدر: لا أسرار قديمة، لا ملفات أرشيف داخل شجرة التطبيق، لا SVG في res
set -euo pipefail

if find project-603/app/src -name "*before_crypto_fix*" 2>/dev/null | grep -q .; then
  echo "FAIL: ملف before_crypto_fix داخل شجرة مصدر التطبيق"; exit 1
fi
echo "OK: لا before_crypto_fix في شجرة التطبيق"

FORBIDDEN='ChangeThisToYourStrongProjectSecret|absher_pin_v1_|2dfe1277b679ad9b95ca70146b4523384e75424ea17007f4e56e20e824c4583c|Aa123456'
HITS=$(grep -rE "$FORBIDDEN" project-603 docs firebase \
  --include="*.java" --include="*.xml" --include="*.md" --include="*.json" --include="*.gradle" 2>/dev/null || true)
if [ -n "$HITS" ]; then
  echo "FAIL: أسرار/ثوابت قديمة موجودة في المصدر:"; echo "$HITS" | head -10; exit 1
fi
echo "OK: صفر أسرار قديمة في المصدر والوثائق"

if find project-603/app/src/main/res -name "*.svg" 2>/dev/null | grep -q .; then
  echo "FAIL: ملف .svg داخل res (يفشل aapt2)"; exit 1
fi
echo "OK: لا SVG في res"

# استثناء أسطر التعليقات (التوثيق يذكر النمط القديم عمداً)
URI_HITS=$(grep -rn "Uri\.fromFile" project-603/app/src --include="*.java" \
  | sed 's/^[^:]*:[0-9]*://' | sed 's/^[[:space:]]*//' | grep -vE "^//|^\*" || true)
if [ -n "$URI_HITS" ]; then
  echo "FAIL: Uri.fromFile موجود في الكود (FileUriExposedException):"; echo "$URI_HITS"; exit 1
fi
echo "OK: لا Uri.fromFile"
echo "== نظافة المصدر سليمة =="
