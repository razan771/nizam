package com.nizam.app.core.util

import com.nizam.app.core.model.GrammaticalGender

object ArabicTextFormatter {

    /**
     * Generates a personalized Arabic voice message using the user's preferred salutation
     * and grammatical gender. Example: "لديكِ يا رزان محاضرة زوم"
     */
    fun buildVoiceAlarmMessage(
        userName: String,
        salutation: String,
        gender: GrammaticalGender,
        rawTaskText: String
    ): String {
        val cleanTask = rawTaskText.trim().ifEmpty { "موعد مهم" }
        val cleanCallName = salutation.trim().ifEmpty { userName.trim() }
        val prefix = if (gender == GrammaticalGender.FEMALE) "لديكِ" else "لديك"

        return if (cleanCallName.isNotEmpty()) {
            val vocative = if (cleanCallName.startsWith("يا ")) cleanCallName else "يا $cleanCallName"
            "$prefix $vocative $cleanTask"
        } else {
            "$prefix $cleanTask"
        }
    }
}
