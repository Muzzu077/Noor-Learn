package com.noorlearn.data.local

import com.noorlearn.domain.model.AppLanguage

data class HeartStateLocalized(
    val shortLabel: String,
    val title: String,
    val empathyMessage: String,
    val ayahTranslation: String,
    val duaMeaning: String
)

data class FoundationTopicLocalized(
    val title: String,
    val summary: String,
    val takeaway: String
)

data class HealingNameLocalized(
    val meaning: String,
    val whenToCall: String
)

/**
 * Offline regional translations (`te`, `hi`, `ta`, `ur`) for Heart Sanctuary states,
 * Why Islam / Why Qur'an chapters, and the 12 Healing Names of Allah.
 */
object SpiritualRegionalTranslations {

    private val heartStateMap: Map<HeartState, Map<AppLanguage, HeartStateLocalized>> = mapOf(
        HeartState.STRESSED to mapOf(
            AppLanguage.TELUGU to HeartStateLocalized(
                shortLabel = "ఒత్తిడి",
                title = "ఒత్తిడి & అతిగా ఆలోచించడం",
                empathyMessage = "ఒక్క నిమిషం నెమ్మదిగా శ్వాస తీసుకోండి. అన్ని సమస్యలను ఇప్పుడే పరిష్కరించాల్సిన అవసరం లేదు. అల్లాహ్‌ను స్మరించడంతో మనస్సుకు శాంతి కలుగుతుంది.",
                ayahTranslation = "నిశ్చయంగా, అల్లాహ్ స్మరణ ద్వారానే హృదయాలకు శాంతి లభిస్తుంది.",
                duaMeaning = "ఓ అల్లాహ్, చింత మరియు దుఃఖం నుండి, బలహీనత మరియు అలసట నుండి నేను నీ శరణు వేడుకుంటున్నాను."
            ),
            AppLanguage.HINDI to HeartStateLocalized(
                shortLabel = "तनाव",
                title = "तनाव और ज़्यादा सोचना",
                empathyMessage = "एक गहरी सांस लें। सब कुछ इसी पल ठीक करने का बोझ न उठाएं। इस्लाम में सुकून वहीं से शुरू होता है जब दिल अपना बोझ अल्लाह को सौंप देता है।",
                ayahTranslation = "सुन लो! अल्लाह के ज़िक्र ही से दिलों को इत्मीनान (सुकून) मिलता है।",
                duaMeaning = "ऐ अल्लाह, मैं चिंता और ग़म, कमज़ोरी और थकान से तेरी पनाह चाहता हूँ।"
            ),
            AppLanguage.TAMIL to HeartStateLocalized(
                shortLabel = "மன அழுத்தம்",
                title = "மன அழுத்தம் & அதிக சிந்தனை",
                empathyMessage = "மெதுவாக ஒரு மூச்சு விடுங்கள். எல்லாவற்றையும் இப்போதே சரிசெய்ய வேண்டியதில்லை. அல்லாஹ்வை நினைப்பதால் உள்ளம் அமைதி பெறும்.",
                ayahTranslation = "அறிந்து கொள்ளுங்கள்! அல்லாஹ்வின் நினைவால் மட்டுமே உள்ளங்கள் அமைதி பெறுகின்றன.",
                duaMeaning = "யா அல்லாஹ், கவலை, துக்கம், இயலாமை மற்றும் சோர்விலிருந்து உன்னிடம் பாதுகாப்புத் தேடுகிறேன்."
            ),
            AppLanguage.URDU to HeartStateLocalized(
                shortLabel = "پریشانی",
                title = "ذہنی دباؤ اور زیادہ سوچنا",
                empathyMessage = "ایک گہری سانس لیں۔ ہر مشکل ابھی اسی لمحے حل کرنا ضروری نہیں۔ اللہ کی یاد سے دل اپنا بوجھ ہلکا کر لیتا ہے۔",
                ayahTranslation = "خبردار! اللہ کے ذکر ہی سے دلوں کو اطمینان ملتا ہے۔",
                duaMeaning = "اے اللہ، میں غم و فکر، عاجزی اور سستی سے تیری پناہ مانگتا ہوں۔"
            )
        ),
        HeartState.LOW_SPIRIT to mapOf(
            AppLanguage.TELUGU to HeartStateLocalized(
                shortLabel = "విచారం",
                title = "బాధ & నిరాశ",
                empathyMessage = "మనస్సు బరువుగా ఉండటం అంటే మీ విశ్వాసం తగ్గిందని కాదు. ప్రవక్త ముహమ్మద్ ﷺ కూడా కష్టమైన సమయాన్ని ఎదుర్కొన్నారు — అప్పుడు అల్లాహ్ సూరా అద్-దుహా ద్వారా ఓదార్పు పంపారు.",
                ayahTranslation = "నీ ప్రభువు నిన్ను విడిచిపెట్టలేదు, అసహ్యించుకోనూ లేదు. త్వరలోనే ఆయన నీకు అనుగ్రహం ఇస్తాడు.",
                duaMeaning = "నీవు తప్ప వేరే ఆరాధ్యుడు లేడు; నీవు పవిత్రుడవు. నిశ్చయంగా నేను తప్పు చేసినవారిలో ఉన్నాను."
            ),
            AppLanguage.HINDI to HeartStateLocalized(
                shortLabel = "उदासी",
                title = "उदासी और भारी दिल",
                empathyMessage = "दिल भारी होना यह नहीं दर्शाता कि अल्लाह आपसे दूर है। नबी ﷺ भी ग़म से गुज़रे और अल्लाह ने सूरा अद-दुहा भेजकर उनके दिल को थाम लिया।",
                ayahTranslation = "तेरे रब ने तुझे छोड़ा नहीं और न वह नाराज़ हुआ। और जल्द ही वह तुझे अता करेगा जिससे तू राज़ी हो जाएगा।",
                duaMeaning = "तेरे सिवा कोई माबूद नहीं, तू पाक है; बेशक मैं ही ज़ालिमों में से था।"
            ),
            AppLanguage.TAMIL to HeartStateLocalized(
                shortLabel = "சோகம்",
                title = "சோகம் & கனமான உள்ளம்",
                empathyMessage = "மனம் சோர்வாக இருப்பதால் அல்லாஹ் உங்களை விட்டுவிட்டார் என்று அர்த்தமல்ல. நபி ﷺ அவர்களுக்கும் கடினமான காலம் வந்தது; அல்லாஹ் சூரா அத்-துஹா மூலம் ஆறுதல் அளித்தான்.",
                ayahTranslation = "உமது இறைவன் உம்மைக் கைவிடவில்லை, வெறுக்கவும் இல்லை. விரைவில் உமக்கு நிறைவானதை வழங்குவான்.",
                duaMeaning = "உன்னைத் தவிர வணக்கத்திற்குரியவன் யாருமில்லை; நீ தூயவன்; நிச்சயமாக நான் அநீதி இழைத்தவர்களில் ஒருவனாக இருந்தேன்."
            ),
            AppLanguage.URDU to HeartStateLocalized(
                shortLabel = "اداسی",
                title = "اداسی اور بوجھل دل",
                empathyMessage = "دل کا بوجھل ہونا یہ نہیں کہ اللہ نے آپ کو چھوڑ دیا۔ نبی ﷺ پر بھی غم کا وقت آیا اور اللہ نے سورۃ الضحیٰ اتار کر تسلی دی۔",
                ayahTranslation = "تیرے رب نے تجھے نہیں چھوڑا اور نہ وہ ناراض ہوا۔ اور عنقریب وہ تجھے عطا کرے گا اور تو راضی ہو جائے گا۔",
                duaMeaning = "تیرے سوا کوئی معبود نہیں، تو پاک ہے، بے شک میں ہی قصورواروں میں سے تھا۔"
            )
        ),
        HeartState.FIGHTING_HABITS to mapOf(
            AppLanguage.TELUGU to HeartStateLocalized(
                shortLabel = "చెడు అలవాట్లు",
                title = "చెడు అలవాట్లు & చెడు ఆలోచనలు",
                empathyMessage = "సిగ్గు మరియు నిరాశ నిన్ను అల్లాహ్ నుండి దూరం చేస్తాయి. కానీ అల్లాహ్ కరుణ నిన్ను తిరిగి ఆహ్వానిస్తోంది. ప్రతిసారి క్షమాపణ కోరడం నిన్ను వెలుగు వైపు నడిపిస్తుంది.",
                ayahTranslation = "అల్లాహ్ కరుణపై నిరాశ చెందకండి. నిశ్చయంగా అల్లాహ్ అన్ని పాపాలను క్షమిస్తాడు.",
                duaMeaning = "నేను అల్లాహ్ శరణు వేడుకుంటున్నాను; నా ప్రభువా, చెడు ఆలోచనలు ప్రేరేపించే వాటి నుండి నన్ను కాపాడు."
            ),
            AppLanguage.HINDI to HeartStateLocalized(
                shortLabel = "बुरी आदतें",
                title = "बुरी आदतें और बुरे ख़याल",
                empathyMessage = "शर्मिंदगी आपको पीछे खींचती है, लेकिन अल्लाह की रहमत वापस बुलाती है। हर बार रुकना और तौबा करना दिल को रौशनी की तरफ़ मोड़ता है।",
                ayahTranslation = "अल्लाह की रहमत से निराश न हो। बेशक अल्लाह सारे गुनाह माफ़ कर देता है।",
                duaMeaning = "मैं शैतान मरदूद से अल्लाह की पनाह लेता हूँ। ऐ मेरे रब, शैतानी वसवसों से मेरी हिफ़ाज़त फ़रमा।"
            ),
            AppLanguage.TAMIL to HeartStateLocalized(
                shortLabel = "கெட்ட பழக்கம்",
                title = "கெட்ட பழக்கங்கள் & தவறான எண்ணங்கள்",
                empathyMessage = "குற்ற உணர்ச்சி உங்களைத் தடுக்கிறது; ஆனால் அல்லாஹ்வின் கருணை உங்களை மீண்டும் அழைக்கிறது. ஒவ்வொரு முறையும் திரும்புவதே உண்மையான வெற்றி.",
                ayahTranslation = "அல்லாஹ்வின் கருணையில் நம்பிக்கை இழக்காதீர்கள். நிச்சயமாக அல்லாஹ் எல்லாப் பாவங்களையும் மன்னிக்கிறான்.",
                duaMeaning = "விரட்டப்பட்ட ஷைத்தானிடமிருந்து அல்லாஹ்விடம் பாதுகாப்புத் தேடுகிறேன்; தீய எண்ணங்களிலிருந்து என்னைக் காப்பாயாக."
            ),
            AppLanguage.URDU to HeartStateLocalized(
                shortLabel = "بری عادتیں",
                title = "بری عادتیں اور وسوسے",
                empathyMessage = "شرمندگی انسان کو پیچھے روکتی ہے مگر اللہ کی رحمت واپس بلاتی ہے۔ ہر بار رکنا اور توبہ کرنا دل کو نور کی طرف لاتا ہے۔",
                ayahTranslation = "اللہ کی رحمت سے مایوس نہ ہو۔ بے شک اللہ تمام گناہ معاف فرما دیتا ہے۔",
                duaMeaning = "میں شیطان مردود سے اللہ کی پناہ مانگتا ہوں۔ اے میرے رب، شیطانی وسوسوں سے میری حفاظت فرما۔"
            )
        ),
        HeartState.DISTANT to mapOf(
            AppLanguage.TELUGU to HeartStateLocalized(
                shortLabel = "దూరంగా ఉన్నా",
                title = "అల్లాహ్ నుండి దూరంగా అనిపించడం",
                empathyMessage = "మీరు అల్లాహ్‌ను గుర్తుచేసుకోవడం మీ హృదయం సజీవంగా ఉందని నిరూపిస్తుంది. పరిపూర్ణంగా మారేదాకా ఆగకండి — ఈరోజే ఒక్క నిజాయితీ నమాజ్ లేదా దుఆతో ప్రారంభించండి.",
                ayahTranslation = "నా దాసులు నా గురించి నిన్ను అడిగినప్పుడు — నిశ్చయంగా నేను సమీపంలోనే ఉన్నాను.",
                duaMeaning = "ఓ అల్లాహ్, నిన్ను స్మరించడానికి, కృతజ్ఞత చూపడానికి మరియు అందంగా ఆరాధించడానికి నాకు సహాయం చేయి."
            ),
            AppLanguage.HINDI to HeartStateLocalized(
                shortLabel = "दूरी",
                title = "अल्लाह से दूरी महसूस होना",
                empathyMessage = "अल्लाह की याद आना ही इस बात की निशानी है कि आपका दिल ज़िंदा है। परफेक्ट बनने का इंतज़ार न करें — आज एक सच्ची दुआ या नमाज़ से शुरुआत करें।",
                ayahTranslation = "जब मेरे बंदे मेरे बारे में पूछें, तो बेशक मैं क़रीब हूँ; पुकारने वाले की दुआ क़बूल करता हूँ।",
                duaMeaning = "ऐ अल्लाह, अपने ज़िक्र, शुक्र और बेहतर इबादत करने में मेरी मदद फ़रमा।"
            ),
            AppLanguage.TAMIL to HeartStateLocalized(
                shortLabel = "தொலைவு",
                title = "அல்லாஹ்விடமிருந்து தூரமாக உணர்தல்",
                empathyMessage = "அல்லாஹ்வை நினைப்பது உங்கள் உள்ளம் உயிருடன் இருப்பதற்குச் சான்று. முழுமையானவராகும் வரை காத்திருக்க வேண்டாம் — இன்றே ஒரு உண்மையான துஆவுடன் தொடங்குங்கள்.",
                ayahTranslation = "எனது அடியார்கள் என்னைப் பற்றிக் கேட்டால் — நிச்சயமாக நான் மிக அருகில் இருக்கிறேன்.",
                duaMeaning = "யா அல்லாஹ், உன்னை நினைக்கவும், நன்றி செலுத்தவும், அழகாக வணங்கவும் எனக்கு உதவுவாயாக."
            ),
            AppLanguage.URDU to HeartStateLocalized(
                shortLabel = "دوری",
                title = "اللہ سے دوری کا احساس",
                empathyMessage = "اللہ کی یاد آنا اس بات کا ثبوت ہے کہ آپ کا دل زندہ ہے۔ کامل ہونے کا انتظار نہ کریں — آج ایک سچی دعا سے واپسی شروع کریں۔",
                ayahTranslation = "جب میرے بندے میرے بارے میں پوچھیں تو بے شک میں قریب ہوں، پکارنے والے کی دعا سنتا ہوں۔",
                duaMeaning = "اے اللہ، اپنے ذکر، شکر اور عمدہ عبادت پر میری مدد فرما۔"
            )
        ),
        HeartState.SEEKING_WHY to mapOf(
            AppLanguage.TELUGU to HeartStateLocalized(
                shortLabel = "ఇస్లాం ఎందుకు",
                title = "జీవిత ఉద్దేశ్యం & ఇస్లాం అర్థం",
                empathyMessage = "'ఎందుకు?' అని అడగడం మంచి మనస్సు లక్షణం. అల్లాహ్ ఎవరు, ఖురాన్ ఎందుకు ముఖ్యమో ప్రశాంతంగా తెలుసుకోండి.",
                ayahTranslation = "విశ్వాసులకు స్వస్థత మరియు కరుణగా ఖురాన్‌ను మేము అవతరింపజేస్తున్నాము.",
                duaMeaning = "ఓ అల్లాహ్, నాకు నేర్పిన జ్ఞానంతో మేలు చేయి మరియు నా జ్ఞానాన్ని పెంచు."
            ),
            AppLanguage.HINDI to HeartStateLocalized(
                shortLabel = "इस्लाम क्यों",
                title = "मक़सद और इस्लाम की समझ",
                empathyMessage = "'क्यों?' पूछना सच्चे दिल की निशानी है। आराम से समझिए अल्लाह कौन है और क़ुरआन ज़िंदगी को कैसे रौशन करता है।",
                ayahTranslation = "हम क़ुरआन में से वह नाज़िल करते हैं जो ईमान वालों के लिए शिफ़ा और रहमत है।",
                duaMeaning = "ऐ अल्लाह, जो मुझे सिखाया उसमें बरकत दे और मेरे इल्म में इज़ाफ़ा फ़रमा।"
            ),
            AppLanguage.TAMIL to HeartStateLocalized(
                shortLabel = "இஸ்லாம் ஏன்",
                title = "வாழ்க்கை நோக்கம் & இஸ்லாம்",
                empathyMessage = "'ஏன்?' என்று கேட்பது நேர்மையான உள்ளத்தின் அடையாளம். அல்லாஹ் யார் மற்றும் குர்ஆனின் முக்கியத்துவத்தை அமைதியாக அறிந்து கொள்ளுங்கள்.",
                ayahTranslation = "இறைநம்பிக்கையாளர்களுக்கு நிவாரணமாகவும் அருளாகவும் உள்ளதை குர்ஆனில் நாம் இறக்குகிறோம்.",
                duaMeaning = "யா அல்லாஹ், எனக்குக் கற்றுத் தந்தவற்றால் பலன் அளித்து, என் அறிவை அதிகப்படுத்து."
            ),
            AppLanguage.URDU to HeartStateLocalized(
                shortLabel = "اسلام کیوں",
                title = "مقصدِ حیات اور اسلام کی سمجھ",
                empathyMessage = "'کیوں؟' پوچھنا سچے دل کی نشانی ہے۔ سکون سے سمجھیں کہ اللہ کون ہے اور قرآن کیوں دل کی شفا ہے۔",
                ayahTranslation = "ہم قرآن میں وہ نازل فرماتے ہیں جو ایمان والوں کے لیے شفا اور رحمت ہے۔",
                duaMeaning = "اے اللہ، جو علم مجھے دیا اس سے نفع عطا فرما اور میرے علم میں اضافہ کر۔"
            )
        ),
        HeartState.PEACEFUL to mapOf(
            AppLanguage.TELUGU to HeartStateLocalized(
                shortLabel = "శాంతి",
                title = "కృతజ్ఞత & నేర్చుకోవడానికి సిద్ధం",
                empathyMessage = "ఈరోజు ప్రశాంతమైన మనస్సు ఇచ్చినందుకు అల్హమ్దులిల్లాహ్. ఈ సమయంలో అరబీ మరియు ఖురాన్ లోతుగా నేర్చుకోండి.",
                ayahTranslation = "మీరు కృతజ్ఞత చూపితే, నేను మీకు తప్పకుండా మరింత అనుగ్రహం పెంచుతాను.",
                duaMeaning = "మా ప్రభువా, మాకు ఈ లోకంలోనూ పరలోకంలోనూ మేలు ప్రసాదించు."
            ),
            AppLanguage.HINDI to HeartStateLocalized(
                shortLabel = "सुकून",
                title = "शुक्रगुज़ारी और सीखने के लिए तैयार",
                empathyMessage = "आज शांत दिल के लिए अल्हम्दुलिल्लाह। यह वक़्त अरबी और क़ुरआन की मज़बूत नींव बनाने के लिए सबसे बेहतर है।",
                ayahTranslation = "अगर तुम शुक्र करोगे तो मैं तुम्हें और ज़्यादा अता करूँगा।",
                duaMeaning = "ऐ हमारे रब, हमें दुनिया और आख़िरत दोनों में भलाई अता फ़रमा।"
            ),
            AppLanguage.TAMIL to HeartStateLocalized(
                shortLabel = "அமைதி",
                title = "நன்றி & கற்றுக்கொள்ளத் தயார்",
                empathyMessage = "இன்று அமைதியான உள்ளத்திற்கு அல்ஹம்துலில்லாஹ். அரபு மற்றும் குர்ஆன் அறிவை ஆழப்படுத்த இது சிறந்த நேரம்.",
                ayahTranslation = "நீங்கள் நன்றி செலுத்தினால் உங்களுக்கு நிச்சயமாக இன்னும் அதிகமாக வழங்குவேன்.",
                duaMeaning = "எங்கள் இறைவா, இம்மையிலும் மறுமையிலும் எங்களுக்கு நன்மையைத் தருவாயாக."
            ),
            AppLanguage.URDU to HeartStateLocalized(
                shortLabel = "اطمینان",
                title = "شکر گزاری اور سیکھنے کے لیے تیار",
                empathyMessage = "آج پُرسکون دل پر الحمدللہ۔ یہ وقت عربی اور قرآن کی مضبوط بنیاد رکھنے کے لیے بہترین ہے۔",
                ayahTranslation = "اگر تم شکر کرو گے تو میں تمہیں ضرور اور زیادہ دوں گا۔",
                duaMeaning = "اے ہمارے رب، ہمیں دنیا اور آخرت دونوں میں بھلائی عطا فرما۔"
            )
        )
    )

