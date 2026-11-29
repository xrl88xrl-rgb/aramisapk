package com.oncologia.tumormama.domain.risk

import com.oncologia.tumormama.domain.model.ColumnasCalculadas
import com.oncologia.tumormama.domain.model.PacienteDetalle
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.min

enum class CategoriaRiesgo(val etiqueta: String, val prioridadOrden: Int) {
    MUY_ALTO("Muy alto", 0),
    ALTO("Alto", 1),
    INTERMEDIO("Intermedio", 2),
    BAJO("Bajo", 3),
    DATOS_INSUFICIENTES("Datos insuficientes", 4)
}

data class FactorRiesgoAplicado(
    val nombre: String,
    val detalle: String,
    val hr: Double
)

data class ResultadoRiesgoRecidiva(
    val pacienteId: Int?,
    val nombreCompleto: String,
    val categoria: CategoriaRiesgo,
    val riesgoPorcentaje: Double?,
    val riesgoBase10Anios: Double?,
    val npi: Double?,
    val grupoNpi: String?,
    val tamanoUsadoCm: Double?,
    val tamanoDesdeUltrasonido: Boolean,
    val estadioGanglionar: Int?,
    val gradoHistologicoUsado: Int?,
    val gradoFueDerivado: Boolean,
    val subtipoUsado: String?,
    val subtipoFueDerivado: Boolean,
    val factoresHr: List<FactorRiesgoAplicado>,
    val multiplicadorSinTope: Double,
    val multiplicadorAplicado: Double,
    val advertencias: List<String>,
    val datosFaltantes: List<String>,
    val descargoResponsabilidad: String = DESCARGO_CLINICO
) {
    companion object {
        const val DESCARGO_CLINICO =
            "Estimación de apoyo e investigación; no sustituye el juicio clínico."
    }
}

@Singleton
class RecurrenceRiskCalculator @Inject constructor() {

    private data class AnclaNpi(val npi: Double, val riesgo: Double)

    private val anclasBase = listOf(
        AnclaNpi(2.2, 0.04),
        AnclaNpi(2.9, 0.07),
        AnclaNpi(3.9, 0.19),
        AnclaNpi(4.9, 0.26),
        AnclaNpi(5.9, 0.50),
        AnclaNpi(6.65, 0.62)
    )

