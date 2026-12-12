package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.QuizQuestionEntity
import com.example.data.local.entity.StudyNoteEntity
import com.example.data.local.entity.UserAccountEntity
import com.example.data.preferences.AppLanguage
import com.example.data.seed.SampleSeedData
import com.example.ui.components.tr
import com.example.util.PdfHelper

@Composable
fun AdminDashboardScreen(
    notes: List<StudyNoteEntity>,
    questions: List<QuizQuestionEntity>,
    users: List<UserAccountEntity>,
    language: AppLanguage,
    onSaveNote: (StudyNoteEntity) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onAddQuizQuestion: (QuizQuestionEntity) -> Unit,
    onDeleteQuizQuestion: (Long) -> Unit,
    onToggleUserRole: (UserAccountEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingNote by remember { mutableStateOf<StudyNoteEntity?>(null) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showQuizDialog by remember { mutableStateOf(false) }

    var pendingAttachedPdfName by remember { mutableStateOf<String?>(null) }
    var pendingAttachedPdfUri by remember { mutableStateOf<String?>(null) }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            pendingAttachedPdfName = PdfHelper.getFileName(context, uri)
            pendingAttachedPdfUri = uri.toString()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            editingNote = null
                            pendingAttachedPdfName = null
                            pendingAttachedPdfUri = null
                            showNoteDialog = true
                        } else {
                            showQuizDialog = true
                        }
                    },
                    modifier = Modifier.testTag("admin_fab_add")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add content")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = tr(language, "Admin Content & User Manager", "एडमिन कंटेंट व यूज़र प्रबंधन"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${notes.size} Notes • ${questions.size} Quizzes • ${users.size} Accounts",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(tr(language, "Notes & PDFs", "नोट्स")) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(tr(language, "Quizzes", "क्विज़")) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text(tr(language, "Users & Classes", "यूज़र")) }
                    )
                }

                when (selectedTab) {
                    0 -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(notes, key = { it.id }) { note ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = note.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${note.classLevel} • ${note.subject} • ${note.pdfDisplayName ?: "No PDF"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingNote = note
                                            pendingAttachedPdfName = note.pdfDisplayName
                                            pendingAttachedPdfUri = note.pdfUri
                                            showNoteDialog = true
                                        }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit note")
                                        }
                                        IconButton(onClick = { onDeleteNote(note.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete note", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(questions, key = { it.id }) { q ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = q.question,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${q.category} • ${q.subject} • Ans: ${'A' + q.correctIndex}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = { onDeleteQuizQuestion(q.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete question", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }

                    else -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text(
                                text = tr(language, "Manage Registered Accounts", "पंजीकृत खाते प्रबंधित करें"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(users, key = { it.id }) { user ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(user.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${user.email} • ${user.targetClass} • ${user.points} XP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    OutlinedButton(onClick = { onToggleUserRole(user) }) {
                                        Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.size(4.dp))
                                        Text(user.role.uppercase())
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        AdminNoteEditorDialog(
            existing = editingNote,
            attachedPdfName = pendingAttachedPdfName,
            onPickPdf = { pdfPicker.launch(arrayOf("application/pdf")) },
            onDismiss = { showNoteDialog = false },
            onSave = { title, titleHi, classLevel, subject, summary, content, contentHi ->
                val base = editingNote
                onSaveNote(
                    StudyNoteEntity(
                        id = base?.id ?: 0L,
                        title = title,
                        titleHi = titleHi.ifBlank { title },
                        classLevel = classLevel,
                        subject = subject,
                        summary = summary.ifBlank { content.take(80) },
                        content = content,
                        contentHi = contentHi.ifBlank { content },
                        pdfDisplayName = pendingAttachedPdfName ?: base?.pdfDisplayName,
                        pdfUri = pendingAttachedPdfUri ?: base?.pdfUri,
                        isBookmarked = base?.isBookmarked ?: false,
                        isCompleted = base?.isCompleted ?: false,
                        isExamSpecific = classLevel in SampleSeedData.competitiveExams
                    )
                )
                showNoteDialog = false
            }
        )
    }

    if (showQuizDialog) {
        AdminQuizEditorDialog(
            onDismiss = { showQuizDialog = false },
            onSave = { question ->
                onAddQuizQuestion(question)
                showQuizDialog = false
            }
        )
    }
}

@Composable
private fun AdminNoteEditorDialog(
    existing: StudyNoteEntity?,
    attachedPdfName: String?,
    onPickPdf: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var titleHi by remember { mutableStateOf(existing?.titleHi ?: "") }
    var classLevel by remember { mutableStateOf(existing?.classLevel ?: "Class 10") }
    var subject by remember { mutableStateOf(existing?.subject ?: "Mathematics") }
    var summary by remember { mutableStateOf(existing?.summary ?: "") }
    var content by remember { mutableStateOf(existing?.content ?: "") }
    var contentHi by remember { mutableStateOf(existing?.contentHi ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Study Note" else "Edit Study Note") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (English)") })
                OutlinedTextField(value = titleHi, onValueChange = { titleHi = it }, label = { Text("Title (Hindi)") })
                Text("Class / Exam Level", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SampleSeedData.allClassLevels) { cls ->
                        FilterChip(selected = classLevel == cls, onClick = { classLevel = cls }, label = { Text(cls) })
                    }
                }
                Text("Subject", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SampleSeedData.allSubjects) { subj ->
                        FilterChip(selected = subject == subj, onClick = { subject = subj }, label = { Text(subj) })
                    }
                }
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Short Summary") })
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Notes Content (EN)") }, minLines = 3)
                OutlinedTextField(value = contentHi, onValueChange = { contentHi = it }, label = { Text("Notes Content (HI)") }, minLines = 2)
                OutlinedButton(onClick = onPickPdf, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(attachedPdfName ?: "Upload / Attach PDF")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, titleHi, classLevel, subject, summary, content, contentHi) },
                enabled = title.isNotBlank() && content.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AdminQuizEditorDialog(
    onDismiss: () -> Unit,
    onSave: (QuizQuestionEntity) -> Unit
) {
    var category by remember { mutableStateOf("Class 10") }
    var subject by remember { mutableStateOf("Science") }
    var question by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }

    val cats = remember { listOf("Class 1-5", "Class 6-8", "Class 9-10", "Class 11-12", "Graduation", "UPSC", "SSC", "Railway", "Banking", "NEET", "JEE") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Quiz Question") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cats) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") })
                OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Question") })
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") })
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") })
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") })
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") })
                Text("Correct Answer", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("A", "B", "C", "D").forEachIndexed { idx, label ->
                        FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text(label) })
                    }
                }
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Explanation") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        QuizQuestionEntity(
                            category = category,
                            subject = subject.ifBlank { "General" },
                            question = question,
                            questionHi = question,
                            optionA = optA,
                            optionB = optB,
                            optionC = optC,
                            optionD = optD,
                            correctIndex = correctIdx,
                            explanation = explanation.ifBlank { "Correct answer is ${'A' + correctIdx}." }
                        )
                    )
                },
                enabled = question.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()
            ) {
                Text("Add Question")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
