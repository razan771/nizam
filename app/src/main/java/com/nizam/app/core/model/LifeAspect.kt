package com.nizam.app.core.model

enum class LifeAspect(
    val id: String,
    val titleAr: String,
    val toolTitleAr: String,
    val subtitleAr: String,
    val accentHex: Long,
    val defaultDeepLink: String
) {
    RELIGIOUS(
        id = "religious",
        titleAr = "ديني",
        toolTitleAr = "أذكار اليوم",
        subtitleAr = "أذكار ونوافل بروحانية هادئة",
        accentHex = 0xFF1F6F5B,
        defaultDeepLink = "nizam://aspect/religious/adhkar?category=morning"
    ),
    HEALTH(
        id = "health",
        titleAr = "صحتي",
        toolTitleAr = "الصحة والنوم",
        subtitleAr = "رعاية الجسد والنوم وتقليل السهر",
        accentHex = 0xFF2E8B57,
        defaultDeepLink = "nizam://aspect/health/tracker"
    ),
    PERSONAL(
        id = "personal",
        titleAr = "شخصي",
        toolTitleAr = "العناية والمنبهات",
        subtitleAr = "منبهات صوتية باسمك وسنن الفطرة",
        accentHex = 0xFF3A7CA5,
        defaultDeepLink = "nizam://aspect/personal/alarms"
    ),
    SOCIAL(
        id = "social",
        titleAr = "اجتماعي",
        toolTitleAr = "الصلة والمواعيد",
        subtitleAr = "برّ الوالدين والأسرة وذكريات العائلة",
        accentHex = 0xFFD9822B,
        defaultDeepLink = "nizam://aspect/social/connections"
    ),
    FINANCIAL(
        id = "financial",
        titleAr = "مالي",
        toolTitleAr = "المدخرات",
        subtitleAr = "أهداف الادخار والانضباط المالي",
        accentHex = 0xFF8C6D1F,
        defaultDeepLink = "nizam://aspect/financial/savings"
    ),
    PSYCHOLOGICAL(
        id = "psychological",
        titleAr = "نفسي",
        toolTitleAr = "عدّاد العادات",
        subtitleAr = "بناء العادات الطيبة وترك ما يشتتك",
        accentHex = 0xFF6B5B95,
        defaultDeepLink = "nizam://aspect/psychological/habits"
    ),
    EMOTIONAL(
        id = "emotional",
        titleAr = "عاطفي",
        toolTitleAr = "الامتنان واللفتات",
        subtitleAr = "دفتر الامتنان والمودة والتقدير",
        accentHex = 0xFFC05A72,
        defaultDeepLink = "nizam://aspect/emotional/gratitude"
    ),
    CULTURAL(
        id = "cultural",
        titleAr = "ثقافي",
        toolTitleAr = "القراءة والمعرفة",
        subtitleAr = "متابعة القراءة والأفكار اليومية",
        accentHex = 0xFF2B6777,
        defaultDeepLink = "nizam://aspect/cultural/reading"
    );

    companion object {
        fun fromId(id: String?): LifeAspect? = entries.firstOrNull { it.id == id }
    }
}
