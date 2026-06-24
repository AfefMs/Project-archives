package com.elmazraa.archiveapp.data.api

import com.elmazraa.archiveapp.data.model.LoginRequest
import com.elmazraa.archiveapp.data.model.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * 🔐 Endpoints d'authentification
 * Correspond à AuthController.java côté backend
 */
interface AuthApi {

    /**
     * POST /api/auth/login
     * Envoie email + mot de passe, reçoit un token JWT (String)
     */
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): String

    /**
     * GET /api/auth/me
     * Récupère l'utilisateur actuellement connecté
     * Nécessite le token JWT dans l'en-tête Authorization
     */
    @GET("auth/me")
    suspend fun getCurrentUser(
        @Header("Authorization") token: String
    ): User
}