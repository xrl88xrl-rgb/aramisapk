package com.oncologia.tumormama.domain.risk

import com.oncologia.tumormama.domain.model.PacienteDetalle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecurrenceRiskCalculatorTest {

    private val calculator = RecurrenceRiskCalculator()

    @Test
    fun `NPI excelente produce categoria Bajo riesgo`() {
        val paciente = PacienteDetalle(
            id = 1,
            nombre = "Elena",
            apellidos = "Morales",
            edad = 58,
            ptTamanoMm = 10.0, // 1.0 cm -> 0.2
            totalGangliosInfiltrados = 0, // estadio 1
            gradoHistologico = "I", // grado 1 -> NPI = 2.2
            subtipoMolecular = "Luminal A",
            margenes = "Libres",
            ki67 = 8.0
        )

        val res = calculator.calcular(paciente)

        assertEquals(2.2, res.npi!!, 0.01)
        assertEquals("Excelente", res.grupoNpi)
        assertEquals(CategoriaRiesgo.BAJO, res.categoria)
        assertEquals(4.0, res.riesgoPorcentaje!!, 0.2)
        assertEquals(1.0, res.multiplicadorAplicado, 0.01)
        assertTrue(res.datosFaltantes.isEmpty())
    }

    @Test
    fun `multiplicador combinado superior a 3_0 aplica tope de 3_0`() {
        val paciente = PacienteDetalle(
            id = 2,
            nombre = "Lucía",
            apellidos = "Vega",
            edad = 32, // HR 1.5
            ptTamanoMm = 35.0, // 3.5 cm
            totalGangliosInfiltrados = 2, // estadio 2
            gradoHistologico = "III", // grado 3
            subtipoMolecular = "HER2 enriquecido", // HR 1.4
            ki67 = 45.0, // HR 1.2
            permeacionLinfatica = "Sí", // HR 1.35
            extensionExtracapsular = "Sí", // HR 1.3
            margenes = "Comprometidos" // HR 1.5
        )

        val res = calculator.calcular(paciente)

        assertTrue(res.multiplicadorSinTope > 3.0)
        assertEquals(3.0, res.multiplicadorAplicado, 0.001)
        assertTrue(res.advertencias.any { it.contains("3,0") })
        assertTrue(res.advertencias.any { it.contains("trastuzumab") })
        assertEquals(CategoriaRiesgo.MUY_ALTO, res.categoria)
    }

    @Test
    fun `datos faltantes retorna Datos insuficientes listando campos requeridos`() {
        val paciente = PacienteDetalle(
            id = 3,
            nombre = "Ana",
            apellidos = "Ríos",
            edad = 50
        )

        val res = calculator.calcular(paciente)

        assertEquals(CategoriaRiesgo.DATOS_INSUFICIENTES, res.categoria)
        assertNull(res.riesgoPorcentaje)
        assertEquals(3, res.datosFaltantes.size)
        assertTrue(res.datosFaltantes.any { it.contains("Tamaño") })
        assertTrue(res.datosFaltantes.any { it.contains("ganglionar") })
        assertTrue(res.datosFaltantes.any { it.contains("Grado") })
    }

    @Test
    fun `tamano tomado de ultrasonido cuando falta pt_tamano_mm emite advertencia`() {
        val paciente = PacienteDetalle(
            id = 4,
            nombre = "Marta",
            apellidos = "Solís",
            edad = 48,
            ptTamanoMm = null,
            usDiametroCortoMm = 18.0,
            usDiametroLargoMm = 25.0, // tamano_t = 2.5 cm
            totalGangliosInfiltrados = 0,
            gradoHistologico = "II",
            subtipoMolecular = "Luminal A"
        )

        val res = calculator.calcular(paciente)

        assertTrue(res.tamanoDesdeUltrasonido)
        assertEquals(2.5, res.tamanoUsadoCm!!, 0.01)
        assertTrue(
            res.advertencias.contains("Tamaño tomado del ultrasonido; el NPI usa el tamaño patológico.")
        )
        assertNotNull(res.npi)
    }

    @Test
    fun `derivacion de subtipo molecular cuando viene No determinado o nulo`() {
        val tripleNegativo = PacienteDetalle(
            id = 5,
            nombre = "Carmen",
            apellidos = "Díaz",
            edad = 44,
            ptTamanoMm = 20.0,
            totalGangliosInfiltrados = 0,
            gradoHistologico = "III",
            subtipoMolecular = "No determinado",
            her2Score = "1+",
            re = 0.0,
            rp = 0.0,
            ki67 = 60.0
        )

        val resTn = calculator.calcular(tripleNegativo)
        assertEquals("Triple negativo", resTn.subtipoUsado)
        assertTrue(resTn.subtipoFueDerivado)

        val luminalBHer2Neg = tripleNegativo.copy(
            id = 6,
            re = 85.0,
            rp = 20.0,
            ki67 = 22.0
        )
        val resLumB = calculator.calcular(luminalBHer2Neg)
        assertEquals("Luminal B HER2-", resLumB.subtipoUsado)
        assertTrue(resLumB.subtipoFueDerivado)
    }

    @Test
    fun `grado histologico derivado de diferenciacion pleomorfismo e indice mitotico`() {
        val paciente = PacienteDetalle(
            id = 7,
            nombre = "Rosa",
            apellidos = "Paredes",
            edad = 52,
            ptTamanoMm = 22.0,
            totalGangliosInfiltrados = 1,
            gradoHistologico = "No evaluado",
            diferenciacionGlandular = "Intermedia", // 2
            pleomorfismo = "Moderado", // 2
            indiceMitotico = "2", // 2 -> suma = 6 -> grado 2
            subtipoMolecular = "Luminal A"
        )

        val res = calculator.calcular(paciente)

        assertEquals(2, res.gradoHistologicoUsado)
        assertTrue(res.gradoFueDerivado)
        // NPI = 0.2 * 2.2 + 2 + 2 = 4.44
        assertEquals(4.44, res.npi!!, 0.01)
    }
}
