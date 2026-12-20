package com.example.wiring.ui

import com.example.wiring.model.AppLanguage

object AppStrings {
    const val SAFETY_NOTICE_EN =
        "These are approximate values. Final cable and breaker sizes must be verified against IEC or BS 7671 tables or by a licensed electrician. Turn off the main switch before any work."
    const val SAFETY_NOTICE_BN =
        "এগুলো আনুমানিক মান। চূড়ান্ত কেবল ও ব্রেকারের সাইজ অবশ্যই IEC বা BS 7671 টেবিল অনুযায়ী অথবা একজন লাইসেন্সপ্রাপ্ত ইলেকট্রিশিয়ানের মাধ্যমে যাচাই করতে হবে। যেকোনো কাজের আগে মেইন সুইচ বন্ধ করুন।"

    fun t(lang: AppLanguage, bn: String, en: String): String =
        if (lang == AppLanguage.BN) bn else en

    fun formatWatts(watts: Int): String = "%,d W".format(watts)
    fun formatKw(watts: Int): String = "%.2f kW".format(watts / 1000.0)
    fun formatAmps(amps: Double): String = "%.1f A".format(amps)
    fun formatMm2(mm2: Double): String = if (mm2 % 1.0 == 0.0) "${mm2.toInt()}.0 mm²" else "$mm2 mm²"
}
