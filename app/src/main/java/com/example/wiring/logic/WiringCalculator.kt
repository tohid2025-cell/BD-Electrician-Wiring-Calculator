package com.example.wiring.logic

import com.example.wiring.model.CircuitResult
import com.example.wiring.model.LoadCategory
import com.example.wiring.model.LoadItem
import com.example.wiring.model.MainLineResult
import com.example.wiring.model.WiringPlan
import com.example.wiring.model.WiringRules

object WiringCalculator {

    fun calculate(loads: List<LoadItem>, rules: WiringRules): WiringPlan {
        val validLoads = loads.filter { it.quantity > 0 && it.wattageW > 0 }
        val circuits = mutableListOf<CircuitResult>()
        val voltage = rules.supplyVoltageV.coerceAtLeast(100)
        val margin = rules.safetyMarginFactor.coerceAtLeast(1.0)
        val maxGroupWatts = rules.lightFanMaxWatts.coerceAtLeast(100)
        val maxGroupPoints = rules.lightFanMaxPoints.coerceAtLeast(1)

        // 1. Dedicated circuit for EACH AC unit
        var acIndex = 1
        validLoads.filter { it.category == LoadCategory.AC }.forEach { item ->
            repeat(item.quantity) {
                val watts = item.wattageW
                circuits.add(
                    buildCircuit(
                        id = "ac_${item.id}_$acIndex",
                        nameEn = "${item.nameEn} #$acIndex",
                        nameBn = "${item.nameBn.ifBlank { "এসি" }} #$acIndex",
                        category = LoadCategory.AC,
                        points = 1,
                        watts = watts,
                        voltage = voltage,
                        margin = margin,
                        rules = rules
                    )
                )
                acIndex++
            }
        }

        // 2. Group Lights and Fans together: max 1,000 W or 10 points per circuit, whichever comes first
        val lightFanPoints = mutableListOf<SinglePoint>()
        validLoads.filter { it.category == LoadCategory.LIGHT || it.category == LoadCategory.FAN }
            .forEach { item ->
                repeat(item.quantity) {
                    lightFanPoints.add(SinglePoint(item.wattageW, item.category))
                }
            }

        var lfGroupIndex = 1
        var currentWatts = 0
        var currentPoints = 0
        var groupLights = 0
        var groupFans = 0

        fun flushLightFanGroup() {
            if (currentPoints == 0) return
            val detailEn = buildGroupDetailEn(groupLights, groupFans)
            val detailBn = buildGroupDetailBn(groupLights, groupFans)
            circuits.add(
                buildCircuit(
                    id = "lf_$lfGroupIndex",
                    nameEn = "Lights & Fans #$lfGroupIndex ($detailEn)",
                    nameBn = "লাইট ও ফ্যান #$lfGroupIndex ($detailBn)",
                    category = if (groupFans >= groupLights) LoadCategory.FAN else LoadCategory.LIGHT,
                    points = currentPoints,
                    watts = currentWatts,
                    voltage = voltage,
                    margin = margin,
                    rules = rules
                )
            )
            lfGroupIndex++
            currentWatts = 0
            currentPoints = 0
            groupLights = 0
            groupFans = 0
        }

        for (pt in lightFanPoints) {
            val exceedsPoints = currentPoints + 1 > maxGroupPoints
            val exceedsWatts = currentPoints > 0 && currentWatts + pt.wattageW > maxGroupWatts
            if (exceedsPoints || exceedsWatts) {
                flushLightFanGroup()
            }
            currentWatts += pt.wattageW
            currentPoints += 1
            if (pt.category == LoadCategory.LIGHT) groupLights++ else groupFans++
            // If a single item alone exceeds maxGroupWatts, flush immediately so it stays isolated
            if (currentWatts >= maxGroupWatts || currentPoints >= maxGroupPoints) {
                flushLightFanGroup()
            }
        }
        flushLightFanGroup()

        // 3. Dedicated Fridge circuit(s)
        var fridgeIndex = 1
        validLoads.filter { it.category == LoadCategory.FRIDGE }.forEach { item ->
            val labelSuffix = if (validLoads.count { it.category == LoadCategory.FRIDGE } > 1) " #$fridgeIndex" else ""
            circuits.add(
                buildCircuit(
                    id = "fridge_${item.id}",
                    nameEn = "${item.nameEn}$labelSuffix",
                    nameBn = "${item.nameBn.ifBlank { "ফ্রিজ" }}$labelSuffix",
                    category = LoadCategory.FRIDGE,
                    points = item.quantity,
                    watts = item.totalWatts,
                    voltage = voltage,
                    margin = margin,
                    rules = rules
                )
            )
            fridgeIndex++
        }

        // 4. Dedicated Socket circuit(s)
        var socketIndex = 1
        validLoads.filter { it.category == LoadCategory.SOCKET }.forEach { item ->
            val labelSuffix = if (validLoads.count { it.category == LoadCategory.SOCKET } > 1) " #$socketIndex" else ""
            circuits.add(
                buildCircuit(
                    id = "socket_${item.id}",
                    nameEn = "${item.nameEn}$labelSuffix",
                    nameBn = "${item.nameBn.ifBlank { "সকেট গ্রুপ" }}$labelSuffix",
                    category = LoadCategory.SOCKET,
                    points = item.quantity,
                    watts = item.totalWatts,
                    voltage = voltage,
                    margin = margin,
                    rules = rules
                )
            )
            socketIndex++
        }

        // 5. Other custom loads get dedicated circuits
        validLoads.filter { it.category == LoadCategory.OTHER }.forEach { item ->
            circuits.add(
                buildCircuit(
                    id = "other_${item.id}",
                    nameEn = item.nameEn,
                    nameBn = item.nameBn.ifBlank { item.nameEn },
                    category = LoadCategory.OTHER,
                    points = item.quantity,
                    watts = item.totalWatts,
                    voltage = voltage,
                    margin = margin,
                    rules = rules
                )
            )
        }

        // 6. Main line sizing from total connected load with diversity factor
        val totalWatts = circuits.sumOf { it.loadWatts }
        val totalPoints = circuits.sumOf { it.points }
        val diversity = rules.defaultDiversityFactor.coerceIn(0.3, 1.0)
        val diversifiedWatts = totalWatts * diversity
        val rawConnectedCurrent = totalWatts.toDouble() / voltage.toDouble()
        val diversifiedCurrent = diversifiedWatts / voltage.toDouble()
        val mainDesignCurrent = diversifiedCurrent * margin

        val sortedMainMcbs = rules.mainMcbRatingsA.sorted()
        val chosenMainMcb = sortedMainMcbs.firstOrNull { it >= mainDesignCurrent } ?: sortedMainMcbs.lastOrNull() ?: 63
        val exceedsMainMax = mainDesignCurrent > (sortedMainMcbs.lastOrNull() ?: 100)
        val mainCable = lookupCable(chosenMainMcb, rules.mainCableSizeMappingMm2)

        val mainLine = MainLineResult(
            totalConnectedWatts = totalWatts,
            totalPoints = totalPoints,
            diversityFactor = diversity,
            diversifiedWatts = diversifiedWatts,
            rawConnectedCurrentA = rawConnectedCurrent,
            diversifiedCurrentA = diversifiedCurrent,
            designCurrentA = mainDesignCurrent,
            mainMcbRatingA = chosenMainMcb,
            mainCableSizeMm2 = mainCable,
            conductors = rules.conductorsPerCircuit,
            sanctionedLoadLimitW = rules.sanctionedLoadLimitW,
            exceedsSanctionedLoad = totalWatts > rules.sanctionedLoadLimitW,
            diversifiedExceedsSanctionedLoad = diversifiedWatts > rules.sanctionedLoadLimitW,
            exceedsMainMax = exceedsMainMax
        )

        return WiringPlan(circuits = circuits, mainLine = mainLine, rulesUsed = rules)
    }

