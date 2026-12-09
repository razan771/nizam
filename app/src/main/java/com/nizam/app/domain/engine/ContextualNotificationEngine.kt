package com.nizam.app.domain.engine

import com.nizam.app.core.model.BusyWindow
import com.nizam.app.core.model.GrammaticalGender
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.model.MaritalStatus
import com.nizam.app.core.model.ToneStyle
import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.data.local.entity.UserProfileEntity

data class ContextualNotificationPlan(
    val shouldSendNow: Boolean,
    val suppressReason: String?,
    val toneStyle: ToneStyle,
    val maxDailyNotifications: Int,
    val selectedAspect: LifeAspect,
    val title: String,
    val message: String,
    val deepLink: String
)

object ContextualNotificationEngine {

    fun decideNextNotification(
        profile: UserProfileEntity,
        currentMinuteOfDay: Int,
        aspectScores: Map<LifeAspect, Int>,
        calendarBusyWindows: List<BusyWindow> = emptyList()
    ): ContextualNotificationPlan {
        val tone = resolveTone(aspectScores)
        val maxDaily = resolveDailyCap()

        val inSleepWindow = DateTimeUtils.isMinuteInWindow(
            currentMinuteOfDay,
            profile.sleepStartMinute,
            profile.sleepEndMinute
        )
        val allBusyWindows = profile.busyWindows + calendarBusyWindows
        val inBusyWindow = allBusyWindows.any {
            DateTimeUtils.isMinuteInWindow(currentMinuteOfDay, it.startMinuteOfDay, it.endMinuteOfDay)
        }

        val selectedAspect = pickBestAspect(aspectScores)
        val (title, message, deepLink) = buildNotificationCopy(
            aspect = selectedAspect,
            profile = profile,
            tone = tone,
            currentMinuteOfDay = currentMinuteOfDay
        )

        return when {
            inSleepWindow -> ContextualNotificationPlan(
                shouldSendNow = false,
                suppressReason = "ضمن ساعات النوم",
                toneStyle = tone,
                maxDailyNotifications = maxDaily,
                selectedAspect = selectedAspect,
                title = title,
                message = message,
                deepLink = deepLink
            )
            inBusyWindow -> ContextualNotificationPlan(
                shouldSendNow = false,
                suppressReason = "ضمن وقت انشغال محدد",
                toneStyle = tone,
                maxDailyNotifications = maxDaily,
                selectedAspect = selectedAspect,
                title = title,
                message = message,
                deepLink = deepLink
            )
            else -> ContextualNotificationPlan(
                shouldSendNow = true,
                suppressReason = null,
                toneStyle = tone,
                maxDailyNotifications = maxDaily,
                selectedAspect = selectedAspect,
                title = title,
                message = message,
                deepLink = deepLink
            )
        }
    }

    fun resolveTone(aspectScores: Map<LifeAspect, Int>): ToneStyle = when {
        aspectScores.values.minOrNull()?.let { it <= 3 } == true -> ToneStyle.GENTLE_COMPASSIONATE
        aspectScores.values.average() >= 8.0 -> ToneStyle.ENERGETIC_MOTIVATING
        else -> ToneStyle.BALANCED_WARM
    }

    fun resolveDailyCap(): Int = 5

    private fun pickBestAspect(
        aspectScores: Map<LifeAspect, Int>
    ): LifeAspect {
        return LifeAspect.entries.minByOrNull { aspect -> aspectScores[aspect]?.coerceIn(1, 10) ?: 5 }
            ?: LifeAspect.RELIGIOUS
    }

    private fun buildNotificationCopy(
        aspect: LifeAspect,
        profile: UserProfileEntity,
        tone: ToneStyle,
        currentMinuteOfDay: Int
    ): Triple<String, String, String> {
        val callName = profile.salutation.ifBlank { profile.name }.trim()
        val address = if (callName.isNotEmpty()) "يا $callName" else ""
        val isFemale = profile.grammaticalGender == GrammaticalGender.FEMALE

        return when (aspect) {
            LifeAspect.RELIGIOUS -> {
                val category = when {
                    currentMinuteOfDay < 12 * 60 -> "morning"
                    currentMinuteOfDay >= 21 * 60 -> "sleep"
                    else -> "evening"
                }
                val title = "سكينة القلب • الأذكار"
                val msg = when (tone) {
                    ToneStyle.GENTLE_COMPASSIONATE ->
                        "خُذ لحظة طمأنينة $address؛ ذكرٌ يسير يشرح الصدر ويرفع الهم."
                    else ->
                        "موعد أذكارك $address؛ بضع دقائق من الذكر تحفظ يومك وتباركه."
                }
                Triple(title, msg, "nizam://aspect/religious/adhkar?category=$category")
            }

            LifeAspect.FINANCIAL -> {
                val verb = if (isFemale) "تضعي" else "تضع"
                Triple(
                    "البركة في الادخار",
                    "خطوة صغيرة اليوم $address: هل يناسبك أن $verb مبلغاً يسيراً نحو هدفك المالي؟",
                    LifeAspect.FINANCIAL.defaultDeepLink
                )
            }

            LifeAspect.PSYCHOLOGICAL -> {
                val msg = if (tone == ToneStyle.GENTLE_COMPASSIONATE) {
                    "تقدّمك الهادئ يكفي $address؛ راجع عاداتك برفق وسجّل ثباتك اليوم."
                } else {
                    "حافظ على سلسلتك اليومية $address؛ خطوة صغيرة تبني عادة راسخة."
                }
                Triple("اتزان النفس والعادات", msg, LifeAspect.PSYCHOLOGICAL.defaultDeepLink)
            }

            LifeAspect.HEALTH -> Triple(
                "أمانة الجسد • صحتك",
                "وقفة لطيفة $address لشرب الماء وإراحة عينيك من الشاشة.",
                LifeAspect.HEALTH.defaultDeepLink
            )

            LifeAspect.PERSONAL -> Triple(
                "ترتيب يومك وسنن الفطرة",
                "تفقد منبهاتك الصوتية وعنايتك الشخصية $address لتبقى أمورك واضحة.",
                LifeAspect.PERSONAL.defaultDeepLink
            )

            LifeAspect.SOCIAL -> {
                val socialPrompt = when (profile.maritalStatus) {
                    MaritalStatus.MARRIED ->
                        "برّ الوالدين وكلمة مودة لشريك حياتك $address تصنع دفء اليوم كله."
                    MaritalStatus.MARRIED_WITH_KIDS ->
                        "تذكير لطيف $address: تواصل مع والديك وامنح أسرتك وأبناءك لحظة حضور صافية."
                    MaritalStatus.PARENTS_CARE ->
                        "أجرُ برّ الأم والأب عظيم $address؛ رسالة أو اتصال يطمئنهما الآن."
                    MaritalStatus.SINGLE ->
                        "صلة الرحم وبرّ الوالدين بركة في العمر والرزق $address."
                }
                Triple("صلة ومودة الأسرة", socialPrompt, LifeAspect.SOCIAL.defaultDeepLink)
            }

            LifeAspect.EMOTIONAL -> Triple(
                "دفتر الامتنان والمودة",
                "ما النعمة أو اللفتة الجميلة التي تشعر بالامتنان لها اليوم $address؟",
                LifeAspect.EMOTIONAL.defaultDeepLink
            )

            LifeAspect.CULTURAL -> Triple(
                "غذاء الفكر والمعرفة",
                "بضع صفحات أو فكرة واحدة اليوم $address توسّع أفقك وتثري وعيك.",
                LifeAspect.CULTURAL.defaultDeepLink
            )
        }
    }
}
