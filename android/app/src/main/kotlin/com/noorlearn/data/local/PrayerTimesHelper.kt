package com.noorlearn.data.local

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

data class PrayerTime(
    val name: String,
    val time: String, // e.g. "05:12 AM"
    val icon: String,
    val hour: Int,
    val minute: Int
)

/**
 * Per-prayer local Masjid customization:
 * - [offsetsMinutes]: relative +/- minute adjustment (e.g. +5, +10, -5)
 * - [overridesHHMM]: exact user-entered Masjid time (24h `hour to minute`), takes precedence over offset
 * - [reminderLeadMinutes]: how many minutes before prayer time the alert should ring (0, 5, 10, 15)
 */
data class PrayerCustomizations(
    val offsetsMinutes: Map<String, Int> = emptyMap(),
    val overridesHHMM: Map<String, Pair<Int, Int>> = emptyMap(),
    val reminderLeadMinutes: Int = 0
) {
    fun badgeLabelFor(prayerName: String): String? {
        overridesHHMM[prayerName]?.let { return "Custom" }
        val offset = offsetsMinutes[prayerName] ?: 0
        if (offset == 0) return null
        return if (offset > 0) "+${offset}m" else "${offset}m"
    }

    companion object {
        fun parseOffsets(raw: String?): Map<String, Int> {
            if (raw.isNullOrBlank()) return emptyMap()
            return raw.split(",").mapNotNull { token ->
                val parts = token.split(":")
                if (parts.size != 2) return@mapNotNull null
                val name = parts[0].trim()
                val offset = parts[1].trim().toIntOrNull() ?: return@mapNotNull null
                if (name.isBlank() || offset == 0) null else name to offset.coerceIn(-60, 60)
            }.toMap()
        }

        fun formatOffsets(offsets: Map<String, Int>): String =
            offsets.entries
                .filter { it.value != 0 }
                .sortedBy { it.key }
                .joinToString(",") { "${it.key}:${it.value.coerceIn(-60, 60)}" }

        fun parseOverrides(raw: String?): Map<String, Pair<Int, Int>> {
            if (raw.isNullOrBlank()) return emptyMap()
            return raw.split(",").mapNotNull { token ->
                val parts = token.split(":")
                if (parts.size != 3) return@mapNotNull null
                val name = parts[0].trim()
                val hour = parts[1].trim().toIntOrNull() ?: return@mapNotNull null
                val minute = parts[2].trim().toIntOrNull() ?: return@mapNotNull null
                if (name.isBlank() || hour !in 0..23 || minute !in 0..59) null
                else name to (hour to minute)
            }.toMap()
        }

        fun formatOverrides(overrides: Map<String, Pair<Int, Int>>): String =
            overrides.entries
                .sortedBy { it.key }
                .joinToString(",") { (name, hm) ->
                    String.format(Locale.US, "%s:%02d:%02d", name, hm.first.coerceIn(0, 23), hm.second.coerceIn(0, 59))
                }
    }
}

enum class PrayerCalculationMethod(
    val id: String,
    val displayName: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaMinutesAfterMaghrib: Double? = null
) {
    MWL("MWL", "Muslim World League", 18.0, 17.0),
    ISNA("ISNA", "ISNA (North America)", 15.0, 15.0),
    KARACHI("KARACHI", "University of Karachi", 18.0, 18.0),
    MAKKAH("MAKKAH", "Umm al-Qura (Makkah)", 18.5, null, ishaMinutesAfterMaghrib = 90.0),
    EGYPT("EGYPT", "Egyptian General Authority", 19.5, 17.5);

    companion object {
        fun fromId(id: String?): PrayerCalculationMethod =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MWL
    }
}

object PrayerTimesHelper {

    const val DEFAULT_TIMEZONE_ID = "Asia/Kolkata"
    const val DEFAULT_LOCATION_LABEL = "Chennai, India (IST)"
    // Fallback reference: Chennai, India (13.0827° N, 80.2707° E, Asia/Kolkata IST) when GPS is unset
    const val DEFAULT_LATITUDE = 13.0827
    const val DEFAULT_LONGITUDE = 80.2707

