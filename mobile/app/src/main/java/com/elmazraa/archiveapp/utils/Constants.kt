package com.elmazraa.archiveapp.utils

object Constants {
    const val BASE_URL = "http://192.168.1.14:8081/api/"

    // 🔐 Clés pour DataStore (sauvegarde locale)
    const val PREFS_NAME = "elmazraa_prefs"
    const val KEY_TOKEN = "jwt_token"
    const val KEY_USER_ID = "user_id"
    const val KEY_USER_NAME = "user_name"
    const val KEY_USER_EMAIL = "user_email"
    const val KEY_USER_ROLE = "user_role"

    // 🎨 Couleurs EL MAZRAA (en hexadécimal)
    const val COLOR_PRIMARY = 0xFF2E7D32   // Vert foncé
    const val COLOR_ACCENT = 0xFF8CCB00    // Vert clair
    const val COLOR_SUCCESS = 0xFF3B6D11
    const val COLOR_WARNING = 0xFFBA7517
    const val COLOR_DANGER = 0xFFA32D2D
    const val COLOR_INFO = 0xFF378ADD
}