    fun calcular(paciente: PacienteDetalle): ResultadoRiesgoRecidiva {
        val advertencias = mutableListOf<String>()
        val faltantes = mutableListOf<String>()

        // 1. Tamaño tumoral en cm
        val ptMm = paciente.ptTamanoMm
        val tamanoT = paciente.tamanoT ?: ColumnasCalculadas.calcularTamanoT(
            paciente.usDiametroCortoMm,
            paciente.usDiametroLargoMm
        )
        var tamanoDesdeUs = false
        val tamanoCm: Double? = when {
            ptMm != null && ptMm > 0.0 -> ptMm / 10.0
            tamanoT != null && tamanoT > 0.0 -> {
                tamanoDesdeUs = true
                advertencias.add("Tamaño tomado del ultrasonido; el NPI usa el tamaño patológico.")
                tamanoT
            }
            else -> {
                faltantes.add("Tamaño tumoral (pt_tamano_mm o diámetros de ultrasonido)")
                null
            }
        }

        // 2. Estadio ganglionar (1, 2 o 3)
        val estadioGanglionar: Int? = resolverEstadioGanglionar(paciente)
        if (estadioGanglionar == null) {
            faltantes.add("Estado ganglionar (total_ganglios_infiltrados, bgc_n_positivos o infiltración axilar)")
        }

        // 3. Grado histológico (1, 2 o 3)
        val (grado, gradoDerivado) = resolverGradoHistologico(paciente)
        if (grado == null) {
            faltantes.add("Grado histológico (grado_histologico o diferenciación + pleomorfismo + índice mitótico)")
        }

        if (paciente.neoadyuvancia.equals("Sí", ignoreCase = true)) {
            advertencias.add("Paciente con neoadyuvancia; el NPI fue validado originalmente en cirugía primaria.")
        }

        // Subtipo molecular (registrado o derivado)
        val (subtipo, subtipoDerivado) = resolverSubtipoMolecular(paciente)
        val esHer2Positivo = esHer2Positivo(paciente, subtipo)
        if (esHer2Positivo) {
            advertencias.add("Tumor HER2+; la estimación no incorpora el beneficio específico de trastuzumab/terapia anti-HER2.")
        }
        if (subtipo == null) {
            advertencias.add("Subtipo molecular no determinable; no se aplicó ajuste por subtipo.")
        }

        if (tamanoCm == null || estadioGanglionar == null || grado == null) {
            return ResultadoRiesgoRecidiva(
                pacienteId = paciente.id,
                nombreCompleto = paciente.nombreCompleto,
                categoria = CategoriaRiesgo.DATOS_INSUFICIENTES,
                riesgoPorcentaje = null,
                riesgoBase10Anios = null,
                npi = null,
                grupoNpi = null,
                tamanoUsadoCm = tamanoCm,
                tamanoDesdeUltrasonido = tamanoDesdeUs,
                estadioGanglionar = estadioGanglionar,
                gradoHistologicoUsado = grado,
                gradoFueDerivado = gradoDerivado,
                subtipoUsado = subtipo,
                subtipoFueDerivado = subtipoDerivado,
                factoresHr = emptyList(),
                multiplicadorSinTope = 1.0,
                multiplicadorAplicado = 1.0,
                advertencias = advertencias,
                datosFaltantes = faltantes
            )
        }

        // 4. NPI y grupo
        val npi = 0.2 * tamanoCm + estadioGanglionar + grado
        val grupoNpi = clasificarGrupoNpi(npi)
        val riesgoBase = interpolarRiesgoBase(npi)

        // 5. Factores con Hazard Ratio
        val factores = mutableListOf<FactorRiesgoAplicado>()

        when (subtipo) {
            "Luminal A" -> factores.add(FactorRiesgoAplicado("Subtipo molecular", "Luminal A", 1.0))
            "Luminal B HER2-" -> factores.add(FactorRiesgoAplicado("Subtipo molecular", "Luminal B HER2-", 1.3))
            "Luminal B HER2+" -> factores.add(FactorRiesgoAplicado("Subtipo molecular", "Luminal B HER2+", 1.4))
            "HER2 enriquecido" -> factores.add(FactorRiesgoAplicado("Subtipo molecular", "HER2 enriquecido", 1.4))
            "Triple negativo" -> factores.add(FactorRiesgoAplicado("Subtipo molecular", "Triple negativo", 1.3))
        }

        if (paciente.ki67 != null && paciente.ki67 > 30.0) {
            factores.add(FactorRiesgoAplicado("Índice Ki-67", "${paciente.ki67}% (> 30%)", 1.2))
        }

        if (paciente.permeacionLinfatica.equals("Sí", ignoreCase = true) ||
            paciente.permeacionVascular.equals("Sí", ignoreCase = true)
        ) {
            factores.add(FactorRiesgoAplicado("Invasión linfovascular", "Permeación linfática/vascular: Sí", 1.35))
        }

        if (paciente.extensionExtracapsular.equals("Sí", ignoreCase = true)) {
            factores.add(FactorRiesgoAplicado("Extensión extracapsular", "Sí", 1.3))
        }

        when (paciente.margenes) {
            "Comprometidos" -> factores.add(FactorRiesgoAplicado("Márgenes quirúrgicos", "Comprometidos", 1.5))
            "Cercanos" -> factores.add(FactorRiesgoAplicado("Márgenes quirúrgicos", "Cercanos", 1.2))
        }

        val edad = paciente.edad
        if (edad != null) {
            when {
                edad < 35 -> factores.add(FactorRiesgoAplicado("Edad joven", "$edad años (< 35)", 1.5))
                edad in 35..39 -> factores.add(FactorRiesgoAplicado("Edad joven", "$edad años (35-39)", 1.25))
            }
        }

        val multSinTope = factores.fold(1.0) { acc, f -> acc * f.hr }
        val multAplicado = min(multSinTope, 3.0)
        if (multSinTope > 3.0) {
            advertencias.add("El multiplicador combinado (${"%.2f".format(multSinTope)}) se limitó al tope máximo de 3,0.")
        }

        val h0 = -ln(1.0 - riesgoBase)
        val riesgoFinal = min(1.0 - exp(-h0 * multAplicado), 0.95)
        val riesgoPorcentaje = riesgoFinal * 100.0

        val categoria = when {
            riesgoPorcentaje < 10.0 -> CategoriaRiesgo.BAJO
            riesgoPorcentaje < 25.0 -> CategoriaRiesgo.INTERMEDIO
            riesgoPorcentaje < 40.0 -> CategoriaRiesgo.ALTO
            else -> CategoriaRiesgo.MUY_ALTO
        }

        return ResultadoRiesgoRecidiva(
            pacienteId = paciente.id,
            nombreCompleto = paciente.nombreCompleto,
            categoria = categoria,
            riesgoPorcentaje = riesgoPorcentaje,
            riesgoBase10Anios = riesgoBase * 100.0,
            npi = npi,
            grupoNpi = grupoNpi,
            tamanoUsadoCm = tamanoCm,
            tamanoDesdeUltrasonido = tamanoDesdeUs,
            estadioGanglionar = estadioGanglionar,
            gradoHistologicoUsado = grado,
            gradoFueDerivado = gradoDerivado,
            subtipoUsado = subtipo,
            subtipoFueDerivado = subtipoDerivado,
            factoresHr = factores,
            multiplicadorSinTope = multSinTope,
            multiplicadorAplicado = multAplicado,
            advertencias = advertencias,
            datosFaltantes = emptyList()
        )
    }

