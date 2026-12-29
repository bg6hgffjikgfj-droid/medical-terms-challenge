package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GamePhase
import com.example.share.ShareHelper
import com.example.share.SharePlatform
import com.example.ui.AdsterraInterstitialModal
import com.example.ui.BadgeUnlockedDialog
import com.example.ui.BadgesModal
import com.example.ui.ChallengeFriendSheet
import com.example.ui.GameScreen
import com.example.ui.HomeScreen
import com.example.ui.InfoLegalModalDialog
import com.example.ui.LeaderboardModal
import com.example.ui.MeaningBottomSheet
import com.example.ui.ProfileEditorDialog
import com.example.ui.RateAppDialog
import com.example.ui.ResultScreen
import com.example.ui.TermDictionarySheet
import com.example.ui.TikTokGuideDialog
import com.example.ui.theme.MedicalChallengeTheme
import com.example.viewmodel.MedicalGameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MedicalChallengeTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val context = LocalContext.current
                    val viewModel: MedicalGameViewModel = viewModel()
                    val state by viewModel.uiState.collectAsStateWithLifecycle()

                    AnimatedContent(
                        targetState = state.phase,
                        transitionSpec = {
                            (slideInHorizontally(animationSpec = tween(260)) { it } + fadeIn(tween(220)))
                                .togetherWith(
                                    slideOutHorizontally(animationSpec = tween(260)) { -it } + fadeOut(tween(180))
                                )
                        },
                        label = "gamePhaseSlide"
                    ) { phase ->
                        when (phase) {
                            GamePhase.HOME -> {
                                HomeScreen(
                                    state = state,
                                    onStartChallenge = viewModel::startChallenge,
                                    onStartDailyChallenge = viewModel::startDailyChallenge,
                                    onOpenDictionary = viewModel::openDictionary,
                                    onOpenChallengeFriend = viewModel::openChallengeFriendSheet,
                                    onOpenLeaderboard = viewModel::openLeaderboardModal,
                                    onOpenBadges = viewModel::openBadgesModal,
                                    onEditProfile = viewModel::openProfileEditorModal,
                                    onRecordReferralInvite = viewModel::recordReferralInvite,
                                    onOpenInfoModal = viewModel::openInfoModal
                                )
                            }

                            GamePhase.PLAYING -> {
                                GameScreen(
                                    state = state,
                                    onBackHome = viewModel::returnHome,
                                    onSelectArabic = viewModel::onArabicSelected,
                                    onSelectEnglish = viewModel::onEnglishSelected,
                                    onDragConnect = viewModel::onDragConnect,
                                    onSpeakSelected = viewModel::speakSelectedOrNextEnglish,
                                    onSpeakTerm = viewModel::speakEnglishTerm,
                                    onShowMeaning = viewModel::openMeaningSheet,
                                    onUseHint = viewModel::useHint,
                                    onChallengeFriend = viewModel::openChallengeFriendSheet,
                                    onNextScreen = viewModel::nextScreen
                                )
                            }

                            GamePhase.RESULT -> {
                                ResultScreen(
                                    state = state,
                                    onPlayAgain = viewModel::startChallenge,
                                    onBackHome = viewModel::returnHome,
                                    onChallengeFriend = viewModel::openChallengeFriendSheet,
                                    onOpenTikTokGuide = viewModel::openTikTokGuideModal,
                                    onOpenLeaderboard = viewModel::openLeaderboardModal,
                                    onOpenBadges = viewModel::openBadgesModal
                                )
                            }
                        }
                    }

                    val meaningTerms = state.meaningSheetTerms
                    if (meaningTerms != null) {
                        MeaningBottomSheet(
                            terms = meaningTerms,
                            focusedTermId = state.meaningFocusedTermId,
                            onSpeakTerm = viewModel::speakEnglishTerm,
                            onDismiss = viewModel::closeMeaningSheet
                        )
                    }

                    if (state.isDictionaryOpen) {
                        TermDictionarySheet(
                            onSpeakTerm = viewModel::speakEnglishTerm,
                            onDismiss = viewModel::closeDictionary
                        )
                    }

                    if (state.showChallengeFriendSheet) {
                        ChallengeFriendSheet(
                            state = state,
                            onDismiss = viewModel::closeChallengeFriendSheet
                        )
                    }

                    if (state.showLeaderboardModal) {
                        LeaderboardModal(
                            state = state,
                            onBeFirstClick = {
                                viewModel.closeLeaderboardModal()
                                viewModel.startChallenge()
                            },
                            onDismiss = viewModel::closeLeaderboardModal
                        )
                    }

                    if (state.showBadgesModal) {
                        BadgesModal(
                            unlockedBadges = state.unlockedBadges,
                            onShareBadge = { badge ->
                                ShareHelper.shareText(
                                    context,
                                    "فتحت شارة جديدة «${badge.titleAr} ${badge.emoji}» في تحدي المصطلحات الطبية! ${ShareHelper.appPlayLink(state.playerName)}",
                                    SharePlatform.WHATSAPP
                                )
                            },
                            onDismiss = viewModel::closeBadgesModal
                        )
                    }

                    val nextBadgePrompt = state.badgePromptQueue.firstOrNull()
                    if (nextBadgePrompt != null && !state.showAdsterraModal) {
                        BadgeUnlockedDialog(
                            badge = nextBadgePrompt,
                            onShareBadge = { badge ->
                                ShareHelper.shareText(
                                    context,
                                    "مبروك! فتحت شارة «${badge.titleAr} ${badge.emoji}» في تحدي المصطلحات الطبية! ${ShareHelper.appPlayLink(state.playerName)}",
                                    SharePlatform.WHATSAPP
                                )
                            },
                            onDismiss = viewModel::dismissCurrentBadgePrompt
                        )
                    }

                    if (state.showTikTokGuideModal) {
                        TikTokGuideDialog(onDismiss = viewModel::closeTikTokGuideModal)
                    }

                    if (state.showProfileEditorModal) {
                        ProfileEditorDialog(
                            currentName = state.playerName,
                            currentSpecialty = state.playerSpecialty,
                            onSave = viewModel::updateProfile,
                            onDismiss = viewModel::closeProfileEditorModal
                        )
                    }

                    if (state.showRateAppPrompt && nextBadgePrompt == null && !state.showAdsterraModal) {
                        RateAppDialog(onDismiss = viewModel::dismissRateAppPrompt)
                    }

                    if (state.showAdsterraModal) {
                        AdsterraInterstitialModal(
                            onDismiss = viewModel::dismissAdsterraModal
                        )
                    }

                    val infoType = state.activeInfoModal
                    if (infoType != null) {
                        InfoLegalModalDialog(
                            type = infoType,
                            onDismiss = viewModel::closeInfoModal
                        )
                    }
                }
            }
        }
    }
}
