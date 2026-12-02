# حالة التسليم — SolHelper

## ما تم التحقق منه

- محرك قواعد Klondike في `solver/game_state.py`: تمثيل الأعمدة السبعة، الأساس، المخزون، الرزمة المسحوبة، التحقق من البطاقات المكررة، وتوليد/تطبيق الحركات القانونية.
- محرك البحث المحدود في `solver/search.py`: يتجنب تكرار الحالات، يرتب الحركات مع تفضيل كشف البطاقات المخفية، ويعيد مساراً عند الوصول إلى 52 بطاقة في الأساس. أضيف تحقق لحد البحث.
- نموذج الرؤية في `vision/`: يكتشف مناطق مرشحة ويجرب OCR للرتبة عند توفر Tesseract. النتائج موسومة للمراجعة.
- اختبارات Python وGitHub Actions.

## ما لا يمكن اعتباره منجزاً في هذه الحزمة

هذه الملفات لا تحتوي مشروع Android Gradle/Kotlin. لذلك لا يمكن فتحها كمشروع Android Studio أو بناء APK منها مباشرة. كذلك لا يوجد فيها تنفيذ فعلي لـ MediaProjection أو Accessibility، ولا ربط تشغيلي موثوق من صورة الشاشة إلى `GameState`.

قارئ الصورة الحالي **لا يحدد الرمز الدقيق** (♠ ♥ ♦ ♣) ولا يستخرج البطاقات المخفية أو ترتيب المخزون بصورة موثوقة. لذلك لا يجوز إرسال ناتجه إلى المحرك لتنفيذ نقرات. محرك البحث يعمل فقط عندما تكون حالة اللعبة كاملة وصحيحة ومدخلة مسبقاً؛ ولا يضمن إيجاد حل لكل توزيع ضمن حد البحث.

## سبب عدم إرفاق APK

الحزمة الأصلية كانت تعديلات Smali لتطبيق خارجي وليست مصدر تطبيق Android. لا يتوفر هنا مشروع Kotlin/Gradle الأصلي ولا ملف APK الأصلي المطابق وبصمته المطلوبة، ولا مفاتيح توقيع المطور. بناء APK بديل أو ادعاء دمج خدمات Android دون هذه المكونات سيكون مضللاً، كما أن توقيع الاختبار لا يسمح بتحديث التطبيق الأصلي المثبت.

## تشغيل الاختبارات

```bash
python -m pip install -r requirements-vision.txt
python -m unittest discover -s tests -v
```

## تجربة المحركات

```bash
python solver/game_state.py docs/sample-state.json
python -m solver.search docs/sample-state.json --max-nodes 200000 --output out/solution.json
python vision/board_detector.py docs/reference-screenshots/screen-01.jpg --output out/board.json
python vision/card_recognizer.py docs/reference-screenshots/screen-01.jpg --output out/cards.json
```

**هذه حزمة مصدر Python قابلة للرفع إلى GitHub، وليست النسخة النهائية لتطبيق Android أو APK.** للوصول إلى تطبيق Android كامل، يلزم مشروع Android الأصلي المصرح بتعديله أو بناء تطبيق Android جديد فعلياً ثم تطوير واختبار قارئ بصري دقيق على مجموعة صور موسومة.
