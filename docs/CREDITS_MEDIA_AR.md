# مصادر الوسائط والترخيص

## صور الأجهزة في التطبيق

جميع صور الأجهزة في `app/src/main/res/drawable-nodpi/` (`eq_*.jpg`، `hero_gym.jpg`)
مصدرها **Pexels**، وتُستخدم بموجب [ترخيص Pexels](https://www.pexels.com/license/):
مجانية للاستخدام التجاري، لا تتطلب إسنادًا، ويُسمح بالتعديل.

| الجهاز (id) | صورة Pexels |
|---|---|
| `chest_press_machine` | 6539844 |
| `incline_chest_press_machine` | 3838937 |
| `cable_crossover` | 5327505 |
| `lat_pulldown` | 31329758 |
| `pullup_bar` | 11327771 |
| `hack_squat` / `smith_machine` | 5327530 |
| `leg_press` / `leg_extension` / `seated_leg_curl` / `lying_leg_curl` / `hip_thrust_machine` / `hip_abduction_machine` / `calf_raise_machine` | 6539793 |
| `treadmill` | 5320011 |
| `stationary_bike` | 7689295 |
| `seated_row_machine` / `chest_supported_row` | 5319432 |
| `dumbbell_rack` / `preacher_curl_machine` | 260352 |
| `power_rack` / `flat_bench` | 1552252 |
| `bodyweight_floor` / `back_extension_bench` / `ab_crunch_machine` | 4804320 |
| `hero_gym` | 5327505 |

> ملاحظة: بعض الأجهزة تشترك في صورة مجموعة عضلية واحدة عندما لا تتوفر صورة مطابقة
> بترخيص حر. هذا مقصود: الصورة توضيحية للمجموعة، والرسم المتجهي التفصيلي يبقى
> متاحًا كاحتياط في `MachineIllustration.kt`.

## المعالجة

كل صورة قُصّت إلى مربع 640×640، ثم حُوّلت إلى تدرّج رمادي بمدى `#060608`–`#CFC6C4`،
وأُضيفت طبقة قرمزية `#E01E2B` بشفافية 15%، مع تعميق الظلال. الأمر:

```bash
convert src.jpg -gravity center -crop 1:1 +repage -resize 640x640^ -gravity center -extent 640x640 \
  -colorspace gray -level-colors '#060608','#CFC6C4' -fill '#E01E2B' -colorize 15% \
  -brightness-contrast -6x8 -quality 76 -strip eq_<id>.jpg
```

## ما لم يُستخدم

- صور من `muscledfit.com` أو `truefitness.com` أو أي متجر أجهزة (علامات مائية/حقوق تجارية).
- صور أو فيديوهات ACE أو ExRx أو أي مرجع محمي بحقوق نشر.
- فيديو من أي نوع.

> ملاحظة تقنية: لا يجوز وضع ملفات نصية داخل `res/drawable-nodpi/` — AAPT يرفض أي
> مورد بامتداد غير معروف ويُفشل `mergeDebugResources`. لذلك هذا الملف يوثّق المصادر
> بدل ملف README داخل مجلد الموارد.
