package com.example

import com.example.wiring.logic.WiringCalculator
import com.example.wiring.model.LoadCategory
import com.example.wiring.model.LoadItem
import com.example.wiring.model.WiringRules
import com.example.wiring.model.defaultSampleLoads
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WiringCalculatorTest {

    @Test
    fun defaultExample_createsCorrectCircuitsAndMainLine() {
        val rules = WiringRules()
        val plan = WiringCalculator.calculate(defaultSampleLoads(), rules)

        // 4 AC dedicated + 1 L&F (4 fans + 5 LED = 9 pts, 360W) + 1 Fridge + 1 Socket = 7 circuits
        assertEquals(7, plan.circuits.size)
        assertEquals(4, plan.circuits.count { it.category == LoadCategory.AC })
        assertEquals(7510, plan.mainLine.totalConnectedWatts)
        assertTrue(plan.mainLine.exceedsSanctionedLoad)

        // Each 1500W AC: 1500/230*1.25 = 8.15A -> 10A MCB -> 1.5 mm²
        val firstAc = plan.circuits.first { it.category == LoadCategory.AC }
        assertEquals(10, firstAc.mcbRatingA)
        assertEquals(1.5, firstAc.cableSizeMm2, 0.001)
        assertEquals("2 + E", firstAc.conductors)

        // Main line: 7510 * 0.75 = 5632.5W -> /230*1.25 = 30.61A -> 32A -> 6.0 mm²
        assertEquals(32, plan.mainLine.mainMcbRatingA)
        assertEquals(6.0, plan.mainLine.mainCableSizeMm2, 0.001)
    }

    @Test
    fun addingAndRemovingAc_updatesCircuitCountAutomatically() {
        val rules = WiringRules()
        val base = defaultSampleLoads()
        val moreAc = base.map {
            if (it.category == LoadCategory.AC) it.copy(quantity = 6) else it
        }
        val lessAc = base.map {
            if (it.category == LoadCategory.AC) it.copy(quantity = 2) else it
        }

        assertEquals(9, WiringCalculator.calculate(moreAc, rules).circuits.size)
        assertEquals(5, WiringCalculator.calculate(lessAc, rules).circuits.size)
    }

    @Test
    fun lightsAndFans_splitAtTenPointsLimit() {
        val rules = WiringRules(lightFanMaxPoints = 10, lightFanMaxWatts = 1000)
        val loads = listOf(
            LoadItem("fan", "Fan", "ফ্যান", LoadCategory.FAN, 75, 4),
            LoadItem("led", "LED", "লাইট", LoadCategory.LIGHT, 12, 8) // total 12 points
        )
        val plan = WiringCalculator.calculate(loads, rules)
        assertEquals(2, plan.circuits.size)
        assertEquals(10, plan.circuits[0].points)
        assertEquals(2, plan.circuits[1].points)
    }

    @Test
    fun lightsAndFans_splitAtThousandWattsLimit() {
        val rules = WiringRules(lightFanMaxPoints = 10, lightFanMaxWatts = 1000)
        val loads = listOf(
            LoadItem("flood", "Flood Light", "ফ্লাড লাইট", LoadCategory.LIGHT, 300, 4) // 1200W in 4 pts
        )
        val plan = WiringCalculator.calculate(loads, rules)
        assertEquals(2, plan.circuits.size)
        assertEquals(900, plan.circuits[0].loadWatts)
        assertEquals(300, plan.circuits[1].loadWatts)
    }

    @Test
    fun withinSanctionedLoad_clearsWarning() {
        val rules = WiringRules(sanctionedLoadLimitW = 5000)
        val smallLoads = listOf(
            LoadItem("fan", "Fan", "ফ্যান", LoadCategory.FAN, 75, 4),
            LoadItem("led", "LED", "লাইট", LoadCategory.LIGHT, 12, 5),
            LoadItem("fridge", "Fridge", "ফ্রিজ", LoadCategory.FRIDGE, 150, 1)
        )
        val plan = WiringCalculator.calculate(smallLoads, rules)
        assertFalse(plan.mainLine.exceedsSanctionedLoad)
        assertEquals(510, plan.mainLine.totalConnectedWatts)
    }
}
