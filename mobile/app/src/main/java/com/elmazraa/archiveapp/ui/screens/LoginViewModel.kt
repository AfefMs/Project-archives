package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.LoginRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess.asStateFlow()

    // 🔐 État biométrie
    private val _biometricEnabled = MutableStateFlow(false)
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    init {
        viewModelScope.launch {
            _biometricEnabled.value = prefsManager.getBiometricEnabled()
        }
    }

    fun onEmailChange(newEmail: String) {
        _email.value = newEmail
        _errorMessage.value = null
    }

    fun onPasswordChange(newPassword: String) {
        _password.value = newPassword
        _errorMessage.value = null
    }

    fun login() {
        if (_email.value.isBlank() || _password.value.isBlank()) {
            _errorMessage.value = "Email et mot de passe obligatoires"
            return
        }
        effectuerLogin(_email.value.trim().lowercase(), _password.value)
    }

    /**
     * 👆 Login avec biométrie : récupère email/password sauvegardés
     */
    fun loginAvecBiometrie() {
        viewModelScope.launch {
            val savedEmail = prefsManager.getSavedEmail()
            val savedPassword = prefsManager.getSavedPassword()

            if (savedEmail.isNullOrBlank() || savedPassword.isNullOrBlank()) {
                _errorMessage.value = "Identifiants biométriques introuvables"
                return@launch
            }

            effectuerLogin(savedEmail, savedPassword)
        }
    }

    private fun effectuerLogin(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                Log.d("LOGIN", "🔐 Tentative connexion email=$email")

                val token = RetrofitClient.authApi.login(
                    LoginRequest(
                        email = email,
                        motDePasse = password
                    )
                )
                Log.d("LOGIN", "✅ Token reçu (longueur=${token.length})")
                Log.d("LOGIN", "🔑 Token = ${token.take(50)}...")

                prefsManager.saveToken(token)
                Log.d("LOGIN", "💾 saveToken() appelé")

                // ✅ VÉRIFICATION immédiate que le token est bien dans DataStore
                val verifToken = prefsManager.getToken()
                if (verifToken.isNullOrBlank()) {
                    Log.e("LOGIN", "❌❌❌ TOKEN NULL APRÈS SAVE !!!")
                } else {
                    Log.d("LOGIN", "✅ Token bien sauvegardé: ${verifToken.take(50)}...")
                }

                val user = RetrofitClient.authApi.getCurrentUser("Bearer $token")
                Log.d("LOGIN", "👤 User: ${user.email} role=${user.role}")

                prefsManager.saveUserInfo(
                    id = user.id,
                    nom = user.nom,
                    email = user.email,
                    role = user.role
                )
                Log.d("LOGIN", "💾 saveUserInfo() appelé")

                // ✅ Vérification role
                val verifRole = prefsManager.getUserRole()
                Log.d("LOGIN", "🔍 Role en DataStore: $verifRole")

                // 🔐 Si biométrie activée, sauvegarder credentials pour usage futur
                if (prefsManager.getBiometricEnabled()) {
                    prefsManager.saveCredentials(email, password)
                    Log.d("LOGIN", "🔐 Credentials biométriques sauvegardés")
                }

                _loginSuccess.value = true
                Log.d("LOGIN", "🎉 _loginSuccess = true")

            } catch (e: Exception) {
                Log.e("LOGIN", "❌ ERREUR: ${e.message}", e)
                _errorMessage.value = "Email ou mot de passe incorrect"
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
}