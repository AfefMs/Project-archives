package com.elmazraa.archiveapp.data.api

import com.elmazraa.archiveapp.data.model.MouvementArchiveDto
import com.elmazraa.archiveapp.data.model.PagedResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

/**
 * 🌐 API pour les Mouvements d'archive
 */
interface MouvementApi {

    /**
     * 📋 Récupérer tous les mouvements (paginé)
     */
    @GET("mouvements")
    suspend fun getAllMouvements(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 100
    ): PagedResponse<MouvementArchiveDto>
}