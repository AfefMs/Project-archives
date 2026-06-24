package com.elmazraa.archiveapp.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.DemandeArchiveDto
import com.elmazraa.archiveapp.utils.BiometricHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    isDarkMode: Boolean = false,
    onToggleDarkMode: () -> Unit = {},
    onLogout: () -> Unit,
    onScanClick: () -> Unit = {},
    onMyDemandesClick: () -> Unit = {},
    onArchivesClick: () -> Unit = {},
    onNouvelleDemandeClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onUtilisateursClick: () -> Unit = {},
    onTypesArchiveClick: () -> Unit = {},
    onZonesClick: () -> Unit = {},
    onEmplacementsClick: () -> Unit = {},
    onMouvementsClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefsManager = remember { PreferencesManager(context) }

    val factory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return DashboardViewModel(context) as T
            }
        }
    }
    val viewModel: DashboardViewModel = viewModel(factory = factory)

    val userName by viewModel.userName.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val sessionExpired by viewModel.sessionExpired.collectAsState()
    val demandes by viewModel.demandes.collectAsState()
    val notifsNonLues by viewModel.notificationsNonLues.collectAsState()

    var showUserMenu by remember { mutableStateOf(false) }
    var biometricEnabled by remember { mutableStateOf(false) }
    val biometricAvailable = BiometricHelper.canAuthenticate(context)
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.chargerStats()
        viewModel.chargerNotifications()
        biometricEnabled = prefsManager.getBiometricEnabled()
    }

    // ✅ Session expirée (token invalide côté serveur) → déconnexion automatique
    LaunchedEffect(sessionExpired) {
        if (sessionExpired) {
            Log.d("LOGOUT", "⚠️ sessionExpired = true → onLogout()")
            onLogout()
        }
    }

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            delay(3000)
            snackbarMessage = null
        }
    }

    val colorPrimary = Color(0xFF2E7D32)
    val colorAccent = Color(0xFF8CCB00)
    val colorBackground = if (isDarkMode) Color(0xFF121212) else Color(0xFFF5F5F5)
    val colorSurface = if (isDarkMode) Color(0xFF1E1E1E) else Color.White
    val colorText = if (isDarkMode) Color(0xFFE0E0E0) else Color(0xFF212121)
    val colorTextSecondary = if (isDarkMode) Color(0xFFB0B0B0) else Color.Gray

    val isEmploye = userRole == "EMPLOYE"
    val isAdminOrAgent = userRole == "ADMIN" || userRole == "AGENT_ARCHIVE"
    val isAdmin = userRole == "ADMIN"

    val nbEnAttente = remember(demandes) { demandes.count { it.statut == "EN_ATTENTE" } }
    val nbValidees = remember(demandes) { demandes.count { it.statut == "VALIDEE" } }
    val nbRefusees = remember(demandes) { demandes.count { it.statut == "REFUSEE" } }
    val total = nbEnAttente + nbValidees + nbRefusees

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorBackground)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(colorPrimary, colorAccent)))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("EM", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.size(12.dp))
                            Column {
                                Text("EL MAZRAA", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Text("Archive Management", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleDarkMode,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            ) {
                                Text(
                                    text = if (isDarkMode) "☀️" else "🌙",
                                    fontSize = 18.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Box {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .background(Color.White, CircleShape)
                                        .clickable { showUserMenu = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = getInitiales(userName),
                                        color = colorPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                DropdownMenu(
                                    expanded = showUserMenu,
                                    onDismissRequest = { showUserMenu = false },
                                    modifier = Modifier
                                        .background(colorSurface)
                                        .width(260.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(
                                                    Brush.linearGradient(listOf(colorPrimary, colorAccent)),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = getInitiales(userName),
                                                color = Color.White,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = userName.ifBlank { "Utilisateur" },
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colorText
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = formatRole(userRole),
                                                fontSize = 11.sp,
                                                color = colorTextSecondary
                                            )
                                        }
                                    }

                                    HorizontalDivider(
                                        color = if (isDarkMode) Color(0xFF333333) else Color(0xFFEEEEEE)
                                    )

                                    // ✅ CORRIGÉ : appelle DIRECTEMENT onLogout() (= forceLogout dans MainActivity)
                                    DropdownMenuItem(
                                        text = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                                    contentDescription = "Déconnexion",
                                                    tint = Color(0xFFE53935),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(
                                                    "Se déconnecter",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color(0xFFE53935)
                                                )
                                            }
                                        },
                                        onClick = {
                                            Log.d("LOGOUT", "👆 Bouton Se déconnecter CLIQUÉ")
                                            showUserMenu = false
                                            onLogout()
                                            Log.d("LOGOUT", "✅ onLogout() appelé depuis Dashboard")
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        "👋 Bonjour, $userName !",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Voici le résumé de votre activité",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            formatRole(userRole),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {

                Text(
                    "📊 MES STATISTIQUES",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) Color(0xFF8CCB00) else colorPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        icon = "🟡",
                        value = nbEnAttente.toString(),
                        label = "En attente",
                        subtitle = "à traiter",
                        bgColor = Color(0xFFFFF3CC),
                        textColor = Color(0xFFB78700),
                        surfaceColor = colorSurface,
                        labelColor = colorTextSecondary
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        icon = "🟢",
                        value = nbValidees.toString(),
                        label = "Validées",
                        subtitle = "obtenues",
                        bgColor = Color(0xFFD3F0D5),
                        textColor = Color(0xFF1B5E20),
                        surfaceColor = colorSurface,
                        labelColor = colorTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        icon = "🔴",
                        value = nbRefusees.toString(),
                        label = "Refusées",
                        subtitle = "demandes",
                        bgColor = Color(0xFFFFDADA),
                        textColor = Color(0xFFA32D2D),
                        surfaceColor = colorSurface,
                        labelColor = colorTextSecondary
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        icon = "🔔",
                        value = notifsNonLues.toString(),
                        label = "Notifications",
                        subtitle = if (notifsNonLues > 0) "non lues" else "à jour",
                        bgColor = Color(0xFFD6E4FF),
                        textColor = Color(0xFF1A56DB),
                        surfaceColor = colorSurface,
                        labelColor = colorTextSecondary,
                        onClick = onNotificationsClick
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (total > 0) {
                    Text(
                        "📈 RÉPARTITION DES DEMANDES",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) Color(0xFF8CCB00) else colorPrimary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = colorSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            BarChartRow(label = "🟡 En attente", value = nbEnAttente, total = total, color = Color(0xFFB78700), labelColor = colorText)
                            Spacer(modifier = Modifier.height(12.dp))
                            BarChartRow(label = "🟢 Validées", value = nbValidees, total = total, color = Color(0xFF1B5E20), labelColor = colorText)
                            Spacer(modifier = Modifier.height(12.dp))
                            BarChartRow(label = "🔴 Refusées", value = nbRefusees, total = total, color = Color(0xFFA32D2D), labelColor = colorText)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                Text(
                    "⚡ ACTIONS RAPIDES",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) Color(0xFF8CCB00) else colorPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                if (isEmploye) {
                    ActionCard(
                        icon = "➕",
                        title = "Nouvelle demande",
                        subtitle = "Demander une archive",
                        color = colorPrimary,
                        surfaceColor = colorSurface,
                        titleColor = colorText,
                        isLarge = true,
                        onClick = onNouvelleDemandeClick
                    )
                } else if (isAdminOrAgent) {
                    ActionCard(
                        icon = "🔍",
                        title = "Scanner un code-barres",
                        subtitle = "Trouvez rapidement une archive",
                        color = colorPrimary,
                        surfaceColor = colorSurface,
                        titleColor = colorText,
                        isLarge = true,
                        onClick = onScanClick
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                ActionCard(
                    icon = "📋",
                    title = "Mes demandes",
                    subtitle = if (isEmploye) "Voir l'historique de vos demandes"
                    else "Voir les demandes à traiter",
                    color = Color(0xFF378ADD),
                    surfaceColor = colorSurface,
                    titleColor = colorText,
                    badgeCount = nbEnAttente,
                    onClick = onMyDemandesClick
                )

                if (isAdmin) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ActionCard(
                        icon = "👥",
                        title = "Liste des utilisateurs",
                        subtitle = "Gérer les comptes du système",
                        color = Color(0xFF9C27B0),
                        surfaceColor = colorSurface,
                        titleColor = colorText,
                        onClick = onUtilisateursClick
                    )
                }

                if (isAdminOrAgent) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ActionCard(
                        icon = "📦",
                        title = "Liste des archives",
                        subtitle = "Consulter toutes les archives",
                        color = Color(0xFFBA7517),
                        surfaceColor = colorSurface,
                        titleColor = colorText,
                        onClick = onArchivesClick
                    )
                }

                if (isAdmin) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ActionCard(
                        icon = "📂",
                        title = "Types d'archive",
                        subtitle = "Gérer les catégories d'archives",
                        color = Color(0xFF00897B),
                        surfaceColor = colorSurface,
                        titleColor = colorText,
                        onClick = onTypesArchiveClick
                    )
                }

                if (isAdmin) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ActionCard(
                        icon = "🗺️",
                        title = "Zones",
                        subtitle = "Gérer les zones d'archivage",
                        color = Color(0xFF5E35B1),
                        surfaceColor = colorSurface,
                        titleColor = colorText,
                        onClick = onZonesClick
                    )
                }

                if (isAdmin) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ActionCard(
                        icon = "📍",
                        title = "Emplacements",
                        subtitle = "Gérer les emplacements physiques",
                        color = Color(0xFFEF6C00),
                        surfaceColor = colorSurface,
                        titleColor = colorText,
                        onClick = onEmplacementsClick
                    )
                }

                if (isAdminOrAgent) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ActionCard(
                        icon = "🔄",
                        title = "Historique mouvements",
                        subtitle = "Voir entrées et sorties des archives",
                        color = Color(0xFFD81B60),
                        surfaceColor = colorSurface,
                        titleColor = colorText,
                        onClick = onMouvementsClick
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                ActionCard(
                    icon = "🔔",
                    title = "Notifications",
                    subtitle = if (notifsNonLues > 0) "$notifsNonLues notification(s) non lue(s)"
                    else "Aucune nouvelle notification",
                    color = Color(0xFF1A56DB),
                    surfaceColor = colorSurface,
                    titleColor = colorText,
                    badgeCount = notifsNonLues,
                    onClick = onNotificationsClick
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    "🔐 SÉCURITÉ",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkMode) Color(0xFF8CCB00) else colorPrimary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = colorSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFF00BCD4).copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("👆", fontSize = 22.sp)
                        }
                        Spacer(modifier = Modifier.size(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Connexion biométrique",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (!biometricAvailable) BiometricHelper.getStatusMessage(context)
                                else if (biometricEnabled) "Activée — Connexion par empreinte"
                                else "Désactivée",
                                fontSize = 11.sp,
                                color = colorTextSecondary
                            )
                        }
                        Switch(
                            checked = biometricEnabled,
                            enabled = biometricAvailable,
                            onCheckedChange = { newValue ->
                                if (newValue) {
                                    val activity = context as? FragmentActivity
                                    if (activity != null) {
                                        BiometricHelper.authentifier(
                                            activity = activity,
                                            title = "🔐 Activer la biométrie",
                                            subtitle = "Touchez le capteur pour confirmer",
                                            onSuccess = {
                                                scope.launch {
                                                    prefsManager.saveBiometricEnabled(true)
                                                    biometricEnabled = true
                                                    snackbarMessage = "✅ Biométrie activée"
                                                }
                                            },
                                            onError = { msg ->
                                                snackbarMessage = "❌ $msg"
                                            }
                                        )
                                    }
                                } else {
                                    scope.launch {
                                        prefsManager.clearCredentials()
                                        biometricEnabled = false
                                        snackbarMessage = "🔓 Biométrie désactivée"
                                    }
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = colorPrimary,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color.Gray
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (demandes.isNotEmpty()) {
                    Text(
                        "🕒 ACTIVITÉ RÉCENTE",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkMode) Color(0xFF8CCB00) else colorPrimary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = colorSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            demandes.take(3).forEachIndexed { index, demande ->
                                ActiviteRecenteItem(demande = demande, textColor = colorText, secondaryColor = colorTextSecondary)
                                if (index < 2 && index < demandes.size - 1) {
                                    HorizontalDivider(
                                        color = if (isDarkMode) Color(0xFF333333) else Color(0xFFEEEEEE),
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                Text(
                    "EL MAZRAA · Poulina Group Holding",
                    fontSize = 11.sp,
                    color = colorTextSecondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        val message = snackbarMessage
        if (message != null) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (message.startsWith("❌")) Color(0xFFE53935) else colorPrimary
                )
            ) {
                Text(
                    text = message,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    icon: String,
    value: String,
    label: String,
    subtitle: String,
    bgColor: Color,
    textColor: Color,
    surfaceColor: Color,
    labelColor: Color,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(bgColor, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = icon, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(label, fontSize = 11.sp, color = labelColor, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text(subtitle, fontSize = 11.sp, color = labelColor)
        }
    }
}

@Composable
private fun BarChartRow(
    label: String,
    value: Int,
    total: Int,
    color: Color,
    labelColor: Color
) {
    val percentage = if (total > 0) value.toFloat() / total else 0f
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = labelColor)
            Text("$value", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(Color(0xFFF0F0F0).copy(alpha = 0.3f), RoundedCornerShape(5.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(percentage)
                    .height(10.dp)
                    .background(color, RoundedCornerShape(5.dp))
            )
        }
    }
}

@Composable
private fun ActiviteRecenteItem(demande: DemandeArchiveDto, textColor: Color, secondaryColor: Color) {
    val (statusIcon, statusColor) = when (demande.statut) {
        "EN_ATTENTE" -> Pair("🟡", Color(0xFFB78700))
        "VALIDEE" -> Pair("🟢", Color(0xFF1B5E20))
        "REFUSEE" -> Pair("🔴", Color(0xFFA32D2D))
        else -> Pair("⚪", Color.Gray)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = statusIcon, fontSize = 18.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Demande #${demande.id}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            if (!demande.description.isNullOrBlank()) {
                Text(demande.description, fontSize = 11.sp, color = secondaryColor, maxLines = 1)
            }
        }
        Text(demande.statut ?: "—", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = statusColor)
    }
}

@Composable
fun ActionCard(
    icon: String,
    title: String,
    subtitle: String,
    color: Color,
    surfaceColor: Color = Color.White,
    titleColor: Color = Color(0xFF212121),
    isLarge: Boolean = false,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isLarge) 24.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Box(
                    modifier = Modifier
                        .size(if (isLarge) 64.dp else 48.dp)
                        .background(color.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = icon, fontSize = if (isLarge) 32.sp else 22.sp)
                }
                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 8.dp, y = (-4).dp)
                            .size(22.dp)
                            .background(Color(0xFFE53935), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.size(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = if (isLarge) 17.sp else 15.sp, fontWeight = FontWeight.Bold, color = titleColor)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, fontSize = 12.sp, color = titleColor.copy(alpha = 0.6f))
            }
            Text("›", fontSize = 24.sp, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

fun formatRole(role: String): String {
    return when (role) {
        "ADMIN" -> "👨‍💼 Administrateur"
        "AGENT_ARCHIVE" -> "📋 Agent d'archive"
        "EMPLOYE" -> "👷 Employé"
        else -> role
    }
}

fun getInitiales(nom: String): String {
    if (nom.isBlank()) return "?"
    val parts = nom.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}