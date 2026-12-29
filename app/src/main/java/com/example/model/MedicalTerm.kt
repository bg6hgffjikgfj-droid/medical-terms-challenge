package com.example.model

data class MedicalTerm(
    val id: Int,
    val arabic: String,
    val english: String,
    val category: String,
    val example: String
) {
    val iconEmoji: String
        get() = when {
            id == 1 || id == 35 -> "🫀"
            category == "التحاليل" || category == "العلامات الحيوية" -> "🩸"
            category == "الصيدلة" -> "💊"
            category == "الطوارئ" -> "🚑"
            category == "المستشفى" || category == "الكادر الطبي" -> "🏥"
            category == "المناعة" || category == "الميكروبات" || category == "التغذية" -> "🧬"
            else -> "🩺"
        }
}

object MedicalTermsDatabase {
    val allTerms: List<MedicalTerm> = listOf(
        // 1 - 10: الأعضاء والأمراض الشائعة
        MedicalTerm(1, "قلب", "Heart", "الأعضاء", "Heart: القلب يضخ الدم إلى جميع أنحاء الجسم."),
        MedicalTerm(2, "دماغ", "Brain", "الأعضاء", "Brain: الدماغ هو مركز التحكم في الجهاز العصبي."),
        MedicalTerm(3, "رئة", "Lung", "الأعضاء", "Lung: الرئة مسؤولة عن تبادل الأكسجين أثناء التنفس."),
        MedicalTerm(4, "كبد", "Liver", "الأعضاء", "Liver: الكبد ينقي الدم وينتج العصارة الصفراوية."),
        MedicalTerm(5, "عظم", "Bone", "الأعضاء", "Bone: العظم يمنح الجسم القوة والدعامة الهيكلية."),
        MedicalTerm(6, "سكري", "Diabetes", "الأمراض", "Diabetes: السكري حالة مزمنة تؤثر على مستوى السكر في الدم."),
        MedicalTerm(7, "ضغط", "Hypertension", "الأمراض", "Hypertension: ارتفاع ضغط الدم المستمر يتطلب متابعة طبية."),
        MedicalTerm(8, "سرطان", "Cancer", "الأمراض", "Cancer: الكشف المبكر عن السرطان يزيد فرص الشفاء."),
        MedicalTerm(9, "ربو", "Asthma", "الأمراض", "Asthma: الربو يسبب ضيقاً في الشعب الهوائية وصعوبة في التنفس."),
        MedicalTerm(10, "صداع", "Headache", "الأعراض", "Headache: الصداع من أكثر الأعراض شيوعاً وقد ينتج عن الإجهاد."),

        // 11 - 20: العلامات الحيوية والأدوية
        MedicalTerm(11, "دم", "Blood", "التحاليل", "Blood: فحص الدم يكشف الكثير من المؤشرات الصحية."),
        MedicalTerm(12, "بول", "Urine", "التحاليل", "Urine: تحليل البول يساعد في تقييم صحة الكلى والمسالك."),
        MedicalTerm(13, "سكر الدم", "Blood Sugar", "التحاليل", "Blood Sugar: قياس سكر الدم الصائم ضروري لمرضى السكري."),
        MedicalTerm(14, "ضغط الدم", "Blood Pressure", "العلامات الحيوية", "Blood Pressure: المعدل الطبيعي لضغط الدم يقارب 120/80 ملم زئبق."),
        MedicalTerm(15, "حرارة", "Temperature", "العلامات الحيوية", "Temperature: ارتفاع درجة حرارة الجسم قد يدل على وجود التهاب."),
        MedicalTerm(16, "دواء", "Medicine", "الصيدلة", "Medicine: يجب الالتزام بالجرعة المحددة عند تناول أي دواء."),
        MedicalTerm(17, "مضاد حيوي", "Antibiotic", "الصيدلة", "Antibiotic: المضاد الحيوي يعالج العدوى البكتيرية ولا يعالج الفيروسات."),
        MedicalTerm(18, "مسكن", "Painkiller", "الصيدلة", "Painkiller: المسكن يساعد على تخفيف الألم الحاد أو المزمن."),
        MedicalTerm(19, "حقنة", "Injection", "الصيدلة", "Injection: تُعطى بعض الأدوية عبر الحقنة العضلية أو الوريدية."),
        MedicalTerm(20, "فيتامين", "Vitamin", "التغذية", "Vitamin: الفيتامينات ضرورية لدعم المناعة ووظائف الجسم."),

        // 21 - 30: المستشفى والأعراض
        MedicalTerm(21, "طبيب", "Doctor", "الكادر الطبي", "Doctor: يشخص الطبيب الحالة المرضية ويصف العلاج المناسب."),
        MedicalTerm(22, "ممرض", "Nurse", "الكادر الطبي", "Nurse: يتابع الممرض العلامات الحيوية ويرعى المريض باستمرار."),
        MedicalTerm(23, "مريض", "Patient", "المستشفى", "Patient: راحة المريض وسلامته هما الأولوية الأولى في المستشفى."),
        MedicalTerm(24, "طوارئ", "Emergency", "المستشفى", "Emergency: قسم الطوارئ يستقبل الحالات الحرجة على مدار الساعة."),
        MedicalTerm(25, "غرفة العمليات", "Operating Room", "المستشفى", "Operating Room: تُجرى العمليات الجراحية داخل غرفة العمليات المعقمة."),
        MedicalTerm(26, "ألم", "Pain", "الأعراض", "Pain: تحديد مكان وشدة الألم يساعد في الوصول للتشخيص الدقيق."),
        MedicalTerm(27, "حمى", "Fever", "الأعراض", "Fever: الحمى هي ارتفاع ملحوظ في حرارة الجسم استجابةً للعدوى."),
        MedicalTerm(28, "سعال", "Cough", "الأعراض", "Cough: السعال رد فعل طبيعي لتنظيف الممرات التنفسية."),
        MedicalTerm(29, "دوخة", "Dizziness", "الأعراض", "Dizziness: الدوخة قد تحدث بسبب الجفاف أو هبوط الضغط."),
        MedicalTerm(30, "غثيان", "Nausea", "الأعراض", "Nausea: الغثيان هو الشعور بالرغبة في التقيؤ."),

        // 31 - 40: التخصصات والأجهزة الطبية
        MedicalTerm(31, "جراحة", "Surgery", "التخصصات", "Surgery: الجراحة تعالج الإصابات والأمراض بالتدخل الجراحي."),
        MedicalTerm(32, "أطفال", "Pediatrics", "التخصصات", "Pediatrics: طب الأطفال يهتم بصحة الرضع والأطفال والمراهقين."),
        MedicalTerm(33, "عيون", "Ophthalmology", "التخصصات", "Ophthalmology: طب العيون يعنى بفحص النظر وأمراض العين."),
        MedicalTerm(34, "أسنان", "Dentistry", "التخصصات", "Dentistry: طب الأسنان يهتم بصحة الفم واللثة والأسنان."),
        MedicalTerm(35, "قلب", "Cardiology", "التخصصات", "Cardiology: طب القلب تخصص طبي يشخص ويعالج أمراض القلب والأوعية."),
        MedicalTerm(36, "سماعة", "Stethoscope", "الأجهزة", "Stethoscope: يستخدم الطبيب السماعة لسماع نبضات القلب وأصوات الرئة."),
        MedicalTerm(37, "ميزان", "Scale", "الأجهزة", "Scale: الميزان الطبي يقيس وزن المريض بدقة لتحديد الجرعات."),
        MedicalTerm(38, "جهاز قياس الضغط", "Blood Pressure Monitor", "الأجهزة", "Blood Pressure Monitor: يقيس جهاز قياس الضغط الضغط الانقباضي والانبساطي."),
        MedicalTerm(39, "أشعة", "X-Ray", "الأجهزة", "X-Ray: الأشعة السينية تظهر صورة واضحة للعظام والكسور."),
        MedicalTerm(40, "منظار", "Endoscope", "الأجهزة", "Endoscope: المنظار أداة دقيقة لفحص الأعضاء الداخلية دون جراحة كبرى."),

        // 41 - 50: النساء والولادة والطوارئ
        MedicalTerm(41, "حمل", "Pregnancy", "النساء والولادة", "Pregnancy: المتابعة الدورية خلال الحمل تحافظ على صحة الأم والجنين."),
        MedicalTerm(42, "ولادة", "Delivery", "النساء والولادة", "Delivery: الولادة الآمنة تتم تحت إشراف فريق طبي متخصص."),
        MedicalTerm(43, "جنين", "Fetus", "النساء والولادة", "Fetus: ينمو الجنين داخل الرحم وتُتابع حركته بالموجات فوق الصوتية."),
        MedicalTerm(44, "رحم", "Uterus", "النساء والولادة", "Uterus: الرحم هو العضو الذي يحتضن الجنين طوال فترة الحمل."),
        MedicalTerm(45, "رضاعة", "Breastfeeding", "النساء والولادة", "Breastfeeding: الرضاعة الطبيعية تقوي مناعة الطفل منذ أيامه الأولى."),
        MedicalTerm(46, "إسعاف", "Ambulance", "الطوارئ", "Ambulance: سيارة الإسعاف تنقل المصابين بسرعة مع تقديم الرعاية الأولية."),
        MedicalTerm(47, "جرح", "Wound", "الطوارئ", "Wound: يجب تعقيم الجرح جيداً لمنع التلوث وتسريع الالتئام."),
        MedicalTerm(48, "كسر", "Fracture", "الطوارئ", "Fracture: الكسر هو انقطاع في استمرارية العظم ويحتاج لتثبيت."),
        MedicalTerm(49, "حرق", "Burn", "الطوارئ", "Burn: تبريد الحرق بالماء الفاتر خطوة إسعافية أولية مهمة."),
        MedicalTerm(50, "نزيف", "Bleeding", "الطوارئ", "Bleeding: الضغط المباشر يساعد في إيقاف النزيف لحين وصول المساعدة."),

        // 51 - 60: التغذية والمناعة والميكروبات
        MedicalTerm(51, "بروتين", "Protein", "التغذية", "Protein: البروتين أساسي لبناء العضلات وتجديد أنسجة الجسم."),
        MedicalTerm(52, "كالسيوم", "Calcium", "التغذية", "Calcium: الكالسيوم عنصر مهم لصحة العظام والأسنان."),
        MedicalTerm(53, "حديد", "Iron", "التغذية", "Iron: نقص الحديد يؤدي إلى فقر الدم والشعور بالإرهاق."),
        MedicalTerm(54, "دهون", "Fat", "التغذية", "Fat: الدهون الصحية تمد الجسم بالطاقة وتساعد في امتصاص الفيتامينات."),
        MedicalTerm(55, "سكر", "Sugar", "التغذية", "Sugar: الإفراط في تناول السكر يرفع خطر الإصابة بالسمنة والسكري."),
        MedicalTerm(56, "مناعة", "Immunity", "المناعة", "Immunity: جهاز المناعة يدافع عن الجسم ضد الميكروبات والأمراض."),
        MedicalTerm(57, "فيروس", "Virus", "المناعة", "Virus: الفيروس كائن دقيق يتكاثر داخل خلايا الجسم الحية."),
        MedicalTerm(58, "بكتيريا", "Bacteria", "المناعة", "Bacteria: بعض البكتيريا نافعة للهضم وبعضها يسبب التهابات."),
        MedicalTerm(59, "لقاح", "Vaccine", "المناعة", "Vaccine: اللقاح يدرب جهاز المناعة على مقاومة الأمراض المعدية."),
        MedicalTerm(60, "عدوى", "Infection", "المناعة", "Infection: غسل اليدين بانتظام يقلل من انتقال العدوى.")
    )
}

