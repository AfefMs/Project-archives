package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.Notification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 🧠 ViewModel pour la page Notifications
 */
class NotificationsViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

    // 🔔 Liste des notifications
    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /**
     * 🔔 Charger les notifications
     */
    fun chargerNotifications() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = prefsManager.getToken()
                if (token == null) {
                    _errorMessage.value = "Session expirée"
                    return@launch
                }

                val response = RetrofitClient.notificationApi.getMesNotifications(
                    token = "Bearer $token",
                    page = 0,
                    size = 50
                )

                _notifications.value = response.content
                println("✅ ${response.content.size} notifications chargées")

            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Impossible de charger les notifications"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * ✅ Marquer une notification comme lue
     */
    fun marquerCommeLue(notificationId: Long) {
        viewModelScope.launch {
            try {
                val token = prefsManager.getToken() ?: return@launch

                RetrofitClient.notificationApi.markAsRead(
                    token = "Bearer $token",
                    id = notificationId
                )

                // Mettre à jour localement
                _notifications.value = _notifications.value.map { notif ->
                    if (notif.id == notificationId) notif.copy(lu = true)
                    else notif
                }

                println("✅ Notification $notificationId marquée comme lue")

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
    }
}