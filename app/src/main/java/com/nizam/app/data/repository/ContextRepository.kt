package com.nizam.app.data.repository

import com.nizam.app.data.local.dao.UserProfileDao
import com.nizam.app.data.local.entity.UserProfileEntity
import com.nizam.app.data.system.CalendarContractDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ContextRepository(
    private val userProfileDao: UserProfileDao,
    private val calendarDataSource: CalendarContractDataSource
) {
    fun observeProfile(): Flow<UserProfileEntity> =
        userProfileDao.observeProfile().map { it ?: UserProfileEntity() }

    suspend fun getProfile(): UserProfileEntity =
        userProfileDao.getProfile() ?: UserProfileEntity()

    suspend fun saveProfile(profile: UserProfileEntity) {
        userProfileDao.upsertProfile(profile.copy(id = 1))
    }

    suspend fun getCalendarBusyWindowsIfEnabled() =
        if (getProfile().calendarSyncEnabled && calendarDataSource.hasReadPermission()) {
            calendarDataSource.readTodayBusyWindows()
        } else {
            emptyList()
        }
}
