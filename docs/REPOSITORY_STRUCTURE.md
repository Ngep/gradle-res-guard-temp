# البنية المعيارية للمستودع — ومكافحة ازدواجية الأسماء

## الشجرة المعيارية (المصدر الوحيد للحقيقة)
```
├── .github/workflows/build-release.yml   ← المسار الوحيد الذي يقرأه GitHub (احذر .workflows خطأً)
├── .gitignore
├── docs/
│   ├── SECURITY_HARDENING_REPORT.md
│   ├── MIGRATION_AND_QA.md
│   ├── SECURITY_CLOSURE_CHECKLIST.md
│   ├── REPOSITORY_STRUCTURE.md
│   ├── REMOVED_FILES.md
│   └── archive-vectors/
├── firebase/                              (قواعد + دوال + README — للنشر اليدوي)
├── project-603/                           ← مشروع Gradle الوحيد القابل للبناء
│   ├── gradlew / gradlew.bat
│   ├── gradle/wrapper/gradle-wrapper.{jar,properties}
│   ├── build.gradle / settings.gradle / gradle.properties
│   └── app/
│       ├── build.gradle / proguard-rules.pro / google-services.json.example
│       └── src/{main,debug}/...
└── scripts/{verify_release,verify_source_hygiene,check_mapping}.sh
```

## قواعد صارمة
1. **لا مجلدات بأسماء عربية مكررة** (`مشروع 603`, `بيانات المشروع 603`, `فايربيس`) —
   مصدر ازدواجية وتسريب. أُضيفَت إلى `.gitignore`؛ إن كانت مرفوعة سابقاً في
   مستودعك الخاص فأزلها: `git rm -r "مشروع 603" "بيانات المشروع 603" "فايربيس" && git commit`.
2. **لا ملفات خارج هذا الهيكل** تُبنى أو تُختبر — أي نسخة "مصدّرة" جديدة من
   Sketchware تُدمج في `project-603/app/src/main` ثم تُحذف النسخة (موثقة في
   REMOVED_FILES.md كيف تم ذلك).
3. **mلفات حساسة ممنوعة بإطلاقاً** (مغطاة في .gitignore): keystore/p12/jks،
   keystore_base64.txt، nafath_db.json، google-services.json الحقيقي، APK/AWB.
4. **workflow** حصراً في `.github/workflows/` — أي مسار آخر لن يعمل ولن يعطيك خطأً
   واضحاً (لدرس مستفاد).
5. الفرع `fix/security-hardening` للتطوير، و`main` لا يُعدَّل إلا بدمج مراجَع عبر PR.
