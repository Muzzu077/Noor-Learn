package com.noorlearn.data.local

import com.noorlearn.domain.model.AppLanguage

/**
 * Emotional / spiritual heart states captured during empathy-first onboarding
 * and via the daily "How is your heart today?" check-in on Home.
 */
enum class HeartState(
    val id: String,
    val emoji: String,
    val shortLabelEn: String,
    val titleEn: String,
    val subtitleEn: String,
    val empathyMessageEn: String,
    val breathingDhikrArabic: String,
    val breathingDhikrTranslit: String,
    val breathingDhikrMeaningEn: String,
    val ayahArabic: String,
    val ayahReference: String,
    val ayahSurahId: Int,
    val ayahNumber: Int,
    val ayahTranslationEn: String,
    val ayahHeartNoteEn: String,
    val duaArabic: String,
    val duaTranslit: String,
    val duaMeaningEn: String,
    val duaReference: String,
    val microStepTitleEn: String,
    val microStepRoute: String,
    val microStepDescEn: String,
    val reflectionPromptEn: String,
    val showSafetyNote: Boolean = false
) {
    STRESSED(
        id = "STRESSED",
        emoji = "🌊",
        shortLabelEn = "Stressed",
        titleEn = "Stressed & Overthinking",
        subtitleEn = "Mind racing, overwhelmed, tired inside",
        empathyMessageEn = "Take one slow breath. You do not have to fix your entire life in this single moment. In Islam, rest begins when the heart hands its heavy load back to Allah.",
        breathingDhikrArabic = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
        breathingDhikrTranslit = "Hasbunallahu wa ni'mal wakil",
        breathingDhikrMeaningEn = "Allah is sufficient for us, and He is the best Disposer of affairs.",
        ayahArabic = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
        ayahReference = "Ar-Ra'd 13:28",
        ayahSurahId = 13,
        ayahNumber = 28,
        ayahTranslationEn = "Unquestionably, by the remembrance of Allah hearts find rest.",
        ayahHeartNoteEn = "Notice Allah did not say hearts find rest only when problems disappear. Even while life feels loud, remembering Him anchors your chest in quiet certainty.",
        duaArabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ",
        duaTranslit = "Allahumma inni a'udhu bika minal-hammi wal-hazan, wal-'ajzi wal-kasal",
        duaMeaningEn = "O Allah, I seek refuge in You from worry and grief, from helplessness and exhaustion.",
        duaReference = "Sahih al-Bukhari 2893",
        microStepTitleEn = "Recite Tasbeeh for 60 seconds",
        microStepRoute = "tools?tab=0",
        microStepDescEn = "Slow down your breathing with SubhanAllah, Alhamdulillah, and Allahu Akbar.",
        reflectionPromptEn = "What is the heaviest worry in my mind today that I want to hand over to Allah?",
        showSafetyNote = true
    ),
    LOW_SPIRIT(
        id = "LOW_SPIRIT",
        emoji = "🌧",
        shortLabelEn = "Heavy / Sad",
        titleEn = "Sad, Heavy or Low",
        subtitleEn = "Feeling empty, discouraged, or lonely",
        empathyMessageEn = "Feeling heavy does not mean your faith is broken or that Allah left you. Even the Prophet Muhammad ﷺ went through seasons of deep grief — and Allah sent words of warmth directly to lift his heart.",
        breathingDhikrArabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
        breathingDhikrTranslit = "SubhanAllah wa bihamdihi",
        breathingDhikrMeaningEn = "Glory and praise be to Allah.",
        ayahArabic = "مَا وَدَّعَكَ رَبُّكَ وَمَا قَلَىٰ • وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ",
        ayahReference = "Ad-Duha 93:3, 5",
        ayahSurahId = 93,
        ayahNumber = 3,
        ayahTranslationEn = "Your Lord has not abandoned you, nor has He hated you. And your Lord is going to give you, and you will be satisfied.",
        ayahHeartNoteEn = "Surah Ad-Duha was revealed after a quiet pause made the Prophet ﷺ worry he was forgotten. Allah gently reminded him: morning always returns after a long night.",
        duaArabic = "لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
        duaTranslit = "La ilaha illa anta subhanaka inni kuntu minaz-zalimin",
        duaMeaningEn = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
        duaReference = "Al-Anbiya 21:87 (Dua of Yunus)",
        microStepTitleEn = "Read Surah Ad-Duha (11 short verses)",
        microStepRoute = "ayah_reader/93/Ad-Duha?ayah=1",
        microStepDescEn = "Listen gently with translation to feel Allah's reassurance.",
        reflectionPromptEn = "Name one small mercy or moment of relief Allah has given me before, even on a hard day.",
        showSafetyNote = true
    ),
    FIGHTING_HABITS(
        id = "FIGHTING_HABITS",
        emoji = "🛡",
        shortLabelEn = "Bad Habits",
        titleEn = "Bad Habits & Intrusive Thoughts",
        subtitleEn = "Wanting to quit sins, guilt, or waswasah",
        empathyMessageEn = "Shame wants you to quit trying and hide from Allah. Mercy invites you to come right back. Every time you resist or ask forgiveness, you are rewiring your heart toward light.",
        breathingDhikrArabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
        breathingDhikrTranslit = "Astaghfirullah al-'Azim wa atubu ilayh",
        breathingDhikrMeaningEn = "I seek forgiveness from Allah the Magnificent, and I turn back to Him.",
        ayahArabic = "لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا",
        ayahReference = "Az-Zumar 39:53",
        ayahSurahId = 39,
        ayahNumber = 53,
        ayahTranslationEn = "Do not despair of the mercy of Allah. Indeed, Allah forgives all sins.",
        ayahHeartNoteEn = "Notice who Allah addresses in this verse: 'those who have transgressed against themselves.' Even after repeated slips, His door is still open wider than your guilt.",
        duaArabic = "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ • رَبِّ أَعُوذُ بِكَ مِنْ هَمَزَاتِ الشَّيَاطِينِ",
        duaTranslit = "A'udhu billahi minash-shaytanir-rajim. Rabbi a'udhu bika min hamazatish-shayatin",
        duaMeaningEn = "I seek refuge with Allah from the accursed devil. My Lord, protect me from whispers that disturb my mind.",
        duaReference = "Al-Mu'minun 23:97",
        microStepTitleEn = "Read 'Mercy Over Guilt' (2 mins)",
        microStepRoute = "faith_foundations",
        microStepDescEn = "Understand how Allah transforms slips into sincere growth instead of despair.",
        reflectionPromptEn = "What trigger led to this thought or habit, and what tiny positive step can I replace it with next time?",
        showSafetyNote = true
    ),
    DISTANT(
        id = "DISTANT",
        emoji = "🌙",
        shortLabelEn = "Distant",
        titleEn = "Feeling Distant from Allah",
        subtitleEn = "Wanting to restart prayer & rebuild closeness",
        empathyMessageEn = "The very fact that you miss Allah proves your heart is alive. You do not need to become perfect before praying again — start with one honest whisper right where you are.",
        breathingDhikrArabic = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ",
        breathingDhikrTranslit = "Ya Hayyu Ya Qayyum bi-rahmatika astaghith",
        breathingDhikrMeaningEn = "O Ever-Living, O Sustainer, in Your mercy I seek help.",
        ayahArabic = "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ",
        ayahReference = "Al-Baqarah 2:186",
        ayahSurahId = 2,
        ayahNumber = 186,
        ayahTranslationEn = "And when My servants ask you concerning Me — indeed I am near. I respond to the call of the one who calls upon Me.",
        ayahHeartNoteEn = "Allah did not put a middleman in this verse. He answered directly: 'I am near.' One sincere prayer or Dua today starts closing the distance.",
        duaArabic = "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",
        duaTranslit = "Allahumma a'inni 'ala dhikrika wa shukrika wa husni 'ibadatik",
        duaMeaningEn = "O Allah, help me to remember You, be grateful to You, and worship You beautifully.",
        duaReference = "Sunan Abi Dawud 1522",
        microStepTitleEn = "Open Surah Al-Fatihah with meaning",
        microStepRoute = "ayah_reader/1/Al-Fatihah?ayah=1",
        microStepDescEn = "Reconnect with the 7-verse conversation spoken inside every single prayer.",
        reflectionPromptEn = "Which one daily prayer feels easiest for me to anchor honestly starting today?"
    ),
    SEEKING_WHY(
        id = "SEEKING_WHY",
        emoji = "✨",
        shortLabelEn = "Why Islam",
        titleEn = "Searching for Purpose & Why Islam",
        subtitleEn = "Exploring Allah, the Qur'an, and meaning",
        empathyMessageEn = "Asking 'why' is a sign of a sincere mind, not weak faith. Welcome — take your time exploring who Allah is, why Islam brings clarity, and why the Qur'an has comforted millions across centuries.",
        breathingDhikrArabic = "رَّبِّ زِدْنِي عِلْمًا",
        breathingDhikrTranslit = "Rabbi zidni 'ilma",
        breathingDhikrMeaningEn = "My Lord, increase me in beneficial knowledge.",
        ayahArabic = "وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِّلْمُؤْمِنِينَ",
        ayahReference = "Al-Isra 17:82",
        ayahSurahId = 17,
        ayahNumber = 82,
        ayahTranslationEn = "And We send down of the Qur'an that which is healing and mercy for the believers.",
        ayahHeartNoteEn = "Before the Qur'an is a book of rules, Allah calls it a healing and a mercy for confused, searching, and tired hearts.",
        duaArabic = "اللَّهُمَّ انْفَعْنِي بِمَا عَلَّمْتَنِي وَعَلِّمْنِي مَا يَنْفَعُنِي وَزِدْنِي عِلْمًا",
        duaTranslit = "Allahumman-fa'ni bima 'allamtani wa 'allimni ma yanfa'uni wa zidni 'ilma",
        duaMeaningEn = "O Allah, benefit me with what You teach me, teach me what benefits me, and increase me in knowledge.",
        duaReference = "Ibn Majah 251",
        microStepTitleEn = "Explore 'Why Islam & Qur'an'",
        microStepRoute = "faith_foundations",
        microStepDescEn = "Read 5 clear, heartfelt guides on Allah, the Qur'an, and inner peace.",
        reflectionPromptEn = "What is the biggest question in my heart about Islam, Allah, or life's purpose?"
    ),
    PEACEFUL(
        id = "PEACEFUL",
        emoji = "🌿",
        shortLabelEn = "Peaceful",
        titleEn = "Grateful & Ready to Learn",
        subtitleEn = "Deepening Arabic, Qur'an & steady habits",
        empathyMessageEn = "Alhamdulillah for a calm heart today. Quiet seasons are the best time to plant strong roots in Arabic, Qur'an understanding, and gentle gratitude.",
        breathingDhikrArabic = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
        breathingDhikrTranslit = "Alhamdulillahi Rabbil-'Alamin",
        breathingDhikrMeaningEn = "All praise and gratitude belong to Allah, Lord of all worlds.",
        ayahArabic = "لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
        ayahReference = "Ibrahim 14:7",
        ayahSurahId = 14,
        ayahNumber = 7,
        ayahTranslationEn = "If you are grateful, I will surely increase you in favor.",
        ayahHeartNoteEn = "Gratitude turns ordinary days into spiritual closeness and opens doors to deeper clarity and peace.",
        duaArabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
        duaTranslit = "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar",
        duaMeaningEn = "Our Lord, grant us good in this world and good in the Hereafter, and protect us from the Fire.",
        duaReference = "Al-Baqarah 2:201",
        microStepTitleEn = "Learn 1 Qur'anic Arabic Lesson",
        microStepRoute = "qaida",
        microStepDescEn = "Spend a few calm minutes building Arabic recognition and root vocabulary.",
        reflectionPromptEn = "What three blessings today make me whisper Alhamdulillah?"
    );

    companion object {
        fun fromId(id: String?): HeartState =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: STRESSED
    }
}

