package com.noorlearn.data.local

import com.noorlearn.domain.model.AppLanguage

/**
 * Full regional translations (`te`, `hi`, `ta`, `ur`) for Privacy Policy, Permissions,
 * AI Disclaimer, Terms of Use, and offline calculation notes inside `LegalScreen`.
 */
object LegalContentTranslations {

    fun privacySections(language: AppLanguage): List<Pair<String, String>> = when (language) {
        AppLanguage.TELUGU -> listOf(
            "1. మేము సేకరించే సమాచారం" to "మీరు Google లేదా ఈమెయిల్ ద్వారా ఖాతా తెరిచినప్పుడు, మీ పేరు, అభ్యాస ప్రాధాన్యతలు, బుక్‌మార్క్‌లు, ఆత్మపరిశీలన నోట్‌లు మరియు పారాయణ ప్రగతిని సింక్ చేయడానికి మాత్రమే నిల్వ చేస్తాము. అతిథిగా వాడితే మీ డేటా పూర్తిగా మీ ఫోన్‌లోనే ఉంటుంది.",
            "2. అనుమతులు & పరికర గోప్యత" to "• మైక్రోఫోన్ (RECORD_AUDIO): మీరు 'పారాయణం' నొక్కినప్పుడు మాత్రమే రియల్-టైమ్ ఫీడ్‌బ్యాక్ కోసం ఉపయోగిస్తాము. ఆడియోను ఎవరికీ విక్రయించము.\n• లోకేషన్: కిబ్లా దిశ మరియు స్థానిక నమాజ్ సమయాలను మీ ఫోన్‌లోనే లెక్కించడానికి మాత్రమే వాడతాము.\n• నోటిఫికేషన్లు & అలారాలు: ఖురాన్, మనశ్శాంతి, నమాజ్ మరియు అప్‌డేట్ రిమైండర్ల కోసం మాత్రమే.",
            "3. AI సహచరుడు & డేటా భద్రత" to "మీరు AI సహచరుడికి పంపే ప్రశ్నలు ఎన్క్రిప్ట్ చేసిన HTTPS ద్వారా మాత్రమే వెళ్తాయి. మేము వ్యక్తిగత డేటాను విక్రయించము మరియు ప్రకటనల ట్రాకర్లను ఉపయోగించము.",
            "4. ఖాతా & డేటా తొలగింపు" to "ప్రొఫైల్ → ఖాతా తొలగించు ద్వారా మీ ప్రొఫైల్, బుక్‌మార్క్‌లు, నోట్‌లు, పారాయణ లాగ్‌లు మరియు టోకెన్లను ఎప్పుడైనా శాశ్వతంగా తొలగించవచ్చు."
        )
        AppLanguage.HINDI -> listOf(
            "1. हम कौन-सी जानकारी सहेजते हैं" to "जब आप ईमेल या Google से अकाउंट बनाते हैं, तो हम केवल आपका नाम, पसंद, बुकमार्क, जर्नल नोट्स और तिलावत प्रगति सिंक करने के लिए सहेजते हैं। अतिथि मोड में सब डेटा आपके फ़ोन में ही रहता है।",
            "2. अनुमतियाँ और गोपनीयता" to "• माइक्रोफ़ोन (RECORD_AUDIO): केवल 'तिलावत' दबाने पर रीयल-टाइम फ़ीडबैक के लिए। ऑडियो बेचा या शेयर नहीं किया जाता।\n• लोकेशन: केवल फ़ोन पर क़िबला दिशा और नमाज़ के समय निकालने के लिए।\n• नोटिफ़िकेशन व अलार्म: क़ुरआन, दिल, नमाज़ और ऐप अपडेट रिमाइंडर के लिए।",
            "3. AI साथी और सुरक्षा" to "आपके प्रश्न सुरक्षित HTTPS के ज़रिए भेजे जाते हैं। हम निजी डेटा नहीं बेचते और न ही विज्ञापन ट्रैकर रखते हैं।",
            "4. अकाउंट और डेटा हटाना" to "आप प्रोफ़ाइल → अकाउंट हटाएं से किसी भी समय अपना सारा क्लाउड और स्थानीय डेटा स्थायी रूप से हटा सकते हैं।"
        )
        AppLanguage.TAMIL -> listOf(
            "1. நாங்கள் சேகரிக்கும் தகவல்கள்" to "Google அல்லது மின்னஞ்சல் மூலம் உள்நுழையும்போது மட்டுமே பெயர், விருப்பங்கள், புக்மார்க்குகள், குறிப்புகள் மற்றும் ஓதுதல் முன்னேற்றம் ஒத்திசைக்கப்படும். விருந்தினர் முறையில் தரவு உங்கள் சாதனத்திலேயே இருக்கும்.",
            "2. அனுமதிகள் & தனியுரிமை" to "• ஒலிவாங்கி (RECORD_AUDIO): நீங்கள் ஓதுதல் பயிற்சி செய்யும்போது மட்டுமே பயன்படுத்தப்படும்.\n• இருப்பிடம்: கிப்லா திசை & தொழுகை நேரங்களை உங்கள் சாதனத்திலேயே கணக்கிட மட்டுமே.\n• அறிவிப்புகள்: குர்ஆன், தொழுகை மற்றும் புதுப்பிப்பு நினைவூட்டல்களுக்கு மட்டுமே.",
            "3. AI துணை & பாதுகாப்பு" to "AI கேள்விகள் பாதுகாப்பான HTTPS வழியாகவே அனுப்பப்படுகின்றன. தனிப்பட்ட தரவு விற்கப்படாது.",
            "4. கணக்கு & தரவு நீக்கம்" to "சுயவிவரம் → கணக்கை நீக்கு மூலம் உங்கள் தரவை எப்போது வேண்டுமானாலும் நிரந்தரமாக நீக்கலாம்."
        )
        AppLanguage.URDU -> listOf(
            "1. ہم کون سی معلومات محفوظ کرتے ہیں" to "جب آپ ای میل یا گوگل سے اکاؤنٹ بناتے ہیں تو آپ کا نام، ترجیحات، بُک مارکس، ذاتی نوٹس اور تلاوت کی پیشرفت ہم آہنگی کے لیے محفوظ کی جاتی ہے۔ مہمان موڈ میں تمام ڈیٹا آپ کے فون میں رہتا ہے۔",
            "2. اجازتیں اور رازداری" to "• مائیکروفون (RECORD_AUDIO): صرف اس وقت استعمال ہوتا ہے جب آپ تلاوت کی مشق شروع کرتے ہیں۔\n• لوکیشن: صرف فون پر قبلہ کی سمت اور نماز کے اوقات معلوم کرنے کے لیے۔\n• اطلاعات اور الارم: قرآن، دل کے سکون، نماز اور اپڈیٹ ریمائنڈرز کے لیے۔",
            "3. AI ساتھی اور تحفظ" to "آپ کے سوالات محفوظ HTTPS کے ذریعے بھیجے جاتے ہیں۔ ہم ذاتی ڈیٹا فروخت نہیں کرتے اور اشتہاری ٹریکر استعمال نہیں کرتے۔",
            "4. اکاؤنٹ اور ڈیٹا حذف کرنا" to "پروفائل ← اکاؤنٹ حذف کریں کے ذریعے آپ کسی بھی وقت اپنا مکمل ڈیٹا مستقل طور پر حذف کر سکتے ہیں۔"
        )
        AppLanguage.ENGLISH -> listOf(
            "1. Information We Collect" to "When you create an account with email or Google Sign-In, NoorLearn stores your basic account identifier, display name, learning preferences, bookmarks, reflections journal entries, recitation progress, and optional push token so your journey stays synced. In Guest mode, data stays on your device.",
            "2. Permissions & On-Device Privacy" to "• Microphone (RECORD_AUDIO): Used strictly when you tap Recite to run real-time speech recognition feedback. Raw audio is not uploaded or sold.\n• Location (ACCESS_FINE_LOCATION / ACCESS_COARSE_LOCATION): Used strictly on your device to calculate your Qibla compass bearing and local prayer schedule.\n• Notifications & Exact Alarms: Used for daily Qur'an, heart check-in, evening reflection, custom Masjid prayer alerts, and optional cloud announcements.",
            "3. AI Companion & Data Protection" to "Questions you send to the NoorLearn AI companion are transmitted over encrypted HTTPS through authenticated backend endpoints solely to generate your educational response. We do not sell personal data or display third-party behavioral ad trackers.",
            "4. Account & Data Deletion" to "You may permanently delete your account and associated cloud data at any time from Profile -> Delete Account. Account deletion removes your profile, bookmarks, reflections journal entries, recitation logs, device push tokens, and authentication record."
        )
    }

