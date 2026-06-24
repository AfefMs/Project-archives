package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.Archive
import com.elmazraa.archiveapp.data.model.ArchiveRequest
import com.elmazraa.archiveapp.data.model.Emplacement
import com.elmazraa.archiveapp.data.model.TypeArchive
import com.elmazraa.archiveapp.data.model.Zone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * 🧠 ViewModel pour la page Liste des Archives
 */
class ArchivesListViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

    private val _archives = MutableStateFlow<List<Archive>>(emptyList())

    private val _archivesFiltrees = MutableStateFlow<List<Archive>>(emptyList())
    val archivesFiltrees: StateFlow<List<Archive>> = _archivesFiltrees.asStateFlow()

    private val _types = MutableStateFlow<List<TypeArchive>>(emptyList())
    val types: StateFlow<List<TypeArchive>> = _types.asStateFlow()

    private val _zones = MutableStateFlow<List<Zone>>(emptyList())
    val zones: StateFlow<List<Zone>> = _zones.asStateFlow()

    private val _emplacements = MutableStateFlow<List<Emplacement>>(emptyList())
    val emplacements: StateFlow<List<Emplacement>> = _emplacements.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filtreDispo = MutableStateFlow("TOUTES")
    val filtreDispo: StateFlow<String> = _filtreDispo.asStateFlow()

    init {
        chargerArchives()
        chargerReferences()
    }

    fun chargerArchives() {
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
                val response = RetrofitClient.archiveApi.getAllArchives(
                    token = "Bearer $token",
                    page = 0,
                    size = 100
                )
                _archives.value = response.content
                appliquerFiltres()
            } catch (e: Exception) {
                _errorMessage.value = "Erreur de chargement : ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun chargerReferences() {
        viewModelScope.launch {
            try {
                val token = prefsManager.getToken() ?: ""
                val bearer = "Bearer $token"
                _types.value = RetrofitClient.typeArchiveApi.getAllTypes(bearer)
                _zones.value = RetrofitClient.zoneApi.getAllZones(bearer)
                _emplacements.value = RetrofitClient.emplacementApi.getAllEmplacements(bearer)
            } catch (e: Exception) {
                println("⚠️ Erreur chargement références : ${e.message}")
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        appliquerFiltres()
    }

    fun onFiltreDispoChange(filtre: String) {
        _filtreDispo.value = filtre
        appliquerFiltres()
    }

    private fun appliquerFiltres() {
        val query = _searchQuery.value.trim().lowercase()
        val filtre = _filtreDispo.value

        var liste = _archives.value

        liste = when (filtre) {
            "DISPONIBLES" -> liste.filter { it.disponible == true }
            "SORTIES" -> liste.filter { it.disponible == false }
            else -> liste
        }

        if (query.isNotBlank()) {
            liste = liste.filter { archive ->
                archive.reference.lowercase().contains(query) ||
                        (archive.titre?.lowercase()?.contains(query) ?: false) ||
                        (archive.codeBarreValeur?.lowercase()?.contains(query) ?: false)
            }
        }

        _archivesFiltrees.value = liste
    }

    /**
     * ➕ Créer une nouvelle archive PUIS uploader les documents
     */
    fun creerArchive(
        titre: String,
        description: String?,
        typeArchiveId: Long?,
        emplacementId: Long?,
        documentUris: List<Uri>,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val token = prefsManager.getToken() ?: ""
                val bearer = "Bearer $token"

                // 1️⃣ Créer l'archive
                val request = ArchiveRequest(
                    reference = "",
                    titre = titre,
                    description = description,
                    disponible = true,
                    typeArchiveId = typeArchiveId,
                    emplacementId = emplacementId
                )
                val archiveCreee = RetrofitClient.archiveApi.creerArchive(
                    token = bearer,
                    request = request
                )

                // 2️⃣ Uploader les documents (si présents)
                val archiveId = archiveCreee.id
                if (documentUris.isNotEmpty()) {
                    for (uri in documentUris) {
                        try {
                            uploadDocumentInterne(archiveId, uri, bearer)
                        } catch (e: Exception) {
                            println("⚠️ Erreur upload doc : ${e.message}")
                        }
                    }
                }

                _successMessage.value = if (documentUris.isEmpty())
                    "✅ Archive créée avec succès !"
                else
                    "✅ Archive créée avec ${documentUris.size} document(s) !"

                chargerArchives()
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
     * 📤 Upload interne d'un document (lors de la création)
     */
    private suspend fun uploadDocumentInterne(
        archiveId: Long,
        uri: Uri,
        bearer: String
    ) {
        val (bytes, fileName, mimeType) = withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val inputStream = resolver.openInputStream(uri)
            val data = inputStream?.readBytes() ?: ByteArray(0)
            inputStream?.close()

            var name = "document"
            val cursor = resolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0) {
                        name = it.getString(nameIndex) ?: "document"
                    }
                }
            }
            val mime = resolver.getType(uri) ?: "application/octet-stream"
            Triple(data, name, mime)
        }

        val requestFile = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("file", fileName, requestFile)

        RetrofitClient.documentApi.uploadDocument(
            token = bearer,
            archiveId = archiveId,
            file = part
        )
    }

    /**
     * 🔄 Retourner une archive
     */
    fun retournerArchive(id: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val token = prefsManager.getToken() ?: ""
                RetrofitClient.archiveApi.retournerArchive(
                    token = "Bearer $token",
                    id = id
                )
                _successMessage.value = "🟢 Archive marquée comme retournée !"
                chargerArchives()
                onResult(true)
            } catch (e: Exception) {
                _errorMessage.value = "Erreur : ${e.message}"
                onResult(false)
            }
        }
    }

    /**
     * 🗑️ Supprimer une archive
     */
    fun supprimerArchive(id: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val token = prefsManager.getToken() ?: ""
                RetrofitClient.archiveApi.supprimerArchive(
                    token = "Bearer $token",
                    id = id
                )
                _successMessage.value = "🗑️ Archive supprimée avec succès !"
                chargerArchives()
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