package com.noorlearn.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.noorlearn.MainActivity
import com.noorlearn.R
import com.noorlearn.domain.model.AppLanguage
import java.util.Calendar

enum class ReminderKind(
    val id: String,
    val channelId: String,
    val targetRoute: String,
    val notificationId: Int
) {
    QURAN(
        id = "quran",
        channelId = ReminderNotifications.CHANNEL_QURAN,
        targetRoute = "surah_list",
        notificationId = 4101
    ),
    HEART_CHECKIN(
        id = "heart_checkin",
        channelId = ReminderNotifications.CHANNEL_HEART,
        targetRoute = "heart_sanctuary/STRESSED",
        notificationId = 4102
    ),
    EVENING_REFLECTION(
        id = "evening_reflection",
        channelId = ReminderNotifications.CHANNEL_HEART,
        targetRoute = "reflection_journal",
        notificationId = 4103
    ),
    PRAYER(
        id = "prayer",
        channelId = ReminderNotifications.CHANNEL_PRAYER,
        targetRoute = "dashboard",
        notificationId = 4200
    ),
    UPDATE(
        id = "update",
        channelId = ReminderNotifications.CHANNEL_UPDATES,
        targetRoute = "profile",
        notificationId = 4301
    ),
    ANNOUNCEMENT(
        id = "announcement",
        channelId = ReminderNotifications.CHANNEL_ANNOUNCEMENTS,
        targetRoute = "dashboard",
        notificationId = 4302
    ),
    TEST(
        id = "test",
        channelId = ReminderNotifications.CHANNEL_QURAN,
        targetRoute = "dashboard",
        notificationId = 4999
    );

    companion object {
        fun fromId(id: String?): ReminderKind? =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) }
    }
}

data class ReminderMessage(
    val title: String,
    val body: String
)

/**
 * Pure offline notification channels, localized rotating copy (`en`/`te`/`hi`/`ta`/`ur`),
 * and deep-link delivery. Zero Firebase or Google Play Services dependency.
 */
object ReminderNotifications {

    const val EXTRA_TARGET_ROUTE = "noor_target_route"
    const val EXTRA_REMINDER_KIND = "noor_reminder_kind"
    const val EXTRA_PRAYER_NAME = "noor_prayer_name"
    const val EXTRA_PRAYER_TIME_LABEL = "noor_prayer_time_label"
    const val EXTRA_LEAD_MINUTES = "noor_lead_minutes"

    const val CHANNEL_QURAN = "noor_quran_reminders"
    const val CHANNEL_HEART = "noor_heart_reminders"
    const val CHANNEL_PRAYER = "noor_prayer_reminders"
    const val CHANNEL_UPDATES = "noor_cloud_updates"
    const val CHANNEL_ANNOUNCEMENTS = "noor_cloud_announcements"

    private const val NOOR_EMERALD_INT = 0xFF0F6B5B.toInt()

    @Volatile
    private var cachedLogo: Bitmap? = null

