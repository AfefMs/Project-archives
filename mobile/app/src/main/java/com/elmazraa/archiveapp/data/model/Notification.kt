package com.elmazraa.archiveapp.data.model

/**
 * 🔔 Modèle Notification
 */
data class Notification(
    val id: Long? = null,
    val message: String,
    val dateNotification: String? = null,
    val lu: Boolean = false,
    val utilisateurId: Long? = null
)