    fun defaultCalendar(): Calendar =
        Calendar.getInstance(TimeZone.getTimeZone(DEFAULT_TIMEZONE_ID))

    fun formatTime12Hour(hour: Int, minute: Int): String {
        val safeH = ((hour % 24) + 24) % 24
        val safeM = ((minute % 60) + 60) % 60
        val amPm = if (safeH >= 12) "PM" else "AM"
        val displayHour = when {
            safeH == 0 -> 12
            safeH > 12 -> safeH - 12
            else -> safeH
        }
        return String.format(Locale.US, "%02d:%02d %s", displayHour, safeM, amPm)
    }

    /**
     * Applies local Masjid overrides and minute offsets on top of astronomically calculated times.
     * Overrides take precedence over offsets so users can match their exact neighborhood Masjid clock.
     */
    fun applyCustomizations(
        baseTimes: List<PrayerTime>,
        customizations: PrayerCustomizations
    ): List<PrayerTime> = baseTimes.map { base ->
        val override = customizations.overridesHHMM[base.name]
        if (override != null) {
            val h = override.first.coerceIn(0, 23)
            val m = override.second.coerceIn(0, 59)
            base.copy(hour = h, minute = m, time = formatTime12Hour(h, m))
        } else {
            val offset = (customizations.offsetsMinutes[base.name] ?: 0).coerceIn(-60, 60)
            if (offset == 0) {
                base
            } else {
                val totalMin = (((base.hour * 60 + base.minute + offset) % 1440) + 1440) % 1440
                val h = totalMin / 60
                val m = totalMin % 60
                base.copy(hour = h, minute = m, time = formatTime12Hour(h, m))
            }
        }
    }

