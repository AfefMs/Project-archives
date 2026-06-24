package com.elmazraa.archiveapp.data.api

import com.elmazraa.archiveapp.data.model.Zone
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * 🌐 API pour les Zones
 */
interface ZoneApi {

    /**
     * 📋 Récupérer toutes les zones
     */
    @GET("zones")
    suspend fun getAllZones(
        @Header("Authorization") token: String
    ): List<Zone>

    /**
     * ➕ Créer une nouvelle zone (ADMIN)
     */
    @POST("zones")
    suspend fun creerZone(
        @Header("Authorization") token: String,
        @Body zone: Zone
    ): Zone

    /**
     * ✏️ Modifier une zone existante (ADMIN)
     */
    @PUT("zones/{id}")
    suspend fun updateZone(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body zone: Zone
    ): Zone
}