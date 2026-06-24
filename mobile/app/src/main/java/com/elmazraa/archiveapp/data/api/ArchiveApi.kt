package com.elmazraa.archiveapp.data.api

import com.elmazraa.archiveapp.data.model.Archive
import com.elmazraa.archiveapp.data.model.ArchiveRequest
import com.elmazraa.archiveapp.data.model.PagedResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 🌐 API pour les archives
 */
interface ArchiveApi {

    /**
     * 📦 Récupérer toutes les archives (paginées)
     * GET /api/archives?page=0&size=100
     */
    @GET("archives")
    suspend fun getAllArchives(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 100
    ): PagedResponse<Archive>

    /**
     * ➕ Créer une nouvelle archive
     * POST /api/archives
     */
    @POST("archives")
    suspend fun creerArchive(
        @Header("Authorization") token: String,
        @Body request: ArchiveRequest
    ): Archive

    /**
     * 🔄 Retourner une archive (la rendre disponible)
     * PUT /api/archives/{id}/retour
     */
    @PUT("archives/{id}/retour")
    suspend fun retournerArchive(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Archive

    /**
     * 🗑️ Supprimer une archive (ADMIN uniquement)
     * DELETE /api/archives/{id}
     */
    @DELETE("archives/{id}")
    suspend fun supprimerArchive(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    )
}