package com.example.model

enum class GamePhase {
    HOME,
    PLAYING,
    RESULT
}

enum class DoctorRank(val titleAr: String, val badgeEmoji: String, val subtitleAr: String) {
    CONSULTANT(
        titleAr = "استشاري",
        badgeEmoji = "🩺👑",
        subtitleAr = "أداء استثنائي! إلمام ممتاز بالمصطلحات الطبية."
    ),
    GENERAL_PRACTITIONER(
        titleAr = "طبيب عام",
        badgeEmoji = "🩺⭐",
        subtitleAr = "مستوى متميز! خطوة واثقة نحو الاحتراف الطبي."
    ),
    MEDICAL_STUDENT(
        titleAr = "طالب طب",
        badgeEmoji = "📚🩺",
        subtitleAr = "بداية طيبة! واصل التدريب لتصل إلى درجة الاستشاري."
    );

    companion object {
        fun fromScore(score: Int): DoctorRank = when {
            score >= 800 -> CONSULTANT
            score >= 500 -> GENERAL_PRACTITIONER
            else -> MEDICAL_STUDENT
        }
    }
}

enum class BadgeDefinition(
    val id: String,
    val titleAr: String,
    val emoji: String,
    val descriptionAr: String
) {
    CONSULTANT(
        id = "consultant",
        titleAr = "استشاري",
        emoji = "👑",
        descriptionAr = "الحصول على 800 نقطة أو أكثر في تحدي واحد"
    ),
    CARDIOLOGIST(
        id = "cardiologist",
        titleAr = "طبيب قلب",
        emoji = "❤️",
        descriptionAr = "الفوز في مصطلحات القلب 3 مرات"
    ),
    LAB_EXPERT(
        id = "lab_expert",
        titleAr = "خبير تحاليل",
        emoji = "🧪",
        descriptionAr = "الفوز في مصطلحات التحاليل 3 مرات"
    ),
    EMERGENCY_HERO(
        id = "emergency_hero",
        titleAr = "بطل الطوارئ",
        emoji = "🚑",
        descriptionAr = "الفوز في مصطلحات الطوارئ 3 مرات"
    ),
    PHARMACY_PRO(
        id = "pharmacist_pro",
        titleAr = "صيدلي ماهر",
        emoji = "💊",
        descriptionAr = "الفوز في مصطلحات الصيدلة 3 مرات"
    ),
    IMMUNITY_MASTER(
        id = "immunity_master",
        titleAr = "خبير المناعة",
        emoji = "🛡️",
        descriptionAr = "الفوز في مصطلحات المناعة والميكروبات 3 مرات"
    ),
    DAILY_CHAMPION(
        id = "daily_champion",
        titleAr = "بطل تحدي اليوم",
        emoji = "⚡",
        descriptionAr = "إكمال تحدي اليوم بنجاح"
    )
}

enum class InfoModalType {
    PRIVACY_POLICY,
    ABOUT_US,
    CONTACT_US
}

data class LeaderboardEntry(
    val playerName: String,
    val specialty: String,
    val score: Int,
    val rankTitle: String,
    val timestamp: Long
)

data class MatchLink(
    val arabicTermId: Int,
    val englishTermId: Int,
    val isCorrect: Boolean
)

data class FeedbackBanner(
    val message: String,
    val isPositive: Boolean,
    val id: Long = System.currentTimeMillis()
)

data class HintReveal(
    val termId: Int,
    val arabicText: String,
    val firstLetter: Char,
    val maskedPreview: String
)

data class GameUiState(
    val phase: GamePhase = GamePhase.HOME,
    val playerName: String = "د. البطل",
    val playerSpecialty: String = "طب بشري",
    val currentScreen: Int = 1,
    val totalScreens: Int = 10,
    val score: Int = 0,
    val correctAnswersCount: Int = 0,
    val highScore: Int = 0,
    val gamesPlayed: Int = 0,
    val timeRemaining: Int = 90,
    val hearts: Int = 3,
    val maxHearts: Int = 3,
    val arabicTerms: List<MedicalTerm> = emptyList(),
    val englishTerms: List<MedicalTerm> = emptyList(),
    val matchedTermIds: Set<Int> = emptySet(),
    val selectedArabicId: Int? = null,
    val selectedEnglishId: Int? = null,
    val wrongFlashLink: MatchLink? = null,
    val feedbackBanner: FeedbackBanner? = null,
    val activeHint: HintReveal? = null,
    val isStageComplete: Boolean = false,
    val completedAllScreens: Boolean = false,
    val isNewHighScore: Boolean = false,
    val isDailyChallengeMode: Boolean = false,
    val dailyChallenge: DailyChallengeInfo = DailyChallengeProvider.todayChallenge(),
    val dailyChallengeCompletedToday: Boolean = false,
    val referralCount: Int = 0,
    val pendingBonusPoints: Int = 0,
    val pendingBonusHearts: Int = 0,
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val unlockedBadges: Set<String> = emptySet(),
    val newlyUnlockedBadges: List<BadgeDefinition> = emptyList(),
    val badgePromptQueue: List<BadgeDefinition> = emptyList(),
    val meaningSheetTerms: List<MedicalTerm>? = null,
    val meaningFocusedTermId: Int? = null,
    val isDictionaryOpen: Boolean = false,
    val showChallengeFriendSheet: Boolean = false,
    val showLeaderboardModal: Boolean = false,
    val showBadgesModal: Boolean = false,
    val showTikTokGuideModal: Boolean = false,
    val showProfileEditorModal: Boolean = false,
    val showRateAppPrompt: Boolean = false,
    val activeInfoModal: InfoModalType? = null,
    val showAdsterraModal: Boolean = false,
    val adsterraPendingNextScreen: Boolean = false,
    val ttsReady: Boolean = false
)
