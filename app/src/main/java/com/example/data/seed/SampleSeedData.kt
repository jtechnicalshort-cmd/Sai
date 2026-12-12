package com.example.data.seed

import com.example.data.local.entity.AchievementEntity
import com.example.data.local.entity.QuizQuestionEntity
import com.example.data.local.entity.StudyNoteEntity
import com.example.data.local.entity.UserAccountEntity
import java.security.MessageDigest

object SampleSeedData {

    val allClassLevels = listOf(
        "Class 1", "Class 2", "Class 3", "Class 4", "Class 5", "Class 6",
        "Class 7", "Class 8", "Class 9", "Class 10", "Class 11", "Class 12",
        "Graduation", "UPSC", "SSC", "Railway", "Banking", "NEET", "JEE"
    )

    val schoolClasses = listOf(
        "Class 1", "Class 2", "Class 3", "Class 4", "Class 5", "Class 6",
        "Class 7", "Class 8", "Class 9", "Class 10", "Class 11", "Class 12",
        "Graduation"
    )

    val competitiveExams = listOf("UPSC", "SSC", "Railway", "Banking", "NEET", "JEE")

    val allSubjects = listOf(
        "Mathematics", "Science", "Physics", "Chemistry", "Biology",
        "History", "Polity", "Economy", "Hindi", "English", "Reasoning", "Computer Science"
    )

