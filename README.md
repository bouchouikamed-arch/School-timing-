# مشروع التوقيت المدرسي الذكي – الجزائر

## بنية المشروع المطلوبة في جذر مستودع GitHub
- `settings.gradle.kts`
- `build.gradle.kts`
- `gradle.properties`
- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/dz/school/timing/MainActivity.kt`
- `.github/workflows/android.yml`

يجب أن تكون الملفات والمجلدات في جذر المستودع مباشرة، لا داخل مجلد إضافي متداخل.

## بناء APK
بعد رفع الملفات إلى الفرع `main`، افتح Actions وشغّل `Build Android APK`.
عند نجاح العملية، نزّل artifact باسم `timing-school-debug-apk`، ثم فك ضغطه للحصول على `app-debug.apk`.

## تنبيه حول الوظائف
هذه نسخة Android أولية تتضمن واجهة وإدخالاً أولياً للبيانات وقراءة PDF/فحوصاً أساسية. ليست بعد محركاً مكتملاً لتوليد جميع جداول الثانوية تلقائياً وفق كل القيود التفصيلية. نجاح بناء APK لا يعني اكتمال تلك الوظائف.
