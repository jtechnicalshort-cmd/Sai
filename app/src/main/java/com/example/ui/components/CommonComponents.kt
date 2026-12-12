package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.UserAccountEntity
import com.example.data.preferences.AppLanguage
import com.example.ui.navigation.SaksharDestination
import com.example.ui.theme.DeepRoyalBlue
import com.example.ui.theme.RoyalViolet

fun tr(lang: AppLanguage, en: String, hi: String): String =
    if (lang == AppLanguage.HI) hi else en

@Composable
fun AiSetupNoticeBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "AI setup notice",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 2.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tr(
                        language,
                        "Offline Sample Mode Active",
                        "ऑफ़लाइन सैंपल मोड सक्रिय है"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tr(
                        language,
                        "Live AI Tutor is currently offline. Responses below are local educational sample explanations.",
                        "लाइव AI गुरु अभी ऑफ़लाइन है। नीचे दिए उत्तर स्थानीय सैंपल उदाहरण हैं।"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
fun StatMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 3.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SaksharDrawerContent(
    currentRoute: String,
    currentUser: UserAccountEntity?,
    language: AppLanguage,
    darkModeOverride: Boolean?,
    onSelectDestination: (SaksharDestination) -> Unit,
    onToggleLanguage: () -> Unit,
    onSetDarkMode: (Boolean?) -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(304.dp)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DeepRoyalBlue, RoyalViolet)
                        )
                    )
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sakshar_logo),
                            contentDescription = "SAKSHAR AI logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Column {
                            Text(
                                text = "SAKSHAR AI",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Learn Anything, Anytime.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentUser?.name ?: tr(language, "Guest Student", "अतिथि छात्र"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (currentUser != null) "${currentUser.targetClass} • ${currentUser.points} XP" else tr(language, "Tap Account to Sign In", "लॉगिन के लिए खाता खोलें"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            SaksharDestination.entries.forEach { dest ->
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = dest.label(language),
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    selected = currentRoute == dest.route,
                    onClick = { onSelectDestination(dest) },
                    icon = { Icon(dest.icon, contentDescription = dest.labelEn) },
                    modifier = Modifier
                        .padding(NavigationDrawerItemDefaults.ItemPadding)
                        .testTag("drawer_item_${dest.route}")
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp))

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = tr(language, "Language & Theme", "भाषा और थीम"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FilterChip(
                    selected = language == AppLanguage.HI,
                    onClick = onToggleLanguage,
                    label = {
                        Text(
                            if (language == AppLanguage.HI) "भाषा: हिंदी (Switch to EN)"
                            else "Language: English (हिंदी)"
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Translate,
                            contentDescription = "Toggle language",
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.testTag("drawer_language_toggle")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = darkModeOverride == null,
                        onClick = { onSetDarkMode(null) },
                        label = { Text(tr(language, "Auto", "ऑटो")) },
                        leadingIcon = {
                            Icon(Icons.Filled.BrightnessAuto, contentDescription = "Auto theme", modifier = Modifier.size(16.dp))
                        }
                    )
                    FilterChip(
                        selected = darkModeOverride == false,
                        onClick = { onSetDarkMode(false) },
                        label = { Text(tr(language, "Light", "लाइट")) },
                        leadingIcon = {
                            Icon(Icons.Filled.LightMode, contentDescription = "Light theme", modifier = Modifier.size(16.dp))
                        }
                    )
                    FilterChip(
                        selected = darkModeOverride == true,
                        onClick = { onSetDarkMode(true) },
                        label = { Text(tr(language, "Dark", "डार्क")) },
                        leadingIcon = {
                            Icon(Icons.Filled.DarkMode, contentDescription = "Dark theme", modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("drawer_dark_mode_chip")
                    )
                }
            }
        }
    }
}
