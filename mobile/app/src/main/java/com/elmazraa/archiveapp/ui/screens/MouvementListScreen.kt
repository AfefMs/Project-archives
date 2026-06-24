package com.elmazraa.archiveapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.elmazraa.archiveapp.data.model.MouvementArchiveDto
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MouvementListScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val factory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return MouvementViewModel(context) as T
            }
        }
    }
    val viewModel: MouvementViewModel = viewModel(factory = factory)

    val mouvements by viewModel.mouvements.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filtreType by viewModel.filtreType.collectAsState()

    val mouvementsFiltres = remember(mouvements, searchQuery, filtreType) {
        var liste = mouvements

        liste = when (filtreType) {
            "ENTREE" -> liste.filter { it.typeMouvement?.contains("ENTREE", ignoreCase = true) == true || it.typeMouvement?.contains("RETOUR", ignoreCase = true) == true }
            "SORTIE" -> liste.filter { it.typeMouvement?.contains("SORTIE", ignoreCase = true) == true }
            else -> liste
        }

        if (searchQuery.isNotBlank()) {
            liste = liste.filter { mvt ->
                (mvt.archiveReference?.contains(searchQuery, ignoreCase = true) == true) ||
                        (mvt.archiveTitre?.contains(searchQuery, ignoreCase = true) == true) ||
                        (mvt.agentNom?.contains(searchQuery, ignoreCase = true) == true) ||
                        (mvt.typeMouvement?.contains(searchQuery, ignoreCase = true) == true)
            }
        }
        liste
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            delay(3000)
            viewModel.clearMessages()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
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
                Text("🔄 Historique des mouvements", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    "${mouvementsFiltres.size} mouvement(s) affiché(s)",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            }
        }

        // Messages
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
            placeholder = { Text("Rechercher réf, titre, agent...") },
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
            MouvementFilterChip("Tous", filtreType == "TOUS") { viewModel.onFiltreTypeChange("TOUS") }
            MouvementFilterChip("🔵 Entrées", filtreType == "ENTREE") { viewModel.onFiltreTypeChange("ENTREE") }
            MouvementFilterChip("🔴 Sorties", filtreType == "SORTIE") { viewModel.onFiltreTypeChange("SORTIE") }
        }

        // 📋 LISTE
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            when {
                isLoading && mouvements.isEmpty() -> {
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
                mouvementsFiltres.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🔄", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Aucun mouvement trouvé", color = Color(0xFF666666), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(start = 0.dp, top = 8.dp, end = 0.dp, bottom = 20.dp)
                    ) {
                        items(mouvementsFiltres) { mouvement ->
                            MouvementCard(mouvement = mouvement)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MouvementCard(mouvement: MouvementArchiveDto) {
    val type = mouvement.typeMouvement?.uppercase() ?: ""
    val isEntree = type.contains("ENTREE") || type.contains("RETOUR")

    val (icon, color, bgColor) = if (isEntree) {
        Triple("⬇️", Color(0xFF1976D2), Color(0xFFE3F2FD))
    } else {
        Triple("⬆️", Color(0xFFE53935), Color(0xFFFFEBEE))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(bgColor, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(icon, fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        mouvement.archiveReference ?: "Référence inconnue",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                    if (!mouvement.archiveTitre.isNullOrBlank()) {
                        Text(
                            mouvement.archiveTitre,
                            fontSize = 12.sp,
                            color = Color(0xFF666666),
                            maxLines = 1
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .background(color, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        mouvement.typeMouvement ?: "—",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 📅 Date + 👤 Agent
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("📅 Date", fontSize = 10.sp, color = Color(0xFF999999))
                    Text(
                        formatDateMouvement(mouvement.dateMouvement),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF333333)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("👤 Agent", fontSize = 10.sp, color = Color(0xFF999999))
                    Text(
                        mouvement.agentNom ?: "—",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF333333)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("ID: ${mouvement.id}", fontSize = 9.sp, color = Color(0xFF999999))
        }
    }
}

@Composable
fun MouvementFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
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

private fun formatDateMouvement(isoDate: String?): String {
    if (isoDate.isNullOrBlank()) return "—"
    return try {
        if (isoDate.length >= 10) {
            val datePart = isoDate.substring(0, 10)
            val parts = datePart.split("-")
            "${parts[2]}/${parts[1]}/${parts[0]}"
        } else {
            isoDate
        }
    } catch (e: Exception) {
        isoDate
    }
}