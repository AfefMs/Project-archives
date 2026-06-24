package com.elmazraa.archiveapp.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.Document
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

/**
 * 🧠 ViewModel pour les documents d'une archive
 */
class DocumentsViewModel(private val context: Context) : ViewModel() {

    private val prefsManager = PreferencesManager(context)

    private val _documents = MutableStateFlow<List<Document>>(emptyList())
    val documents: StateFlow<List<Document>> = _documents.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun chargerDocuments(archiveId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val token = prefsManager.getToken() ?: ""
                _documents.value = RetrofitClient.documentApi.getDocuments(
                    token = "Bearer $token",
                    archiveId = archiveId
                )
            } catch (e: Exception) {
                _errorMessage.value = "Erreur de chargement : ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun uploadDocument(archiveId: Long, uri: Uri, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val token = prefsManager.getToken() ?: ""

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
                    token = "Bearer $token",
                    archiveId = archiveId,
                    file = part
                )

                _successMessage.value = "✅ Document uploadé avec succès !"
                chargerDocuments(archiveId)
                onResult(true)
            } catch (e: Exception) {
                _errorMessage.value = "Erreur upload : ${e.message}"
                onResult(false)
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * ⬇️ Télécharger un document et l'ouvrir
     */
    fun telechargerEtOuvrir(doc: Document) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val token = prefsManager.getToken() ?: ""

                val (file, mimeType) = withContext(Dispatchers.IO) {
                    val responseBody = RetrofitClient.documentApi.downloadDocument(
                        token = "Bearer $token",
                        id = doc.id
                    )

                    // Sauvegarder dans le cache
                    val cacheDir = File(context.cacheDir, "documents")
                    if (!cacheDir.exists()) cacheDir.mkdirs()

                    val safeFileName = doc.nomFichier.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                    val outputFile = File(cacheDir, safeFileName)

                    responseBody.byteStream().use { input ->
                        outputFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }

                    val mime = doc.typeFichier ?: "application/octet-stream"
                    Pair(outputFile, mime)
                }

                // Ouvrir le fichier avec FileProvider
                val uri: Uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    file
                )

                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, mimeType)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }

                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    _errorMessage.value = "Aucune app pour ouvrir ce fichier"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erreur téléchargement : ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun supprimerDocument(documentId: Long, archiveId: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val token = prefsManager.getToken() ?: ""
                RetrofitClient.documentApi.supprimerDocument(
                    token = "Bearer $token",
                    id = documentId
                )
                _successMessage.value = "🗑️ Document supprimé !"
                chargerDocuments(archiveId)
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