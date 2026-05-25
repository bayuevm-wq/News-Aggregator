package com.macro.aggregator.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.macro.aggregator.data.local.entity.RoomEconomicEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM economic_events ORDER BY eventTime DESC")
    fun getEventsFlow(): Flow<List<RoomEconomicEvent>>

    @Query("SELECT * FROM economic_events WHERE countryCode = :countryCode ORDER BY eventTime DESC")
    fun getEventsByCountryFlow(countryCode: String): Flow<List<RoomEconomicEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<RoomEconomicEvent>)

    @Query("DELETE FROM economic_events")
    suspend fun clearAll()
}
