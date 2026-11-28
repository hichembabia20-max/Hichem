package com.example.data.model

data class ArabicLetter(
  val id: String,
  val order: Int,
  val nameAr: String,
  val nameEn: String,
  val isolated: String,
  val initial: String,
  val medial: String,
  val finalForm: String,
  val phonetic: String,
  val pronunciationTipAr: String,
  val exampleWord: String,
  val exampleTranslit: String,
  val exampleMeaning: String,
  val harakatFatha: String,
  val harakatKasra: String,
  val harakatDamma: String,
  val sunOrMoon: String,
)

enum class VocabCategory(
  val key: String,
  val titleAr: String,
  val titleEn: String,
) {
  GREETINGS("greetings", "التحيات", "Greetings"),
  FAMILY("family", "الأسرة", "Family"),
  NUMBERS("numbers", "الأرقام", "Numbers"),
  FOOD("food", "الطعام والشراب", "Food & Drink"),
  NATURE("nature", "الطبيعة", "Nature"),
  SCHOOL("school", "العلم والمدرسة", "School"),
  TRAVEL("travel", "السفر والمكان", "Travel"),
  COLORS("colors", "الألوان", "Colors"),
}

data class ArabicWord(
  val id: String,
  val arabic: String,
  val transliteration: String,
  val meaningAr: String,
  val meaningEn: String,
  val exampleSentence: String,
  val exampleMeaningAr: String,
  val category: VocabCategory,
)

enum class QuizMode(
  val key: String,
  val titleAr: String,
  val subtitleAr: String,
) {
  LETTERS("letters", "اختبار الحروف", "تعرّف على اسم الحرف وصوته وأشكاله"),
  VOCABULARY("vocabulary", "اختبار المفردات", "طابق الكلمة العربية بمعناها الصحيح"),
  LISTENING("listening", "تحدي الاستماع", "استمع للنطق الصوتي واختر الكلمة المناسبة"),
}

data class QuizQuestion(
  val id: String,
  val promptAr: String,
  val promptHighlight: String,
  val promptSubtext: String,
  val audioText: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanationAr: String,
)

object ArabicCurriculum {

