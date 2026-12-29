package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BadgeDefinition
import com.example.model.DoctorRank
import com.example.model.GamePhase
import com.example.model.GameUiState
import com.example.model.InfoModalType
import com.example.share.ShareHelper
import com.example.share.SharePlatform
import com.example.ui.theme.EmeraldPulse

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay

@Composable
fun MedicalBackgroundMotif(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(0.08f)
    ) {
        Text(
            text = "🩺",
            fontSize = 56.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 18.dp, y = 44.dp)
        )
        Text(
            text = "💊",
            fontSize = 48.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-22).dp, y = 130.dp)
        )
        Text(
            text = "🧬",
            fontSize = 54.sp,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 24.dp, y = 40.dp)
        )
        Text(
            text = "🩺",
            fontSize = 52.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-24).dp, y = (-120).dp)
        )
        Text(
            text = "💊",
            fontSize = 46.sp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 32.dp, y = (-70).dp)
        )
    }
}

@Composable
fun AdsterraInterstitialModal(
    onDismiss: () -> Unit
) {
    // هنا ضع كود Adsterra الخاص بك - الإعلان يظهر داخل Modal فقط، ولا يفتح متصفحاً خارجياً
    // <div id="adsterra-ad">مساحة إعلانية - Adsterra</div>
    var secondsElapsed by remember { mutableStateOf(0) }
    val skipWaitSeconds = 5
    val autoCloseSeconds = 10
    val remainingToSkip = (skipWaitSeconds - secondsElapsed).coerceAtLeast(0)
    val remainingToAutoClose = (autoCloseSeconds - secondsElapsed).coerceAtLeast(0)

    LaunchedEffect(Unit) {
        while (secondsElapsed < autoCloseSeconds) {
            delay(1000L)
            secondsElapsed += 1
        }
        onDismiss()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                    .testTag("adsterra_modal")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "إغلاق تلقائي خلال $remainingToAutoClose ث",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .testTag("adsterra_close_x_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "إغلاق الإعلان"
                            )
                        }
                    }

                    // Internal Adsterra Container (no target="_blank", no window.open, no external browser)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .border(
                                1.5.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                RoundedCornerShape(18.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = "🩺 💊 🧬", fontSize = 32.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "مساحة إعلانية - Adsterra",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "إعلان داخلي متوافق - لا يغادر اللعبة",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        enabled = remainingToSkip == 0,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("adsterra_skip_button")
                    ) {
                        Text(
                            text = if (remainingToSkip > 0) {
                                "تخطي الإعلان بعد $remainingToSkip ثواني"
                            } else {
                                "تخطي الإعلان والعودة للعبة"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdsterraAdSlot(modifier: Modifier = Modifier) {
    // هنا ضع كود Adsterra الخاص بك - الإعلان يظهر داخل Modal فقط، ولا يفتح متصفحاً خارجياً
    // <div id="adsterra-ad">مساحة إعلانية - Adsterra</div>
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                RoundedCornerShape(12.dp)
            )
            .testTag("adsterra_ad_slot")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "مساحة إعلانية - Adsterra",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ChallengeFriendButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    label: String = "تحدي صاحبك"
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = if (compact) 8.dp else 14.dp,
            vertical = 12.dp
        ),
        modifier = modifier.testTag("challenge_friend_button")
    ) {
        Icon(
            imageVector = Icons.Rounded.Share,
            contentDescription = null,
            modifier = Modifier.size(if (compact) 16.dp else 18.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = if (compact) 15.sp else 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeFriendSheet(
    state: GameUiState,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val shareScore = when {
        state.phase == GamePhase.PLAYING || state.phase == GamePhase.RESULT -> state.score
        state.highScore > 0 -> state.highScore
        else -> 600
    }
    val rankTitle = DoctorRank.fromScore(shareScore).titleAr
    val message = remember(shareScore, rankTitle, state.playerName) {
        ShareHelper.buildChallengeMessage(shareScore, rankTitle, state.playerName)
    }

    LaunchedEffect(message) {
        ShareHelper.copyToClipboard(context, "رسالة التحدي", message)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تحدي صاحبك 🩺🔥",
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Button(
                    onClick = {
                        ShareHelper.copyToClipboard(context, "رسالة التحدي", message)
                        Toast.makeText(context, "تم نسخ رسالة التحدي!", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("copy_challenge_message_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("نسخ الرسالة", fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { ShareHelper.shareText(context, message, SharePlatform.WHATSAPP) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPulse,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("واتساب", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { ShareHelper.shareText(context, message, SharePlatform.FACEBOOK) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1877F2),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("فيسبوك", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            ShareHelper.copyToClipboard(context, "رابط التحدي", message)
                            ShareHelper.shareText(context, message, SharePlatform.TIKTOK)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF111827),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("تيك توك", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardModal(
    state: GameUiState,
    onBeFirstClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "أبطال الطب 🏆",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                    }
                }

                Text(
                    text = "أعلى 10 نتائج محفوظة على جهازك",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (state.leaderboard.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "لا توجد نتائج مسجلة بعد",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "ابدأ التحدي الآن لتسجل اسمك وتخصصك في صدارة أبطال الطب!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                    ) {
                        itemsIndexed(state.leaderboard) { index, entry ->
                            val isTop1 = index == 0
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isTop1) {
                                    Color(0xFFFEF3C7)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (isTop1) Color(0xFFD97706) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                        RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isTop1) Color(0xFFD97706) else MaterialTheme.colorScheme.primary
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${index + 1}",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = entry.playerName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color(0xFF0F242C)
                                            )
                                            Text(
                                                text = "${entry.specialty} • ${entry.rankTitle}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color(0xFF4F6770),
                                                fontSize = 12.sp
                                            )
                                        }
                                    }

                                    Text(
                                        text = "${entry.score} نقطة",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onBeFirstClick,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("be_first_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("أنا داير أكون الأول", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BadgesModal(
    unlockedBadges: Set<String>,
    onShareBadge: (BadgeDefinition) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MilitaryTech,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "الشارات والإنجازات 🎖️",
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                ) {
                    itemsIndexed(BadgeDefinition.entries) { _, badge ->
                        val isUnlocked = badge.id in unlockedBadges
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isUnlocked) {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (isUnlocked) EmeraldPulse else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                    RoundedCornerShape(16.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (isUnlocked) badge.emoji else "🔒",
                                        fontSize = 28.sp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = badge.titleAr,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = badge.descriptionAr,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp
                                        )
                                    }
                                }

                                if (isUnlocked) {
                                    TextButton(onClick = { onShareBadge(badge) }) {
                                        Text("شارك شارتك", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeUnlockedDialog(
    badge: BadgeDefinition,
    onShareBadge: (BadgeDefinition) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "مبروك! فتحت شارة جديدة 🎖️ شاركها مع صحابك",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = badge.emoji, fontSize = 52.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = badge.titleAr,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = badge.descriptionAr,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onShareBadge(badge)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPulse,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("share_badge_button")
            ) {
                Text("شارك شارتك", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("متابعة")
            }
        }
    )
}

@Composable
fun TikTokGuideDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hashtags = """
        #تحدي_المصطلحات_الطبية
        #طب
        #تمريض
        #مختبرات
    """.trimIndent()

    LaunchedEffect(Unit) {
        ShareHelper.copyToClipboard(context, "هاشتاقات تيك توك", hashtags)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "اعمل فيديو تيك توك 📱",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "صوّر الشاشة وانت بتلعب، واكتب: تحدي المصطلحات الطبية - أنت طالب طب ولا تمريض؟",
                    style = MaterialTheme.typography.bodyLarge
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = hashtags,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Text(
                    text = "تم نسخ الهاشتاقات تلقائياً للحافظة!",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldPulse
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    ShareHelper.copyToClipboard(context, "هاشتاقات تيك توك", hashtags)
                    ShareHelper.shareText(
                        context,
                        "تحدي المصطلحات الطبية - أنت طالب طب ولا تمريض؟\n$hashtags",
                        SharePlatform.TIKTOK
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1D4ED8),
                    contentColor = Color.White
                )
            ) {
                Text("فتح تيك توك", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileEditorDialog(
    currentName: String,
    currentSpecialty: String,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var specialty by remember { mutableStateOf(currentSpecialty) }
    val specialties = listOf("طب بشري", "تمريض", "صيدلة", "مختبرات", "طب أسنان", "مهتم بالمجال الطبي")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("بيانات اللاعب", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسمك") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("التخصص:", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    specialties.forEach { item ->
                        FilterChip(
                            selected = specialty == item,
                            onClick = { specialty = item },
                            label = { Text(item) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, specialty) }) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun RateAppDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(38.dp)
            )
        },
        title = {
            Text(
                text = "عجبتك اللعبة؟ قيّمنا 5 نجوم وشاركها مع صحابك",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    ShareHelper.openPlayStoreForRating(context)
                    onDismiss()
                },
                modifier = Modifier.testTag("rate_app_confirm_button")
            ) {
                Text("قيّم", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onDismiss) {
                    Text("لاحقاً")
                }
                OutlinedButton(
                    onClick = {
                        ShareHelper.shareText(
                            context,
                            ShareHelper.buildChallengeMessage(600, "استشاري"),
                            SharePlatform.WHATSAPP
                        )
                        onDismiss()
                    },
                    modifier = Modifier.testTag("rate_app_share_button")
                ) {
                    Text("شارك")
                }
            }
        }
    )
}

@Composable
fun InfoLegalModalDialog(
    type: InfoModalType,
    onDismiss: () -> Unit
) {
    val (title, body) = when (type) {
        InfoModalType.PRIVACY_POLICY -> "سياسة الخصوصية" to
            "نحن نحترم خصوصيتك. هذا التطبيق لا يجمع أي بيانات شخصية، ولا يطلب اسمك الحقيقي، ولا رقم هاتفك. كل النتائج والنقاط تُحفظ فقط في جهازك، في localStorage. الإعلانات التي تظهر داخل التطبيق قد تستخدم ملفات تعريف الارتباط لتحسين تجربتك. باستخدامك للتطبيق، أنت توافق على هذه السياسة."

        InfoModalType.ABOUT_US -> "من نحن" to
            "تحدي المصطلحات الطبية هو لعبة تعليمية وترفيهية، هدفها أن نساعد طلاب الطب والتمريض والمختبرات والصيدلة على حفظ المصطلحات الطبية بالعربي والانجليزي، بطريقة ممتعة وسريعة. نحن نؤمن أن التعلم باللعب أفضل من الحفظ. صُمم هذا التطبيق بحب لطلاب الطب، في كل مكان."

        InfoModalType.CONTACT_US -> "اتصل بنا" to
            "نحب نسمع رأيك! لو عندك مصطلح طبي داير تضيفو، أو لقيت مشكلة في التطبيق، أو عندك فكرة لتحدي جديد، راسلنا عبر أزرار المشاركة في التطبيق، أو عبر حساباتنا في تيك توك وفيسبوك. شكرا لأنك بتلعب معنا."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 26.sp
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("حسناً")
            }
        }
    )
}
