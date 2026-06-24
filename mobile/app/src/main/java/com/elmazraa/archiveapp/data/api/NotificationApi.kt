package com.elmazraa.archiveapp.data.api

import com.elmazraa.archiveapp.data.model.Notification
import com.elmazraa.archiveapp.data.model.PagedResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 🌐 API pour les notifications
 */
interface NotificationApi {

    /**
     * 🔔 Récupérer mes notifications (paginées)
     * GET /api/notifications?page=0&size=50
     */
    @GET("notifications")
    suspend fun getMesNotifications(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50
    ): PagedResponse<Notification>

    /**
     * ✅ Marquer une notification comme lue
     * PUT /api/notifications/{id}/read
     */
    @PUT("notifications/{id}/read")
    suspend fun markAsRead(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): Notification
}