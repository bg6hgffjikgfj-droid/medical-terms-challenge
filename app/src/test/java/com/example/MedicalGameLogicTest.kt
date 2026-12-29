package com.example

import com.example.model.BadgeDefinition
import com.example.model.DailyChallengeProvider
import com.example.model.DoctorRank
import com.example.model.MedicalTermsDatabase
import com.example.share.ShareHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicalGameLogicTest {

    @Test
    fun `medical terms database contains all 60 terms with examples`() {
        val terms = MedicalTermsDatabase.allTerms
        assertEquals(60, terms.size)
        assertEquals(60, terms.map { it.id }.toSet().size)
        assertEquals(60, terms.map { it.english }.toSet().size)
        assertTrue(terms.all { it.arabic.isNotBlank() && it.english.isNotBlank() && it.example.isNotBlank() })
    }

    @Test
    fun `doctor rank thresholds match specification`() {
        assertEquals(DoctorRank.CONSULTANT, DoctorRank.fromScore(800))
        assertEquals(DoctorRank.CONSULTANT, DoctorRank.fromScore(1000))
        assertEquals(DoctorRank.GENERAL_PRACTITIONER, DoctorRank.fromScore(799))
        assertEquals(DoctorRank.GENERAL_PRACTITIONER, DoctorRank.fromScore(500))
        assertEquals(DoctorRank.MEDICAL_STUDENT, DoctorRank.fromScore(499))
        assertEquals(DoctorRank.MEDICAL_STUDENT, DoctorRank.fromScore(0))
    }

    @Test
    fun `daily challenge picks 5 distinct terms and rotates by day`() {
        val day1 = DailyChallengeProvider.todayChallenge(1_700_000_000_000L)
        val day2 = DailyChallengeProvider.todayChallenge(1_700_000_000_000L + 86_400_000L)
        assertEquals(5, day1.terms.size)
        assertEquals(5, day1.terms.map { it.arabic }.toSet().size)
        assertEquals(5, day2.terms.size)
        assertTrue(day1.title != day2.title)
    }

    @Test
    fun `challenge message and badges are properly configured`() {
        val msg = ShareHelper.buildChallengeMessage(600, "استشاري", "أحمد")
        assertTrue(msg.contains("600"))
        assertTrue(msg.contains("استشاري"))
        assertTrue(msg.contains("?ref="))
        assertTrue(BadgeDefinition.entries.size >= 7)
    }
}
