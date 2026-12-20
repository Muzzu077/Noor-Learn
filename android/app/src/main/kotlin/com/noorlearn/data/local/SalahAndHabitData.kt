package com.noorlearn.data.local

import com.noorlearn.domain.model.AppLanguage

data class WorshipStep(
    val stepNumber: Int,
    val titleEn: String,
    val instructionEn: String,
    val arabic: String = "",
    val transliteration: String = "",
    val meaningEn: String = "",
    val tipEn: String = ""
)

val WUDU_STEPS: List<WorshipStep> = listOf(
    WorshipStep(
        stepNumber = 1,
        titleEn = "Intention (Niyyah) & Bismillah",
        instructionEn = "Silently intend to purify yourself for Allah, then say Bismillah.",
        arabic = "بِسْمِ اللَّهِ",
        transliteration = "Bismillah",
        meaningEn = "In the name of Allah.",
        tipEn = "Intention lives in the heart — there is no special loud formula required."
    ),
    WorshipStep(
        stepNumber = 2,
        titleEn = "Wash Both Hands (3×)",
        instructionEn = "Wash both hands up to the wrists three times, cleaning between the fingers."
    ),
    WorshipStep(
        stepNumber = 3,
        titleEn = "Rinse Mouth & Nose (3×)",
        instructionEn = "Swirl water gently in your mouth (3×), then sniff a little water into your nostrils and blow out (3×).",
        tipEn = "Feels refreshing and resets your senses before standing in front of Allah."
    ),
    WorshipStep(
        stepNumber = 4,
        titleEn = "Wash the Face (3×)",
        instructionEn = "Wash your whole face from hairline to chin, and ear to ear, three times."
    ),
    WorshipStep(
        stepNumber = 5,
        titleEn = "Wash Arms to Elbows (3×)",
        instructionEn = "Wash the right arm from fingertips including the elbow (3×), then repeat with the left arm (3×)."
    ),
    WorshipStep(
        stepNumber = 6,
        titleEn = "Wipe Head & Ears (1×)",
        instructionEn = "With damp hands, wipe lightly from the front of the head to the back and forward again, then clean inside/behind ears."
    ),
    WorshipStep(
        stepNumber = 7,
        titleEn = "Wash Both Feet & Dua (3×)",
        instructionEn = "Wash the right foot including the ankle (3×), then the left foot (3×). Close with the short Shahadah Dua.",
        arabic = "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنْ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
        transliteration = "Ash-hadu an la ilaha illallahu wahdahu la sharika lah, wa ash-hadu anna Muhammadan 'abduhu wa rasuluh",
        meaningEn = "I testify there is no deity except Allah alone without partner, and Muhammad ﷺ is His servant and Messenger."
    )
)

