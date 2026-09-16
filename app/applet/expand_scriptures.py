import json
import os

BASE_DIR = "/app/applet/app/src/main/assets"

def expand_torah():
    path = os.path.join(BASE_DIR, "torah/torah_books.json")
    with open(path, "r", encoding="utf-8") as f:
        books = json.load(f)

    # Genesis extra
    books[0]["verses"].extend([
        {
            "verseNumber": 7,
            "reference": "আদিপুস্তক ১:৩১",
            "textPrimary": "וַיַּ֤רְא אֱלֹהִים֙ אֶת־כָּל־אֲשֶׁ֣ר עָשָׂ֔ה וְהִנֵּה־ט֖וֹב מְאֹ֑ד וַֽיְהִי־עֶ֥רֶב וַֽיְהִי־בֹ֖קֶר י֥וֹם הַשִּׁשִּֽׁי׃",
            "textBangla": "ঈশ্বর যা কিছু সৃষ্টি করেছিলেন তা দেখলেন, এবং দেখ, তা অত্যন্ত উত্তম ছিল। আর সন্ধ্যা হল ও সকাল হল, এই ষষ্ঠ দিন।",
            "textEnglish": "God saw all that he had made, and it was very good. And there was evening, and there was morning—the sixth day."
        },
        {
            "verseNumber": 8,
            "reference": "আদিপুস্তক ২:১-৩",
            "textPrimary": "וַיְכֻלּ֛וּ הַשָּׁמַ֥יִם וְהָאָ֖רֶץ וְכָל־צְבָאָֽם׃ וַיְבָ֤רֶךְ אֱלֹהִים֙ אֶת־י֣וֹם הַשְּׁבִיעִ֔י וַיְקַדֵּ֖שׁ אֹת֑וֹ",
            "textBangla": "এইরূপে আকাশমণ্ডল ও পৃথিবী এবং তাদের সমস্ত বাহিনী সমাপ্ত হল। ঈশ্বর সপ্তম দিনটিকে আশীর্বাদ করলেন ও পবিত্র করলেন।",
            "textEnglish": "Thus the heavens and the earth were completed in all their vast array. Then God blessed the seventh day and made it holy."
        },
        {
            "verseNumber": 9,
            "reference": "আদিপুস্তক ২:৭",
            "textPrimary": "וַיִּיצֶר֩ יְהוָ֨ה אֱלֹהִ֜ים אֶת־הָֽאָדָ֗ם עָפָר֙ מִן־הָ֣אֲדָמָ֔ה וַיִּפַּ֥ח בְּאַפָּ֖יו נִשְׁמַ֣ת חַיִּ֑ים",
            "textBangla": "সদাপ্রভু ঈশ্বর ভূমির ধূলি দিয়ে মানুষ নির্মাণ করলেন এবং তার নাসারন্ধ্রে জীবনদায়িনী শ্বাস ফুঁকে দিলেন; তাতে মানুষ জীবন্ত প্রাণী হল।",
            "textEnglish": "Then the Lord God formed a man from the dust of the ground and breathed into his nostrils the breath of life."
        },
        {
            "verseNumber": 10,
            "reference": "আদিপুস্তক ১৫:১",
            "textPrimary": "אַל־תִּירָ֣א אַבְרָ֗ם אָנֹכִי֙ מָגֵ֣ן לָ֔ךְ שְׂכָרְךָ֖ הַרְבֵּ֥ה מְאֹֽד׃",
            "textBangla": "ঈশ্বর বললেন: অব্রাম, ভয় পেয়ো না; আমি তোমার ঢাল, তোমার মহাপুরস্কার।",
            "textEnglish": "Do not be afraid, Abram. I am your shield, your very great reward."
        },
        {
            "verseNumber": 11,
            "reference": "আদিপুস্তক ২৮:১৫",
            "textPrimary": "וְהִנֵּ֨ה אָנֹכִ֜י עִמָּ֗ךְ וּשְׁמַרְתִּ֙יךָ֙ בְּכֹ֣ל אֲשֶׁר־תֵּלֵ֔ךְ",
            "textBangla": "দেখ, আমি তোমার সঙ্গে আছি; তুমি যেখানেই যাবে আমি তোমাকে রক্ষা করব।",
            "textEnglish": "I am with you and will watch over you wherever you go."
        }
    ])

    # Exodus extra
    books[1]["verses"].extend([
        {
            "verseNumber": 7,
            "reference": "যাত্রাপুস্তক ৩:১৪",
            "textPrimary": "וַיֹּ֤אמֶר אֱלֹהִים֙ אֶל־מֹשֶׁ֔ה אֶֽהְיֶ֖ה אֲשֶׁ֣ר אֶֽהְיֶ֑ה",
            "textBangla": "ঈশ্বর মূসাকে বললেন: আমি যা, আমি তাই। 'আমি স্বয়ং' আমাকে তোমাদের কাছে পাঠিয়েছেন।",
            "textEnglish": "God said to Moses, 'I AM WHO I AM.'"
        },
        {
            "verseNumber": 8,
            "reference": "যাত্রাপুস্তক ১৪:১৪",
            "textPrimary": "יְהוָ֖ה יִלָּחֵ֣ם לָכֶ֑ם וְאַתֶּ֖ם תַּחֲרִישֽׁוּן׃",
            "textBangla": "সদাপ্রভু তোমাদের জন্য যুদ্ধ করবেন, আর তোমরা নীরব থাকবে।",
            "textEnglish": "The Lord will fight for you; you need only to be still."
        },
        {
            "verseNumber": 9,
            "reference": "যাত্রাপুস্তক ৩৪:৬",
            "textPrimary": "יְהוָ֣ה ׀ יְהוָ֔ה אֵ֥ל רַח֖וּם וְחַנּ֑וּן אֶ֥רֶךְ אַפַּ֖יִם וְרַב־חֶ֥סֶד וֶאֱמֶֽת׃",
            "textBangla": "সদাপ্রভু করুণাময় ও কৃপানিধি ঈশ্বর, ক্রোধে ধীর এবং দয়া ও সত্যে পরিপূর্ণ।",
            "textEnglish": "The Lord, the compassionate and gracious God, slow to anger, abounding in love and faithfulness."
        }
    ])

    # Leviticus extra
    books[2]["verses"].extend([
        {
            "verseNumber": 7,
            "reference": "লেবীয় পুস্তক ১৯:২",
            "textPrimary": "קְדֹשִׁ֣ים תִּהְי֑וּ כִּ֣י קָד֔וֹשׁ אֲנִ֖י יְהוָ֥ה אֱלֹהֵיכֶֽם׃",
            "textBangla": "তোমরা পবিত্র হও; কারণ আমি তোমাদের ঈশ্বর সদাপ্রভু পবিত্র।",
            "textEnglish": "Be holy because I, the Lord your God, am holy."
        },
        {
            "verseNumber": 8,
            "reference": "লেবীয় পুস্তক ১৯:৩৪",
            "textPrimary": "וְאָהַבְתָּ֥ לוֹ֙ כָּמ֔וֹךָ כִּֽי־גֵרִ֥ים הֱיִיתֶ֖ם בְּאֶ֣רֶץ מִצְרָ֑יִם",
            "textBangla": "তোমাদের মাঝে যে বিদেশী বাস করে, তাকে স্বদেশীয় লোকের মতো গণ্য করবে এবং তাকে নিজের মতো ভালোবাসবে।",
            "textEnglish": "Love the foreigner as yourself, for you were foreigners in Egypt."
        }
    ])

    # Numbers extra
    books[3]["verses"].extend([
        {
            "verseNumber": 7,
            "reference": "গণনা পুস্তক ৬:২৪-২৬",
            "textPrimary": "יְבָרֶכְךָ֥ יְהוָ֖ה וְיִשְׁמְרֶֽךָ׃ יָאֵ֨ר יְהוָ֧ה ׀ פָּנָ֛יו אֵלֶ֖יךָ וִֽירֻחֻנֶּֽךָּ׃ יִשָּׂ֨א יְהוָ֥ה ׀ פָּנָ֛יו אֵלֶ֖יךָ וְיָשֵׂ֥ם לְךָ֖ שָׁלֽוֹם׃",
            "textBangla": "সদাপ্রভু তোমাকে আশীর্বাদ করুন ও রক্ষা করুন; সদাপ্রভু তোমার প্রতি স্বীয় মুখের দীপ্তি প্রকাশ করুন ও তোমাকে কৃপা করুন; সদাপ্রভু তোমার দিকে মুখ তুলুন ও তোমাকে শান্তি দান করুন।",
            "textEnglish": "The Lord bless you and keep you; the Lord make his face shine on you and be gracious to you; the Lord turn his face toward you and give you peace."
        },
        {
            "verseNumber": 8,
            "reference": "গণনা পুস্তক ২৩:১৯",
            "textPrimary": "לֹ֣א אִ֥ישׁ אֵל֙ וִֽיכַזֵּ֔ב וּבֶן־אָדָ֖ם וְיִתְנֶחָ֑ם",
            "textBangla": "ঈশ্বর মানুষ নন যে মিথ্যা বলবেন, কিংবা মানব-সন্তান নন যে অনুশোচনা করবেন। তিনি যা বলেছেন, তা কি করবেন না?",
            "textEnglish": "God is not human, that he should lie, not a human being, that he should change his mind."
        }
    ])

    # Deuteronomy extra
    books[4]["verses"].extend([
        {
            "verseNumber": 7,
            "reference": "দ্বিতীয় বিবরণ ৬:৪-৫",
            "textPrimary": "שְׁמַ֖ע יִשְׂרָאֵ֑ל יְהוָ֥ה אֱלֹהֵ֖ינוּ יְהוָ֥ה ׀ אֶחָֽד׃ וְאָ֣הַבְתָּ֔ אֵ֖ת יְהוָ֣ה אֱלֹהֶ֑יךָ בְּכָל־לְבָבְךָ֥ וּבְכָל־נַפְשְׁךָ֖ וּבְכָל־מְאֹדֶֽךָ׃",
            "textBangla": "শোন হে ইস্রায়েল! আমাদের ঈশ্বর সদাপ্রভুই একমাত্র সদাপ্রভু। তুমি তোমার সমস্ত হৃদয়, সমস্ত প্রাণ ও সমস্ত শক্তি দিয়ে তোমার ঈশ্বর সদাপ্রভুকে ভালোবাসবে।",
            "textEnglish": "Hear, O Israel: The Lord our God, the Lord is one. Love the Lord your God with all your heart and with all your soul and with all your strength."
        },
        {
            "verseNumber": 8,
            "reference": "দ্বিতীয় বিবরণ ১০:১২",
            "textPrimary": "מָ֚ה יְהוָ֣ה אֱלֹהֶ֔יךָ שֹׁאֵ֖ל מֵעִמָּ֑ךְ כִּ֣י אִם־לְיִרְאָ֞ה אֶת־יְהוָ֣ה אֱלֹהֶ֗יךָ",
            "textBangla": "হে ইস্রায়েল, তোমার ঈশ্বর সদাপ্রভু তোমার কাছে কী চান? কেবল এই যে, তুমি তোমার ঈশ্বর সদাপ্রভুকে ভয় করবে এবং তাঁর সমস্ত পথে চলবে।",
            "textEnglish": "What does the Lord your God ask of you but to fear the Lord your God, to walk in obedience to him."
        },
        {
            "verseNumber": 9,
            "reference": "দ্বিতীয় বিবরণ ৩১:৬",
            "textPrimary": "חִזְק֣וּ וְאִמְצ֔וּ אַל־תִּֽירְא֥וּ כִּ֚י יְהוָ֣ה אֱלֹהֶ֔יךָ ה֚וּא הַהֹלֵ֣ךְ עִמָּ֔ךְ לֹ֥א יַרְפְּךָ֖ וְלֹ֥א יַעֲזָבֶֽךָּ׃",
            "textBangla": "বলবান ও সাহসী হও, ভয় পেয়ো না; কারণ তোমার ঈশ্বর সদাপ্রভু স্বয়ং তোমার সঙ্গে যাচ্ছেন; তিনি তোমাকে ত্যাগ করবেন না।",
            "textEnglish": "Be strong and courageous. Do not be afraid, for the Lord your God goes with you; he will never leave you nor forsake you."
        }
    ])

    for b in books:
        b["verseCount"] = len(b["verses"])

    with open(path, "w", encoding="utf-8") as f:
        json.dump(books, f, ensure_ascii=False, indent=2)
    print("Torah updated.")

