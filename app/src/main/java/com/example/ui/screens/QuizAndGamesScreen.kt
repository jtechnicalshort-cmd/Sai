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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.QuizQuestionEntity
import com.example.data.local.entity.UserAccountEntity
import com.example.data.preferences.AppLanguage
import com.example.ui.components.tr
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun QuizAndGamesScreen(
    questions: List<QuizQuestionEntity>,
    leaderboardUsers: List<UserAccountEntity>,
    achievements: List<AchievementEntity>,
    language: AppLanguage,
    initialCategory: String = "All",
    initialTab: Int = 0,
    onQuizCompleted: (correct: Int, total: Int) -> Unit,
    onGameXpEarned: (points: Int, gameName: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val tabs = listOf(
        tr(language, "MCQ Quiz", "MCQ क्विज़"),
        tr(language, "Timed Test", "टाइम्ड टेस्ट"),
        tr(language, "Kids Games", "बच्चों के खेल"),
        tr(language, "Ranks", "लीडरबोर्ड")
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, maxLines = 1) },
                        modifier = Modifier.testTag("quiz_tab_$index")
                    )
                }
            }

            when (selectedTab) {
                0 -> InteractiveQuizRunner(
                    questions = questions,
                    language = language,
                    initialCategory = initialCategory,
                    isTimed = false,
                    onQuizCompleted = onQuizCompleted
                )
                1 -> InteractiveQuizRunner(
                    questions = questions,
                    language = language,
                    initialCategory = initialCategory,
                    isTimed = true,
                    onQuizCompleted = onQuizCompleted
                )
                2 -> KidsEducationalGamesView(
                    language = language,
                    onGameXpEarned = onGameXpEarned
                )
                else -> LeaderboardAndBadgesView(
                    users = leaderboardUsers,
                    achievements = achievements,
                    language = language
                )
            }
        }
    }
}

