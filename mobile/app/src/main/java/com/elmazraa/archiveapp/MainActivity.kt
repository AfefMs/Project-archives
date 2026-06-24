package com.elmazraa.archiveapp

import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import com.elmazraa.archiveapp.data.api.RetrofitClient
import com.elmazraa.archiveapp.data.local.PreferencesManager
import com.elmazraa.archiveapp.data.model.CodeBarre
import com.elmazraa.archiveapp.ui.screens.ArchiveDetailsScreen
import com.elmazraa.archiveapp.ui.screens.ArchivesListScreen
import com.elmazraa.archiveapp.ui.screens.DashboardScreen
import com.elmazraa.archiveapp.ui.screens.EmplacementListScreen
import com.elmazraa.archiveapp.ui.screens.LoginScreen
import com.elmazraa.archiveapp.ui.screens.MesDemandesScreen
import com.elmazraa.archiveapp.ui.screens.MouvementListScreen
import com.elmazraa.archiveapp.ui.screens.NotificationsScreen
import com.elmazraa.archiveapp.ui.screens.ScannerScreen
import com.elmazraa.archiveapp.ui.screens.TypeArchiveListScreen
import com.elmazraa.archiveapp.ui.screens.UtilisateursScreen
import com.elmazraa.archiveapp.ui.screens.ZoneListScreen
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Initialiser RetrofitClient AVANT setContent
        RetrofitClient.init(this)

        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                AppNavigation()
            }
        }
    }
}

sealed class Screen {
    object Loading : Screen()
    object Login : Screen()
    object Dashboard : Screen()
    object Scanner : Screen()
    data class MesDemandes(val autoOpenDialog: Boolean = false) : Screen()
    object Notifications : Screen()
    object Utilisateurs : Screen()
    object Archives : Screen()
    object TypesArchive : Screen()
    object Zones : Screen()
    object Emplacements : Screen()
    object Mouvements : Screen()
    data class ArchiveDetails(val codeBarre: CodeBarre) : Screen()
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val prefsManager = remember { PreferencesManager(context) }
    val scope = rememberCoroutineScope()

    var currentScreen: Screen by remember { mutableStateOf(Screen.Loading) }
    var userRole by remember { mutableStateOf("") }
    var isDarkMode by remember { mutableStateOf(false) }

    // 🔍 DEBUG : log chaque changement d'écran
    LaunchedEffect(currentScreen) {
        Log.d("LOGOUT", "🔄 RECOMPOSITION - currentScreen = ${currentScreen::class.simpleName}")
    }

    // ✅ Chargement initial UNIQUEMENT au démarrage de l'app
    LaunchedEffect(Unit) {
        Log.d("LOGOUT", "🔍 LaunchedEffect(Unit) - DÉMARRAGE")
        isDarkMode = prefsManager.getDarkMode()
        val token = prefsManager.getToken()
        val role = prefsManager.getUserRole()

        Log.d("LOGOUT", "🔍 token=${token?.take(20)}, role=$role")

        if (!token.isNullOrBlank() && !role.isNullOrBlank()) {
            userRole = role
            currentScreen = Screen.Dashboard
            Log.d("LOGOUT", "🔍 → Dashboard")
        } else {
            currentScreen = Screen.Login
            Log.d("LOGOUT", "🔍 → Login")
        }
    }

    val toggleDarkMode = {
        scope.launch {
            isDarkMode = !isDarkMode
            prefsManager.saveDarkMode(isDarkMode)
        }
        Unit
    }

    // ✅ Déconnexion : redémarrage complet de l'activité (garanti de fonctionner)
    val forceLogout: () -> Unit = {
        Log.d("LOGOUT", "🚪 forceLogout APPELÉ")
        scope.launch {
            Log.d("LOGOUT", "🧹 clearAll en cours...")
            prefsManager.clearAll()
            Log.d("LOGOUT", "✅ Token effacé")

            // ✅ Redémarrer complètement l'activité
            val activity = context as? android.app.Activity
            if (activity != null) {
                Log.d("LOGOUT", "🔄 Redémarrage de l'activité...")
                val intent = activity.intent
                activity.finish()
                activity.startActivity(intent)
                activity.overridePendingTransition(0, 0)
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        // ✅ Simple when sans AnimatedContent
        when (val screen = currentScreen) {

            is Screen.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF5F5F5)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF2E7D32))
                }
            }

            is Screen.Login -> {
                LoginScreen(
                    onLoginSuccess = {
                        scope.launch {
                            userRole = prefsManager.getUserRole() ?: ""
                            currentScreen = Screen.Dashboard
                        }
                    }
                )
            }

            is Screen.Dashboard -> {
                DashboardScreen(
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = { toggleDarkMode() },
                    onLogout = forceLogout,
                    onScanClick = { currentScreen = Screen.Scanner },
                    onMyDemandesClick = { currentScreen = Screen.MesDemandes(autoOpenDialog = false) },
                    onArchivesClick = { currentScreen = Screen.Archives },
                    onNouvelleDemandeClick = { currentScreen = Screen.MesDemandes(autoOpenDialog = true) },
                    onNotificationsClick = { currentScreen = Screen.Notifications },
                    onUtilisateursClick = { currentScreen = Screen.Utilisateurs },
                    onTypesArchiveClick = { currentScreen = Screen.TypesArchive },
                    onZonesClick = { currentScreen = Screen.Zones },
                    onEmplacementsClick = { currentScreen = Screen.Emplacements },
                    onMouvementsClick = { currentScreen = Screen.Mouvements }
                )
            }

            is Screen.Scanner -> {
                ScannerScreen(
                    onBack = { currentScreen = Screen.Dashboard },
                    onArchiveFound = { codeBarre ->
                        currentScreen = Screen.ArchiveDetails(codeBarre)
                    }
                )
            }

            is Screen.MesDemandes -> {
                MesDemandesScreen(
                    userRole = userRole,
                    autoOpenDialog = screen.autoOpenDialog,
                    onBack = { currentScreen = Screen.Dashboard }
                )
            }

            is Screen.Notifications -> {
                NotificationsScreen(
                    onBack = { currentScreen = Screen.Dashboard }
                )
            }

            is Screen.Utilisateurs -> {
                UtilisateursScreen(
                    onBack = { currentScreen = Screen.Dashboard }
                )
            }

            is Screen.Archives -> {
                ArchivesListScreen(
                    userRole = userRole,
                    onBack = { currentScreen = Screen.Dashboard }
                )
            }

            is Screen.TypesArchive -> {
                TypeArchiveListScreen(
                    userRole = userRole,
                    onBack = { currentScreen = Screen.Dashboard }
                )
            }

            is Screen.Zones -> {
                ZoneListScreen(
                    userRole = userRole,
                    onBack = { currentScreen = Screen.Dashboard }
                )
            }

            is Screen.Emplacements -> {
                EmplacementListScreen(
                    userRole = userRole,
                    onBack = { currentScreen = Screen.Dashboard }
                )
            }

            is Screen.Mouvements -> {
                MouvementListScreen(
                    onBack = { currentScreen = Screen.Dashboard }
                )
            }

            is Screen.ArchiveDetails -> {
                ArchiveDetailsScreen(
                    codeBarre = screen.codeBarre,
                    userRole = userRole,
                    onBack = { currentScreen = Screen.Dashboard },
                    onScanAgain = { currentScreen = Screen.Scanner }
                )
            }
        }
    }
}