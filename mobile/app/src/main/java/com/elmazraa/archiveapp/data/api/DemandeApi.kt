package com.elmazraa.archiveapp.data.api

import com.elmazraa.archiveapp.data.model.DemandeArchiveDto
import com.elmazraa.archiveapp.data.model.DemandeRequest
import com.elmazraa.archiveapp.data.model.PagedResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 🌐 API pour les demandes d'archives
 */
interface DemandeApi {

    /**
     * 📨 Créer une nouvelle demande (EMPLOYE)
     */
    @POST("demandes")
    suspend fun creerDemande(
        @Header("Authorization") token: String,
        @Body request: DemandeRequest
    ): DemandeArchiveDto

    /**
     * 📋 Récupérer les demandes (EMPLOYE: ses demandes, ADMIN/AGENT: toutes)
     */
    @GET("demandes")
    suspend fun getMesDemandes(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50
    ): PagedResponse<DemandeArchiveDto>

    /**
     * ✅ Valider une demande (ADMIN/AGENT)
     */
    @PUT("demandes/{id}/valider")
    suspend fun validerDemande(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): DemandeArchiveDto

    /**
     * ❌ Refuser une demande (ADMIN/AGENT)
     */
    @PUT("demandes/{id}/refuser")
    suspend fun refuserDemande(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): DemandeArchiveDto
}