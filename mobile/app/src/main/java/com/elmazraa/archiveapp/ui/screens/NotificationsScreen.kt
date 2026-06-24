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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.elmazraa.archiveapp.data.model.Notification

@Composable
fun NotificationsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current

    // ✅ STABILISATION DU VIEWMODEL — Évite la boucle de recomposition
    val factory = remember {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return NotificationsViewModel(context) as T
            }
        }
    }
    val viewModel: NotificationsViewModel = viewModel(factory = factory)

    val notifications by viewModel.notifications.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.chargerNotifications()
    }

    val colorPrimary = Color(0xFF2E7D32)
    val colorAccent = Color(0xFF8CCB00)
    val colorBackground = Color(0xFFF5F5F5)

    val nbNonLues = notifications.count { !it.lu }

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
                        text = "🔔 Notifications",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when {
                            isLoading -> "Chargement..."
                            nbNonLues > 0 -> "$nbNonLues non lue(s) sur ${notifications.size}"
                            notifications.isNotEmpty() -> "${notifications.size} notification(s)"
                            else -> "Aucune notification"
                        },
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // 🔔 Liste
        if (isLoading && notifications.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = colorPrimary)
            }
        } else if (notifications.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "🔔", fontSize = 60.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Aucune notification",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF212121)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Vous êtes à jour ! ✨",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications) { notification ->
                    NotificationCard(
                        notification = notification,
                        colorPrimary = colorPrimary,
                        onClick = {
                            if (!notification.lu && notification.id != null) {
                                viewModel.marquerCommeLue(notification.id)
                            }
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

/**
 * 🎴 Carte d'une notification
 */
@Composable
private fun NotificationCard(
    notification: Notification,
    colorPrimary: Color,
    onClick: () -> Unit
) {
    // Détecter type selon le message
    val (icon, iconBg) = detectIcon(notification.message)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (!notification.lu) Color(0xFFF0F8FF) else Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (!notification.lu) 3.dp else 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Icône
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(iconBg, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Contenu
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!notification.lu) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFF1A56DB), RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "NOUVELLE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A56DB)
                        )
                    } else {
                        Text(
                            text = "Lue",
                            fontSize = 9.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = notification.message,
                    fontSize = 13.sp,
                    fontWeight = if (!notification.lu) FontWeight.Bold else FontWeight.Medium,
                    color = Color(0xFF212121),
                    lineHeight = 18.sp
                )

                if (notification.dateNotification != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "📅 ${formatDateNotif(notification.dateNotification)}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

/**
 * 🎨 Détecter l'icône et la couleur selon le message
 */
private fun detectIcon(message: String): Pair<String, Color> {
    return when {
        message.contains("validée", ignoreCase = true) ||
                message.contains("validee", ignoreCase = true) ||
                message.contains("approuvée", ignoreCase = true) ->
            Pair("✅", Color(0xFFD3F0D5))

        message.contains("refusée", ignoreCase = true) ||
                message.contains("refusee", ignoreCase = true) ||
                message.contains("rejet", ignoreCase = true) ->
            Pair("❌", Color(0xFFFFDADA))

        message.contains("attente", ignoreCase = true) ||
                message.contains("nouvelle", ignoreCase = true) ->
            Pair("⏳", Color(0xFFFFF3CC))

        message.contains("retour", ignoreCase = true) ->
            Pair("🔄", Color(0xFFD6E4FF))

        else -> Pair("🔔", Color(0xFFE3F2FD))
    }
}

/**
 * 📅 Formater une date ISO en "dd/MM/yyyy"
 */
private fun formatDateNotif(isoDate: String?): String {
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