def expand_zabur():
    path = os.path.join(BASE_DIR, "zabur/zabur_psalms.json")
    with open(path, "r", encoding="utf-8") as f:
        zabur = json.load(f)

    # Add extra verses to existing
    zabur[0]["verses"].extend([
        {
            "verseNumber": 4,
            "reference": "গীতসংহিতা ১:৩",
            "textPrimary": "וְהָיָ֗ה כְּעֵץ֮ שָׁת֪וּל עַֽל־פַּלְגֵ֫י מָ֥יִם אֲשֶׁ֤ר פִּרְי֨וֹ ׀ יִתֵּ֬ן בְּעִתּ֗וֹ",
            "textBangla": "তিনি জলের স্রোতের তীরে রোপিত বৃক্ষের সদৃশ হবেন, যা যথাসময়ে ফল দান করে।",
            "textEnglish": "That person is like a tree planted by streams of water, which yields its fruit in season."
        }
    ])

    zabur[3]["verses"].extend([
        {
            "verseNumber": 5,
            "reference": "গীতসংহিতা ২৩:১-৩",
            "textPrimary": "יְהוָ֥ה רֹ֝עִ֗י לֹ֣א אֶחְסָֽר׃ בִּנְא֣וֹת דֶּ֭שֶׁא יַרְבִּיצֵ֑נִי עַל־מֵ֖י מְנֻח֣וֹת יְנַהֲלֵֽנִי׃",
            "textBangla": "সদাপ্রভু আমার মেষপালক; আমার কোনো অভাব হবে না। তিনি আমাকে সবুজ তৃণভূমিতে শুইয়ে দেন; শান্ত জলের তীরে আমাকে পরিচালনা করেন।",
            "textEnglish": "The Lord is my shepherd, I lack nothing. He makes me lie down in green pastures, he leads me beside quiet waters."
        },
        {
            "verseNumber": 6,
            "reference": "গীতসংহিতা ২৩:৪",
            "textPrimary": "גַּ֤ם כִּֽי־אֵלֵ֨ךְ בְּגֵ֪יא צַלְמָ֡וֶת לֹא־אִ֘ירָ֤א רָ֗ע כִּי־אַתָּ֥ה עִמָּדִ֑י",
            "textBangla": "এমনকি যদিও আমি মৃত্যুছায়ার গভীর উপত্যকা দিয়ে হেঁটে যাই, তবুও আমি কোনো অমঙ্গলকে ভয় করব না; কারণ আপনি আমার সঙ্গে আছেন।",
            "textEnglish": "Even though I walk through the darkest valley, I will fear no evil, for you are with me."
        },
        {
            "verseNumber": 7,
            "reference": "গীতসংহিতা ২৩:৬",
            "textPrimary": "אַ֤ךְ ׀ ט֤וֹב וָחֶ֣סֶד יִ֭רְדְּפוּנִי כָּל־יְמֵ֣י חַיָּ֑י וְשַׁבְתִּ֥י בְּבֵית־יְ֝הוָ֗ה לְאֹ֣רֶךְ יָמִֽים׃",
            "textBangla": "নিশ্চয়ই মঙ্গল ও অটল প্রেম আমার জীবনের সমস্ত দিন আমার অনুগমন করবে, এবং আমি চিরকাল সদাপ্রভুর গৃহে বাস করব।",
            "textEnglish": "Surely your goodness and love will follow me all the days of my life, and I will dwell in the house of the Lord forever."
        }
    ])

    # Extra psalms
    extra_psalms = [
        {
            "id": "zabur_psalm_46",
            "chapterNumber": 46,
            "nameBn": "গীতসংহিতা ৪৬ (ঈশ্বর আমাদের আশ্রয় ও বল)",
            "nameOriginal": "תְּהִלִּים מו",
            "nameEn": "Psalm 46 (God is Our Refuge)",
            "classificationBn": "দাউদের আত্মিক গীতসংহিতা",
            "verseCount": 3,
            "summaryBn": "বিপদে ঈশ্বরই আমাদের নিরাপদ আশ্রয় ও অটুট শক্তি।",
            "bismillahRequired": false,
            "verses": [
                {
                    "verseNumber": 1,
                    "reference": "গীতসংহিতা ৪৬:১",
                    "textPrimary": "אֱלֹהִ֣ים לָ֭נוּ מַחֲסֶ֣ה וָעֹ֑ז עֶזְרָ֥ה בְ֝צָר֗וֹת נִמְצָ֥א מְאֹֽד׃",
                    "textBangla": "ঈশ্বর আমাদের আশ্রয় ও শক্তি, সংকটের সময় তিনি চির-উপস্থিত সহায়।",
                    "textEnglish": "God is our refuge and strength, an ever-present help in trouble."
                },
                {
                    "verseNumber": 2,
                    "reference": "গীতসংহিতা ৪৬:১০",
                    "textPrimary": "הַרְפּ֣וּ וּ֭דְעוּ כִּֽי־אָנֹכִ֣י אֱלֹהִ֑ים אָר֥וּם בַּ֝גּוֹיִ֗ם אָר֥וּם בָּאָֽרֶץ׃",
                    "textBangla": "তোমরা ক্ষান্ত হও এবং জান যে আমিই ঈশ্বর; আমি পৃথিবীতে মহিমান্বিত হব।",
                    "textEnglish": "Be still, and know that I am God; I will be exalted in the earth."
                },
                {
                    "verseNumber": 3,
                    "reference": "গীতসংহিতা ৪৬:১১",
                    "textPrimary": "יְהוָ֣ה צְבָא֣וֹת עִמָּ֑נוּ מִשְׂגָּֽב־לָ֝נוּ אֱלֹהֵ֖י יַעֲקֹ֣ב סֶֽלָה׃",
                    "textBangla": "বাহিনীগণের সদাপ্রভু আমাদের সঙ্গে আছেন; যাকোবের ঈশ্বরই আমাদের সুউচ্চ দুর্গ।",
                    "textEnglish": "The Lord Almighty is with us; the God of Jacob is our fortress."
                }
            ]
        },
        {
            "id": "zabur_psalm_91",
            "chapterNumber": 91,
            "nameBn": "গীতসংহিতা ৯১ (পরাৎপরের নিভৃত আশ্রয়)",
            "nameOriginal": "תְּהִלִּים צא",
            "nameEn": "Psalm 91 (The Secret Place)",
            "classificationBn": "ঐশ্বরিক সুরক্ষা ও নিরাপত্তার প্রার্থনা",
            "verseCount": 4,
            "summaryBn": "সর্বশক্তিমান ঈশ্বরের ছায়ায় বসবাসকারীর অলৌকিক সুরক্ষা।",
            "bismillahRequired": false,
            "verses": [
                {
                    "verseNumber": 1,
                    "reference": "গীতসংহিতা ৯১:১-২",
                    "textPrimary": "יֹשֵׁ֭ב בְּסֵ֣תֶר עֶלְי֑וֹן בְּצֵ֥ל שַׁ֝דַּ֗י יִתְלוֹנָֽן׃ אֹמַ֗ר לַֽ֭יהוָה מַחְסִּ֣י וּמְצוּדָתִ֑י אֱ֝לֹהַ֗י אֶבְטַח־בּֽוֹ׃",
                    "textBangla": "যে ব্যক্তি পরাৎপরের গোপন আশ্রয়ে বাস করে, সে সর্বশক্তিমানের ছায়াতলে অবস্থান করবে। আমি সদাপ্রভু সম্বন্ধে বলব: তিনিই আমার আশ্রয় ও দুর্গ।",
                    "textEnglish": "Whoever dwells in the shelter of the Most High will rest in the shadow of the Almighty. I will say of the Lord, 'He is my refuge and my fortress.'"
                },
                {
                    "verseNumber": 2,
                    "reference": "গীতসংহিতা ৯১:৪",
                    "textPrimary": "בְּאֶבְרָת֨וֹ ׀ יָ֣סֶךְ לָ֭ךְ וְתַֽחַת־כְּנָפָ֣יו תֶּחְסֶ֑ה צִנָּ֖ה וְֽסֹחֵרָ֣ה אֲמִתּֽוֹ׃",
                    "textBangla": "তিনি তাঁর পালক দিয়ে তোমাকে ঢেকে রাখবেন, এবং তাঁর ডানার নিচে তুমি আশ্রয় পাবে; তাঁর বিশ্বস্ততাই তোমার ঢাল।",
                    "textEnglish": "He will cover you with his feathers, and under his wings you will find refuge."
                },
                {
                    "verseNumber": 3,
                    "reference": "গীতসংহিতা ৯১:১১-১২",
                    "textPrimary": "כִּ֣י מַ֭לְאָכָיו יְצַוֶּה־לָּ֑ךְ לִ֝שְׁמָרְךָ֗ בְּכָל־דְּרָכֶֽיךָ׃",
                    "textBangla": "কারণ তিনি তাঁর দূতদের তোমার বিষয়ে আদেশ দেবেন, যেন তোমার সমস্ত পথে তোমাকে রক্ষা করে।",
                    "textEnglish": "For he will command his angels concerning you to guard you in all your ways."
                },
                {
                    "verseNumber": 4,
                    "reference": "গীতসংহিতা ৯১:১৫-১৬",
                    "textPrimary": "יִקְרָאֵ֨נִי ׀ וְֽאֶעֱנֵ֗הוּ עִמּֽוֹ־אָנֹכִ֥י בְצָרָ֑ה אֹ֣רֶךְ יָ֭מִים אַשְׂבִּיעֵ֑הוּ",
                    "textBangla": "সে আমাকে ডাকবে এবং আমি তাকে উত্তর দেব; বিপদে আমি তার সঙ্গে থাকব। আমি দীর্ঘ পরমায়ু দিয়ে তাকে তৃপ্ত করব।",
                    "textEnglish": "He will call on me, and I will answer him; I will be with him in trouble. With long life I will satisfy him."
                }
            ]
        },
        {
            "id": "zabur_psalm_121",
            "chapterNumber": 121,
            "nameBn": "গীতসংহিতা ১২১ (রক্ষেতা ঈশ্বর)",
            "nameOriginal": "תְּהִלִּים קכא",
            "nameEn": "Psalm 121 (The Lord Protector)",
            "classificationBn": "আরোহণ গীত",
            "verseCount": 3,
            "summaryBn": "আকাশ ও পৃথিবীর সৃষ্টিকর্তা ঈশ্বরই আমাদের জাগ্রত সহায়।",
            "bismillahRequired": false,
            "verses": [
                {
                    "verseNumber": 1,
                    "reference": "গীতসংহিতা ১২১:১-২",
                    "textPrimary": "אֶשָּׂ֣א עֵ֭ינַי אֶל־הֶהָרִ֑ים מֵ֝אַ֗יִן יָבֹ֥א עֶזְרִֽי׃ עֶ֭זְרִי מֵעִ֣ם יְהוָ֑ה עֹ֝שֵׂ֗ה שָׁמַ֥יִם וָאָֽרֶץ׃",
                    "textBangla": "আমি পর্বতমালার দিকে চোখ তুলি—কোথা থেকে আমার সাহায্য আসবে? আমার সাহায্য সদাপ্রভুর কাছ থেকেই আসে, যিনি আকাশ ও পৃথিবীর সৃষ্টিকর্তা।",
                    "textEnglish": "I lift up my eyes to the mountains—where does my help come from? My help comes from the Lord, the Maker of heaven and earth."
                },
                {
                    "verseNumber": 2,
                    "reference": "গীতসংহিতা ১২১:৪-৫",
                    "textPrimary": "הִנֵּ֣ה לֹֽא־יָ֭נוּם וְלֹ֣א יִישָׁ֑ן שׁ֝וֹמֵ֗ר יִשְׂרָאֵֽל׃ יְהוָ֥ה שֹׁמְרֶ֑ךָ",
                    "textBangla": "দেখ, যিনি রক্ষক, তিনি কখনো তন্দ্রা যান না এবং ঘুমানও না। সদাপ্রভুই তোমার রক্ষক।",
                    "textEnglish": "Indeed, he who watches over Israel will neither slumber nor sleep. The Lord watches over you."
                },
                {
                    "verseNumber": 3,
                    "reference": "গীতসংহিতা ১২১:৭-৮",
                    "textPrimary": "יְהוָ֗ה יִשְׁמָרְךָ֥ מִכָּל־רָ֑ע יִ֝שְׁמֹ֗ר אֶת־נַפְשֶֽׁךָ׃",
                    "textBangla": "সদাপ্রভু তোমাকে সমস্ত অমঙ্গল থেকে রক্ষা করবেন; তিনি তোমার জীবন রক্ষা করবেন এখন থেকে অনন্তকাল পর্যন্ত।",
                    "textEnglish": "The Lord will keep you from all harm—he will watch over your life both now and forevermore."
                }
            ]
        },
        {
            "id": "zabur_psalm_150",
            "chapterNumber": 150,
            "nameBn": "গীতসংহিতা ১৫০ (মহা জয়ধ্বনি)",
            "nameOriginal": "תְּהִלִּים קנ",
            "nameEn": "Psalm 150 (Praise the Lord)",
            "classificationBn": "স্তুতিবাদ সমাপ্তি",
            "verseCount": 2,
            "summaryBn": "মহাবিশ্বের সমস্ত প্রাণীর প্রতি সৃষ্টিকর্তার প্রশংসার আহ্বান।",
            "bismillahRequired": false,
            "verses": [
                {
                    "verseNumber": 1,
                    "reference": "গীতসংহিতা ১৫০:১-২",
                    "textPrimary": "הַ֥לְלוּ יָ֨הּ ׀ הַֽלְלוּ־אֵ֥ל בְּקָדְשׁ֑וֹ הַֽ֝לְל֗וּהוּ בִּרְקִ֥יעַ עֻזּֽוֹ׃",
                    "textBangla": "হাল্লেলূইয়া! ঈশ্বরের পবিত্র স্থানে তাঁর প্রশংসা কর; তাঁর শক্তির নভোমণ্ডলে তাঁর প্রশংসা কর!",
                    "textEnglish": "Praise the Lord! Praise God in his sanctuary; praise him in his mighty heavens."
                },
                {
                    "verseNumber": 2,
                    "reference": "গীতসংহিতা ১৫০:৬",
                    "textPrimary": "כֹּ֣ל הַ֭נְּשָׁמָה תְּהַלֵּ֥ל יָ֗הּ הַֽלְלוּ־יָֽהּ׃",
                    "textBangla": "যাদের দেহে শ্বাস আছে, তারা সকলে সদাপ্রভুর প্রশংসা করুক! হাল্লেলূইয়া!",
                    "textEnglish": "Let everything that has breath praise the Lord. Praise the Lord!"
                }
            ]
        }
    ]
    zabur.extend(extra_psalms)
    for p in zabur:
        p["verseCount"] = len(p["verses"])

    with open(path, "w", encoding="utf-8") as f:
        json.dump(zabur, f, ensure_ascii=False, indent=2)
    print("Zabur updated.")

