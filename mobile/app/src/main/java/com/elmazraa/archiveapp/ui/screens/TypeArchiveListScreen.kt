package com.elmazraa.archiveapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.elmazraa.archiveapp.data.model.TypeArchive
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TypeArchiveListScreen(
    userRole: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val factory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return TypeArchiveViewModel(context) as T
            }
        }
    }
    val viewModel: TypeArchiveViewModel = viewModel(factory = factory)

    val types by viewModel.types.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val isAdmin = userRole.uppercase().contains("ADMIN")

    var showAjouterDialog by remember { mutableStateOf(false) }
    var typeToEdit by remember { mutableStateOf<TypeArchive?>(null) }

    val typesFiltres = remember(types, searchQuery) {
        if (searchQuery.isBlank()) types
        else types.filter {
            it.libelle.contains(searchQuery, ignoreCase = true) ||
                    (it.description?.contains(searchQuery, ignoreCase = true) == true)
        }
    }

    LaunchedEffect(successMessage, errorMessage) {
        if (successMessage != null || errorMessage != null) {
            delay(3000)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        floatingActionButton = {
            if (isAdmin) {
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
                    Text("📂 Types d'archive", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${typesFiltres.size} type(s) affiché(s)",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
            }

            // Messages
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

            // 🔍 RECHERCHE
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder = { Text("Rechercher un type...") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                leadingIcon = { Text("🔍", fontSize = 18.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF2E7D32),
                    unfocusedBorderColor = Color(0xFFCCCCCC)
                )
            )

            // 📋 LISTE
            Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                when {
                    isLoading && types.isEmpty() -> {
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
                    typesFiltres.isEmpty() -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("📂", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Aucun type trouvé", color = Color(0xFF666666), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(start = 0.dp, top = 8.dp, end = 0.dp, bottom = 80.dp)
                        ) {
                            items(typesFiltres) { type ->
                                TypeArchiveCard(
                                    type = type,
                                    isAdmin = isAdmin,
                                    onEdit = { typeToEdit = type }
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
        TypeArchiveDialog(
            titre = "➕ Nouveau Type",
            typeExistant = null,
            onDismiss = { showAjouterDialog = false },
            onConfirm = { libelle, description ->
                viewModel.creerType(libelle, description) { success ->
                    if (success) showAjouterDialog = false
                }
            }
        )
    }

    // ✏️ POPUP MODIFIER
    val typeEdit = typeToEdit
    if (typeEdit != null) {
        TypeArchiveDialog(
            titre = "✏️ Modifier Type",
            typeExistant = typeEdit,
            onDismiss = { typeToEdit = null },
            onConfirm = { libelle, description ->
                viewModel.modifierType(typeEdit.id, libelle, description) { success ->
                    if (success) typeToEdit = null
                }
            }
        )
    }
}

@Composable
fun TypeArchiveCard(
    type: TypeArchive,
    isAdmin: Boolean,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("📂", fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    type.libelle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                if (!type.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        type.description,
                        fontSize = 12.sp,
                        color = Color(0xFF666666),
                        maxLines = 2
                    )
                }
                Text(
                    "ID: ${type.id}",
                    fontSize = 10.sp,
                    color = Color(0xFF999999)
                )
            }
            if (isAdmin) {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Text("✏️", fontSize = 18.sp)
                }
            }
        }
    }
}

/**
 * 💬 Popup création/modification d'un type
 */
@Composable
fun TypeArchiveDialog(
    titre: String,
    typeExistant: TypeArchive?,
    onDismiss: () -> Unit,
    onConfirm: (libelle: String, description: String?) -> Unit
) {
    var libelle by remember { mutableStateOf(typeExistant?.libelle ?: "") }
    var description by remember { mutableStateOf(typeExistant?.description ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
                    titre,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = libelle,
                    onValueChange = { libelle = it },
                    label = { Text(" Type d'archive ") },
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
                    maxLines = 4,
                    shape = RoundedCornerShape(8.dp)
                )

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
                                libelle.isBlank() -> errorMessage = "⚠️ Libellé obligatoire"
                                else -> {
                                    errorMessage = null
                                    onConfirm(
                                        libelle.trim(),
                                        description.trim().ifBlank { null }
                                    )
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            if (typeExistant == null) "✅ Créer" else "✏️ Modifier",
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}