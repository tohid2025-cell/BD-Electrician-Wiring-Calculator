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

data class Room(
    val id: String,
    val nameBn: String,
    val nameEn: String = nameBn,
    val isDefault: Boolean = false
) {
    fun displayName(lang: AppLanguage): String =
        if (lang == AppLanguage.BN && nameBn.isNotBlank()) nameBn else nameEn.ifBlank { nameBn }
}

fun defaultRooms(): List<Room> = listOf(
    Room(id = "living", nameBn = "বসার ঘর", nameEn = "Living Room", isDefault = true),
    Room(id = "bedroom", nameBn = "শোবার ঘর", nameEn = "Bedroom", isDefault = true),
    Room(id = "kitchen", nameBn = "রান্নাঘর", nameEn = "Kitchen", isDefault = true)
)

data class QuickAddPreset(
    val id: String,
    val labelBn: String,
    val nameEn: String,
    val category: LoadCategory,
    val defaultWatts: Int,
    val defaultHoursPerDay: Double?,
    val isCustom: Boolean = false
)

fun defaultQuickAddPresets(): List<QuickAddPreset> = listOf(
    QuickAddPreset("preset_ac", "AC", "Air Conditioner (AC)", LoadCategory.AC, 1500, 8.0),
    QuickAddPreset("preset_fan", "ফ্যান", "Ceiling Fan", LoadCategory.FAN, 75, 8.0),
    QuickAddPreset("preset_small_fan", "ছোট ফ্যান", "Small Fan", LoadCategory.FAN, 35, 8.0),
    QuickAddPreset("preset_fridge", "ফ্রিজ", "Refrigerator / Fridge", LoadCategory.FRIDGE, 150, 8.0),
    QuickAddPreset("preset_tv", "টিভি", "Television (TV)", LoadCategory.OTHER, 100, 5.0),
    QuickAddPreset("preset_pump", "পানির পাম্প", "Water Pump", LoadCategory.OTHER, 750, 1.0),
    QuickAddPreset("preset_geyser", "গিজার", "Water Geyser", LoadCategory.OTHER, 2000, 1.0),
    QuickAddPreset("preset_microwave", "মাইক্রোওয়েভ", "Microwave Oven", LoadCategory.OTHER, 1200, 1.0),
    QuickAddPreset("preset_led", "LED লাইট", "LED Light", LoadCategory.LIGHT, 10, 6.0),
    QuickAddPreset("preset_custom", "কাস্টম", "Custom Load", LoadCategory.OTHER, 100, null, isCustom = true)
)

data class LoadItem(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val category: LoadCategory,
    val wattageW: Int,
    val quantity: Int,
    val roomId: String = "living",
    val hoursPerDay: Double = 0.0
) {
    val totalWatts: Int get() = wattageW * quantity
    val dailyKwh: Double get() = (totalWatts.toDouble() * hoursPerDay.coerceAtLeast(0.0)) / 1000.0

    fun displayName(lang: AppLanguage): String =
        if (lang == AppLanguage.BN && nameBn.isNotBlank()) nameBn else nameEn.ifBlank { nameBn }
}

data class RoomSummary(
    val room: Room,
    val itemCount: Int,
    val totalWatts: Int,
    val dailyKwh: Double
)

enum class LoadBadgeStatus {
    SAFE,
    NEAR_LIMIT,
    OVER_LIMIT
}

data class TariffSlab(
    val id: String,
    val labelBn: String,
    val minUnit: Int,
    val maxUnit: Int?,
    val rate: Double,
    val minRate: Double = rate,
    val maxRate: Double = rate,
    val uncertain: Boolean = false,
    val noteBn: String = ""
) {
    val effectiveMinRate: Double get() = if (uncertain) minOf(minRate, maxRate) else rate
    val effectiveMaxRate: Double get() = if (uncertain) maxOf(minRate, maxRate) else rate
    val hasRange: Boolean get() = kotlin.math.abs(effectiveMaxRate - effectiveMinRate) > 0.0001
}

data class TariffConfig(
    val updatedDate: String = "2026-06-04",
    val effectiveNoteBn: String = "",
    val currency: String = "Tk",
    val referenceDemandChargePerKw: Double = 42.0,
    val referenceVatPercent: Double = 5.0,
    val slabs: List<TariffSlab> = defaultTariffSlabs(),
    val sources: List<String> = emptyList()
)

