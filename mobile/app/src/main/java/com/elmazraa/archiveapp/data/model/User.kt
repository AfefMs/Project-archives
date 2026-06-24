package com.elmazraa.archiveapp.data.model

/**
 * Représente un utilisateur connecté.
 * Correspond à la réponse de GET /api/auth/me
 */
data class User(
    val id: Long = 0L,
    val nom: String = "",
    val email: String = "",
    val role: String = "",  // "ADMIN", "AGENT_ARCHIVE" ou "EMPLOYE"
    val actif: Boolean = true
)

/**
 * Réponse paginée du backend pour la liste des utilisateurs.
 * Correspond à GET /api/utilisateurs?page=0&size=100
 */
data class PagedUsersResponse(
    val content: List<User> = emptyList(),
    val totalElements: Long = 0,
    val totalPages: Int = 0,
    val number: Int = 0,
    val size: Int = 0
)