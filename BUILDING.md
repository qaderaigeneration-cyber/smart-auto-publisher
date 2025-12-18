# دليل البناء والتطوير

## المتطلبات

### البرامج المطلوبة
- **Android Studio**: Giraffe (2022.3.1) أو أحدث
- **JDK**: 11 أو أحدث
- **Android SDK**: API 24 (Android 8.0) أو أحدث
- **Gradle**: 8.0 أو أحدث (يتم تثبيته تلقائياً مع Android Studio)

### الأجهزة المطلوبة للاختبار
- جهاز Android أو محاكي بـ Android 8.0 فما فوق
- الحد الأدنى من الذاكرة: 2 GB RAM

## خطوات الإعداد

### 1. استنساخ المشروع
```bash
git clone <repository-url>
cd smart-auto-publisher
```

### 2. فتح المشروع في Android Studio
```bash
# إذا كنت في سطر الأوامر
open -a "Android Studio" .

# أو افتح Android Studio وحدد المشروع يدويًا
```

### 3. انتظر تحميل Gradle
عند فتح المشروع لأول مرة، سيقوم Android Studio بـ:
- تحميل المكتبات
- بناء الفهارس
- تجميع الموارد

هذا قد يستغرق 5-10 دقائق.

## البناء والتشغيل

### بناء Debug APK
```bash
./gradlew assembleDebug
```

الملف الناتج: `app/build/outputs/apk/debug/app-debug.apk`

### بناء Release APK
```bash
./gradlew assembleRelease
```

الملف الناتج: `app/build/outputs/apk/release/app-release.apk`

### تثبيت على جهاز متصل
```bash
# Debug
./gradlew installDebug

# Release
./gradlew installRelease
```

### تشغيل التطبيق من Android Studio
1. اختر جهاز أو محاكي من قائمة الأجهزة
2. اضغط على زر Run (أو Shift + F10)

## الإعدادات المطلوبة بعد التثبيت

### 1. تفعيل Accessibility Service
1. افتح الإعدادات
2. اذهب إلى إمكانية الوصول (Accessibility)
3. ابحث عن "الناشر الذكي"
4. فعّل الخدمة

### 2. منح الصلاحيات
التطبيق سيطلب الصلاحيات التالية:
- **الملفات**: للوصول إلى الصور والفيديوهات
- **الكاميرا**: لالتقاط صور خريطة النقر
- **الإشعارات**: لإرسال إشعارات النشر

### 3. تفعيل MediaProjection
عند بدء النشر، سيطلب التطبيق إذن بث الشاشة.

## الاختبار

### اختبار يدوي
1. أنشئ قائمة جديدة
2. أضف روابط للمجموعات
3. أضف خطوات النقر (خريطة النقر)
4. استخدم وضع التجربة أولاً

### اختبار الوحدات
```bash
./gradlew test
```

### اختبار الأداء
```bash
./gradlew connectedAndroidTest
```

## استكشاف الأخطاء

### المشكلة: Gradle sync فشل
**الحل:**
```bash
./gradlew clean
./gradlew sync
```

### المشكلة: Accessibility Service لا يعمل
**الحل:**
1. تأكد من تفعيل الخدمة من الإعدادات
2. أعد تشغيل التطبيق
3. تحقق من سجل الأخطاء في Logcat

### المشكلة: النقر التلقائي لا يعمل
**الحل:**
1. تأكد من تفعيل Accessibility Service
2. تأكد من أن التطبيق لديه صلاحيات كافية
3. اختبر على تطبيق بسيط أولاً

## عرض السجلات

### من Android Studio
1. افتح Logcat (View → Tool Windows → Logcat)
2. اختر جهازك من القائمة العلوية
3. ابحث عن "SmartPublisher" أو "AutomationEngine"

### من سطر الأوامر
```bash
./gradlew logcat
```

## التوثيق

### هيكل الكود
- `MainActivity.kt`: الشاشة الرئيسية
- `automation/AutomationEngine.kt`: محرك الأتمتة
- `services/AutomationAccessibilityService.kt`: خدمة Accessibility
- `data/`: قاعدة البيانات والـ DAOs

### التعليقات
جميع الملفات تحتوي على تعليقات بالعربية توضح الوظائف الرئيسية.

## الإصدار

### إعداد Release APK
1. إنشاء مفتاح التوقيع:
```bash
keytool -genkey -v -keystore release.keystore -keyalg RSA -keysize 2048 -validity 10000 -alias smartpublisher
```

2. تحديث `build.gradle.kts`:
```kotlin
signingConfigs {
    release {
        storeFile = file("release.keystore")
        storePassword = "your_password"
        keyAlias = "smartpublisher"
        keyPassword = "your_password"
    }
}
```

3. بناء Release APK:
```bash
./gradlew assembleRelease
```

## المساعدة والدعم

للمزيد من المعلومات:
- اقرأ README.md
- راجع التعليقات في الكود
- تحقق من سجلات الأخطاء في Logcat

---

**ملاحظة**: هذا دليل تطوير شامل. للمستخدمين العاديين، راجع README.md.
