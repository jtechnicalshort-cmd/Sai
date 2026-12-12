package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.StudyNoteEntity
import com.example.data.local.entity.UserAccountEntity
import com.example.data.preferences.AppLanguage
import com.example.data.seed.SampleSeedData
import com.example.ui.components.StatMetricCard
import com.example.ui.components.tr
import com.example.ui.navigation.SaksharDestination
import com.example.ui.theme.DeepRoyalBlue
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun DashboardScreen(
    currentUser: UserAccountEntity?,
    language: AppLanguage,
    selectedClassLevel: String,
    notes: List<StudyNoteEntity>,
    achievements: List<AchievementEntity>,
    onSelectClassLevel: (String) -> Unit,
    onNavigate: (SaksharDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val completedCount = notes.count { it.isCompleted }
    val unlockedBadges = achievements.count { it.isUnlocked }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(224.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_banner),
                            contentDescription = "SAKSHAR AI educational hero illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            DeepRoyalBlue.copy(alpha = 0.55f),
                                            RoyalViolet.copy(alpha = 0.86f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.20f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = tr(
                                            language,
                                            "Namaste, ${currentUser?.name?.substringBefore(" ") ?: "Learner"}",
                                            "नमस्ते, ${currentUser?.name?.substringBefore(" ") ?: "छात्र"}"
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                Surface(
                                    color = WarningAmber.copy(alpha = 0.92f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = "${currentUser?.streakDays ?: 1}d 🔥",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF1F2937),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_sakshar_logo),
                                    contentDescription = "SAKSHAR AI brand logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "SAKSHAR AI",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = tr(
                                            language,
                                            "Learn Anything, Anytime. Class 1 to Graduation & Competitive Exams.",
                                            "कभी भी, कुछ भी सीखें। कक्षा 1 से स्नातक व प्रतियोगी परीक्षाएँ।"
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.92f),
                                        maxLines = 2
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onNavigate(SaksharDestination.AiChat) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = DeepRoyalBlue
                                    ),
                                    modifier = Modifier.testTag("hero_ask_ai_button")
                                ) {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.size(6.dp))
                                    Text(tr(language, "Ask AI Tutor", "AI से पूछें"))
                                }
                                OutlinedButton(
                                    onClick = { onNavigate(SaksharDestination.QuizGames) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier.testTag("hero_daily_quiz_button")
                                ) {
                                    Text(tr(language, "Daily Quiz", "दैनिक क्विज़"))
                                }
                            }
                        }
                    }
                }
            }

            // Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricCard(
                        title = tr(language, "XP Points", "XP अंक"),
                        value = "${currentUser?.points ?: 0}",
                        icon = Icons.Filled.Bolt,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        title = tr(language, "Notes Read", "नोट्स पूर्ण"),
                        value = "$completedCount/${notes.size}",
                        icon = Icons.Filled.CheckCircle,
                        accentColor = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        title = tr(language, "Badges", "बैज"),
                        value = "$unlockedBadges/${achievements.size}",
                        icon = Icons.Filled.EmojiEvents,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Class Level Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tr(language, "Your Active Learning Level", "आपका सक्रिय कक्षा स्तर"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SampleSeedData.allClassLevels) { level ->
                            FilterChip(
                                selected = selectedClassLevel == level,
                                onClick = { onSelectClassLevel(level) },
                                label = { Text(level) },
                                modifier = Modifier.testTag("class_chip_$level")
                            )
                        }
                    }
                }
            }

            // Core Platform Hubs (2x2)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr(language, "Explore Learning Hubs", "लर्निंग हब देखें"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HubActionCard(
                            title = tr(language, "Study Notes & PDFs", "अध्ययन नोट्स और PDF"),
                            subtitle = tr(language, "Class 1–12 & Grad", "कक्षा 1–12 व स्नातक"),
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            tint = MaterialTheme.colorScheme.primary,
                            onClick = { onNavigate(SaksharDestination.StudyMaterial) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hub_study_card")
                        )
                        HubActionCard(
                            title = tr(language, "Competitive Exams", "प्रतियोगी परीक्षाएँ"),
                            subtitle = "UPSC • SSC • NEET • JEE",
                            icon = Icons.Filled.MilitaryTech,
                            tint = MaterialTheme.colorScheme.secondary,
                            onClick = { onNavigate(SaksharDestination.CompetitiveExams) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hub_exams_card")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HubActionCard(
                            title = tr(language, "Quiz & Leaderboard", "क्विज़ और लीडरबोर्ड"),
                            subtitle = tr(language, "Timed mocks & XP", "टाइम्ड टेस्ट और XP"),
                            icon = Icons.Filled.EmojiEvents,
                            tint = WarningAmber,
                            onClick = { onNavigate(SaksharDestination.QuizGames) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hub_quiz_card")
                        )
                        HubActionCard(
                            title = tr(language, "Bookmarks & Progress", "बुकमार्क और प्रगति"),
                            subtitle = tr(language, "Saved & badges", "सहेजे गए नोट्स"),
                            icon = Icons.Filled.Bookmark,
                            tint = MaterialTheme.colorScheme.tertiary,
                            onClick = { onNavigate(SaksharDestination.Bookmarks) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hub_bookmarks_card")
                        )
                    }
                }
            }

            // Kids Games Spotlight Banner
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(SaksharDestination.QuizGames) }
                        .testTag("kids_games_spotlight"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_kids_games_banner),
                            contentDescription = "Kids educational games illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp, 76.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Filled.SportsEsports,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tr(language, "Kids Educational Games", "बच्चों के शैक्षिक खेल"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = tr(
                                    language,
                                    "Play Math Rocket Sprint & Hindi-English Word Match to earn bonus XP!",
                                    "बोनस XP पाने के लिए मैथ रॉकेट स्प्रिंट और शब्द मिलान खेलें!"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open games",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Featured Notes Preview
            item {
                Text(
                    text = tr(language, "Recommended for $selectedClassLevel", "$selectedClassLevel के लिए अनुशंसित"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            val featured = notes.filter { it.classLevel == selectedClassLevel }.ifEmpty { notes.take(3) }.take(3)
            items(featured, key = { it.id }) { note ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(SaksharDestination.StudyMaterial) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${note.classLevel} • ${note.subject}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            if (note.isCompleted) {
                                Text(
                                    text = tr(language, "Completed", "पूर्ण"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = if (language == AppLanguage.HI) note.titleHi else note.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = note.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HubActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = tint)
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
