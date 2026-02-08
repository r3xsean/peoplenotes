package com.example.peoplenotes.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.peoplenotes.data.entity.PersonEntity
import com.example.peoplenotes.data.entity.PersonWithTags
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {
    @Transaction
    @Query("SELECT * FROM people ORDER BY updatedAt DESC")
    fun getAllPeopleWithTags(): Flow<List<PersonWithTags>>

    @Transaction
    @Query("SELECT * FROM people WHERE id = :id")
    fun getPersonWithTags(id: Long): Flow<PersonWithTags?>

    @Query("SELECT * FROM people WHERE id = :id")
    suspend fun getPersonById(id: Long): PersonEntity?

    @Insert
    suspend fun insert(person: PersonEntity): Long

    @Update
    suspend fun update(person: PersonEntity)

    @Delete
    suspend fun delete(person: PersonEntity)

    @Query("UPDATE people SET updatedAt = :updatedAt WHERE id = :id")
    suspend fun touchPerson(id: Long, updatedAt: Long = System.currentTimeMillis())

    @Transaction
    @Query("SELECT * FROM people WHERE name LIKE '%' || :query || '%'")
    fun searchPeople(query: String): Flow<List<PersonWithTags>>
}
