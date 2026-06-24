package com.elmazraa.archiveapp.data.api

import com.elmazraa.archiveapp.data.model.CodeBarre
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

/**
 * 📊 Endpoints des codes-barres
 * Correspond à CodeBarreController.java côté backend
 */
interface CodeBarreApi {

    /**
     * GET /api/codebarres/{valeur}
     * Récupère les détails d'un code-barres scanné
     */
    @GET("codebarres/{valeur}")
    suspend fun getByValeur(
        @Header("Authorization") token: String,
        @Path("valeur") valeur: String
    ): CodeBarre
}