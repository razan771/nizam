package com.nizam.app.data.system

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.nizam.app.core.model.BusyWindow
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar
import java.util.TimeZone

class CalendarContractDataSource(private val context: Context) {

    fun hasReadPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    fun hasWritePermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    fun readTodayBusyWindows(): List<BusyWindow> {
        if (!hasReadPermission()) return emptyList()

        val zone = ZoneId.systemDefault()
        val startMillis = LocalDate.now(zone).atStartOfDay(zone).toInstant().toEpochMilli()
        val endMillis = LocalDate.now(zone).plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

        val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(uriBuilder, startMillis)
        ContentUris.appendId(uriBuilder, endMillis)

        val projection = arrayOf(
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY
        )

        val windows = mutableListOf<BusyWindow>()
        runCatching {
            context.contentResolver.query(
                uriBuilder.build(),
                projection,
                null,
                null,
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                val cal = Calendar.getInstance()
                while (cursor.moveToNext()) {
                    val allDay = cursor.getInt(3) == 1
                    if (allDay) continue
                    val title = cursor.getString(0) ?: "موعد بالتقويم"
                    val begin = cursor.getLong(1).coerceAtLeast(startMillis)
                    val end = cursor.getLong(2).coerceAtMost(endMillis)
                    if (end <= begin) continue

                    cal.timeInMillis = begin
                    val startMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
                    cal.timeInMillis = end
                    val endMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
                    windows.add(BusyWindow(startMin, endMin, title))
                }
            }
        }
        return windows
    }

    fun exportSocialEvent(
        title: String,
        description: String,
        eventDateEpochDay: Long
    ): Long? {
        if (!hasReadPermission() || !hasWritePermission()) return null
        val calendarId = findPrimaryCalendarId() ?: return null

        val zone = ZoneId.systemDefault()
        val date = LocalDate.ofEpochDay(eventDateEpochDay)
        val startMillis = date.atTime(17, 0).atZone(zone).toInstant().toEpochMilli()
        val endMillis = date.atTime(18, 0).atZone(zone).toInstant().toEpochMilli()

        val values = ContentValues().apply {
            put(CalendarContract.Events.DTSTART, startMillis)
            put(CalendarContract.Events.DTEND, endMillis)
            put(CalendarContract.Events.TITLE, "نظام: $title")
            put(CalendarContract.Events.DESCRIPTION, description)
            put(CalendarContract.Events.CALENDAR_ID, calendarId)
            put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id)
        }

        return runCatching {
            val uri = context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, values)
            uri?.lastPathSegment?.toLongOrNull()
        }.getOrNull()
    }

    private fun findPrimaryCalendarId(): Long? {
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.IS_PRIMARY
        )
        val selection = "${CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL} >= ?"
        val selectionArgs = arrayOf(CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR.toString())

        return runCatching {
            context.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                "${CalendarContract.Calendars.IS_PRIMARY} DESC"
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getLong(0) else null
            }
        }.getOrNull()
    }
}
