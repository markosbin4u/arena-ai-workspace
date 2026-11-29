# حالة مشروع GymLog

**آخر تحديث:** 29 نوفمبر 2026
**الفرع:** `arena/5aad21ac-arena-ai-workspace` · **المستودع:** [markosbin4u/arena-ai-workspace](https://github.com/markosbin4u/arena-ai-workspace)

## 1. ما أُنجز فعليًا (ومُتحقَّق منه)

| العنصر | الحالة | الدليل |
|---|---|---|
| هيكل مشروع Android Native | ✅ | `settings.gradle.kts`، `build.gradle.kts`، `app/build.gradle.kts` |
| Gradle Wrapper | ✅ | `gradlew` + `gradle/wrapper/` (Gradle 8.11.1) |
| ترجمة Kotlin/Compose | ✅ نجح | تشغيل `Android CI` رقم 46290892448 |
| اختبارات وحدة | ✅ نجحت | نفس التشغيل (خطوة `Unit tests`) |
| بناء APK للتصحيح | ✅ نجح | artifact `gymlog-debug-apk` |
| APK قابل للتثبيت | ✅ منشور | [Releases → apk-latest](https://github.com/markosbin4u/arena-ai-workspace/releases/tag/apk-latest) (6.7 MB) |
| اختبار Room (androidTest) | ⚠️ مكتوب، غير مُشغَّل | يحتاج جهاز/محاكي — CI الحالي لا يشغّله |
| فتح التطبيق على جهاز | ⬜ لم يُنفَّذ | — |

## 2. محتوى التطبيق

- **60 تمرينًا** (`ExerciseCatalog`) بالعربية والإنجليزية، منها:
  - العضلة الرئيسية والمساعدة والمثبتة، مصنفة صراحة.
  - خطوات ضبط، خطوات أداء، أخطاء شائعة، تنبيه سلامة، بدائل.
- **30 جهازًا/معدة** (`EquipmentCatalog`) موزعة على 11 نوعًا.
- **3 قوالب تدريب** (`TemplateCatalog`): جسم كامل (يومان)، علوي/سفلي (4 أيام)، PPL (6 أيام متناوبة).
- **16 مجموعة عضلية** على الخريطة، كلها مغطاة بتمارين (مُتحقَّق باختبار).

## 3. البنية التقنية

- Kotlin 2.0.21، Jetpack Compose مع Material 3، AGP 8.7.3، JDK 17.
- Room 2.6.1 + KSP: `SetLogEntity`، `WorkoutSessionEntity`، `UserPreferencesEntity`.
- `WorkoutRepository` + `WorkoutViewModel` (StateFlow).
- التنقل عبر حالة داخل `MainActivity` و`Scaffold` + `NavigationBar` (5 تبويبات).

## 4. الاختبارات الموجودة

| الملف | يغطي |
|---|---|
| `CatalogIntegrityTest` | الأعداد (60/30/3)، تفرّد المعرفات، صحة كل المراجع والبدائل، وجود نصوص الأداء والسلامة، ومنع عبارات طبية مطلقة |
| `SetValidationTest` | رفض الوزن السالب/الصفري المخالف، التكرارات، `NaN`، وتحويل كغ↔رطل |
| `BodyMapCoverageTest` | أن كل عضلة على الخريطة قابلة للوصول |
| `WorkoutDaoTest` (androidTest) | حفظ السجلات، إغلاق الجلسة، مسح السجل |

## 5. ما لم يُنجز بعد (لا يُدّعى)

- مؤقّت راحة، وتعديل/حذف مجموعة من داخل الجلسة.
- رسوم تقدم لكل تمرين.
- اختبارات واجهة Compose.
- تصدير CSV/JSON.
- تشغيل فعلي على جهاز أو محاكي.
- مراجعة المحتوى من مدرب/مختص قبل أي إصدار.

## 6. حدود المحتوى

التطبيق أداة تعليم وتتبّع، **ليس** أداة تشخيص ولا يقيس نمو العضلات. الخريطة رسم توضيحي. القوالب والأنواع إرشادية للبالغين الأصحاء. لا تُضمَّن وسائط من مصادر خارجية دون ترخيص موثق.
