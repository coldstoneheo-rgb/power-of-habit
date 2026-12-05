package com.example.powerofhabit.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cbrt
import kotlin.math.pow
import kotlin.math.sqrt
import kotlin.random.Random

/** 2026-12-05 회의: 고르기 목록 30색(6 × 5) · 빠진 7색은 무작위에도 안 나옴 · 가장 가까운 두 색 차이 ≥ 5.5(Oklab × 100). */
class PaletteThirtyTest {
    private val removed = listOf("#4FC3F7", "#B5A642", "#B87333", "#26A69A", "#C2B280", "#FF7043", "#DCE775")

    @Test
    fun paletteIsThirty_fullSixByFive_withChampagneGold() {
        assertEquals(30, PremiumMatteColors.size)
        assertEquals(0, PremiumMatteColors.size % 6)
        assertTrue(PremiumMatteColors.any { it.first == ChampagneGoldHex })
        assertEquals(30, PremiumMatteColors.map { it.first.uppercase() }.toSet().size)
    }

    @Test
    fun removedColors_absent_andNeverRandomlyAssigned() {
        val hexes = PremiumMatteColors.map { it.first.uppercase() }
        for (h in removed) assertFalse(h, h in hexes)
        val rnd = Random(1205)
        repeat(3000) { assertFalse(randomHabitColorHex(rnd).uppercase() in removed) }
    }

    @Test
    fun removedColor_savedOnHabit_stillShowsAsFirstPickerCell() {
        for (h in removed) assertEquals(h, colorPickerEntries(h).first().first)
    }

    @Test
    fun closestPair_isAtLeastFivePointFive() {
        val labs = PremiumMatteColors.map { oklab(it.first) }
        var min = Double.MAX_VALUE
        for (i in labs.indices) for (j in i + 1 until labs.size) {
            val d = sqrt((0..2).sumOf { (labs[i][it] - labs[j][it]).pow(2) }) * 100
            if (d < min) min = d
        }
        assertTrue("최소 색 차이 $min", min >= 5.5)
    }

    private fun oklab(hex: String): DoubleArray {
        val v = hex.removePrefix("#").toLong(16)
        fun lin(c: Long): Double { val x = c / 255.0; return if (x <= 0.04045) x / 12.92 else ((x + 0.055) / 1.055).pow(2.4) }
        val r = lin(v shr 16 and 0xFFL); val g = lin(v shr 8 and 0xFFL); val b = lin(v and 0xFFL)
        val l = cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b)
        val m = cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b)
        val s = cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b)
        return doubleArrayOf(
            0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s,
            1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s,
            0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s
        )
    }
}
