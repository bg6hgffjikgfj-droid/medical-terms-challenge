package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DoctorRank
import com.example.model.LeaderboardEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gamePrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "medical_challenge_prefs"
)

data class StoredStats(
    val highScore: Int = 0,
    val gamesPlayed: Int = 0,
    val playerName: String = "د. البطل",
    val playerSpecialty: String = "طب بشري",
    val referralCount: Int = 0,
    val pendingBonusPoints: Int = 0,
    val pendingBonusHearts: Int = 0,
    val lastDailyCompletedDate: String = "",
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val unlockedBadges: Set<String> = emptySet(),
    val heartMatches: Int = 0,
    val labMatches: Int = 0,
    val emergencyMatches: Int = 0,
    val pharmacyMatches: Int = 0,
    val immunityMatches: Int = 0,
    val ratePromptHandled: Boolean = false
)

class HighScoreRepository(private val context: Context) {

    private object Keys {
        val HIGH_SCORE = intPreferencesKey("high_score")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val PLAYER_SPECIALTY = stringPreferencesKey("player_specialty")
        val REFERRAL_COUNT = intPreferencesKey("referral_count")
        val BONUS_POINTS = intPreferencesKey("bonus_points")
        val BONUS_HEARTS = intPreferencesKey("bonus_hearts")
        val LAST_DAILY_DATE = stringPreferencesKey("last_daily_date")
        val LEADERBOARD = stringPreferencesKey("leaderboard_entries")
        val UNLOCKED_BADGES = stringSetPreferencesKey("unlocked_badges")
        val HEART_MATCHES = intPreferencesKey("heart_matches")
        val LAB_MATCHES = intPreferencesKey("lab_matches")
        val EMERGENCY_MATCHES = intPreferencesKey("emergency_matches")
        val PHARMACY_MATCHES = intPreferencesKey("pharmacy_matches")
        val IMMUNITY_MATCHES = intPreferencesKey("immunity_matches")
        val RATE_PROMPT_HANDLED = booleanPreferencesKey("rate_prompt_handled")
    }

    val statsFlow: Flow<StoredStats> = context.gamePrefsDataStore.data.map { prefs ->
        StoredStats(
            highScore = prefs[Keys.HIGH_SCORE] ?: 0,
            gamesPlayed = prefs[Keys.GAMES_PLAYED] ?: 0,
            playerName = prefs[Keys.PLAYER_NAME]?.takeIf { it.isNotBlank() } ?: "د. البطل",
            playerSpecialty = prefs[Keys.PLAYER_SPECIALTY]?.takeIf { it.isNotBlank() } ?: "طب بشري",
            referralCount = prefs[Keys.REFERRAL_COUNT] ?: 0,
            pendingBonusPoints = prefs[Keys.BONUS_POINTS] ?: 0,
            pendingBonusHearts = prefs[Keys.BONUS_HEARTS] ?: 0,
            lastDailyCompletedDate = prefs[Keys.LAST_DAILY_DATE] ?: "",
            leaderboard = decodeLeaderboard(prefs[Keys.LEADERBOARD] ?: ""),
            unlockedBadges = prefs[Keys.UNLOCKED_BADGES] ?: emptySet(),
            heartMatches = prefs[Keys.HEART_MATCHES] ?: 0,
            labMatches = prefs[Keys.LAB_MATCHES] ?: 0,
            emergencyMatches = prefs[Keys.EMERGENCY_MATCHES] ?: 0,
            pharmacyMatches = prefs[Keys.PHARMACY_MATCHES] ?: 0,
            immunityMatches = prefs[Keys.IMMUNITY_MATCHES] ?: 0,
            ratePromptHandled = prefs[Keys.RATE_PROMPT_HANDLED] ?: false
        )
    }

    suspend fun updateProfile(name: String, specialty: String) {
        val cleanName = name.trim().replace("|", "").replace("\n", " ").ifBlank { "د. البطل" }
        val cleanSpecialty = specialty.trim().replace("|", "").replace("\n", " ").ifBlank { "طب بشري" }
        context.gamePrefsDataStore.edit { prefs ->
            prefs[Keys.PLAYER_NAME] = cleanName
            prefs[Keys.PLAYER_SPECIALTY] = cleanSpecialty
        }
    }

    suspend fun recordReferralInvite(): Int {
        var newCount = 0
        context.gamePrefsDataStore.edit { prefs ->
            val current = prefs[Keys.REFERRAL_COUNT] ?: 0
            newCount = current + 1
            prefs[Keys.REFERRAL_COUNT] = newCount
            prefs[Keys.BONUS_POINTS] = (prefs[Keys.BONUS_POINTS] ?: 0) + 50
            if (newCount % 5 == 0) {
                prefs[Keys.BONUS_HEARTS] = (prefs[Keys.BONUS_HEARTS] ?: 0) + 1
            }
        }
        return newCount
    }

