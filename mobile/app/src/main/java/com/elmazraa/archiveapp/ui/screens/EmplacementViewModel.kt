package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.Emplacement
import com.elmazraa.archiveapp.data.model.Zone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 🧠 ViewModel pour la gestion des Emplacements
 */
class EmplacementViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

    private val _emplacements = MutableStateFlow<List<Emplacement>>(emptyList())
    val emplacements: StateFlow<List<Emplacement>> = _emplacements.asStateFlow()

    private val _zones = MutableStateFlow<List<Zone>>(emptyList())
    val zones: StateFlow<List<Zone>> = _zones.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        chargerEmplacements()
        chargerZones()
    }

    fun chargerEmplacements() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val token = prefsManager.getToken() ?: ""
                _emplacements.value = RetrofitClient.emplacementApi.getAllEmplacements("Bearer $token")
            } catch (e: Exception) {
                _errorMessage.value = "Erreur de chargement : ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun chargerZones() {
        viewModelScope.launch {
            try {
                val token = prefsManager.getToken() ?: ""
                _zones.value = RetrofitClient.zoneApi.getAllZones("Bearer $token")
            } catch (e: Exception) {
                println("⚠️ Erreur chargement zones : ${e.message}")
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    /**
     * ➕ Créer un nouvel emplacement
     */
    fun creerEmplacement(code: String, zone: Zone, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = prefsManager.getToken() ?: ""
                val nouvelEmplacement = Emplacement(
                    id = 0,
                    code = code,
                    zone = zone
                )
                RetrofitClient.emplacementApi.creerEmplacement(
                    token = "Bearer $token",
                    emplacement = nouvelEmplacement
                )
                _successMessage.value = "✅ Emplacement créé avec succès !"
                chargerEmplacements()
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
     * ✏️ Modifier un emplacement existant
     */
    fun modifierEmplacement(id: Long, code: String, zone: Zone, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = prefsManager.getToken() ?: ""
                val emplacementModifie = Emplacement(
                    id = id,
                    code = code,
                    zone = zone
                )
                RetrofitClient.emplacementApi.updateEmplacement(
                    token = "Bearer $token",
                    id = id,
                    emplacement = emplacementModifie
                )
                _successMessage.value = "✅ Emplacement modifié avec succès !"
                chargerEmplacements()
                onResult(true)
            } catch (e: Exception) {
                _errorMessage.value = "Erreur : ${e.message}"
                onResult(false)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessages() {
        _successMessage.value = null
        _errorMessage.value = null
    }
}