package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.Archive
import com.elmazraa.archiveapp.data.model.DemandeArchiveDto
import com.elmazraa.archiveapp.data.model.DemandeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 🧠 ViewModel pour la page "Mes Demandes" / "Demandes à traiter"
 */
class MesDemandesViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

    private val _demandes = MutableStateFlow<List<DemandeArchiveDto>>(emptyList())
    val demandes: StateFlow<List<DemandeArchiveDto>> = _demandes.asStateFlow()

    private val _archives = MutableStateFlow<List<Archive>>(emptyList())
    val archives: StateFlow<List<Archive>> = _archives.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isCreating = MutableStateFlow(false)
    val isCreating: StateFlow<Boolean> = _isCreating.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /**
     * 📋 Charger les demandes (filtrées côté backend selon le rôle)
     */
    fun chargerDemandes() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = prefsManager.getToken()
                if (token == null) {
                    _errorMessage.value = "Session expirée"
                    return@launch
                }
                val response = RetrofitClient.demandeApi.getMesDemandes(
                    token = "Bearer $token",
                    page = 0,
                    size = 50
                )
                _demandes.value = response.content
            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Impossible de charger les demandes"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun chargerArchives() {
        viewModelScope.launch {
            try {
                val token = prefsManager.getToken() ?: return@launch
                val response = RetrofitClient.archiveApi.getAllArchives(
                    token = "Bearer $token",
                    page = 0,
                    size = 100
                )
                _archives.value = response.content
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * 📨 Créer une demande (EMPLOYE)
     */
    fun creerDemande(
        archiveId: Long,
        description: String,
        dateRetourPrevue: String? = null
    ) {
        viewModelScope.launch {
            _isCreating.value = true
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
                    dateRetourPrevue = dateRetourPrevue
                )
                RetrofitClient.demandeApi.creerDemande(
                    token = "Bearer $token",
                    request = request
                )
                _successMessage.value = "Demande envoyée !"
                chargerDemandes()
            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Erreur : ${e.message ?: "envoi impossible"}"
            } finally {
                _isCreating.value = false
            }
        }
    }

    /**
     * ✅ Valider une demande (ADMIN/AGENT)
     */
    fun validerDemande(id: Long) {
        viewModelScope.launch {
            try {
                val token = prefsManager.getToken() ?: return@launch
                RetrofitClient.demandeApi.validerDemande(
                    token = "Bearer $token",
                    id = id
                )
                _successMessage.value = "Demande validée ✅"
                chargerDemandes()
            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Erreur validation : ${e.message}"
            }
        }
    }

    /**
     * ❌ Refuser une demande (ADMIN/AGENT)
     */
    fun refuserDemande(id: Long) {
        viewModelScope.launch {
            try {
                val token = prefsManager.getToken() ?: return@launch
                RetrofitClient.demandeApi.refuserDemande(
                    token = "Bearer $token",
                    id = id
                )
                _successMessage.value = "Demande refusée ❌"
                chargerDemandes()
            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Erreur refus : ${e.message}"
            }
        }
    }

    fun clearMessages() {
        _successMessage.value = null
        _errorMessage.value = null
    }
}