fun defaultTariffSlabs(): List<TariffSlab> = listOf(
    TariffSlab(
        id = "slab_0_50",
        labelBn = "0–50 ইউনিট",
        minUnit = 0,
        maxUnit = 50,
        rate = 4.63,
        minRate = 4.63,
        maxRate = 4.63,
        uncertain = false,
        noteBn = "03 জুন 2026-এ 5.32 Tk ঘোষণা করা হলেও 04 জুন 2026 রোলব্যাক করে 4.63 Tk রাখা হয়েছে।"
    ),
    TariffSlab(
        id = "slab_51_75",
        labelBn = "51–75 ইউনিট",
        minUnit = 51,
        maxUnit = 75,
        rate = 5.26,
        minRate = 5.26,
        maxRate = 6.18,
        uncertain = true,
        noteBn = "অনিশ্চিত: 03 জুন 2026-এর রিপোর্টে 6.18 Tk এবং 04 জুন 2026 রোলব্যাকের পর 5.26 Tk উল্লেখ আছে।"
    ),
    TariffSlab("slab_76_200", "76–200 ইউনিট", 76, 200, 8.50),
    TariffSlab("slab_201_300", "201–300 ইউনিট", 201, 300, 9.10),
    TariffSlab("slab_301_400", "301–400 ইউনিট", 301, 400, 9.62),
    TariffSlab("slab_401_600", "401–600 ইউনিট", 401, 600, 15.01),
    TariffSlab("slab_601_plus", "600+ ইউনিট", 601, null, 17.35)
)

data class SlabCharge(
    val slab: TariffSlab,
    val units: Double,
    val minCostTk: Double,
    val maxCostTk: Double
) {
    val hasRange: Boolean get() = kotlin.math.abs(maxCostTk - minCostTk) > 0.004
}

data class BillEstimate(
    val dailyKwh: Double,
    val monthlyUnits: Double,
    val slabCharges: List<SlabCharge>,
    val minMonthlyTk: Double,
    val maxMonthlyTk: Double,
    val minDailyTk: Double,
    val maxDailyTk: Double,
    val hasUncertainty: Boolean,
    val optionalVatPercent: Double? = null,
    val optionalDemandChargeTk: Double? = null
) {
    val hasRange: Boolean get() = kotlin.math.abs(maxMonthlyTk - minMonthlyTk) > 0.004

    val optionalMinVatTk: Double?
        get() = optionalVatPercent?.takeIf { it > 0.0 }?.let { minMonthlyTk * it / 100.0 }

    val optionalMaxVatTk: Double?
        get() = optionalVatPercent?.takeIf { it > 0.0 }?.let { maxMonthlyTk * it / 100.0 }

    val optionalMinTotalWithExtrasTk: Double?
        get() = if (optionalMinVatTk != null || (optionalDemandChargeTk != null && optionalDemandChargeTk > 0.0)) {
            minMonthlyTk + (optionalMinVatTk ?: 0.0) + (optionalDemandChargeTk ?: 0.0)
        } else null

    val optionalMaxTotalWithExtrasTk: Double?
        get() = if (optionalMaxVatTk != null || (optionalDemandChargeTk != null && optionalDemandChargeTk > 0.0)) {
            maxMonthlyTk + (optionalMaxVatTk ?: 0.0) + (optionalDemandChargeTk ?: 0.0)
        } else null
}

data class ClientProject(
    val id: String,
    val name: String,
    val updatedAtMs: Long,
    val rooms: List<Room>,
    val loads: List<LoadItem>,
    val allowedLoadKw: Double? = null,
    val optionalVatPercent: Double? = null,
    val optionalDemandChargeTk: Double? = null
)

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
    val repoOwner: String = "tohid2025-cell",
    val repoName: String = "BD-Electrician-Wiring-Calculator",
    val branch: String = "main",
    val versionUrl: String = "https://raw.githubusercontent.com/tohid2025-cell/BD-Electrician-Wiring-Calculator/main/config/version.json",
    val settingsUrl: String = "https://raw.githubusercontent.com/tohid2025-cell/BD-Electrician-Wiring-Calculator/main/config/settings.json",
    val wiringRulesUrl: String = "https://raw.githubusercontent.com/tohid2025-cell/BD-Electrician-Wiring-Calculator/main/config/wiring_rules.json",
    val releaseApkUrl: String = "https://github.com/tohid2025-cell/BD-Electrician-Wiring-Calculator/releases/latest/download/app-release.apk",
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
    LoadItem("ac_default", "Air Conditioner (AC)", "এসি (AC)", LoadCategory.AC, 1500, 4, roomId = "bedroom", hoursPerDay = 8.0),
    LoadItem("fan_default", "Ceiling Fan", "সিলিং ফ্যান", LoadCategory.FAN, 75, 4, roomId = "living", hoursPerDay = 10.0),
    LoadItem("led_default", "LED Light", "এলইডি লাইট", LoadCategory.LIGHT, 12, 5, roomId = "living", hoursPerDay = 6.0),
    LoadItem("fridge_default", "Refrigerator / Fridge", "ফ্রিজ", LoadCategory.FRIDGE, 150, 1, roomId = "kitchen", hoursPerDay = 24.0),
    LoadItem("socket_default", "Socket Group", "সকেট গ্রুপ", LoadCategory.SOCKET, 1000, 1, roomId = "kitchen", hoursPerDay = 1.0)
)
