
package com.luna.womenshealth.feature.pregnancy

data class PregnancyWeekInfo(
    val week: Int,
    val trimester: Int,
    val month: Int,
    val development: String,
    val maternalChanges: String,
    val careTip: String
)

object PregnancyWeekData {

    fun get(week: Int): PregnancyWeekInfo {
        val safeWeek = week.coerceIn(1, 40)

        val trimester = when {
            safeWeek <= 13 -> 1
            safeWeek <= 27 -> 2
            else -> 3
        }

        val month = when {
            safeWeek <= 4 -> 1
            safeWeek <= 8 -> 2
            safeWeek <= 13 -> 3
            safeWeek <= 17 -> 4
            safeWeek <= 21 -> 5
            safeWeek <= 26 -> 6
            safeWeek <= 30 -> 7
            safeWeek <= 35 -> 8
            else -> 9
        }

        val development = when (safeWeek) {
            in 1..4 -> "Early pregnancy development is beginning."
            in 5..8 -> "Early structures and major organs begin developing."
            in 9..13 -> "The baby continues developing and becoming more defined."
            in 14..17 -> "Growth continues and the baby's movements may gradually develop."
            in 18..21 -> "The baby's movements may become more noticeable."
            in 22..26 -> "The baby's senses and nervous system continue developing."
            in 27..30 -> "The brain and lungs continue their development."
            in 31..35 -> "The baby continues gaining weight and preparing for birth."
            else -> "The baby is approaching full-term development."
        }

        val maternalChanges = when (trimester) {
            1 -> "Fatigue, nausea, breast tenderness and changes in appetite may occur."
            2 -> "Energy may improve, and the abdomen gradually becomes more noticeable."
            else -> "The growing baby may cause more pressure, fatigue and changes in sleep."
        }

        val careTip = when (trimester) {
            1 -> "Arrange prenatal care and discuss supplements and medications with your healthcare professional."
            2 -> "Continue prenatal appointments and follow the screening recommendations provided by your healthcare professional."
            else -> "Keep attending prenatal appointments and discuss birth planning with your healthcare professional."
        }

        return PregnancyWeekInfo(
            week = safeWeek,
            trimester = trimester,
            month = month,
            development = development,
            maternalChanges = maternalChanges,
            careTip = careTip
        )
    }
}