data class StruggleOption(
    val id: String,
    val emoji: String,
    val labelEn: String,
    val subtitleEn: String
)

val ONBOARDING_STRUGGLE_OPTIONS: List<StruggleOption> = listOf(
    StruggleOption("anxiety_stress", "🌊", "Calm stress & overthinking", "Find quiet relief rooted in Qur'an & Dhikr"),
    StruggleOption("sadness_hope", "🌧", "Lift sadness & find hope", "Comfort for heavy or lonely days"),
    StruggleOption("bad_habits", "🛡", "Quit bad habits & intrusive thoughts", "Replace guilt loops with Istighfar & mercy"),
    StruggleOption("prayer_restart", "🕌", "Start or stay steady in Salah", "Gentle zero-shame daily prayer steps"),
    StruggleOption("why_islam", "✨", "Understand why Islam & Qur'an matter", "Clear answers on purpose, Allah & peace"),
    StruggleOption("learn_arabic", "📖", "Read Arabic & understand the Qur'an", "Qaida letters, audio & everyday Qur'anic roots")
)

data class FaithBaselineOption(
    val id: String,
    val labelEn: String,
    val subtitleEn: String,
    val legacyLevel: String
)

val ONBOARDING_BASELINE_OPTIONS: List<FaithBaselineOption> = listOf(
    FaithBaselineOption("new_or_exploring", "New to Islam / Exploring", "Start gently with why Islam & Allah matter", "Beginner"),
    FaithBaselineOption("restarting", "Restarting from zero (no shame)", "Slow, comforting pace for prayer & Arabic", "Beginner"),
    FaithBaselineOption("building_prayer", "Know basics, want real meaning", "Understand verses & build daily steadiness", "Intermediate"),
    FaithBaselineOption("deepening_quran", "Can read, want deeper connection", "Master roots, Tajweed & heart reflection", "Advanced")
)

