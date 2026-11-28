# الموسوعة الشافعية — حزمة الرفع المسطح على GitHub

جميع ملفات المشروع موضوعة بشكل **مسطح** (بدون مجلدات فرعية) لتسهيل رفعها مباشرة إلى GitHub، بينما يتولى ملف `build-apk.yml` إنشاء هيكلية مجلدات أندرويد الكاملة ونقل كل ملف لمساره الصحيح تلقائياً قبل بناء الـ APK.

## خطوات الرفع وبناء ملف APK على GitHub
1. فك ضغط ملف `AlMawsuahAlShafiiyah_GitHub_Flat.zip`.
2. ارفع جميع الملفات (ما عدا `build-apk.yml`) إلى المجلد الرئيسي (Root) في مستودعك على GitHub.
3. ارفع ملف `build-apk.yml` داخل المسار: `.github/workflows/build-apk.yml` (أو أنشئه من تبويب **Actions → set up a workflow yourself** والصق محتواه).
4. افتح تبويب **Actions** وانتظر اكتمال بناء `Build Al-Mawsuah Al-Shafiiyah APK` (دقيقتان تقريباً).
5. حمّل ملف التطبيق من قسم **Artifacts** باسم `AlMawsuahAlShafiiyah-debug-apk` وثبّته على هاتفك الأندرويد.
