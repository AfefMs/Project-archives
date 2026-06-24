package com.elmazraa.archiveapp.data.api

import com.elmazraa.archiveapp.data.model.TypeArchive
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * 🌐 API pour les Types d'archive
 */
interface TypeArchiveApi {

    /**
     * 📋 Récupérer tous les types
     */
    @GET("types")
    suspend fun getAllTypes(
        @Header("Authorization") token: String
    ): List<TypeArchive>

    /**
     * ➕ Créer un nouveau type (ADMIN)
     */
    @POST("types")
    suspend fun creerType(
        @Header("Authorization") token: String,
        @Body type: TypeArchive
    ): TypeArchive

    /**
     * ✏️ Modifier un type (ADMIN)
     */
    @PUT("types/{id}")
    suspend fun modifierType(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body type: TypeArchive
    ): TypeArchive

    /**
     * 🗑️ Supprimer un type (ADMIN)
     */
    @DELETE("types/{id}")
    suspend fun supprimerType(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    )
}