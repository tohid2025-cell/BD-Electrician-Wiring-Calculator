package com.example

import com.example.wiring.logic.BillCalculator
import com.example.wiring.model.LoadBadgeStatus
import com.example.wiring.model.LoadCategory
import com.example.wiring.model.LoadItem
import com.example.wiring.model.TariffConfig
import com.example.wiring.model.defaultRooms
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BillCalculatorTest {

    @Test
    fun dailyKwhAndRoomSummaries_calculateCorrectly() {
        val rooms = defaultRooms()
        val loads = listOf(
            LoadItem("l1", "AC", "AC", LoadCategory.AC, 1500, 1, roomId = "bedroom", hoursPerDay = 8.0), // 12.0 kWh
            LoadItem("l2", "Fan", "ফ্যান", LoadCategory.FAN, 75, 2, roomId = "living", hoursPerDay = 10.0), // 1.5 kWh
            LoadItem("l3", "Fridge", "ফ্রিজ", LoadCategory.FRIDGE, 150, 1, roomId = "kitchen", hoursPerDay = 24.0) // 3.6 kWh
        )

        val totalDaily = BillCalculator.calculateDailyKwh(loads)
        assertEquals(17.1, totalDaily, 0.0001)

        val summaries = BillCalculator.calculateRoomSummaries(rooms, loads)
        val living = summaries.first { it.room.id == "living" }
        val bedroom = summaries.first { it.room.id == "bedroom" }
        val kitchen = summaries.first { it.room.id == "kitchen" }

        assertEquals(150, living.totalWatts)
        assertEquals(1.5, living.dailyKwh, 0.0001)
        assertEquals(1500, bedroom.totalWatts)
        assertEquals(12.0, bedroom.dailyKwh, 0.0001)
        assertEquals(150, kitchen.totalWatts)
        assertEquals(3.6, kitchen.dailyKwh, 0.0001)
    }

    @Test
    fun slabSplit_marks51To75AsUncertainRange_andExcludesVatDemandFromBase() {
        val tariff = TariffConfig()
        // 100 monthly units -> 50 @ 4.63 + 25 @ [5.26..6.18] + 25 @ 8.50
        val estimate = BillCalculator.calculateBillFromDailyKwh(
            dailyKwh = 100.0 / 30.0,
            tariff = tariff,
            optionalVatPercent = 5.0,
            optionalDemandChargeTk = 126.0
        )

        assertEquals(100.0, estimate.monthlyUnits, 0.001)
        assertEquals(3, estimate.slabCharges.size)
        assertTrue(estimate.hasUncertainty)
        assertTrue(estimate.slabCharges[1].slab.uncertain)

        val expectedMin = (50 * 4.63) + (25 * 5.26) + (25 * 8.50) // 231.5 + 131.5 + 212.5 = 575.50
        val expectedMax = (50 * 4.63) + (25 * 6.18) + (25 * 8.50) // 231.5 + 154.5 + 212.5 = 598.50
        assertEquals(expectedMin, estimate.minMonthlyTk, 0.01)
        assertEquals(expectedMax, estimate.maxMonthlyTk, 0.01)
        assertEquals(expectedMin / 30.0, estimate.minDailyTk, 0.01)
        assertEquals(expectedMax / 30.0, estimate.maxDailyTk, 0.01)

        // Optional extras are separate from base bill
        assertEquals(expectedMin * 0.05, estimate.optionalMinVatTk ?: 0.0, 0.01)
        assertEquals(expectedMin + expectedMin * 0.05 + 126.0, estimate.optionalMinTotalWithExtrasTk ?: 0.0, 0.01)
    }

    @Test
    fun loadBadge_isNullWhenAllowedLoadEmpty_andReturnsColorsWhenSet() {
        assertNull(BillCalculator.evaluateLoadBadge(2000, null))
        assertNull(BillCalculator.evaluateLoadBadge(2000, 0.0))

        assertEquals(LoadBadgeStatus.SAFE, BillCalculator.evaluateLoadBadge(2000, 4.0)) // 50%
        assertEquals(LoadBadgeStatus.NEAR_LIMIT, BillCalculator.evaluateLoadBadge(3600, 4.0)) // 90%
        assertEquals(LoadBadgeStatus.OVER_LIMIT, BillCalculator.evaluateLoadBadge(4500, 4.0)) // 112.5%

        assertEquals(10.0, BillCalculator.calculateTotalCurrentA(2300, 230), 0.001)
    }
}
