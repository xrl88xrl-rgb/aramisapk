package com.oncologia.tumormama.ui.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.oncologia.tumormama.domain.model.PacienteDetalle
import com.oncologia.tumormama.domain.risk.ResultadoRiesgoRecidiva
import java.io.File
import java.io.FileOutputStream

object PdfExporter {

    fun exportarYCompartirFicha(
        context: Context,
        paciente: PacienteDetalle,
        riesgo: ResultadoRiesgoRecidiva?
    ) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(157, 23, 77)
            textSize = 16f
            isFakeBoldText = true
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 12f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(51, 65, 85)
            textSize = 10.5f
        }

        var y = 44f
        canvas.drawText("REGISTRO DE TUMORES DE MAMA — FICHA CLÍNICA", 40f, y, titlePaint)
        y += 22f
        canvas.drawText(
            "Paciente: ${paciente.nombreCompleto}  |  ID: #${paciente.id ?: "-"}  |  Edad: ${paciente.edad ?: "-"} (${paciente.edadCat ?: "-"})",
            40f,
            y,
            bodyPaint
        )
        y += 18f
        canvas.drawText(
            "Localización: Mama ${paciente.mamaAfectada ?: "-"} · ${paciente.cuadranteAfectado ?: "-"}  |  Registro: ${paciente.fechaRegistro ?: "-"}",
            40f,
            y,
            bodyPaint
        )
        y += 26f

        fun drawLine(label: String, value: String?) {
            if (y > 790f) return
            canvas.drawText("$label: ${value?.takeIf { it.isNotBlank() } ?: "No registrado"}", 44f, y, bodyPaint)
            y += 15f
        }

        canvas.drawText("Columnas Calculadas y Estadificación", 40f, y, sectionPaint); y += 18f
        drawLine("IMC", paciente.imc?.let { "$it kg/m²" })
        drawLine("Tamaño US (tamano_t)", paciente.tamanoT?.let { "$it cm (${paciente.estadioT ?: "-"})" })
        drawLine("Tamaño Patológico (pt_tamano_mm)", paciente.ptTamanoMm?.let { "$it mm (${paciente.ptEstadio ?: "-"})" })
        drawLine("Ganglios infiltrados / resecados", "${paciente.totalGangliosInfiltrados ?: "-"} / ${paciente.totalGangliosResecados ?: "-"}")
        y += 10f

        canvas.drawText("Patología e Inmunohistoquímica", 40f, y, sectionPaint); y += 18f
        drawLine("Tipo histológico / Grado", "${paciente.tipoHistologico ?: "-"} · Grado ${paciente.gradoHistologico ?: "-"}")
        drawLine("RE / RP / Ki-67", "RE ${paciente.re ?: "-"}% · RP ${paciente.rp ?: "-"}% · Ki-67 ${paciente.ki67 ?: "-"}%")
        drawLine("HER2 / FISH / Subtipo", "${paciente.her2Score ?: "-"} / FISH ${paciente.her2Fish ?: "-"} / ${paciente.subtipoMolecular ?: "-"}")
        drawLine("Márgenes / Invasión LV / ECE", "${paciente.margenes ?: "-"} / L:${paciente.permeacionLinfatica ?: "-"} V:${paciente.permeacionVascular ?: "-"} / ${paciente.extensionExtracapsular ?: "-"}")
        y += 10f

        canvas.drawText("Estimación de Riesgo de Recidiva (10 años)", 40f, y, sectionPaint); y += 18f
        if (riesgo != null) {
            drawLine("Categoría", riesgo.categoria.etiqueta)
            drawLine("Riesgo estimado a 10 años", riesgo.riesgoPorcentaje?.let { "${"%.1f".format(it)}%" } ?: "Datos insuficientes")
            drawLine("Índice Pronóstico Nottingham (NPI)", riesgo.npi?.let { "${"%.2f".format(it)} (${riesgo.grupoNpi})" })
            drawLine("Multiplicador HR aplicado", "${"%.2f".format(riesgo.multiplicadorAplicado)}x")
        }
        y += 16f
        canvas.drawText(ResultadoRiesgoRecidiva.DESCARGO_CLINICO, 40f, y, bodyPaint)

        doc.finishPage(page)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "ficha_paciente_${paciente.id ?: "registro"}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Ficha Oncológica - ${paciente.nombreCompleto}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Compartir ficha clínica PDF"))
    }
}