data class DailyChallengeInfo(
    val dateKey: String,
    val title: String,
    val terms: List<MedicalTerm>
)

object DailyChallengeProvider {
    fun todayChallenge(nowMillis: Long = System.currentTimeMillis()): DailyChallengeInfo {
        val formatter = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val dateKey = formatter.format(java.util.Date(nowMillis))
        val daySeed = (nowMillis / 86_400_000L).toInt()
        val themeIndex = kotlin.math.abs(daySeed) % 5

        val (title, categories) = when (themeIndex) {
            0 -> "تحدي اليوم: مصطلحات الطوارئ 🚑" to setOf("الطوارئ", "المستشفى")
            1 -> "تحدي اليوم: مصطلحات القلب والأعضاء ❤️" to setOf("الأعضاء", "التخصصات")
            2 -> "تحدي اليوم: مصطلحات التحاليل 🧪" to setOf("التحاليل", "العلامات الحيوية")
            3 -> "تحدي اليوم: مصطلحات الصيدلة والأدوية 💊" to setOf("الصيدلة", "الأجهزة")
            else -> "تحدي اليوم: مصطلحات المناعة والميكروبات 🛡️" to setOf("المناعة", "الميكروبات", "التغذية")
        }

        val rng = java.util.Random(dateKey.hashCode().toLong())
        val themeTerms = MedicalTermsDatabase.allTerms
            .filter { it.category in categories }
            .shuffled(rng)
            .distinctBy { it.arabic }

        val picked = themeTerms.take(5).toMutableList()
        if (picked.size < 5) {
            val existingIds = picked.map { it.id }.toSet()
            val existingArabic = picked.map { it.arabic }.toSet()
            val extras = MedicalTermsDatabase.allTerms
                .filter { it.id !in existingIds && it.arabic !in existingArabic }
                .shuffled(rng)
                .distinctBy { it.arabic }
            picked.addAll(extras.take(5 - picked.size))
        }

        return DailyChallengeInfo(
            dateKey = dateKey,
            title = title,
            terms = picked
        )
    }
}