    private val foundationTopicMap: Map<String, Map<AppLanguage, FoundationTopicLocalized>> = mapOf(
        "who_is_allah" to mapOf(
            AppLanguage.TELUGU to FoundationTopicLocalized("అల్లాహ్ ఎవరు & మీరు ఒంటరి కారు", "అల్లాహ్ అనంత కరుణామయుడు, మీ శ్వాసకంటే సమీపంగా ఉండే సృష్టికర్త.", "ఈరోజు మీ స్వంత భాషలో అల్లాహ్‌తో 30 సెకన్లు మనసు విప్పి మాట్లాడండి."),
            AppLanguage.HINDI to FoundationTopicLocalized("अल्लाह कौन है और आप अकेले नहीं हैं", "अल्लाह बेहद रहम करने वाला और आपकी जान से भी क़रीब ख़ालिक़ है।", "आज अपनी भाषा में अल्लाह से 30 सेकंड सच्चे दिल से बात करें।"),
            AppLanguage.TAMIL to FoundationTopicLocalized("அல்லாஹ் யார் & நீங்கள் தனியாக இல்லை", "அல்லாஹ் அளவற்ற கருணையாளன் மற்றும் உங்கள் உயிர்நாடியை விட மிக அருகில் இருப்பவன்.", "இன்று உங்கள் தாய்மொழியில் அல்லாஹ்விடம் 30 வினாடிகள் மனந்திறந்து பேசுங்கள்."),
            AppLanguage.URDU to FoundationTopicLocalized("اللہ کون ہے اور آپ تنہا نہیں", "اللہ نہایت رحم فرمانے والا اور آپ کی شہ رگ سے بھی قریب خالق ہے۔", "آج اپنی زبان میں اللہ سے 30 سیکنڈ سچے دل سے بات کریں۔")
        ),
        "why_islam" to mapOf(
            AppLanguage.TELUGU to FoundationTopicLocalized("ఇస్లాం అంటే ఏమిటి & ఇది శాంతిని ఎందుకు ఇస్తుంది", "ఏకైక సృష్టికర్తపై నమ్మకం ద్వారా జీవిత స్పష్టత మరియు మనశ్శాంతి.", "ఈరోజు ఒక చిన్న మంచి పనిని శాంతంగా అల్లాహ్ కోసం చేయండి."),
            AppLanguage.HINDI to FoundationTopicLocalized("इस्लाम क्या है और यह सुकून क्यों देता है", "एक ख़ालिक़ पर भरोसे से ज़िंदगी की साफ़ समझ और दिल का चैन।", "आज सिर्फ़ एक छोटा नेक काम सुकून के साथ अल्लाह के लिए करें।"),
            AppLanguage.TAMIL to FoundationTopicLocalized("இஸ்லாம் என்றால் என்ன & அது ஏன் அமைதி தருகிறது", "ஒரே இறைவனை நம்புவதன் மூலம் வாழ்வின் தெளிவும் மன அமைதியும் கிடைக்கிறது.", "இன்று ஒரே ஒரு சிறிய நற்செயலை அமைதியாக அல்லாஹ்வுக்காகச் செய்யுங்கள்."),
            AppLanguage.URDU to FoundationTopicLocalized("اسلام کیا ہے اور یہ اطمینان کیوں دیتا ہے", "ایک خالق پر بھروسے سے زندگی کا واضح مقصد اور دل کا سکون۔", "آج صرف ایک چھوٹا سا نیک عمل سکون سے اللہ کے لیے کریں۔")
        ),
        "why_quran" to mapOf(
            AppLanguage.TELUGU to FoundationTopicLocalized("ఖురాన్ ఎందుకు ముఖ్యం & హృదయాలకు స్వస్థత", "1400 ఏళ్లుగా మారని ఖురాన్ ప్రతి దుఃఖానికి ఓదార్పునిస్తుంది.", "ఈరోజు సూరా అద్-దుహా లేదా అల్-ఫాతిహాలోని 3 ఆయతులను అర్థంతో వినండి."),
            AppLanguage.HINDI to FoundationTopicLocalized("क़ुरआन क्यों ज़रूरी है और दिलों की शिफ़ा", "1400 साल से महफ़ूज़ क़ुरआन हर ग़म और बेचैनी में रास्ता दिखाता है।", "आज सूरा अद-दुहा या अल-फ़ातिहा की 3 आयतें मायनों के साथ सुनें।"),
            AppLanguage.TAMIL to FoundationTopicLocalized("குர்ஆன் ஏன் முக்கியம் & உள்ளத்தின் நிவாரணம்", "1400 ஆண்டுகளாக மாறாத குர்ஆன் துயரத்திலும் குழப்பத்திலும் வழிகாட்டுகிறது.", "இன்று சூரா அத்-துஹா அல்லது அல்-ஃபாத்திஹாவின் 3 வசனங்களைப் பொருளுடன் கேளுங்கள்."),
            AppLanguage.URDU to FoundationTopicLocalized("قرآن کیوں اہم ہے اور دلوں کی شفا", "1400 سال سے محفوظ قرآن ہر غم اور پریشانی میں روشنی دیتا ہے۔", "آج سورۃ الضحیٰ یا الفاتحہ کی 3 آیات ترجمے کے ساتھ سنیں۔")
        ),
        "mercy_over_guilt" to mapOf(
            AppLanguage.TELUGU to FoundationTopicLocalized("అపరాధ భావన కాదు, కరుణ: చెడు అలవాట్లను వదలడం", "చెడు ఆలోచనలు రావడం పాపం కాదు; అల్లాహ్ వద్దకు తిరిగి రావడమే నిజమైన విజయం.", "తప్పు జరిగినప్పుడల్లా ప్రశాంతంగా అస్తగ్ఫిరుల్లాహ్ అని మళ్ళీ ప్రారంభించండి."),
            AppLanguage.HINDI to FoundationTopicLocalized("शर्मिंदगी नहीं, रहमत: बुरी आदतें छोड़ना", "बुरे ख़याल आना गुनाह नहीं; गिरकर फिर अल्लाह की तरफ़ लौटना ही जीत है।", "जब भी गलती हो, शांत होकर अस्तग़फ़िरुल्लाह कहें और आगे बढ़ें।"),
            AppLanguage.TAMIL to FoundationTopicLocalized("குற்ற உணர்வல்ல, கருணை: கெட்ட பழக்கங்களை விடுதல்", "தீய எண்ணங்கள் தோன்றுவது பாவமல்ல; மீண்டும் அல்லாஹ்விடம் திரும்புவதே உண்மையான வெற்றி.", "தவறு நேரும்போதெல்லாம் அமைதியாக அஸ்தக்ஃபிருல்லாஹ் சொல்லித் திரும்புங்கள்."),
            AppLanguage.URDU to FoundationTopicLocalized("شرمندگی نہیں، رحمت: بری عادتوں سے نجات", "برے وسوسے گناہ نہیں؛ گر کر دوبارہ اللہ کی طرف لوٹ آنا ہی کامیابی ہے۔", "جب بھی پھسل جائیں، سکون سے استغفراللہ کہہ کر واپس لوٹ آئیں۔")
        ),
        "why_salah" to mapOf(
            AppLanguage.TELUGU to FoundationTopicLocalized("నమాజ్ చెదిరిన మనస్సును ఎందుకు నిలబెడుతుంది", "ఐదు పూటల నమాజ్ ఒత్తిడి మధ్య శ్వాస తీసుకోవడానికి అల్లాహ్ ఇచ్చిన బహుమతి.", "హోమ్‌లో తదుపరి నమాజ్ సమయం చూసి ఈరోజు కనీసం 3 నిమిషాలు కేటాయించండి."),
            AppLanguage.HINDI to FoundationTopicLocalized("नमाज़ बिखरे मन को कैसे शांत करती है", "पाँच वक़्त की नमाज़ भागती ज़िंदगी में ठहरकर सुकून लेने का तोहफ़ा है।", "होम पर अगली नमाज़ का समय देखें और आज शांत मन से 3 मिनट दें।"),
            AppLanguage.TAMIL to FoundationTopicLocalized("தொழுகை சிதறிய மனதை ஏன் அமைதிப்படுத்துகிறது", "ஐந்து நேரத் தொழுகை அழுத்தத்திற்கு நடுவே இளைப்பாற அல்லாஹ் தந்த பரிசு.", "முகப்பில் அடுத்த தொழுகை நேரத்தைப் பார்த்து இன்றே 3 நிமிடங்கள் ஒதுக்குங்கள்."),
            AppLanguage.URDU to FoundationTopicLocalized("نماز بکھرے ذہن کو کیوں پُرسکون کرتی ہے", "پانچ وقت کی نماز مصروف اور پریشان زندگی میں ٹھہرنے کا الٰہی تحفہ ہے۔", "ہوم پر اگلی نماز کا وقت دیکھ کر آج 3 پُرسکون منٹ اللہ کے لیے نکالیں۔")
        )
    )