def expand_injeel():
    path = os.path.join(BASE_DIR, "injeel/injeel_books.json")
    with open(path, "r", encoding="utf-8") as f:
        injeel = json.load(f)

    # Matthew (Book 0)
    matthew_extra = [
        {
            "verseNumber": len(injeel[0]["verses"]) + 1,
            "reference": "মথি ৫:৩-৯ (পর্বতের উপদেশ - ধন্যবচন)",
            "textPrimary": "Μακάριοι οἱ πτωχοὶ τῷ πνεύματι, ὅτι αὐτῶν ἐστιν ἡ βασιλεία τῶν οὐρανῶν... μακάριοι οἱ εἰρηνοποιοί, ὅτι αὐτοὶ υἱοὶ θεοῦ κληθήσονται.",
            "textBangla": "ধন্য তারা যারা আত্মায় দীনহীন, কারণ স্বর্গরাজ্য তাদেরই। ধন্য তারা যারা শোক করে, কারণ তারা সান্ত্বনা পাবে। ধন্য তারা যারা শান্তি স্থাপন করে, কারণ তারা ঈশ্বরের সন্তান বলে খ্যাত হবে।",
            "textEnglish": "Blessed are the poor in spirit, for theirs is the kingdom of heaven... Blessed are the peacemakers, for they will be called children of God."
        },
        {
            "verseNumber": len(injeel[0]["verses"]) + 2,
            "reference": "মথি ৫:১৪-১৬ (জগতের আলো)",
            "textPrimary": "Ὑμεῖς ἐστε τὸ φῶς τοῦ κόσμου... λαμψάτω τὸ φῶς ὑμῶν ἔμπροσθεν τῶν ἀνθρώπων",
            "textBangla": "তোমরা জগতের আলো। পর্বতের ওপর অবস্থিত নগর কখনো গোপন থাকতে পারে না। তেমনি তোমাদের আলো মানুষের সামনে উজ্জ্বল হোক, যেন তারা তোমাদের সৎকাজ দেখে স্বর্গে অবস্থিত তোমাদের পিতার গৌরব করে।",
            "textEnglish": "You are the light of the world. A town built on a hill cannot be hidden. Let your light shine before others, that they may see your good deeds and glorify your Father in heaven."
        },
        {
            "verseNumber": len(injeel[0]["verses"]) + 3,
            "reference": "মথি ৬:৯-১৩ (প্রভুর প্রার্থনা)",
            "textPrimary": "Πάτερ ἡμῶν ὁ ἐν τοῖς οὐρανοῖς, ἁγιασθήτω τὸ ὄνομά σου· ἐλθέτω ἡ βασιλεία σου",
            "textBangla": "হে আমাদের স্বর্গস্থ পিতা, তোমার নাম পবিত্র বলে গণ্য হোক। তোমার রাজ্য আসুক; তোমার ইচ্ছা যেমন স্বর্গে তেমনি পৃথিবীতে পূর্ণ হোক। আমাদের দৈনিক আহার আজ আমাদের দাও; এবং আমাদের অপরাধ ক্ষমা কর, যেমন আমরাও অপরাধীদের ক্ষমা করেছি।",
            "textEnglish": "Our Father in heaven, hallowed be your name, your kingdom come, your will be done, on earth as it is in heaven. Give us today our daily bread. And forgive us our debts, as we also have forgiven our debtors."
        },
        {
            "verseNumber": len(injeel[0]["verses"]) + 4,
            "reference": "মথি ৭:৭-৮ (প্রার্থনার উত্তর)",
            "textPrimary": "Αἰτεῖτε, καὶ δοθήσεται ὑμῖν· ζητεῖτε, καὶ εὑρήσετε· κρούετε, καὶ ἀνοιγήσεται ὑμῖν·",
            "textBangla": "চাও, তোমাদের দেওয়া হবে; খোঁজ, তোমরা পাবে; দরজায় আঘাত কর, তোমাদের জন্য খুলে দেওয়া হবে। কারণ যে কেউ চায় সে পায়, যে খোঁজে সে পায়, এবং যে আঘাত করে তার জন্য খুলে দেওয়া হয়।",
            "textEnglish": "Ask and it will be given to you; seek and you will find; knock and the door will be opened to you. For everyone who asks receives; the one who seeks finds; and to the one who knocks, the door will be opened."
        },
        {
            "verseNumber": len(injeel[0]["verses"]) + 5,
            "reference": "মথি ২৮:১৯-২০ (মহা আদেশ)",
            "textPrimary": "πορευθέντες οὖν μαθητεύσατε πάντα τὰ ἔθνη... καὶ ἰδοὺ ἐγὼ μεθ’ ὑμῶν εἰμι πάσας τὰς ἡμέρας",
            "textBangla": "অতএব তোমরা যাও এবং সমস্ত জাতির লোককে শিষ্য কর; এবং আমি যা কিছু আদেশ করেছি তা পালন করতে তাদের শিক্ষা দাও। আর দেখ, আমি যুগান্ত পর্যন্ত প্রতিদিন তোমাদের সঙ্গে আছি।",
            "textEnglish": "Therefore go and make disciples of all nations... and teaching them to obey everything I have commanded you. And surely I am with you always, to the very end of the age."
        }
    ]
    injeel[0]["verses"].extend(matthew_extra)

    # Mark (Book 1)
    mark_extra = [
        {
            "verseNumber": len(injeel[1]["verses"]) + 1,
            "reference": "মার্ক ১২:২৯-৩১ (সর্বপ্রধান আজ্ঞা)",
            "textPrimary": "Ἄκουε, Ἰσραήλ, Κύριος ὁ θεὸς ἡμῶν Κύριος εἷς ἐστιν, καὶ ἀγαπήσεις Κύριον τὸν θεόν σου... Ἀγαπήσεις τὸν πλησίον σου ὡς σεαυτόν.",
            "textBangla": "ঈসা উত্তর দিলেন: প্রধান আজ্ঞা এই—শোন হে ইস্রায়েল, আমাদের প্রভু ঈশ্বর এক; এবং তুমি তোমার সমস্ত হৃদয়, সমস্ত প্রাণ, সমস্ত মন ও সমস্ত শক্তি দিয়ে তোমার ঈশ্বর প্রভুকে ভালোবাসবে। দ্বিতীয়টি এই: তোমার প্রতিবেশীকে নিজের মতো ভালোবাসবে। এর চেয়ে বড় আর কোনো আজ্ঞা নেই।",
            "textEnglish": "Jesus answered: 'The most important one is this: Hear, O Israel: The Lord our God, the Lord is one. Love the Lord your God with all your heart... The second is this: Love your neighbor as yourself. There is no commandment greater than these.'"
        },
        {
            "verseNumber": len(injeel[1]["verses"]) + 2,
            "reference": "মার্ক ১০:১৪-১৫ (শিশুদের প্রতি স্নেহ)",
            "textPrimary": "Ἄφετε τὰ παιδία ἔρχεσθαι πρός με... ὃς ἂν μὴ δέξηται τὴν βασιλείαν τοῦ θεοῦ ὡς παιδίον",
            "textBangla": "ঈসা বললেন: শিশুদের আমার কাছে আসতে দাও, তাদের বাধা দিও না; কারণ ঈশ্বরের রাজ্য এমন ব্যক্তিদেরই। আমি তোমাদের সত্যি বলছি, যে কেউ শিশুর মতো ঈশ্বরের রাজ্য গ্রহণ না করে, সে কখনো তাতে প্রবেশ করতে পারবে না।",
            "textEnglish": "Jesus said, 'Let the little children come to me, and do not hinder them, for the kingdom of God belongs to such as these. Truly I tell you, anyone who will not receive the kingdom of God like a little child will never enter it.'"
        }
    ]
    injeel[1]["verses"].extend(mark_extra)

    # Luke (Book 2)
    luke_extra = [
        {
            "verseNumber": len(injeel[2]["verses"]) + 1,
            "reference": "লূক ১:৪৬-৪৯ (মরিয়মের স্তোত্র)",
            "textPrimary": "Μεγαλύνει ἡ ψυχή μου τὸν Κύριον, καὶ ἠγαλλίασεν τὸ πνεῦμά μου ἐπὶ τῷ θεῷ τῷ σωτῆρί μου",
            "textBangla": "মরিয়ম বললেন: আমার প্রাণ প্রভুর মহিমা কীর্তন করছে, এবং আমার আত্মা আমার ত্রাণকর্তা ঈশ্বরে আনন্দিত হয়েছে; কারণ সর্বশক্তিমান আমার জন্য মহান কাজ করেছেন, এবং তাঁর নাম পরম পবিত্র।",
            "textEnglish": "Mary said: 'My soul glorifies the Lord and my spirit rejoices in God my Savior, for the Mighty One has done great things for me—holy is his name.'"
        },
        {
            "verseNumber": len(injeel[2]["verses"]) + 2,
            "reference": "লূক ১০:২৭ (দয়ালু শমরীয়ের শিক্ষা)",
            "textPrimary": "Ἀγαπήσεις Κύριον τὸν θεόν σου ἐξ ὅλης τῆς καρδίας σου... καὶ τὸν πλησίον σου ὡς σεαυτόν.",
            "textBangla": "তিনি উত্তর দিলেন: তুমি তোমার ঈশ্বর প্রভুকে তোমার সমস্ত হৃদয় দিয়ে ভালোবাসবে এবং তোমার প্রতিবেশীকে নিজের মতো ভালোবাসবে।",
            "textEnglish": "He answered, 'Love the Lord your God with all your heart and with all your soul and with all your strength and with all your mind; and, Love your neighbor as yourself.'"
        },
        {
            "verseNumber": len(injeel[2]["verses"]) + 3,
            "reference": "লূক ১৫:২০-২৪ (হারানো পুত্রের প্রত্যাবর্তন)",
            "textPrimary": "ἔτι δὲ αὐτοῦ μακρὰν ἀπέχοντος εἶδεν αὐτὸν ὁ πατὴρ αὐτοῦ καὶ ἐσπλαγχνίσθη",
            "textBangla": "সে যখন অনেক দূরে ছিল, তখন তার পিতা তাকে দেখে পরম স্নেহে দৌড়ে গিয়ে তাকে জড়িয়ে ধরে চুম্বন করলেন। পিতা বললেন: আনন্দ কর, কারণ আমার এই পুত্র মরে গিয়েছিল, আবার জীবিত হয়েছে; হারিয়ে গিয়েছিল, আবার তাকে পাওয়া গেছে।",
            "textEnglish": "While he was still a long way off, his father saw him and was filled with compassion for him; he ran to his son, threw his arms around him and kissed him. 'For this son of mine was dead and is alive again; he was lost and is found.'"
        }
    ]
    injeel[2]["verses"].extend(luke_extra)

    # John (Book 3)
    john_extra = [
        {
            "verseNumber": len(injeel[3]["verses"]) + 1,
            "reference": "যোহন ১:১-৫ (কালজয়ী বাক্য)",
            "textPrimary": "Ἐν ἀρχῇ ἦν ὁ λόγος, καὶ ὁ λόγος ἦν πρὸς τὸν θεόν, καὶ θεὸς ἦν ὁ λόγος... καὶ τὸ φῶς ἐν τῇ σκοτίᾳ φαίνει",
            "textBangla": "আদিতে বাক্য ছিলেন, এবং বাক্য ঈশ্বরের সঙ্গে ছিলেন, এবং বাক্য ঈশ্বর ছিলেন। তাঁর মধ্যেই জীবন ছিল, এবং সেই জীবন ছিল মানুষের আলো। আর সেই আলো অন্ধকারে দীপ্তি দিচ্ছে, এবং অন্ধকার তা গ্রাস করতে পারেনি।",
            "textEnglish": "In the beginning was the Word, and the Word was with God, and the Word was God... In him was life, and that life was the light of all mankind. The light shines in the darkness, and the darkness has not overcome it."
        },
        {
            "verseNumber": len(injeel[3]["verses"]) + 2,
            "reference": "যোহন ৩:১৬ (ঈশ্বরের প্রেম)",
            "textPrimary": "Οὕτως γὰρ ἠγάπησεν ὁ θεὸς τὸν κόσμον, ὥστε τὸν υἱὸν τὸν μονογενῆ ἔδωκεν",
            "textBangla": "কারণ ঈশ্বর জগতকে এমন প্রেম করলেন যে তাঁর একমাত্র পুত্রকে দান করলেন, যেন যে কেউ তাঁতে বিশ্বাস করে সে বিনষ্ট না হয়ে অনন্ত জীবন পায়।",
            "textEnglish": "For God so loved the world that he gave his one and only Son, that whoever believes in him shall not perish but have eternal life."
        },
        {
            "verseNumber": len(injeel[3]["verses"]) + 3,
            "reference": "যোহন ১৪:৬ (পথ, সত্য ও জীবন)",
            "textPrimary": "Ἐγώ εἰμι ἡ ὁδὸς καὶ ἡ ἀλήθεια καὶ ἡ ζωή·",
            "textBangla": "ঈসা তাকে বললেন: আমিই পথ, সত্য ও জীবন; পিতার কাছে যাওয়ার একমাত্র পথ।",
            "textEnglish": "Jesus answered, 'I am the way and the truth and the life. No one comes to the Father except through me.'"
        },
        {
            "verseNumber": len(injeel[3]["verses"]) + 4,
            "reference": "যোহন ১৫:১২-১৩ (সর্বশ্রেষ্ঠ প্রেম)",
            "textPrimary": "αὕτη ἐστὶν ἡ ἐντολὴ ἡ ἐμή, ἵνα ἀγαπᾶτε ἀλλήλους καθὼς ἠγάπησα ὑμᾶς.",
            "textBangla": "আমার আজ্ঞা এই: তোমরা একে অপরকে প্রেম কর, যেমন আমি তোমাদের প্রেম করেছি। বন্ধুর জন্য নিজের প্রাণ দান করার চেয়ে বড় প্রেম আর কারও নেই।",
            "textEnglish": "My command is this: Love each other as I have loved you. Greater love has no one than this: to lay down one's life for one's friends."
        }
    ]
    injeel[3]["verses"].extend(john_extra)

    for b in injeel:
        b["verseCount"] = len(b["verses"])

    with open(path, "w", encoding="utf-8") as f:
        json.dump(injeel, f, ensure_ascii=False, indent=2)
    print("Injeel updated.")