    private fun buildCircuit(
        id: String,
        nameEn: String,
        nameBn: String,
        category: LoadCategory,
        points: Int,
        watts: Int,
        voltage: Int,
        margin: Double,
        rules: WiringRules
    ): CircuitResult {
        val rawCurrent = watts.toDouble() / voltage.toDouble()
        val designCurrent = rawCurrent * margin
        val sortedMcbs = rules.standardMcbRatingsA.sorted()
        val mcb = sortedMcbs.firstOrNull { it >= designCurrent } ?: sortedMcbs.lastOrNull() ?: 32
        val exceedsMax = designCurrent > (sortedMcbs.lastOrNull() ?: 32)
        val cable = lookupCable(mcb, rules.cableSizeMappingMm2)
        return CircuitResult(
            id = id,
            nameEn = nameEn,
            nameBn = nameBn,
            category = category,
            points = points,
            loadWatts = watts,
            rawCurrentA = rawCurrent,
            designCurrentA = designCurrent,
            mcbRatingA = mcb,
            cableSizeMm2 = cable,
            conductors = rules.conductorsPerCircuit,
            exceedsStandardMax = exceedsMax
        )
    }

    private fun lookupCable(mcbA: Int, mapping: Map<Int, Double>): Double {
        mapping[mcbA]?.let { return it }
        val sortedKeys = mapping.keys.sorted()
        val match = sortedKeys.firstOrNull { it >= mcbA } ?: sortedKeys.lastOrNull()
        return if (match != null) mapping[match] ?: 2.5 else 2.5
    }

    private fun buildGroupDetailEn(lights: Int, fans: Int): String = buildList {
        if (fans > 0) add("${fans}F")
        if (lights > 0) add("${lights}L")
    }.joinToString("+")

    private fun buildGroupDetailBn(lights: Int, fans: Int): String = buildList {
        if (fans > 0) add("${fans}টি ফ্যান")
        if (lights > 0) add("${lights}টি লাইট")
    }.joinToString(" + ")

    private data class SinglePoint(val wattageW: Int, val category: LoadCategory)
}

// TODO: PART 2 — bill calculator (per-unit tariff from settings.json, bill estimate, token cost). Waiting for user input.
