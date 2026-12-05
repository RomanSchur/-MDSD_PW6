package com.example.pw6_5.data
import kotlin.math.acos
import kotlin.math.tan
data class CompensationResult(
    val requiredPowerKvar: Double,
    val initialReactiveKvar: Double,
    val compensationDegree: Double
)
class ReactivePowerCalculator {
    fun calculateCompensation(
        activePowerKw: Double,
        initialCosPhi: Double,
        targetCosPhi: Double
    ): CompensationResult {
        require(activePowerKw >= 0.0) { "Активна потужність не може бути від'ємною" }
        require(initialCosPhi > 0.0 && initialCosPhi <= 1.0) { "Початковий cos φ має бути в межах (0; 1]" }
        require(targetCosPhi > 0.0 && targetCosPhi <= 1.0) { "Цільовий cos φ має бути в межах (0; 1]" }

        if (activePowerKw == 0.0 || targetCosPhi <= initialCosPhi) {
            val phi1 = acos(initialCosPhi)
            val q1 = activePowerKw * tan(phi1)
            return CompensationResult(
                requiredPowerKvar = 0.0,
                initialReactiveKvar = q1,
                compensationDegree = 0.0
            )
        }
        val phi1 = acos(initialCosPhi)
        val phi2 = acos(targetCosPhi)

        val tanPhi1 = tan(phi1)
        val tanPhi2 = tan(phi2)

        val qInitial = activePowerKw * tanPhi1
        val qRequired = activePowerKw * (tanPhi1 - tanPhi2)
        val degreePercent = if (qInitial > 0) (qRequired / qInitial) * 100.0 else 0.0

        return CompensationResult(
            requiredPowerKvar = qRequired,
            initialReactiveKvar = qInitial,
            compensationDegree = degreePercent
        )
    }
    fun calculateCapacitorSteps(requiredPowerKvar: Double, stepPowerKvar: Double = 25.0): Int {
        require(requiredPowerKvar >= 0.0) { "Потужність КРП не може бути від'ємною" }
        require(stepPowerKvar > 0.0) { "Потужність ступеня має бути більшою за нуль" }
        if (requiredPowerKvar == 0.0) return 0
        return kotlin.math.ceil(requiredPowerKvar / stepPowerKvar).toInt()
    }
}