def expand_bedh():
    path = os.path.join(BASE_DIR, "bedh/bedh_scriptures.json")
    with open(path, "r", encoding="utf-8") as f:
        bedh = json.load(f)

    # Add extra verses to Rigveda, Samaveda, Yajurveda, Atharvaveda, Upanishad, Gita
    # Book 0: Rigveda
    bedh[0]["verses"].extend([
        {
            "verseNumber": len(bedh[0]["verses"]) + 1,
            "reference": "ঋগ্বেদ ১০:১৯১:২ (সংজ্ঞান সূক্ত - ঐক্যের প্রার্থনা)",
            "textPrimary": "सं गच्छध्वं सं वदध्वं सं वो मनांसि जानताम् । देवा भागं यथा पूर्वे संजानाना उपासते ॥",
            "textBangla": "তোমরা সকলে একসাথে চল, একসাথে বল, তোমাদের মন এক হোক। প্রাচীন দেবগণ যেমন একমন হয়ে স্ব স্ব ভাগ গ্রহণ করতেন, তোমরাও তেমনি একাত্ম হও।",
            "textEnglish": "Walk together, speak together, let your minds be of one accord, just as the gods of old sat together in harmony to receive their portion."
        },
        {
            "verseNumber": len(bedh[0]["verses"]) + 2,
            "reference": "ঋগ্বেদ ১০:১৯১:৪ (হৃদয়ের ঐক্য)",
            "textPrimary": "समानी व आकूतिः समाना हृदयानि वः । समानमस्तु वो मनो यथा वः सुसहासति ॥",
            "textBangla": "তোমাদের সংকল্প এক হোক, তোমাদের হৃদয়সমূহ এক হোক, তোমাদের মন অভিন্ন হোক, যেন তোমরা সুন্দরভাবে সুসংবদ্ধ হয়ে বাস করতে পার।",
            "textEnglish": "United be your intentions, harmonious your hearts, unified your thoughts, so that you may live happily together in concord."
        },
        {
            "verseNumber": len(bedh[0]["verses"]) + 3,
            "reference": "ঋগ্বেদ ১:১৬৪:৪৬ (একম্ সদ্ বিপ্রা বহুধা বদন্তি)",
            "textPrimary": "इन्द्रं मित्रं वरुणमग्निमाहुरथो दिव्यः स सुपर्णो गरुत्मान् । एकं सद् विप्रा बहुधा वदन्त्यग्निं यमं मातरिश्वानमाहुः ॥",
            "textBangla": "সত্য বা ঈশ্বর এক ও অদ্বিতীয়; জ্ঞানী ও বিদ্বান ব্যক্তিরা তাঁকে ইন্দ্র, মিত্র, বরুণ, অগ্নি, যম ইত্যাদি বহু নামে বর্ণনা করেন।",
            "textEnglish": "They call Him Indra, Mitra, Varuna, Agni. Truth is One; the wise call It by various names."
        }
    ])

    # Book 4: Upanishads
    bedh[4]["verses"].extend([
        {
            "verseNumber": len(bedh[4]["verses"]) + 1,
            "reference": "বৃহদারণ্যক উপনিষদ ১:৩:২৮ (পবিত্র শান্তিমন্ত্র)",
            "textPrimary": "असतो मा सद्गमय । तमसो मा ज्योतिर्गमय । मृत्योर्मा अमृतं गमय ॥ ॐ शान्तिः शान्तिः शान्तिः ॥",
            "textBangla": "অসত্য হতে আমাকে সত্যে নিয়ে চল। অন্ধকার হতে আমাকে আলোকে নিয়ে চল। মৃত্যু হতে আমাকে অমৃতে নিয়ে চল। ওঁ শান্তি, শান্তি, শান্তি।",
            "textEnglish": "Lead me from the unreal to the real. Lead me from darkness to light. Lead me from death to immortality. Om Peace, Peace, Peace."
        },
        {
            "verseNumber": len(bedh[4]["verses"]) + 2,
            "reference": "ঈশ উপনিষদ ১ (ঈশা বাস্যমিদং সর্বং)",
            "textPrimary": "ॐ ईशा वास्यमिदं सर्वं यत्किञ्च जगत्यां जगत् । तेन त्यक्तेन भुञ्जीथा मा गृधः कस्यस्विद्धनम् ॥",
            "textBangla": "এই দৃশ্যমান বিশ্বজগতের যা কিছু সচল, সবই পরমেশ্বর দ্বারা আবৃত। অতএব ত্যাগের মাধ্যমে ভোগ কর, কারও ধনে লোভ করো না।",
            "textEnglish": "All this, whatever moves in this moving world, is pervaded by God. Therefore, enjoy through renunciation; do not covet anyone's wealth."
        },
        {
            "verseNumber": len(bedh[4]["verses"]) + 3,
            "reference": "কঠ উপনিষদ ১:৩:১৪ (জাগ্রত হও)",
            "textPrimary": "उत्तिष्ठत जाग्रत प्राप्य वरान्निबोधत । क्षुरस्य धारा निशिता दुरत्यया दुर्गं पथस्तत्कवयो वदन्ति ॥",
            "textBangla": "ওঠ, জাগো, শ্রেষ্ঠ মহাজ্ঞানী গুরুদের নিকট গিয়ে তত্ত্বজ্ঞান লাভ কর। ক্ষুরধার ধারালো দুর্গম পথ অতিক্রমের মতো এই আত্মজ্ঞানের পথ অত্যন্ত দুরূহ—জ্ঞানিগণ এ কথাই বলেন।",
            "textEnglish": "Arise! Awake! Approach the great teachers and realize the Self. The path is sharp like a razor's edge, difficult to tread and hard to cross, so say the wise."
        }
    ])

    # Book 5: Bhagavad Gita
    bedh[5]["verses"].extend([
        {
            "verseNumber": len(bedh[5]["verses"]) + 1,
            "reference": "শ্রীমদ্ভগবদ্গীতা ২:৪৭ (কর্মণ্যেবাধিকারস্তে)",
            "textPrimary": "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन । मा कर्मफलहेतुर्भूर्मा ते सङ्गोऽस्त्वकर्मणि ॥",
            "textBangla": "কর্মেই তোমার অধিকার, কিন্তু কর্মের ফলে কখনো অধিকার নেই। অতএব কর্মফলের প্রত্যাশী হয়ে কর্ম করো না, এবং কর্মত্যাগেও যেন তোমার প্রবৃত্তি না হয়।",
            "textEnglish": "You have a right to perform your prescribed duty, but you are not entitled to the fruits of action. Never consider yourself the cause of the results, nor be attached to inaction."
        },
        {
            "verseNumber": len(bedh[5]["verses"]) + 2,
            "reference": "শ্রীমদ্ভগবদ্গীতা ৪:৭-৮ (যদা যদা হি ধর্মস্য)",
            "textPrimary": "यदा यदा हि धर्मस्य ग्लानिर्भवति भारत । अभ्युत्थानमधर्मस्य तदात्मानं सृजाम्यहम् ॥ परित्राणाय साधूनां विनाशाय च दुष्कृताम् । धर्मसंस्थापनार्थाय संभवामि युगे युगे ॥",
            "textBangla": "হে ভারত, যখনই ধর্মের গ্লানি ও অধর্মের অভ্যুত্থান ঘটে, তখনই আমি নিজেকে প্রকাশ করি। সাধুদের পরিত্রাণ, দুষ্কৃতিকারীদের বিনাশ এবং ধর্ম সংস্থাপনের জন্য আমি যুগে যুগে আবির্ভূত হই।",
            "textEnglish": "Whenever there is a decline of righteousness and a rise of unrighteousness, O Bharata, I manifest Myself. For the protection of the good, destruction of the wicked, and re-establishment of dharma, I appear age after age."
        },
        {
            "verseNumber": len(bedh[5]["verses"]) + 3,
            "reference": "শ্রীমদ্ভগবদ্গীতা ১৮:৬৬ (সর্বধর্মান্ পরিত্যজ্য)",
            "textPrimary": "सर्वधर्मान्परित्यज्य मामेकं शरणं व्रज । अहं त्वां सर्वपापेभ्यो मोक्षयिष्यामि मा शुचः ॥",
            "textBangla": "সমস্ত ধর্ম পরিত্যাগ করে কেবল আমারই শরণাপন্ন হও। আমি তোমাকে সমস্ত পাপ থেকে মুক্ত করব; কোনো শোক পেয়ো না।",
            "textEnglish": "Abandon all varieties of dharmas and simply surrender unto Me alone. I shall liberate you from all sins; do not grieve."
        }
    ])

    for b in bedh:
        b["verseCount"] = len(b["verses"])

    with open(path, "w", encoding="utf-8") as f:
        json.dump(bedh, f, ensure_ascii=False, indent=2)
    print("Bedh updated.")