data class FoundationLessonCard(
    val headingEn: String,
    val bodyEn: String
)

data class FoundationTopic(
    val id: String,
    val badgeEn: String,
    val titleEn: String,
    val readTimeEn: String,
    val summaryEn: String,
    val ayahArabic: String,
    val ayahReference: String,
    val ayahTranslationEn: String,
    val cards: List<FoundationLessonCard>,
    val takeawayEn: String,
    val nextRoute: String,
    val nextLabelEn: String
)

val FAITH_FOUNDATION_TOPICS: List<FoundationTopic> = listOf(
    FoundationTopic(
        id = "who_is_allah",
        badgeEn = "CHAPTER 1 • TAWHID",
        titleEn = "Who Is Allah & Why You Are Never Alone",
        readTimeEn = "3 min",
        summaryEn = "Meet your Creator as He describes Himself — infinitely merciful, close, and listening directly to you.",
        ayahArabic = "وَنَحْنُ أَقْرَبُ إِلَيْهِ مِنْ حَبْلِ الْوَرِيدِ",
        ayahReference = "Qaf 50:16",
        ayahTranslationEn = "And We are closer to him than his jugular vein.",
        cards = listOf(
            FoundationLessonCard(
                headingEn = "Not a distant stranger",
                bodyEn = "Many people carry stress thinking God is angry, far away, or only watching for mistakes. The Qur'an begins 113 chapters not with anger, but with two names of love: Ar-Rahman (Entirely Merciful) and Ar-Rahim (Especially Merciful)."
            ),
            FoundationLessonCard(
                headingEn = "No middleman needed",
                bodyEn = "You do not need perfect Arabic, a scholar present, or a spotless past to speak to Allah. Your quietest tear or whisper at 2 AM reaches the Throne immediately."
            ),
            FoundationLessonCard(
                headingEn = "You were created with purpose",
                bodyEn = "Your existence is not an accident or a meaningless race. Allah fashioned your soul to know Him, love what is good, and find lasting rest beyond temporary praise or possessions."
            )
        ),
        takeawayEn = "Tonight, speak to Allah for 30 seconds in your own language — exactly as you feel.",
        nextRoute = "heart_sanctuary/DISTANT",
        nextLabelEn = "Open Nearness Remedy"
    ),
    FoundationTopic(
        id = "why_islam",
        badgeEn = "CHAPTER 2 • PURPOSE",
        titleEn = "What Is Islam & Why It Brings Clarity",
        readTimeEn = "3 min",
        summaryEn = "Islam literally means peace found through trusting One Wise Creator instead of exhausting yourself trying to control everything.",
        ayahArabic = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
        ayahReference = "Al-Baqarah 2:286",
        ayahTranslationEn = "Allah does not burden a soul beyond what it can bear.",
        cards = listOf(
            FoundationLessonCard(
                headingEn = "Freedom from pleasing everyone",
                bodyEn = "Modern burnout comes from chasing approval, money, and endless comparison. Islam centers your heart around One Master — freeing you from exhausting noise."
            ),
            FoundationLessonCard(
                headingEn = "Balance of mind, body & soul",
                bodyEn = "Islam does not reject normal human feelings, rest, or health. It pairs prayer with gratitude, charity, honesty, kindness to parents, and practical care for your body and mind."
            ),
            FoundationLessonCard(
                headingEn = "Built for real humans",
                bodyEn = "Growth in Islam is step-by-step. The Prophet ﷺ taught that Allah loves small, steady deeds over sudden perfection that burns you out."
            )
        ),
        takeawayEn = "Pick one tiny honest deed today — not ten — and offer it calmly to Allah.",
        nextRoute = "daily_journey",
        nextLabelEn = "View Daily Rhythm"
    ),
    FoundationTopic(
        id = "why_quran",
        badgeEn = "CHAPTER 3 • REVELATION",
        titleEn = "Why the Qur'an Is Important & Heals Hearts",
        readTimeEn = "4 min",
        summaryEn = "Why millions turn to the Qur'an in grief, anxiety, and confusion — and why learning even a few Arabic words unlocks a lifelong conversation.",
        ayahArabic = "وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِّلْمُؤْمِنِينَ",
        ayahReference = "Al-Isra 17:82",
        ayahTranslationEn = "And We send down of the Qur'an that which is healing and mercy for the believers.",
        cards = listOf(
            FoundationLessonCard(
                headingEn = "A preserved, living message",
                bodyEn = "Over 1,400 years later, the Qur'an remains word-for-word in its original Arabic across the globe. It is the same comfort recited by generations of hearts facing hardship."
            ),
            FoundationLessonCard(
                headingEn = "It names your exact pain",
                bodyEn = "Prophet Ya'qub cried until his eyes turned white from grief. Prophet Yunus felt crushed in darkness. Prophet Muhammad ﷺ felt lonely and exhausted. Allah preserved their pain to show you suffering does not cancel faith."
            ),
            FoundationLessonCard(
                headingEn = "Why learning Arabic changes everything",
                bodyEn = "When you recognize even 50 high-frequency Arabic roots, prayer stops feeling like memorized sound and starts feeling like Allah speaking directly to your heart."
            )
        ),
        takeawayEn = "Read or listen to just 3 verses of Surah Ad-Duha or Al-Fatihah with meaning today.",
        nextRoute = "ayah_reader/93/Ad-Duha?ayah=1",
        nextLabelEn = "Read Surah Ad-Duha"
    ),
    FoundationTopic(
        id = "mercy_over_guilt",
        badgeEn = "CHAPTER 4 • HEALING GUILT",
        titleEn = "Mercy Over Guilt: Breaking Bad Habits & Waswasah",
        readTimeEn = "3 min",
        summaryEn = "Understand the difference between healthy remorse and toxic despair — and how Tawbah resets your mind.",
        ayahArabic = "إِنَّ اللَّهَ يُحِبُّ التَّوَّابِينَ",
        ayahReference = "Al-Baqarah 2:222",
        ayahTranslationEn = "Indeed, Allah loves those who constantly return in repentance.",
        cards = listOf(
            FoundationLessonCard(
                headingEn = "Bad thoughts are not sins",
                bodyEn = "Intrusive unwanted thoughts (waswasah) frighten sincere hearts. In Islam, simply hating an intrusive thought and refusing to act on it is a sign of living faith — not hypocrisy."
            ),
            FoundationLessonCard(
                headingEn = "Guilt that traps vs mercy that heals",
                bodyEn = "Shaytan whispers: 'You slipped again, so stop praying.' Allah says: 'Come back as many times as you fall.' Progress is measured by returning, never by pretending you never stumbled."
            ),
            FoundationLessonCard(
                headingEn = "Replace, don't just fight",
                bodyEn = "When an urge hits, pause for 60 seconds, say A'udhu billah, drink water, stand up, or recite 10 gentle Istighfar. Action breaks the automatic loop."
            )
        ),
        takeawayEn = "Whenever you stumble, say 'Astaghfirullah' once calmly and step right back into light.",
        nextRoute = "heart_sanctuary/FIGHTING_HABITS",
        nextLabelEn = "Try 60s Reset Session"
    ),
    FoundationTopic(
        id = "why_salah",
        badgeEn = "CHAPTER 5 • PRAYER",
        titleEn = "Why Salah Quiets a Scattered Mind",
        readTimeEn = "3 min",
        summaryEn = "Prayer is not a chore Allah needs from you — it is five breathing anchors He gifted your nervous system and soul.",
        ayahArabic = "فَاذْكُرُونِي أَذْكُرْكُمْ",
        ayahReference = "Al-Baqarah 2:152",
        ayahTranslationEn = "So remember Me; I will remember you.",
        cards = listOf(
            FoundationLessonCard(
                headingEn = "Five intentional pauses",
                bodyEn = "Work, social media, and stress pull the mind outward all day. Standing in Salah forces you to step back, breathe, lower your shoulders, and put your forehead on the quiet earth."
            ),
            FoundationLessonCard(
                headingEn = "Start where you actually are",
                bodyEn = "If five daily prayers feel intimidating right now, do not wait for 'someday.' Pray one sincere Fard prayer today, learn Al-Fatihah's meaning, and build upward steadily."
            ),
            FoundationLessonCard(
                headingEn = "Sujud is where burdens drop",
                bodyEn = "In prostration you are closest to Allah. Whisper the exact things weighing on your chest — nobody else has to hear them."
            )
        ),
        takeawayEn = "Check the next prayer time on Home and gift yourself 3 quiet minutes for it.",
        nextRoute = "ayah_reader/1/Al-Fatihah?ayah=1",
        nextLabelEn = "Read Al-Fatihah"
    )
)

