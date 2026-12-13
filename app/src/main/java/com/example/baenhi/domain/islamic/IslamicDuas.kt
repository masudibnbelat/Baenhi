package com.example.baenhi.domain.islamic

data class IslamicDua(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val category: String, // "essential", "quranic", "daily", "forgiveness"
    val arabic: String,
    val banglaPronunciation: String,
    val banglaMeaning: String,
    val englishMeaning: String,
    val reference: String
)

object IslamicDuasRepository {

    val duas: List<IslamicDua> = listOf(
        IslamicDua(
            id = "ayatul_kursi",
            titleBn = "আয়াতুল কুরসী (সর্বশ্রেষ্ঠ আয়াত)",
            titleEn = "Ayat al-Kursi (The Throne Verse)",
            category = "essential",
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            banglaPronunciation = "আল্লাহু লা ইলাহা ইল্লা হুয়াল হাইয়্যুল ক্বইয়্যূম। লা তা'খুযুহু সিনাতুঁও ওয়ালা নাওম। লাহু মা ফিস-সামাওয়াতি ওয়ামা ফিল আরদ্ব। মান যাল্লাযী ইয়াস্ফা'উ 'ইনদাহু ইল্লা বিইযনিহ। ইয়া'লামু মা বাইনা আইদীহিম ওয়ামা খলফাহুম, ওয়ালা ইউহীতূনা বিশাইয়িম মিন 'ইলমিহী ইল্লা বিমা শা-আ। ওয়াসি'আ কুরসিইয়্যুহুস্ সামাওয়াতি ওয়াল আরদ্ব, ওয়ালা ইয়াউদুহু হিফযুহুমা ওয়া হুয়াল 'আলিইয়্যুল 'আজীম।",
            banglaMeaning = "আল্লাহ, তিনি ছাড়া কোনো সত্য উপাস্য নেই; তিনি চিরঞ্জীব, সবকিছুর ধারক। তন্দ্রা ও নিদ্রা তাঁকে স্পর্শ করে না। আকাশমণ্ডল ও পৃথিবীতে যা কিছু আছে সবই তাঁর। কে আছে এমন যে তাঁর অনুমতি ব্যতীত তাঁর কাছে সুপারিশ করবে? তাদের সম্মুখে ও পেছনে যা কিছু আছে তা তিনি জানেন। আর তাঁর জ্ঞানের কোনো অংশই তারা পরিবেষ্টন করতে পারে না, কেবল যতটুকু তিনি ইচ্ছা করেন। তাঁর কুরসী সমস্ত আকাশমণ্ডল ও পৃথিবীকে পরিবেষ্টন করে রেখেছে। আর সে দুটির রক্ষণাবেক্ষণ তাঁকে বিন্দুমাত্র ক্লান্ত করে না। তিনি পরম উচ্চ, সর্বশ্রেষ্ঠ।",
            englishMeaning = "Allah! There is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is before them and what will be after them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
            reference = "সূরা আল-বাক্বারা: ২৫৫ (সহীহ মুসলিম: ৮১০)"
        ),
        IslamicDua(
            id = "sayyidul_istighfar",
            titleBn = "সাইয়্যিদুল ইস্তিগফার (ক্ষমা প্রার্থনার শ্রেষ্ঠ দোয়া)",
            titleEn = "Sayyid al-Istighfar (Chief of Prayers for Forgiveness)",
            category = "forgiveness",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ ، خَلَقْتَنِي وَأَنَا عَبْدُكَ ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ ، وَأَبُوءُ لَكَ بِذَنْبِي فَاغْفِرْ لِي ، فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            banglaPronunciation = "আল্লাহুম্মা আনতা রাব্বী, লা ইলাহা ইল্লা আনতা, খালাক্বতানী ওয়া আনা 'আবদুকা, ওয়া আনা 'আলা 'আহদিকা ওয়া ওয়া'দিকা মাসতাত্বা'তু, আ'ঊযু বিকা মিন শাররি মা ছানা'তু, আবূউ লাকা বিনি'মাতিকা 'আলাইয়্যা, ওয়া আবূউ লাকা বিযাম্বী, ফাগফির লী, ফাইন্নাহু লা ইয়াগফিরুয যুনূবা ইল্লা আনতা।",
            banglaMeaning = "হে আল্লাহ! আপনিই আমার প্রতিপালক। আপনি ব্যতীত কোনো সত্য উপাস্য নেই। আপনি আমাকে সৃষ্টি করেছেন এবং আমি আপনার বান্দা। আমি আমার সাধ্যানুযায়ী আপনার সাথে কৃত অঙ্গীকার ও প্রতিশ্রুতির উপর প্রতিষ্ঠিত আছি। আমি আমার কৃতকর্মের অনিষ্ট থেকে আপনার আশ্রয় প্রার্থনা করছি। আমার উপর আপনার যে নেয়ামত রয়েছে তা স্বীকার করছি এবং আমার অপরাধও স্বীকার করছি। অতএব আপনি আমাকে ক্ষমা করুন; নিশ্চয়ই আপনি ছাড়া আর কেউ গুনাহ ক্ষমা করতে পারে না।",
            englishMeaning = "O Allah, You are my Lord, there is no god but You. You created me and I am Your servant, and I remain upon Your covenant and Your promise as much as I can. I seek refuge in You from the evil of what I have done. I acknowledge before You Your blessing upon me, and I acknowledge before You my sin, so forgive me, for none forgives sins except You.",
            reference = "সহীহ বুখারী: ৬৩০৬"
        ),
        IslamicDua(
            id = "dua_yunus",
            titleBn = "দোয়া ইউনুস (বিপদ-আপদ ও দুশ্চিন্তা মুক্তির দোয়া)",
            titleEn = "Dua Yunus (Prayer for Relief from Distress)",
            category = "essential",
            arabic = "لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            banglaPronunciation = "লা ইলাহা ইল্লা আনতা সুবহানাকা ইন্নি কুনতু মিনায যলিমীন।",
            banglaMeaning = "আপনি ছাড়া কোনো সত্য উপাস্য নেই, আপনি পরম পবিত্র, নিশ্চয়ই আমি অন্যায়কারীদের অন্তর্ভুক্ত ছিলাম।",
            englishMeaning = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
            reference = "সূরা আল-আম্বিয়া: ৮৭ (তিরমিযী: ৩৫০৫)"
        ),
        IslamicDua(
            id = "dua_parents",
            titleBn = "পিতা-মাতার জন্য দোয়া",
            titleEn = "Dua for Parents",
            category = "quranic",
            arabic = "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            banglaPronunciation = "রাব্বির হামহুমা কামা রাব্বায়ানী সাগীরা।",
            banglaMeaning = "হে আমার প্রতিপালক! তাদের উভয়ের প্রতি রহম করুন, যেমন তারা আমাকে শৈশবে স্নেহভরে লালন-পালন করেছিলেন।",
            englishMeaning = "My Lord, have mercy upon them as they brought me up when I was small.",
            reference = "সূরা বনী ইসরাঈল: ২৪"
        ),
        IslamicDua(
            id = "dua_rabbana_atinah",
            titleBn = "ইহকাল ও পরকালের কল্যাণের শ্রেষ্ঠ দোয়া",
            titleEn = "Dua for Good in This World and the Hereafter",
            category = "quranic",
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            banglaPronunciation = "রাব্বানা আতিনা ফিদ-দুনয়া হাসানাতাঁও ওয়া ফিল আখিরাতি হাসানাতাঁও ওয়াক্বিনা 'আযাবান নার।",
            banglaMeaning = "হে আমাদের রব! আমাদেরকে দুনিয়াতেও কল্যাণ দান করুন এবং আখিরাতেও কল্যাণ দান করুন, আর আমাদেরকে জাহান্নামের আযাব থেকে রক্ষা করুন।",
            englishMeaning = "Our Lord, give us in this world that which is good and in the Hereafter that which is good and protect us from the punishment of the Fire.",
            reference = "সূরা আল-বাক্বারা: ২০১ (সহীহ বুখারী: ৪৫২২)"
        ),
        IslamicDua(
            id = "dua_heart_steadfast",
            titleBn = "ঈমানের উপর অটল থাকার দোয়া",
            titleEn = "Dua for Steadfastness of Heart",
            category = "essential",
            arabic = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
            banglaPronunciation = "ইয়া মুক্বাল্লিবাল কুলূব, ছাব্বিত ক্বলবী 'আলা দীনিক।",
            banglaMeaning = "হে অন্তরসমূহের পরিবর্তনকারী! আমার অন্তরকে আপনার দ্বীনের উপর অবিচল রাখুন।",
            englishMeaning = "O Turner of the hearts, make my heart firm upon Your religion.",
            reference = "জামে আত-তিরমিযী: ২১৪০"
        ),
        IslamicDua(
            id = "dua_debt_anxiety",
            titleBn = "ঋণ ও দুশ্চিন্তা মুক্তির বিশেষ দোয়া",
            titleEn = "Dua for Protection from Anxiety and Debt",
            category = "essential",
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ ، وَالْعَجْزِ وَالْكَسَلِ ، وَالْبُخْلِ وَالْجُبْنِ ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ",
            banglaPronunciation = "আল্লাহুম্মা ইন্নী আ'ঊযু বিকা মিনাল হাম্মি ওয়াল হাযানি, ওয়াল 'আজযি ওয়াল কাসালি, ওয়াল বুখলি ওয়াল জুবনি, ওয়া দ্বালা'ইদ দাইনি ওয়া গালাবাতির রিজাল।",
            banglaMeaning = "হে আল্লাহ! আমি আপনার কাছে আশ্রয় প্রার্থনা করছি দুশ্চিন্তা ও শোক হতে, অপারগতা ও অলসতা হতে, কৃপণতা ও কাপুরুষতা হতে এবং ঋণের বোঝা ও মানুষের আধিপত্য হতে।",
            englishMeaning = "O Allah, I take refuge in You from anxiety and sorrow, weakness and laziness, miserliness and cowardice, the burden of debts and from being overpowered by men.",
            reference = "সহীহ বুখারী: ২৮৯৩"
        ),
        IslamicDua(
            id = "dua_knowledge",
            titleBn = "জ্ঞান ও মেধা বৃদ্ধির দোয়া",
            titleEn = "Dua for Increase in Knowledge",
            category = "quranic",
            arabic = "رَّبِّ زِدْنِي عِلْمًا",
            banglaPronunciation = "রাব্বি যিদনী 'ইলমা।",
            banglaMeaning = "হে আমার প্রতিপালক! আমার জ্ঞান বৃদ্ধি করে দিন।",
            englishMeaning = "My Lord, increase me in knowledge.",
            reference = "সূরা ত্বা-হা: ১১৪"
        ),
        IslamicDua(
            id = "dua_protection_evil",
            titleBn = "সকল অনিষ্ট ও ক্ষতি থেকে রক্ষার দোয়া",
            titleEn = "Dua for Protection Against All Harm",
            category = "daily",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            banglaPronunciation = "বিসমিল্লাহিল্লাযী লা ইয়াদুররু মা'আসমিহী শাইয়্যুন ফিল আরদ্বি ওয়ালা ফিস-সামা-ই, ওয়া হুয়াস-সামী'উল 'আলীম।",
            banglaMeaning = "আল্লাহর নামে শুরু করছি, যাঁর নামের বরকতে আসমান ও জমিনের কোনো কিছুই কোনো ক্ষতি করতে পারে না; আর তিনি সর্বশ্রোতা, সর্বজ্ঞ।",
            englishMeaning = "In the name of Allah, with whose name nothing on earth or in the heavens can cause harm, and He is the All-Hearing, the All-Knowing.",
            reference = "আবু দাউদ: ৫০৮৮ (প্রতিদিন সকালে ও সন্ধ্যায় ৩ বার)"
        ),
        // হযরত সুলাইমান (আ.)-এর ক্ষমা ও রাজত্ব লাভের দোয়া
        IslamicDua(
            id = "dua_sulaiman_kingdom",
            titleBn = "ক্ষমা ও রাজত্ব লাভের দোয়া (হযরত সুলাইমান আ.)",
            titleEn = "Dua of Sulaiman (A.S.) - Forgiveness & Kingdom",
            category = "quranic",
            arabic = "رَبِّ اغۡفِرۡ لِیۡ وَ هَبۡ لِیۡ مُلۡكًا لَّا یَنۡۢبَغِیۡ لِاَحَدٍ مِّنۡۢ بَعۡدِیۡ ۚ اِنَّكَ اَنۡتَ الۡوَهَّابُ",
            banglaPronunciation = "রাব্বিগ ফিরলি ওয়াহাব লি মুলকাল্লা ইয়ামবাগী লি আহাদিম মিম বা'দী। ইন্নাকা আনতাল ওয়াহ্‌হাব।",
            banglaMeaning = "হে আমার প্রতিপালক! আমাকে ক্ষমা করুন এবং আমাকে এমন এক রাজত্ব দান করুন যা আমার পর আর কারো জন্য শোভনীয় বা প্রযোজ্য হবে না। নিশ্চয়ই আপনি পরম দাতা।",
            englishMeaning = "My Lord, forgive me and grant me a kingdom such as will not belong to anyone after me. Indeed, You are the Bestower.",
            reference = "সূরা সোয়াদ: ৩৫ | সহীহ বুখারী: ৩৪২৩, মুসলিম: ৫৪১"
        ),
        // দোয়া কুনুত
        IslamicDua(
            id = "dua_qunut",
            titleBn = "দোয়ায়ে কুনুত (বিতর নামাজের দোয়া)",
            titleEn = "Dua al-Qunut (Witr Prayer Supplication)",
            category = "essential",
            arabic = "اللَّهُمَّ إِنَّا نَسْتَعِينُكَ وَنَسْتَغْفِرُكَ وَنُؤْمِنُ بِكَ وَنَتَوَكَّلُ عَلَيْكَ وَنُثْنِي عَلَيْكَ الْخَيْرَ وَنَشْكُرُكَ وَلَا نَكْفُرُكَ وَنَخْلَعُ وَنَتْرُكُ مَنْ يَفْجُرُكَ ، اللَّهُمَّ إِيَّاكَ نَعْبُدُ وَلَكَ نُصَلِّي وَنَسْجُدُ وَإِلَيْكَ نَسْعَى وَنَحْفِدُ نَرْجُو رَحْمَتَكَ وَنَخْشَى عَذَابَكَ إِنَّ عَذَابَكَ بِالْكُفَّارِ مُلْحَقٌ",
            banglaPronunciation = "আল্লাহুম্মা ইন্না নাসতা'ঈনুকা ওয়া নাসতাগফিরুকা ওয়া নু'মিনু বিকা ওয়া নাতাওয়াক্কালু 'আলাইকা ওয়া নুছনী 'আলাইকাল খাইর, ওয়া নাশকুরুকা ওয়ালা নাকফুরুকা, ওয়া নাখলা'উ ওয়া নাতরুকু মাইঁ ইয়াফজুরুক। আল্লাহুম্মা ইয়্যাকা না'বুদু ওয়ালাকা নুসল্লী ওয়া নাসজুদু ওয়া ইলাইকা নাস'আ ওয়া নাহফিদু, নারজু রাহমাতাকা ওয়া নাখশা 'আযাবাকা, ইন্না 'আযাবাকা বিল কুফফারি মুলহিক্ব।",
            banglaMeaning = "হে আল্লাহ! আমরা আপনার নিকট সাহায্য প্রার্থনা করছি, আপনার নিকট ক্ষমা চাচ্ছি, আপনার প্রতি ঈমান আনছি, আপনার উপর ভরসা করছি, আপনার উত্তম প্রশংসা করছি, আপনার কৃতজ্ঞতা প্রকাশ করছি এবং আপনার অকৃতজ্ঞ হচ্ছি না। আর যে ব্যক্তি আপনার অবাধ্য হয় আমরা তাকে পরিত্যাগ করি। হে আল্লাহ! আমরা কেবল আপনারই ইবাদত করি, আপনার জন্যই নামাজ পড়ি ও সিজদা করি, আপনার সান্নিধ্য লাভের জন্যই ছুটে চলি। আমরা আপনার রহমতের আশা করি এবং আপনার আযাবকে ভয় করি; নিশ্চয় আপনার আযাব কাফেরদের গ্রাস করবে।",
            englishMeaning = "O Allah, we seek Your help and Your forgiveness, we believe in You and put our trust in You, and we praise You with all goodness. We thank You and do not disbelieve in You, and we forsake anyone who disobeys You. O Allah, You alone we worship, to You we pray and prostrate, towards You we strive. We hope for Your mercy and fear Your punishment; surely Your punishment will overtake the disbelievers.",
            reference = "বায়হাকী ও সুনান গ্রন্থসমূহ"
        )
    )
}