def expand_tripitaka():
    path = os.path.join(BASE_DIR, "tripitaka/tripitaka_books.json")
    with open(path, "r", encoding="utf-8") as f:
        tripitaka = json.load(f)

    # Dhammapada
    tripitaka[0]["verses"].extend([
        {
            "verseNumber": len(tripitaka[0]["verses"]) + 1,
            "reference": "ধম্মপদ ১:১ (যমকবগ্গ - মনের প্রাধান্য)",
            "textPrimary": "मनोपुब्बङ्गमा धम्मा मनोसेट्ठा मनोमया । मनसा चे पदुट्ठेन भासति वा करोति वा । ततो नं दुक्खमन्वेति चक्कं व वहतो पदं ॥",
            "textBangla": "সকল বিষয়ে মনই পূর্বগামী, মনই প্রধান, সবকিছু মনোভাব দ্বারা গঠিত। কলুষিত চিত্তে কেউ কথা বললে বা কাজ করলে দুঃখ তার অনুসরণ করে, যেমন গাড়ির চাকা বলদের পায়ের পদচিহ্ন অনুসরণ করে।",
            "textEnglish": "Mind precedes all mental states. Mind is their chief; they are all mind-wrought. If with an impure mind a person speaks or acts, suffering follows him like the wheel that follows the foot of the ox."
        },
        {
            "verseNumber": len(tripitaka[0]["verses"]) + 2,
            "reference": "ধম্মপদ ১:২ (শুদ্ধ চিত্তের সুখ)",
            "textPrimary": "मनोपुब्बङ्गमा धम्मा मनोसेट्ठा मनोमया । मनसा चे पसन्नेन भासति वा करोति वा । ततो नं सुखमन्वेति छाया व अनपायिनी ॥",
            "textBangla": "সকল বিষয়ে মনই প্রধান। প্রশান্ত ও শুদ্ধ চিত্তে কেউ বাক্য উচ্চারণ বা কর্ম সম্পাদন করলে সুখ তার অনুগামী হয়, যেমন কখনো ত্যাগ না করা ছায়া।",
            "textEnglish": "Mind precedes all mental states. Mind is their chief; they are all mind-wrought. If with a pure mind a person speaks or acts, happiness follows him like a never-departing shadow."
        },
        {
            "verseNumber": len(tripitaka[0]["verses"]) + 3,
            "reference": "ধম্মপদ ১:৫ (বৈরিতা দূরীকরণ)",
            "textPrimary": "न हि वेरेन वेरानि सम्मन्तीध कुदाचनं । अवेरेन च सम्मन्ति एस धम्मो सनन्तनो ॥",
            "textBangla": "জগতে শত্রুতা দিয়ে কখনো শত্রুতা শান্ত হয় না; কেবল মৈত্রী ও অহিংসা দ্বারাই শত্রুতা উপশমিত হয়। ইহাই চিরন্তন সনাতন ধর্ম।",
            "textEnglish": "Hatred does not cease by hatred at any time; hatred ceases only by love. This is an eternal law."
        },
        {
            "verseNumber": len(tripitaka[0]["verses"]) + 4,
            "reference": "ধম্মপদ ২:১ (অপ্পমাদবগ্গ - অপ্রমাদ অমৃতপদ)",
            "textPrimary": "अप्पमादो अमतपदं पमादो मच्चुनो पदं । अप्पमत्ता न मीयन्ति ये पमत्ता यथा मता ॥",
            "textBangla": "সচেতনতা ও অপ্রমাদ অমৃতের পথ, অসচেতনতা ও প্রমাদ মৃত্যুর পথ। যারা সদা সতর্ক ও অপ্রমত্ত তারা কখনো মরে না; কিন্তু যারা অসাবধান তারা জীবিত থেকেও মৃতের সমান।",
            "textEnglish": "Mindfulness is the path to the Deathless, heedlessness is the path to death. The mindful do not die, but the heedless are as if dead already."
        },
        {
            "verseNumber": len(tripitaka[0]["verses"]) + 5,
            "reference": "ধম্মপদ ৮:৩ (আত্মজয়)",
            "textPrimary": "यो सहस्सं सहस्सेन सङ्गामे मानुसे जिने । एकञ्च जेय्यमत्तानं स वे सङ्गामजुत्तमो ॥",
            "textBangla": "যিনি যুদ্ধে সহস্র জনের বিরুদ্ধে জয়লাভ করেন, তার চেয়ে যিনি নিজের আত্মাকে জয় করেন, তিনিই সর্বশ্রেষ্ঠ বিজেতা।",
            "textEnglish": "Greater in battle than the man who would conquer a thousand-thousand men, is he who would conquer just one—himself."
        }
    ])

    # Sutta Pitaka
    tripitaka[2]["verses"].extend([
        {
            "verseNumber": len(tripitaka[2]["verses"]) + 1,
            "reference": "মঙ্গলোত্তম সূত্র (মহা মঙ্গল সুত্ত)",
            "textPrimary": "असेवना च बालानं पण्डितानञ्च सेवना । पूजा च पूजनेय्यानं एतं मङ्गलमुत्तमं ॥",
            "textBangla": "অজ্ঞ ও অসৎ ব্যক্তিদের সঙ্গ ত্যাগ করা, পণ্ডিত ও সাধুগণের সেবা করা এবং শ্রদ্ধেয় ব্যক্তিদের পূজা করা—ইহাই সর্বোত্তম পরম মঙ্গল।",
            "textEnglish": "Not to associate with fools, to associate with the wise, and to honor those worthy of honor—this is the highest blessing."
        },
        {
            "verseNumber": len(tripitaka[2]["verses"]) + 2,
            "reference": "মেত্ত সুত্ত (মৈত্রী ভাবনা সূত্র)",
            "textPrimary": "सुखिनो वा खेमिनो होन्तु सब्बे सत्ता भवन्तु सुखितत्ता ॥",
            "textBangla": "জগতের দৃশ্য-অদৃশ্য, ক্ষুদ্র-বৃহৎ সকল প্রাণী সুখী হোক, নিরাপদ হোক, শান্তিময় হোক।",
            "textEnglish": "May all beings be happy and secure, may their hearts be wholesome."
        }
    ])

    for b in tripitaka:
        b["verseCount"] = len(b["verses"])

    with open(path, "w", encoding="utf-8") as f:
        json.dump(tripitaka, f, ensure_ascii=False, indent=2)
    print("Tripitaka updated.")

