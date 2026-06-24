package com.elmazraa.archiveapp.data.model

/**
 * Représente un code-barres avec son archive associée.
 * Correspond à la réponse de GET /api/codebarres/{valeur}
 */
data class CodeBarre(
    val id: Long,
    val valeur: String,
    val dateGeneration: String?,
    val archiveId: Long?,
    val archiveReference: String?,
    val archiveTitre: String?
)