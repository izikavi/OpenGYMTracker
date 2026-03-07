package com.bbr.mygymtracker.domain.util

import com.bbr.mygymtracker.domain.model.UnitSystem

object PlateCalculator {
    // Standard plate weights in grams
    val metricPlates = listOf(25_000L, 20_000L, 15_000L, 10_000L, 5_000L, 2_500L, 1_250L)
    val imperialPlates = listOf(20_412L, 11_340L, 9_072L, 6_804L, 4_536L, 2_268L, 1_134L)
    // Imperial corresponds to: 45lb, 25lb, 20lb, 15lb, 10lb, 5lb, 2.5lb

    // Standard bar weights in grams
    val standardBars = listOf(
        BarOption("Olympic Bar (20kg / 45lb)", 20_000L),
        BarOption("Women's Bar (15kg / 35lb)", 15_000L),
        BarOption("EZ Curl Bar (10kg / 22lb)", 10_000L),
        BarOption("Smith Machine (0kg)", 0L),
    )

    data class BarOption(val name: String, val weightGrams: Long)

    data class PlateResult(
        val barWeightGrams: Long,
        val platesPerSide: List<Pair<Long, Int>>,
        val totalWeightGrams: Long,
        val remainder: Long
    )

    fun calculate(
        targetGrams: Long,
        barGrams: Long,
        unitSystem: UnitSystem = UnitSystem.METRIC
    ): PlateResult {
        val availablePlates = when (unitSystem) {
            UnitSystem.METRIC -> metricPlates
            UnitSystem.IMPERIAL -> imperialPlates
        }
        var remaining = maxOf(0L, (targetGrams - barGrams) / 2)
        val platesPerSide = mutableListOf<Pair<Long, Int>>()

        for (plate in availablePlates.sortedDescending()) {
            if (remaining >= plate) {
                val count = (remaining / plate).toInt()
                platesPerSide.add(Pair(plate, count))
                remaining -= plate * count
            }
        }

        val sideWeight = platesPerSide.sumOf { it.first * it.second }
        return PlateResult(
            barWeightGrams = barGrams,
            platesPerSide = platesPerSide,
            totalWeightGrams = barGrams + sideWeight * 2,
            remainder = remaining
        )
    }

    fun plateDisplayWeight(plateGrams: Long, unit: UnitSystem): String {
        return when (unit) {
            UnitSystem.METRIC -> "%.1f".format(plateGrams / 1000.0).trimEnd('0').trimEnd('.')
            UnitSystem.IMPERIAL -> "%.1f".format(plateGrams / 453.592).trimEnd('0').trimEnd('.')
        }
    }
}
