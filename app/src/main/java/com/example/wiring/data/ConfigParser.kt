package com.example.wiring.data

import com.example.wiring.model.AppLanguage
import com.example.wiring.model.AppSettings
import com.example.wiring.model.LoadCategory
import com.example.wiring.model.LoadItem
import com.example.wiring.model.VersionInfo
import com.example.wiring.model.WiringRules
import com.example.wiring.model.defaultSampleLoads
import org.json.JSONArray
import org.json.JSONObject

object ConfigParser {

    fun parseSettings(jsonStr: String): AppSettings {
        return try {
            val obj = JSONObject(jsonStr)
            val supply = obj.optJSONObject("supply")
            val update = obj.optJSONObject("updateCheck")
            val langStr = obj.optString("defaultLanguage", "bn").lowercase()
            AppSettings(
                repoOwner = obj.optString("repoOwner", "<user>"),
                repoName = obj.optString("repoName", "<repo>"),
                branch = obj.optString("branch", "main"),
                versionUrl = update?.optString("versionUrl")
                    ?.takeIf { it.isNotBlank() }
                    ?: "https://raw.githubusercontent.com/<user>/<repo>/main/config/version.json",
                settingsUrl = update?.optString("settingsUrl")
                    ?.takeIf { it.isNotBlank() }
                    ?: "https://raw.githubusercontent.com/<user>/<repo>/main/config/settings.json",
                wiringRulesUrl = update?.optString("wiringRulesUrl")
                    ?.takeIf { it.isNotBlank() }
                    ?: "https://raw.githubusercontent.com/<user>/<repo>/main/config/wiring_rules.json",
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

    fun encodeLoads(loads: List<LoadItem>): String {
        val arr = JSONArray()
        loads.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("nameEn", item.nameEn)
                put("nameBn", item.nameBn)
                put("category", item.category.name)
                put("wattageW", item.wattageW)
                put("quantity", item.quantity)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeLoads(jsonStr: String): List<LoadItem>? {
        return try {
            val list = parseLoadsArray(JSONArray(jsonStr))
            list.ifEmpty { null }
        } catch (_: Exception) {
            null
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
            result.add(
                LoadItem(
                    id = o.optString("id", "item_$i"),
                    nameEn = o.optString("nameEn", "Load"),
                    nameBn = o.optString("nameBn", o.optString("nameEn", "লোড")),
                    category = cat,
                    wattageW = watts,
                    quantity = qty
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
