package com.example.peoplenotes.ui.peoplelist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.peoplenotes.ui.components.CreatePersonDialog
import com.example.peoplenotes.ui.components.TagChip
import com.example.peoplenotes.ui.theme.CharcoalFaint
import com.example.peoplenotes.ui.theme.Cream
import com.example.peoplenotes.ui.theme.Terracotta
import com.example.peoplenotes.ui.theme.WarmGray50
import com.example.peoplenotes.ui.theme.White

@Composable
fun PeopleListScreen(
    onNavigateToPerson: (Long) -> Unit,
    viewModel: PeopleListViewModel = viewModel(factory = PeopleListViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Cream,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = Terracotta,
                contentColor = White,
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add person")
            }
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            // Search bar
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchQueryChanged,
                placeholder = { Text("Search people, facts, notes...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = WarmGray50,
                    focusedBorderColor = Terracotta,
                    unfocusedContainerColor = Cream,
                    focusedContainerColor = Cream,
                    cursorColor = Terracotta,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            )

            // Tag filter row
            if (state.allTags.isNotEmpty() && !state.isSearchActive) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp),
                ) {
                    item {
                        TagChip(
                            label = "All",
                            isSelected = state.selectedTagId == null,
                            onClick = { viewModel.onTagSelected(null) },
                        )
                    }
                    items(state.allTags) { tag ->
                        TagChip(
                            label = tag.name,
                            isSelected = state.selectedTagId == tag.id,
                            onClick = { viewModel.onTagSelected(tag.id) },
                        )
                    }
                }
            }

            // Content
            if (state.isSearchActive) {
                if (state.searchResults.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No results",
                            style = MaterialTheme.typography.bodyLarge,
                            color = CharcoalFaint,
                        )
                    }
                } else {
                    LazyColumn {
                        items(state.searchResults, key = { "${it.personId}_${it.sourceType}_${it.matchText.hashCode()}" }) { result ->
                            SearchResultRow(
                                result = result,
                                onClick = { onNavigateToPerson(result.personId) },
                            )
                        }
                    }
                }
            } else if (state.people.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Add your first person",
                        style = MaterialTheme.typography.bodyLarge,
                        color = CharcoalFaint,
                    )
                }
            } else {
                LazyColumn {
                    items(state.people, key = { it.person.id }) { personWithTags ->
                        PersonRow(
                            personWithTags = personWithTags,
                            onClick = { onNavigateToPerson(personWithTags.person.id) },
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePersonDialog(
            availableTags = state.allTags,
            onDismiss = { showCreateDialog = false },
            onCreate = { name, tagIds ->
                viewModel.onCreatePerson(name, tagIds)
                showCreateDialog = false
            },
            onCreateTag = viewModel::onCreateTag,
        )
    }
}
