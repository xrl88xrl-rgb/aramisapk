package com.oncologia.tumormama.domain.model

import kotlin.math.max
import kotlin.math.round

data class ColumnasCalculadasPreview(
    val imc: Double? = null,
    val edadCat: String? = null,
    val tamanoT: Double? = null,
    val estadioT: String? = null,
    val ptEstadio: String? = null
)

object ColumnasCalculadas {
    fun calcularImc(pesoKg: Double?, tallaCm: Double?): Double? {
        if (pesoKg == null || tallaCm == null || pesoKg <= 0.0 || tallaCm <= 0.0) return null
        val tallaM = tallaCm / 100.0
        val raw = pesoKg / (tallaM * tallaM)
        return round(raw * 10.0) / 10.0
    }

    fun calcularEdadCat(edad: Int?): String? {
        if (edad == null || edad <= 0) return null
        return when {
            edad < 40 -> "<40"
            edad <= 49 -> "40-49"
            edad <= 59 -> "50-59"
            edad <= 69 -> "60-69"
            edad <= 79 -> "70-79"
            else -> ">=80"
        }
    }

    fun calcularTamanoT(diametroCortoMm: Double?, diametroLargoMm: Double?): Double? {
        if (diametroCortoMm == null && diametroLargoMm == null) return null
        val maxMm = max(diametroCortoMm ?: 0.0, diametroLargoMm ?: 0.0)
        if (maxMm <= 0.0) return null
        return round((maxMm / 10.0) * 100.0) / 100.0
    }

    fun calcularEstadioT(tamanoTCm: Double?): String? {
        if (tamanoTCm == null || tamanoTCm <= 0.0) return null
        return when {
            tamanoTCm < 2.0 -> "T1"
            tamanoTCm <= 5.0 -> "T2"
            else -> "T3"
        }
    }

    fun calcularPtEstadio(ptTamanoMm: Double?): String? {
        if (ptTamanoMm == null || ptTamanoMm <= 0.0) return null
        return when {
            ptTamanoMm <= 20.0 -> "pT1"
            ptTamanoMm <= 50.0 -> "pT2"
            else -> "pT3"
        }
    }

    fun calcularDesdeFormulario(form: PacienteFormulario): ColumnasCalculadasPreview {
        val peso = form.pesoKg.trim().replace(",", ".").toDoubleOrNull()
        val talla = form.tallaCm.trim().replace(",", ".").toDoubleOrNull()
        val edad = form.edad.trim().toIntOrNull()
        val corto = form.usDiametroCortoMm.trim().replace(",", ".").toDoubleOrNull()
        val largo = form.usDiametroLargoMm.trim().replace(",", ".").toDoubleOrNull()
        val ptMm = form.ptTamanoMm.trim().replace(",", ".").toDoubleOrNull()

        val tamanoT = calcularTamanoT(corto, largo)
        return ColumnasCalculadasPreview(
            imc = calcularImc(peso, talla),
            edadCat = calcularEdadCat(edad),
            tamanoT = tamanoT,
            estadioT = calcularEstadioT(tamanoT),
            ptEstadio = calcularPtEstadio(ptMm)
        )
    }
}