data class HealingNameOfAllah(
    val id: String,
    val arabic: String,
    val transliteration: String,
    val meaningEn: String,
    val whenToCallEn: String,
    val heartTag: String // STRESSED | LOW_SPIRIT | FIGHTING_HABITS | DISTANT | SEEKING_WHY
)

val HEALING_NAMES_OF_ALLAH: List<HealingNameOfAllah> = listOf(
    HealingNameOfAllah("ar_rahman", "الرَّحْمَٰنُ", "Ar-Rahman", "The Entirely Merciful", "When you feel undeserving, exhausted, or afraid to turn back.", "LOW_SPIRIT"),
    HealingNameOfAllah("as_salam", "السَّلَامُ", "As-Salam", "The Source of Peace", "When anxiety, racing thoughts, or panic take over your chest.", "STRESSED"),
    HealingNameOfAllah("al_jabbar", "الْجَبَّارُ", "Al-Jabbar", "The Mender of Broken Hearts", "When grief, heartbreak, or loneliness feels heavier than you can carry.", "LOW_SPIRIT"),
    HealingNameOfAllah("al_ghaffar", "الْغَفَّارُ", "Al-Ghaffar", "The Constantly Forgiving", "When guilt over past mistakes or repeated habits keeps pulling you down.", "FIGHTING_HABITS"),
    HealingNameOfAllah("al_latif", "اللَّطِيفُ", "Al-Latif", "The Subtle & Gentle", "When you cannot see a way out and need Allah's quiet kindness to unfold.", "STRESSED"),
    HealingNameOfAllah("al_wadud", "الْوَدُودُ", "Al-Wadud", "The Most Loving", "When you feel unloved, isolated, or forgotten by people around you.", "LOW_SPIRIT"),
    HealingNameOfAllah("al_wakil", "الْوَكِيلُ", "Al-Wakil", "The Trustee & Disposer of Affairs", "When overthinking the future drains all your energy.", "STRESSED"),
    HealingNameOfAllah("al_qarib", "الْقَرِيبُ", "Al-Qarib", "The Ever-Near", "When Iman feels low and Allah seems distant from your daily life.", "DISTANT"),
    HealingNameOfAllah("at_tawwab", "التَّوَّابُ", "At-Tawwab", "The Acceptor of Repentance", "Every single time you slip and want a clean, shame-free fresh start.", "FIGHTING_HABITS"),
    HealingNameOfAllah("al_hadi", "الْهَادِي", "Al-Hadi", "The Guide", "When you feel confused about purpose, Islam, or your next life step.", "SEEKING_WHY"),
    HealingNameOfAllah("ash_shafi", "الشَّافِي", "Ash-Shafi", "The Healer", "When your heart, mind, or body needs gentle restoration.", "LOW_SPIRIT"),
    HealingNameOfAllah("al_mumin", "الْمُؤْمِنُ", "Al-Mu'min", "The Granter of Security", "When intrusive thoughts, fear, or insecurity disturb your rest.", "FIGHTING_HABITS")
)

