package com.elmazraa.archiveapp.data.model

/**
 * 📄 Document attaché à une archive (DocumentArchiveDto backend)
 */
data class Document(
    val id: Long,
    val nomFichier: String = "",
    val typeFichier: String? = null,
    val cheminFichier: String? = null,
    val taille: Long? = null
)