package com.example.peoplenotes.ui.peoplelist

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.peoplenotes.PeopleNotesApp
import com.example.peoplenotes.data.PeopleRepository
import com.example.peoplenotes.data.SearchResult
import com.example.peoplenotes.data.entity.PersonEntity
import com.example.peoplenotes.data.entity.PersonWithTags
import com.example.peoplenotes.data.entity.TagEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PeopleListUiState(
    val people: List<PersonWithTags> = emptyList(),
    val allTags: List<TagEntity> = emptyList(),
    val selectedTagId: Long? = null,
    val searchQuery: String = "",
    val searchResults: List<SearchResult> = emptyList(),
    val isSearchActive: Boolean = false,
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class PeopleListViewModel(
    private val repository: PeopleRepository,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedTagId = MutableStateFlow<Long?>(null)

    private val searchResults = _searchQuery
        .debounce(300L)
        .flatMapLatest { query ->
            if (query.length >= 2) repository.search(query) else flowOf(emptyList())
        }

    val uiState: StateFlow<PeopleListUiState> = combine(
        repository.getAllPeopleWithTags(),
        repository.getAllTags(),
        _selectedTagId,
        _searchQuery,
        searchResults,
    ) { people, tags, selectedTagId, query, results ->
        val filteredPeople = if (selectedTagId != null) {
            people.filter { personWithTags ->
                personWithTags.tags.any { it.id == selectedTagId }
            }
        } else {
            people
        }
        PeopleListUiState(
            people = filteredPeople,
            allTags = tags,
            selectedTagId = selectedTagId,
            searchQuery = query,
            searchResults = results,
            isSearchActive = query.length >= 2,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PeopleListUiState(),
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onTagSelected(tagId: Long?) {
        _selectedTagId.value = tagId
    }

    fun onCreatePerson(name: String, tagIds: List<Long>) {
        viewModelScope.launch {
            val personId = repository.insertPerson(PersonEntity(name = name))
            tagIds.forEach { tagId ->
                repository.addTagToPerson(personId, tagId)
            }
        }
    }

    fun onCreateTag(name: String) {
        viewModelScope.launch {
            repository.insertTag(TagEntity(name = name))
        }
    }

    fun onDeletePerson(person: PersonEntity) {
        viewModelScope.launch {
            repository.deletePerson(person)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as PeopleNotesApp
                PeopleListViewModel(app.repository)
            }
        }
    }
}
