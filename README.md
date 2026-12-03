# شاشة الشحن — Charging Screen

تطبيق أندرويد يعرض شاشة شحن متحركة فوق شاشة القفل طوال فترة الشحن، مع 4 أشكال متحركة قابلة للاختيار.

An Android app that shows an animated charging screen over the lock screen for the whole charging session, with 4 selectable animated styles.

## الأشكال — Styles

| النمط | الوصف |
|------|-------|
| أورورا (Aurora) | حلقة سميكة متدرجة الألوان مع فقاعات متوهجة ونقاط عائمة |
| نيون (Neon) | مذنّبان مضيئان يدوران حول الحلقة مع نجوم |
| موجة (Wave) | سائل يرتفع مع نسبة البطارية مع موجتين وفقاعات |
| نبض (Pulse) | شرائح ملونة تضيء بالتتابع مع نبضة حيّة |

## المميزات — Features

- يظهر تلقائياً عند توصيل الشاحن، فوق شاشة القفل
- يبقى ظاهراً طوال فترة الشحن ويغلق عند فصل الشاحن
- نسبة البطارية الحقيقية مع أيقونة برق وحالة الشحن
- صفحة أذونات (إشعارات + تجاوز توفير البطارية)
- تحديث من داخل التطبيق مباشرة مع فحص تلقائي عند الفتح
- يعمل بدون إنترنت وبدون إعلانات

## التقنية — Tech

- Java, Android SDK 33, minSdk 26
- Custom View rendering at 60fps (Canvas + SweepGradient)
- Foreground service + full-screen intent for lock-screen display
- In-app updater via GitHub Releases

## التحميل — Download

آخر إصدار في صفحة [Releases](https://github.com/zapks-cloud/charging-screen/releases).
