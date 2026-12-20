package com.example.wiring.model

enum class AppLanguage(val code: String) {
    BN("bn"),
    EN("en");

    fun label(): String = if (this == BN) "বাংলা" else "EN"
}

enum class LoadCategory {
    AC,
    LIGHT,
    FAN,
    FRIDGE,
    SOCKET,
    OTHER
}

data class LoadItem(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val category: LoadCategory,
    val wattageW: Int,
    val quantity: Int
) {
    val totalWatts: Int get() = wattageW * quantity

    fun displayName(lang: AppLanguage): String =
        if (lang == AppLanguage.BN && nameBn.isNotBlank()) nameBn else nameEn.ifBlank { nameBn }
}

data class WiringRules(
    val supplyVoltageV: Int = 230,
    val safetyMarginFactor: Double = 1.25,
    val conductorsPerCircuit: String = "2 + E",
    val conductorsDescriptionEn: String = "2 conductors (Live + Neutral) + Earth",
    val conductorsDescriptionBn: String = "২টি কন্ডাক্টর (লাইভ + নিউট্রাল) + আর্থিং",
    val lightFanMaxWatts: Int = 1000,
    val lightFanMaxPoints: Int = 10,
    val defaultDiversityFactor: Double = 0.75,
    val sanctionedLoadLimitW: Int = 5000,
    val mainSourceNoteEn: String = "From meter / cut-out side, after the main MCB to the Distribution Board (DB).",
    val mainSourceNoteBn: String = "মিটার / কাট-আউট দিক থেকে, মেইন MCB-এর পর ডিস্ট্রিবিউশন বোর্ড (DB) পর্যন্ত।",
    val standardMcbRatingsA: List<Int> = listOf(6, 10, 16, 20, 25, 32),
    val cableSizeMappingMm2: Map<Int, Double> = mapOf(
        6 to 1.0,
        10 to 1.5,
        16 to 2.5,
        20 to 4.0,
        25 to 4.0,
        32 to 6.0
    ),
    val mainMcbRatingsA: List<Int> = listOf(16, 20, 25, 32, 40, 50, 63, 80, 100),
    val mainCableSizeMappingMm2: Map<Int, Double> = mapOf(
        16 to 2.5,
        20 to 4.0,
        25 to 4.0,
        32 to 6.0,
        40 to 10.0,
        50 to 10.0,
        63 to 16.0,
        80 to 25.0,
        100 to 35.0
    ),
    val defaultLoads: List<LoadItem> = defaultSampleLoads()
)

data class AppSettings(
    val repoOwner: String = "<user>",
    val repoName: String = "<repo>",
    val branch: String = "main",
    val versionUrl: String = "https://raw.githubusercontent.com/<user>/<repo>/main/config/version.json",
    val settingsUrl: String = "https://raw.githubusercontent.com/<user>/<repo>/main/config/settings.json",
    val wiringRulesUrl: String = "https://raw.githubusercontent.com/<user>/<repo>/main/config/wiring_rules.json",
    val releaseApkAssetName: String = "app-release.apk",
    val defaultLanguage: AppLanguage = AppLanguage.BN,
    val sanctionedLoadLimitW: Int = 5000,
    val diversityFactor: Double = 0.75,
    val supplyVoltageV: Int = 230
)

data class CircuitResult(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val category: LoadCategory,
    val points: Int,
    val loadWatts: Int,
    val rawCurrentA: Double,
    val designCurrentA: Double,
    val mcbRatingA: Int,
    val cableSizeMm2: Double,
    val conductors: String,
    val exceedsStandardMax: Boolean = false
) {
    fun displayName(lang: AppLanguage): String = if (lang == AppLanguage.BN) nameBn else nameEn
}

data class MainLineResult(
    val totalConnectedWatts: Int,
    val totalPoints: Int,
    val diversityFactor: Double,
    val diversifiedWatts: Double,
    val rawConnectedCurrentA: Double,
    val diversifiedCurrentA: Double,
    val designCurrentA: Double,
    val mainMcbRatingA: Int,
    val mainCableSizeMm2: Double,
    val conductors: String,
    val sanctionedLoadLimitW: Int,
    val exceedsSanctionedLoad: Boolean,
    val diversifiedExceedsSanctionedLoad: Boolean,
    val exceedsMainMax: Boolean
)

data class WiringPlan(
    val circuits: List<CircuitResult>,
    val mainLine: MainLineResult,
    val rulesUsed: WiringRules
)

data class VersionInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val changelogBn: String,
    val changelogEn: String
)

fun defaultSampleLoads(): List<LoadItem> = listOf(
    LoadItem("ac_default", "Air Conditioner (AC)", "এসি (AC)", LoadCategory.AC, 1500, 4),
    LoadItem("fan_default", "Ceiling Fan", "সিলিং ফ্যান", LoadCategory.FAN, 75, 4),
    LoadItem("led_default", "LED Light", "এলইডি লাইট", LoadCategory.LIGHT, 12, 5),
    LoadItem("fridge_default", "Refrigerator / Fridge", "ফ্রিজ", LoadCategory.FRIDGE, 150, 1),
    LoadItem("socket_default", "Socket Group", "সকেট গ্রুপ", LoadCategory.SOCKET, 1000, 1)
)