    suspend fun consumeStartBonuses() {
        context.gamePrefsDataStore.edit { prefs ->
            prefs[Keys.BONUS_POINTS] = 0
            prefs[Keys.BONUS_HEARTS] = 0
        }
    }

    suspend fun incrementCategoryMatch(
        isHeart: Boolean,
        isLab: Boolean,
        isEmergency: Boolean,
        isPharmacy: Boolean,
        isImmunity: Boolean
    ): Map<String, Int> {
        val counts = mutableMapOf<String, Int>()
        context.gamePrefsDataStore.edit { prefs ->
            val heart = (prefs[Keys.HEART_MATCHES] ?: 0) + if (isHeart) 1 else 0
            val lab = (prefs[Keys.LAB_MATCHES] ?: 0) + if (isLab) 1 else 0
            val emergency = (prefs[Keys.EMERGENCY_MATCHES] ?: 0) + if (isEmergency) 1 else 0
            val pharmacy = (prefs[Keys.PHARMACY_MATCHES] ?: 0) + if (isPharmacy) 1 else 0
            val immunity = (prefs[Keys.IMMUNITY_MATCHES] ?: 0) + if (isImmunity) 1 else 0

            prefs[Keys.HEART_MATCHES] = heart
            prefs[Keys.LAB_MATCHES] = lab
            prefs[Keys.EMERGENCY_MATCHES] = emergency
            prefs[Keys.PHARMACY_MATCHES] = pharmacy
            prefs[Keys.IMMUNITY_MATCHES] = immunity

            counts["heart"] = heart
            counts["lab"] = lab
            counts["emergency"] = emergency
            counts["pharmacy"] = pharmacy
            counts["immunity"] = immunity
        }
        return counts
    }

    suspend fun unlockBadges(badgeIds: Set<String>) {
        if (badgeIds.isEmpty()) return
        context.gamePrefsDataStore.edit { prefs ->
            val existing = prefs[Keys.UNLOCKED_BADGES] ?: emptySet()
            prefs[Keys.UNLOCKED_BADGES] = existing + badgeIds
        }
    }

    suspend fun recordGameResult(
        finalScore: Int,
        completedDailyDate: String? = null
    ): Pair<Boolean, Int> {
        var isNewRecord = false
        var totalGamesPlayed = 0
        context.gamePrefsDataStore.edit { prefs ->
            val currentHigh = prefs[Keys.HIGH_SCORE] ?: 0
            if (finalScore > currentHigh) {
                prefs[Keys.HIGH_SCORE] = finalScore
                isNewRecord = true
            }
            val played = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
            prefs[Keys.GAMES_PLAYED] = played
            totalGamesPlayed = played

            if (!completedDailyDate.isNullOrBlank()) {
                prefs[Keys.LAST_DAILY_DATE] = completedDailyDate
            }

            val name = prefs[Keys.PLAYER_NAME]?.takeIf { it.isNotBlank() } ?: "د. البطل"
            val specialty = prefs[Keys.PLAYER_SPECIALTY]?.takeIf { it.isNotBlank() } ?: "طب بشري"
            val entry = LeaderboardEntry(
                playerName = name,
                specialty = specialty,
                score = finalScore,
                rankTitle = DoctorRank.fromScore(finalScore).titleAr,
                timestamp = System.currentTimeMillis()
            )
            val currentList = decodeLeaderboard(prefs[Keys.LEADERBOARD] ?: "")
            val updatedTop10 = (currentList + entry)
                .sortedWith(compareByDescending<LeaderboardEntry> { it.score }.thenByDescending { it.timestamp })
                .take(10)
            prefs[Keys.LEADERBOARD] = encodeLeaderboard(updatedTop10)
        }
        return isNewRecord to totalGamesPlayed
    }

    suspend fun markRatePromptHandled() {
        context.gamePrefsDataStore.edit { prefs ->
            prefs[Keys.RATE_PROMPT_HANDLED] = true
        }
    }

    private fun encodeLeaderboard(entries: List<LeaderboardEntry>): String =
        entries.joinToString("\n") {
            "${it.playerName}|${it.specialty}|${it.score}|${it.rankTitle}|${it.timestamp}"
        }

    private fun decodeLeaderboard(raw: String): List<LeaderboardEntry> {
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 5) return@mapNotNull null
            val score = parts[2].toIntOrNull() ?: return@mapNotNull null
            val ts = parts[4].toLongOrNull() ?: 0L
            LeaderboardEntry(
                playerName = parts[0],
                specialty = parts[1],
                score = score,
                rankTitle = parts[3],
                timestamp = ts
            )
        }
    }
}