  val letters: List<ArabicLetter> = listOf(
    ArabicLetter("alif", 1, "أَلِف", "Alif", "أ", "أ", "ـأ", "ـا", "aa / 'a", "ينطق كهمزة أو مد طويل مفتوح من أقصى الحلق", "أَسَد", "asad", "أسد / Lion", "أَ", "إِ", "أُ", "قمرية"),
    ArabicLetter("baa", 2, "بَاء", "Baa", "ب", "بـ", "ـبـ", "ـب", "b", "ينطق بانطباق الشفتين بلطف كحرف B", "بَيْت", "bayt", "بيت / House", "بَ", "بِ", "بُ", "قمرية"),
    ArabicLetter("taa", 3, "تَاء", "Taa", "ت", "تـ", "ـتـ", "ـت", "t", "ينطق من طرف اللسان مع أصول الثنايا العليا", "تُفَّاح", "tuffaah", "تفاح / Apple", "تَ", "تِ", "تُ", "شمسية"),
    ArabicLetter("thaa", 4, "ثَاء", "Thaa", "ث", "ثـ", "ـثـ", "ـث", "th", "حرف لثوي يخرج بطرف اللسان مثل th في think", "ثَعْلَب", "tha'lab", "ثعلب / Fox", "ثَ", "ثِ", "ثُ", "شمسية"),
    ArabicLetter("jeem", 5, "جِيم", "Jeem", "ج", "جـ", "ـجـ", "ـج", "j", "ينطق من وسط اللسان مع الحنك الأعلى", "جَمَل", "jamal", "جمل / Camel", "جَ", "جِ", "جُ", "قمرية"),
    ArabicLetter("haa", 6, "حَاء", "Haa", "ح", "حـ", "ـحـ", "ـح", "ḥ", "صوت حلقي نقي ومهموس من وسط الحلق", "حِصَان", "hisaan", "حصان / Horse", "حَ", "حِ", "حُ", "قمرية"),
    ArabicLetter("khaa", 7, "خَاء", "Khaa", "خ", "خـ", "ـخـ", "ـخ", "kh", "ينطق من أدنى الحلق مع تفخيم واضح", "خُبْز", "khubz", "خبز / Bread", "خَ", "خِ", "خُ", "قمرية"),
    ArabicLetter("daal", 8, "دَال", "Daal", "د", "د", "ـد", "ـد", "d", "حرف لا يتصل بما بعده، ينطق من طرف اللسان", "دَرْس", "dars", "درس / Lesson", "دَ", "دِ", "دُ", "شمسية"),
    ArabicLetter("dhaal", 9, "ذَال", "Dhaal", "ذ", "ذ", "ـذ", "ـذ", "dh", "حرف لثوي لا يتصل بما بعده مثل th في this", "ذَهَب", "dhahab", "ذهب / Gold", "ذَ", "ذِ", "ذُ", "شمسية"),
    ArabicLetter("raa", 10, "رَاء", "Raa", "ر", "ر", "ـر", "ـر", "r", "حرف لا يتصل بما بعده، ينطق بتكرير لطيف", "رُمَّان", "rummaan", "رمان / Pomegranate", "رَ", "رِ", "رُ", "شمسية"),
    ArabicLetter("zaay", 11, "زَاي", "Zaay", "ز", "ز", "ـز", "ـز", "z", "حرف صفير لا يتصل بما بعده مثل حرف Z", "زَهْرَة", "zahra", "زهرة / Flower", "زَ", "زِ", "زُ", "شمسية"),
    ArabicLetter("seen", 12, "سِين", "Seen", "س", "سـ", "ـسـ", "ـس", "s", "حرف صفير مرقق مثل حرف S", "سَمَاء", "samaa'", "سماء / Sky", "سَ", "سِ", "سُ", "شمسية"),
    ArabicLetter("sheen", 13, "شِين", "Sheen", "ش", "شـ", "ـشـ", "ـش", "sh", "ينطق من وسط اللسان بتفشٍّ مثل sh", "شَمْس", "shams", "شمس / Sun", "شَ", "شِ", "شُ", "شمسية"),
    ArabicLetter("saad", 14, "صَاد", "Saad", "ص", "صـ", "ـصـ", "ـص", "ṣ", "صوت مفخم من السين مع ارتفاع أقصى اللسان", "صَبَاح", "sabaah", "صباح / Morning", "صَ", "صِ", "صُ", "شمسية"),
    ArabicLetter("daad", 15, "ضَاد", "Daad", "ض", "ضـ", "ـضـ", "ـض", "ḍ", "حرف الضاد الفريد من حافة اللسان مع الأضراس", "ضَوْء", "daw'", "ضوء / Light", "ضَ", "ضِ", "ضُ", "شمسية"),
    ArabicLetter("taa_emph", 16, "طَاء", "Taa'", "ط", "طـ", "ـطـ", "ـط", "ṭ", "تاء مفخمة قوية من طرف اللسان", "طَائِر", "taa'ir", "طائر / Bird", "طَ", "طِ", "طُ", "شمسية"),
    ArabicLetter("dhaa_emph", 17, "ظَاء", "Dhaa'", "ظ", "ظـ", "ـظـ", "ـظ", "ẓ", "ذال لثوية مفخمة تخرج بطرف اللسان", "ظِلّ", "dhill", "ظل / Shadow", "ظَ", "ظِ", "ظُ", "شمسية"),
    ArabicLetter("ayn", 18, "عَيْن", "Ayn", "ع", "عـ", "ـعـ", "ـع", "ʿ", "صوت حلقي مميز يخرج من وسط الحلق", "عِلْم", "ilm", "علم / Knowledge", "عَ", "عِ", "عُ", "قمرية"),
    ArabicLetter("ghayn", 19, "غَيْن", "Ghayn", "غ", "غـ", "ـغـ", "ـغ", "gh", "ينطق من أدنى الحلق برقة كالغين الفرنسية", "غَيْمَة", "ghayma", "غيمة / Cloud", "غَ", "غِ", "غُ", "قمرية"),
    ArabicLetter("faa", 20, "فَاء", "Faa", "ف", "فـ", "ـفـ", "ـف", "f", "ينطق من باطن الشفة السفلى مع أطراف الثنايا", "فَجْر", "fajr", "فجر / Dawn", "فَ", "فِ", "فُ", "قمرية"),
    ArabicLetter("qaaf", 21, "قَاف", "Qaaf", "ق", "قـ", "ـقـ", "ـق", "q", "ينطق من أقصى اللسان مع الحنك اللحمي بتفخيم", "قَمَر", "qamar", "قمر / Moon", "قَ", "قِ", "قُ", "قمرية"),
    ArabicLetter("kaaf", 22, "كَاف", "Kaaf", "ك", "كـ", "ـكـ", "ـك", "k", "ينطق من أقصى اللسان مرققاً مثل K", "كِتَاب", "kitaab", "كتاب / Book", "كَ", "كِ", "كُ", "قمرية"),
    ArabicLetter("laam", 23, "لَام", "Laam", "ل", "لـ", "ـلـ", "ـل", "l", "ينطق من حافة اللسان الأمامية مثل L", "لُغَة", "lugha", "لغة / Language", "لَ", "لِ", "لُ", "شمسية"),
    ArabicLetter("meem", 24, "مِيم", "Meem", "م", "مـ", "ـمـ", "ـم", "m", "ينطق بانطباق الشفتين مع غنّة لطيفة", "مَاء", "maa'", "ماء / Water", "مَ", "مِ", "مُ", "قمرية"),
    ArabicLetter("noon", 25, "نُون", "Noon", "ن", "نـ", "ـنـ", "ـن", "n", "ينطق من طرف اللسان مع غنّة أنفية خفيفة", "نَجْم", "najm", "نجم / Star", "نَ", "نِ", "نُ", "شمسية"),
    ArabicLetter("haa_soft", 26, "هَاء", "Haa'", "ه", "هـ", "ـهـ", "ـه", "h", "صوت هادئ يخرج من أقصى الحلق مثل H", "هَوَاء", "hawaa'", "هواء / Air", "هَ", "هِ", "هُ", "قمرية"),
    ArabicLetter("waaw", 27, "وَاو", "Waaw", "و", "و", "ـو", "ـو", "w / oo", "حرف لا يتصل بما بعده، ينطق بضم الشفتين", "وَرْدَة", "warda", "وردة / Rose", "وَ", "وِ", "وُ", "قمرية"),
    ArabicLetter("yaa", 28, "يَاء", "Yaa", "ي", "يـ", "ـيـ", "ـي", "y / ee", "ينطق من وسط اللسان كالياء أو المد الطويل", "يَد", "yad", "يد / Hand", "يَ", "يِ", "يُ", "قمرية"),
  )