def expand_talmud():
    path = os.path.join(BASE_DIR, "talmud/talmud_orders.json")
    with open(path, "r", encoding="utf-8") as f:
        talmud = json.load(f)

    # Order 3: Nezikin (Pirkei Avot)
    talmud[3]["verses"].extend([
        {
            "verseNumber": len(talmud[3]["verses"]) + 1,
            "reference": "পিরকেই আবোত ১:১৪ (হিল্লেলের অমর বাণী)",
            "textPrimary": "אִם אֵין אֲנִי לִי, מִי לִי? וּכְשֶׁאֲנִי לְעַצְמִי, מָה אֲנִי? וְאִם לֹא עַכְשָׁיו, אֵימָתָי?",
            "textBangla": "হিল্লেল বলতেন: আমি যদি নিজের জন্য না দাঁড়াই, তবে আমার জন্য কে দাঁড়াবে? আর আমি যদি কেবল নিজের স্বার্থেই বেঁচে থাকি, তবে আমি কে? এবং এখনই যদি সৎকাজ না করি, তবে কখন করব?",
            "textEnglish": "If I am not for myself, who will be for me? But if I am only for myself, what am I? And if not now, when?"
        },
        {
            "verseNumber": len(talmud[3]["verses"]) + 2,
            "reference": "পিরকেই আবোত ২:৪ (প্রতিবেশীর স্থান)",
            "textPrimary": "אַל תָּדִין אֶת חֲבֵרְךָ עַד שֶׁתַּגִּיעַ לִמְקוֹמוֹ",
            "textBangla": "কখনও তোমার প্রতিবেশীকে বা সঙ্গীকে বিচার করো না, যতক্ষণ না তুমি নিজে তার পরিস্থিতিতে পৌঁছেছ।",
            "textEnglish": "Do not judge your fellow man until you have reached his place."
        },
        {
            "verseNumber": len(talmud[3]["verses"]) + 3,
            "reference": "স্যানহেড্রিন ৩৭ক (একটি প্রাণের মূল্য)",
            "textPrimary": "כָּל הַמְקַיֵּם נֶפֶשׁ אַחַת, מַעֲלֶה עָלָיו הַכָּתוּב כְּאִלּוּ קִיֵּם עוֹלָם מָלֵא",
            "textBangla": "যে ব্যক্তি একটি মানব জীবন রক্ষা করে, সে যেন সমগ্র বিশ্বব্রহ্মাণ্ডকে রক্ষা করল; আর যে একজন নিরীহ মানুষকে হত্যা করে, সে যেন সমগ্র বিশ্বকে ধ্বংস করল।",
            "textEnglish": "Whoever saves a single life, it is considered as if he saved an entire world; and whoever destroys a single life, it is as if he destroyed an entire world."
        },
        {
            "verseNumber": len(talmud[3]["verses"]) + 4,
            "reference": "পিরকেই আবোত ১:১৮ (শান্তির স্তম্ভ)",
            "textPrimary": "עַל שְׁלֹשָׁה דְבָרִים הָעוֹלָם עוֹמֵד: עַל הַדִּין, וְעַל הָאֱמֶת, וְעַל הַשָּׁלוֹם",
            "textBangla": "তিনটি ভিত্তির ওপর এই পৃথিবী টিকে রয়েছে: ন্যায়বিচার, সত্য এবং শান্তি।",
            "textEnglish": "On three things the world stands: on justice, on truth, and on peace."
        }
    ])

    for b in talmud:
        b["verseCount"] = len(b["verses"])

    with open(path, "w", encoding="utf-8") as f:
        json.dump(talmud, f, ensure_ascii=False, indent=2)
    print("Talmud updated.")

expand_torah()
expand_zabur()
expand_injeel()
expand_bedh()
expand_tripitaka()
expand_talmud()
print("All scriptures expanded successfully!")
