package com.nizam.app.core.model

enum class GrammaticalGender(val labelAr: String) {
    FEMALE("مخاطَبة (أنثى)"),
    MALE("مخاطَب (ذكر)")
}

enum class MaritalStatus(val labelAr: String) {
    SINGLE("أعزب / عزباء"),
    MARRIED("متزوج / متزوجة"),
    MARRIED_WITH_KIDS("أسرة وأبناء"),
    PARENTS_CARE("رعاية الوالدين والأسرة")
}

enum class ToneStyle(val labelAr: String) {
    GENTLE_COMPASSIONATE("رفيق ومهدّئ"),
    BALANCED_WARM("دافئ ومتوازن"),
    ENERGETIC_MOTIVATING("محفّز ونشيط")
}

data class BusyWindow(
    val startMinuteOfDay: Int,
    val endMinuteOfDay: Int,
    val label: String
)
