package com.elmazraa.archiveapp.data.api

import com.elmazraa.archiveapp.data.model.Emplacement
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * 🌐 API pour les Emplacements
 */
interface EmplacementApi {

    /**
     * 📋 Récupérer tous les emplacements
     */
    @GET("emplacements")
    suspend fun getAllEmplacements(
        @Header("Authorization") token: String
    ): List<Emplacement>

    /**
     * ➕ Créer un nouvel emplacement (ADMIN)
     */
    @POST("emplacements")
    suspend fun creerEmplacement(
        @Header("Authorization") token: String,
        @Body emplacement: Emplacement
    ): Emplacement

    /**
     * ✏️ Modifier un emplacement existant (ADMIN)
     */
    @PUT("emplacements/{id}")
    suspend fun updateEmplacement(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body emplacement: Emplacement
    ): Emplacement
}