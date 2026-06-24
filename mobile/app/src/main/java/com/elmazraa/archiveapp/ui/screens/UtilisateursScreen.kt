package com.elmazraa.archiveapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.elmazraa.archiveapp.data.model.User
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UtilisateursScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val factory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return UtilisateursViewModel(context) as T
            }
        }
    }
    val viewModel: UtilisateursViewModel = viewModel(factory = factory)

    val utilisateurs by viewModel.utilisateursFiltres.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    // États pour les popups
    var showAjouterDialog by remember { mutableStateOf(false) }
    var userToEdit by remember { mutableStateOf<User?>(null) }

    // Auto-clear messages après 3s
    LaunchedEffect(successMessage, errorMessage) {
        if (successMessage != null || errorMessage != null) {
            delay(3000)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAjouterDialog = true },
                containerColor = Color(0xFF2E7D32),
                contentColor = Color.White
            ) {
                Text("➕", fontSize = 24.sp)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F7FA))
        ) {
            // 🟢 HEADER VERT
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
                    Text(
                        "👥 Utilisateurs",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${utilisateurs.size} utilisateur(s) affiché(s)",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
            }

            // ⚠️ Messages
            val successMsg = successMessage
            if (successMsg != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF4CAF50))
                        .padding(12.dp)
                ) {
                    Text(successMsg, color = Color.White, fontWeight = FontWeight.Medium)
                }
            }
            val errorMsg = errorMessage
            if (errorMsg != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFE53935))
                        .padding(12.dp)
                ) {
                    Text(errorMsg, color = Color.White, fontWeight = FontWeight.Medium)
                }
            }

            // 🔍 BARRE DE RECHERCHE
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder = { Text("Rechercher par nom ou email...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                leadingIcon = { Text("🔍", fontSize = 18.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF2E7D32),
                    unfocusedBorderColor = Color(0xFFCCCCCC)
                )
            )

            // 📋 CONTENU
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                when {
                    isLoading && utilisateurs.isEmpty() -> {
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

                    utilisateurs.isEmpty() -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("👤", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Aucun utilisateur trouvé",
                                color = Color(0xFF666666),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(start = 0.dp, top = 8.dp, end = 0.dp, bottom = 80.dp)
                        ) {
                            items(utilisateurs) { user ->
                                UtilisateurCard(
                                    user = user,
                                    onEdit = { userToEdit = user },
                                    onToggleActif = {
                                        viewModel.toggleActif(user) { /* result */ }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // 📋 POPUP AJOUTER
    if (showAjouterDialog) {
        UserDialog(
            user = null,
            title = "➕ Nouvel Utilisateur",
            onDismiss = { showAjouterDialog = false },
            onConfirm = { nom, email, motDePasse, roleId, actif ->
                viewModel.creerUtilisateur(
                    nom = nom,
                    email = email,
                    motDePasse = motDePasse ?: "",
                    roleId = roleId,
                    actif = actif
                ) { success ->
                    if (success) showAjouterDialog = false
                }
            }
        )
    }

    // ✏️ POPUP MODIFIER
    val userEditing = userToEdit
    if (userEditing != null) {
        UserDialog(
            user = userEditing,
            title = "✏️ Modifier l'utilisateur",
            onDismiss = { userToEdit = null },
            onConfirm = { nom, email, motDePasse, roleId, actif ->
                viewModel.modifierUtilisateur(
                    id = userEditing.id,
                    nom = nom,
                    email = email,
                    motDePasse = motDePasse,
                    roleId = roleId,
                    actif = actif
                ) { success ->
                    if (success) userToEdit = null
                }
            }
        )
    }
}

@Composable
fun UtilisateurCard(
    user: User,
    onEdit: () -> Unit,
    onToggleActif: () -> Unit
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
            // Avatar circulaire avec initiale
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(roleColor(user.role)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    user.nom.firstOrNull()?.uppercase() ?: "?",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Infos utilisateur (cliquable pour modifier)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onEdit() }
            ) {
                Text(
                    user.nom,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
                Text(
                    "✉️ ${user.email}",
                    fontSize = 12.sp,
                    color = Color(0xFF666666)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(roleColor(user.role), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            roleLabel(user.role),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (user.actif) {
                        Text("🟢 Actif", fontSize = 11.sp, color = Color(0xFF4CAF50))
                    } else {
                        Text("🔴 Inactif", fontSize = 11.sp, color = Color(0xFFE53935))
                    }
                }
            }

            // Boutons actions
            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Text("✏️", fontSize = 18.sp)
                }
                IconButton(onClick = onToggleActif, modifier = Modifier.size(36.dp)) {
                    Text(if (user.actif) "🔴" else "🟢", fontSize = 16.sp)
                }
            }
        }
    }
}

/**
 * 💬 Popup d'ajout/modification d'utilisateur
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDialog(
    user: User?,
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (nom: String, email: String, motDePasse: String?, roleId: Long, actif: Boolean) -> Unit
) {
    val isEdit = user != null

    var nom by remember { mutableStateOf(user?.nom ?: "") }
    var email by remember { mutableStateOf(user?.email ?: "") }
    var motDePasse by remember { mutableStateOf("") }
    var actif by remember { mutableStateOf(user?.actif ?: true) }
    var selectedRoleId by remember {
        mutableStateOf(
            when (user?.role?.uppercase()) {
                "ADMIN" -> 1L
                "AGENT_ARCHIVE" -> 2L
                "EMPLOYE" -> 3L
                else -> 3L
            }
        )
    }
    var expanded by remember { mutableStateOf(false) }

    val roles = listOf(
        1L to "👨‍💼 Administrateur",
        2L to "📋 Agent d'archive",
        3L to "👷 Employé"
    )
    val selectedRoleLabel = roles.find { it.first == selectedRoleId }?.second ?: "Employé"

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
                    title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Nom
                OutlinedTextField(
                    value = nom,
                    onValueChange = { nom = it },
                    label = { Text("Nom complet ") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email ") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Mot de passe
                OutlinedTextField(
                    value = motDePasse,
                    onValueChange = { motDePasse = it },
                    label = {
                        Text(
                            if (isEdit) "Mot de passe (laisser vide si inchangé)"
                            else "Mot de passe "
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(8.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Rôle
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedRoleLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Rôle ") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        roles.forEach { (id, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedRoleId = id
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Statut
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Statut : ",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (actif) "🟢 Actif" else "🔴 Inactif",
                        fontSize = 14.sp,
                        color = if (actif) Color(0xFF4CAF50) else Color(0xFFE53935),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Switch(
                        checked = actif,
                        onCheckedChange = { actif = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF4CAF50)
                        )
                    )
                }

                // Erreur
                val errMsg = errorMessage
                if (errMsg != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(errMsg, color = Color(0xFFE53935), fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Boutons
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
                                nom.isBlank() -> errorMessage = "⚠️ Le nom est obligatoire"
                                email.isBlank() -> errorMessage = "⚠️ L'email est obligatoire"
                                !email.contains("@") -> errorMessage = "⚠️ Email invalide"
                                !isEdit && motDePasse.isBlank() ->
                                    errorMessage = "⚠️ Mot de passe obligatoire"
                                !isEdit && motDePasse.length < 4 ->
                                    errorMessage = "⚠️ Mot de passe trop court (min 4)"
                                else -> {
                                    errorMessage = null
                                    onConfirm(
                                        nom.trim(),
                                        email.trim(),
                                        if (motDePasse.isBlank()) null else motDePasse,
                                        selectedRoleId,
                                        actif
                                    )
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("✅ Enregistrer", color = Color.White)
                    }
                }
            }
        }
    }
}

private fun roleColor(role: String): Color = when (role.uppercase()) {
    "ADMIN" -> Color(0xFFE53935)
    "AGENT_ARCHIVE" -> Color(0xFF1976D2)
    "EMPLOYE" -> Color(0xFF2E7D32)
    else -> Color(0xFF9E9E9E)
}

private fun roleLabel(role: String): String = when (role.uppercase()) {
    "ADMIN" -> "Administrateur"
    "AGENT_ARCHIVE" -> "Agent d'archive"
    "EMPLOYE" -> "Employé"
    else -> role
}