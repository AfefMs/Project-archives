package com.elmazraa.archiveapp.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.Archive
import com.elmazraa.archiveapp.data.model.Document
import com.elmazraa.archiveapp.data.model.Emplacement
import com.elmazraa.archiveapp.data.model.TypeArchive
import com.elmazraa.archiveapp.data.model.Zone
import com.elmazraa.archiveapp.utils.Constants
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchivesListScreen(
    userRole: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val factory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return ArchivesListViewModel(context) as T
            }
        }
    }
    val viewModel: ArchivesListViewModel = viewModel(factory = factory)

    val archives by viewModel.archivesFiltrees.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filtreDispo by viewModel.filtreDispo.collectAsState()
    val types by viewModel.types.collectAsState()
    val zones by viewModel.zones.collectAsState()
    val emplacements by viewModel.emplacements.collectAsState()

    val isAdmin = userRole == "ADMIN"
    val isAdminOrAgent = userRole == "ADMIN" || userRole == "AGENT_ARCHIVE"

    var showAjouterDialog by remember { mutableStateOf(false) }
    var archiveToDelete by remember { mutableStateOf<Archive?>(null) }
    var archiveEtiquette by remember { mutableStateOf<Archive?>(null) }
    var archiveDocs by remember { mutableStateOf<Archive?>(null) }
    var archiveUpload by remember { mutableStateOf<Archive?>(null) }
    var archiveDetails by remember { mutableStateOf<Archive?>(null) }

    LaunchedEffect(successMessage, errorMessage) {
        if (successMessage != null || errorMessage != null) {
            delay(3000)
            viewModel.clearMessages()
        }
    }

    // 📤 ViewModel + Launcher pour upload direct
    val uploadVMFactory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return DocumentsViewModel(context) as T
            }
        }
    }
    val docsViewModelForUpload: DocumentsViewModel = viewModel(
        key = "uploadDirectVM",
        factory = uploadVMFactory
    )

    val uploadSuccess by docsViewModelForUpload.successMessage.collectAsState()
    val uploadError by docsViewModelForUpload.errorMessage.collectAsState()

    val uploadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        val arch = archiveUpload
        if (uri != null && arch != null) {
            docsViewModelForUpload.uploadDocument(arch.id, uri) { }
        }
        archiveUpload = null
    }

    LaunchedEffect(archiveUpload) {
        if (archiveUpload != null) {
            uploadLauncher.launch("*/*")
        }
    }

    LaunchedEffect(uploadSuccess, uploadError) {
        if (uploadSuccess != null || uploadError != null) {
            delay(2500)
            docsViewModelForUpload.clearMessages()
        }
    }

    Scaffold(
        floatingActionButton = {
            if (isAdminOrAgent) {
                FloatingActionButton(
                    onClick = { showAjouterDialog = true },
                    containerColor = Color(0xFF2E7D32),
                    contentColor = Color.White
                ) {
                    Text("➕", fontSize = 24.sp)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F7FA))
        ) {
            // 🟢 HEADER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF2E7D32), Color(0xFF8CCB00))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onBack) {
                            Text("← Retour", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("📦 Archives", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${archives.size} archive(s) affichée(s)",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
            }

            // Messages (global)
            val successMsg = successMessage
            if (successMsg != null) {
                Box(modifier = Modifier.fillMaxWidth().background(Color(0xFF4CAF50)).padding(12.dp)) {
                    Text(successMsg, color = Color.White, fontWeight = FontWeight.Medium)
                }
            }
            val errorMsg = errorMessage
            if (errorMsg != null) {
                Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFE53935)).padding(12.dp)) {
                    Text(errorMsg, color = Color.White, fontWeight = FontWeight.Medium)
                }
            }

            // Messages (upload direct)
            val upSuccess = uploadSuccess
            if (upSuccess != null) {
                Box(modifier = Modifier.fillMaxWidth().background(Color(0xFF4CAF50)).padding(12.dp)) {
                    Text(upSuccess, color = Color.White, fontWeight = FontWeight.Medium)
                }
            }
            val upError = uploadError
            if (upError != null) {
                Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFE53935)).padding(12.dp)) {
                    Text(upError, color = Color.White, fontWeight = FontWeight.Medium)
                }
            }

            // 🔍 RECHERCHE
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder = { Text("Rechercher référence, titre...") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                leadingIcon = { Text("🔍", fontSize = 18.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF2E7D32),
                    unfocusedBorderColor = Color(0xFFCCCCCC)
                )
            )

            // 🎚️ FILTRES
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipCustom("Toutes", filtreDispo == "TOUTES") { viewModel.onFiltreDispoChange("TOUTES") }
                FilterChipCustom("🟢 Disponibles", filtreDispo == "DISPONIBLES") { viewModel.onFiltreDispoChange("DISPONIBLES") }
                FilterChipCustom("🔴 Sorties", filtreDispo == "SORTIES") { viewModel.onFiltreDispoChange("SORTIES") }
            }

            // 📋 LISTE
            Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                when {
                    isLoading && archives.isEmpty() -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF2E7D32))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Chargement...", color = Color(0xFF666666))
                        }
                    }
                    archives.isEmpty() -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("📦", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Aucune archive trouvée", color = Color(0xFF666666), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(start = 0.dp, top = 8.dp, end = 0.dp, bottom = 80.dp)
                        ) {
                            items(archives) { archive ->
                                ArchiveCard(
                                    archive = archive,
                                    isAdmin = isAdmin,
                                    isAdminOrAgent = isAdminOrAgent,
                                    onRetourner = { viewModel.retournerArchive(archive.id) { } },
                                    onDelete = { archiveToDelete = archive },
                                    onEtiquette = { archiveEtiquette = archive },
                                    onDocuments = { archiveDocs = archive },
                                    onUploadDoc = { archiveUpload = archive },
                                    onDetails = { archiveDetails = archive }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ➕ POPUP AJOUTER
    if (showAjouterDialog) {
        ArchiveDialog(
            types = types,
            zones = zones,
            emplacements = emplacements,
            onDismiss = { showAjouterDialog = false },
            onConfirm = { titre, description, typeId, emplId, docUris ->
                viewModel.creerArchive(
                    titre = titre,
                    description = description,
                    typeArchiveId = typeId,
                    emplacementId = emplId,
                    documentUris = docUris
                ) { success ->
                    if (success) showAjouterDialog = false
                }
            }
        )
    }

    // 🗑️ CONFIRMATION SUPPRESSION
    val archiveDel = archiveToDelete
    if (archiveDel != null) {
        AlertDialog(
            onDismissRequest = { archiveToDelete = null },
            title = { Text("🗑️ Supprimer l'archive", fontWeight = FontWeight.Bold) },
            text = { Text("Êtes-vous sûr de vouloir supprimer ${archiveDel.reference} ?\n\nCette action est irréversible.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.supprimerArchive(archiveDel.id) { }
                        archiveToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Text("Supprimer", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { archiveToDelete = null }) {
                    Text("Annuler", color = Color.Gray)
                }
            }
        )
    }

    // 🏷️ POPUP ÉTIQUETTE CODE-BARRES
    val archiveEtiq = archiveEtiquette
    if (archiveEtiq != null) {
        EtiquetteDialog(
            archive = archiveEtiq,
            onDismiss = { archiveEtiquette = null }
        )
    }

    // 👁️ POPUP VOIR DOCUMENTS
    val archiveDocuments = archiveDocs
    if (archiveDocuments != null) {
        DocumentsDialog(
            archive = archiveDocuments,
            isAdmin = isAdmin,
            onDismiss = { archiveDocs = null }
        )
    }

    // 👁️ POPUP DÉTAILS ARCHIVE
    val archiveDet = archiveDetails
    if (archiveDet != null) {
        DetailsArchiveDialog(
            archive = archiveDet,
            types = types,
            zones = zones,
            emplacements = emplacements,
            onDismiss = { archiveDetails = null },
            onEtiquette = {
                archiveDetails = null
                archiveEtiquette = archiveDet
            },
            onVoirDocs = {
                archiveDetails = null
                archiveDocs = archiveDet
            },
            onUploadDoc = {
                archiveDetails = null
                archiveUpload = archiveDet
            },
            isAdminOrAgent = isAdminOrAgent
        )
    }
}

@Composable
fun ArchiveCard(
    archive: Archive,
    isAdmin: Boolean,
    isAdminOrAgent: Boolean,
    onRetourner: () -> Unit,
    onDelete: () -> Unit,
    onEtiquette: () -> Unit,
    onDocuments: () -> Unit,
    onUploadDoc: () -> Unit,
    onDetails: () -> Unit
) {
    val isDisponible = archive.disponible == true

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onDetails() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            if (isDisponible) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("📦", fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(archive.reference, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    Text(archive.titre ?: "Sans titre", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF333333))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!archive.description.isNullOrBlank()) {
                Text(archive.description, fontSize = 12.sp, color = Color(0xFF666666), maxLines = 2)
                Spacer(modifier = Modifier.height(6.dp))
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(
                            if (isDisponible) Color(0xFF4CAF50) else Color(0xFFE53935),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        if (isDisponible) "🟢 Disponible" else "🔴 Sortie",
                        color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                if (!isDisponible && isAdminOrAgent) {
                    TextButton(onClick = onRetourner) {
                        Text("🔄 Retourner", color = Color(0xFF1976D2), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                // 👁️ Bouton Voir détails
                IconButton(onClick = onDetails, modifier = Modifier.size(36.dp)) {
                    Text("👁️", fontSize = 18.sp)
                }
                // 📤 Bouton Upload doc (ADMIN/AGENT)
                if (isAdminOrAgent) {
                    IconButton(onClick = onUploadDoc, modifier = Modifier.size(36.dp)) {
                        Text("📤", fontSize = 18.sp)
                    }
                }
                // 📄 Bouton Voir docs
                IconButton(onClick = onDocuments, modifier = Modifier.size(36.dp)) {
                    Text("📄", fontSize = 18.sp)
                }
                // 🏷️ Bouton Étiquette
                if (!archive.codeBarreValeur.isNullOrBlank()) {
                    IconButton(onClick = onEtiquette, modifier = Modifier.size(36.dp)) {
                        Text("🏷️", fontSize = 18.sp)
                    }
                }
                if (isAdmin) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Text("🗑️", fontSize = 18.sp)
                    }
                }
            }

            if (!archive.codeBarreValeur.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("🏷️ ${archive.codeBarreValeur}", fontSize = 10.sp, color = Color(0xFF999999))
            }
        }
    }
}

@Composable
fun FilterChipCustom(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(if (selected) Color(0xFF2E7D32) else Color.White, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            color = if (selected) Color.White else Color(0xFF666666),
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

/**
 * 👁️ Popup détails de l'archive
 */
@Composable
fun DetailsArchiveDialog(
    archive: Archive,
    types: List<TypeArchive>,
    zones: List<Zone>,
    emplacements: List<Emplacement>,
    isAdminOrAgent: Boolean,
    onDismiss: () -> Unit,
    onEtiquette: () -> Unit,
    onVoirDocs: () -> Unit,
    onUploadDoc: () -> Unit
) {
    // Récupérer les libellés depuis les listes
    val typeLabel = types.find { it.id == archive.typeArchiveId }?.libelle ?: "—"
    val emplacement = emplacements.find { it.id == archive.emplacementId }
    val emplacementLabel = emplacement?.code ?: "—"
    val zoneLabel = emplacement?.zone?.nom ?: "—"

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Titre
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("👁️", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Détails de l'archive",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Carte d'infos
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F7FA)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        DetailLine("🆔", "ID", archive.id.toString())
                        DetailLine("📦", "Référence", archive.reference)
                        DetailLine("📛", "Titre", archive.titre ?: "—")
                        DetailLine("📂", "Type", typeLabel)
                        DetailLine("🗺️", "Zone", zoneLabel)
                        DetailLine("📍", "Emplacement", emplacementLabel)
                        DetailLine(
                            "📝",
                            "Description",
                            archive.description?.ifBlank { null } ?: "—"
                        )
                        DetailLine(
                            "🏷️",
                            "Code-barres",
                            archive.codeBarreValeur ?: "—"
                        )
                        // Statut disponibilité
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("📊", fontSize = 16.sp, modifier = Modifier.width(32.dp))
                            Text(
                                "Disponible:",
                                fontSize = 12.sp,
                                color = Color(0xFF666666),
                                modifier = Modifier.width(100.dp)
                            )
                            val isDispo = archive.disponible == true
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isDispo) Color(0xFF4CAF50) else Color(0xFFE53935),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    if (isDispo) "🟢 Oui" else "🔴 Non",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 🎯 ACTIONS
                Text(
                    "Actions",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
                Spacer(modifier = Modifier.height(8.dp))

                // 🏷️ Bouton Étiquette
                if (!archive.codeBarreValeur.isNullOrBlank()) {
                    Button(
                        onClick = onEtiquette,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA7517)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("🏷️ Voir l'étiquette code-barres", color = Color.White)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // 📄 Bouton Voir docs
                Button(
                    onClick = onVoirDocs,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF378ADD)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("📄 Voir les documents", color = Color.White)
                }

                // 📤 Bouton Upload doc (ADMIN/AGENT)
                if (isAdminOrAgent) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onUploadDoc,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("📤 Ajouter un document", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bouton Fermer
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Fermer", color = Color.Gray)
                }
            }
        }
    }
}

/**
 * Ligne de détail (icône + label + valeur)
 */
@Composable
fun DetailLine(icon: String, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(icon, fontSize = 16.sp, modifier = Modifier.width(32.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "$label:",
                fontSize = 11.sp,
                color = Color(0xFF666666)
            )
            Text(
                value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF333333)
            )
        }
    }
}