    fun hashPassword(raw: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    val initialUsers = listOf(
        UserAccountEntity(
            name = "Aarav Sharma",
            email = "aarav@sakshar.edu",
            passwordHash = hashPassword("student123"),
            role = "student",
            targetClass = "Class 10",
            points = 180,
            quizzesCompleted = 3,
            streakDays = 5,
            isCurrentUser = true
        ),
        UserAccountEntity(
            name = "Sakshar Jaiswal (Admin)",
            email = "admin@sakshar.edu",
            passwordHash = hashPassword("admin123"),
            role = "admin",
            targetClass = "UPSC",
            points = 640,
            quizzesCompleted = 14,
            streakDays = 21,
            isCurrentUser = false
        ),
        UserAccountEntity(
            name = "Ananya Verma",
            email = "ananya@sakshar.edu",
            passwordHash = hashPassword("demo123"),
            role = "student",
            targetClass = "NEET",
            points = 520,
            quizzesCompleted = 11,
            streakDays = 12,
            isCurrentUser = false
        ),
        UserAccountEntity(
            name = "Rohan Gupta",
            email = "rohan@sakshar.edu",
            passwordHash = hashPassword("demo123"),
            role = "student",
            targetClass = "JEE",
            points = 410,
            quizzesCompleted = 9,
            streakDays = 8,
            isCurrentUser = false
        ),
        UserAccountEntity(
            name = "Priya Patel",
            email = "priya@sakshar.edu",
            passwordHash = hashPassword("demo123"),
            role = "student",
            targetClass = "SSC",
            points = 330,
            quizzesCompleted = 7,
            streakDays = 6,
            isCurrentUser = false
        )
    )

    val initialAchievements = listOf(
        AchievementEntity(
            id = "first_step",
            title = "First Step",
            titleHi = "पहला कदम",
            description = "Earn your first 50 XP on SAKSHAR AI",
            requiredPoints = 50,
            iconKey = "star",
            isUnlocked = true
        ),
        AchievementEntity(
            id = "scholar_150",
            title = "Rising Scholar",
            titleHi = "उभरता विद्वान",
            description = "Reach 150 XP across notes and quizzes",
            requiredPoints = 150,
            iconKey = "school",
            isUnlocked = true
        ),
        AchievementEntity(
            id = "quiz_master",
            title = "Quiz Champion",
            titleHi = "क्विज़ चैंपियन",
            description = "Reach 300 XP by mastering MCQ practice",
            requiredPoints = 300,
            iconKey = "trophy",
            isUnlocked = false
        ),
        AchievementEntity(
            id = "exam_warrior",
            title = "Exam Warrior",
            titleHi = "परीक्षा योद्धा",
            description = "Reach 500 XP in study & competitive mocks",
            requiredPoints = 500,
            iconKey = "bolt",
            isUnlocked = false
        ),
        AchievementEntity(
            id = "grand_mentor",
            title = "Sakshar Mastermind",
            titleHi = "साक्षर मास्टरमाइंड",
            description = "Reach 800 XP lifetime knowledge score",
            requiredPoints = 800,
            iconKey = "crown",
            isUnlocked = false
        )
    )

    val initialNotes = listOf(
        StudyNoteEntity(
            title = "Numbers, Counting & Shapes",
            titleHi = "संख्याएँ, गिनती और आकार",
            classLevel = "Class 1",
            subject = "Mathematics",
            summary = "Fun introduction to 1-100 counting, addition with objects, and basic shapes.",
            content = "• Counting 1 to 100 in tens and ones.\n• Addition means putting groups together (3 apples + 2 apples = 5 apples).\n• Basic Shapes: Circle (round like a wheel), Triangle (3 sides), Square (4 equal sides), Rectangle (4 sides, opposite sides equal).",
            contentHi = "• 1 से 100 तक गिनती और दहाई-इकाई की समझ।\n• जोड़ का अर्थ समूहों को मिलाना है (3 सेब + 2 सेब = 5 सेब)।\n• प्रमुख आकार: वृत्त (गोल), त्रिभुज (3 भुजाएँ), वर्ग (4 बराबर भुजाएँ), आयत।",
            pdfDisplayName = "Class1_Maths_Numbers_Basics.pdf",
            isBookmarked = true
        ),
        StudyNoteEntity(
            title = "Hindi Varnamala & Matrayein",
            titleHi = "हिंदी वर्णमाला और मात्राएँ",
            classLevel = "Class 2",
            subject = "Hindi",
            summary = "Swar, Vyanjan, and easy word-building exercises with matra charts.",
            content = "• Swar (Vowels): अ, आ, इ, ई, उ, ऊ, ऋ, ए, ऐ, ओ, औ (11 vowels).\n• Vyanjan (Consonants): क से ह तक 33 व्यंजन।\n• Word practice: क + म + ल = कमल (Lotus), र + थ = रथ (Chariot).",
            contentHi = "• स्वर: अ से औ तक 11 मुख्य स्वर और उनकी मात्राएँ।\n• व्यंजन: क वर्ग से प वर्ग और अंतःस्थ व ऊष्म व्यंजन।\n• शब्द निर्माण अभ्यास: क + म + ल = कमल, म + छ + ली = मछली।",
            pdfDisplayName = "Class2_Hindi_Varnamala.pdf"
        ),
        StudyNoteEntity(
            title = "Parts of a Plant & Photosynthesis Intro",
            titleHi = "पौधे के भाग और प्रकाश संश्लेषण",
            classLevel = "Class 4",
            subject = "Science",
            summary = "Explore roots, stems, leaves, flowers, and how green leaves make food.",
            content = "• Root: Absorbs water and minerals from soil and anchors the plant.\n• Stem: Transports water and nutrients to leaves.\n• Leaf (Kitchen of the plant): Uses sunlight, water, and CO₂ via chlorophyll to prepare glucose.",
            contentHi = "• जड़: मिट्टी से पानी और खनिज सोखती है।\n• तना: पानी को पत्तियों तक पहुँचाता है।\n• पत्ती (पौधे की रसोई): सूर्य के प्रकाश और क्लोरोफिल की मदद से भोजन बनाती है।",
            pdfDisplayName = "Class4_Science_Plants.pdf"
        ),
        StudyNoteEntity(
            title = "Fractions, Decimals & Percentage",
            titleHi = "भिन्न, दशमलव और प्रतिशत",
            classLevel = "Class 6",
            subject = "Mathematics",
            summary = "Converting between fractions, decimals, and percentages with solved examples.",
            content = "• Proper fraction: Numerator < Denominator (e.g., 3/4).\n• Converting Fraction to %: Multiply by 100 → 3/4 × 100 = 75%.\n• Decimal link: 1/2 = 0.5 = 50%, 1/4 = 0.25 = 25%, 1/5 = 0.2 = 20%.",
            contentHi = "• उचित भिन्न: अंश < हर (जैसे 3/4)।\n• भिन्न को प्रतिशत में बदलना: 100 से गुणा करें → 3/4 × 100 = 75%।\n• दशमलव संबंध: 1/2 = 0.5 = 50%, 1/4 = 0.25 = 25%।",
            pdfDisplayName = "Class6_Fractions_Guide.pdf"
        ),
        StudyNoteEntity(
            title = "Linear Equations & Algebraic Identities",
            titleHi = "रैखिक समीकरण और बीजीय सर्वसमिकाएँ",
            classLevel = "Class 8",
            subject = "Mathematics",
            summary = "Master (a+b)², (a-b)², a²-b², and solving one-variable equations.",
            content = "• (a + b)² = a² + 2ab + b²\n• (a - b)² = a² - 2ab + b²\n• a² - b² = (a + b)(a - b)\n• Example: Solve 3x + 7 = 22 → 3x = 15 → x = 5.",
            contentHi = "• (a + b)² = a² + 2ab + b²\n• (a - b)² = a² - 2ab + b²\n• a² - b² = (a + b)(a - b)\n• उदाहरण: 3x + 7 = 22 → 3x = 15 → x = 5।",
            pdfDisplayName = "Class8_Algebra_Identities.pdf"
        ),
        StudyNoteEntity(
            title = "Motion, Force & Newton's Laws",
            titleHi = "गति, बल और न्यूटन के नियम",
            classLevel = "Class 9",
            subject = "Physics",
            summary = "Equations of motion (v = u + at), momentum, and real-life applications.",
            content = "• Three Equations of Uniformly Accelerated Motion:\n  1. v = u + at\n  2. s = ut + ½at²\n  3. v² - u² = 2as\n• Momentum p = m × v (SI unit: kg·m/s).\n• Newton's 2nd Law: F = dp/dt = ma (SI unit: Newton).",
            contentHi = "• एकसमान त्वरित गति के तीन समीकरण:\n  1. v = u + at\n  2. s = ut + ½at²\n  3. v² - u² = 2as\n• संवेग p = m × v, बल F = ma (SI मात्रक: न्यूटन)।",
            pdfDisplayName = "Class9_Physics_Laws_of_Motion.pdf",
            isBookmarked = true
        ),
        StudyNoteEntity(
            title = "Quadratic Equations & Trigonometry Basics",
            titleHi = "द्विघात समीकरण और त्रिकोणमिति परिचय",
            classLevel = "Class 10",
            subject = "Mathematics",
            summary = "Discriminant formula, nature of roots, sin/cos/tan ratios and standard angles.",
            content = "• Standard form: ax² + bx + c = 0 (a ≠ 0)\n• Discriminant D = b² - 4ac: D > 0 (two distinct real roots), D = 0 (equal roots), D < 0 (no real roots).\n• sin²θ + cos²θ = 1, 1 + tan²θ = sec²θ, 1 + cot²θ = cosec²θ.",
            contentHi = "• मानक रूप: ax² + bx + c = 0\n• विविक्तकर D = b² - 4ac: D > 0 (दो भिन्न वास्तविक मूल), D = 0 (समान मूल)।\n• मुख्य सर्वसमिकाएँ: sin²θ + cos²θ = 1, 1 + tan²θ = sec²θ।",
            pdfDisplayName = "Class10_Board_Maths_Formula_Sheet.pdf",
            isCompleted = true
        ),
        StudyNoteEntity(
            title = "Chemical Reactions & Acids, Bases, Salts",
            titleHi = "रासायनिक अभिक्रियाएँ एवं अम्ल, क्षार, लवण",
            classLevel = "Class 10",
            subject = "Chemistry",
            summary = "Balancing equations, redox reactions, pH scale (0-14), and common salts.",
            content = "• Oxidation = gain of O₂ / loss of electrons; Reduction = loss of O₂ / gain of electrons.\n• pH Scale: < 7 Acidic (HCl), = 7 Neutral (Pure Water), > 7 Basic (NaOH).\n• Baking Soda: NaHCO₃ | Plaster of Paris: CaSO₄·½H₂O.",
            contentHi = "• ऑक्सीकरण: ऑक्सीजन का जुड़ना या इलेक्ट्रॉन का त्याग।\n• pH स्केल: 7 से कम अम्लीय, 7 उदासीन, 7 से अधिक क्षारीय।\n• बेकिंग सोडा: NaHCO₃ | प्लास्टर ऑफ पेरिस: CaSO₄·½H₂O।",
            pdfDisplayName = "Class10_Chemistry_Revision.pdf"
        ),
        StudyNoteEntity(
            title = "Electrostatics & Gauss's Law",
            titleHi = "स्थिरवैद्युतिकी और गॉस का नियम",
            classLevel = "Class 12",
            subject = "Physics",
            summary = "Coulomb's law, electric field lines, electric flux, and Gauss theorem applications.",
            content = "• Coulomb's Law: F = k·q₁q₂/r² where k = 1/(4πε₀) ≈ 9×10⁹ N·m²/C².\n• Electric Flux Φ = ∮ E·dA = q_enclosed / ε₀.\n• Field due to infinite line charge: E = λ / (2πε₀r).",
            contentHi = "• कूलॉम का नियम: F = k·q₁q₂/r²।\n• गॉस का प्रमेय: किसी बंद पृष्ठ से गुजरने वाला कुल वैद्युत फ्लक्स Φ = q / ε₀ होता है।",
            pdfDisplayName = "Class12_Physics_Electrostatics.pdf"
        ),
        StudyNoteEntity(
            title = "Data Structures: Trees, Graphs & Complexity",
            titleHi = "डेटा स्ट्रक्चर: ट्री, ग्राफ और टाइम कॉम्प्लेक्सिटी",
            classLevel = "Graduation",
            subject = "Computer Science",
            summary = "B.Tech / BCA core notes on BFS, DFS, Binary Search Trees, and Big-O notation.",
            content = "• Binary Search: O(log n) | Merge Sort: O(n log n) worst case | Hash Table lookup: O(1) average.\n• BFS uses a Queue (shortest path in unweighted graph); DFS uses a Stack/Recursion.\n• BST Inorder traversal always yields sorted order.",
            contentHi = "• बाइनरी सर्च: O(log n) | मर्ज सॉर्ट: O(n log n) | हैश टेबल: O(1) औसत।\n• BFS में Queue और DFS में Stack/Recursion का उपयोग होता है।",
            pdfDisplayName = "Graduation_DSA_Master_Notes.pdf"
        ),
        StudyNoteEntity(
            title = "Indian Polity: Preamble & Fundamental Rights",
            titleHi = "भारतीय राजव्यवस्था: प्रस्तावना और मौलिक अधिकार",
            classLevel = "UPSC",
            subject = "Polity",
            summary = "Articles 12–35, Writ Jurisdiction (Art 32 & 226), and 42nd Amendment highlights.",
            content = "• Preamble words added by 42nd Amendment (1976): Socialist, Secular, Integrity.\n• Fundamental Rights (Part III): Right to Equality (14–18), Freedom (19–22), Against Exploitation (23–24), Religion (25–28), Cultural & Educational (29–30), Constitutional Remedies (32).\n• Writs: Habeas Corpus, Mandamus, Prohibition, Certiorari, Quo-Warranto.",
            contentHi = "• 42वें संविधान संशोधन (1976) द्वारा प्रस्तावना में समाजवादी, पंथनिरपेक्ष और अखंडता शब्द जोड़े गए।\n• मौलिक अधिकार (भाग III, अनुच्छेद 12–35) न्यायालय द्वारा प्रवर्तनीय हैं।",
            pdfDisplayName = "UPSC_Polity_Laxmikanth_Summary.pdf",
            isExamSpecific = true,
            isBookmarked = true
        ),
        StudyNoteEntity(
            title = "Quantitative Shortcuts: Time, Work & Ratio",
            titleHi = "गणित शॉर्टकट: समय, कार्य और अनुपात",
            classLevel = "SSC",
            subject = "Mathematics",
            summary = "LCM efficiency method and percentage-to-fraction speed table for SSC & Railway.",
            content = "• LCM Method: If A finishes work in 12 days and B in 15 days, Total Work = LCM(12,15) = 60 units. A = 5 u/day, B = 4 u/day → Together = 60/9 = 6⅔ days.\n• Speed Fractions: 16⅔% = 1/6, 14²/₇% = 1/7, 12.5% = 1/8, 11⅑% = 1/9.",
            contentHi = "• LCM विधि से समय और कार्य के प्रश्न सेकंडों में हल करें।\n• प्रमुख प्रतिशत भिन्न: 16⅔% = 1/6, 12.5% = 1/8, 37.5% = 3/8।",
            pdfDisplayName = "SSC_Quant_Shortcuts.pdf",
            isExamSpecific = true
        ),
        StudyNoteEntity(
            title = "Railway RRB General Science Capsule",
            titleHi = "रेलवे RRB सामान्य विज्ञान कैप्सूल",
            classLevel = "Railway",
            subject = "Science",
            summary = "High-frequency Physics, Chemistry, Vitamins, and Alloys for RRB NTPC & Group D.",
            content = "• Vitamin Deficiency: A (Night Blindness), B1 (Beriberi), C (Scurvy), D (Rickets), K (Blood Clotting).\n• Alloys: Brass (Cu + Zn), Bronze (Cu + Sn), Solder (Pb + Sn).\n• SI Units: Power (Watt), Pressure (Pascal), Frequency (Hertz), Resistance (Ohm).",
            contentHi = "• प्रमुख विटामिन और उनकी कमी से होने वाले रोग: A (रतौंधी), C (स्कर्वी), D (रिकेट्स)।\n• मिश्र धातुएँ: पीतल (Cu+Zn), कांसा (Cu+Sn)।",
            pdfDisplayName = "Railway_RRB_Science_OneLiner.pdf",
            isExamSpecific = true
        ),
        StudyNoteEntity(
            title = "Banking Awareness & Monetary Policy Tools",
            titleHi = "बैंकिंग जागरूकता और मौद्रिक नीति उपकरण",
            classLevel = "Banking",
            subject = "Economy",
            summary = "Repo Rate, Reverse Repo, CRR, SLR, and RBI MPC structure for IBPS & SBI PO.",
            content = "• Repo Rate: Rate at which RBI lends short-term funds to commercial banks against securities.\n• CRR (Cash Reserve Ratio): Cash percentage banks must hold with RBI (earns no interest).\n• SLR (Statutory Liquidity Ratio): Liquid assets (cash/gold/govt securities) kept by banks themselves.",
            contentHi = "• रेपो रेट: वह दर जिस पर RBI वाणिज्यिक बैंकों को अल्पकालिक ऋण देता है।\n• CRR: बैंकों द्वारा RBI के पास रखा जाने वाला नकद अनुपात।",
            pdfDisplayName = "Banking_IBPS_Monetary_Policy.pdf",
            isExamSpecific = true
        ),
        StudyNoteEntity(
            title = "NEET Biology: Cell Cycle & Mitosis vs Meiosis",
            titleHi = "NEET जीव विज्ञान: कोशिका चक्र और विभाजन",
            classLevel = "NEET",
            subject = "Biology",
            summary = "G1-S-G2 phases, Crossing Over in Pachytene, and NCERT high-yield checkpoints.",
            content = "• S Phase: DNA replication occurs (amount doubles from 2C to 4C, chromosome number remains 2n).\n• Prophase I of Meiosis I: Leptotene → Zygotene (Synapsis) → Pachytene (Crossing over via Recombinase) → Diplotene (Chiasmata) → Diakinesis.\n• Mitosis = Equational division; Meiosis = Reductional division.",
            contentHi = "• S प्रावस्था में DNA का द्विगुणन (2C से 4C) होता है लेकिन गुणसूत्रों की संख्या समान रहती है।\n• पैकीटीन अवस्था में क्रॉसिंग ओवर (जीन विनिमय) होता है।",
            pdfDisplayName = "NEET_NCERT_Cell_Cycle_Notes.pdf",
            isExamSpecific = true
        ),
        StudyNoteEntity(
            title = "JEE Physics: Rotational Dynamics & Moment of Inertia",
            titleHi = "JEE भौतिकी: घूर्णन गति और जड़त्व आघूर्ण",
            classLevel = "JEE",
            subject = "Physics",
            summary = "Parallel & Perpendicular axis theorems, rolling without slipping, angular momentum.",
            content = "• Parallel Axis Theorem: I = I_cm + Md²\n• Standard MI: Solid Sphere = (2/5)MR², Hollow Sphere = (2/3)MR², Solid Cylinder/Disc = (1/2)MR², Ring = MR².\n• Pure Rolling acceleration on incline θ: a = g·sinθ / (1 + I/(MR²)).",
            contentHi = "• समानांतर अक्ष प्रमेय: I = I_cm + Md²।\n• ठोस गोले का जड़त्व आघूर्ण = (2/5)MR², डिस्क = (1/2)MR²।",
            pdfDisplayName = "JEE_Rotational_Mechanics_Sheet.pdf",
            isExamSpecific = true
        )
    )

    val initialQuestions = listOf(
        QuizQuestionEntity(
            category = "Class 1-5",
            subject = "Mathematics",
            question = "What is 25 + 17?",
            questionHi = "25 + 17 कितना होता है?",
            optionA = "32",
            optionB = "42",
            optionC = "41",
            optionD = "52",
            correctIndex = 1,
            explanation = "25 + 10 = 35, and 35 + 7 = 42."
        ),
        QuizQuestionEntity(
            category = "Class 6-8",
            subject = "Science",
            question = "Which gas do green plants absorb from the air during photosynthesis?",
            questionHi = "प्रकाश संश्लेषण के दौरान हरे पौधे हवा से कौन-सी गैस लेते हैं?",
            optionA = "Oxygen",
            optionB = "Nitrogen",
            optionC = "Carbon Dioxide",
            optionD = "Hydrogen",
            correctIndex = 2,
            explanation = "Plants absorb Carbon Dioxide (CO₂) and release Oxygen (O₂)."
        ),
        QuizQuestionEntity(
            category = "Class 9-10",
            subject = "Mathematics",
            question = "For the quadratic equation x² - 5x + 6 = 0, what are the roots?",
            questionHi = "द्विघात समीकरण x² - 5x + 6 = 0 के मूल क्या हैं?",
            optionA = "2 and 3",
            optionB = "-2 and -3",
            optionC = "1 and 6",
            optionD = "5 and 6",
            correctIndex = 0,
            explanation = "Factoring gives (x - 2)(x - 3) = 0, so x = 2 or x = 3."
        ),
        QuizQuestionEntity(
            category = "Class 9-10",
            subject = "Physics",
            question = "What is the SI unit of Force?",
            questionHi = "बल (Force) का SI मात्रक क्या है?",
            optionA = "Joule",
            optionB = "Watt",
            optionC = "Newton",
            optionD = "Pascal",
            correctIndex = 2,
            explanation = "Force = mass × acceleration (kg·m/s²), which is defined as 1 Newton (N)."
        ),
        QuizQuestionEntity(
            category = "Class 11-12",
            subject = "Physics",
            question = "According to Gauss's Law, total electric flux through a closed surface equals:",
            questionHi = "गॉस के नियम के अनुसार, किसी बंद पृष्ठ से गुजरने वाला कुल वैद्युत फ्लक्स बराबर होता है:",
            optionA = "q × ε₀",
            optionB = "q / ε₀",
            optionC = "ε₀ / q",
            optionD = "q² / ε₀",
            correctIndex = 1,
            explanation = "Gauss's Law states Φ = q_enclosed / ε₀."
        ),
        QuizQuestionEntity(
            category = "UPSC",
            subject = "Polity",
            question = "Which Constitutional Amendment added the words 'Socialist', 'Secular', and 'Integrity' to the Preamble?",
            questionHi = "किस संविधान संशोधन द्वारा प्रस्तावना में 'समाजवादी', 'पंथनिरपेक्ष' और 'अखंडता' शब्द जोड़े गए?",
            optionA = "24th Amendment",
            optionB = "42nd Amendment",
            optionC = "44th Amendment",
            optionD = "73rd Amendment",
            correctIndex = 1,
            explanation = "The 42nd Constitutional Amendment Act of 1976 amended the Preamble.",
            isPreviousYear = true,
            examYear = "UPSC PYQ"
        ),
        QuizQuestionEntity(
            category = "UPSC",
            subject = "Polity",
            question = "Under which Article can the Supreme Court of India issue writs for the enforcement of Fundamental Rights?",
            questionHi = "भारत का सर्वोच्च न्यायालय किस अनुच्छेद के अंतर्गत मौलिक अधिकारों के लिए रिट जारी कर सकता है?",
            optionA = "Article 19",
            optionB = "Article 32",
            optionC = "Article 124",
            optionD = "Article 226",
            correctIndex = 1,
            explanation = "Article 32 empowers the Supreme Court to issue writs; Article 226 empowers High Courts.",
            isPreviousYear = true,
            examYear = "UPSC PYQ"
        ),
        QuizQuestionEntity(
            category = "SSC",
            subject = "Mathematics",
            question = "A can complete a work in 12 days and B in 15 days. Together they finish the work in how many days?",
            questionHi = "A किसी कार्य को 12 दिनों में और B 15 दिनों में पूरा कर सकता है। दोनों मिलकर कार्य कितने दिनों में पूरा करेंगे?",
            optionA = "6 days",
            optionB = "6⅔ days",
            optionC = "7 days",
            optionD = "9 days",
            correctIndex = 1,
            explanation = "Total work = LCM(12,15) = 60 units. Combined rate = 5 + 4 = 9 units/day → 60/9 = 6⅔ days.",
            isPreviousYear = true,
            examYear = "SSC CGL PYQ"
        ),
        QuizQuestionEntity(
            category = "Railway",
            subject = "Science",
            question = "Which alloy is made by combining Copper (Cu) and Zinc (Zn)?",
            questionHi = "तांबा (Cu) और जस्ता (Zn) के मिश्रण से कौन-सी मिश्र धातु बनती है?",
            optionA = "Bronze",
            optionB = "Solder",
            optionC = "Brass",
            optionD = "Steel",
            correctIndex = 2,
            explanation = "Brass = Copper + Zinc, whereas Bronze = Copper + Tin.",
            isPreviousYear = true,
            examYear = "RRB NTPC PYQ"
        ),
        QuizQuestionEntity(
            category = "Banking",
            subject = "Economy",
            question = "The rate at which the Reserve Bank of India lends short-term funds to commercial banks is called:",
            questionHi = "वह दर जिस पर भारतीय रिजर्व बैंक वाणिज्यिक बैंकों को अल्पकालिक ऋण देता है, कहलाती है:",
            optionA = "Reverse Repo Rate",
            optionB = "Repo Rate",
            optionC = "SLR",
            optionD = "CRR",
            correctIndex = 1,
            explanation = "Repo Rate (Repurchase Option) is the RBI lending rate to commercial banks.",
            isPreviousYear = true,
            examYear = "IBPS PO PYQ"
        ),
        QuizQuestionEntity(
            category = "NEET",
            subject = "Biology",
            question = "During which sub-stage of Prophase I of Meiosis does crossing over occur?",
            questionHi = "अर्धसूत्रीविभाजन की प्रोफ़ेज़-I की किस उप-अवस्था में क्रॉसिंग ओवर होता है?",
            optionA = "Leptotene",
            optionB = "Zygotene",
            optionC = "Pachytene",
            optionD = "Diplotene",
            correctIndex = 2,
            explanation = "Crossing over mediated by recombinase occurs in the Pachytene stage.",
            isPreviousYear = true,
            examYear = "NEET UG PYQ"
        ),
        QuizQuestionEntity(
            category = "JEE",
            subject = "Physics",
            question = "What is the Moment of Inertia of a solid sphere of mass M and radius R about its diameter?",
            questionHi = "द्रव्यमान M और त्रिज्या R वाले ठोस गोले का उसके व्यास के परितः जड़त्व आघूर्ण क्या होता है?",
            optionA = "(1/2)MR²",
            optionB = "(2/3)MR²",
            optionC = "(2/5)MR²",
            optionD = "MR²",
            correctIndex = 2,
            explanation = "For a solid sphere about its diameter, I = (2/5)MR²; for a hollow sphere, it is (2/3)MR².",
            isPreviousYear = true,
            examYear = "JEE Main PYQ"
        ),
        QuizQuestionEntity(
            category = "Graduation",
            subject = "Computer Science",
            question = "Which data structure is primarily used by Breadth-First Search (BFS) on a graph?",
            questionHi = "ग्राफ पर ब्रेड्थ-फर्स्ट सर्च (BFS) मुख्य रूप से किस डेटा स्ट्रक्चर का उपयोग करता है?",
            optionA = "Stack",
            optionB = "Queue",
            optionC = "Binary Heap",
            optionD = "Trie",
            correctIndex = 1,
            explanation = "BFS explores neighbors level-by-level using a FIFO Queue."
        )
    )
}
