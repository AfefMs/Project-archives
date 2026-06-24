package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.DemandeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 🧠 ViewModel pour la page Détails Archive
 */
class ArchiveDetailsViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

    // États UI
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /**
     * 📨 Créer une demande d'archive
     */
    fun creerDemande(archiveId: Long, description: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _successMessage.value = null

            try {
                val token = prefsManager.getToken()
                if (token == null) {
                    _errorMessage.value = "Session expirée"
                    return@launch
                }

                val request = DemandeRequest(
                    archiveId = archiveId,
                    description = description,
                    dateRetourPrevue = null  // Pas de date pour l'instant
                )

                val demandeCreee = RetrofitClient.demandeApi.creerDemande(
                    token = "Bearer $token",
                    request = request
                )

                _successMessage.value = "Demande envoyée avec succès !"
                println("✅ Demande créée : ID=${demandeCreee.id}")

            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Erreur : ${e.message ?: "impossible d'envoyer la demande"}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 🧹 Effacer les messages après affichage
     */
    fun clearMessages() {
        _successMessage.value = null
        _errorMessage.value = null
    }
}