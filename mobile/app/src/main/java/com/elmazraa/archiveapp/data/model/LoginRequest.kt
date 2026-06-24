package com.elmazraa.archiveapp.data.model

/**
 * Données envoyées au backend pour se connecter.
 * Correspond au LoginRequest côté Spring Boot.
 */
data class LoginRequest(
    val email: String,
    val motDePasse: String
)