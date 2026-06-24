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
import com.elmazraa.archiveapp.data.model.Emplacement
import com.elmazraa.archiveapp.data.model.Zone
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmplacementListScreen(
    userRole: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val factory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return EmplacementViewModel(context) as T
            }
        }
    }
    val viewModel: EmplacementViewModel = viewModel(factory = factory)

    val emplacements by viewModel.emplacements.collectAsState()
    val zones by viewModel.zones.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val isAdmin = userRole.uppercase().contains("ADMIN")

    var showAjouterDialog by remember { mutableStateOf(false) }
    var emplacementEnModification by remember { mutableStateOf<Emplacement?>(null) }

    val emplacementsFiltres = remember(emplacements, searchQuery) {
        if (searchQuery.isBlank()) emplacements
        else emplacements.filter {
            it.code.contains(searchQuery, ignoreCase = true) ||
                    (it.zone?.nom?.contains(searchQuery, ignoreCase = true) == true)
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
                    Text("📍 Emplacements", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${emplacementsFiltres.size} emplacement(s) affiché(s)",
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
                placeholder = { Text("Rechercher code, zone...") },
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
                    isLoading && emplacements.isEmpty() -> {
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
                    emplacementsFiltres.isEmpty() -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("📍", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Aucun emplacement trouvé", color = Color(0xFF666666), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(start = 0.dp, top = 8.dp, end = 0.dp, bottom = 80.dp)
                        ) {
                            items(emplacementsFiltres) { empl ->
                                EmplacementCard(
                                    emplacement = empl,
                                    isAdmin = isAdmin,
                                    onModifierClick = { emplacementEnModification = empl }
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
        EmplacementDialog(
            titre = "➕ Nouvel Emplacement",
            zones = zones,
            codeInitial = "",
            zoneInitiale = null,
            onDismiss = { showAjouterDialog = false },
            onConfirm = { code, zone ->
                viewModel.creerEmplacement(code, zone) { success ->
                    if (success) showAjouterDialog = false
                }
            }
        )
    }

    // ✏️ POPUP MODIFIER
    val emplToEdit = emplacementEnModification
    if (emplToEdit != null) {
        EmplacementDialog(
            titre = "✏️ Modifier l'emplacement",
            zones = zones,
            codeInitial = emplToEdit.code,
            zoneInitiale = emplToEdit.zone,
            onDismiss = { emplacementEnModification = null },
            onConfirm = { code, zone ->
                viewModel.modifierEmplacement(emplToEdit.id, code, zone) { success ->
                    if (success) emplacementEnModification = null
                }
            }
        )
    }
}

@Composable
fun EmplacementCard(
    emplacement: Emplacement,
    isAdmin: Boolean,
    onModifierClick: () -> Unit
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
                    .background(Color(0xFFFFF3E0), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("📍", fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    emplacement.code,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                if (emplacement.zone != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "🗺️ Zone : ${emplacement.zone.nom}",
                        fontSize = 12.sp,
                        color = Color(0xFF666666)
                    )
                }
                Text(
                    "ID: ${emplacement.id}",
                    fontSize = 10.sp,
                    color = Color(0xFF999999)
                )
            }

            // ✅ BOUTON MODIFIER (visible uniquement pour ADMIN)
            if (isAdmin) {
                IconButton(onClick = onModifierClick) {
                    Text("✏️", fontSize = 22.sp)
                }
            }
        }
    }
}

/**
 * 💬 Popup création/modification d'un emplacement (avec dropdown Zone)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmplacementDialog(
    titre: String,
    zones: List<Zone>,
    codeInitial: String,
    zoneInitiale: Zone?,
    onDismiss: () -> Unit,
    onConfirm: (code: String, zone: Zone) -> Unit
) {
    var code by remember { mutableStateOf(codeInitial) }
    var selectedZone by remember { mutableStateOf<Zone?>(zoneInitiale) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var zoneExpanded by remember { mutableStateOf(false) }

    val selectedZoneLabel = selectedZone?.nom ?: "-- Sélectionner une zone --"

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
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Code ") },
                    placeholder = { Text("Ex: A-01-01") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                // 🗺️ DROPDOWN ZONE
                ExposedDropdownMenuBox(
                    expanded = zoneExpanded,
                    onExpandedChange = { zoneExpanded = !zoneExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedZoneLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Zone ") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = zoneExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = zoneExpanded,
                        onDismissRequest = { zoneExpanded = false }
                    ) {
                        if (zones.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("Aucune zone disponible") },
                                onClick = { zoneExpanded = false },
                                enabled = false
                            )
                        } else {
                            zones.forEach { zone ->
                                DropdownMenuItem(
                                    text = { Text(zone.nom) },
                                    onClick = {
                                        selectedZone = zone
                                        zoneExpanded = false
                                    }
                                )
                            }
                        }
                    }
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
                            val zone = selectedZone
                            when {
                                code.isBlank() -> errorMessage = "⚠️ Code obligatoire"
                                zone == null -> errorMessage = "⚠️ Zone obligatoire"
                                else -> {
                                    errorMessage = null
                                    onConfirm(code.trim(), zone)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("✅ Valider", color = Color.White)
                    }
                }
            }
        }
    }
}