package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.preferences.AppLanguage

enum class SaksharDestination(
    val route: String,
    val labelEn: String,
    val labelHi: String,
    val icon: ImageVector,
    val inBottomBar: Boolean
) {
    Dashboard(
        route = "dashboard",
        labelEn = "Home",
        labelHi = "होम",
        icon = Icons.Filled.Dashboard,
        inBottomBar = true
    ),
    AiChat(
        route = "ai_chat",
        labelEn = "AI Tutor",
        labelHi = "AI गुरु",
        icon = Icons.Filled.AutoAwesome,
        inBottomBar = true
    ),
    StudyMaterial(
        route = "study_material",
        labelEn = "Study",
        labelHi = "अध्ययन",
        icon = Icons.AutoMirrored.Filled.MenuBook,
        inBottomBar = true
    ),
    QuizGames(
        route = "quiz_games",
        labelEn = "Quiz",
        labelHi = "क्विज़",
        icon = Icons.Filled.EmojiEvents,
        inBottomBar = true
    ),
    CompetitiveExams(
        route = "competitive_exams",
        labelEn = "Exams",
        labelHi = "परीक्षा",
        icon = Icons.Filled.MilitaryTech,
        inBottomBar = true
    ),
    Bookmarks(
        route = "bookmarks",
        labelEn = "Bookmarks & Progress",
        labelHi = "बुकमार्क और प्रगति",
        icon = Icons.Filled.Bookmark,
        inBottomBar = false
    ),
    Admin(
        route = "admin",
        labelEn = "Admin Dashboard",
        labelHi = "एडमिन डैशबोर्ड",
        icon = Icons.Filled.AdminPanelSettings,
        inBottomBar = false
    ),
    Account(
        route = "account",
        labelEn = "Account & Login",
        labelHi = "खाता और लॉगिन",
        icon = Icons.Filled.AccountCircle,
        inBottomBar = false
    ),
    AboutContact(
        route = "about_contact",
        labelEn = "About & Contact",
        labelHi = "परिचय और संपर्क",
        icon = Icons.Filled.Info,
        inBottomBar = false
    );

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.HI) labelHi else labelEn
}
