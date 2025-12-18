# الناشر الذكي التلقائي - Smart Auto Publisher

تطبيق أندرويد أصلي كامل للنشر التلقائي الذكي في المجموعات مع سلوك بشري محاكاة.

## المميزات الرئيسية

### 🎯 الأتمتة الذكية
- **Accessibility Service**: للنقر التلقائي والتحكم الكامل
- **MediaProjection**: لبث الشاشة المباشر
- **سلوك بشري 100%**: تأخيرات عشوائية، انحراف بكسل، نقر منحني

### 📋 إدارة القوائم والروابط
- إنشاء وتعديل وحذف قوائم
- إضافة روابط المجموعات
- تحديد القوائم للنشر
- تصدير واستيراد البيانات

### 🗺️ خريطة النقر
- رفع صور من الكاميرا أو المعرض
- رسم مربعات على الصور
- إضافة كلمات مفتاحية للتحقق
- حفظ خطوات النقر بالترتيب

### 📱 إدارة المحتوى
- نص + صور (حتى 10) + فيديو (حتى 500 ميجا)
- رفع من مجلد للنشر الدوري
- قوالب محفوظة للمحتوى

### 📊 الإحصائيات والجدولة
- تتبع عدد المنشورات والنجاحات
- جدولة النشر لوقت محدد
- إشعارات عند الانتهاء
- وضع التجربة

### ⚙️ الإعدادات المتقدمة
- تخصيص التأخير (3-15 ثانية)
- تخصيص انحراف النقر (±20 بكسل)
- إدارة الصلاحيات
- واجهة عربية كاملة

## المتطلبات

- Android 8.0 (API 24) أو أحدث
- Android Studio Giraffe أو أحدث
- JDK 11 أو أحدث
- Gradle 8.0+

## البناء والتشغيل

### 1. استنساخ المشروع
```bash
git clone <repository-url>
cd smart-auto-publisher
```

### 2. فتح المشروع في Android Studio
```bash
# أو استخدم Android Studio مباشرة
```

### 3. بناء التطبيق
```bash
# Debug APK
./gradlew assembleDebug

# Release APK
./gradlew assembleRelease
```

### 4. تثبيت التطبيق
```bash
# Debug
./gradlew installDebug

# Release
./gradlew installRelease
```

## الإعدادات المطلوبة بعد التثبيت

### 1. تفعيل Accessibility Service
1. اذهب إلى الإعدادات → إمكانية الوصول
2. ابحث عن "الناشر الذكي"
3. فعّل الخدمة

### 2. منح الصلاحيات
- الملفات (READ/WRITE_EXTERNAL_STORAGE)
- الكاميرا (CAMERA)
- الإشعارات (POST_NOTIFICATIONS)

### 3. تفعيل MediaProjection
- سيطلب التطبيق الإذن عند بدء النشر

## هيكل المشروع

```
smart-auto-publisher/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/smartpublisher/app/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── SettingsActivity.kt
│   │   │   │   ├── automation/
│   │   │   │   │   └── AutomationEngine.kt
│   │   │   │   ├── services/
│   │   │   │   │   ├── AutomationAccessibilityService.kt
│   │   │   │   │   └── PublishingService.kt
│   │   │   │   ├── data/
│   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   ├── dao/
│   │   │   │   │   │   ├── ListDao.kt
│   │   │   │   │   │   ├── LinkDao.kt
│   │   │   │   │   │   └── ClickStepDao.kt
│   │   │   │   │   └── entities/
│   │   │   │   │       ├── ListEntity.kt
│   │   │   │   │       ├── LinkEntity.kt
│   │   │   │   │       └── ClickStepEntity.kt
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   ├── drawable/
│   │   │   │   ├── values/
│   │   │   │   └── xml/
│   │   │   └── AndroidManifest.xml
│   │   └── test/
│   ├── build.gradle.kts
│   └── proguard-rules.pro
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## التقنيات المستخدمة

### Framework & Libraries
- **Kotlin**: لغة البرمجة الأساسية
- **Android Jetpack**: Lifecycle, Room, WorkManager
- **Coroutines**: للبرمجة غير المتزامنة
- **Material Design 3**: للواجهة الحديثة

### قاعدة البيانات
- **Room Database**: لتخزين القوائم والروابط والخطوات

### الخدمات
- **Accessibility Service**: للتحكم التلقائي
- **Foreground Service**: للنشر في الخلفية
- **WorkManager**: للجدولة

## السلوك البشري

التطبيق يحاكي السلوك البشري بـ:

1. **تأخيرات عشوائية**: 3-15 ثانية بين النقرات
2. **انحراف البكسل**: ±20 بكسل من نقطة الهدف
3. **النقر المنحني**: مسار Bezier curve بدلاً من الخط المستقيم
4. **التمرير الخفيف**: سرعات متغيرة
5. **معالجة النوافذ المنبثقة**: إغلاق تلقائية

## الأداء والحجم

- **حجم التطبيق**: أقل من 25 ميجا
- **استهلاك الذاكرة**: محسّن للأجهزة الضعيفة
- **استهلاك البطارية**: خدمات محسّنة

## الترخيص

هذا المشروع مرخص تحت MIT License

## الدعم والمساهمة

للإبلاغ عن مشاكل أو المساهمة:
1. افتح Issue
2. أرسل Pull Request

## ملاحظات مهمة

⚠️ **تحذير قانوني**: هذا التطبيق مصمم للاستخدام الشخصي فقط. تأكد من الامتثال لشروط الخدمة للمنصات التي تستخدمها.

## الإصدار

الإصدار الحالي: **1.0.0**

---

تم البناء بـ ❤️ باستخدام Kotlin و Android
