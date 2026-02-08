package com.example.peoplenotes.data

import com.example.peoplenotes.data.dao.PersonDao
import com.example.peoplenotes.data.dao.PinnedFactDao
import com.example.peoplenotes.data.dao.TagDao
import com.example.peoplenotes.data.dao.TimelineEntryDao
import com.example.peoplenotes.data.entity.PersonEntity
import com.example.peoplenotes.data.entity.PersonTagCrossRef
import com.example.peoplenotes.data.entity.PersonWithTags
import com.example.peoplenotes.data.entity.PinnedFactEntity
import com.example.peoplenotes.data.entity.TagEntity
import com.example.peoplenotes.data.entity.TimelineEntryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class PeopleRepository(
    private val personDao: PersonDao,
    private val tagDao: TagDao,
    private val pinnedFactDao: PinnedFactDao,
    private val timelineEntryDao: TimelineEntryDao,
) {
    // People
    fun getAllPeopleWithTags(): Flow<List<PersonWithTags>> = personDao.getAllPeopleWithTags()
    fun getPersonWithTags(id: Long): Flow<PersonWithTags?> = personDao.getPersonWithTags(id)
    suspend fun insertPerson(person: PersonEntity): Long = personDao.insert(person)
    suspend fun updatePerson(person: PersonEntity) = personDao.update(person)
    suspend fun deletePerson(person: PersonEntity) = personDao.delete(person)

    // Tags
    fun getAllTags(): Flow<List<TagEntity>> = tagDao.getAllTags()
    suspend fun insertTag(tag: TagEntity): Long = tagDao.insert(tag)
    suspend fun deleteTag(tag: TagEntity) = tagDao.delete(tag)
    suspend fun addTagToPerson(personId: Long, tagId: Long) =
        tagDao.insertPersonTag(PersonTagCrossRef(personId, tagId))
    suspend fun removeTagFromPerson(personId: Long, tagId: Long) =
        tagDao.deletePersonTag(personId, tagId)

    // Pinned Facts
    fun getFactsForPerson(personId: Long): Flow<List<PinnedFactEntity>> =
        pinnedFactDao.getFactsForPerson(personId)
    suspend fun insertFact(fact: PinnedFactEntity): Long {
        val id = pinnedFactDao.insert(fact)
        personDao.touchPerson(fact.personId)
        return id
    }
    suspend fun updateFact(fact: PinnedFactEntity) {
        pinnedFactDao.update(fact)
        personDao.touchPerson(fact.personId)
    }
    suspend fun deleteFact(fact: PinnedFactEntity) {
        pinnedFactDao.delete(fact)
        personDao.touchPerson(fact.personId)
    }
    suspend fun reorderFacts(facts: List<PinnedFactEntity>) {
        pinnedFactDao.updateAll(facts)
    }

    // Timeline Entries
    fun getEntriesForPerson(personId: Long): Flow<List<TimelineEntryEntity>> =
        timelineEntryDao.getEntriesForPerson(personId)
    suspend fun insertEntry(entry: TimelineEntryEntity): Long {
        val id = timelineEntryDao.insert(entry)
        personDao.touchPerson(entry.personId)
        return id
    }
    suspend fun updateEntry(entry: TimelineEntryEntity) {
        timelineEntryDao.update(entry)
        personDao.touchPerson(entry.personId)
    }
    suspend fun deleteEntry(entry: TimelineEntryEntity) {
        timelineEntryDao.delete(entry)
        personDao.touchPerson(entry.personId)
    }

    // Search
    fun search(query: String): Flow<List<SearchResult>> {
        val peopleFlow = personDao.searchPeople(query).map { people ->
            people.map { personWithTags ->
                SearchResult(
                    personId = personWithTags.person.id,
                    personName = personWithTags.person.name,
                    matchText = personWithTags.person.name,
                    sourceType = SourceType.PERSON_NAME,
                )
            }
        }
        val factsFlow = pinnedFactDao.searchFacts(query).map { facts ->
            facts.map { fact ->
                val person = personDao.getPersonById(fact.personId)
                SearchResult(
                    personId = fact.personId,
                    personName = person?.name ?: "",
                    matchText = fact.content,
                    sourceType = SourceType.PINNED_FACT,
                )
            }
        }
        val entriesFlow = timelineEntryDao.searchEntries(query).map { entries ->
            entries.map { entry ->
                val person = personDao.getPersonById(entry.personId)
                SearchResult(
                    personId = entry.personId,
                    personName = person?.name ?: "",
                    matchText = entry.content,
                    sourceType = SourceType.TIMELINE_ENTRY,
                )
            }
        }
        return combine(peopleFlow, factsFlow, entriesFlow) { people, facts, entries ->
            people + facts + entries
        }
    }
}
