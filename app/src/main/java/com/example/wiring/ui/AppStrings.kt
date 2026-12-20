package com.example.wiring.ui

import com.example.wiring.model.AppLanguage

object AppStrings {
    const val SAFETY_NOTICE_EN =
        "These are approximate values. Final cable and breaker sizes must be verified against IEC or BS 7671 tables or by a licensed electrician. Turn off the main switch before any work."
    const val SAFETY_NOTICE_BN =
        "এগুলো আনুমানিক মান। চূড়ান্ত কেবল ও ব্রেকারের সাইজ অবশ্যই IEC বা BS 7671 টেবিল অনুযায়ী অথবা একজন লাইসেন্সপ্রাপ্ত ইলেকট্রিশিয়ানের মাধ্যমে যাচাই করতে হবে। যেকোনো কাজের আগে মেইন সুইচ বন্ধ করুন।"

    const val OFFICIAL_APK_NOTICE_BN =
        "সতর্কতা: এই অ্যাপটি শুধু এই অফিসিয়াল GitHub রিপো থেকে ডাউনলোড ও আপডেট করুন। অন্য কোনো লিংক বা ফাইল থেকে APK ইনস্টল করবেন না।"

    fun t(lang: AppLanguage, bn: String, en: String): String =
        if (lang == AppLanguage.BN) bn else en

    fun formatWatts(watts: Int): String = "%,d W".format(java.util.Locale.US, watts)
    fun formatKw(watts: Int): String = "%.2f kW".format(java.util.Locale.US, watts / 1000.0)
    fun formatKwh(kwh: Double): String = "%.2f kWh".format(java.util.Locale.US, kwh)
    fun formatUnits(units: Double): String = "%.2f".format(java.util.Locale.US, units)
    fun formatAmps(amps: Double): String = "%.2f A".format(java.util.Locale.US, amps)
    fun formatTk(amount: Double): String = "%.2f Tk".format(java.util.Locale.US, amount)
    fun formatTkRange(min: Double, max: Double): String =
        if (kotlin.math.abs(max - min) < 0.005) {
            formatTk(min)
        } else {
            "%.2f–%.2f Tk".format(java.util.Locale.US, min, max)
        }
    fun formatRateRange(min: Double, max: Double): String =
        if (kotlin.math.abs(max - min) < 0.005) {
            "%.2f Tk".format(java.util.Locale.US, min)
        } else {
            "%.2f–%.2f Tk".format(java.util.Locale.US, min, max)
        }
    fun formatHours(hours: Double): String =
        if (hours % 1.0 == 0.0) "${hours.toInt()}" else "%.1f".format(java.util.Locale.US, hours)
    fun formatMm2(mm2: Double): String = if (mm2 % 1.0 == 0.0) "${mm2.toInt()}.0 mm²" else "$mm2 mm²"
}
