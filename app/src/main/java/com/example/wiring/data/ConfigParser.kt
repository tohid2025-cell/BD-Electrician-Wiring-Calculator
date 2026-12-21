package com.example.wiring.data

import com.example.wiring.model.AppLanguage
import com.example.wiring.model.AppSettings
import com.example.wiring.model.ClientProject
import com.example.wiring.model.LoadCategory
import com.example.wiring.model.LoadItem
import com.example.wiring.model.Room
import com.example.wiring.model.TariffConfig
import com.example.wiring.model.TariffSlab
import com.example.wiring.model.VersionInfo
import com.example.wiring.model.WiringRules
import com.example.wiring.model.defaultRooms
import com.example.wiring.model.defaultSampleLoads
import com.example.wiring.model.defaultTariffSlabs
import org.json.JSONArray
import org.json.JSONObject

object ConfigParser {

    fun parseSettings(jsonStr: String): AppSettings {
        return try {
            val obj = JSONObject(jsonStr)
            val supply = obj.optJSONObject("supply")
            val update = obj.optJSONObject("updateCheck")
            val langStr = obj.optString("defaultLanguage", "bn").lowercase()
            val repoOwner = obj.optString("repoOwner", "tohid2025-cell")
                .takeIf { it.isNotBlank() && !it.contains("<user>") } ?: "tohid2025-cell"
            val repoName = obj.optString("repoName", "BD-Electrician-Wiring-Calculator")
                .takeIf { it.isNotBlank() && !it.contains("<repo>") } ?: "BD-Electrician-Wiring-Calculator"
            val branch = obj.optString("branch", "main").ifBlank { "main" }
            val defaultBaseRaw = "https://raw.githubusercontent.com/$repoOwner/$repoName/$branch/config"
            val defaultApkUrl = "https://github.com/$repoOwner/$repoName/releases/latest/download/app-release.apk"

            AppSettings(
                repoOwner = repoOwner,
                repoName = repoName,
                branch = branch,
                versionUrl = update?.optString("versionUrl")
                    ?.takeIf { it.isNotBlank() && !it.contains("<user>") && !it.contains("<repo>") }
                    ?: "$defaultBaseRaw/version.json",
                settingsUrl = update?.optString("settingsUrl")
                    ?.takeIf { it.isNotBlank() && !it.contains("<user>") && !it.contains("<repo>") }
                    ?: "$defaultBaseRaw/settings.json",
                wiringRulesUrl = update?.optString("wiringRulesUrl")
                    ?.takeIf { it.isNotBlank() && !it.contains("<user>") && !it.contains("<repo>") }
                    ?: "$defaultBaseRaw/wiring_rules.json",
                releaseApkUrl = update?.optString("releaseApkUrl")
                    ?.takeIf { it.isNotBlank() && !it.contains("<user>") && !it.contains("<repo>") }
                    ?: defaultApkUrl,
                releaseApkAssetName = update?.optString("releaseApkAssetName")
                    ?.takeIf { it.isNotBlank() }
                    ?: "app-release.apk",
                defaultLanguage = if (langStr == "en") AppLanguage.EN else AppLanguage.BN,
                sanctionedLoadLimitW = supply?.optInt("sanctionedLoadLimitW", 5000) ?: 5000,
                diversityFactor = supply?.optDouble("diversityFactor", 0.75) ?: 0.75,
                supplyVoltageV = supply?.optInt("voltageV", 230) ?: 230
            )
        } catch (_: Exception) {
            AppSettings()
        }
    }

