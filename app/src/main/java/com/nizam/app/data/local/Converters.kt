package com.nizam.app.data.local

import androidx.room.TypeConverter
import com.nizam.app.core.model.BusyWindow
import com.nizam.app.core.model.GrammaticalGender
import com.nizam.app.core.model.LifeAspect
import com.nizam.app.core.model.MaritalStatus
import org.json.JSONArray
import org.json.JSONObject

class Converters {

    @TypeConverter
    fun fromLifeAspect(aspect: LifeAspect): String = aspect.id

    @TypeConverter
    fun toLifeAspect(value: String): LifeAspect = LifeAspect.fromId(value) ?: LifeAspect.RELIGIOUS

    @TypeConverter
    fun fromGender(gender: GrammaticalGender): String = gender.name

    @TypeConverter
    fun toGender(value: String): GrammaticalGender =
        runCatching { GrammaticalGender.valueOf(value) }.getOrDefault(GrammaticalGender.FEMALE)

    @TypeConverter
    fun fromMaritalStatus(status: MaritalStatus): String = status.name

    @TypeConverter
    fun toMaritalStatus(value: String): MaritalStatus =
        runCatching { MaritalStatus.valueOf(value) }.getOrDefault(MaritalStatus.SINGLE)

    @TypeConverter
    fun fromBusyWindows(windows: List<BusyWindow>): String {
        val array = JSONArray()
        windows.forEach { w ->
            array.put(
                JSONObject().apply {
                    put("start", w.startMinuteOfDay)
                    put("end", w.endMinuteOfDay)
                    put("label", w.label)
                }
            )
        }
        return array.toString()
    }

    @TypeConverter
    fun toBusyWindows(raw: String): List<BusyWindow> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        BusyWindow(
                            startMinuteOfDay = obj.optInt("start", 540),
                            endMinuteOfDay = obj.optInt("end", 720),
                            label = obj.optString("label", "انشغال")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    @TypeConverter
    fun fromAspectPriorities(priorities: Map<LifeAspect, Int>): String {
        val obj = JSONObject()
        priorities.forEach { (aspect, weight) -> obj.put(aspect.id, weight) }
        return obj.toString()
    }

    @TypeConverter
    fun toAspectPriorities(raw: String): Map<LifeAspect, Int> {
        val defaults = LifeAspect.entries.associateWith { 3 }
        if (raw.isBlank()) return defaults
        return runCatching {
            val obj = JSONObject(raw)
            LifeAspect.entries.associateWith { aspect ->
                obj.optInt(aspect.id, 3).coerceIn(1, 5)
            }
        }.getOrDefault(defaults)
    }

    @TypeConverter
    fun fromStringList(items: List<String>): String {
        val array = JSONArray()
        items.forEach { array.put(it) }
        return array.toString()
    }

    @TypeConverter
    fun toStringList(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    add(array.getString(i))
                }
            }
        }.getOrDefault(emptyList())
    }
}
