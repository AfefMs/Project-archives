package com.elmazraa.archiveapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.Archive
import com.elmazraa.archiveapp.data.model.DemandeArchiveDto
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MesDemandesScreen(
    userRole: String,
    autoOpenDialog: Boolean = false,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    // 🔐 Recharger le rôle depuis PreferencesManager (au cas où il serait vide)
    val prefsManager = remember { PreferencesManager(context) }
    var roleActuel by remember { mutableStateOf(userRole) }

    LaunchedEffect(Unit) {
        if (roleActuel.isBlank()) {
            roleActuel = prefsManager.getUserRole() ?: ""
        }
    }

    val factory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return MesDemandesViewModel(context) as T
            }
        }
    }
    val viewModel: MesDemandesViewModel = viewModel(factory = factory)

    val demandes by viewModel.demandes.collectAsState()
    val archives by viewModel.archives.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isCreating by viewModel.isCreating.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val isEmploye = roleActuel == "EMPLOYE"
    val isAdminOrAgent = roleActuel == "ADMIN" || roleActuel == "AGENT_ARCHIVE"

    // 🎯 Auto-ouvrir le dialog SI on vient de "Nouvelle demande" ET l'utilisateur est EMPLOYE
    var showAddDialog by remember { mutableStateOf(autoOpenDialog && isEmploye) }
    var showSnackbar by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf("") }
    var isSuccessSnackbar by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        viewModel.chargerDemandes()
        if (isEmploye) {
            viewModel.chargerArchives()
        }
    }

    LaunchedEffect(successMessage) {
        successMessage?.let {
            snackbarMessage = it
            isSuccessSnackbar = true
            showSnackbar = true
            showAddDialog = false
            delay(2500)
            showSnackbar = false
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarMessage = it
            isSuccessSnackbar = false
            showSnackbar = true
            delay(4000)
            showSnackbar = false
            viewModel.clearMessages()
        }
    }

    val colorPrimary = Color(0xFF2E7D32)
    val colorAccent = Color(0xFF8CCB00)
    val colorBackground = Color(0xFFF5F5F5)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorBackground)
        ) {
            // 🌿 Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(colorPrimary, colorAccent)))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    Color.White.copy(alpha = 0.2f),
                                    RoundedCornerShape(10.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Retour",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isEmploye) "📋 Mes demandes" else "📋 Demandes à traiter",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${demandes.size} demande(s)",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    // ➕ Bouton "Nouvelle demande" UNIQUEMENT pour EMPLOYE
                    if (isEmploye) {
                        IconButton(
                            onClick = { showAddDialog = true },
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color.White, RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Ajouter",
                                tint = colorPrimary
                            )
                        }
                    }
                }
            }

            // 📋 Liste
            if (isLoading && demandes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colorPrimary)
                }
            } else if (demandes.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "📋", fontSize = 60.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isEmploye) "Aucune demande" else "Aucune demande à traiter",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF212121)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (isEmploye) {
                        Text(
                            text = "Cliquez sur ➕ pour faire une demande",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(demandes) { demande ->
                        DemandeCard(
                            demande = demande,
                            colorPrimary = colorPrimary,
                            isAdminOrAgent = isAdminOrAgent,
                            onValider = { demande.id?.let { viewModel.validerDemande(it) } },
                            onRefuser = { demande.id?.let { viewModel.refuserDemande(it) } }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }

        // 💬 Snackbar
        if (showSnackbar) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSuccessSnackbar) colorPrimary else Color(0xFFA32D2D)
                )
            ) {
                Text(
                    text = if (isSuccessSnackbar) "✅ $snackbarMessage" else "❌ $snackbarMessage",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }

    // 📝 Dialog (uniquement EMPLOYE)
    if (showAddDialog && isEmploye) {
        NouvelleDemandeDialog(
            archives = archives,
            isCreating = isCreating,
            colorPrimary = colorPrimary,
            onDismiss = { if (!isCreating) showAddDialog = false },
            onCreate = { archiveId, description, dateRetour ->
                viewModel.creerDemande(archiveId, description, dateRetour)
            }
        )
    }
}