  val words: List<ArabicWord> = listOf(
    // Greetings
    ArabicWord("w_salam", "السَّلَامُ عَلَيْكُمْ", "As-salaamu alaykum", "تحية الإسلام والسلام", "Peace be upon you", "السَّلَامُ عَلَيْكُمْ يَا صَدِيقِي", "السلام عليك يا صديقي", VocabCategory.GREETINGS),
    ArabicWord("w_marhaban", "مَرْحَبًا", "Marhaban", "أهلاً بك / ترحيب", "Hello / Welcome", "مَرْحَبًا بِكَ فِي دَرْسِ الْيَوْمِ", "أهلاً بك في درس اليوم", VocabCategory.GREETINGS),
    ArabicWord("w_sabah", "صَبَاحُ الْخَيْرِ", "Sabaah al-khayr", "تحية الصباح المشرقة", "Good morning", "صَبَاحُ الْخَيْرِ وَالنُّورِ", "صباح الخير والنور", VocabCategory.GREETINGS),
    ArabicWord("w_shukran", "شُكْرًا جَزِيلًا", "Shukran jazeelan", "تعبير عن الامتنان العميق", "Thank you very much", "شُكْرًا جَزِيلًا عَلَى مُسَاعَدَتِكَ", "شكراً جزيلاً على مساعدتك", VocabCategory.GREETINGS),
    ArabicWord("w_afwan", "عَفْوًا", "Afwan", "رد مهذب على الشكر", "You're welcome", "عَفْوًا، أَنَا سَعِيدٌ بِمُسَاعَدَتِكَ", "عفواً، أنا سعيد بمساعدتك", VocabCategory.GREETINGS),
    // Family
    ArabicWord("w_usra", "أُسْرَة", "Usra", "العائلة التي تجمعنا", "Family", "أُسْرَتِي تُحِبُّ الْقِرَاءَةَ مَعًا", "عائلتي تحب القراءة معاً", VocabCategory.FAMILY),
    ArabicWord("w_umm", "أُمّ", "Umm", "الوالدة الحنونة", "Mother", "أُمِّي تَصْنَعُ أَلَذَّ الطَّعَامِ", "أمي تصنع ألذ الطعام", VocabCategory.FAMILY),
    ArabicWord("w_ab", "أَب", "Ab", "الوالد الكريم", "Father", "أَبِي يُعَلِّمُنِي الْكَلِمَاتِ الْجَدِيدَةَ", "أبي يعلمني الكلمات الجديدة", VocabCategory.FAMILY),
    ArabicWord("w_akh", "أَخ", "Akh", "الأخ والصديق القريب", "Brother", "أَخِي يَقْرَأُ كِتَابًا مُفِيدًا", "أخي يقرأ كتاباً مفيداً", VocabCategory.FAMILY),
    ArabicWord("w_ukht", "أُخْت", "Ukht", "الأخت الغالية", "Sister", "أُخْتِي تَرْسُمُ لَوْحَةً جَمِيلَةً", "أختي ترسم لوحة جميلة", VocabCategory.FAMILY),
    // Numbers
    ArabicWord("w_wahid", "وَاحِد", "Waahid", "الرقم ١", "One (1)", "لَدَيَّ كِتَابٌ وَاحِدٌ", "لدي كتاب واحد", VocabCategory.NUMBERS),
    ArabicWord("w_ithnan", "اِثْنَانِ", "Ithnaan", "الرقم ٢", "Two (2)", "عِنْدِي قَلَمَانِ اِثْنَانِ", "عندي قلمان اثنان", VocabCategory.NUMBERS),
    ArabicWord("w_thalatha", "ثَلَاثَة", "Thalaatha", "الرقم ٣", "Three (3)", "أَتَعَلَّمُ ثَلَاثَ كَلِمَاتٍ كُلَّ صَبَاحٍ", "أتعلّم ثلاث كلمات كل صباح", VocabCategory.NUMBERS),
    ArabicWord("w_khamsa", "خَمْسَة", "Khamsa", "الرقم ٥", "Five (5)", "خَمْسُ دَقَائِقَ تَصْنَعُ فَرْقًا", "خمس دقائق تصنع فرقاً", VocabCategory.NUMBERS),
    ArabicWord("w_ashara", "عَشَرَة", "Ashara", "الرقم ١٠", "Ten (10)", "حَفِظْتُ عَشَرَ كَلِمَاتٍ جَدِيدَةٍ", "حفظت عشر كلمات جديدة", VocabCategory.NUMBERS),
    // Food
    ArabicWord("w_maa", "مَاء", "Maa'", "سر الحياة والارتواء", "Water", "أَشْرَبُ كُوبًا مِنَ الْمَاءِ النَّقِيِّ", "أشرب كوباً من الماء النقي", VocabCategory.FOOD),
    ArabicWord("w_khubz", "خُبْز", "Khubz", "الخبز الطازج على المائدة", "Bread", "الْخُبْزُ الطَّازَجُ رَائِحَتُهُ زَكِيَّةٌ", "الخبز الطازج رائحته زكية", VocabCategory.FOOD),
    ArabicWord("w_tuffah", "تُفَّاح", "Tuffaah", "فاكهة حلوة ومفيدة", "Apple", "أَتَنَاوَلُ تُفَّاحَةً حَمْرَاءَ", "أتناول تفاحة حمراء", VocabCategory.FOOD),
    ArabicWord("w_qahwa", "قَهْوَة", "Qahwa", "القهوة العربية الأصيلة", "Coffee", "الْقَهْوَةُ الْعَرَبِيَّةُ رَمْزُ الضِّيَافَةِ", "القهوة العربية رمز الضيافة", VocabCategory.FOOD),
    ArabicWord("w_asal", "عَسَل", "Asal", "العسل الصافي المغذي", "Honey", "الْعَسَلُ الطَّبِيعِيُّ غِذَاءٌ وَشِفَاءٌ", "العسل الطبيعي غذاء وشفاء", VocabCategory.FOOD),
    // Nature
    ArabicWord("w_shams", "شَمْس", "Shams", "نجم النهار المضيء", "Sun", "الشَّمْسُ تُشْرِقُ فِي الصَّبَاحِ", "الشمس تشرق في الصباح", VocabCategory.NATURE),
    ArabicWord("w_qamar", "قَمَر", "Qamar", "منير السماء ليلاً", "Moon", "الْقَمَرُ مُكْتَمِلٌ هَذِهِ اللَّيْلَةَ", "القمر مكتمل هذه الليلة", VocabCategory.NATURE),
    ArabicWord("w_bahr", "بَحْر", "Bahr", "المسطح المائي الواسع", "Sea", "لَوْنُ الْبَحْرِ أَزْرَقُ صَافٍ", "لون البحر أزرق صافٍ", VocabCategory.NATURE),
    ArabicWord("w_shajara", "شَجَرَة", "Shajara", "شجرة مثمرة ظليلة", "Tree", "تَحْتَ الشَّجَرَةِ ظِلٌّ بَارِدٌ", "تحت الشجرة ظل بارد", VocabCategory.NATURE),
    ArabicWord("w_zahra", "زَهْرَة", "Zahra", "وردة عطرة جميلة", "Flower", "تَفَتَّحَتْ زَهْرَةٌ فِي الْحَدِيقَةِ", "تفتحت زهرة في الحديقة", VocabCategory.NATURE),
    // School
    ArabicWord("w_kitab", "كِتَاب", "Kitaab", "مصدر المعرفة والحكايات", "Book", "هَذَا الْكِتَابُ مَلِيءٌ بِالْحِكَمِ", "هذا الكتاب مليء بالحكم", VocabCategory.SCHOOL),
    ArabicWord("w_qalam", "قَلَم", "Qalam", "أداة الكتابة والإبداع", "Pen", "أَكْتُبُ بِالْقَلَمِ الْأَسْوَدِ", "أكتب بالقلم الأسود", VocabCategory.SCHOOL),
    ArabicWord("w_madrasa", "مَدْرَسَة", "Madrasa", "بيت العلم والتربية", "School", "أَذْهَبُ إِلَى الْمَدْرَسَةِ مُبَكِّرًا", "أذهب إلى المدرسة مبكراً", VocabCategory.SCHOOL),
    ArabicWord("w_ilm", "عِلْم", "Ilm", "المعرفة والفهم النافع", "Knowledge", "الْعِلْمُ نُورٌ يُضِيءُ الطَّرِيقَ", "العلم نور يضيء الطريق", VocabCategory.SCHOOL),
    ArabicWord("w_lugha", "لُغَة", "Lugha", "وسيلة التواصل والبيان", "Language", "اللُّغَةُ الْعَرَبِيَّةُ غَنِيَّةٌ بِالْمَعَانِي", "اللغة العربية غنية بالمعاني", VocabCategory.SCHOOL),
    // Travel
    ArabicWord("w_safar", "سَفَر", "Safar", "الانتقال والرحلة لاكتشاف العالم", "Travel / Journey", "السَّفَرُ يَزِيدُ الْإِنْسَانَ خِبْرَةً", "السفر يزيد الإنسان خبرة", VocabCategory.TRAVEL),
    ArabicWord("w_matar", "مَطَار", "Mataar", "محطة الطائرات والمسافرين", "Airport", "وَصَلْنَا إِلَى الْمَطَارِ قَبْلَ الْمَوْعِدِ", "وصلنا إلى المطار قبل الموعد", VocabCategory.TRAVEL),
    ArabicWord("w_khareeta", "خَرِيطَة", "Khareeta", "رسم يوضح الطرق والأماكن", "Map", "أَبْحَثُ عَنِ الْمَدِينَةِ فِي الْخَرِيطَةِ", "أبحث عن المدينة في الخريطة", VocabCategory.TRAVEL),
    ArabicWord("w_tariq", "طَرِيق", "Tareeq", "المسار الممهد للوصول", "Road / Path", "هَذَا الطَّرِيقُ يُؤَدِّي إِلَى السُّوقِ", "هذا الطريق يؤدي إلى السوق", VocabCategory.TRAVEL),
    ArabicWord("w_madina", "مَدِينَة", "Madeena", "حاضرة كبيرة عامرة", "City", "هَذِهِ الْمَدِينَةُ جَمِيلَةٌ وَهَادِئَةٌ", "هذه المدينة جميلة وهادئة", VocabCategory.TRAVEL),
    // Colors
    ArabicWord("w_akhdar", "أَخْضَر", "Akhdar", "لون الطبيعة والأوراق", "Green", "لَوْنُ الْأَوْرَاقِ أَخْضَرُ نَضِرٌ", "لون الأوراق أخضر نضر", VocabCategory.COLORS),
    ArabicWord("w_azraq", "أَزْرَق", "Azraq", "لون السماء الصافية", "Blue", "السَّمَاءُ زَرْقَاءُ صَافِيَةٌ", "السماء زرقاء صافية", VocabCategory.COLORS),
    ArabicWord("w_ahmar", "أَحْمَر", "Ahmar", "لون الورد الجوري", "Red", "أُحِبُّ الْوَرْدَ الْأَحْمَرَ", "أحب الورد الأحمر", VocabCategory.COLORS),
    ArabicWord("w_asfar", "أَصْفَر", "Asfar", "لون الشمس والذهب", "Yellow", "لَوْنُ الرِّمَالِ أَصْفَرُ ذَهَبِيٌّ", "لون الرمال أصفر ذهبي", VocabCategory.COLORS),
    ArabicWord("w_abyad", "أَبْيَض", "Abyad", "لون النقاء والغيوم", "White", "الثَّلْجُ أَبْيَضُ نَاصِعٌ", "الثلج أبيض ناصع", VocabCategory.COLORS),
  )

