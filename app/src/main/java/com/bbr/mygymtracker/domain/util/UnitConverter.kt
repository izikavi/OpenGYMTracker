package com.bbr.mygymtracker.domain.util

import com.bbr.mygymtracker.domain.model.UnitSystem
import kotlin.math.roundToLong

object UnitConverter {
    // Weight: internal storage = grams
    fun gramsToKg(grams: Long): Double = grams / 1000.0
    fun gramsToLbs(grams: Long): Double = grams / 453.592

    fun kgToGrams(kg: Double): Long = (kg * 1000).roundToLong()
    fun lbsToGrams(lbs: Double): Long = (lbs * 453.592).roundToLong()

    // Height: internal storage = millimeters
    fun mmToCm(mm: Long): Double = mm / 10.0
    fun mmToInches(mm: Long): Double = mm / 25.4
    fun mmToFeetInches(mm: Long): Pair<Int, Double> {
        val totalInches = mm / 25.4
        val feet = (totalInches / 12).toInt()
        val inches = totalInches - (feet * 12)
        return Pair(feet, inches)
    }

    fun cmToMm(cm: Double): Long = (cm * 10).roundToLong()
    fun feetInchesToMm(feet: Int, inches: Double): Long = ((feet * 12 + inches) * 25.4).roundToLong()

    // Display helpers
    fun formatWeight(grams: Long, unit: UnitSystem): String = when (unit) {
        UnitSystem.METRIC -> "%.1f kg".format(gramsToKg(grams))
        UnitSystem.IMPERIAL -> "%.1f lbs".format(gramsToLbs(grams))
    }

    fun formatHeight(mm: Long, unit: UnitSystem): String = when (unit) {
        UnitSystem.METRIC -> "%.1f cm".format(mmToCm(mm))
        UnitSystem.IMPERIAL -> {
            val (feet, inches) = mmToFeetInches(mm)
            "%d'%d\"".format(feet, inches.toInt())
        }
    }

    fun displayWeightValue(grams: Long, unit: UnitSystem): Double = when (unit) {
        UnitSystem.METRIC -> gramsToKg(grams)
        UnitSystem.IMPERIAL -> gramsToLbs(grams)
    }

    fun inputToGrams(value: Double, unit: UnitSystem): Long = when (unit) {
        UnitSystem.METRIC -> kgToGrams(value)
        UnitSystem.IMPERIAL -> lbsToGrams(value)
    }

    fun weightUnitLabel(unit: UnitSystem): String = when (unit) {
        UnitSystem.METRIC -> "kg"
        UnitSystem.IMPERIAL -> "lbs"
    }
}
