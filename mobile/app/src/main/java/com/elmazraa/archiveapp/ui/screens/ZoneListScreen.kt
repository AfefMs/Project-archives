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
import com.elmazraa.archiveapp.data.model.Zone
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZoneListScreen(
    userRole: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val factory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return ZoneViewModel(context) as T
            }
        }
    }
    val viewModel: ZoneViewModel = viewModel(factory = factory)

    val zones by viewModel.zones.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val isAdmin = userRole.uppercase().contains("ADMIN")

    var showAjouterDialog by remember { mutableStateOf(false) }
    var zoneEnModification by remember { mutableStateOf<Zone?>(null) }

    val zonesFiltres = remember(zones, searchQuery) {
        if (searchQuery.isBlank()) zones
        else zones.filter { it.nom.contains(searchQuery, ignoreCase = true) }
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
                    Text("🗺️ Zones", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${zonesFiltres.size} zone(s) affichée(s)",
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
                placeholder = { Text("Rechercher une zone...") },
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
                    isLoading && zones.isEmpty() -> {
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
                    zonesFiltres.isEmpty() -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("🗺️", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Aucune zone trouvée", color = Color(0xFF666666), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(start = 0.dp, top = 8.dp, end = 0.dp, bottom = 80.dp)
                        ) {
                            items(zonesFiltres) { zone ->
                                ZoneCard(
                                    zone = zone,
                                    isAdmin = isAdmin,
                                    onModifierClick = { zoneEnModification = zone }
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
        ZoneDialog(
            titre = "➕ Nouvelle Zone",
            nomInitial = "",
            onDismiss = { showAjouterDialog = false },
            onConfirm = { nom ->
                viewModel.creerZone(nom) { success ->
                    if (success) showAjouterDialog = false
                }
            }
        )
    }

    // ✏️ POPUP MODIFIER
    val zoneToEdit = zoneEnModification
    if (zoneToEdit != null) {
        ZoneDialog(
            titre = "✏️ Modifier la zone",
            nomInitial = zoneToEdit.nom,
            onDismiss = { zoneEnModification = null },
            onConfirm = { nouveauNom ->
                viewModel.modifierZone(zoneToEdit.id, nouveauNom) { success ->
                    if (success) zoneEnModification = null
                }
            }
        )
    }
}

@Composable
fun ZoneCard(
    zone: Zone,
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
                    .background(Color(0xFFE3F2FD), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🗺️", fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    zone.nom,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Text(
                    "ID: ${zone.id}",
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
 * 💬 Popup création/modification d'une zone
 */
@Composable
fun ZoneDialog(
    titre: String,
    nomInitial: String,
    onDismiss: () -> Unit,
    onConfirm: (nom: String) -> Unit
) {
    var nom by remember { mutableStateOf(nomInitial) }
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
                    value = nom,
                    onValueChange = { nom = it },
                    label = { Text("Nom ") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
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
                                nom.isBlank() -> errorMessage = "⚠️ Nom obligatoire"
                                else -> {
                                    errorMessage = null
                                    onConfirm(nom.trim())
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