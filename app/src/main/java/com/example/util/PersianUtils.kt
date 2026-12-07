package com.example.util

import java.text.NumberFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object PersianUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '0'..'9' -> sb.append(persianDigits[ch - '0'])
                in '٠'..'٩' -> sb.append(persianDigits[ch - '٠'])
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append(('0' + (ch - '۰')))
                in '٠'..'٩' -> sb.append(('0' + (ch - '٠')))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalizePersian(text: String): String {
        val normalized = text
            .replace('ي', 'ی')
            .replace('ى', 'ی')
            .replace('ك', 'ک')
            .replace('ة', 'ه')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('ؤ', 'و')
            .replace("\u200C", " ")
            .trim()
            .lowercase(Locale.ROOT)
        return toEnglishDigits(normalized)
    }

    fun formatToman(amount: Int): String {
        val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount)
        return "${toPersianDigits(formatted)} تومان"
    }

    fun formatNumber(num: Int): String {
        val formatted = NumberFormat.getNumberInstance(Locale.US).format(num)
        return toPersianDigits(formatted)
    }

    fun isValidIranianMobile(input: String): Boolean {
        val english = toEnglishDigits(input).replace(" ", "").replace("-", "")
        return Regex("^(09|\\+989|00989)\\d{9}$").matches(english)
    }

    private val jalaliMonths = arrayOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    fun toJalaliDate(date: Date = Date(), withMonthName: Boolean = false): String {
        val cal = Calendar.getInstance().apply { time = date }
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)

        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }

        return if (withMonthName) {
            toPersianDigits("$jd ${jalaliMonths[jm - 1]} $jy")
        } else {
            val mStr = jm.toString().padStart(2, '0')
            val dStr = jd.toString().padStart(2, '0')
            toPersianDigits("$jy/$mStr/$dStr")
        }
    }

    fun toJalaliDateTime(date: Date = Date()): String {
        val cal = Calendar.getInstance().apply { time = date }
        val hh = cal.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
        val mm = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
        return "${toJalaliDate(date)} • ${toPersianDigits("$hh:$mm")}"
    }
}

data class DistrictPoint(
    val city: String,
    val district: String,
    val latitude: Double,
    val longitude: Double
)

interface IranianMapAdapter {
    val providerName: String
    fun availableDistricts(city: String): List<DistrictPoint>
    fun reverseGeocode(lat: Double, lng: Double): String
    fun calculateDistanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double
    fun estimateDeliveryMinutes(distanceKm: Double): Int
}

class NeshanBaladMapAdapter : IranianMapAdapter {
    override val providerName: String = "نقشه بومی نشان / بلد"

    private val points = listOf(
        DistrictPoint("تهران", "ولیعصر - پارک ساعی", 35.7367, 51.4094),
        DistrictPoint("تهران", "سعادت‌آباد", 35.7819, 51.3752),
        DistrictPoint("تهران", "ونک", 35.7575, 51.4100),
        DistrictPoint("تهران", "یوسف‌آباد", 35.7311, 51.4021),
        DistrictPoint("تهران", "تجریش", 35.8065, 51.4288),
        DistrictPoint("تهران", "تهرانپارس", 35.7393, 51.5293),
        DistrictPoint("تهران", "شهرک غرب", 35.7591, 51.3758),
        DistrictPoint("اصفهان", "چهارباغ بالا", 32.6334, 51.6680),
        DistrictPoint("اصفهان", "مرداویج", 32.6251, 51.6627),
        DistrictPoint("شیراز", "معالی‌آباد", 29.6710, 52.4638),
        DistrictPoint("مشهد", "بلوار وکیل‌آباد", 36.3220, 59.5126)
    )

    override fun availableDistricts(city: String): List<DistrictPoint> {
        val filtered = points.filter { it.city == city }
        return if (filtered.isEmpty()) points.filter { it.city == "تهران" } else filtered
    }

    override fun reverseGeocode(lat: Double, lng: Double): String {
        val nearest = points.minByOrNull { calculateDistanceKm(lat, lng, it.latitude, it.longitude) }
        return nearest?.let { "${it.city}، محله ${it.district}" } ?: "تهران، محدوده مرکزی"
    }

    override fun calculateDistanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val earthRadius = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (earthRadius * c * 10.0).roundToInt() / 10.0
    }

    override fun estimateDeliveryMinutes(distanceKm: Double): Int {
        return (18 + (distanceKm * 4.5).roundToInt()).coerceIn(20, 75)
    }
}

data class PaymentResult(
    val verified: Boolean,
    val gatewayRef: String,
    val providerName: String,
    val message: String
)

interface IranianPaymentAdapter {
    val gatewayTitle: String
    fun initiateAndVerify(amountToman: Int, simulateSuccess: Boolean = true): PaymentResult
}

class ModularShetabGatewayAdapter : IranianPaymentAdapter {
    override val gatewayTitle: String = "درگاه شاپرک (زرین‌پال / به‌پرداخت)"

    override fun initiateAndVerify(amountToman: Int, simulateSuccess: Boolean): PaymentResult {
        val refCode = "SHP-${(100000..999999).random()}"
        return if (simulateSuccess) {
            PaymentResult(
                verified = true,
                gatewayRef = refCode,
                providerName = gatewayTitle,
                message = "تراکنش به مبلغ ${PersianUtils.formatToman(amountToman)} با موفقیت در سرور تأیید شد."
            )
        } else {
            PaymentResult(
                verified = false,
                gatewayRef = refCode,
                providerName = gatewayTitle,
                message = "پرداخت توسط کاربر لغو شد یا از سمت بانک ناموفق بود."
            )
        }
    }
}