data class PersonalizedPlanStep(
    val titleEn: String,
    val subtitleEn: String,
    val durationLabel: String,
    val route: String
)

data class PersonalizedPlanSummary(
    val planTitleEn: String,
    val empathyLineEn: String,
    val legacyGoal: String,
    val legacyLevel: String,
    val steps: List<PersonalizedPlanStep>
)

/**
 * Deterministically maps empathy onboarding selections to a compassionate,
 * actionable daily Path of Light and keeps backward compatibility with legacy goal/level prefs.
 */
fun buildPersonalizedPlan(
    heartState: HeartState,
    struggleTags: Set<String>,
    faithBaselineId: String,
    commitment: String
): PersonalizedPlanSummary {
    val baseline = ONBOARDING_BASELINE_OPTIONS.firstOrNull { it.id == faithBaselineId }
        ?: ONBOARDING_BASELINE_OPTIONS[1]

    val planTitle = when (heartState) {
        HeartState.STRESSED -> "Your Calm & Clarity Path"
        HeartState.LOW_SPIRIT -> "Your Hope & Healing Path"
        HeartState.FIGHTING_HABITS -> "Your Clean-Heart & Mercy Path"
        HeartState.DISTANT -> "Your Gentle Return Path"
        HeartState.SEEKING_WHY -> "Your Purpose & Discovery Path"
        HeartState.PEACEFUL -> "Your Steady Arabic & Iman Path"
    }

    val steps = mutableListOf<PersonalizedPlanStep>()
    steps += PersonalizedPlanStep(
        titleEn = "Heart Sanctuary: ${heartState.shortLabelEn}",
        subtitleEn = "60s breathing dhikr + ${heartState.ayahReference}",
        durationLabel = "2 min",
        route = "heart_sanctuary/${heartState.id}"
    )

    if ("why_islam" in struggleTags || faithBaselineId == "new_or_exploring" || heartState == HeartState.SEEKING_WHY) {
        steps += PersonalizedPlanStep(
            titleEn = "Why Islam & Why the Qur'an",
            subtitleEn = "5 gentle stories + 12 healing Names of Allah",
            durationLabel = "3 min",
            route = "faith_foundations"
        )
    } else if ("prayer_restart" in struggleTags || heartState == HeartState.DISTANT) {
        steps += PersonalizedPlanStep(
            titleEn = "Surah Al-Fatihah With Meaning",
            subtitleEn = "Reconnect with the heart of every prayer",
            durationLabel = "2 min",
            route = "ayah_reader/1/Al-Fatihah?ayah=1"
        )
    } else {
        steps += PersonalizedPlanStep(
            titleEn = "Mercy Over Guilt & Foundations",
            subtitleEn = "Ground your heart in Allah's Names & promises",
            durationLabel = "3 min",
            route = "faith_foundations"
        )
    }

    if ("learn_arabic" in struggleTags || baseline.legacyLevel == "Beginner") {
        steps += PersonalizedPlanStep(
            titleEn = "Gentle Arabic Step (Qaida / Words)",
            subtitleEn = "Audio letters & root meanings at your pace",
            durationLabel = if (commitment.contains("15")) "10 min" else "3 min",
            route = "qaida"
        )
    } else {
        steps += PersonalizedPlanStep(
            titleEn = "Word & Root Builder",
            subtitleEn = "Understand high-frequency Qur'anic words",
            durationLabel = if (commitment.contains("15")) "8 min" else "3 min",
            route = "vocabulary_builder"
        )
    }

    val legacyGoal = when {
        "learn_arabic" in struggleTags -> "Learning Arabic Alphabet"
        "prayer_restart" in struggleTags -> "Reading Qur'an"
        heartState == HeartState.STRESSED || heartState == HeartState.LOW_SPIRIT || heartState == HeartState.FIGHTING_HABITS -> "Daily Duas"
        else -> "Reading Qur'an"
    }

    return PersonalizedPlanSummary(
        planTitleEn = planTitle,
        empathyLineEn = heartState.empathyMessageEn,
        legacyGoal = legacyGoal,
        legacyLevel = baseline.legacyLevel,
        steps = steps
    )
}

