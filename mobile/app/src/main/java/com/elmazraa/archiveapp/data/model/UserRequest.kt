package com.elmazraa.archiveapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Modèle pour CRÉER ou MODIFIER un utilisateur via POST/PUT
 * Correspond à UtilisateurDto côté backend
 */
data class UserRequest(
    val id: Long? = null,
    val nom: String = "",
    val email: String = "",
    val actif: Boolean = true,
    @SerializedName("roleId")
    val roleId: Long = 3L,  // 3 = EMPLOYE par défaut
    @SerializedName("motDePasse")
    val motDePasse: String? = null  // null si modif sans changement
)