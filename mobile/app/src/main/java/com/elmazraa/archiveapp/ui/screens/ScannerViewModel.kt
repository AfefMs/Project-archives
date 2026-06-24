package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.CodeBarre
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 🧠 ViewModel pour le Scanner
 */
class ScannerViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

    private val _isScanning = MutableStateFlow(true)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scannedValue = MutableStateFlow<String?>(null)
    val scannedValue: StateFlow<String?> = _scannedValue.asStateFlow()

    private val _foundCodeBarre = MutableStateFlow<CodeBarre?>(null)
    val foundCodeBarre: StateFlow<CodeBarre?> = _foundCodeBarre.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    /**
     * 🎯 Appelé quand ML Kit détecte un code-barres
     */
    fun onCodeBarreDetected(value: String) {
        if (_isLoading.value || _foundCodeBarre.value != null) return

        _scannedValue.value = value
        _isScanning.value = false

        searchCodeBarre(value)
    }

    /**
     * 🌐 Rechercher le code-barres sur le backend
     */
    private fun searchCodeBarre(value: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val token = prefsManager.getToken()
                if (token == null) {
                    _errorMessage.value = "Session expirée"
                    return@launch
                }

                val codeBarre = RetrofitClient.codeBarreApi.getByValeur(
                    token = "Bearer $token",
                    valeur = value
                )

                _foundCodeBarre.value = codeBarre

            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "Code-barres introuvable : $value"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 🔄 Relancer le scan après avoir vu un résultat
     */
    fun resumeScanning() {
        _scannedValue.value = null
        _foundCodeBarre.value = null
        _errorMessage.value = null
        _isScanning.value = true
    }
}