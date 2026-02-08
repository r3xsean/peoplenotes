package com.example.peoplenotes.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.peoplenotes.data.entity.PinnedFactEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PinnedFactDao {
    @Query("SELECT * FROM pinned_facts WHERE personId = :personId ORDER BY sortOrder")
    fun getFactsForPerson(personId: Long): Flow<List<PinnedFactEntity>>

    @Insert
    suspend fun insert(fact: PinnedFactEntity): Long

    @Update
    suspend fun update(fact: PinnedFactEntity)

    @Update
    suspend fun updateAll(facts: List<PinnedFactEntity>)

    @Delete
    suspend fun delete(fact: PinnedFactEntity)

    @Query("SELECT * FROM pinned_facts WHERE content LIKE '%' || :query || '%'")
    fun searchFacts(query: String): Flow<List<PinnedFactEntity>>
}
