package com.oncologia.tumormama.domain.model

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull

/**
 * Deserializador tolerante para enteros que PDO/MySQL pueden devolver como string ("54"), número (54) o null/"".
 */
object FlexibleIntSerializer : KSerializer<Int?> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleInt", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Int?) {
        if (value == null) encoder.encodeNull() else encoder.encodeInt(value)
    }

    override fun deserialize(decoder: Decoder): Int? {
        val jsonDecoder = decoder as? JsonDecoder
            ?: return decoder.decodeString().trim().toIntOrNull()
        val element = jsonDecoder.decodeJsonElement()
        if (element is JsonNull) return null
        val primitive = element as? JsonPrimitive ?: return null
        primitive.intOrNull?.let { return it }
        val text = primitive.content.trim()
        if (text.isEmpty() || text.equals("null", ignoreCase = true)) return null
        return text.toIntOrNull() ?: text.toDoubleOrNull()?.toInt()
    }
}

/**
 * Deserializador tolerante para decimales que PDO/MySQL pueden devolver como string ("27.4"), número (27.4) o null/"".
 */
object FlexibleDoubleSerializer : KSerializer<Double?> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleDouble", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Double?) {
        if (value == null) encoder.encodeNull() else encoder.encodeDouble(value)
    }

    override fun deserialize(decoder: Decoder): Double? {
        val jsonDecoder = decoder as? JsonDecoder
            ?: return decoder.decodeString().trim().replace(",", ".").toDoubleOrNull()
        val element = jsonDecoder.decodeJsonElement()
        if (element is JsonNull) return null
        val primitive = element as? JsonPrimitive ?: return null
        primitive.doubleOrNull?.let { return it }
        val text = primitive.content.trim().replace(",", ".")
        if (text.isEmpty() || text.equals("null", ignoreCase = true)) return null
        return text.toDoubleOrNull()
    }
}

/**
 * Deserializador tolerante para textos que pueden llegar como número o null desde PDO.
 */
object FlexibleStringSerializer : KSerializer<String?> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleString", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: String?) {
        if (value == null) encoder.encodeNull() else encoder.encodeString(value)
    }

    override fun deserialize(decoder: Decoder): String? {
        val jsonDecoder = decoder as? JsonDecoder ?: return decoder.decodeString()
        val element = jsonDecoder.decodeJsonElement()
        if (element is JsonNull) return null
        val primitive = element as? JsonPrimitive ?: return null
        val content = primitive.content.trim()
        return if (content.isEmpty() || content.equals("null", ignoreCase = true)) null else content
    }
}

@Serializable
data class LoginResponse(
    val ok: Boolean = false,
    @Serializable(with = FlexibleStringSerializer::class)
    val nombre: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val rol: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val mensaje: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val error: String? = null
)

@Serializable
data class ApiWriteResponse(
    val ok: Boolean = false,
    @Serializable(with = FlexibleStringSerializer::class)
    val mensaje: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val error: String? = null,
    @Serializable(with = FlexibleIntSerializer::class)
    val id: Int? = null
)

@Serializable
data class PacientesListResponse(
    val data: List<PacienteResumen> = emptyList(),
    @Serializable(with = FlexibleStringSerializer::class)
    val error: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val mensaje: String? = null
)

@Serializable
data class PacienteDetalleResponse(
    val registro: PacienteDetalle? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val error: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val mensaje: String? = null
)

@Serializable
data class UsuariosListResponse(
    val data: List<UsuarioDto> = emptyList(),
    @Serializable(with = FlexibleStringSerializer::class)
    val error: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val mensaje: String? = null
)

@Serializable
data class UsuarioDto(
    @Serializable(with = FlexibleIntSerializer::class)
    val id: Int? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val usuario: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val nombre: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val rol: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val creado: String? = null
)

