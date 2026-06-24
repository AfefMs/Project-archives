package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.Zone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 🧠 ViewModel pour la gestion des Zones
 */
class ZoneViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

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
        chargerZones()
    }

    fun chargerZones() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val token = prefsManager.getToken() ?: ""
                _zones.value = RetrofitClient.zoneApi.getAllZones("Bearer $token")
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
     * ➕ Créer une nouvelle zone
     */
    fun creerZone(nom: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = prefsManager.getToken() ?: ""
                val nouvelleZone = Zone(
                    id = 0,
                    nom = nom
                )
                RetrofitClient.zoneApi.creerZone(
                    token = "Bearer $token",
                    zone = nouvelleZone
                )
                _successMessage.value = "✅ Zone créée avec succès !"
                chargerZones()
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
     * ✏️ Modifier une zone existante
     */
    fun modifierZone(id: Long, nouveauNom: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val token = prefsManager.getToken() ?: ""
                val zoneModifiee = Zone(
                    id = id,
                    nom = nouveauNom
                )
                RetrofitClient.zoneApi.updateZone(
                    token = "Bearer $token",
                    id = id,
                    zone = zoneModifiee
                )
                _successMessage.value = "✅ Zone modifiée avec succès !"
                chargerZones()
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