    /**
     * Renders the full-color Noor Learn adaptive logo (emerald & gold Rub el Hizb + open Qur'an)
     * into a crisp rounded Bitmap so notifications clearly feature the Noor Learn brand mark.
     */
    fun loadLogoBitmap(context: Context): Bitmap? {
        cachedLogo?.let { if (!it.isRecycled) return it }
        return runCatching {
            val sizePx = 192
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            val clipPath = Path().apply {
                addRoundRect(
                    RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat()),
                    sizePx * 0.24f,
                    sizePx * 0.24f,
                    Path.Direction.CW
                )
            }
            canvas.clipPath(clipPath)
            val bg = ContextCompat.getDrawable(context, R.drawable.ic_launcher_legacy_bg)
            bg?.setBounds(0, 0, sizePx, sizePx)
            bg?.draw(canvas)
            val fg = ContextCompat.getDrawable(context, R.drawable.ic_launcher_foreground)
            val inset = (sizePx * -0.06f).toInt()
            fg?.setBounds(inset, inset, sizePx - inset, sizePx - inset)
            fg?.draw(canvas)
            // Subtle inner gold border for crisp contrast on both dark & light notification shades
            val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 3f
                color = 0x55D9B44A
            }
            canvas.drawRoundRect(
                RectF(1.5f, 1.5f, sizePx - 1.5f, sizePx - 1.5f),
                sizePx * 0.24f,
                sizePx * 0.24f,
                ringPaint
            )
            cachedLogo = bmp
            bmp
        }.getOrNull()
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val quranChannel = NotificationChannel(
            CHANNEL_QURAN,
            "Daily Qur'an & Study",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Gentle daily reminders to read or listen to the Qur'an and learn Arabic."
        }

        val heartChannel = NotificationChannel(
            CHANNEL_HEART,
            "Heart Check-In & Reflection",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Midday calm check-ins and evening gratitude reflections."
        }

        val prayerChannel = NotificationChannel(
            CHANNEL_PRAYER,
            "Prayer Time Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Offline exact reminders for Fajr, Dhuhr, Asr, Maghrib, and Isha."
        }

        val updatesChannel = NotificationChannel(
            CHANNEL_UPDATES,
            "App Updates & Cloud Alerts",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Online notifications when a new Noor Learn release is available."
        }

        val announcementsChannel = NotificationChannel(
            CHANNEL_ANNOUNCEMENTS,
            "Community Announcements",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Optional cloud broadcasts, Jumu'ah reminders, and seasonal notes."
        }

        nm.createNotificationChannel(quranChannel)
        nm.createNotificationChannel(heartChannel)
        nm.createNotificationChannel(prayerChannel)
        nm.createNotificationChannel(updatesChannel)
        nm.createNotificationChannel(announcementsChannel)
    }

    fun localizedPrayerName(prayerName: String, language: AppLanguage): String {
        return when (language) {
            AppLanguage.ENGLISH -> prayerName
            AppLanguage.TELUGU -> when (prayerName) {
                "Fajr" -> "ఫజ్ర్"
                "Dhuhr" -> "జుహ్ర్"
                "Asr" -> "అస్ర్"
                "Maghrib" -> "మగ్రిబ్"
                "Isha" -> "ఇషా"
                else -> prayerName
            }
            AppLanguage.HINDI -> when (prayerName) {
                "Fajr" -> "फ़ज्र"
                "Dhuhr" -> "ज़ुहर"
                "Asr" -> "असर"
                "Maghrib" -> "मग़रिब"
                "Isha" -> "ईशा"
                else -> prayerName
            }
            AppLanguage.TAMIL -> when (prayerName) {
                "Fajr" -> "ஃபஜ்ர்"
                "Dhuhr" -> "ழுஹ்ர்"
                "Asr" -> "அஸ்ர்"
                "Maghrib" -> "மக்ரிப்"
                "Isha" -> "இஷா"
                else -> prayerName
            }
            AppLanguage.URDU -> when (prayerName) {
                "Fajr" -> "فجر"
                "Dhuhr" -> "ظہر"
                "Asr" -> "عصر"
                "Maghrib" -> "مغرب"
                "Isha" -> "عشاء"
                else -> prayerName
            }
        }
    }

    fun messageFor(
        kind: ReminderKind,
        language: AppLanguage,
        prayerName: String? = null,
        dayOfYear: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR),
        prayerTimeLabel: String? = null,
        leadMinutes: Int = 0
    ): ReminderMessage {
        val idx = dayOfYear.coerceAtLeast(0)
        return when (kind) {
            ReminderKind.QURAN -> quranMessages(language)[idx % 4]
            ReminderKind.HEART_CHECKIN -> heartMessages(language)[idx % 3]
            ReminderKind.EVENING_REFLECTION -> eveningMessages(language)[idx % 3]
            ReminderKind.PRAYER -> {
                val rawPrayer = prayerName?.takeIf { it.isNotBlank() } ?: "Prayer"
                val localized = localizedPrayerName(rawPrayer, language)
                val suffix = if (!prayerTimeLabel.isNullOrBlank()) " ($prayerTimeLabel)" else ""
                when (language) {
                    AppLanguage.ENGLISH -> ReminderMessage(
                        title = if (leadMinutes > 0) "$localized is in $leadMinutes min$suffix" else "It's time for $localized$suffix",
                        body = if (leadMinutes > 0) "Time for wudu and a calm walk to the masjid." else "Pause for a quiet moment with Allah. Even two calm rak'ahs lighten the heart."
                    )
                    AppLanguage.TELUGU -> ReminderMessage(
                        title = if (leadMinutes > 0) "$localized కు ఇంకా $leadMinutes నిమి.$suffix" else "$localized నమాజ్ సమయం అయింది$suffix",
                        body = if (leadMinutes > 0) "వుదూ చేసుకుని ప్రశాంతంగా మస్జిద్‌కు బయలుదేరండి." else "అల్లాహ్ కోసం ఒక్క నిమిషం ప్రశాంతంగా ఆగండి. హృదయానికి శాంతి లభిస్తుంది."
                    )
                    AppLanguage.HINDI -> ReminderMessage(
                        title = if (leadMinutes > 0) "$localized में $leadMinutes मिनट बाकी हैं$suffix" else "$localized की नमाज़ का वक़्त हो गया है$suffix",
                        body = if (leadMinutes > 0) "वुज़ू करके सुकून से मस्जिद के लिए निकलें।" else "अल्लाह के लिए थोड़ा सुकून से ठहरें। नमाज़ दिल को हल्का करती है।"
                    )
                    AppLanguage.TAMIL -> ReminderMessage(
                        title = if (leadMinutes > 0) "$localized-க்கு இன்னும் $leadMinutes நிமி.$suffix" else "$localized தொழுகை நேரம் வந்துவிட்டது$suffix",
                        body = if (leadMinutes > 0) "உளூ செய்து அமைதியாகப் பள்ளிவாசலுக்குப் புறப்படுங்கள்." else "அல்லாஹ்வுக்காக அமைதியாக சற்று நில்லுங்கள். தொழுகை இதயத்திற்கு அமைதி தரும்."
                    )
                    AppLanguage.URDU -> ReminderMessage(
                        title = if (leadMinutes > 0) "$localized میں $leadMinutes منٹ باقی ہیں$suffix" else "$localized کی نماز کا وقت ہو گیا ہے$suffix",
                        body = if (leadMinutes > 0) "وضو کر کے سکون سے مسجد کے لیے روانہ ہوں۔" else "اللہ کے لیے چند لمحے سکون سے ٹھہریں۔ نماز دل کو ہلکا اور مطمئن کرتی ہے۔"
                    )
                }
            }
            ReminderKind.UPDATE -> when (language) {
                AppLanguage.ENGLISH -> ReminderMessage(
                    title = "New Noor Learn Update Ready",
                    body = "Tap to open Profile and install the latest release from GitHub."
                )
                AppLanguage.TELUGU -> ReminderMessage(
                    title = "కొత్త నూర్ లెర్న్ అప్‌డేట్ సిద్ధంగా ఉంది",
                    body = "GitHub నుండి కొత్త వెర్షన్ ఇన్‌స్టాల్ చేయడానికి ప్రొఫైల్ తెరవండి."
                )
                AppLanguage.HINDI -> ReminderMessage(
                    title = "नूर लर्न का नया अपडेट तैयार है",
                    body = "नया वर्ज़न इंस्टॉल करने के लिए प्रोफ़ाइल खोलें।"
                )
                AppLanguage.TAMIL -> ReminderMessage(
                    title = "புதிய நூர் லேர்ன் புதுப்பிப்பு தயாராக உள்ளது",
                    body = "புதிய பதிப்பை நிறுவ சுயவிவரத்தைத் திறக்கவும்."
                )
                AppLanguage.URDU -> ReminderMessage(
                    title = "نور لرن کی نئی اپڈیٹ دستیاب ہے",
                    body = "نیا ورژن انسٹال کرنے کے لیے پروفائل کھولیں۔"
                )
            }
            ReminderKind.ANNOUNCEMENT -> when (language) {
                AppLanguage.ENGLISH -> ReminderMessage(
                    title = "Noor Learn Reminder",
                    body = "Open Noor Learn for a calm moment of Qur'an and remembrance."
                )
                AppLanguage.TELUGU -> ReminderMessage(
                    title = "నూర్ లెర్న్ రిమైండర్",
                    body = "ఖురాన్ మరియు జిక్ర్ కోసం నూర్ లెర్న్ తెరవండి."
                )
                AppLanguage.HINDI -> ReminderMessage(
                    title = "नूर लर्न रिमाइंडर",
                    body = "क़ुरआन और ज़िक्र के शांत पल के लिए नूर लर्न खोलें।"
                )
                AppLanguage.TAMIL -> ReminderMessage(
                    title = "நூர் லேர்ன் நினைவூட்டல்",
                    body = "குர்ஆன் மற்றும் திக்ருக்காக நூர் லேர்னைத் திறக்கவும்."
                )
                AppLanguage.URDU -> ReminderMessage(
                    title = "نور لرن ریمائنڈر",
                    body = "قرآن اور ذکر کے پرسکون لمحے کے لیے نور لرن کھولیں۔"
                )
            }
            ReminderKind.TEST -> when (language) {
                AppLanguage.ENGLISH -> ReminderMessage(
                    title = "Time to explore the Qur'an",
                    body = "Your offline Noor Learn reminders are active — no cloud needed."
                )
                AppLanguage.TELUGU -> ReminderMessage(
                    title = "ఖురాన్ చదివే సమయం అయింది",
                    body = "మీ ఆఫ్‌లైన్ నూర్ లెర్న్ రిమైండర్లు పనిచేస్తున్నాయి."
                )
                AppLanguage.HINDI -> ReminderMessage(
                    title = "क़ुरआन पढ़ने का समय है",
                    body = "आपके ऑफ़लाइन नूर लर्न रिमाइंडर सक्रिय हैं।"
                )
                AppLanguage.TAMIL -> ReminderMessage(
                    title = "குர்ஆனை அறியும் நேரம் இது",
                    body = "உங்கள் ஆஃப்லைன் நூர் லேர்ன் நினைவூட்டல்கள் செயல்படுகின்றன."
                )
                AppLanguage.URDU -> ReminderMessage(
                    title = "قرآن پڑھنے اور سمجھنے کا وقت ہے",
                    body = "آپ کے آف لائن نور لرن ریمائنڈر فعال ہیں۔"
                )
            }
        }
    }

    private fun quranMessages(language: AppLanguage): List<ReminderMessage> = when (language) {
        AppLanguage.ENGLISH -> listOf(
            ReminderMessage(
                "Time to explore the Qur'an",
                "Even 3 verses can calm your heart today. Open Noor Learn for a quiet pause."
            ),
            ReminderMessage(
                "A small light for your morning",
                "Read one page or listen to a gentle recitation — no rush, just presence."
            ),
            ReminderMessage(
                "One Arabic word closer to the Qur'an",
                "Open Word Builder or your last Surah for just 3 peaceful minutes."
            ),
            ReminderMessage(
                "Your Qur'an companion is waiting",
                "Whenever you feel ready, one small step with Allah's words matters."
            )
        )
        AppLanguage.TELUGU -> listOf(
            ReminderMessage(
                "ఖురాన్ చదివే సమయం అయింది",
                "నేడు 3 ఆయతులు చదివినా మీ హృదయానికి ఎంతో శాంతి లభిస్తుంది."
            ),
            ReminderMessage(
                "ఈ ఉదయానికి చిన్న వెలుగు",
                "ఒక పేజీ చదవండి లేదా ఖిరాత్ వినండి — తొందర లేదు, ప్రశాంతంగా చదవండి."
            ),
            ReminderMessage(
                "ఖురాన్‌కు మరో అడుగు దగ్గరగా",
                "వర్డ్ బిల్డర్ లేదా మీ చివరి సూరాను 3 నిమిషాలు తెరవండి."
            ),
            ReminderMessage(
                "మీ ఖురాన్ సహచరుడు సిద్ధంగా ఉంది",
                "మీకు వీలైనప్పుడు అల్లాహ్ మాటలతో ఒక్క చిన్న అడుగు ఎంతో విలువైనది."
            )
        )
        AppLanguage.HINDI -> listOf(
            ReminderMessage(
                "क़ुरआन पढ़ने का समय है",
                "आज सिर्फ़ 3 आयतें भी आपके दिल को सुकून दे सकती हैं।"
            ),
            ReminderMessage(
                "सुबह के लिए एक छोटा-सा नूर",
                "एक सफ़हा पढ़ें या तिलावत सुनें — कोई जल्दी नहीं, बस सुकून से।"
            ),
            ReminderMessage(
                "क़ुरआन से एक लफ़्ज़ और क़रीब",
                "3 मिनट के लिए वर्ड बिल्डर या अपनी पिछली सूरह खोलें।"
            ),
            ReminderMessage(
                "आपका क़ुरआन साथी इंतज़ार में है",
                "जब भी दिल चाहे, अल्लाह के कलाम के साथ एक छोटा क़दम बड़ा होता है।"
            )
        )
        AppLanguage.TAMIL -> listOf(
            ReminderMessage(
                "குர்ஆனை அறியும் நேரம் இது",
                "இன்று 3 வசனங்கள் கூட உங்கள் இதயத்திற்கு அமைதியைத் தரும்."
            ),
            ReminderMessage(
                "காலைக்கான சிறிய ஒளி",
                "ஒரு பக்கம் படியுங்கள் அல்லது ஓதுதலைக் கேளுங்கள் — அவசரமில்லை."
            ),
            ReminderMessage(
                "குர்ஆனுடன் ஒரு வார்த்தை நெருக்கம்",
                "3 நிமிடங்கள் சொல் கட்டமைப்பி அல்லது கடைசி சூராவைத் திறக்கவும்."
            ),
            ReminderMessage(
                "உங்கள் குர்ஆன் துணை தயாராக உள்ளது",
                "அல்லாஹ்வின் வசனங்களுடன் ஒரு சிறிய அடியும் மிகப் பெரியது."
            )
        )
        AppLanguage.URDU -> listOf(
            ReminderMessage(
                "قرآن پڑھنے اور سمجھنے کا وقت ہے",
                "آج صرف 3 آیات بھی آپ کے دل کو گہرا سکون دے سکتی ہیں۔"
            ),
            ReminderMessage(
                "آپ کی صبح کے لیے ہلکی سی روشنی",
                "ایک صفحہ پڑھیں یا تلاوت سنیں — کوئی جلدی نہیں، بس اطمینان سے۔"
            ),
            ReminderMessage(
                "قرآن سے ایک لفظ اور قریب",
                "صرف 3 منٹ کے لیے ورڈ بلڈر یا اپنی پچھلی سورہ کھولیں۔"
            ),
            ReminderMessage(
                "آپ کا قرآن ساتھی منتظر ہے",
                "جب بھی دل چاہے، اللہ کے کلام کے ساتھ ایک چھوٹا قدم بہت قیمتی ہے۔"
            )
        )
    }

    private fun heartMessages(language: AppLanguage): List<ReminderMessage> = when (language) {
        AppLanguage.ENGLISH -> listOf(
            ReminderMessage(
                "How is your heart right now?",
                "Take 60 quiet seconds to breathe, remember Allah, and reset your day."
            ),
            ReminderMessage(
                "Carrying a heavy thought today?",
                "Tap to open your Heart Sanctuary for gentle verses and calm dhikr."
            ),
            ReminderMessage(
                "Midday pause with Allah",
                "Say SubhanAllah, Alhamdulillah, Allahu Akbar — even three times softly."
            )
        )
        AppLanguage.TELUGU -> listOf(
            ReminderMessage(
                "ఇప్పుడు మీ హృదయం ఎలా ఉంది?",
                "60 సెకన్లు ప్రశాంతంగా ఊపిరి పీల్చుకుని అల్లాహ్‌ను స్మరించండి."
            ),
            ReminderMessage(
                "మనసు కొంచెం భారంగా ఉందా?",
                "శాంతినిచ్చే ఆయతులు మరియు జిక్ర్ కోసం హార్ట్ శాంక్చువరీ తెరవండి."
            ),
            ReminderMessage(
                "మధ్యాహ్న ప్రశాంత విరామం",
                "సుబ్‌హానల్లాహ్, అల్‌హమ్‌దులిల్లాహ్, అల్లాహు అక్బర్ అని నెమ్మదిగా చెప్పండి."
            )
        )
        AppLanguage.HINDI -> listOf(
            ReminderMessage(
                "अभी आपका दिल कैसा है?",
                "60 सेकंड ठहरें, गहरी सांस लें और अल्लाह को याद करें।"
            ),
            ReminderMessage(
                "क्या आज मन थोड़ा भारी है?",
                "सुकून देने वाली आयतों और ज़िक्र के लिए हार्ट सैंक्चुअरी खोलें।"
            ),
            ReminderMessage(
                "दोपहर का एक सुकून भरा विराम",
                "हल्के से सुब्हानअल्लाह, अल्हम्दुलिल्लाह, अल्लाहु अकबर कहें।"
            )
        )
        AppLanguage.TAMIL -> listOf(
            ReminderMessage(
                "இப்போது உங்கள் இதயம் எப்படி இருக்கிறது?",
                "60 வினாடிகள் அமைதியாக மூச்சு விட்டு அல்லாஹ்வை நினைவுகூருங்கள்."
            ),
            ReminderMessage(
                "இன்று மனம் சற்று பாரமாக உள்ளதா?",
                "ஆறுதல் வசனங்கள் மற்றும் திக்ருக்காக இதய அடைக்கலம் திறக்கவும்."
            ),
            ReminderMessage(
                "மதிய நேர அமைதி இடைவெளி",
                "சுப்ஹானல்லாஹ், அல்ஹம்துலில்லாஹ், அல்லாஹு அக்பர் என்று மெதுவாகச் சொல்லுங்கள்."
            )
        )
        AppLanguage.URDU -> listOf(
            ReminderMessage(
                "اس وقت آپ کا دل کیسا ہے؟",
                "60 سیکنڈ سکون سے سانس لیں، اللہ کو یاد کریں اور دل ہلکا کریں۔"
            ),
            ReminderMessage(
                "کیا آج ذہن کچھ بوجھل ہے؟",
                "تسلی بخش آیات اور ذکر کے لیے ہارٹ سینکچوئری کھولیں۔"
            ),
            ReminderMessage(
                "دوپہر کا ایک پرسکون وقفہ",
                "آہستگی سے سبحان اللہ، الحمد للہ، اللہ اکبر کہہ لیں۔"
            )
        )
    }

    private fun eveningMessages(language: AppLanguage): List<ReminderMessage> = when (language) {
        AppLanguage.ENGLISH -> listOf(
            ReminderMessage(
                "Evening gratitude & gentle reflection",
                "Write one small blessing or worry you want to hand over to Allah tonight."
            ),
            ReminderMessage(
                "Before you rest tonight",
                "Let go of what felt heavy today. Your Lord never abandons a sincere heart."
            ),
            ReminderMessage(
                "Close the day with peace",
                "Note one lesson or dua in your private Reflection Journal."
            )
        )
        AppLanguage.TELUGU -> listOf(
            ReminderMessage(
                "సాయంత్రం కృతజ్ఞత మరియు ఆత్మపరిశీలన",
                "ఈరోజు ఒక చిన్న ఆశీర్వాదం లేదా మీ ఆలోచనను అల్లాహ్‌కు అప్పగించండి."
            ),
            ReminderMessage(
                "ఈ రాత్రి విశ్రాంతి తీసుకునే ముందు",
                "మనసులో భారాన్ని వదిలేయండి. అల్లాహ్ నిజాయితీ హృదయాన్ని ఎప్పుడూ వదలరు."
            ),
            ReminderMessage(
                "రోజును శాంతితో ముగించండి",
                "మీ వ్యక్తిగత జర్నల్‌లో ఒక్క చిన్న దుఆ లేదా పాఠం రాయండి."
            )
        )
        AppLanguage.HINDI -> listOf(
            ReminderMessage(
                "शाम का शुक्र और सुकून भरा चिंतन",
                "आज की एक छोटी नेमत या कोई बात जो आप अल्लाह को सौंपना चाहते हैं, लिखें।"
            ),
            ReminderMessage(
                "आज रात सोने से पहले",
                "आज का बोझ उतार दें। अल्लाह सच्चे दिल का साथ कभी नहीं छोड़ते।"
            ),
            ReminderMessage(
                "दिन का समापन शांति के साथ करें",
                "अपने निजी रिफ़्लेक्शन जर्नल में एक छोटी दुआ या सीख लिखें।"
            )
        )
        AppLanguage.TAMIL -> listOf(
            ReminderMessage(
                "மாலை நன்றி மற்றும் அமைதியான சிந்தனை",
                "இன்று கிடைத்த ஒரு சிறிய அருளை அல்லது அல்லாஹ்விடம் ஒப்படைக்க விரும்புவதை எழுதுங்கள்."
            ),
            ReminderMessage(
                "இன்றிரவு ஓய்வெடுக்கும் முன்",
                "இன்றைய பாரத்தை இறக்கி வையுங்கள். அல்லாஹ் உண்மையான இதயத்தை ஒருபோதும் கைவிடமாட்டார்."
            ),
            ReminderMessage(
                "நாளை அமைதியுடன் முடியுங்கள்",
                "உங்கள் தனிப்பட்ட குறிப்பேட்டில் ஒரு சிறிய துஆ அல்லது படிப்பினையை எழுதுங்கள்."
            )
        )
        AppLanguage.URDU -> listOf(
            ReminderMessage(
                "شام کا شکر اور پرسکون غور و فکر",
                "آج کی کوئی ایک نعمت یا دل کی بات لکھیں جو آپ اللہ کے سپرد کرنا چاہتے ہیں۔"
            ),
            ReminderMessage(
                "آج رات آرام کرنے سے پہلے",
                "آج کا بوجھ ہلکا کر دیں۔ اللہ سچے دل کو کبھی تنہا نہیں چھوڑتے۔"
            ),
            ReminderMessage(
                "دن کا اختتام سکون سے کریں",
                "اپنے نجی ریفلیکشن جرنل میں ایک چھوٹی دعا یا سبق لکھیں۔"
            )
        )
    }

    fun showNotification(
        context: Context,
        kind: ReminderKind,
        language: AppLanguage,
        prayerName: String? = null,
        prayerTimeLabel: String? = null,
        leadMinutes: Int = 0,
        titleOverride: String? = null,
        bodyOverride: String? = null
    ): Boolean {
        ensureChannels(context)
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return false
        }

        val message = messageFor(
            kind = kind,
            language = language,
            prayerName = prayerName,
            prayerTimeLabel = prayerTimeLabel,
            leadMinutes = leadMinutes
        )
        val displayTitle = titleOverride?.takeIf { it.isNotBlank() } ?: message.title
        val displayBody = bodyOverride?.takeIf { it.isNotBlank() } ?: message.body

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROUTE, kind.targetRoute)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            kind.notificationId + (prayerName?.hashCode() ?: 0).let { kotlin.math.abs(it) % 97 },
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notifId = if (kind == ReminderKind.PRAYER) {
            kind.notificationId + when (prayerName) {
                "Fajr" -> 1
                "Dhuhr" -> 2
                "Asr" -> 3
                "Maghrib" -> 4
                "Isha" -> 5
                else -> 0
            }
        } else {
            kind.notificationId
        }

        val builder = NotificationCompat.Builder(context, kind.channelId)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setColor(NOOR_EMERALD_INT)
            .setSubText("Noor Learn")
            .setContentTitle(displayTitle)
            .setContentText(displayBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(displayBody))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(
                if (kind == ReminderKind.PRAYER) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )

        loadLogoBitmap(context)?.let { logo ->
            builder.setLargeIcon(logo)
        }

        return try {
            NotificationManagerCompat.from(context).notify(notifId, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showUpdateNotification(context: Context, versionName: String, language: AppLanguage): Boolean {
        val base = messageFor(ReminderKind.UPDATE, language)
        val title = if (language == AppLanguage.ENGLISH) {
            "Noor Learn v$versionName is available"
        } else {
            "${base.title} (v$versionName)"
        }
        return showNotification(
            context = context,
            kind = ReminderKind.UPDATE,
            language = language,
            titleOverride = title,
            bodyOverride = base.body
        )
    }

    fun showAnnouncementNotification(
        context: Context,
        title: String,
        body: String,
        language: AppLanguage,
        targetRoute: String = "dashboard",
        announcementId: String? = null
    ): Boolean {
        ensureChannels(context)
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return false
        }
        val safeRoute = targetRoute.ifBlank { "dashboard" }
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROUTE, safeRoute)
        }
        val reqCode = 4302 + ((announcementId?.hashCode() ?: 0).let { kotlin.math.abs(it) % 97 })
        val contentIntent = PendingIntent.getActivity(
            context,
            reqCode,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = NotificationCompat.Builder(context, CHANNEL_ANNOUNCEMENTS)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setColor(NOOR_EMERALD_INT)
            .setSubText("Noor Learn")
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        loadLogoBitmap(context)?.let { builder.setLargeIcon(it) }
        return try {
            NotificationManagerCompat.from(context).notify(reqCode, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun sendTestNotification(context: Context, language: AppLanguage): Boolean =
        showNotification(context, ReminderKind.TEST, language)
}