    fun getPrayerTimes(
        calendar: Calendar = defaultCalendar(),
        latitude: Double = DEFAULT_LATITUDE,
        longitude: Double = DEFAULT_LONGITUDE,
        timeZoneOffsetHours: Double = calendar.timeZone.getOffset(calendar.timeInMillis) / 3_600_000.0,
        method: PrayerCalculationMethod = PrayerCalculationMethod.MWL,
        isHanafiAsr: Boolean = false,
        customizations: PrayerCustomizations = PrayerCustomizations()
    ): List<PrayerTime> {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - (longitude / (15.0 * 24.0))

        // Solar position at fractional days; iterate once at approximate prayer solar times
        val fajrHours = sunAngleTime(jd, 5.0 / 24.0, latitude, -method.fajrAngle, isMorning = true, timeZoneOffsetHours, longitude)
        val dhuhrHours = midDay(jd, 12.0 / 24.0, timeZoneOffsetHours, longitude) + (2.0 / 60.0)
        val asrHours = asrTime(jd, 15.5 / 24.0, latitude, if (isHanafiAsr) 2.0 else 1.0, timeZoneOffsetHours, longitude)
        val maghribHours = sunAngleTime(jd, 18.0 / 24.0, latitude, -0.833, isMorning = false, timeZoneOffsetHours, longitude)
        val ishaHours = if (method.ishaMinutesAfterMaghrib != null) {
            maghribHours + (method.ishaMinutesAfterMaghrib / 60.0)
        } else {
            sunAngleTime(
                jd,
                19.5 / 24.0,
                latitude,
                -(method.ishaAngle ?: 17.0),
                isMorning = false,
                timeZoneOffsetHours,
                longitude
            )
        }

        val baseTimes = listOf(
            createPrayerTime("Fajr", fajrHours, "Fajr"),
            createPrayerTime("Dhuhr", dhuhrHours, "Dhuhr"),
            createPrayerTime("Asr", asrHours, "Asr"),
            createPrayerTime("Maghrib", maghribHours, "Maghrib"),
            createPrayerTime("Isha", ishaHours, "Isha")
        )
        return applyCustomizations(baseTimes, customizations)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))

        val e = 23.439 - 0.00000036 * d
        val ra = fixHour(atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0)
        // Wrap Equation of Time cleanly to [-12, +12] hours around 0h/24h boundary
        val rawEqt = (q / 15.0) - ra
        val eqt = when {
            rawEqt > 12.0 -> rawEqt - 24.0
            rawEqt < -12.0 -> rawEqt + 24.0
            else -> rawEqt
        }
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        return decl to eqt
    }

    private fun midDay(jd: Double, dayFraction: Double, tz: Double, lon: Double): Double {
        val (_, eqt) = sunPosition(jd + dayFraction)
        val noon = 12.0 + tz - (lon / 15.0) - eqt
        return fixHour(noon)
    }

    private fun sunAngleTime(
        jd: Double,
        dayFraction: Double,
        lat: Double,
        angleDeg: Double,
        isMorning: Boolean,
        tz: Double,
        lon: Double
    ): Double {
        val (decl, _) = sunPosition(jd + dayFraction)
        val noon = midDay(jd, dayFraction, tz, lon)
        val cosT = (sinDeg(angleDeg) - sinDeg(lat) * sinDeg(decl)) / (cosDeg(lat) * cosDeg(decl))
        val clamped = cosT.coerceIn(-1.0, 1.0)
        val t = acosDeg(clamped) / 15.0
        return fixHour(noon + if (isMorning) -t else t)
    }

    private fun asrTime(
        jd: Double,
        dayFraction: Double,
        lat: Double,
        shadowFactor: Double,
        tz: Double,
        lon: Double
    ): Double {
        val (decl, _) = sunPosition(jd + dayFraction)
        // Positive altitude angle above the horizon for Asr shadow factor
        val angle = atanDeg(1.0 / (shadowFactor + tanDeg(abs(lat - decl))))
        return sunAngleTime(jd, dayFraction, lat, angle, isMorning = false, tz, lon)
    }

    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(a: Double): Double {
        val res = a - 24.0 * floor(a / 24.0)
        return if (res < 0) res + 24.0 else res
    }

    private fun sinDeg(d: Double) = sin(d * PI / 180.0)
    private fun cosDeg(d: Double) = cos(d * PI / 180.0)
    private fun tanDeg(d: Double) = tan(d * PI / 180.0)
    private fun asinDeg(x: Double) = asin(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun acosDeg(x: Double) = acos(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun atanDeg(x: Double) = atan(x) * 180.0 / PI
    private fun atan2Deg(y: Double, x: Double) = atan2(y, x) * 180.0 / PI

    private fun createPrayerTime(name: String, fractionalHours: Double, iconTag: String): PrayerTime {
        val totalMinutes = (fixHour(fractionalHours + 0.5 / 60.0) * 60.0).roundToInt() % (24 * 60)
        val hour = totalMinutes / 60
        val minute = totalMinutes % 60
        val amPm = if (hour >= 12) "PM" else "AM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val icon = when (iconTag) {
            "Fajr" -> "Fajr"
            "Dhuhr" -> "Dhuhr"
            "Asr" -> "Asr"
            "Maghrib" -> "Maghrib"
            else -> "Isha"
        }
        val timeString = String.format(Locale.US, "%02d:%02d %s", displayHour, minute, amPm)
        return PrayerTime(name, timeString, icon, hour, minute)
    }

    fun getNextPrayer(calendar: Calendar, times: List<PrayerTime>): Pair<PrayerTime, String> {
        if (times.isEmpty()) {
            val fallback = PrayerTime("Fajr", "05:00 AM", "Fajr", 5, 0)
            return fallback to "0m"
        }
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute = calendar.get(Calendar.MINUTE)
        val currentMinutes = currentHour * 60 + currentMinute

        for (time in times) {
            val prayerMinutes = time.hour * 60 + time.minute
            if (prayerMinutes > currentMinutes) {
                val diff = prayerMinutes - currentMinutes
                val hours = diff / 60
                val mins = diff % 60
                val countdown = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
                return Pair(time, countdown)
            }
        }

        val firstPrayer = times.first()
        val diff = (24 * 60 - currentMinutes) + (firstPrayer.hour * 60 + firstPrayer.minute)
        val hours = diff / 60
        val mins = diff % 60
        val countdown = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
        return Pair(firstPrayer, countdown)
    }
}
