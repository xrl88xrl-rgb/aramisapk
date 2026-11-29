from pathlib import Path
# Fix CatalogosClinicos with exact values
p = Path(r"D:\mama\android\app\src\main\java\com\oncologia\tumormama\domain\model\CatalogosClinicos.kt")
content = r'''package com.oncologia.tumormama.domain.model

/**
 * Catálogos exactos aceptados por el esquema de la base de datos `tumor` (MySQL/MariaDB).
 */
object CatalogosClinicos {
    val roles = listOf("Administrador", "Usuario")

    // Datos generales
    val menopausia = listOf("Premenopáusica", "Posmenopáusica", "No determinada")
    val siNoNoEvaluado = listOf("Sí", "No", "No evaluado")
    val siNoNoRealizado = listOf("Sí", "No", "No realizado")
    val siNo = listOf("Sí", "No")

    // Clínica e imagen
    val mamaAfectada = listOf("Derecha", "Izquierda", "Bilateral")
    val cuadranteAfectado = listOf(
        "Superior externo",
        "Superior interno",
        "Inferior externo",
        "Inferior interno",
        "Retroareolar",
        "Central",
        "Multicéntrico"
    )
    val multifocalidad = listOf("Unifocal", "Multifocal", "Multicéntrico")
    val estadoGanglionarClinico = listOf("cN0", "cN1", "cN2", "cN3")
    val invasionLocalClinica = listOf("Ninguna", "Piel", "Pezón", "Pared torácica", "Varias")

    // Ultrasonido
    val usAxilar = listOf("Normal", "Patológico", "No realizado")
    val usHilioGraso = listOf("Conservado", "Perdido", "No evaluado")
    val usFormaGanglio = listOf("Ovalado", "Redondeado", "Irregular", "No evaluado")

    // Patología
    val gradoHistologico = listOf("I", "II", "III", "No evaluado")
    val indiceMitotico = listOf("1", "2", "3", "No evaluado")
    val pleomorfismo = listOf("Leve", "Moderado", "Marcado", "No evaluado")
    val diferenciacionGlandular = listOf("Alta", "Intermedia", "Baja", "No evaluado")
    val inflamacionLeucocitaria = listOf("Leve", "Moderada", "Marcada", "Ausente")
    val margenes = listOf("Libres", "Comprometidos", "Cercanos")

    // Inmunohistoquímica
    val her2Score = listOf("0", "1+", "2+", "3+", "No evaluado")
    val her2Fish = listOf("Positivo", "Negativo", "No realizado")
    val subtipoMolecular = listOf(
        "Luminal A",
        "Luminal B HER2-",
        "Luminal B HER2+",
        "HER2 enriquecido",
        "Triple negativo",
        "No determinado"
    )

    // Cirugía y ganglios
    val tipoCirugiaMama = listOf("Conservadora", "Mastectomía")
    val bgcRealizada = listOf("Sí", "No", "Fallida")
    val bgcMetodo = listOf("Azul", "Radiotrazador", "Ambos")
    val bgcIntraopResultado = listOf("Positivo", "Negativo", "No realizado")
    val bgcTamanoMetastasis = listOf(
        "Macrometástasis",
        "Micrometástasis",
        "Células aisladas",
        "Negativo",
        "No evaluado"
    )
    val linfadenectomia = listOf("No", "Nivel I-II", "Nivel I-III")
    val metodoConfirmacionGanglionar = listOf("Centinela", "Linfadenectomía", "Ambos")

    // Evolución
    val recidivaTumoral = listOf("Sí", "No", "En seguimiento")
    val estadoVital = listOf("Viva", "Fallecida", "Perdida")
}
'''
p.write_text(content, encoding="utf-8", newline="\n")
print("ok")
