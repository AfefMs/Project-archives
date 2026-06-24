package com.elmazraa.archiveapp.data.model

/**
 * 📨 Modèle pour créer une nouvelle demande d'archive
 *
 * Format envoyé au backend : POST /api/demandes
 * Le statut, demandeurId et dateDemande sont gérés côté backend.
 */
data class DemandeRequest(
    val archiveId: Long,
    val description: String,
    val dateRetourPrevue: String? = null  // Format ISO : "2026-05-15"
)

/**
 * 📩 Réponse du backend après création de demande
 */
data class DemandeArchiveDto(
    val id: Long? = null,
    val dateDemande: String? = null,
    val statut: String? = null,
    val archiveId: Long? = null,
    val demandeurId: Long? = null,
    val description: String? = null,
    val dateRetourPrevue: String? = null
)