@Composable
private fun DemandeCard(
    demande: DemandeArchiveDto,
    colorPrimary: Color,
    isAdminOrAgent: Boolean,
    onValider: () -> Unit,
    onRefuser: () -> Unit
) {
    val (statusColor, statusBg) = when (demande.statut) {
        "EN_ATTENTE" -> Pair(Color(0xFFB78700), Color(0xFFFFF3CC))
        "VALIDEE" -> Pair(Color(0xFF1B5E20), Color(0xFFD3F0D5))
        "REFUSEE" -> Pair(Color(0xFFA32D2D), Color(0xFFFFDADA))
        else -> Pair(Color.Gray, Color(0xFFEEEEEE))
    }

    val statusIcon = when (demande.statut) {
        "EN_ATTENTE" -> "🟡"
        "VALIDEE" -> "🟢"
        "REFUSEE" -> "🔴"
        else -> "⚪"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Demande #${demande.id}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorPrimary
                )

                Box(
                    modifier = Modifier
                        .background(statusBg, RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$statusIcon ${demande.statut ?: "—"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color(0xFFEEEEEE))
            Spacer(modifier = Modifier.height(8.dp))

            InfoLine(label = "📦 Archive", value = "#${demande.archiveId ?: "—"}")

            if (!demande.description.isNullOrBlank()) {
                InfoLine(label = "📝 Description", value = demande.description)
            }

            InfoLine(label = "📅 Demandée", value = formatDateDemande(demande.dateDemande))

            if (demande.dateRetourPrevue != null) {
                InfoLine(
                    label = "🔄 Retour prévu",
                    value = formatDateDemande(demande.dateRetourPrevue)
                )
            }

            if (isAdminOrAgent && demande.statut == "EN_ATTENTE") {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onValider,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("✅ Valider", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onRefuser,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("❌ Refuser", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray,
            modifier = Modifier.width(110.dp)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF212121)
        )
    }
}

/**
 * 📝 Dialog "Nouvelle demande" avec DatePicker
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NouvelleDemandeDialog(
    archives: List<Archive>,
    isCreating: Boolean,
    colorPrimary: Color,
    onDismiss: () -> Unit,
    onCreate: (archiveId: Long, description: String, dateRetour: String?) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedArchive by remember { mutableStateOf<Archive?>(null) }
    var description by remember { mutableStateOf("") }
    var dateRetour by remember { mutableStateOf("") }
    var dateRetourISO by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val archivesDisponibles = remember(archives, searchQuery) {
        val disponibles = archives.filter { it.disponible == true }
        if (searchQuery.isBlank()) disponibles
        else disponibles.filter { archive ->
            archive.reference.contains(searchQuery, ignoreCase = true) ||
                    (archive.titre?.contains(searchQuery, ignoreCase = true) == true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "➕ Nouvelle demande",
                fontWeight = FontWeight.Bold,
                color = colorPrimary,
                fontSize = 18.sp
            )
        },
        text = {
            Column {
                if (selectedArchive == null) {
                    Text(
                        text = "1. Choisir une archive :",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Rechercher...", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = colorPrimary
                            )
                        },
                        singleLine = true,
                        enabled = !isCreating,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedIndicatorColor = colorPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${archivesDisponibles.size} archive(s) disponible(s)",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 250.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(archivesDisponibles) { archive ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedArchive = archive },
                                colors = CardDefaults.cardColors(
                                    containerColor = Color(0xFFF5F5F5)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = archive.reference,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorPrimary
                                    )
                                    if (archive.titre != null) {
                                        Text(
                                            text = archive.titre,
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "📦 ${selectedArchive!!.reference}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorPrimary
                                )
                                if (selectedArchive!!.titre != null) {
                                    Text(
                                        text = selectedArchive!!.titre!!,
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                            TextButton(
                                onClick = { selectedArchive = null },
                                enabled = !isCreating
                            ) {
                                Text("Changer", fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "2. Description :",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Expliquez la raison...") },
                        minLines = 2,
                        maxLines = 4,
                        enabled = !isCreating
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "3. Date retour prévue (optionnel) :",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isCreating) { showDatePicker = true },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "📅", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = if (dateRetour.isBlank()) "Choisir une date" else dateRetour,
                                fontSize = 14.sp,
                                color = if (dateRetour.isBlank()) Color.Gray else Color(0xFF212121),
                                modifier = Modifier.weight(1f)
                            )
                            if (dateRetour.isNotBlank()) {
                                TextButton(
                                    onClick = {
                                        dateRetour = ""
                                        dateRetourISO = null
                                    },
                                    enabled = !isCreating
                                ) {
                                    Text("Effacer", fontSize = 11.sp, color = Color.Gray)
                                }
                            } else {
                                Text(text = "▾", fontSize = 18.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selectedArchive != null) {
                Button(
                    onClick = {
                        onCreate(selectedArchive!!.id, description.trim(), dateRetourISO)
                    },
                    enabled = !isCreating && description.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = colorPrimary)
                ) {
                    if (isCreating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Envoyer")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isCreating) {
                Text("Annuler", color = Color.Gray)
            }
        }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val sdfDisplay = SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH)
                            dateRetour = sdfDisplay.format(Date(millis))
                            val sdfISO = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                            dateRetourISO = sdfISO.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK", color = colorPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Annuler", color = Color.Gray)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun formatDateDemande(isoDate: String?): String {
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