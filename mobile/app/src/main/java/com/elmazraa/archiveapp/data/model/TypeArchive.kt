package com.elmazraa.archiveapp.data.model

/**
 * 📂 Type d'archive (GET /api/types)
 * Champs backend : id, libelle, description
 */
data class TypeArchive(
    val id: Long,
    val libelle: String = "",
    val description: String? = null
)

/**
 * 🗺️ Zone (GET /api/zones)
 * Champs backend : id, nom
 */
data class Zone(
    val id: Long,
    val nom: String = ""
)

/**
 * 📍 Emplacement (GET /api/emplacements)
 * Champs backend : id, code, zone (objet imbriqué)
 */
data class Emplacement(
    val id: Long,
    val code: String = "",
    val zone: Zone? = null
)