@Serializable
data class PacienteResumen(
    @Serializable(with = FlexibleIntSerializer::class)
    val id: Int? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val nombre: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val apellidos: String? = null,
    @Serializable(with = FlexibleIntSerializer::class)
    val edad: Int? = null,
    @SerialName("edad_cat")
    @Serializable(with = FlexibleStringSerializer::class)
    val edadCat: String? = null,
    @SerialName("mama_afectada")
    @Serializable(with = FlexibleStringSerializer::class)
    val mamaAfectada: String? = null,
    @SerialName("cuadrante_afectado")
    @Serializable(with = FlexibleStringSerializer::class)
    val cuadranteAfectado: String? = null,
    @SerialName("tamano_t")
    @Serializable(with = FlexibleDoubleSerializer::class)
    val tamanoT: Double? = null,
    @SerialName("estadio_t")
    @Serializable(with = FlexibleStringSerializer::class)
    val estadioT: String? = null,
    @SerialName("her2_score")
    @Serializable(with = FlexibleStringSerializer::class)
    val her2Score: String? = null,
    @Serializable(with = FlexibleDoubleSerializer::class)
    val re: Double? = null,
    @Serializable(with = FlexibleDoubleSerializer::class)
    val rp: Double? = null,
    @Serializable(with = FlexibleDoubleSerializer::class)
    val ki67: Double? = null,
    @SerialName("total_ganglios_infiltrados")
    @Serializable(with = FlexibleIntSerializer::class)
    val totalGangliosInfiltrados: Int? = null,
    @Serializable(with = FlexibleIntSerializer::class)
    val sobrevida: Int? = null,
    @SerialName("estado_vital")
    @Serializable(with = FlexibleStringSerializer::class)
    val estadoVital: String? = null,
    @SerialName("recidiva_tumoral")
    @Serializable(with = FlexibleStringSerializer::class)
    val recidivaTumoral: String? = null,
    @SerialName("fecha_registro")
    @Serializable(with = FlexibleStringSerializer::class)
    val fechaRegistro: String? = null
) {
    val nombreCompleto: String
        get() = listOfNotNull(nombre, apellidos).joinToString(" ").ifBlank { "Paciente #${id ?: "-"}" }
}

