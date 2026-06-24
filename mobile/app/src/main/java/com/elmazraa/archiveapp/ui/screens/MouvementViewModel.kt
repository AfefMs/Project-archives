package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.MouvementArchiveDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 🧠 ViewModel pour l'historique des Mouvements
 */
class MouvementViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

    private val _mouvements = MutableStateFlow<List<MouvementArchiveDto>>(emptyList())
    val mouvements: StateFlow<List<MouvementArchiveDto>> = _mouvements.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filtreType = MutableStateFlow("TOUS")
    val filtreType: StateFlow<String> = _filtreType.asStateFlow()

    init {
        chargerMouvements()
    }

    fun chargerMouvements() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val token = prefsManager.getToken() ?: ""
                val response = RetrofitClient.mouvementApi.getAllMouvements(
                    token = "Bearer $token",
                    page = 0,
                    size = 200
                )
                _mouvements.value = response.content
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

    fun onFiltreTypeChange(filtre: String) {
        _filtreType.value = filtre
    }

    fun clearMessages() {
        _errorMessage.value = null
    }
}