    fun parseWiringRules(jsonStr: String): WiringRules {
        return try {
            val obj = JSONObject(jsonStr)
            val lfObj = obj.optJSONObject("lightFanGroup")
            val mainObj = obj.optJSONObject("mainLine")

            val stdMcbs = parseIntList(obj.optJSONArray("standardMcbRatingsA"))
                .ifEmpty { listOf(6, 10, 16, 20, 25, 32) }
            val cableMap = parseCableMap(obj.optJSONObject("cableSizeMappingMm2"))
                .ifEmpty { WiringRules().cableSizeMappingMm2 }

            val mainMcbs = parseIntList(obj.optJSONArray("mainMcbRatingsA"))
                .ifEmpty { listOf(16, 20, 25, 32, 40, 50, 63, 80, 100) }
            val mainCableMap = parseCableMap(obj.optJSONObject("mainCableSizeMappingMm2"))
                .ifEmpty { WiringRules().mainCableSizeMappingMm2 }

            val loads = parseLoadsArray(obj.optJSONArray("defaultLoads"))
                .ifEmpty { defaultSampleLoads() }

            WiringRules(
                supplyVoltageV = obj.optInt("supplyVoltageV", 230),
                safetyMarginFactor = obj.optDouble("safetyMarginFactor", 1.25),
                conductorsPerCircuit = obj.optString("conductorsPerCircuit", "2 + E"),
                conductorsDescriptionEn = obj.optString(
                    "conductorsDescriptionEn",
                    "2 conductors (Live + Neutral) + Earth"
                ),
                conductorsDescriptionBn = obj.optString(
                    "conductorsDescriptionBn",
                    "২টি কন্ডাক্টর (লাইভ + নিউট্রাল) + আর্থিং"
                ),
                lightFanMaxWatts = lfObj?.optInt("maxWatts", 1000) ?: 1000,
                lightFanMaxPoints = lfObj?.optInt("maxPoints", 10) ?: 10,
                defaultDiversityFactor = mainObj?.optDouble("defaultDiversityFactor", 0.75) ?: 0.75,
                sanctionedLoadLimitW = mainObj?.optInt("sanctionedLoadLimitW", 5000) ?: 5000,
                mainSourceNoteEn = mainObj?.optString(
                    "sourceNoteEn",
                    "From meter / cut-out side, after the main MCB to the Distribution Board (DB)."
                ) ?: WiringRules().mainSourceNoteEn,
                mainSourceNoteBn = mainObj?.optString(
                    "sourceNoteBn",
                    "মিটার / কাট-আউট দিক থেকে, মেইন MCB-এর পর ডিস্ট্রিবিউশন বোর্ড (DB) পর্যন্ত।"
                ) ?: WiringRules().mainSourceNoteBn,
                standardMcbRatingsA = stdMcbs,
                cableSizeMappingMm2 = cableMap,
                mainMcbRatingsA = mainMcbs,
                mainCableSizeMappingMm2 = mainCableMap,
                defaultLoads = loads
            )
        } catch (_: Exception) {
            WiringRules()
        }
    }

    fun parseTariff(jsonStr: String): TariffConfig {
        return try {
            val obj = JSONObject(jsonStr)
            val slabsArr = obj.optJSONArray("slabs")
            val slabs = buildList {
                if (slabsArr != null) {
                    for (i in 0 until slabsArr.length()) {
                        val s = slabsArr.optJSONObject(i) ?: continue
                        val rate = s.optDouble("rate", 0.0)
                        val minRate = s.optDouble("minRate", rate)
                        val maxRate = s.optDouble("maxRate", rate)
                        val maxUnitVal = if (s.isNull("maxUnit")) null else s.optInt("maxUnit").takeIf { it > 0 }
                        add(
                            TariffSlab(
                                id = s.optString("id", "slab_$i"),
                                labelBn = s.optString("labelBn", ""),
                                minUnit = s.optInt("minUnit", 0),
                                maxUnit = maxUnitVal,
                                rate = rate,
                                minRate = minRate,
                                maxRate = maxRate,
                                uncertain = s.optBoolean("uncertain", false),
                                noteBn = s.optString("noteBn", "")
                            )
                        )
                    }
                }
            }.ifEmpty { defaultTariffSlabs() }

            val sourcesArr = obj.optJSONArray("sources")
            val sources = buildList {
                if (sourcesArr != null) {
                    for (i in 0 until sourcesArr.length()) {
                        val src = sourcesArr.optString(i).trim()
                        if (src.isNotEmpty()) add(src)
                    }
                }
            }

            TariffConfig(
                updatedDate = obj.optString("updatedDate", "2026-06-04"),
                effectiveNoteBn = obj.optString("effectiveNoteBn", ""),
                currency = obj.optString("currency", "Tk"),
                referenceDemandChargePerKw = obj.optDouble("referenceDemandChargePerKw", 42.0),
                referenceVatPercent = obj.optDouble("referenceVatPercent", 5.0),
                slabs = slabs,
                sources = sources
            )
        } catch (_: Exception) {
            TariffConfig()
        }
    }