@Serializable
data class PacienteDetalle(
    @Serializable(with = FlexibleIntSerializer::class)
    val id: Int? = null,

    // Sección 1: Datos generales
    @Serializable(with = FlexibleStringSerializer::class)
    val nombre: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val apellidos: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val cirujano: String? = null,
    @Serializable(with = FlexibleIntSerializer::class)
    val edad: Int? = null,
    @SerialName("peso_kg")
    @Serializable(with = FlexibleDoubleSerializer::class)
    val pesoKg: Double? = null,
    @SerialName("talla_cm")
    @Serializable(with = FlexibleDoubleSerializer::class)
    val tallaCm: Double? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val menopausia: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val antecedentes: String? = null,
    @SerialName("antecedente_familiar_ca")
    @Serializable(with = FlexibleStringSerializer::class)
    val antecedenteFamiliarCa: String? = null,

    // Sección 2: Clínica e imagen
    @SerialName("mama_afectada")
    @Serializable(with = FlexibleStringSerializer::class)
    val mamaAfectada: String? = null,
    @SerialName("cuadrante_afectado")
    @Serializable(with = FlexibleStringSerializer::class)
    val cuadranteAfectado: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val multifocalidad: String? = null,
    @SerialName("estado_ganglionar_clinico")
    @Serializable(with = FlexibleStringSerializer::class)
    val estadoGanglionarClinico: String? = null,
    @SerialName("invasion_local_clinica")
    @Serializable(with = FlexibleStringSerializer::class)
    val invasionLocalClinica: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val neoadyuvancia: String? = null,
    @SerialName("birads_us")
    @Serializable(with = FlexibleStringSerializer::class)
    val biradsUs: String? = null,
    @SerialName("birads_mx")
    @Serializable(with = FlexibleStringSerializer::class)
    val biradsMx: String? = null,
    @SerialName("calcificaciones_mx")
    @Serializable(with = FlexibleStringSerializer::class)
    val calcificacionesMx: String? = null,

    // Sección 3: Ultrasonido axilar y tumoral
    @SerialName("us_axilar")
    @Serializable(with = FlexibleStringSerializer::class)
    val usAxilar: String? = null,
    @SerialName("us_ganglios_sospechosos")
    @Serializable(with = FlexibleIntSerializer::class)
    val usGangliosSospechosos: Int? = null,
    @SerialName("us_grosor_cortical_mm")
    @Serializable(with = FlexibleDoubleSerializer::class)
    val usGrosorCorticalMm: Double? = null,
    @SerialName("us_hilio_graso")
    @Serializable(with = FlexibleStringSerializer::class)
    val usHilioGraso: String? = null,
    @SerialName("us_diametro_corto_mm")
    @Serializable(with = FlexibleDoubleSerializer::class)
    val usDiametroCortoMm: Double? = null,
    @SerialName("us_diametro_largo_mm")
    @Serializable(with = FlexibleDoubleSerializer::class)
    val usDiametroLargoMm: Double? = null,
    @SerialName("us_forma_ganglio")
    @Serializable(with = FlexibleStringSerializer::class)
    val usFormaGanglio: String? = null,
    @SerialName("descripcion_us")
    @Serializable(with = FlexibleStringSerializer::class)
    val descripcionUs: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val paaf: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val trucut: String? = null,

    // Sección 4: Patología
    @SerialName("tipo_histologico")
    @Serializable(with = FlexibleStringSerializer::class)
    val tipoHistologico: String? = null,
    @SerialName("grado_histologico")
    @Serializable(with = FlexibleStringSerializer::class)
    val gradoHistologico: String? = null,
    @SerialName("indice_mitotico")
    @Serializable(with = FlexibleStringSerializer::class)
    val indiceMitotico: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val pleomorfismo: String? = null,
    @SerialName("necrosis_tumoral")
    @Serializable(with = FlexibleStringSerializer::class)
    val necrosisTumoral: String? = null,
    @SerialName("diferenciacion_glandular")
    @Serializable(with = FlexibleStringSerializer::class)
    val diferenciacionGlandular: String? = null,
    @SerialName("inflamacion_leucocitaria")
    @Serializable(with = FlexibleStringSerializer::class)
    val inflamacionLeucocitaria: String? = null,
    @SerialName("pt_tamano_mm")
    @Serializable(with = FlexibleDoubleSerializer::class)
    val ptTamanoMm: Double? = null,
    @SerialName("permeacion_linfatica")
    @Serializable(with = FlexibleStringSerializer::class)
    val permeacionLinfatica: String? = null,
    @SerialName("permeacion_vascular")
    @Serializable(with = FlexibleStringSerializer::class)
    val permeacionVascular: String? = null,
    @SerialName("invasion_perineural")
    @Serializable(with = FlexibleStringSerializer::class)
    val invasionPerineural: String? = null,
    @SerialName("extension_extracapsular")
    @Serializable(with = FlexibleStringSerializer::class)
    val extensionExtracapsular: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val margenes: String? = null,

    // Sección 5: Inmunohistoquímica
    @Serializable(with = FlexibleStringSerializer::class)
    val ihq: String? = null,
    @Serializable(with = FlexibleDoubleSerializer::class)
    val re: Double? = null,
    @Serializable(with = FlexibleDoubleSerializer::class)
    val rp: Double? = null,
    @SerialName("her2_score")
    @Serializable(with = FlexibleStringSerializer::class)
    val her2Score: String? = null,
    @SerialName("her2_fish")
    @Serializable(with = FlexibleStringSerializer::class)
    val her2Fish: String? = null,
    @Serializable(with = FlexibleDoubleSerializer::class)
    val ki67: Double? = null,
    @SerialName("subtipo_molecular")
    @Serializable(with = FlexibleStringSerializer::class)
    val subtipoMolecular: String? = null,

    // Sección 6: Cirugía, ganglios y evolución
    @SerialName("fecha_cirugia")
    @Serializable(with = FlexibleStringSerializer::class)
    val fechaCirugia: String? = null,
    @SerialName("tec_q")
    @Serializable(with = FlexibleStringSerializer::class)
    val tecQ: String? = null,
    @SerialName("tipo_cirugia_mama")
    @Serializable(with = FlexibleStringSerializer::class)
    val tipoCirugiaMama: String? = null,
    @SerialName("bgc_realizada")
    @Serializable(with = FlexibleStringSerializer::class)
    val bgcRealizada: String? = null,
    @SerialName("bgc_metodo")
    @Serializable(with = FlexibleStringSerializer::class)
    val bgcMetodo: String? = null,
    @SerialName("bgc_n_extraidos")
    @Serializable(with = FlexibleIntSerializer::class)
    val bgcNExtraidos: Int? = null,
    @SerialName("bgc_n_positivos")
    @Serializable(with = FlexibleIntSerializer::class)
    val bgcNPositivos: Int? = null,
    @SerialName("bgc_intraop_resultado")
    @Serializable(with = FlexibleStringSerializer::class)
    val bgcIntraopResultado: String? = null,
    @SerialName("bgc_tamano_metastasis")
    @Serializable(with = FlexibleStringSerializer::class)
    val bgcTamanoMetastasis: String? = null,
    @SerialName("ganglios_palpables_transop")
    @Serializable(with = FlexibleStringSerializer::class)
    val gangliosPalpablesTransop: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val linfadenectomia: String? = null,
    @SerialName("metodo_confirmacion_ganglionar")
    @Serializable(with = FlexibleStringSerializer::class)
    val metodoConfirmacionGanglionar: String? = null,
    @SerialName("infiltracion_ganglionar_axilar")
    @Serializable(with = FlexibleStringSerializer::class)
    val infiltracionGanglionarAxilar: String? = null,
    @SerialName("total_ganglios_resecados")
    @Serializable(with = FlexibleIntSerializer::class)
    val totalGangliosResecados: Int? = null,
    @SerialName("total_ganglios_infiltrados")
    @Serializable(with = FlexibleIntSerializer::class)
    val totalGangliosInfiltrados: Int? = null,

    // Evolución
    @SerialName("tratamiento_oncologico")
    @Serializable(with = FlexibleStringSerializer::class)
    val tratamientoOncologico: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val complicados: String? = null,
    @Serializable(with = FlexibleStringSerializer::class)
    val complicaciones: String? = null,
    @SerialName("recidiva_tumoral")
    @Serializable(with = FlexibleStringSerializer::class)
    val recidivaTumoral: String? = null,
    @SerialName("estado_vital")
    @Serializable(with = FlexibleStringSerializer::class)
    val estadoVital: String? = null,
    @Serializable(with = FlexibleIntSerializer::class)
    val sobrevida: Int? = null,

    // Columnas generadas por la BD (SOLO LECTURA)
    @Serializable(with = FlexibleDoubleSerializer::class)
    val imc: Double? = null,
    @SerialName("edad_cat")
    @Serializable(with = FlexibleStringSerializer::class)
    val edadCat: String? = null,
    @SerialName("tamano_t")
    @Serializable(with = FlexibleDoubleSerializer::class)
    val tamanoT: Double? = null,
    @SerialName("estadio_t")
    @Serializable(with = FlexibleStringSerializer::class)
    val estadioT: String? = null,
    @SerialName("pt_estadio")
    @Serializable(with = FlexibleStringSerializer::class)
    val ptEstadio: String? = null,
    @SerialName("fecha_registro")
    @Serializable(with = FlexibleStringSerializer::class)
    val fechaRegistro: String? = null
) {
    val nombreCompleto: String
        get() = listOfNotNull(nombre, apellidos).joinToString(" ").ifBlank { "Paciente #${id ?: "-"}" }
}