    private val healingNamesMap: Map<String, Map<AppLanguage, HealingNameLocalized>> = mapOf(
        "ar_rahman" to mapOf(
            AppLanguage.TELUGU to HealingNameLocalized("అనంత కరుణామయుడు", "అలసటగా, అర్హత లేనట్టు అనిపించినప్పుడు."),
            AppLanguage.HINDI to HealingNameLocalized("बेहद रहम करने वाला", "जब थकान हो या ख़ुद को माफ़ी के क़ाबिल न समझें।"),
            AppLanguage.TAMIL to HealingNameLocalized("அளவற்ற அருளாளன்", "தகுதியற்றவராக அல்லது சோர்வாக உணரும்போது."),
            AppLanguage.URDU to HealingNameLocalized("نہایت مہربان", "جب تھکن ہو یا خود کو رحمت کے قابل نہ سمجھیں۔")
        ),
        "as_salam" to mapOf(
            AppLanguage.TELUGU to HealingNameLocalized("శాంతి ప్రదాత", "ఒత్తిడి, భయం, ఆందోళన పెరిగినప్పుడు."),
            AppLanguage.HINDI to HealingNameLocalized("सुकून और सलामती देने वाला", "जब बेचैनी, डर या घबराहट बढ़ जाए।"),
            AppLanguage.TAMIL to HealingNameLocalized("அமைதியின் ஊற்று", "பதற்றமும் கவலையும் மனதை ஆட்கொள்ளும்போது."),
            AppLanguage.URDU to HealingNameLocalized("سلامتی اور سکون دینے والا", "جب بے چینی، خوف یا گھبراہٹ بڑھ جائے۔")
        ),
        "al_jabbar" to mapOf(
            AppLanguage.TELUGU to HealingNameLocalized("విరిగిన హృదయాలను చేర్చేవాడు", "బాధ మరియు ఒంటరితనం భరించలేనప్పుడు."),
            AppLanguage.HINDI to HealingNameLocalized("टूटे दिलों को जोड़ने वाला", "जब ग़म या अकेलापन असहनीय लगे।"),
            AppLanguage.TAMIL to HealingNameLocalized("உடைந்த உள்ளங்களைச் சரிசெய்பவன்", "துயரமும் தனிமையும் தாங்க முடியாதபோது."),
            AppLanguage.URDU to HealingNameLocalized("ٹوٹے دلوں کو جوڑنے والا", "جب غم یا تنہائی برداشت سے باہر لگے۔")
        ),
        "al_ghaffar" to mapOf(
            AppLanguage.TELUGU to HealingNameLocalized("నిరంతరం క్షమించేవాడు", "గత తప్పులు లేదా పాత అలవాట్ల బాధ వేధిస్తున్నప్పుడు."),
            AppLanguage.HINDI to HealingNameLocalized("बार-बार माफ़ करने वाला", "जब पुरानी गलतियों का पछतावा सताए।"),
            AppLanguage.TAMIL to HealingNameLocalized("தொடர்ந்து மன்னிப்பவன்", "கடந்தகாலத் தவறுகளின் குற்ற உணர்வு வாட்டும்போது."),
            AppLanguage.URDU to HealingNameLocalized("بار بار معاف کرنے والا", "جب ماضی کی غلطیوں کی شرمندگی ستائے۔")
        ),
        "al_latif" to mapOf(
            AppLanguage.TELUGU to HealingNameLocalized("సూక్ష్మంగా, మృదువుగా కాపాడేవాడు", "దారి కనబడనప్పుడు మృదువైన పరిష్కారం కోసం."),
            AppLanguage.HINDI to HealingNameLocalized("बहुत नर्म और बारीक़ रहम करने वाला", "जब आगे का रास्ता न दिखे।"),
            AppLanguage.TAMIL to HealingNameLocalized("நுட்பமான கருணையாளன்", "தீர்வு தெரியாமல் தவிக்கும்போது."),
            AppLanguage.URDU to HealingNameLocalized("نہایت باریک بین اور مہربان", "جب کوئی راستہ نظر نہ آ رہا ہو۔")
        ),
        "al_wadud" to mapOf(
            AppLanguage.TELUGU to HealingNameLocalized("అత్యంత ప్రేమించేవాడు", "ఎవరూ అర్థం చేసుకోలేదని అనిపించినప్పుడు."),
            AppLanguage.HINDI to HealingNameLocalized("बेहद मुहब्बत करने वाला", "जब अकेला या भुलाया हुआ महसूस हो।"),
            AppLanguage.TAMIL to HealingNameLocalized("மிக்க நேசிக்கின்றவன்", "யாரும் நேசிக்கவில்லை என்று தோன்றும்போது."),
            AppLanguage.URDU to HealingNameLocalized("بے حد محبت کرنے والا", "جب تنہائی یا بے قدری محسوس ہو۔")
        ),
        "al_wakil" to mapOf(
            AppLanguage.TELUGU to HealingNameLocalized("కార్యాలను చక్కదిద్దే సంరక్షకుడు", "భవిష్యత్తు గురించిన అతి ఆలోచన తగ్గడానికి."),
            AppLanguage.HINDI to HealingNameLocalized("भरोसेमंद काम सँवारने वाला", "जब भविष्य की चिंता थका दे।"),
            AppLanguage.TAMIL to HealingNameLocalized("பொறுப்பேற்றுக் காப்பவன்", "எதிர்காலத்தைப் பற்றிய அதிக சிந்தனை வாட்டும்போது."),
            AppLanguage.URDU to HealingNameLocalized("بہترین کارساز", "جب مستقبل کی فکروں سے ذہن تھک جائے۔")
        ),
        "al_qarib" to mapOf(
            AppLanguage.TELUGU to HealingNameLocalized("ఎల్లప్పుడూ సమీపంగా ఉండేవాడు", "ఈమాన్ తగ్గి అల్లాహ్ దూరమైనట్లు అనిపించినప్పుడు."),
            AppLanguage.HINDI to HealingNameLocalized("हमेशा क़रीब रहने वाला", "जब ईमान कमज़ोर और अल्लाह दूर लगे।"),
            AppLanguage.TAMIL to HealingNameLocalized("எப்போதும் அருகில் இருப்பவன்", "அல்லாஹ்விடம் இருந்து தூரமாக உணரும்போது."),
            AppLanguage.URDU to HealingNameLocalized("ہمیشہ قریب رہنے والا", "جب دل کو اللہ سے دوری محسوس ہو۔")
        ),
        "at_tawwab" to mapOf(
            AppLanguage.TELUGU to HealingNameLocalized("పశ్చాత్తాపాన్ని స్వీకరించేవాడు", "ప్రతిసారి మళ్ళీ కొత్తగా ప్రారంభించాలని అనుకున్నప్పుడు."),
            AppLanguage.HINDI to HealingNameLocalized("तौबा क़बूल करने वाला", "जब हर फिसलन के बाद नई शुरुआत चाहिए।"),
            AppLanguage.TAMIL to HealingNameLocalized("மன்னிப்புக் கோரிக்கையை ஏற்பவன்", "ஒவ்வொரு தடுமாற்றத்திற்குப் பிறகும் புதிதாகத் தொடங்க."),
            AppLanguage.URDU to HealingNameLocalized("توبہ قبول کرنے والا", "جب ہر لغزش کے بعد نئی شروعات کرنی ہو۔")
        ),
        "al_hadi" to mapOf(
            AppLanguage.TELUGU to HealingNameLocalized("మార్గదర్శకుడు", "జీవిత ఉద్దేశ్యం మరియు ఇస్లాం గురించి అర్థం చేసుకోవడానికి."),
            AppLanguage.HINDI to HealingNameLocalized("हिदायत और रास्ता दिखाने वाला", "जब सही दिशा और मक़सद की तलाश हो।"),
            AppLanguage.TAMIL to HealingNameLocalized("நேர்வழி காட்டுபவன்", "வாழ்க்கை நோக்கம் மற்றும் தெளிவு தேடும்போது."),
            AppLanguage.URDU to HealingNameLocalized("ہدایت دینے والا", "جب صحیح راستے اور مقصد کی تلاش ہو۔")
        ),
        "ash_shafi" to mapOf(
            AppLanguage.TELUGU to HealingNameLocalized("స్వస్థత ప్రసాదించేవాడు", "మనస్సుకు, శరీరానికి స్వస్థత అవసరమైనప్పుడు."),
            AppLanguage.HINDI to HealingNameLocalized("शिफ़ा देने वाला", "जब दिल, दिमाग़ और शरीर को आराम चाहिए।"),
            AppLanguage.TAMIL to HealingNameLocalized("குணமளிப்பவன்", "மனதிற்கும் உடலுக்கும் ஆறுதல் தேவைப்படும்போது."),
            AppLanguage.URDU to HealingNameLocalized("شفا دینے والا", "جب دل، ذہن اور جسم کو آرام درکار ہو۔")
        ),
        "al_mumin" to mapOf(
            AppLanguage.TELUGU to HealingNameLocalized("భద్రతను ప్రసాదించేవాడు", "భయం లేదా చెడు ఆలోచనలు శాంతిని చెడగొట్టినప్పుడు."),
            AppLanguage.HINDI to HealingNameLocalized("अमन और सुरक्षा देने वाला", "जब डर या बुरे ख़याल नींद छीन लें।"),
            AppLanguage.TAMIL to HealingNameLocalized("பாதுகாப்பு அளிப்பவன்", "பயம் அல்லது கெட்ட எண்ணங்கள் அமைதியைக் குலைக்கும்போது."),
            AppLanguage.URDU to HealingNameLocalized("امن و امان دینے والا", "جب خوف یا وسوسے سکون چھین لیں۔")
        )
    )

