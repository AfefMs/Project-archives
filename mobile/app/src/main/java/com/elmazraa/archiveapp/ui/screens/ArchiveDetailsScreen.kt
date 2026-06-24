package com.elmazraa.archiveapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.elmazraa.archiveapp.data.model.CodeBarre
import kotlinx.coroutines.delay

/**
 * 📄 Écran détails d'une archive (après scan)
 */
@Composable
fun ArchiveDetailsScreen(
    codeBarre: CodeBarre,
    userRole: String,
    onBack: () -> Unit,
    onScanAgain: () -> Unit
) {
    val context = LocalContext.current

    val viewModel: ArchiveDetailsViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return ArchiveDetailsViewModel(context) as T
            }
        }
    )

    val isLoading by viewModel.isLoading.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    // 🔵 État pour afficher le dialog de demande
    var showDemandeDialog by remember { mutableStateOf(false) }
    var motif by remember { mutableStateOf("") }

    // 💬 Message de confirmation/erreur
    var showSnackbar by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf("") }
    var isSuccessSnackbar by remember { mutableStateOf(true) }

    // Afficher le snackbar quand un message arrive
    LaunchedEffect(successMessage) {
        successMessage?.let {
            snackbarMessage = it
            isSuccessSnackbar = true
            showSnackbar = true
            showDemandeDialog = false
            motif = ""
            delay(3000)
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
            // ============================================================
            // 🌿 Header vert avec dégradé
            // ============================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(colorPrimary, colorAccent))
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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

                    Text(
                        text = "Détails de l'archive",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // ============================================================
            // Contenu scrollable
            // ============================================================
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {

                // Carte principale
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {

                        Box(
                            modifier = Modifier
                                .background(
                                    Color(0xFF3B6D11).copy(alpha = 0.1f),
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "✅ Disponible",
                                color = Color(0xFF3B6D11),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(text = "📦 Référence", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = codeBarre.archiveReference ?: "—",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorPrimary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(text = "📛 Titre", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = codeBarre.archiveTitre ?: "—",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF212121)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Section Informations
                Text(
                    text = "📋 INFORMATIONS",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorPrimary,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        DetailRow(icon = "🏷️", label = "Code-barres", value = codeBarre.valeur)

                        if (codeBarre.dateGeneration != null) {
                            HorizontalDivider(color = Color(0xFFEEEEEE))
                            DetailRow(
                                icon = "📅",
                                label = "Date génération",
                                value = formatDate(codeBarre.dateGeneration)
                            )
                        }

                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        DetailRow(
                            icon = "📦",
                            label = "Référence",
                            value = codeBarre.archiveReference ?: "—"
                        )

                        HorizontalDivider(color = Color(0xFFEEEEEE))
                        DetailRow(
                            icon = "📛",
                            label = "Titre",
                            value = codeBarre.archiveTitre ?: "—"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Section Actions
                Text(
                    text = "⚡ ACTIONS",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorPrimary,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                )

                // 🆕 Bouton "Demander cette archive" pour EMPLOYE
                if (userRole == "EMPLOYE") {
                    Button(
                        onClick = { showDemandeDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colorPrimary)
                    ) {
                        Text(
                            text = "📋 Demander cette archive",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                OutlinedButton(
                    onClick = onScanAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colorPrimary)
                ) {
                    Text(
                        text = "🔍 Scanner un autre code-barres",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "EL MAZRAA · Poulina Group Holding",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // ============================================================
        // 💬 Snackbar de confirmation/erreur
        // ============================================================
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

    // ============================================================
    // 📝 Dialog de demande
    // ============================================================
    if (showDemandeDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isLoading) {
                    showDemandeDialog = false
                    motif = ""
                }
            },
            title = {
                Text(
                    text = "📋 Demander cette archive",
                    fontWeight = FontWeight.Bold,
                    color = colorPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "Archive : ${codeBarre.archiveReference ?: "—"}",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Description de la demande :",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = motif,
                        onValueChange = { motif = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ex: Consultation pour audit...") },
                        minLines = 3,
                        maxLines = 5,
                        enabled = !isLoading
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val archiveId = codeBarre.archiveId
                        if (archiveId != null && motif.isNotBlank()) {
                            viewModel.creerDemande(archiveId, motif.trim())
                        }
                    },
                    enabled = !isLoading && motif.isNotBlank() && codeBarre.archiveId != null,
                    colors = ButtonDefaults.buttonColors(containerColor = colorPrimary)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Envoyer")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDemandeDialog = false
                        motif = ""
                    },
                    enabled = !isLoading
                ) {
                    Text("Annuler", color = Color.Gray)
                }
            }
        )
    }
}

@Composable
private fun DetailRow(icon: String, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = icon,
            fontSize = 18.sp,
            modifier = Modifier.width(40.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = Color.Gray
            )
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF212121)
            )
        }
    }
}

private fun formatDate(isoDate: String): String {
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