package com.nizam.app.data.local

import com.nizam.app.data.local.entity.CareCategory
import com.nizam.app.data.local.entity.DhikrCategory
import com.nizam.app.data.local.entity.DhikrEntity
import com.nizam.app.data.local.entity.HabitEntity
import com.nizam.app.data.local.entity.HabitType
import com.nizam.app.data.local.entity.PersonalCareEntity
import com.nizam.app.data.local.entity.UserProfileEntity

object SeedData {

    fun defaultUserProfile(): UserProfileEntity = UserProfileEntity(id = 1)

    fun defaultAdhkar(todayEpochDay: Long): List<DhikrEntity> = listOf(
        DhikrEntity(
            category = DhikrCategory.MORNING,
            text = "أصبحنا وأصبح الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له",
            benefitNote = "افتتاح اليوم بالسكينة والتوكل",
            targetCount = 1,
            lastResetEpochDay = todayEpochDay
        ),
        DhikrEntity(
            category = DhikrCategory.MORNING,
            text = "رضيت بالله رباً، وبالإسلام ديناً، وبمحمد صلى الله عليه وسلم نبياً",
            benefitNote = "يرضي الله صاحبه يوم القيامة",
            targetCount = 3,
            lastResetEpochDay = todayEpochDay
        ),
        DhikrEntity(
            category = DhikrCategory.MORNING,
            text = "يا حي يا قيوم برحمتك أستغيث أصلح لي شأني كله ولا تكلني إلى نفسي طرفة عين",
            benefitNote = "تفويض وتيسير للأعمال",
            targetCount = 1,
            lastResetEpochDay = todayEpochDay
        ),
        DhikrEntity(
            category = DhikrCategory.EVENING,
            text = "أمسينا وأمسى الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له",
            benefitNote = "طمأنينة المساء",
            targetCount = 1,
            lastResetEpochDay = todayEpochDay
        ),
        DhikrEntity(
            category = DhikrCategory.EVENING,
            text = "أعوذ بكلمات الله التامات من شر ما خلق",
            benefitNote = "حفظ وسكينة",
            targetCount = 3,
            lastResetEpochDay = todayEpochDay
        ),
        DhikrEntity(
            category = DhikrCategory.SLEEP,
            text = "باسمك اللهم أموت وأحيا",
            benefitNote = "ذكر النوم الهادئ",
            targetCount = 1,
            lastResetEpochDay = todayEpochDay
        ),
        DhikrEntity(
            category = DhikrCategory.SLEEP,
            text = "سبحان الله (33) والحمد لله (33) والله أكبر (34)",
            benefitNote = "تسبيح النوم يغني عن التعب",
            targetCount = 33,
            lastResetEpochDay = todayEpochDay
        ),
        DhikrEntity(
            category = DhikrCategory.GENERAL,
            text = "سبحان الله وبحمده، سبحان الله العظيم",
            benefitNote = "خفيفتان على اللسان ثقيلتان في الميزان",
            targetCount = 33,
            lastResetEpochDay = todayEpochDay
        ),
        DhikrEntity(
            category = DhikrCategory.GENERAL,
            text = "أستغفر الله العظيم وأتوب إليه",
            benefitNote = "راحة للقلب وانشراح للصدر",
            targetCount = 33,
            lastResetEpochDay = todayEpochDay
        )
    )

    fun defaultPersonalCare(): List<PersonalCareEntity> = listOf(
        PersonalCareEntity(title = "السواك وتنظيف الأسنان", category = CareCategory.FITRAH, frequencyDays = 1),
        PersonalCareEntity(title = "تقليم الأظافر وسنن الجمعة", category = CareCategory.FITRAH, frequencyDays = 7),
        PersonalCareEntity(title = "التطيب والنظافة الشخصية", category = CareCategory.FITRAH, frequencyDays = 1),
        PersonalCareEntity(title = "ترتيب المكتب وغرفة النوم", category = CareCategory.SELF_CARE, frequencyDays = 1)
    )

    fun defaultHabits(): List<HabitEntity> = listOf(
        HabitEntity(title = "تقليل تصفح التواصل الاجتماعي قبل النوم", type = HabitType.QUIT_BAD),
        HabitEntity(title = "ورد قرآني يومي ولو صفحة واحدة", type = HabitType.BUILD_GOOD)
    )
}
