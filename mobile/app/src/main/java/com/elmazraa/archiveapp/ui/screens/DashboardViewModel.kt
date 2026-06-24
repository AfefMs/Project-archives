package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.DemandeArchiveDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class DashboardViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userRole = MutableStateFlow("")
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _logoutSuccess = MutableStateFlow(false)
    val logoutSuccess: StateFlow<Boolean> = _logoutSuccess.asStateFlow()

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    private val _demandes = MutableStateFlow<List<DemandeArchiveDto>>(emptyList())
    val demandes: StateFlow<List<DemandeArchiveDto>> = _demandes.asStateFlow()

    private val _isLoadingStats = MutableStateFlow(false)
    val isLoadingStats: StateFlow<Boolean> = _isLoadingStats.asStateFlow()

    private val _notificationsNonLues = MutableStateFlow(0)
    val notificationsNonLues: StateFlow<Int> = _notificationsNonLues.asStateFlow()

    // ✅ NOUVEAU : message d'erreur réseau sans déconnexion
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadUserInfo()
    }

    private fun loadUserInfo() {
        viewModelScope.launch {
            _userName.value = prefsManager.getUserName() ?: ""
            _userRole.value = prefsManager.getUserRole() ?: ""
        }
    }

    fun chargerStats() {
        viewModelScope.launch {
            _isLoadingStats.value = true
            _errorMessage.value = null
            try {
                val token = prefsManager.getToken()

                // ✅ Token absent = vraie session expirée
                if (token.isNullOrBlank()) {
                    println("⚠️ Pas de token trouvé")
                    _sessionExpired.value = true
                    return@launch
                }

                val response = RetrofitClient.demandeApi.getMesDemandes(
                    token = "Bearer $token",
                    page = 0,
                    size = 100
                )
                _demandes.value = response.content
                println("✅ Dashboard : ${response.content.size} demandes chargées")

            } catch (e: HttpException) {
                when (e.code()) {
                    401, 403 -> {
                        // ✅ Vrai token invalide/expiré côté serveur
                        println("⚠️ Session expirée (HTTP ${e.code()})")
                        forceLogout()
                    }
                    else -> {
                        // ✅ Autre erreur HTTP (500, 404...) → ne pas déconnecter
                        println("❌ Erreur HTTP ${e.code()} — on reste connecté")
                        _errorMessage.value = "Erreur serveur (${e.code()})"
                    }
                }
            } catch (e: SocketTimeoutException) {
                // ✅ Timeout réseau → ne pas déconnecter
                println("⏱️ Timeout réseau — on reste connecté")
                _errorMessage.value = "Délai de connexion dépassé"
            } catch (e: UnknownHostException) {
                // ✅ Pas de réseau → ne pas déconnecter
                println("📡 Pas de réseau — on reste connecté")
                _errorMessage.value = "Pas de connexion réseau"
            } catch (e: Exception) {
                println("❌ Erreur générique: ${e.message}")
                _errorMessage.value = "Erreur inattendue"
            } finally {
                _isLoadingStats.value = false
            }
        }
    }

    fun chargerNotifications() {
        viewModelScope.launch {
            try {
                val token = prefsManager.getToken()

                if (token.isNullOrBlank()) {
                    _sessionExpired.value = true
                    return@launch
                }

                val response = RetrofitClient.notificationApi.getMesNotifications(
                    token = "Bearer $token",
                    page = 0,
                    size = 100
                )
                val nbNonLues = response.content.count { !it.lu }
                _notificationsNonLues.value = nbNonLues
                println("✅ $nbNonLues notification(s) non lue(s)")

            } catch (e: HttpException) {
                when (e.code()) {
                    401, 403 -> {
                        println("⚠️ Session expirée notifications (HTTP ${e.code()})")
                        forceLogout()
                    }
                    else -> println("❌ Erreur HTTP notifications ${e.code()}")
                }
            } catch (e: SocketTimeoutException) {
                println("⏱️ Timeout notifications")
            } catch (e: UnknownHostException) {
                println("📡 Pas de réseau — notifications")
            } catch (e: Exception) {
                println("❌ Erreur notifications: ${e.message}")
            }
        }
    }

    // ✅ Force logout : efface seulement le token (garde credentials bio)
    private fun forceLogout() {
        viewModelScope.launch {
            prefsManager.clearToken()
            _sessionExpired.value = true
            _logoutSuccess.value = true
        }
    }

    // ✅ Logout manuel : efface tout
    fun logout() {
        viewModelScope.launch {
            prefsManager.clearAll()
            _logoutSuccess.value = true
        }
    }
}