package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MedicalTtsManager
import com.example.data.HighScoreRepository
import com.example.model.BadgeDefinition
import com.example.model.DailyChallengeProvider
import com.example.model.FeedbackBanner
import com.example.model.GamePhase
import com.example.model.GameUiState
import com.example.model.HintReveal
import com.example.model.InfoModalType
import com.example.model.MatchLink
import com.example.model.MedicalTerm
import com.example.model.MedicalTermsDatabase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MedicalGameViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        const val TOTAL_SCREENS = 10
        const val DAILY_TOTAL_SCREENS = 1
        const val TERMS_PER_SCREEN = 5
        const val SCREEN_SECONDS = 90
        const val INITIAL_HEARTS = 3
        const val POINTS_CORRECT = 20
        const val POINTS_CORRECT_DAILY = 40
        const val DAILY_COMPLETION_BONUS = 100
        const val PENALTY_WRONG = 5
        const val PENALTY_HINT = 5
    }

    private val highScoreRepository = HighScoreRepository(application)
    private val ttsManager = MedicalTtsManager(application) { ready ->
        _uiState.update { it.copy(ttsReady = ready) }
    }

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val usedTermIdsInSession = mutableSetOf<Int>()
    private var timerJob: Job? = null
    private var wrongFlashJob: Job? = null
    private var feedbackJob: Job? = null
    private var ratePromptAlreadyHandled = false

    init {
        viewModelScope.launch {
            highScoreRepository.statsFlow.collect { stats ->
                val todayInfo = DailyChallengeProvider.todayChallenge()
                ratePromptAlreadyHandled = stats.ratePromptHandled
                _uiState.update {
                    it.copy(
                        highScore = maxOf(it.highScore, stats.highScore),
                        gamesPlayed = stats.gamesPlayed,
                        playerName = stats.playerName,
                        playerSpecialty = stats.playerSpecialty,
                        referralCount = stats.referralCount,
                        pendingBonusPoints = stats.pendingBonusPoints,
                        pendingBonusHearts = stats.pendingBonusHearts,
                        dailyChallenge = todayInfo,
                        dailyChallengeCompletedToday = stats.lastDailyCompletedDate == todayInfo.dateKey,
                        leaderboard = stats.leaderboard,
                        unlockedBadges = stats.unlockedBadges
                    )
                }
            }
        }
    }

    fun startChallenge() {
        usedTermIdsInSession.clear()
        val currentState = _uiState.value
        val bonusPoints = currentState.pendingBonusPoints
        val bonusHearts = currentState.pendingBonusHearts
        val totalHearts = INITIAL_HEARTS + bonusHearts

        if (bonusPoints > 0 || bonusHearts > 0) {
            viewModelScope.launch { highScoreRepository.consumeStartBonuses() }
        }

        val firstScreenTerms = pickFiveDistinctTerms()
        _uiState.update {
            it.copy(
                phase = GamePhase.PLAYING,
                isDailyChallengeMode = false,
                currentScreen = 1,
                totalScreens = TOTAL_SCREENS,
                score = bonusPoints,
                correctAnswersCount = 0,
                timeRemaining = SCREEN_SECONDS,
                hearts = totalHearts,
                maxHearts = totalHearts,
                arabicTerms = firstScreenTerms.shuffled(),
                englishTerms = firstScreenTerms.shuffled(),
                matchedTermIds = emptySet(),
                selectedArabicId = null,
                selectedEnglishId = null,
                wrongFlashLink = null,
                feedbackBanner = if (bonusPoints > 0 || bonusHearts > 0) {
                    FeedbackBanner(
                        message = "تم تفعيل مكافأة الدعوات: +$bonusPoints نقطة" +
                            if (bonusHearts > 0) " و +$bonusHearts قلب ❤️" else "",
                        isPositive = true
                    )
                } else null,
                activeHint = null,
                isStageComplete = false,
                completedAllScreens = false,
                isNewHighScore = false,
                newlyUnlockedBadges = emptyList(),
                meaningSheetTerms = null,
                meaningFocusedTermId = null,
                isDictionaryOpen = false,
                showLeaderboardModal = false,
                showBadgesModal = false,
                showChallengeFriendSheet = false,
                showTikTokGuideModal = false
            )
        }
        startScreenTimer()
    }

    fun startDailyChallenge() {
        val todayInfo = DailyChallengeProvider.todayChallenge()
        if (_uiState.value.dailyChallengeCompletedToday) {
            return
        }
        val dailyTerms = todayInfo.terms
        _uiState.update {
            it.copy(
                phase = GamePhase.PLAYING,
                isDailyChallengeMode = true,
                dailyChallenge = todayInfo,
                currentScreen = 1,
                totalScreens = DAILY_TOTAL_SCREENS,
                score = 0,
                correctAnswersCount = 0,
                timeRemaining = SCREEN_SECONDS,
                hearts = INITIAL_HEARTS,
                maxHearts = INITIAL_HEARTS,
                arabicTerms = dailyTerms.shuffled(),
                englishTerms = dailyTerms.shuffled(),
                matchedTermIds = emptySet(),
                selectedArabicId = null,
                selectedEnglishId = null,
                wrongFlashLink = null,
                feedbackBanner = FeedbackBanner(
                    message = "${todayInfo.title} — نقاط مضاعفة + 100 نقطة إضافية!",
                    isPositive = true
                ),
                activeHint = null,
                isStageComplete = false,
                completedAllScreens = false,
                isNewHighScore = false,
                newlyUnlockedBadges = emptyList(),
                meaningSheetTerms = null,
                meaningFocusedTermId = null,
                isDictionaryOpen = false,
                showLeaderboardModal = false,
                showBadgesModal = false,
                showChallengeFriendSheet = false,
                showTikTokGuideModal = false
            )
        }
        startScreenTimer()
    }

    fun returnHome() {
        timerJob?.cancel()
        wrongFlashJob?.cancel()
        feedbackJob?.cancel()
        _uiState.update {
            it.copy(
                phase = GamePhase.HOME,
                meaningSheetTerms = null,
                meaningFocusedTermId = null,
                isDictionaryOpen = false,
                showChallengeFriendSheet = false,
                showTikTokGuideModal = false
            )
        }
    }

    fun updateProfile(name: String, specialty: String) {
        viewModelScope.launch {
            highScoreRepository.updateProfile(name, specialty)
            _uiState.update { it.copy(showProfileEditorModal = false) }
        }
    }

    fun recordReferralInvite(onRecorded: (Int) -> Unit) {
        viewModelScope.launch {
            val newCount = highScoreRepository.recordReferralInvite()
            onRecorded(newCount)
        }
    }

    fun openDictionary() = _uiState.update { it.copy(isDictionaryOpen = true) }
    fun closeDictionary() = _uiState.update { it.copy(isDictionaryOpen = false) }

    fun openChallengeFriendSheet() = _uiState.update { it.copy(showChallengeFriendSheet = true) }
    fun closeChallengeFriendSheet() = _uiState.update { it.copy(showChallengeFriendSheet = false) }

    fun openLeaderboardModal() = _uiState.update { it.copy(showLeaderboardModal = true) }
    fun closeLeaderboardModal() = _uiState.update { it.copy(showLeaderboardModal = false) }

    fun openBadgesModal() = _uiState.update { it.copy(showBadgesModal = true) }
    fun closeBadgesModal() = _uiState.update { it.copy(showBadgesModal = false) }

    fun openTikTokGuideModal() = _uiState.update { it.copy(showTikTokGuideModal = true) }
    fun closeTikTokGuideModal() = _uiState.update { it.copy(showTikTokGuideModal = false) }

    fun openProfileEditorModal() = _uiState.update { it.copy(showProfileEditorModal = true) }
    fun closeProfileEditorModal() = _uiState.update { it.copy(showProfileEditorModal = false) }

    fun openInfoModal(type: InfoModalType) = _uiState.update { it.copy(activeInfoModal = type) }
    fun closeInfoModal() = _uiState.update { it.copy(activeInfoModal = null) }

    fun dismissCurrentBadgePrompt() {
        _uiState.update { state ->
            state.copy(badgePromptQueue = state.badgePromptQueue.drop(1))
        }
    }

    fun dismissRateAppPrompt() {
        viewModelScope.launch {
            highScoreRepository.markRatePromptHandled()
            _uiState.update { it.copy(showRateAppPrompt = false) }
        }
    }

    fun onArabicSelected(termId: Int) {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYING || state.isStageComplete) return
        if (termId in state.matchedTermIds) return

        val pendingEnglishId = state.selectedEnglishId
        if (pendingEnglishId != null) {
            evaluateMatch(arabicId = termId, englishId = pendingEnglishId)
        } else {
            _uiState.update {
                it.copy(
                    selectedArabicId = if (it.selectedArabicId == termId) null else termId,
                    selectedEnglishId = null
                )
            }
        }
    }

    fun onEnglishSelected(termId: Int) {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYING || state.isStageComplete) return
        if (termId in state.matchedTermIds) return

        val pendingArabicId = state.selectedArabicId
        if (pendingArabicId != null) {
            evaluateMatch(arabicId = pendingArabicId, englishId = termId)
        } else {
            _uiState.update {
                it.copy(
                    selectedEnglishId = if (it.selectedEnglishId == termId) null else termId,
                    selectedArabicId = null
                )
            }
        }
    }

    fun onDragConnect(arabicId: Int, englishId: Int) {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYING || state.isStageComplete) return
        if (arabicId in state.matchedTermIds || englishId in state.matchedTermIds) return
        evaluateMatch(arabicId = arabicId, englishId = englishId)
    }

    private fun evaluateMatch(arabicId: Int, englishId: Int) {
        val isCorrect = arabicId == englishId
        if (isCorrect) {
            val currentState = _uiState.value
            val currentMatched = currentState.matchedTermIds + arabicId
            val stageDone = currentMatched.size >= TERMS_PER_SCREEN
            if (stageDone) {
                timerJob?.cancel()
            }

            val pointsEarned = if (currentState.isDailyChallengeMode) {
                POINTS_CORRECT_DAILY
            } else {
                POINTS_CORRECT
            }
            val bonusOnDailyFinish = if (stageDone && currentState.isDailyChallengeMode) {
                DAILY_COMPLETION_BONUS
            } else {
                0
            }
            val newScore = currentState.score + pointsEarned + bonusOnDailyFinish
            val matchedTerm = currentState.arabicTerms.firstOrNull { it.id == arabicId }

            _uiState.update { state ->
                val clearHint = if (state.activeHint?.termId == arabicId) null else state.activeHint
                state.copy(
                    score = newScore,
                    correctAnswersCount = state.correctAnswersCount + 1,
                    matchedTermIds = currentMatched,
                    selectedArabicId = null,
                    selectedEnglishId = null,
                    wrongFlashLink = null,
                    activeHint = clearHint,
                    isStageComplete = stageDone
                )
            }

            if (matchedTerm != null) {
                trackBadgesForMatch(matchedTerm, newScore)
            }

            val feedbackText = if (bonusOnDailyFinish > 0) {
                "أحسنت يا دكتور! حصلت على نقاط مضاعفة + 100 نقطة إضافية 👨‍⚕️"
            } else {
                "صح! أحسنت يا دكتور 👨‍⚕️"
            }
            showFeedback(feedbackText, isPositive = true)
        } else {
            _uiState.update { state ->
                state.copy(
                    score = maxOf(0, state.score - PENALTY_WRONG),
                    selectedArabicId = null,
                    selectedEnglishId = null,
                    wrongFlashLink = MatchLink(
                        arabicTermId = arabicId,
                        englishTermId = englishId,
                        isCorrect = false
                    )
                )
            }
            showFeedback("لا لا، ركز 😅", isPositive = false)
            wrongFlashJob?.cancel()
            wrongFlashJob = viewModelScope.launch {
                delay(900L)
                _uiState.update { it.copy(wrongFlashLink = null) }
            }
        }
    }

    private fun trackBadgesForMatch(term: MedicalTerm, newScore: Int) {
        viewModelScope.launch {
            val isHeart = term.id == 1 || term.id == 35
            val isLab = term.category == "التحاليل"
            val isEmergency = term.category == "الطوارئ"
            val isPharmacy = term.category == "الصيدلة"
            val isImmunity = term.category == "المناعة" || term.category == "الميكروبات"

            val counts = highScoreRepository.incrementCategoryMatch(
                isHeart = isHeart,
                isLab = isLab,
                isEmergency = isEmergency,
                isPharmacy = isPharmacy,
                isImmunity = isImmunity
            )

            val existing = _uiState.value.unlockedBadges
            val newlyUnlocked = mutableListOf<BadgeDefinition>()

            if (newScore >= 800 && BadgeDefinition.CONSULTANT.id !in existing) {
                newlyUnlocked.add(BadgeDefinition.CONSULTANT)
            }
            if ((counts["heart"] ?: 0) >= 3 && BadgeDefinition.CARDIOLOGIST.id !in existing) {
                newlyUnlocked.add(BadgeDefinition.CARDIOLOGIST)
            }
            if ((counts["lab"] ?: 0) >= 3 && BadgeDefinition.LAB_EXPERT.id !in existing) {
                newlyUnlocked.add(BadgeDefinition.LAB_EXPERT)
            }
            if ((counts["emergency"] ?: 0) >= 3 && BadgeDefinition.EMERGENCY_HERO.id !in existing) {
                newlyUnlocked.add(BadgeDefinition.EMERGENCY_HERO)
            }
            if ((counts["pharmacy"] ?: 0) >= 3 && BadgeDefinition.PHARMACY_PRO.id !in existing) {
                newlyUnlocked.add(BadgeDefinition.PHARMACY_PRO)
            }
            if ((counts["immunity"] ?: 0) >= 3 && BadgeDefinition.IMMUNITY_MASTER.id !in existing) {
                newlyUnlocked.add(BadgeDefinition.IMMUNITY_MASTER)
            }

            if (newlyUnlocked.isNotEmpty()) {
                highScoreRepository.unlockBadges(newlyUnlocked.map { it.id }.toSet())
                _uiState.update { state ->
                    state.copy(
                        unlockedBadges = state.unlockedBadges + newlyUnlocked.map { it.id },
                        newlyUnlockedBadges = state.newlyUnlockedBadges + newlyUnlocked,
                        badgePromptQueue = state.badgePromptQueue + newlyUnlocked
                    )
                }
            }
        }
    }

    fun nextScreen() {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYING || !state.isStageComplete) return

        if (state.currentScreen >= state.totalScreens) {
            finishGame(completedAll = true)
            return
        }

        // Show Adsterra Modal after every 2 screens (screens 2, 4, 6, 8), never in first 2 screens
        if (!state.isDailyChallengeMode &&
            state.currentScreen >= 2 &&
            state.currentScreen % 2 == 0 &&
            !state.showAdsterraModal
        ) {
            _uiState.update {
                it.copy(
                    showAdsterraModal = true,
                    adsterraPendingNextScreen = true
                )
            }
            return
        }

        advanceToNextScreenInternal()
    }

    fun dismissAdsterraModal() {
        val pendingNext = _uiState.value.adsterraPendingNextScreen
        _uiState.update {
            it.copy(
                showAdsterraModal = false,
                adsterraPendingNextScreen = false
            )
        }
        if (pendingNext) {
            advanceToNextScreenInternal()
        }
    }

    private fun advanceToNextScreenInternal() {
        val state = _uiState.value
        val nextNumber = state.currentScreen + 1
        val nextTerms = pickFiveDistinctTerms()
        _uiState.update {
            it.copy(
                currentScreen = nextNumber,
                timeRemaining = SCREEN_SECONDS,
                arabicTerms = nextTerms.shuffled(),
                englishTerms = nextTerms.shuffled(),
                matchedTermIds = emptySet(),
                selectedArabicId = null,
                selectedEnglishId = null,
                wrongFlashLink = null,
                feedbackBanner = null,
                activeHint = null,
                isStageComplete = false
            )
        }
        startScreenTimer()
    }

    fun speakSelectedOrNextEnglish() {
        val state = _uiState.value
        val targetTerm = when {
            state.selectedEnglishId != null ->
                state.englishTerms.firstOrNull { it.id == state.selectedEnglishId }
            state.selectedArabicId != null ->
                state.arabicTerms.firstOrNull { it.id == state.selectedArabicId }
            else ->
                state.englishTerms.firstOrNull { it.id !in state.matchedTermIds }
                    ?: state.englishTerms.firstOrNull()
        }
        if (targetTerm != null) {
            speakEnglishTerm(targetTerm.english)
        }
    }

    fun speakEnglishTerm(englishText: String) {
        val spoken = ttsManager.speak(englishText)
        if (!spoken && _uiState.value.phase == GamePhase.PLAYING) {
            showFeedback("النطق غير متاح حالياً على هذا الجهاز، يمكنك مواصلة اللعب", isPositive = true)
        }
    }

    fun openMeaningSheet() {
        val state = _uiState.value
        val focusedId = state.selectedEnglishId
            ?: state.selectedArabicId
            ?: state.arabicTerms.firstOrNull { it.id !in state.matchedTermIds }?.id
            ?: state.arabicTerms.firstOrNull()?.id

        _uiState.update {
            it.copy(
                meaningSheetTerms = it.arabicTerms,
                meaningFocusedTermId = focusedId
            )
        }
    }

    fun closeMeaningSheet() {
        _uiState.update {
            it.copy(
                meaningSheetTerms = null,
                meaningFocusedTermId = null
            )
        }
    }

    fun useHint() {
        val state = _uiState.value
        if (state.phase != GamePhase.PLAYING || state.isStageComplete) return

        val targetTerm = when {
            state.selectedArabicId != null && state.selectedArabicId !in state.matchedTermIds ->
                state.arabicTerms.firstOrNull { it.id == state.selectedArabicId }
            else ->
                state.arabicTerms.firstOrNull { it.id !in state.matchedTermIds }
        } ?: return

        val englishWord = targetTerm.english.trim()
        val firstLetter = englishWord.firstOrNull() ?: return
        val masked = buildString {
            englishWord.forEachIndexed { idx, ch ->
                when {
                    idx == 0 -> append(ch)
                    ch == ' ' || ch == '-' -> append("  ")
                    else -> append("_ ")
                }
            }
        }.trim()

        _uiState.update {
            it.copy(
                score = maxOf(0, it.score - PENALTY_HINT),
                selectedArabicId = targetTerm.id,
                selectedEnglishId = null,
                activeHint = HintReveal(
                    termId = targetTerm.id,
                    arabicText = targetTerm.arabic,
                    firstLetter = firstLetter,
                    maskedPreview = masked
                )
            )
        }
        showFeedback(
            "تلميح: يبدأ المصطلح الإنجليزي لـ «${targetTerm.arabic}» بحرف $firstLetter",
            isPositive = true
        )
    }

    private fun startScreenTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value
                if (current.phase != GamePhase.PLAYING || current.isStageComplete) {
                    break
                }
                val nextTime = current.timeRemaining - 1
                if (nextTime > 0) {
                    _uiState.update { it.copy(timeRemaining = nextTime) }
                } else {
                    handleTimeExpired()
                    break
                }
            }
        }
    }

    private fun handleTimeExpired() {
        val state = _uiState.value
        val remainingHearts = state.hearts - 1
        if (remainingHearts <= 0) {
            _uiState.update { it.copy(hearts = 0, timeRemaining = 0) }
            finishGame(completedAll = false)
            return
        }

        if (state.currentScreen >= state.totalScreens) {
            _uiState.update { it.copy(hearts = remainingHearts, timeRemaining = 0) }
            finishGame(completedAll = true)
            return
        }

        val nextNumber = state.currentScreen + 1
        val nextTerms = pickFiveDistinctTerms()
        _uiState.update {
            it.copy(
                hearts = remainingHearts,
                currentScreen = nextNumber,
                timeRemaining = SCREEN_SECONDS,
                arabicTerms = nextTerms.shuffled(),
                englishTerms = nextTerms.shuffled(),
                matchedTermIds = emptySet(),
                selectedArabicId = null,
                selectedEnglishId = null,
                wrongFlashLink = null,
                activeHint = null,
                isStageComplete = false
            )
        }
        showFeedback("انتهى الوقت! خسرت قلباً 💔 وانتقلت للشاشة التالية", isPositive = false)
        startScreenTimer()
    }

    private fun finishGame(completedAll: Boolean) {
        timerJob?.cancel()
        val state = _uiState.value
        val finalScore = state.score
        val completedDailyDate = if (completedAll && state.isDailyChallengeMode) {
            state.dailyChallenge.dateKey
        } else {
            null
        }

        viewModelScope.launch {
            val extraBadges = mutableListOf<BadgeDefinition>()
            if (finalScore >= 800 && BadgeDefinition.CONSULTANT.id !in state.unlockedBadges) {
                extraBadges.add(BadgeDefinition.CONSULTANT)
            }
            if (completedDailyDate != null && BadgeDefinition.DAILY_CHAMPION.id !in state.unlockedBadges) {
                extraBadges.add(BadgeDefinition.DAILY_CHAMPION)
            }
            if (extraBadges.isNotEmpty()) {
                highScoreRepository.unlockBadges(extraBadges.map { it.id }.toSet())
            }

            val (isNewRecord, totalGames) = highScoreRepository.recordGameResult(
                finalScore = finalScore,
                completedDailyDate = completedDailyDate
            )

            _uiState.update {
                it.copy(
                    phase = GamePhase.RESULT,
                    completedAllScreens = completedAll,
                    isNewHighScore = isNewRecord,
                    highScore = maxOf(it.highScore, finalScore),
                    dailyChallengeCompletedToday = it.dailyChallengeCompletedToday || completedDailyDate != null,
                    unlockedBadges = it.unlockedBadges + extraBadges.map { b -> b.id },
                    newlyUnlockedBadges = it.newlyUnlockedBadges + extraBadges,
                    badgePromptQueue = it.badgePromptQueue + extraBadges,
                    showRateAppPrompt = totalGames >= 3 && !ratePromptAlreadyHandled,
                    showAdsterraModal = completedAll,
                    adsterraPendingNextScreen = false,
                    meaningSheetTerms = null,
                    meaningFocusedTermId = null
                )
            }
        }
    }

    private fun showFeedback(message: String, isPositive: Boolean) {
        val banner = FeedbackBanner(message = message, isPositive = isPositive)
        _uiState.update { it.copy(feedbackBanner = banner) }
        feedbackJob?.cancel()
        feedbackJob = viewModelScope.launch {
            delay(2300L)
            _uiState.update { state ->
                if (state.feedbackBanner?.id == banner.id) {
                    state.copy(feedbackBanner = null)
                } else {
                    state
                }
            }
        }
    }

    private fun pickFiveDistinctTerms(): List<MedicalTerm> {
        val allShuffled = MedicalTermsDatabase.allTerms.shuffled()
        val unseen = allShuffled.filter { it.id !in usedTermIdsInSession }
        val pool = if (unseen.size >= TERMS_PER_SCREEN) unseen else allShuffled

        val picked = mutableListOf<MedicalTerm>()
        val seenArabic = mutableSetOf<String>()
        val seenEnglish = mutableSetOf<String>()

        for (term in pool) {
            if (term.arabic !in seenArabic && term.english !in seenEnglish) {
                picked.add(term)
                seenArabic.add(term.arabic)
                seenEnglish.add(term.english)
                if (picked.size == TERMS_PER_SCREEN) break
            }
        }

        if (picked.size < TERMS_PER_SCREEN) {
            for (term in allShuffled) {
                if (term.id !in picked.map { it.id } &&
                    term.arabic !in seenArabic &&
                    term.english !in seenEnglish
                ) {
                    picked.add(term)
                    seenArabic.add(term.arabic)
                    seenEnglish.add(term.english)
                    if (picked.size == TERMS_PER_SCREEN) break
                }
            }
        }

        picked.forEach { usedTermIdsInSession.add(it.id) }
        return picked
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        ttsManager.shutdown()
    }
}