    private fun resolverEstadioGanglionar(p: PacienteDetalle): Int? {
        p.totalGangliosInfiltrados?.let { n ->
            return when {
                n <= 0 -> 1
                n <= 3 -> 2
                else -> 3
            }
        }
        p.bgcNPositivos?.let { bgc ->
            return if (bgc < 1) 1 else 2
        }
        return when (p.infiltracionGanglionarAxilar) {
            "No" -> 1
            "Sí" -> 2
            else -> null // Incluye null o "No evaluado"
        }
    }

    private fun resolverGradoHistologico(p: PacienteDetalle): Pair<Int?, Boolean> {
        when (p.gradoHistologico) {
            "I" -> return 1 to false
            "II" -> return 2 to false
            "III" -> return 3 to false
        }
        val g = when (p.diferenciacionGlandular) {
            "Alta" -> 1
            "Intermedia" -> 2
            "Baja" -> 3
            else -> null
        }
        val pleo = when (p.pleomorfismo) {
            "Leve" -> 1
            "Moderado" -> 2
            "Marcado" -> 3
            else -> null
        }
        val mit = when (p.indiceMitotico) {
            "1" -> 1
            "2" -> 2
            "3" -> 3
            else -> null
        }
        if (g != null && pleo != null && mit != null) {
            val suma = g + pleo + mit
            val derivado = when {
                suma <= 5 -> 1
                suma <= 7 -> 2
                else -> 3
            }
            return derivado to true
        }
        return null to false
    }

    private fun resolverSubtipoMolecular(p: PacienteDetalle): Pair<String?, Boolean> {
        val registrado = p.subtipoMolecular?.trim()
        if (!registrado.isNullOrEmpty() && registrado != "No determinado") {
            return registrado to false
        }

        val her2Pos = p.her2Score == "3+" || p.her2Fish == "Positivo"
        val her2Neg = p.her2Score in listOf("0", "1+") || p.her2Fish == "Negativo"
        val her2Conocido = when {
            her2Pos -> true
            her2Neg -> false
            else -> null
        } ?: return null to false

        val re = p.re
        val rp = p.rp
        if (re == null && rp == null) {
            return null to false
        }
        val rhPos = (re != null && re >= 1.0) || (rp != null && rp >= 1.0)

        return if (her2Conocido) {
            val st = if (rhPos) "Luminal B HER2+" else "HER2 enriquecido"
            st to true
        } else {
            if (!rhPos) {
                "Triple negativo" to true
            } else {
                val ki = p.ki67 ?: return null to false
                val st = if (ki >= 14.0) "Luminal B HER2-" else "Luminal A"
                st to true
            }
        }
    }

    private fun esHer2Positivo(p: PacienteDetalle, subtipo: String?): Boolean {
        return p.her2Score == "3+" ||
            p.her2Fish == "Positivo" ||
            subtipo == "Luminal B HER2+" ||
            subtipo == "HER2 enriquecido"
    }

    private fun clasificarGrupoNpi(npi: Double): String = when {
        npi <= 2.4 -> "Excelente"
        npi <= 3.4 -> "Bueno"
        npi <= 4.4 -> "Moderado I"
        npi <= 5.4 -> "Moderado II"
        npi <= 6.4 -> "Malo"
        else -> "Muy malo"
    }

    private fun interpolarRiesgoBase(npi: Double): Double {
        if (npi <= anclasBase.first().npi) return anclasBase.first().riesgo
        if (npi >= anclasBase.last().npi) return anclasBase.last().riesgo

        for (i in 0 until anclasBase.size - 1) {
            val a = anclasBase[i]
            val b = anclasBase[i + 1]
            if (npi in a.npi..b.npi) {
                val t = (npi - a.npi) / (b.npi - a.npi)
                return a.riesgo + t * (b.riesgo - a.riesgo)
            }
        }
        return anclasBase.last().riesgo
    }
}
