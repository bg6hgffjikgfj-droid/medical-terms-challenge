package com.example.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DoctorRank
import com.example.model.GameUiState
import com.example.share.ShareHelper
import com.example.share.SharePlatform
import com.example.ui.theme.ClinicalTeal
import com.example.ui.theme.ClinicalTealDark
import com.example.ui.theme.EmeraldPulse

@Composable
fun ResultScreen(
    state: GameUiState,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit,
    onChallengeFriend: () -> Unit,
    onOpenTikTokGuide: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenBadges: () -> Unit
) {
    BackHandler(onBack = onBackHome)

    val context = LocalContext.current
    val rank = DoctorRank.fromScore(state.score)
    val scrollState = rememberScrollState()
    var savedImageUri by remember { mutableStateOf<Uri?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        MedicalBackgroundMotif()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 580.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(118.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_doctor_trophy),
                        contentDescription = "كأس التميز الطبي",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (state.completedAllScreens) {
                        stringResource(R.string.win_title)
                    } else {
                        stringResource(R.string.hearts_out_title)
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("result_title")
                )

                if (state.isNewHighScore && state.score > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFEF3C7),
                        modifier = Modifier.border(1.dp, Color(0xFFD97706), RoundedCornerShape(50))
                    ) {
                        Text(
                            text = "رقم قياسي جديد! 🏆",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF92400E),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Shareable Result Card Preview
                ShareableResultCardPreview(
                    playerName = state.playerName,
                    specialty = state.playerSpecialty,
                    score = state.score,
                    rank = rank,
                    correctCount = state.correctAnswersCount
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Download & Share PNG Card Button
                Button(
                    onClick = {
                        val result = ShareHelper.renderAndSaveShareCardPng(
                            context = context,
                            playerName = state.playerName,
                            specialty = state.playerSpecialty,
                            score = state.score,
                            rankTitle = rank.titleAr,
                            correctCount = state.correctAnswersCount
                        )
                        if (result != null) {
                            savedImageUri = result.shareUri
                            Toast.makeText(
                                context,
                                if (result.savedToGallery) {
                                    "تم حفظ بطاقة النتيجة كصورة PNG على هاتفك!"
                                } else {
                                    "تم تجهيز بطاقة النتيجة للمشاركة!"
                                },
                                Toast.LENGTH_SHORT
                            ).show()
                            ShareHelper.shareImageToPlatform(
                                context = context,
                                imageUri = result.shareUri,
                                caption = "تحدي المصطلحات الطبية - العب أنت كمان! ${ShareHelper.appPlayLink(state.playerName)}"
                            )
                        } else {
                            Toast.makeText(context, "تعذر إنشاء الصورة", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ClinicalTealDark,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("download_share_card_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "حمّل صورتك وشاركها",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Direct PNG Share buttons if image already rendered
                val readyUri = savedImageUri
                if (readyUri != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                ShareHelper.shareImageToPlatform(
                                    context,
                                    readyUri,
                                    "تحدي المصطلحات الطبية - العب أنت كمان!",
                                    SharePlatform.WHATSAPP
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("واتساب") }
                        OutlinedButton(
                            onClick = {
                                ShareHelper.shareImageToPlatform(
                                    context,
                                    readyUri,
                                    "تحدي المصطلحات الطبية - العب أنت كمان!",
                                    SharePlatform.FACEBOOK
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("فيسبوك") }
                        OutlinedButton(
                            onClick = {
                                ShareHelper.shareImageToPlatform(
                                    context,
                                    readyUri,
                                    "تحدي المصطلحات الطبية - العب أنت كمان!",
                                    SharePlatform.TIKTOK
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("تيك توك") }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Big Blue TikTok Video Button
                Button(
                    onClick = onOpenTikTokGuide,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1D4ED8),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("tiktok_video_button")
                ) {
                    Icon(Icons.Rounded.VideoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "اعمل فيديو تيك توك 📱",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Challenge Friend + WhatsApp Share Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChallengeFriendButton(
                        onClick = onChallengeFriend,
                        compact = false,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    )

                    Button(
                        onClick = {
                            val msg = ShareHelper.buildChallengeMessage(
                                state.score,
                                rank.titleAr,
                                state.playerName
                            )
                            ShareHelper.shareText(context, msg, SharePlatform.WHATSAPP)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPulse,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("share_whatsapp_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.share_whatsapp),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Play Again Button
                Button(
                    onClick = onPlayAgain,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("play_again_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.play_again),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Leaderboard & Badges shortcuts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenLeaderboard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFD97706))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("أبطال الطب 🏆", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onOpenBadges,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.MilitaryTech, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("الشارات 🎖️", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Adsterra Ad Slot on Win/Result Screen
                AdsterraAdSlot()

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onBackHome,
                    modifier = Modifier.testTag("result_home_button")
                ) {
                    Icon(imageVector = Icons.Rounded.Home, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.back_home),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun ShareableResultCardPreview(
    playerName: String,
    specialty: String,
    score: Int,
    rank: DoctorRank,
    correctCount: Int
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, ClinicalTeal.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
            .testTag("share_card_preview")
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(ClinicalTealDark, ClinicalTeal, EmeraldPulse)
                        )
                    )
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "تحدي المصطلحات الطبية - العب أنت كمان",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_doctor_avatar),
                    contentDescription = "صورة طبيب",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, ClinicalTeal, CircleShape)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = playerName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "التخصص: $specialty",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${rank.titleAr} ${rank.badgeEmoji}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("result_rank_badge")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBox(
                        label = "عدد النقاط",
                        value = "$score نقطة",
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        label = "إجابات صحيحة",
                        value = "$correctCount مصطلح",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
