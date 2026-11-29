package com.oncologia.tumormama.data.remote

import com.oncologia.tumormama.domain.model.ApiWriteResponse
import com.oncologia.tumormama.domain.model.LoginResponse
import com.oncologia.tumormama.domain.model.PacienteDetalleResponse
import com.oncologia.tumormama.domain.model.PacientesListResponse
import com.oncologia.tumormama.domain.model.UsuariosListResponse
import retrofit2.http.Field
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface TumorApiService {

    @FormUrlEncoded
    @POST("login_api.php")
    suspend fun login(
        @Field("usuario") usuario: String,
        @Field("password") password: String,
        @Field("rol") rol: String
    ): LoginResponse

    @GET("logout.php")
    suspend fun logout()

    @GET("obtener.php")
    suspend fun obtenerPacientes(): PacientesListResponse

    @GET("obtener.php")
    suspend fun obtenerPacienteDetalle(
        @Query("id") id: Int
    ): PacienteDetalleResponse

    @FormUrlEncoded
    @POST("guardar.php")
    suspend fun guardarPaciente(
        @FieldMap campos: Map<String, String>
    ): ApiWriteResponse

    @FormUrlEncoded
    @POST("eliminar.php")
    suspend fun eliminarPaciente(
        @Field("id") id: Int
    ): ApiWriteResponse

    @GET("usuarios_obtener.php")
    suspend fun obtenerUsuarios(): UsuariosListResponse

    @FormUrlEncoded
    @POST("usuarios_guardar.php")
    suspend fun guardarUsuario(
        @FieldMap campos: Map<String, String>
    ): ApiWriteResponse

    @FormUrlEncoded
    @POST("usuarios_eliminar.php")
    suspend fun eliminarUsuario(
        @Field("id") id: Int
    ): ApiWriteResponse
}
