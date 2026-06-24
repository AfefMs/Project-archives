package com.elmazraa.archiveapp.data.api

import com.elmazraa.archiveapp.data.model.PagedUsersResponse
import com.elmazraa.archiveapp.data.model.User
import com.elmazraa.archiveapp.data.model.UserRequest
import retrofit2.http.*

interface UtilisateurApi {

    @GET("utilisateurs")
    suspend fun getAllUtilisateurs(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 100
    ): PagedUsersResponse

    @POST("utilisateurs")
    suspend fun creerUtilisateur(
        @Header("Authorization") token: String,
        @Body request: UserRequest
    ): User

    @PUT("utilisateurs/{id}")
    suspend fun modifierUtilisateur(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: UserRequest
    ): User
}