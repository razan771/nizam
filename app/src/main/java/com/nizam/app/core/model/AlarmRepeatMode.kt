package com.nizam.app.core.model

enum class AlarmRepeatMode(val labelAr: String) {
    ONCE("مرة واحدة"),
    DAILY("يومياً"),
    WEEKLY("أيام محددة"),
    MONTHLY("شهرياً");

    companion object {
        fun fromStoredValue(value: String): AlarmRepeatMode =
            entries.firstOrNull { it.name == value } ?: ONCE
    }
}
