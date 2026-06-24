package com.elmazraa.archiveapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 📦 Modèle Archive
 * Correspond au DTO ArchiveDto du backend
 */
data class Archive(
    val id: Long,
    val reference: String,
    val titre: String? = null,
    val description: String? = null,
    val disponible: Boolean? = true,
    val typeArchiveId: Long? = null,
    val emplacementId: Long? = null,
    val codeBarreValeur: String? = null
)

/**
 * 📝 Modèle pour CRÉER une archive (POST /api/archives)
 */
data class ArchiveRequest(
    val reference: String = "",
    val titre: String = "",
    val description: String? = null,
    val disponible: Boolean = true,
    @SerializedName("typeArchiveId")
    val typeArchiveId: Long? = null,
    @SerializedName("emplacementId")
    val emplacementId: Long? = null
)

/**
 * 📄 Format de la réponse paginée
 */
data class PagedResponse<T>(
    val content: List<T>,
    val totalElements: Long,
    val totalPages: Int,
    val number: Int,
    val size: Int
)