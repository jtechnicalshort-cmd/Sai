package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.QuizQuestionEntity
import com.example.data.local.entity.StudyNoteEntity
import com.example.data.preferences.AppLanguage
import com.example.ui.components.tr
import com.example.ui.theme.DeepRoyalBlue
import com.example.ui.theme.RoyalViolet

private data class ExamTrack(
    val code: String,
    val titleEn: String,
    val titleHi: String,
    val syllabusFocus: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun CompetitiveExamsScreen(
    notes: List<StudyNoteEntity>,
    questions: List<QuizQuestionEntity>,
    language: AppLanguage,
    onStartExamMock: (String) -> Unit,
    onOpenExamStudyNotes: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val examTracks = remember {
        listOf(
            ExamTrack("UPSC", "UPSC Civil Services", "यूपीएससी सिविल सेवा", "Polity, History, Economy, Geography, Ethics & Prelims PYQs", Icons.Filled.Gavel, Color(0xFF2563EB)),
            ExamTrack("SSC", "SSC CGL / CHSL", "एसएससी सीजीएल / सीएचएसएल", "Quant Shortcuts, Reasoning, English & General Awareness", Icons.Filled.WorkOutline, Color(0xFF7C3AED)),
            ExamTrack("Railway", "Railway RRB NTPC / Group D", "रेलवे आरआरबी एनटीपीसी", "General Science Capsule, Maths, Current Affairs & PYQs", Icons.Filled.Train, Color(0xFF0891B2)),
            ExamTrack("Banking", "Banking IBPS / SBI PO", "बैंकिंग आईबीपीएस / एसबीआई", "Monetary Policy, Data Interpretation, Puzzles & Banking Awareness", Icons.Filled.AccountBalance, Color(0xFF059669)),
            ExamTrack("NEET", "NEET UG Medical", "नीट यूजी मेडिकल", "NCERT Biology, Organic Chemistry, Physics Concepts & PYQs", Icons.Filled.Biotech, Color(0xFFDB2777)),
            ExamTrack("JEE", "JEE Main & Advanced", "जेईई मेन और एडवांस्ड", "Mechanics, Electrostatics, Calculus, Physical & Organic Chemistry", Icons.Filled.Calculate, Color(0xFFD97706))
        )
    }

    var expandedExam by remember { mutableStateOf("UPSC") }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(DeepRoyalBlue, RoyalViolet)))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = tr(language, "Competitive Exams Arena", "प्रतियोगी परीक्षा केंद्र"),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tr(
                                    language,
                                    "Dedicated practice questions, previous year papers (PYQs), and timed mocks for UPSC, SSC, Railway, Banking, NEET & JEE.",
                                    "UPSC, SSC, रेलवे, बैंकिंग, NEET और JEE के लिए अभ्यास प्रश्न, पिछले वर्षों के प्रश्नपत्र और मॉक टेस्ट।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            items(examTracks, key = { it.code }) { track ->
                val examNotes = notes.filter { it.classLevel == track.code }
                val examQuestions = questions.filter { it.category == track.code }
                val isExpanded = expandedExam == track.code

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedExam = if (isExpanded) "" else track.code }
                        .testTag("exam_card_${track.code}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(track.accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(track.icon, contentDescription = track.code, tint = track.accent)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(language, track.titleEn, track.titleHi),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${examNotes.size} Notes • ${examQuestions.size} PYQs & Mocks",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = track.accent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Text(
                            text = track.syllabusFocus,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (isExpanded && examQuestions.isNotEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Quiz,
                                            contentDescription = null,
                                            tint = track.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = tr(language, "Sample Previous Year Paper Question:", "सैंपल पिछले वर्ष का प्रश्न:"),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    val sample = examQuestions.first()
                                    Text(
                                        text = if (language == AppLanguage.HI) sample.questionHi else sample.question,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    if (sample.examYear.isNotBlank()) {
                                        Text(
                                            text = sample.examYear,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onOpenExamStudyNotes(track.code) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(tr(language, "Notes & PYQs", "नोट्स देखें"))
                            }
                            Button(
                                onClick = { onStartExamMock(track.code) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("start_mock_${track.code}")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(tr(language, "Mock Test", "मॉक टेस्ट"))
                            }
                        }
                    }
                }
            }
        }
    }
}