  fun generateQuizQuestions(mode: QuizMode, count: Int = 5): List<QuizQuestion> {
    return when (mode) {
      QuizMode.LETTERS -> {
        val selected = letters.shuffled().take(count)
        selected.mapIndexed { idx, target ->
          val distractors = letters.filter { it.id != target.id }.shuffled().take(3)
          val all = (listOf(target) + distractors).shuffled()
          val correctIndex = all.indexOfFirst { it.id == target.id }
          val askForm = idx % 2 == 1
          if (askForm) {
            QuizQuestion(
              id = "ql_${target.id}_$idx",
              promptAr = "ما اسم هذا الحرف العربي؟",
              promptHighlight = target.isolated,
              promptSubtext = "الشكل في أول الكلمة: ${target.initial}",
              audioText = target.nameAr,
              options = all.map { "${it.nameAr} (${it.nameEn})" },
              correctIndex = correctIndex,
              explanationAr = "الحرف ${target.isolated} يُسمى ${target.nameAr}، ومثاله: ${target.exampleWord} (${target.exampleMeaning}).",
            )
          } else {
            QuizQuestion(
              id = "ql_${target.id}_$idx",
              promptAr = "أي حرف يمثل صوت (${target.phonetic}) في كلمة «${target.exampleWord}»؟",
              promptHighlight = target.nameAr,
              promptSubtext = target.pronunciationTipAr,
              audioText = target.exampleWord,
              options = all.map { it.isolated },
              correctIndex = correctIndex,
              explanationAr = "حرف ${target.nameAr} (${target.isolated}) هو الصواب، وهو من الحروف الـ${target.sunOrMoon}.",
            )
          }
        }
      }

      QuizMode.VOCABULARY -> {
        val selected = words.shuffled().take(count)
        selected.mapIndexed { idx, target ->
          val distractors = words.filter { it.id != target.id }.shuffled().take(3)
          val all = (listOf(target) + distractors).shuffled()
          val correctIndex = all.indexOfFirst { it.id == target.id }
          QuizQuestion(
            id = "qv_${target.id}_$idx",
            promptAr = "ما معنى هذه الكلمة العربية؟",
            promptHighlight = target.arabic,
            promptSubtext = "النطق التقريبي: ${target.transliteration}",
            audioText = target.arabic,
            options = all.map { "${it.meaningEn} — ${it.meaningAr}" },
            correctIndex = correctIndex,
            explanationAr = "«${target.arabic}» تعني ${target.meaningEn} (${target.meaningAr}). مثال: ${target.exampleSentence}",
          )
        }
      }

      QuizMode.LISTENING -> {
        val selected = words.shuffled().take(count)
        selected.mapIndexed { idx, target ->
          val distractors = words.filter { it.id != target.id }.shuffled().take(3)
          val all = (listOf(target) + distractors).shuffled()
          val correctIndex = all.indexOfFirst { it.id == target.id }
          QuizQuestion(
            id = "qs_${target.id}_$idx",
            promptAr = "استمع إلى النطق ثم اختر الكلمة الصحيحة",
            promptHighlight = target.transliteration,
            promptSubtext = "المعنى: ${target.meaningEn}",
            audioText = target.arabic,
            options = all.map { it.arabic },
            correctIndex = correctIndex,
            explanationAr = "النطق «${target.transliteration}» يطابق كلمة «${target.arabic}» (${target.meaningAr}).",
          )
        }
      }
    }
  }
}
