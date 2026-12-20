package com.example.wiring.data

import com.example.wiring.model.AppLanguage

enum class ProblemSeverity {
    CRITICAL,
    HIGH,
    MEDIUM
}

data class WiringProblem(
    val id: String,
    val severity: ProblemSeverity,
    val titleEn: String,
    val titleBn: String,
    val summaryEn: String,
    val summaryBn: String,
    val causeEn: String,
    val causeBn: String,
    val actionEn: String,
    val actionBn: String
) {
    fun title(lang: AppLanguage) = if (lang == AppLanguage.BN) titleBn else titleEn
    fun summary(lang: AppLanguage) = if (lang == AppLanguage.BN) summaryBn else summaryEn
    fun cause(lang: AppLanguage) = if (lang == AppLanguage.BN) causeBn else causeEn
    fun action(lang: AppLanguage) = if (lang == AppLanguage.BN) actionBn else actionEn
}

object TroubleshootingData {
    val problems: List<WiringProblem> = listOf(
        WiringProblem(
            id = "overloading",
            severity = ProblemSeverity.CRITICAL,
            titleEn = "Overloading",
            titleBn = "ওভারলোডিং (অতিরিক্ত লোড)",
            summaryEn = "Too many appliances running on one circuit exceeds cable or MCB capacity.",
            summaryBn = "একই সার্কিটে অতিরিক্ত যন্ত্রপাতি চালালে কেবল ও MCB-এর ক্ষমতা ছাড়িয়ে যায়।",
            causeEn = "Connecting ACs, irons, ovens, or multiple heavy sockets to a light/fan circuit or passing the sanctioned load limit.",
            causeBn = "লাইট/ফ্যানের লাইনে এসি, আয়রন, ওভেন বা একাধিক ভারী সকেট যুক্ত করা অথবা অনুমোদিত লোডের চেয়ে বেশি লোড দেওয়া।",
            actionEn = "Split heavy loads onto dedicated circuits with properly matched cable and MCB. Never bypass an MCB or replace it with a larger size without upgrading the cable.",
            actionBn = "ভারী লোডগুলোকে আলাদা সার্কিটে ভাগ করুন এবং সঠিক কেবল ও MCB দিন। কেবল বড় না করে কখনোই বড় মানের MCB লাগাবেন না।"
        ),
        WiringProblem(
            id = "voltage_drop",
            severity = ProblemSeverity.MEDIUM,
            titleEn = "Voltage Drop on Long Runs",
            titleBn = "দীর্ঘ লাইনে ভোল্টেজ ড্রপ",
            summaryEn = "Lights dim, fans run slow, or AC compressors struggle to start far from the DB.",
            summaryBn = "DB থেকে দূরের রুমে লাইট কম জ্বলা, ফ্যান ধীরে ঘোরা বা এসির কম্প্রেসর স্টার্ট হতে সমস্যা হওয়া।",
            causeEn = "Thin copper cables over long conduit runs increase resistance and voltage loss (typically > 3–4%).",
            causeBn = "লম্বা দূরত্বে সরু কেবল ব্যবহার করলে রেজিস্ট্যান্স বাড়ে এবং ভোল্টেজ নষ্ট হয়।",
            actionEn = "Step up one cable size (e.g., 1.5 → 2.5 mm² or 2.5 → 4.0 mm²) for long runs, especially for ACs, motors, and pumps. Verify drop using IEC/BS 7671 tables.",
            actionBn = "দীর্ঘ লাইনে (বিশেষ করে এসি, মোটর, পাম্পে) এক ধাপ মোটা কেবল ব্যবহার করুন (যেমন ১.৫ → ২.৫ বা ২.৫ → ৪.০ mm²)। IEC/BS 7671 টেবিল যাচাই করুন।"
        ),
        WiringProblem(
            id = "loose_connections",
            severity = ProblemSeverity.CRITICAL,
            titleEn = "Loose Connections",
            titleBn = "আলগা সংযোগ (লুজ কানেকশন)",
            summaryEn = "Sparking, flickering power, burnt plastic smell, or scorched switch terminals.",
            summaryBn = "স্পার্কিং, বিদ্যুৎ আসা-যাওয়া করা, প্লাস্টিক পোড়া গন্ধ বা সুইচ/টার্মিনাল কালো হয়ে যাওয়া।",
            causeEn = "Under-tightened MCB screws, twisted bare wire joints without proper connectors, or oxidized copper strands.",
            causeBn = "MCB-এর স্ক্রু ঢিলা থাকা, ঠিকমতো কানেক্টর ছাড়া তার পেঁচানো বা অক্সিডেশন জমে যাওয়া।",
            actionEn = "Turn off the main switch. Strip clean copper, use brass terminal blocks or insulated lugs/ferrules, and torque all DB/MCB and socket screws firmly.",
            actionBn = "মেইন সুইচ বন্ধ করুন। তার পরিষ্কার করে ব্রাস টার্মিনাল/লগ ব্যবহার করুন এবং DB, MCB ও সকেটের সব স্ক্রু শক্ত করে টাইট দিন।"
        ),
        WiringProblem(
            id = "heating",
            severity = ProblemSeverity.CRITICAL,
            titleEn = "Cable & Board Heating",
            titleBn = "কেবল ও বোর্ড অতিরিক্ত গরম হওয়া",
            summaryEn = "Warm DB covers, softened PVC insulation, or discolored socket pins under load.",
            summaryBn = "DB বক্স গরম হওয়া, PVC ইনসুলেশন নরম হয়ে যাওয়া বা সকেট/প্লাগের পিন বিবর্ণ হওয়া।",
            causeEn = "Undersized cable, loose terminal contact resistance, bunched cables in tight conduits, or poor ventilation inside DB.",
            causeBn = "সরু কেবল, আলগা সংযোগ, সরু পাইপে বেশি তার ঠাসাঠাসি করে রাখা বা DB বক্সে বাতাস চলাচল না থাকা।",
            actionEn = "Use a clamp meter to check real current, inspect for dark insulation immediately, widen conduit/DB spacing, and replace damaged cables or weak sockets.",
            actionBn = "ক্ল্যাম্প মিটারে আসল কারেন্ট মাপুন, গলে যাওয়া ইনসুলেশন অবিলম্বে বদলান, পাইপে পর্যাপ্ত ফাঁকা জায়গা রাখুন এবং ক্ষতিগ্রস্ত সকেট পরিবর্তন করুন।"
        ),
        WiringProblem(
            id = "wrong_ac_cable",
            severity = ProblemSeverity.HIGH,
            titleEn = "Wrong Cable for an AC",
            titleBn = "এসির জন্য ভুল কেবল ব্যবহার",
            summaryEn = "AC breaker trips repeatedly or cable melts during peak summer heat.",
            summaryBn = "গরমের সময় এসির ব্রেকার বারবার ট্রিপ করা বা তার গলে যাওয়া।",
            causeEn = "Sharing an AC with sockets/lights, using thin 1.0–1.5 mm² wire on high-wattage/long-run ACs, or ignoring compressor startup surge.",
            causeBn = "লাইট/সকেটের সাথে এসি চালানো, বড়/দূরের এসিতে সরু ১.০–১.৫ mm² তার ব্যবহার করা বা কম্প্রেসর স্টার্টিং কারেন্ট বিবেচনা না করা।",
            actionEn = "Give every AC its own dedicated circuit directly from the DB. Double-check actual rated watts & startup surge — 1.5–2 ton ACs often require 2.5–4.0 mm² copper cable with proper RCBO/MCB and earthing.",
            actionBn = "প্রতিটি এসির জন্য DB থেকে সরাসরি আলাদা সার্কিট দিন। আসল ওয়াট ও স্টার্টিং কারেন্ট যাচাই করুন — ১.৫–২ টন এসিতে সাধারণত ২.৫–৪.০ mm² কেবল ও সঠিক MCB/RCBO প্রয়োজন হয়।"
        ),
        WiringProblem(
            id = "missing_earth",
            severity = ProblemSeverity.CRITICAL,
            titleEn = "Missing Earth Connection",
            titleBn = "আর্থিং না থাকা",
            summaryEn = "Electric shock tingling when touching fridge, geyser, AC body, or metal casing.",
            summaryBn = "ফ্রিজ, গিজার, এসির বডি বা ধাতব অংশে হাত দিলে শক লাগা।",
            causeEn = "Running only 2 wires (Live + Neutral) without a green/yellow earth conductor, or a dry/broken earth pit.",
            causeBn = "সবুজ/হলুদ আর্থিং তার ছাড়াই শুধু ২টি তার (লাইভ + নিউট্রাল) টানা অথবা আর্থিং রড/পিট নষ্ট বা শুকিয়ে যাওয়া।",
            actionEn = "Always run a continuous earth wire (2 + E) to every socket, AC, fridge, and metal DB body. Add an RCD/RCCB (30 mA) and test earth continuity periodically.",
            actionBn = "সব সকেট, এসি, ফ্রিজ ও ধাতব DB-তে অবশ্যই আর্থিং তার (2 + E) দিন। ৩০ mA RCD/RCCB বসান এবং নিয়মিত আর্থিং পরীক্ষা করুন।"
        ),
        WiringProblem(
            id = "nuisance_tripping",
            severity = ProblemSeverity.HIGH,
            titleEn = "Nuisance Tripping",
            titleBn = "বারবার ব্রেকার ট্রিপ করা (Nuisance Tripping)",
            summaryEn = "MCB or RCCB shuts off even when appliances appear normal.",
            summaryBn = "যন্ত্রপাতি ঠিক থাকার পরও ব্রেকার বারবার বন্ধ হয়ে যাওয়া।",
            causeEn = "Wrong MCB curve (e.g., B-type on motors/AC), moisture entering outdoor sockets, weak/aged MCB, neutral-to-earth leakage, or combined loads exceeding 80% continuously.",
            causeBn = "মোটর/এসিতে ভুল কার্ভের MCB, বাইরের সকেটে পানি ঢোকা, পুরোনো/দুর্বল MCB, নিউট্রাল-আর্থ লিকেজ বা সার্কিটে একটানা অতিরিক্ত লোড।",
            actionEn = "Test circuits one by one with insulation/clamp meter. Protect outdoor points against rain, separate damp circuits on RCCB, replace worn MCBs, and match breaker curve/rating to the actual load.",
            actionBn = "প্রতিটি সার্কিট আলাদা করে টেস্ট করুন। বাইরের সকেট বৃষ্টি থেকে রক্ষা করুন, দুর্বল MCB বদলান এবং লোড অনুযায়ী সঠিক কার্ভ ও রেটিংয়ের ব্রেকার ব্যবহার করুন।"
        )
    )
}