/**
 * 🏷️ Popup étiquette code-barres
 */
@Composable
fun EtiquetteDialog(
    archive: Archive,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val prefsManager = remember { PreferencesManager(context) }
    var token by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        token = prefsManager.getToken()
    }

    val valeur = archive.codeBarreValeur ?: ""
    val imageUrl = "${Constants.BASE_URL}codebarres/$valeur/image"

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "🏷️ Étiquette code-barres",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text(archive.reference, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
                Text(archive.titre ?: "", fontSize = 12.sp, color = Color(0xFF666666))

                Spacer(modifier = Modifier.height(20.dp))

                val currentToken = token
                if (currentToken != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imageUrl)
                            .addHeader("Authorization", "Bearer $currentToken")
                            .crossfade(true)
                            .build(),
                        contentDescription = "Code-barres",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .background(Color.White)
                    )
                } else {
                    CircularProgressIndicator(color = Color(0xFF2E7D32))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(valeur, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF333333))
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Fermer", color = Color.White)
                }
            }
        }
    }
}

/**
 * 📄 Popup voir les documents
 */
@Composable
fun DocumentsDialog(
    archive: Archive,
    isAdmin: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    val factory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return DocumentsViewModel(context) as T
            }
        }
    }
    val viewModel: DocumentsViewModel = viewModel(factory = factory)

    val documents by viewModel.documents.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.chargerDocuments(archive.id)
    }

    LaunchedEffect(successMessage, errorMessage) {
        if (successMessage != null || errorMessage != null) {
            delay(2500)
            viewModel.clearMessages()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    "👁️ Documents",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Text(archive.reference, fontSize = 12.sp, color = Color(0xFF666666))

                Spacer(modifier = Modifier.height(12.dp))

                val successMsg = successMessage
                if (successMsg != null) {
                    Text(successMsg, color = Color(0xFF4CAF50), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                val errMsg = errorMessage
                if (errMsg != null) {
                    Text(errMsg, color = Color(0xFFE53935), fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp, max = 350.dp)
                ) {
                    when {
                        isLoading && documents.isEmpty() -> {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color(0xFF2E7D32))
                            }
                        }
                        documents.isEmpty() -> {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Aucun document", color = Color(0xFF999999), fontSize = 13.sp)
                            }
                        }
                        else -> {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(documents) { doc ->
                                    DocumentItem(
                                        doc = doc,
                                        isAdmin = isAdmin,
                                        onDownload = { viewModel.telechargerEtOuvrir(doc) },
                                        onDelete = {
                                            viewModel.supprimerDocument(doc.id, archive.id) { }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Fermer", color = Color.Gray)
                }
            }
        }
    }
}

/**
 * 📄 Item document
 */
@Composable
fun DocumentItem(
    doc: Document,
    isAdmin: Boolean,
    onDownload: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F7FA)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icon = when {
                doc.typeFichier?.contains("pdf") == true -> "📕"
                doc.typeFichier?.contains("image") == true -> "🖼️"
                doc.typeFichier?.contains("word") == true -> "📘"
                else -> "📄"
            }
            Text(icon, fontSize = 24.sp)

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    doc.nomFichier,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF333333),
                    maxLines = 1
                )
                if (doc.taille != null) {
                    val sizeKb = doc.taille / 1024
                    Text("$sizeKb Ko", fontSize = 10.sp, color = Color(0xFF999999))
                }
            }

            IconButton(onClick = onDownload, modifier = Modifier.size(32.dp)) {
                Text("⬇️", fontSize = 16.sp)
            }

            if (isAdmin) {
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Text("🗑️", fontSize = 16.sp)
                }
            }
        }
    }
}