/**
 * Estado editable del formulario de paciente.
 * Nunca incluye columnas generadas por la BD en `toFormMap()`.
 */
data class PacienteFormulario(
    val id: Int? = null,

    // 1. Datos generales
    val nombre: String = "",
    val apellidos: String = "",
    val cirujano: String = "",
    val edad: String = "",
    val pesoKg: String = "",
    val tallaCm: String = "",
    val menopausia: String = "",
    val antecedentes: String = "",
    val antecedenteFamiliarCa: String = "",

    // 2. Clínica e imagen
    val mamaAfectada: String = "",
    val cuadranteAfectado: String = "",
    val multifocalidad: String = "",
    val estadoGanglionarClinico: String = "",
    val invasionLocalClinica: String = "",
    val neoadyuvancia: String = "",
    val biradsUs: String = "",
    val biradsMx: String = "",
    val calcificacionesMx: String = "",

    // 3. Ultrasonido axilar y tumoral
    val usAxilar: String = "",
    val usGangliosSospechosos: String = "",
    val usGrosorCorticalMm: String = "",
    val usHilioGraso: String = "",
    val usDiametroCortoMm: String = "",
    val usDiametroLargoMm: String = "",
    val usFormaGanglio: String = "",
    val descripcionUs: String = "",
    val paaf: String = "",
    val trucut: String = "",

    // 4. Patología
    val tipoHistologico: String = "",
    val gradoHistologico: String = "",
    val indiceMitotico: String = "",
    val pleomorfismo: String = "",
    val necrosisTumoral: String = "",
    val diferenciacionGlandular: String = "",
    val inflamacionLeucocitaria: String = "",
    val ptTamanoMm: String = "",
    val permeacionLinfatica: String = "",
    val permeacionVascular: String = "",
    val invasionPerineural: String = "",
    val extensionExtracapsular: String = "",
    val margenes: String = "",

    // 5. Inmunohistoquímica
    val ihq: String = "",
    val re: String = "",
    val rp: String = "",
    val her2Score: String = "",
    val her2Fish: String = "",
    val ki67: String = "",
    val subtipoMolecular: String = "",

    // 6. Cirugía, ganglios y evolución
    val fechaCirugia: String = "",
    val tecQ: String = "",
    val tipoCirugiaMama: String = "",
    val bgcRealizada: String = "",
    val bgcMetodo: String = "",
    val bgcNExtraidos: String = "",
    val bgcNPositivos: String = "",
    val bgcIntraopResultado: String = "",
    val bgcTamanoMetastasis: String = "",
    val gangliosPalpablesTransop: String = "",
    val linfadenectomia: String = "",
    val metodoConfirmacionGanglionar: String = "",
    val infiltracionGanglionarAxilar: String = "",
    val totalGangliosResecados: String = "",
    val totalGangliosInfiltrados: String = "",
    val tratamientoOncologico: String = "",
    val complicados: String = "",
    val complicaciones: String = "",
    val recidivaTumoral: String = "",
    val estadoVital: String = "",
    val sobrevida: String = ""
) {
    /**
     * Genera el cuerpo form-urlencoded para guardar.php.
     * Campos vacíos se envían como "" y jamás se incluyen columnas calculadas de la BD.
     */
    fun toFormMap(): Map<String, String> = buildMap {
        if (id != null) put("id", id.toString())
        put("nombre", nombre.trim())
        put("apellidos", apellidos.trim())
        put("cirujano", cirujano.trim())
        put("edad", edad.trim())
        put("peso_kg", pesoKg.trim().replace(",", "."))
        put("talla_cm", tallaCm.trim().replace(",", "."))
        put("menopausia", menopausia.trim())
        put("antecedentes", antecedentes.trim())
        put("antecedente_familiar_ca", antecedenteFamiliarCa.trim())

        put("mama_afectada", mamaAfectada.trim())
        put("cuadrante_afectado", cuadranteAfectado.trim())
        put("multifocalidad", multifocalidad.trim())
        put("estado_ganglionar_clinico", estadoGanglionarClinico.trim())
        put("invasion_local_clinica", invasionLocalClinica.trim())
        put("neoadyuvancia", neoadyuvancia.trim())
        put("birads_us", biradsUs.trim())
        put("birads_mx", biradsMx.trim())
        put("calcificaciones_mx", calcificacionesMx.trim())

        put("us_axilar", usAxilar.trim())
        put("us_ganglios_sospechosos", usGangliosSospechosos.trim())
        put("us_grosor_cortical_mm", usGrosorCorticalMm.trim().replace(",", "."))
        put("us_hilio_graso", usHilioGraso.trim())
        put("us_diametro_corto_mm", usDiametroCortoMm.trim().replace(",", "."))
        put("us_diametro_largo_mm", usDiametroLargoMm.trim().replace(",", "."))
        put("us_forma_ganglio", usFormaGanglio.trim())
        put("descripcion_us", descripcionUs.trim())
        put("paaf", paaf.trim())
        put("trucut", trucut.trim())

        put("tipo_histologico", tipoHistologico.trim())
        put("grado_histologico", gradoHistologico.trim())
        put("indice_mitotico", indiceMitotico.trim())
        put("pleomorfismo", pleomorfismo.trim())
        put("necrosis_tumoral", necrosisTumoral.trim())
        put("diferenciacion_glandular", diferenciacionGlandular.trim())
        put("inflamacion_leucocitaria", inflamacionLeucocitaria.trim())
        put("pt_tamano_mm", ptTamanoMm.trim().replace(",", "."))
        put("permeacion_linfatica", permeacionLinfatica.trim())
        put("permeacion_vascular", permeacionVascular.trim())
        put("invasion_perineural", invasionPerineural.trim())
        put("extension_extracapsular", extensionExtracapsular.trim())
        put("margenes", margenes.trim())

        put("ihq", ihq.trim())
        put("re", re.trim().replace(",", "."))
        put("rp", rp.trim().replace(",", "."))
        put("her2_score", her2Score.trim())
        put("her2_fish", her2Fish.trim())
        put("ki67", ki67.trim().replace(",", "."))
        put("subtipo_molecular", subtipoMolecular.trim())

        put("fecha_cirugia", fechaCirugia.trim())
        put("tec_q", tecQ.trim())
        put("tipo_cirugia_mama", tipoCirugiaMama.trim())
        put("bgc_realizada", bgcRealizada.trim())
        put("bgc_metodo", bgcMetodo.trim())
        put("bgc_n_extraidos", bgcNExtraidos.trim())
        put("bgc_n_positivos", bgcNPositivos.trim())
        put("bgc_intraop_resultado", bgcIntraopResultado.trim())
        put("bgc_tamano_metastasis", bgcTamanoMetastasis.trim())
        put("ganglios_palpables_transop", gangliosPalpablesTransop.trim())
        put("linfadenectomia", linfadenectomia.trim())
        put("metodo_confirmacion_ganglionar", metodoConfirmacionGanglionar.trim())
        put("infiltracion_ganglionar_axilar", infiltracionGanglionarAxilar.trim())
        put("total_ganglios_resecados", totalGangliosResecados.trim())
        put("total_ganglios_infiltrados", totalGangliosInfiltrados.trim())

        put("tratamiento_oncologico", tratamientoOncologico.trim())
        put("complicados", complicados.trim())
        put("complicaciones", complicaciones.trim())
        put("recidiva_tumoral", recidivaTumoral.trim())
        put("estado_vital", estadoVital.trim())
        put("sobrevida", sobrevida.trim())
    }

    companion object {
        fun fromDetalle(d: PacienteDetalle): PacienteFormulario = PacienteFormulario(
            id = d.id,
            nombre = d.nombre.orEmpty(),
            apellidos = d.apellidos.orEmpty(),
            cirujano = d.cirujano.orEmpty(),
            edad = d.edad?.toString().orEmpty(),
            pesoKg = d.pesoKg?.toString().orEmpty(),
            tallaCm = d.tallaCm?.toString().orEmpty(),
            menopausia = d.menopausia.orEmpty(),
            antecedentes = d.antecedentes.orEmpty(),
            antecedenteFamiliarCa = d.antecedenteFamiliarCa.orEmpty(),
            mamaAfectada = d.mamaAfectada.orEmpty(),
            cuadranteAfectado = d.cuadranteAfectado.orEmpty(),
            multifocalidad = d.multifocalidad.orEmpty(),
            estadoGanglionarClinico = d.estadoGanglionarClinico.orEmpty(),
            invasionLocalClinica = d.invasionLocalClinica.orEmpty(),
            neoadyuvancia = d.neoadyuvancia.orEmpty(),
            biradsUs = d.biradsUs.orEmpty(),
            biradsMx = d.biradsMx.orEmpty(),
            calcificacionesMx = d.calcificacionesMx.orEmpty(),
            usAxilar = d.usAxilar.orEmpty(),
            usGangliosSospechosos = d.usGangliosSospechosos?.toString().orEmpty(),
            usGrosorCorticalMm = d.usGrosorCorticalMm?.toString().orEmpty(),
            usHilioGraso = d.usHilioGraso.orEmpty(),
            usDiametroCortoMm = d.usDiametroCortoMm?.toString().orEmpty(),
            usDiametroLargoMm = d.usDiametroLargoMm?.toString().orEmpty(),
            usFormaGanglio = d.usFormaGanglio.orEmpty(),
            descripcionUs = d.descripcionUs.orEmpty(),
            paaf = d.paaf.orEmpty(),
            trucut = d.trucut.orEmpty(),
            tipoHistologico = d.tipoHistologico.orEmpty(),
            gradoHistologico = d.gradoHistologico.orEmpty(),
            indiceMitotico = d.indiceMitotico.orEmpty(),
            pleomorfismo = d.pleomorfismo.orEmpty(),
            necrosisTumoral = d.necrosisTumoral.orEmpty(),
            diferenciacionGlandular = d.diferenciacionGlandular.orEmpty(),
            inflamacionLeucocitaria = d.inflamacionLeucocitaria.orEmpty(),
            ptTamanoMm = d.ptTamanoMm?.toString().orEmpty(),
            permeacionLinfatica = d.permeacionLinfatica.orEmpty(),
            permeacionVascular = d.permeacionVascular.orEmpty(),
            invasionPerineural = d.invasionPerineural.orEmpty(),
            extensionExtracapsular = d.extensionExtracapsular.orEmpty(),
            margenes = d.margenes.orEmpty(),
            ihq = d.ihq.orEmpty(),
            re = d.re?.toString().orEmpty(),
            rp = d.rp?.toString().orEmpty(),
            her2Score = d.her2Score.orEmpty(),
            her2Fish = d.her2Fish.orEmpty(),
            ki67 = d.ki67?.toString().orEmpty(),
            subtipoMolecular = d.subtipoMolecular.orEmpty(),
            fechaCirugia = d.fechaCirugia.orEmpty(),
            tecQ = d.tecQ.orEmpty(),
            tipoCirugiaMama = d.tipoCirugiaMama.orEmpty(),
            bgcRealizada = d.bgcRealizada.orEmpty(),
            bgcMetodo = d.bgcMetodo.orEmpty(),
            bgcNExtraidos = d.bgcNExtraidos?.toString().orEmpty(),
            bgcNPositivos = d.bgcNPositivos?.toString().orEmpty(),
            bgcIntraopResultado = d.bgcIntraopResultado.orEmpty(),
            bgcTamanoMetastasis = d.bgcTamanoMetastasis.orEmpty(),
            gangliosPalpablesTransop = d.gangliosPalpablesTransop.orEmpty(),
            linfadenectomia = d.linfadenectomia.orEmpty(),
            metodoConfirmacionGanglionar = d.metodoConfirmacionGanglionar.orEmpty(),
            infiltracionGanglionarAxilar = d.infiltracionGanglionarAxilar.orEmpty(),
            totalGangliosResecados = d.totalGangliosResecados?.toString().orEmpty(),
            totalGangliosInfiltrados = d.totalGangliosInfiltrados?.toString().orEmpty(),
            tratamientoOncologico = d.tratamientoOncologico.orEmpty(),
            complicados = d.complicados.orEmpty(),
            complicaciones = d.complicaciones.orEmpty(),
            recidivaTumoral = d.recidivaTumoral.orEmpty(),
            estadoVital = d.estadoVital.orEmpty(),
            sobrevida = d.sobrevida?.toString().orEmpty()
        )
    }
}