val SALAH_TWO_RAKAH_STEPS: List<WorshipStep> = listOf(
    WorshipStep(
        stepNumber = 1,
        titleEn = "Face Qibla & Takbir",
        instructionEn = "Stand calmly facing Makkah (use the Qibla tab if unsure). Raise hands near ears and begin prayer.",
        arabic = "اللَّهُ أَكْبَرُ",
        transliteration = "Allahu Akbar",
        meaningEn = "Allah is the Greatest — leave all worries behind you.",
        tipEn = "Every time your mind drifts during prayer, quietly return to these two words."
    ),
    WorshipStep(
        stepNumber = 2,
        titleEn = "Opening Praise & Surah Al-Fatihah",
        instructionEn = "Place right hand over left on chest/upper navel. Read Sanaa softly, then Al-Fatihah + any short Surah (like Al-Ikhlas).",
        arabic = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۝ الرَّحْمَٰنِ الرَّحِيمِ ۝ مَالِكِ يَوْمِ الدِّينِ ۝ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
        transliteration = "Alhamdu lillahi Rabbil-'Alamin. Ar-Rahmanir-Rahim. Maliki yawmid-din. Iyyaka na'budu wa iyyaka nasta'in...",
        meaningEn = "All praise belongs to Allah, Lord of the worlds... You alone we worship, and You alone we ask for help.",
        tipEn = "Not memorized yet? Read gently from memory or keep a phone/sheet visible while learning — Allah sees your sincere effort."
    ),
    WorshipStep(
        stepNumber = 3,
        titleEn = "Bowing (Ruku)",
        instructionEn = "Say 'Allahu Akbar', bow with a flat back and hands on knees. Pause peacefully and say 3×:",
        arabic = "سُبْحَانَ رَبِّيَ الْعَظِيمِ",
        transliteration = "Subhana Rabbiyal-'Azim",
        meaningEn = "Glory be to my Lord, the Most Great."
    ),
    WorshipStep(
        stepNumber = 4,
        titleEn = "Rising Straight (Qawmah)",
        instructionEn = "Stand up tall and still while saying:",
        arabic = "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ • رَبَّنَا وَلَكَ الْحَمْدُ",
        transliteration = "Sami'Allahu liman hamidah. Rabbana wa lakal-hamd",
        meaningEn = "Allah hears whoever praises Him. Our Lord, all praise is Yours."
    ),
    WorshipStep(
        stepNumber = 5,
        titleEn = "Prostration (Sujud — Twice)",
        instructionEn = "Lower gently onto knees, palms, forehead & nose. Breathe calmly and whisper 3×. Whisper your personal Dua here too!",
        arabic = "سُبْحَانَ رَبِّيَ الْأَعْلَى",
        transliteration = "Subhana Rabbiyal-A'la",
        meaningEn = "Glory be to my Lord, the Most High.",
        tipEn = "Between the two prostrations, sit upright and say 'Rabbighfir li' (My Lord, forgive me)."
    ),
    WorshipStep(
        stepNumber = 6,
        titleEn = "Second Rakah",
        instructionEn = "Rise saying 'Allahu Akbar' and repeat Al-Fatihah + a short Surah, Ruku, rising, and two Sujuds."
    ),
    WorshipStep(
        stepNumber = 7,
        titleEn = "Sitting Testimony (Tashahhud)",
        instructionEn = "Remain seated peacefully after the 2nd Sujud of Rakah 2 and recite Tashahhud + Salawat upon the Prophet ﷺ.",
        arabic = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ",
        transliteration = "At-tahiyyatu lillahi was-salawatu wat-tayyibat...",
        meaningEn = "All greetings, prayers, and pure words belong to Allah..."
    ),
    WorshipStep(
        stepNumber = 8,
        titleEn = "Peace Greeting (Salam)",
        instructionEn = "Turn your head gently to the right, then to the left, closing prayer with peace:",
        arabic = "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
        transliteration = "As-salamu 'alaykum wa rahmatullah",
        meaningEn = "Peace and mercy of Allah be upon you."
    )
)

data class HabitGoalOption(
    val id: String,
    val emoji: String,
    val titleEn: String,
    val replacementEn: String
)

val HABIT_SHIELD_OPTIONS: List<HabitGoalOption> = listOf(
    HabitGoalOption("protect_eyes", "🛡", "Guard eyes & late-night scrolling", "Replace with 3 quiet verses or phone away after Isha"),
    HabitGoalOption("calm_anger", "🌊", "Pause anger & harsh words", "Take 3 slow breaths, say A'udhu billah, step back"),
    HabitGoalOption("guard_fajr", "🌅", "Protect Fajr & daily Salah", "Sleep 20 mins earlier with gentle alarm & honest Niyyah"),
    HabitGoalOption("stop_waswasah", "✨", "Stop spiraling on bad thoughts", "Whisper Istighfar once and move your body right away")
)

data class OfflineComfortFaq(
    val id: String,
    val categoryEn: String,
    val questionEn: String,
    val answerEn: String,
    val ayahOrDua: String = ""
)