/**
 * 💬 Popup d'ajout d'archive avec CASCADE Zone → Emplacement + DOCUMENTS
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveDialog(
    types: List<TypeArchive>,
    zones: List<Zone>,
    emplacements: List<Emplacement>,
    onDismiss: () -> Unit,
    onConfirm: (titre: String, description: String?, typeId: Long?, emplId: Long?, docUris: List<android.net.Uri>) -> Unit
) {
    val context = LocalContext.current

    var titre by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedTypeId by remember { mutableStateOf<Long?>(null) }
    var selectedZoneId by remember { mutableStateOf<Long?>(null) }
    var selectedEmplId by remember { mutableStateOf<Long?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var typeExpanded by remember { mutableStateOf(false) }
    var zoneExpanded by remember { mutableStateOf(false) }
    var emplExpanded by remember { mutableStateOf(false) }

    val documentUris = remember { mutableStateListOf<android.net.Uri>() }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            documentUris.add(uri)
        }
    }

    val emplacementsFiltres = remember(selectedZoneId, emplacements) {
        if (selectedZoneId == null) emptyList()
        else emplacements.filter { it.zone?.id == selectedZoneId }
    }

    val selectedTypeLabel = types.find { it.id == selectedTypeId }?.libelle ?: "-- Sélectionner un type --"
    val selectedZoneLabel = zones.find { it.id == selectedZoneId }?.nom ?: "-- Sélectionner une zone --"
    val selectedEmplLabel = emplacements.find { it.id == selectedEmplId }?.code ?: "-- Sélectionner un emplacement --"

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    "➕ Nouvelle Archive",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = titre,
                    onValueChange = { titre = it },
                    label = { Text("Titre ") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = !typeExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedTypeLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Type d'archive") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false }
                    ) {
                        types.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.libelle) },
                                onClick = {
                                    selectedTypeId = type.id
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ExposedDropdownMenuBox(
                    expanded = zoneExpanded,
                    onExpandedChange = { zoneExpanded = !zoneExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedZoneLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Zone") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = zoneExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = zoneExpanded,
                        onDismissRequest = { zoneExpanded = false }
                    ) {
                        zones.forEach { zone ->
                            DropdownMenuItem(
                                text = { Text(zone.nom) },
                                onClick = {
                                    selectedZoneId = zone.id
                                    selectedEmplId = null
                                    zoneExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                ExposedDropdownMenuBox(
                    expanded = emplExpanded,
                    onExpandedChange = {
                        if (selectedZoneId != null) emplExpanded = !emplExpanded
                    }
                ) {
                    OutlinedTextField(
                        value = if (selectedZoneId == null) "Choisir une zone d'abord" else selectedEmplLabel,
                        onValueChange = {},
                        readOnly = true,
                        enabled = selectedZoneId != null,
                        label = { Text("Emplacement") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = emplExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = emplExpanded,
                        onDismissRequest = { emplExpanded = false }
                    ) {
                        emplacementsFiltres.forEach { empl ->
                            DropdownMenuItem(
                                text = { Text(empl.code) },
                                onClick = {
                                    selectedEmplId = empl.id
                                    emplExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "📎 Documents (optionnels)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
                Spacer(modifier = Modifier.height(8.dp))

                documentUris.forEachIndexed { index, uri ->
                    val fileName = remember(uri) { getFileNameFromUri(context, uri) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF5F7FA), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📄", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            fileName,
                            fontSize = 12.sp,
                            color = Color(0xFF333333),
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { documentUris.removeAt(index) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Text("❌", fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                OutlinedButton(
                    onClick = { launcher.launch("*/*") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1976D2))
                ) {
                    Text("📤 Ajouter un document")
                }

                val errMsg = errorMessage
                if (errMsg != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errMsg, color = Color(0xFFE53935), fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Annuler", color = Color.Gray)
                    }
                    Button(
                        onClick = {
                            when {
                                titre.isBlank() -> errorMessage = "⚠️ Titre obligatoire"
                                else -> {
                                    errorMessage = null
                                    onConfirm(
                                        titre.trim(),
                                        description.trim().ifBlank { null },
                                        selectedTypeId,
                                        selectedEmplId,
                                        documentUris.toList()
                                    )
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("✅ Créer", color = Color.White)
                    }
                }
            }
        }
    }
}

/**
 * Helper : nom du fichier depuis une URI
 */
fun getFileNameFromUri(context: android.content.Context, uri: android.net.Uri): String {
    var name = "document"
    try {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0) {
                    name = it.getString(nameIndex) ?: "document"
                }
            }
        }
    } catch (e: Exception) {
        // ignore
    }
    return name
}