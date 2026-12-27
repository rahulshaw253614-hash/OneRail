package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DemoTicketDao {
    @Query("SELECT * FROM demo_tickets ORDER BY bookedAtMillis DESC")
    fun observeAll(): Flow<List<DemoTicket>>

    @Query("SELECT * FROM demo_tickets WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<DemoTicket?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ticket: DemoTicket): Long

    @Query("DELETE FROM demo_tickets WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM demo_tickets")
    suspend fun clearAll()
}