    fun encodeTariff(tariff: TariffConfig): String {
        val slabsArr = JSONArray()
        tariff.slabs.forEach { s ->
            slabsArr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("labelBn", s.labelBn)
                    put("minUnit", s.minUnit)
                    if (s.maxUnit != null) put("maxUnit", s.maxUnit) else put("maxUnit", JSONObject.NULL)
                    put("rate", s.rate)
                    put("minRate", s.minRate)
                    put("maxRate", s.maxRate)
                    put("uncertain", s.uncertain)
                    put("noteBn", s.noteBn)
                }
            )
        }
        val sourcesArr = JSONArray()
        tariff.sources.forEach { sourcesArr.put(it) }
        return JSONObject().apply {
            put("updatedDate", tariff.updatedDate)
            put("effectiveNoteBn", tariff.effectiveNoteBn)
            put("currency", tariff.currency)
            put("referenceDemandChargePerKw", tariff.referenceDemandChargePerKw)
            put("referenceVatPercent", tariff.referenceVatPercent)
            put("slabs", slabsArr)
            put("sources", sourcesArr)
        }.toString()
    }

    fun parseVersionInfo(jsonStr: String): VersionInfo? {
        return try {
            val obj = JSONObject(jsonStr)
            val code = obj.optInt("versionCode", -1)
            val name = obj.optString("versionName", "")
            val url = obj.optString("apkUrl", "")
            if (code <= 0 || name.isBlank()) return null
            VersionInfo(
                versionCode = code,
                versionName = name,
                apkUrl = url,
                changelogBn = obj.optString("changelog_bn", ""),
                changelogEn = obj.optString("changelog_en", "")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun encodeLoads(loads: List<LoadItem>): String = encodeLoadsArray(loads).toString()

    private fun encodeLoadsArray(loads: List<LoadItem>): JSONArray {
        val arr = JSONArray()
        loads.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("nameEn", item.nameEn)
                put("nameBn", item.nameBn)
                put("category", item.category.name)
                put("wattageW", item.wattageW)
                put("quantity", item.quantity)
                put("roomId", item.roomId)
                put("hoursPerDay", item.hoursPerDay)
            }
            arr.put(obj)
        }
        return arr
    }

    fun decodeLoads(jsonStr: String): List<LoadItem>? {
        return try {
            val list = parseLoadsArray(JSONArray(jsonStr))
            list.ifEmpty { null }
        } catch (_: Exception) {
            null
        }
    }

    fun decodeLoadsAllowEmpty(jsonStr: String): List<LoadItem> {
        return try {
            if (jsonStr.isBlank()) emptyList()
            else parseLoadsArray(JSONArray(jsonStr))
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun encodeRooms(rooms: List<Room>): String = encodeRoomsArray(rooms).toString()

    private fun encodeRoomsArray(rooms: List<Room>): JSONArray {
        val arr = JSONArray()
        rooms.forEach { room ->
            arr.put(
                JSONObject().apply {
                    put("id", room.id)
                    put("nameBn", room.nameBn)
                    put("nameEn", room.nameEn)
                    put("isDefault", room.isDefault)
                }
            )
        }
        return arr
    }

    fun decodeRooms(jsonStr: String): List<Room>? {
        return try {
            val arr = JSONArray(jsonStr)
            val list = parseRoomsArray(arr)
            list.ifEmpty { null }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseRoomsArray(arr: JSONArray?): List<Room> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val id = o.optString("id").trim()
                val bn = o.optString("nameBn").trim()
                if (id.isNotEmpty() && bn.isNotEmpty()) {
                    add(
                        Room(
                            id = id,
                            nameBn = bn,
                            nameEn = o.optString("nameEn", bn).ifBlank { bn },
                            isDefault = o.optBoolean("isDefault", false)
                        )
                    )
                }
            }
        }
    }

    fun encodeProjects(projects: List<ClientProject>): String {
        val arr = JSONArray()
        projects.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("updatedAtMs", p.updatedAtMs)
                    put("rooms", encodeRoomsArray(p.rooms))
                    put("loads", encodeLoadsArray(p.loads))
                    if (p.allowedLoadKw != null) put("allowedLoadKw", p.allowedLoadKw)
                    if (p.optionalVatPercent != null) put("optionalVatPercent", p.optionalVatPercent)
                    if (p.optionalDemandChargeTk != null) put("optionalDemandChargeTk", p.optionalDemandChargeTk)
                }
            )
        }
        return arr.toString()
    }

    fun decodeProjects(jsonStr: String): List<ClientProject> {
        return try {
            val arr = JSONArray(jsonStr)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id").trim()
                    val name = o.optString("name").trim()
                    if (id.isEmpty() || name.isEmpty()) continue
                    val rooms = parseRoomsArray(o.optJSONArray("rooms")).ifEmpty { defaultRooms() }
                    val loads = parseLoadsArray(o.optJSONArray("loads"))
                    val allowed = if (o.has("allowedLoadKw") && !o.isNull("allowedLoadKw")) {
                        o.optDouble("allowedLoadKw").takeIf { it > 0.0 }
                    } else null
                    val vat = if (o.has("optionalVatPercent") && !o.isNull("optionalVatPercent")) {
                        o.optDouble("optionalVatPercent").takeIf { it >= 0.0 }
                    } else null
                    val demand = if (o.has("optionalDemandChargeTk") && !o.isNull("optionalDemandChargeTk")) {
                        o.optDouble("optionalDemandChargeTk").takeIf { it >= 0.0 }
                    } else null
                    add(
                        ClientProject(
                            id = id,
                            name = name,
                            updatedAtMs = o.optLong("updatedAtMs", 0L),
                            rooms = rooms,
                            loads = loads,
                            allowedLoadKw = allowed,
                            optionalVatPercent = vat,
                            optionalDemandChargeTk = demand
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseLoadsArray(arr: JSONArray?): List<LoadItem> {
        if (arr == null) return emptyList()
        val result = mutableListOf<LoadItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val catStr = o.optString("category", "OTHER").uppercase()
            val cat = runCatching { LoadCategory.valueOf(catStr) }.getOrDefault(LoadCategory.OTHER)
            val watts = o.optInt("wattageW", 0).coerceAtLeast(1)
            val qty = o.optInt("quantity", 1).coerceAtLeast(1)
            val roomId = o.optString("roomId", "").ifBlank {
                when (cat) {
                    LoadCategory.AC -> "bedroom"
                    LoadCategory.FRIDGE, LoadCategory.SOCKET -> "kitchen"
                    else -> "living"
                }
            }
            val defaultHours = if (o.has("hoursPerDay") && !o.isNull("hoursPerDay")) {
                o.optDouble("hoursPerDay", 0.0).coerceIn(0.0, 24.0)
            } else {
                when (cat) {
                    LoadCategory.AC -> 8.0
                    LoadCategory.FAN -> 8.0
                    LoadCategory.LIGHT -> 6.0
                    LoadCategory.FRIDGE -> 8.0
                    LoadCategory.SOCKET -> 1.0
                    LoadCategory.OTHER -> 2.0
                }
            }
            result.add(
                LoadItem(
                    id = o.optString("id", "item_$i"),
                    nameEn = o.optString("nameEn", "Load"),
                    nameBn = o.optString("nameBn", o.optString("nameEn", "লোড")),
                    category = cat,
                    wattageW = watts,
                    quantity = qty,
                    roomId = roomId,
                    hoursPerDay = defaultHours
                )
            )
        }
        return result
    }

    private fun parseIntList(arr: JSONArray?): List<Int> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val value = arr.optInt(i, -1)
                if (value > 0) add(value)
            }
        }
    }

    private fun parseCableMap(obj: JSONObject?): Map<Int, Double> {
        if (obj == null) return emptyMap()
        val map = linkedMapOf<Int, Double>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val amps = key.toIntOrNull() ?: continue
            val mm2 = obj.optDouble(key, -1.0)
            if (mm2 > 0) map[amps] = mm2
        }
        return map
    }
}
