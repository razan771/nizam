package com.nizam.app.notification

import android.net.Uri
import com.nizam.app.core.model.LifeAspect

object NizamDeepLinks {
    const val SCHEME = "nizam"
    const val HOST = "aspect"

    const val RELIGIOUS_ADHKAR = "nizam://aspect/religious/adhkar"
    const val FINANCIAL_SAVINGS = "nizam://aspect/financial/savings"
    const val PSYCHOLOGICAL_HABITS = "nizam://aspect/psychological/habits"
    const val HEALTH_TRACKER = "nizam://aspect/health/tracker"
    const val PERSONAL_ALARMS = "nizam://aspect/personal/alarms"
    const val SOCIAL_CONNECTIONS = "nizam://aspect/social/connections"
    const val EMOTIONAL_GRATITUDE = "nizam://aspect/emotional/gratitude"
    const val CULTURAL_READING = "nizam://aspect/cultural/reading"

    fun routeForAspect(aspect: LifeAspect): String = when (aspect) {
        LifeAspect.RELIGIOUS -> "aspect/religious/adhkar"
        LifeAspect.FINANCIAL -> "aspect/financial/savings"
        LifeAspect.PSYCHOLOGICAL -> "aspect/psychological/habits"
        LifeAspect.HEALTH -> "aspect/health/tracker"
        LifeAspect.PERSONAL -> "aspect/personal/alarms"
        LifeAspect.SOCIAL -> "aspect/social/connections"
        LifeAspect.EMOTIONAL -> "aspect/emotional/gratitude"
        LifeAspect.CULTURAL -> "aspect/cultural/reading"
    }

    fun parseDestinationRoute(uri: Uri?): String? {
        if (uri == null || uri.scheme != SCHEME || uri.host != HOST) return null
        val segments = uri.pathSegments
        if (segments.size < 2) return null
        val aspectId = segments[0]
        val tool = segments[1]
        val query = uri.query
        val base = "aspect/$aspectId/$tool"
        return if (query.isNullOrBlank()) base else "$base?$query"
    }
}
