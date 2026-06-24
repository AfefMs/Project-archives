package com.elmazraa.archiveapp.data.api

import com.elmazraa.archiveapp.data.model.Document
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.http.*

/**
 * 🌐 API pour les documents d'archive
 */
interface DocumentApi {

    @GET("documents/archive/{archiveId}")
    suspend fun getDocuments(
        @Header("Authorization") token: String,
        @Path("archiveId") archiveId: Long
    ): List<Document>

    @Multipart
    @POST("documents/upload/{archiveId}")
    suspend fun uploadDocument(
        @Header("Authorization") token: String,
        @Path("archiveId") archiveId: Long,
        @Part file: MultipartBody.Part
    ): Document

    /**
     * ⬇️ Télécharger un document avec le token
     */
    @GET("documents/download/{id}")
    suspend fun downloadDocument(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    ): ResponseBody

    @DELETE("documents/{id}")
    suspend fun supprimerDocument(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    )
}