    fun heartState(state: HeartState, language: AppLanguage): HeartStateLocalized {
        if (language == AppLanguage.ENGLISH) {
            return HeartStateLocalized(
                shortLabel = state.shortLabelEn,
                title = state.titleEn,
                empathyMessage = state.empathyMessageEn,
                ayahTranslation = state.ayahTranslationEn,
                duaMeaning = state.duaMeaningEn
            )
        }
        return heartStateMap[state]?.get(language) ?: HeartStateLocalized(
            shortLabel = state.shortLabelEn,
            title = state.titleEn,
            empathyMessage = state.empathyMessageEn,
            ayahTranslation = state.ayahTranslationEn,
            duaMeaning = state.duaMeaningEn
        )
    }

    fun foundationTopic(topic: FoundationTopic, language: AppLanguage): FoundationTopicLocalized {
        if (language == AppLanguage.ENGLISH) {
            return FoundationTopicLocalized(topic.titleEn, topic.summaryEn, topic.takeawayEn)
        }
        return foundationTopicMap[topic.id]?.get(language)
            ?: FoundationTopicLocalized(topic.titleEn, topic.summaryEn, topic.takeawayEn)
    }

    fun healingName(name: HealingNameOfAllah, language: AppLanguage): HealingNameLocalized {
        if (language == AppLanguage.ENGLISH) {
            return HealingNameLocalized(name.meaningEn, name.whenToCallEn)
        }
        return healingNamesMap[name.id]?.get(language)
            ?: HealingNameLocalized(name.meaningEn, name.whenToCallEn)
    }
}
