package com.example.wiring.logic

import com.example.wiring.model.BillEstimate
import com.example.wiring.model.LoadBadgeStatus
import com.example.wiring.model.LoadItem
import com.example.wiring.model.Room
import com.example.wiring.model.RoomSummary
import com.example.wiring.model.SlabCharge
import com.example.wiring.model.TariffConfig

object BillCalculator {

    fun calculateDailyKwh(loads: List<LoadItem>): Double =
        loads.sumOf { it.dailyKwh }

    fun calculateRoomSummaries(rooms: List<Room>, loads: List<LoadItem>): List<RoomSummary> {
        return rooms.map { room ->
            val roomLoads = loads.filter { it.roomId == room.id }
            RoomSummary(
                room = room,
                itemCount = roomLoads.size,
                totalWatts = roomLoads.sumOf { it.totalWatts },
                dailyKwh = roomLoads.sumOf { it.dailyKwh }
            )
        }
    }

    fun calculateTotalCurrentA(totalWatts: Int, supplyVoltageV: Int): Double {
        val v = supplyVoltageV.coerceAtLeast(100)
        return totalWatts.toDouble() / v.toDouble()
    }

    /**
     * Returns null when allowedLoadKw is not set (empty/null/<=0), so the UI shows NO badge.
     */
    fun evaluateLoadBadge(totalWatts: Int, allowedLoadKw: Double?): LoadBadgeStatus? {
        if (allowedLoadKw == null || allowedLoadKw <= 0.0) return null
        val allowedWatts = allowedLoadKw * 1000.0
        val ratio = totalWatts.toDouble() / allowedWatts
        return when {
            ratio > 1.0 -> LoadBadgeStatus.OVER_LIMIT
            ratio >= 0.80 -> LoadBadgeStatus.NEAR_LIMIT
            else -> LoadBadgeStatus.SAFE
        }
    }

    /**
     * Monthly units = daily kWh * 30.
     * Splits units sequentially across configured slabs.
     * Excludes VAT and demand charge from the base bill total; stores them as optional extras.
     */
    fun calculateBill(
        loads: List<LoadItem>,
        tariff: TariffConfig,
        optionalVatPercent: Double? = null,
        optionalDemandChargeTk: Double? = null
    ): BillEstimate {
        val dailyKwh = calculateDailyKwh(loads)
        return calculateBillFromDailyKwh(
            dailyKwh = dailyKwh,
            tariff = tariff,
            optionalVatPercent = optionalVatPercent,
            optionalDemandChargeTk = optionalDemandChargeTk
        )
    }

    fun calculateBillFromDailyKwh(
        dailyKwh: Double,
        tariff: TariffConfig,
        optionalVatPercent: Double? = null,
        optionalDemandChargeTk: Double? = null
    ): BillEstimate {
        val safeDaily = dailyKwh.coerceAtLeast(0.0)
        val monthlyUnits = safeDaily * 30.0
        val sortedSlabs = tariff.slabs.sortedBy { it.minUnit }

        var remaining = monthlyUnits
        val charges = mutableListOf<SlabCharge>()

        for (slab in sortedSlabs) {
            if (remaining <= 0.0) break
            val lower = if (slab.minUnit <= 1) 0.0 else (slab.minUnit - 1).toDouble()
            val capacity = slab.maxUnit?.let { (it.toDouble() - lower).coerceAtLeast(0.0) }
                ?: Double.POSITIVE_INFINITY
            val unitsInSlab = minOf(remaining, capacity)
            if (unitsInSlab > 0.0) {
                val minRate = slab.effectiveMinRate
                val maxRate = slab.effectiveMaxRate
                charges.add(
                    SlabCharge(
                        slab = slab,
                        units = unitsInSlab,
                        minCostTk = unitsInSlab * minRate,
                        maxCostTk = unitsInSlab * maxRate
                    )
                )
                remaining -= unitsInSlab
            }
        }

        val minMonthly = charges.sumOf { it.minCostTk }
        val maxMonthly = charges.sumOf { it.maxCostTk }
        val hasUncertainty = charges.any { it.slab.uncertain && it.slab.hasRange }

        return BillEstimate(
            dailyKwh = safeDaily,
            monthlyUnits = monthlyUnits,
            slabCharges = charges,
            minMonthlyTk = minMonthly,
            maxMonthlyTk = maxMonthly,
            minDailyTk = minMonthly / 30.0,
            maxDailyTk = maxMonthly / 30.0,
            hasUncertainty = hasUncertainty,
            optionalVatPercent = optionalVatPercent?.takeIf { it >= 0.0 },
            optionalDemandChargeTk = optionalDemandChargeTk?.takeIf { it >= 0.0 }
        )
    }
}