    fun termsSections(language: AppLanguage): List<Pair<String, String>> = when (language) {
        AppLanguage.TELUGU -> listOf(
            "1. ఇస్లామిక్ విద్యా ఉద్దేశ్యం & AI సూచన" to "నూర్ లెర్న్ మరియు AI సహచరుడు సాధారణ ఇస్లామిక్ విద్య, ఖురాన్ పఠనం & అరబీ నేర్చుకోవడానికి మాత్రమే. AI సమాధానాలు ఫత్వా కాదు — ముఖ్యమైన ధార్మిక విషయాల కోసం ఖురాన్, ప్రామాణిక హదీసులు & అర్హులైన పండితులను సంప్రదించండి.",
            "2. ఖాతా & సముచిత వినియోగం" to "మీ ఖాతా భద్రత మీ బాధ్యత. AI సేవను గౌరవప్రదంగా ఉపయోగించండి.",
            "3. ఆఫ్‌లైన్ లెక్కింపులు & మస్జిద్ సమయాలు" to "నమాజ్ సమయాలు & కిబ్లా గణిత పద్ధతిలో లెక్కించబడతాయి. మీ స్థానిక మస్జిద్ సమయాలకు సరిపోయేలా హోమ్ లేదా ప్రొఫైల్‌లో +/- నిమిషాలు లేదా ఖచ్చిత సమయాన్ని మార్చుకోవచ్చు."
        )
        AppLanguage.HINDI -> listOf(
            "1. इस्लामी शिक्षा उद्देश्य और AI सूचना" to "नूर लर्न और इसका AI साथी सामान्य इस्लामी शिक्षा, क़ुरआन अभ्यास और अरबी सीखने के लिए हैं। AI जवाब फ़तवा नहीं हैं — महत्वपूर्ण मसलों में क़ुरआन, सहीह हदीस और योग्य उलमा से पुष्टि करें।",
            "2. अकाउंट और सही उपयोग" to "अपने अकाउंट की सुरक्षा आपकी ज़िम्मेदारी है और AI सेवा का सम्मानपूर्वक उपयोग करें।",
            "3. ऑफ़लाइन गणना और मस्जिद समय" to "नमाज़ के समय और क़िबला गणना पर आधारित हैं। अपनी स्थानीय मस्जिद से मिलाने के लिए होम या प्रोफ़ाइल से समय कस्टमाइज़ करें।"
        )
        AppLanguage.TAMIL -> listOf(
            "1. இஸ்லாமிய கல்வி நோக்கம் & AI குறிப்பு" to "நூர் லேர்ன் பொது இஸ்லாமிய கல்வி & அரபு பயிற்சிக்கானது. AI விளக்கங்கள் ஃபத்வா அல்ல — முக்கியச் சட்டங்களுக்குத் தகுந்த அறிஞர்களை அணுகவும்.",
            "2. கணக்கு & சரியான பயன்பாடு" to "உங்கள் கணக்கைப் பாதுகாத்து, AI உதவியை மரியாதையுடன் பயன்படுத்தவும்.",
            "3. ஆஃப்லைன் கணக்கீடுகள் & பள்ளிவாசல் நேரம்" to "தொழுகை நேரங்கள் மற்றும் கிப்லா கணித முறையில் கணக்கிடப்படுகின்றன. உங்கள் பள்ளிவாசலுக்கு ஏற்ப நேரத்தைத் தனிப்பயனாக்கலாம்."
        )
        AppLanguage.URDU -> listOf(
            "1. اسلامی تعلیمی مقصد اور AI وضاحت" to "نور لرن اور اس کا AI ساتھی عام اسلامی تعلیم، قرآن کی مشق اور عربی سیکھنے کے لیے ہیں۔ AI کے جوابات فتویٰ نہیں ہیں — اہم شرعی مسائل میں قرآن، صحیح حدیث اور مستند علماء سے رجوع کریں۔",
            "2. اکاؤنٹ اور مناسب استعمال" to "اپنے اکاؤنٹ کی حفاظت آپ کی ذمہ داری ہے اور AI کا احترام کے ساتھ استعمال کریں۔",
            "3. آف لائن حساب اور مسجد کے اوقات" to "نماز کے اوقات اور قبلہ ریاضیاتی حساب سے نکلتے ہیں۔ اپنی مقامی مسجد سے مطابقت کے لیے ہوم یا پروفائل میں اوقات خود ترتیب دیں۔"
        )
        AppLanguage.ENGLISH -> listOf(
            "1. Islamic Educational Purpose & AI Disclaimer" to "NoorLearn and its AI companion are designed for general Islamic education, Qur'an reading practice, and Arabic vocabulary building. AI-generated explanations may occasionally contain errors and do not constitute formal religious rulings (fatwa) or scholarly legal advice. Always verify important rulings with the Qur'an, authentic Hadith, and qualified Islamic scholars.",
            "2. Account & Acceptable Use" to "You are responsible for safeguarding access to your signed-in account and using the AI assistant respectfully. Automated abuse, scraping, or attempts to bypass backend rate limits may result in temporary or permanent restriction.",
            "3. Content Accuracy & Offline Calculations" to "Prayer times and Qibla bearings are computed mathematically from your location and device sensors. Customize per-prayer offsets or exact Masjid times in Home or Profile, and calibrate your compass if magnetic interference is present."
        )
    }
}
