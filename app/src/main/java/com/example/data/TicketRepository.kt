package com.example.data

import kotlinx.coroutines.flow.Flow

class TicketRepository(private val dao: DemoTicketDao) {
    val allTickets: Flow<List<DemoTicket>> = dao.observeAll()

    fun observeTicket(id: Long): Flow<DemoTicket?> = dao.observeById(id)

    suspend fun bookDemoTicket(ticket: DemoTicket): Long = dao.insert(ticket)

    suspend fun deleteTicket(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()
}
