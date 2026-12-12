package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.StudyNoteEntity
import com.example.data.local.entity.UserAccountEntity
import com.example.data.preferences.AppLanguage
import com.example.data.seed.SampleSeedData
import com.example.ui.components.tr
import com.example.ui.theme.DeepRoyalBlue
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@Composable
fun BookmarksProgressScreen(
    allNotes: List<StudyNoteEntity>,
    bookmarkedNotes: List<StudyNoteEntity>,
    achievements: List<AchievementEntity>,
    currentUser: UserAccountEntity?,
    language: AppLanguage,
    onToggleBookmark: (StudyNoteEntity) -> Unit,
    onToggleCompleted: (StudyNoteEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val completed = allNotes.count { it.isCompleted }
    val progress = if (allNotes.isEmpty()) 0f else completed.toFloat() / allNotes.size.toFloat()

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = tr(language, "Learning Progress", "अध्ययन प्रगति"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$completed / ${allNotes.size} ${tr(language, "Notes Completed", "नोट्स पूर्ण")}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "${currentUser?.points ?: 0} XP",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = tr(language, "Bookmarked Study Material (${bookmarkedNotes.size})", "बुकमार्क किए गए नोट्स (${bookmarkedNotes.size})"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (bookmarkedNotes.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Text(tr(language, "Tap the bookmark icon on any note to save it here.", "किसी भी नोट को सहेजने के लिए बुकमार्क आइकन दबाएँ।"))
                        }
                    }
                }
            } else {
                items(bookmarkedNotes, key = { it.id }) { note ->
                    StudyNoteCard(
                        note = note,
                        language = language,
                        onOpen = {},
                        onToggleBookmark = { onToggleBookmark(note) },
                        onToggleCompleted = { onToggleCompleted(note) }
                    )
                }
            }

            item {
                Text(
                    text = tr(language, "Earned Badges", "प्राप्त बैज"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(achievements.filter { it.isUnlocked }, key = { it.id }) { badge ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = WarningAmber)
                        Column {
                            Text(if (language == AppLanguage.HI) badge.titleHi else badge.title, fontWeight = FontWeight.Bold)
                            Text(badge.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountScreen(
    currentUser: UserAccountEntity?,
    allUsers: List<UserAccountEntity>,
    language: AppLanguage,
    onLogin: (String, String, (Result<UserAccountEntity>) -> Unit) -> Unit,
    onRegister: (String, String, String, String, (Result<UserAccountEntity>) -> Unit) -> Unit,
    onSwitchUser: (Long) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var targetClass by remember { mutableStateOf("Class 10") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = tr(
                            language,
                            "Local On-Device Accounts: Student & admin profiles are stored safely on your device via Room.",
                            "स्थानीय खाते: छात्र और एडमिन प्रोफ़ाइल आपके डिवाइस पर Room डेटाबेस में सुरक्षित रहते हैं।"
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (currentUser != null) {
                var editName by remember(currentUser.id) { mutableStateOf(currentUser.name) }
                var editClass by remember(currentUser.id) { mutableStateOf(currentUser.targetClass) }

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
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                            Column {
                                Text(currentUser.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("${currentUser.email} • ${currentUser.role.uppercase()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text(tr(language, "Full Name", "पूरा नाम")) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(SampleSeedData.allClassLevels) { cls ->
                                FilterChip(selected = editClass == cls, onClick = { editClass = cls }, label = { Text(cls) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onUpdateProfile(editName, editClass) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(tr(language, "Save Profile", "प्रोफ़ाइल सहेजें"))
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.size(4.dp))
                                Text(tr(language, "Sign Out", "लॉग आउट"))
                            }
                        }
                    }
                }
            } else {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isRegisterMode) tr(language, "Create Student Account", "नया छात्र खाता बनाएँ")
                            else tr(language, "Sign In to SAKSHAR AI", "SAKSHAR AI में साइन इन करें"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (isRegisterMode) {
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                        }
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (isRegisterMode) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(SampleSeedData.allClassLevels) { cls ->
                                    FilterChip(selected = targetClass == cls, onClick = { targetClass = cls }, label = { Text(cls) })
                                }
                            }
                        }
                        errorMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

                        Button(
                            onClick = {
                                errorMsg = null
                                if (isRegisterMode) {
                                    onRegister(name, email, password, targetClass) { res ->
                                        res.onFailure { errorMsg = it.message }
                                    }
                                } else {
                                    onLogin(email, password) { res ->
                                        res.onFailure { errorMsg = it.message }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_submit_button")
                        ) {
                            Text(if (isRegisterMode) tr(language, "Register", "रजिस्टर करें") else tr(language, "Login", "लॉगिन करें"))
                        }
                        TextButton(onClick = { isRegisterMode = !isRegisterMode; errorMsg = null }) {
                            Text(
                                if (isRegisterMode) tr(language, "Already have an account? Sign In", "पहले से खाता है? लॉगिन करें")
                                else tr(language, "New student? Create an account", "नए छात्र हैं? नया खाता बनाएँ")
                            )
                        }
                    }
                }
            }

            HorizontalDivider()
            Text(
                text = tr(language, "Quick Switch Demo Accounts", "डेमो खाते बदलें"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            allUsers.forEach { user ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (user.isCurrentUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.name, fontWeight = FontWeight.SemiBold)
                            Text("${user.email} (${user.role})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (!user.isCurrentUser) {
                            OutlinedButton(onClick = { onSwitchUser(user.id) }) {
                                Text(tr(language, "Switch", "बदलें"))
                            }
                        } else {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Active", tint = SuccessGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutContactScreen(
    language: AppLanguage,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var senderName by remember { mutableStateOf("") }
    var senderEmail by remember { mutableStateOf("") }
    var messageText by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }

    val ownerName = "Sakshar Jaiswal"
    val ownerSchool = "Pandit Dindayal Upadhyay Saraswati Vidya Mandir Inter College (CBSE Board)"
    val ownerPhone = "9792600540"
    val ownerEmail = "kumar24999@gmail.com"

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(shape = RoundedCornerShape(22.dp), color = Color.Transparent) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(DeepRoyalBlue, RoyalViolet)))
                        .padding(18.dp)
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
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column {
                                Text(
                                    "SAKSHAR AI",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Learn Anything, Anytime.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                        Text(
                            text = tr(
                                language,
                                "Bilingual Hindi + English Educational Platform for Class 1 to Graduation & Competitive Exams (UPSC, SSC, Railway, Banking, NEET, JEE).",
                                "कक्षा 1 से स्नातक और प्रतियोगी परीक्षाओं (UPSC, SSC, रेलवे, बैंकिंग, NEET, JEE) के लिए द्विभाषी शैक्षिक मंच।"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            // Owner & School Details Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("owner_details_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = tr(language, "Owner & Creator Details", "संस्थापक और ओनर विवरण"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OwnerInfoRow(
                        icon = Icons.Filled.Person,
                        label = tr(language, "Owner Name", "ओनर का नाम"),
                        value = ownerName
                    )
                    OwnerInfoRow(
                        icon = Icons.Filled.School,
                        label = tr(language, "School", "विद्यालय"),
                        value = ownerSchool
                    )
                    OwnerInfoRow(
                        icon = Icons.Filled.Call,
                        label = tr(language, "Contact Number", "संपर्क नंबर"),
                        value = ownerPhone,
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$ownerPhone")))
                            }
                        }
                    )
                    OwnerInfoRow(
                        icon = Icons.Filled.Email,
                        label = tr(language, "Email", "ईमेल"),
                        value = ownerEmail,
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$ownerEmail")))
                            }
                        }
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = tr(language, "AI & Platform Features", "AI व प्लेटफ़ॉर्म विशेषताएँ"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            language,
                            "• SAKSHAR Smart AI Tutor: Fast step-by-step Hindi & English explanations with voice input.\n" +
                                "• Offline Study Hub: Study notes, PDFs, quizzes, kids games, bookmarks, and progress tracking stored locally via Room.",
                            "• साक्षर स्मार्ट AI गुरु: हिंदी व अंग्रेज़ी में तेज़ और आसान स्टेप-बाय-स्टेप उत्तर और वॉइस इनपुट।\n" +
                                "• ऑफ़लाइन स्टडी हब: नोट्स, PDF, क्विज़, बच्चों के खेल, बुकमार्क और प्रगति ट्रैकिंग।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(18.dp),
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
                        Icon(Icons.Filled.Email, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = tr(language, "Contact & Feedback", "संपर्क और सुझाव"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedTextField(
                        value = senderName,
                        onValueChange = { senderName = it },
                        label = { Text(tr(language, "Your Name", "आपका नाम")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = senderEmail,
                        onValueChange = { senderEmail = it },
                        label = { Text(tr(language, "Email", "ईमेल")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        label = { Text(tr(language, "Message or Topic Request", "संदेश या विषय अनुरोध")) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            submitted = true
                            senderName = ""
                            senderEmail = ""
                            messageText = ""
                            onShowMessage(tr(language, "Feedback recorded locally. Thank you!", "आपका सुझाव सहेजा गया। धन्यवाद!"))
                        },
                        enabled = senderName.isNotBlank() && messageText.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text(tr(language, "Send Message", "संदेश भेजें"))
                    }
                    if (submitted) {
                        Text(
                            text = tr(language, "Thank you for contacting SAKSHAR AI!", "SAKSHAR AI से संपर्क करने के लिए धन्यवाद!"),
                            style = MaterialTheme.typography.labelMedium,
                            color = SuccessGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: (() -> Unit)? = null
) {
    val rowModifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 4.dp)
    }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (onClick != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