@Composable
private fun InteractiveQuizRunner(
    questions: List<QuizQuestionEntity>,
    language: AppLanguage,
    initialCategory: String,
    isTimed: Boolean,
    onQuizCompleted: (Int, Int) -> Unit
) {
    val categories = remember(questions) {
        listOf("All") + questions.map { it.category }.distinct()
    }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    val activeQuestions = remember(questions, selectedCategory) {
        val list = if (selectedCategory == "All") questions else questions.filter { it.category == selectedCategory }
        list.ifEmpty { questions }
    }

    var currentIndex by remember(selectedCategory, isTimed) { mutableIntStateOf(0) }
    var selectedOption by remember(selectedCategory, isTimed, currentIndex) { mutableStateOf<Int?>(null) }
    var score by remember(selectedCategory, isTimed) { mutableIntStateOf(0) }
    var isFinished by remember(selectedCategory, isTimed) { mutableStateOf(false) }
    var secondsLeft by remember(selectedCategory, isTimed) { mutableIntStateOf(if (isTimed) 90 else 0) }

    LaunchedEffect(isTimed, isFinished, selectedCategory) {
        if (isTimed && !isFinished) {
            while (secondsLeft > 0 && !isFinished) {
                delay(1000L)
                secondsLeft -= 1
            }
            if (secondsLeft == 0 && !isFinished) {
                isFinished = true
                onQuizCompleted(score, activeQuestions.size)
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        if (activeQuestions.isEmpty()) {
            item {
                Text(tr(language, "No questions available.", "कोई प्रश्न उपलब्ध नहीं है।"))
            }
            return@LazyColumn
        }

        if (isFinished) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = "Quiz complete",
                            tint = WarningAmber,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = tr(language, "Quiz Completed!", "क्विज़ पूर्ण हुआ!"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${tr(language, "Your Score", "आपका स्कोर")}: $score / ${activeQuestions.size}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "+${(score * 20).coerceAtLeast(10)} XP ${tr(language, "Added to Profile", "प्रोफ़ाइल में जोड़ा गया")}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SuccessGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                        Button(
                            onClick = {
                                currentIndex = 0
                                score = 0
                                selectedOption = null
                                secondsLeft = if (isTimed) 90 else 0
                                isFinished = false
                            },
                            modifier = Modifier.testTag("quiz_restart_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(tr(language, "Try Again", "फिर से प्रयास करें"))
                        }
                    }
                }
            }
        } else {
            val q = activeQuestions[currentIndex.coerceIn(0, activeQuestions.lastIndex)]
            val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${tr(language, "Question", "प्रश्न")} ${currentIndex + 1} / ${activeQuestions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (isTimed) {
                        Surface(
                            color = if (secondsLeft <= 15) ErrorRed.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${secondsLeft}s",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / activeQuestions.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${q.category} • ${q.subject}",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            if (q.isPreviousYear && q.examYear.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = q.examYear,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (language == AppLanguage.HI) q.questionHi else q.question,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        options.forEachIndexed { idx, opt ->
                            val isSelected = selectedOption == idx
                            val isCorrect = idx == q.correctIndex
                            val answered = selectedOption != null

                            val containerColor = when {
                                !answered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                isCorrect -> SuccessGreen.copy(alpha = 0.18f)
                                isSelected -> ErrorRed.copy(alpha = 0.18f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = containerColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !answered) {
                                        selectedOption = idx
                                        if (idx == q.correctIndex) score += 1
                                    }
                                    .testTag("quiz_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${'A' + idx}. $opt",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected || (answered && isCorrect)) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (answered && isCorrect) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = SuccessGreen)
                                    }
                                }
                            }
                        }

                        if (selectedOption != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${tr(language, "Explanation", "व्याख्या")}: ${q.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    if (currentIndex < activeQuestions.lastIndex) {
                                        currentIndex += 1
                                        selectedOption = null
                                    } else {
                                        isFinished = true
                                        onQuizCompleted(score, activeQuestions.size)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_next_button")
                            ) {
                                Text(
                                    if (currentIndex < activeQuestions.lastIndex)
                                        tr(language, "Next Question", "अगला प्रश्न")
                                    else
                                        tr(language, "Finish & Claim XP", "समाप्त करें और XP पाएँ")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KidsEducationalGamesView(
    language: AppLanguage,
    onGameXpEarned: (Int, String) -> Unit
) {
    // Game 1: Math Rocket Sprint
    var mathPlaying by remember { mutableStateOf(false) }
    var mathScore by remember { mutableIntStateOf(0) }
    var mathStreak by remember { mutableIntStateOf(0) }
    var mathTime by remember { mutableIntStateOf(25) }
    var numA by remember { mutableIntStateOf(4) }
    var numB by remember { mutableIntStateOf(5) }
    var mathOptions by remember { mutableStateOf(listOf(8, 9, 10, 12)) }

    fun nextMathRound() {
        val a = Random.nextInt(2, 16)
        val b = Random.nextInt(2, 15)
        val ans = a + b
        val distractors = setOf(ans + 1, ans - 1, ans + 2, ans + 3, (ans - 2).coerceAtLeast(1))
            .filter { it != ans }
            .take(3)
        numA = a
        numB = b
        mathOptions = (listOf(ans) + distractors).shuffled()
    }

    LaunchedEffect(mathPlaying) {
        if (mathPlaying) {
            while (mathTime > 0 && mathPlaying) {
                delay(1000L)
                mathTime -= 1
            }
            if (mathTime == 0 && mathPlaying) {
                mathPlaying = false
                if (mathScore > 0) onGameXpEarned(mathScore * 5, "Math Rocket Sprint")
            }
        }
    }

    // Game 2: Bilingual Word Match
    val wordPairs = remember {
        listOf(
            "Book" to "किताब",
            "Sun" to "सूरज",
            "Water" to "पानी",
            "School" to "विद्यालय",
            "Knowledge" to "ज्ञान"
        )
    }
    var wordIndex by remember { mutableIntStateOf(0) }
    var wordFeedback by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Image(
                painter = painterResource(id = R.drawable.img_kids_games_banner),
                contentDescription = "Kids learning games banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(20.dp))
            )
        }

        // Game 1 Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.RocketLaunch, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = tr(language, "Math Rocket Sprint", "मैथ रॉकेट स्प्रिंट"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = tr(
                            language,
                            "Solve quick addition puzzles before the 25s countdown ends!",
                            "25 सेकंड में तेज़ी से जोड़ के सवाल हल करें!"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (!mathPlaying) {
                        Button(
                            onClick = {
                                mathScore = 0
                                mathStreak = 0
                                mathTime = 25
                                nextMathRound()
                                mathPlaying = true
                            },
                            modifier = Modifier.testTag("start_math_rocket_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.size(6.dp))
                            Text(tr(language, "Launch Rocket", "गेम शुरू करें"))
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Score: $mathScore • Streak: ${mathStreak}x", fontWeight = FontWeight.Bold)
                            Text("⏱ ${mathTime}s", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "$numA + $numB = ?",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            mathOptions.forEach { opt ->
                                OutlinedButton(
                                    onClick = {
                                        if (opt == numA + numB) {
                                            mathStreak += 1
                                            mathScore += 1 + (mathStreak / 3)
                                        } else {
                                            mathStreak = 0
                                        }
                                        nextMathRound()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("$opt", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Game 2 Card
        item {
            val currentPair = wordPairs[wordIndex % wordPairs.size]
            val hindiChoices = remember(wordIndex) {
                val others = wordPairs.map { it.second }.filter { it != currentPair.second }.shuffled().take(2)
                (listOf(currentPair.second) + others).shuffled()
            }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text(
                            text = tr(language, "Bilingual Word Match (EN ↔ हिंदी)", "शब्द मिलान खेल (EN ↔ हिंदी)"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = tr(
                            language,
                            "Match the English word \"${currentPair.first}\" to its Hindi meaning:",
                            "अंग्रेज़ी शब्द \"${currentPair.first}\" का सही हिंदी अर्थ चुनें:"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        hindiChoices.forEach { choice ->
                            Button(
                                onClick = {
                                    if (choice == currentPair.second) {
                                        wordFeedback = tr(language, "Correct! +10 XP", "सही उत्तर! +10 XP")
                                        onGameXpEarned(10, "Word Match")
                                        wordIndex += 1
                                    } else {
                                        wordFeedback = tr(language, "Try again!", "फिर प्रयास करें!")
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(choice)
                            }
                        }
                    }
                    wordFeedback?.let { fb ->
                        Text(
                            text = fb,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (fb.contains("10")) SuccessGreen else ErrorRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardAndBadgesView(
    users: List<UserAccountEntity>,
    achievements: List<AchievementEntity>,
    language: AppLanguage
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = tr(language, "Top Learners Leaderboard", "शीर्ष विद्यार्थी लीडरबोर्ड"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(users.sortedByDescending { it.points }.mapIndexed { index, user -> index to user }) { (rank, user) ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (user.isCurrentUser) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                when (rank) {
                                    0 -> WarningAmber
                                    1 -> Color(0xFF94A3B8)
                                    2 -> Color(0xFFB45309)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${rank + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (rank < 3) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.name + if (user.isCurrentUser) " (You)" else "",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${user.targetClass} • ${user.quizzesCompleted} quizzes",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${user.points} XP",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text(
                text = tr(language, "Achievements & Badges", "उपलब्धियाँ और बैज"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(achievements, key = { it.id }) { badge ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (badge.isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                tonalElevation = if (badge.isUnlocked) 2.dp else 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (badge.isUnlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                        contentDescription = badge.title,
                        tint = if (badge.isUnlocked) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(30.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (language == AppLanguage.HI) badge.titleHi else badge.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = badge.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${badge.requiredPoints} XP",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (badge.isUnlocked) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
