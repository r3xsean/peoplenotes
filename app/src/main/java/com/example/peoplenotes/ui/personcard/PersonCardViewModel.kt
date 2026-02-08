package com.example.peoplenotes.ui.personcard

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.peoplenotes.PeopleNotesApp
import com.example.peoplenotes.data.PeopleRepository
import com.example.peoplenotes.data.entity.PersonWithTags
import com.example.peoplenotes.data.entity.PinnedFactEntity
import com.example.peoplenotes.data.entity.TagEntity
import com.example.peoplenotes.data.entity.TimelineEntryEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PersonCardUiState(
    val person: PersonWithTags? = null,
    val pinnedFacts: List<PinnedFactEntity> = emptyList(),
    val timelineEntries: List<TimelineEntryEntity> = emptyList(),
    val allTags: List<TagEntity> = emptyList(),
    val selectedTab: Int = 0,
)

class PersonCardViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: PeopleRepository,
) : ViewModel() {

    private val personId: Long = savedStateHandle["personId"] ?: 0L
    private val _selectedTab = MutableStateFlow(0)

    val uiState: StateFlow<PersonCardUiState> = combine(
        repository.getPersonWithTags(personId),
        repository.getFactsForPerson(personId),
        repository.getEntriesForPerson(personId),
        repository.getAllTags(),
        _selectedTab,
    ) { person, facts, entries, allTags, tab ->
        PersonCardUiState(
            person = person,
            pinnedFacts = facts,
            timelineEntries = entries,
            allTags = allTags,
            selectedTab = tab,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PersonCardUiState(),
    )

    fun onTabSelected(tab: Int) {
        _selectedTab.value = tab
    }

    // Fact actions
    fun addFact(content: String, sinceDate: String?) {
        viewModelScope.launch {
            val maxOrder = uiState.value.pinnedFacts.maxOfOrNull { it.sortOrder } ?: -1
            repository.insertFact(
                PinnedFactEntity(
                    personId = personId,
                    content = content,
                    sinceDate = sinceDate?.takeIf { it.isNotBlank() },
                    sortOrder = maxOrder + 1,
                ),
            )
        }
    }

    fun updateFact(fact: PinnedFactEntity) {
        viewModelScope.launch { repository.updateFact(fact) }
    }

    fun deleteFact(fact: PinnedFactEntity) {
        viewModelScope.launch { repository.deleteFact(fact) }
    }

    fun restoreFact(fact: PinnedFactEntity) {
        viewModelScope.launch { repository.insertFact(fact) }
    }

    fun reorderFacts(reordered: List<PinnedFactEntity>) {
        viewModelScope.launch {
            repository.reorderFacts(
                reordered.mapIndexed { index, fact -> fact.copy(sortOrder = index) },
            )
        }
    }

    // Timeline actions
    fun addEntry(content: String, date: Long) {
        viewModelScope.launch {
            repository.insertEntry(
                TimelineEntryEntity(
                    personId = personId,
                    content = content,
                    date = date,
                ),
            )
        }
    }

    fun updateEntry(entry: TimelineEntryEntity) {
        viewModelScope.launch { repository.updateEntry(entry) }
    }

    fun deleteEntry(entry: TimelineEntryEntity) {
        viewModelScope.launch { repository.deleteEntry(entry) }
    }

    fun restoreEntry(entry: TimelineEntryEntity) {
        viewModelScope.launch { repository.insertEntry(entry) }
    }

    fun pinEntryToFacts(entry: TimelineEntryEntity) {
        viewModelScope.launch {
            repository.insertFact(
                PinnedFactEntity(
                    personId = personId,
                    content = entry.content,
                ),
            )
        }
    }

    // Person actions
    fun updatePersonName(newName: String) {
        viewModelScope.launch {
            val person = uiState.value.person?.person ?: return@launch
            repository.updatePerson(person.copy(name = newName, updatedAt = System.currentTimeMillis()))
        }
    }

    fun deletePerson(onDeleted: () -> Unit) {
        viewModelScope.launch {
            val person = uiState.value.person?.person ?: return@launch
            repository.deletePerson(person)
            onDeleted()
        }
    }

    // Tag actions
    fun createTag(name: String) {
        viewModelScope.launch {
            val tagId = repository.insertTag(TagEntity(name = name))
            repository.addTagToPerson(personId, tagId)
        }
    }

    fun deleteTag(tag: TagEntity) {
        viewModelScope.launch { repository.deleteTag(tag) }
    }

    fun addTagToPerson(tagId: Long) {
        viewModelScope.launch { repository.addTagToPerson(personId, tagId) }
    }

    fun removeTagFromPerson(tagId: Long) {
        viewModelScope.launch { repository.removeTagFromPerson(personId, tagId) }
    }

    fun formatPersonData(): String {
        val state = uiState.value
        val person = state.person ?: return ""
        val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())

        return buildString {
            appendLine("# ${person.person.name}")

            if (person.tags.isNotEmpty()) {
                appendLine("Tags: ${person.tags.joinToString(", ") { it.name }}")
            }

            if (state.pinnedFacts.isNotEmpty()) {
                appendLine()
                appendLine("## Pinned Facts")
                for (fact in state.pinnedFacts) {
                    val since = fact.sinceDate?.let { " (since $it)" } ?: ""
                    appendLine("- ${fact.content}$since")
                }
            }

            if (state.timelineEntries.isNotEmpty()) {
                appendLine()
                appendLine("## Timeline")
                for (entry in state.timelineEntries) {
                    val date = dateFormat.format(Date(entry.date))
                    appendLine("[$date] ${entry.content}")
                }
            }
        }.trimEnd()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PeopleNotesApp
                val savedStateHandle = createSavedStateHandle()
                PersonCardViewModel(savedStateHandle, app.repository)
            }
        }
    }
}
