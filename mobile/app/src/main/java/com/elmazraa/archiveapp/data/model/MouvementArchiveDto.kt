package com.elmazraa.archiveapp.data.model

/**
 * 🔄 Mouvement d'archive (entrée/sortie)
 * Reflète le backend MouvementArchiveDto
 */
data class MouvementArchiveDto(
    val id: Long? = null,
    val typeMouvement: String? = null,
    val dateMouvement: String? = null,
    val archiveId: Long? = null,
    val archiveReference: String? = null,
    val archiveTitre: String? = null,
    val agentId: Long? = null,
    val agentNom: String? = null
)