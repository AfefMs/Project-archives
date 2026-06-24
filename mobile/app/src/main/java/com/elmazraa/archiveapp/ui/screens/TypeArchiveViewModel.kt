package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.TypeArchive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 🧠 ViewModel pour la gestion des Types d'archive
 */
class TypeArchiveViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

    private val _types = MutableStateFlow<List<TypeArchive>>(emptyList())
    val types: StateFlow<List<TypeArchive>> = _types.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        chargerTypes()
    }

    fun chargerTypes() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val token = prefsManager.getToken() ?: ""
                _types.value = RetrofitClient.typeArchiveApi.getAllTypes("Bearer $token")
            } catch (e: Exception) {
                _errorMessage.value = "Erreur de chargement : ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    /**
     * ➕ Créer un nouveau type
     */
    fun creerType(libelle: String, description: String?, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = prefsManager.getToken() ?: ""
                val nouveauType = TypeArchive(
                    id = 0,
                    libelle = libelle,
                    description = description
                )
                RetrofitClient.typeArchiveApi.creerType(
                    token = "Bearer $token",
                    type = nouveauType
                )
                _successMessage.value = "✅ Type créé avec succès !"
                chargerTypes()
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
     * ✏️ Modifier un type
     */
    fun modifierType(id: Long, libelle: String, description: String?, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = prefsManager.getToken() ?: ""
                val typeModifie = TypeArchive(
                    id = id,
                    libelle = libelle,
                    description = description
                )
                RetrofitClient.typeArchiveApi.modifierType(
                    token = "Bearer $token",
                    id = id,
                    type = typeModifie
                )
                _successMessage.value = "✏️ Type modifié avec succès !"
                chargerTypes()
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
     * 🗑️ Supprimer un type
     */
    fun supprimerType(id: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val token = prefsManager.getToken() ?: ""
                RetrofitClient.typeArchiveApi.supprimerType(
                    token = "Bearer $token",
                    id = id
                )
                _successMessage.value = "🗑️ Type supprimé avec succès !"
                chargerTypes()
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