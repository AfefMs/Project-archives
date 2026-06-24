package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.User
import com.elmazraa.archiveapp.data.model.UserRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UtilisateursViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

    // Liste complète
    private val _utilisateurs = MutableStateFlow<List<User>>(emptyList())

    // Liste filtrée
    private val _utilisateursFiltres = MutableStateFlow<List<User>>(emptyList())
    val utilisateursFiltres: StateFlow<List<User>> = _utilisateursFiltres.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        chargerUtilisateurs()
    }

    fun chargerUtilisateurs() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val token = prefsManager.getToken()
                if (token.isNullOrBlank()) {
                    _errorMessage.value = "Token manquant. Veuillez vous reconnecter."
                    _isLoading.value = false
                    return@launch
                }
                val response = RetrofitClient.utilisateurApi.getAllUtilisateurs(
                    token = "Bearer $token"
                )
                _utilisateurs.value = response.content
                filtrer(_searchQuery.value)
            } catch (e: Exception) {
                _errorMessage.value = "Erreur de chargement : ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        filtrer(query)
    }

    private fun filtrer(query: String) {
        if (query.isBlank()) {
            _utilisateursFiltres.value = _utilisateurs.value
        } else {
            val q = query.trim().lowercase()
            _utilisateursFiltres.value = _utilisateurs.value.filter { user ->
                user.nom.lowercase().contains(q) || user.email.lowercase().contains(q)
            }
        }
    }

    /**
     * ➕ Créer un nouvel utilisateur
     */
    fun creerUtilisateur(
        nom: String,
        email: String,
        motDePasse: String,
        roleId: Long,
        actif: Boolean,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val token = prefsManager.getToken() ?: ""
                val request = UserRequest(
                    nom = nom,
                    email = email,
                    motDePasse = motDePasse,
                    roleId = roleId,
                    actif = actif
                )
                RetrofitClient.utilisateurApi.creerUtilisateur(
                    token = "Bearer $token",
                    request = request
                )
                _successMessage.value = "✅ Utilisateur créé avec succès !"
                chargerUtilisateurs()
                onResult(true)
            } catch (e: Exception) {
                _errorMessage.value = "Erreur : ${e.message}"
                onResult(false)
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * ✏️ Modifier un utilisateur existant
     */
    fun modifierUtilisateur(
        id: Long,
        nom: String,
        email: String,
        motDePasse: String?,  // null si pas de changement
        roleId: Long,
        actif: Boolean,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val token = prefsManager.getToken() ?: ""
                val request = UserRequest(
                    id = id,
                    nom = nom,
                    email = email,
                    motDePasse = if (motDePasse.isNullOrBlank()) null else motDePasse,
                    roleId = roleId,
                    actif = actif
                )
                RetrofitClient.utilisateurApi.modifierUtilisateur(
                    token = "Bearer $token",
                    id = id,
                    request = request
                )
                _successMessage.value = "✅ Utilisateur modifié avec succès !"
                chargerUtilisateurs()
                onResult(true)
            } catch (e: Exception) {
                _errorMessage.value = "Erreur : ${e.message}"
                onResult(false)
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 🔄 Toggle actif/inactif (utilise PUT avec actif inversé)
     */
    fun toggleActif(user: User, onResult: (Boolean) -> Unit) {
        val nouveauStatut = !user.actif
        viewModelScope.launch {
            try {
                val token = prefsManager.getToken() ?: ""
                val roleId = when (user.role.uppercase()) {
                    "ADMIN" -> 1L
                    "AGENT_ARCHIVE" -> 2L
                    "EMPLOYE" -> 3L
                    else -> 3L
                }
                val request = UserRequest(
                    id = user.id,
                    nom = user.nom,
                    email = user.email,
                    motDePasse = null,
                    roleId = roleId,
                    actif = nouveauStatut
                )
                RetrofitClient.utilisateurApi.modifierUtilisateur(
                    token = "Bearer $token",
                    id = user.id,
                    request = request
                )
                _successMessage.value = if (nouveauStatut) "🟢 Utilisateur activé"
                else "🔴 Utilisateur désactivé"
                chargerUtilisateurs()
                onResult(true)
            } catch (e: Exception) {
                _errorMessage.value = "Erreur : ${e.message}"
                onResult(false)
            }
        }
    }

    fun clearMessages() {
        _successMessage.value = null
        _errorMessage.value = null
    }
}