val OFFLINE_HEART_FAQS: List<OfflineComfortFaq> = listOf(
    OfflineComfortFaq(
        id = "empty_feeling",
        categoryEn = "HEART & DEPRESSION",
        questionEn = "Why do I feel empty even when I try to pray?",
        answerEn = "Emotional heaviness or numbness is human — it does not mean Allah rejected you. Even the Prophet ﷺ felt moments of deep sorrow before Surah Ad-Duha was revealed. Keep showing up gently for 2 quiet minutes; feeling often returns slowly after steadiness, not before it.",
        ayahOrDua = "Ad-Duha 93:3 — \"Your Lord has not abandoned you.\""
    ),
    OfflineComfortFaq(
        id = "bad_thoughts",
        categoryEn = "BAD THOUGHTS",
        questionEn = "How do I stop unwanted bad thoughts (waswasah)?",
        answerEn = "Simply hating an intrusive thought proves your heart values good. Do not argue with it for an hour: whisper 'A'udhu billahi minash-shaytanir-rajim' once, exhale slowly, drink water, and redirect your hands to something small and real.",
        ayahOrDua = "Al-Mu'minun 23:97 — \"My Lord, protect me from whispers.\""
    ),
    OfflineComfortFaq(
        id = "missed_prayers",
        categoryEn = "RESTARTING SALAH",
        questionEn = "I missed prayers for months — can I really start again?",
        answerEn = "Yes — right now. Guilt tries to keep you waiting until you feel 'worthy,' while Allah loves the moment you turn back. Pray the very next upcoming prayer honestly, even if all five feel hard at first.",
        ayahOrDua = "Az-Zumar 39:53 — \"Do not despair of Allah's mercy.\""
    ),
    OfflineComfortFaq(
        id = "why_tests",
        categoryEn = "WHY ISLAM",
        questionEn = "Why does Allah let good people go through stress and pain?",
        answerEn = "Hardship in Islam is never proof that you are unloved; the Prophets themselves carried deep trials. Pain softens hearts, reveals what actually lasts, and draws people closer to Allah than comfort ever could. And alongside faith, seeking help from family or doctors is deeply honored.",
        ayahOrDua = "Ash-Sharh 94:5 — \"Indeed, with hardship comes ease.\""
    ),
    OfflineComfortFaq(
        id = "quit_habits",
        categoryEn = "QUIT BAD HABITS",
        questionEn = "I keep slipping back into the same habit. What should I do?",
        answerEn = "Break the 'all or nothing' trap. Every relapse gets followed by one honest Tawbah instead of giving up for weeks. Use the 60s Urgent Reset inside Sanctuary when an urge spikes and change your physical room immediately.",
        ayahOrDua = "Al-Baqarah 2:222 — \"Allah loves those who keep repenting.\""
    ),
    OfflineComfortFaq(
        id = "why_quran",
        categoryEn = "WHY QUR'AN",
        questionEn = "Why is learning the Qur'an and Arabic so important?",
        answerEn = "The Qur'an is Allah's direct speech preserved for over 1,400 years — a healing and a mercy before anything else. Even learning 50 core Arabic roots turns your prayers from silent habits into a living conversation.",
        ayahOrDua = "Al-Isra 17:82 — \"Healing and mercy for the believers.\""
    )
)

fun computeHabitCleanDays(cleanStartMs: Long, nowMs: Long = System.currentTimeMillis()): Int {
    if (cleanStartMs <= 0L || nowMs <= cleanStartMs) return 0
    return ((nowMs - cleanStartMs) / 86_400_000L).toInt().coerceAtLeast(0)
}

fun salahEncouragementFor(language: AppLanguage): String = when (language) {
    AppLanguage.TELUGU -> "ఈరోజు ఒక్క నిజాయితీ నమాజ్‌తో ప్రారంభించండి — పరిపూర్ణత మెల్లగా వస్తుంది."
    AppLanguage.HINDI -> "आज एक सच्ची नमाज़ से शुरुआत करें — सुकून और नियमितता धीरे-धीरे आती है।"
    AppLanguage.TAMIL -> "இன்று ஒரு உண்மையான தொழுகையுடன் தொடங்குங்கள் — நிலைத்தன்மை மெதுவாக வரும்."
    AppLanguage.URDU -> "آج ایک سچی نماز سے آغاز کریں — استقامت آہستہ آہستہ پیدا ہوتی ہے۔"
    AppLanguage.ENGLISH -> "Start with one honest prayer today — consistency grows gently, never by force."
}
