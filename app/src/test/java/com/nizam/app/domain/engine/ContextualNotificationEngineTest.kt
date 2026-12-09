package com.nizam.app.domain.engine

import com.nizam.app.core.model.BusyWindow
import com.nizam.app.core.model.GrammaticalGender
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.model.MaritalStatus
import com.nizam.app.core.model.ToneStyle
import com.nizam.app.core.util.ArabicTextFormatter
import com.nizam.app.data.local.entity.UserProfileEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContextualNotificationEngineTest {

    private fun sampleProfile(
        maritalStatus: MaritalStatus = MaritalStatus.SINGLE
    ) = UserProfileEntity(
        name = "رزان",
        salutation = "رزان",
        grammaticalGender = GrammaticalGender.FEMALE,
        maritalStatus = maritalStatus,
        sleepStartMinute = 23 * 60,
        sleepEndMinute = 6 * 60,
        busyWindows = listOf(BusyWindow(9 * 60, 13 * 60, "العمل"))
    )

    @Test
    fun `suppresses notifications during sleep window including overnight wrap`() {
        val profile = sampleProfile()
        val midnightPlan = ContextualNotificationEngine.decideNextNotification(
            profile = profile,
            currentMinuteOfDay = 1 * 60,
            aspectScores = emptyMap()
        )
        assertFalse(midnightPlan.shouldSendNow)
        assertEquals("ضمن ساعات النوم", midnightPlan.suppressReason)
    }

    @Test
    fun `suppresses notifications during busy calendar or manual windows`() {
        val profile = sampleProfile()
        val busyPlan = ContextualNotificationEngine.decideNextNotification(
            profile = profile,
            currentMinuteOfDay = 15 * 60,
            aspectScores = emptyMap(),
            calendarBusyWindows = listOf(BusyWindow(14 * 60 + 30, 16 * 60, "اجتماع"))
        )
        assertFalse(busyPlan.shouldSendNow)
        assertEquals("ضمن وقت انشغال محدد", busyPlan.suppressReason)
    }

    @Test
    fun `uses a gentle tone for low self-assessed aspects`() {
        val profile = sampleProfile()
        val plan = ContextualNotificationEngine.decideNextNotification(
            profile = profile,
            currentMinuteOfDay = 16 * 60,
            aspectScores = mapOf(LifeAspect.RELIGIOUS to 2)
        )
        assertTrue(plan.shouldSendNow)
        assertEquals(ToneStyle.GENTLE_COMPASSIONATE, plan.toneStyle)
        assertEquals(5, plan.maxDailyNotifications)
    }

    @Test
    fun `selects lowest self-assessed aspect outside quiet windows`() {
        val priorities = LifeAspect.entries.associateWith { 1 }.toMutableMap().apply {
            this[LifeAspect.FINANCIAL] = 5
        }
        val profile = sampleProfile().copy(aspectPriorities = priorities)
        val scores = LifeAspect.entries.associateWith { 8 }.toMutableMap().apply {
            this[LifeAspect.FINANCIAL] = 2
        }
        val plan = ContextualNotificationEngine.decideNextNotification(
            profile = profile,
            currentMinuteOfDay = 17 * 60,
            aspectScores = scores
        )
        assertTrue(plan.shouldSendNow)
        assertEquals(LifeAspect.FINANCIAL, plan.selectedAspect)
        assertEquals("nizam://aspect/financial/savings", plan.deepLink)
    }

    @Test
    fun `ignores legacy aspect priorities when selecting notifications`() {
        val profile = sampleProfile().copy(
            aspectPriorities = LifeAspect.entries.associateWith { 1 }.toMutableMap().apply {
                this[LifeAspect.FINANCIAL] = 5
            }
        )
        val plan = ContextualNotificationEngine.decideNextNotification(
            profile = profile,
            currentMinuteOfDay = 17 * 60,
            aspectScores = mapOf(LifeAspect.HEALTH to 1, LifeAspect.FINANCIAL to 9)
        )
        assertEquals(LifeAspect.HEALTH, plan.selectedAspect)
    }

    @Test
    fun `builds personalized female voice alarm phrase with user salutation`() {
        val spoken = ArabicTextFormatter.buildVoiceAlarmMessage(
            userName = "رزان",
            salutation = "رزان",
            gender = GrammaticalGender.FEMALE,
            rawTaskText = "محاضرة زوم"
        )
        assertEquals("لديكِ يا رزان محاضرة زوم", spoken)
    }
}