fun safetySupportMessage(language: AppLanguage): String = when (language) {
    AppLanguage.TELUGU -> "ఈ ఆధ్యాత్మిక ఓదార్పు మీ మనస్సుకు సహాయపడుతుంది, కానీ వైద్య సలహాకు ప్రత్యామ్నాయం కాదు. తీవ్రమైన నిరాశ లేదా ఒత్తిడి అనిపిస్తే దయచేసి కుటుంబ సభ్యులను, వైద్యులను లేదా 24/7 ఉచిత Tele-MANAS హెల్ప్‌లైన్ 14416 ను సంప్రదించండి."
    AppLanguage.HINDI -> "यह आध्यात्मिक सुकून आपका साथ देने के लिए है, मेडिकल इलाज का विकल्प नहीं। अगर तनाव या उदासी बहुत गहरी हो, तो कृपया किसी अपने, डॉक्टर या 24/7 नि:शुल्क Tele-MANAS हेल्पलाइन 14416 से बात करें।"
    AppLanguage.TAMIL -> "இந்த ஆன்மீக ஆறுதல் மன அமைதிக்கானது, மருத்துவ ஆலோசனைக்கு மாற்று அல்ல. மன அழுத்தம் அல்லது சோகம் அதிகமாக இருந்தால், நம்பிக்கையானவர்கள், மருத்துவர் அல்லது 24/7 இலவச Tele-MANAS 14416 எண்ணைத் தொடர்பு கொள்ளுங்கள்."
    AppLanguage.URDU -> "یہ روحانی سہارا آپ کے دل کی تسلی کے لیے ہے، طبی علاج کا متبادل نہیں۔ اگر اداسی یا پریشانی بہت زیادہ ہو تو براہ کرم کسی قریبی فرد، ڈاکٹر یا 24/7 مفت Tele-MANAS ہیلپ لائن 14416 سے رابطہ کریں۔"
    AppLanguage.ENGLISH -> "Spiritual comfort walks alongside real care — it never replaces medical support. If heaviness or distress feels overwhelming, please speak with someone you trust, a doctor, or India's free 24/7 Tele-MANAS helpline at 14416."
}
