package com.example.peoplenotes.ui.personcard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.peoplenotes.ui.components.TagChip
import com.example.peoplenotes.ui.theme.Charcoal
import com.example.peoplenotes.ui.theme.CharcoalFaint
import com.example.peoplenotes.ui.theme.Cream
import com.example.peoplenotes.ui.theme.Terracotta
import com.example.peoplenotes.ui.theme.WarmGray50

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PersonCardScreen(
    personId: Long,
    onNavigateBack: () -> Unit,
    viewModel: PersonCardViewModel = viewModel(factory = PersonCardViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsState()
    var showMenu by remember { mutableStateOf(false) }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showTagsDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboard.current
    val pagerState = rememberPagerState(pageCount = { 2 })

    // Sync pager swipes back to ViewModel
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            viewModel.onTabSelected(page)
        }
    }

    val person = state.person

    Scaffold(
        containerColor = Cream,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = person?.person?.name ?: "",
                            style = MaterialTheme.typography.headlineLarge,
                        )
                        if (person != null && person.tags.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                person.tags.forEach { tag ->
                                    TagChip(label = tag.name)
                                }
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Edit name") },
                            onClick = {
                                showMenu = false
                                showEditNameDialog = true
                            },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        )
                        DropdownMenuItem(
                            text = { Text("Manage tags") },
                            onClick = {
                                showMenu = false
                                showTagsDialog = true
                            },
                            leadingIcon = { Icon(Icons.Default.Label, contentDescription = null) },
                        )
                        DropdownMenuItem(
                            text = { Text("Copy data") },
                            onClick = {
                                showMenu = false
                                val text = viewModel.formatPersonData()
                                scope.launch {
                                    clipboard.setClipEntry(
                                        androidx.compose.ui.platform.ClipEntry(
                                            android.content.ClipData.newPlainText("Person Data", text),
                                        ),
                                    )
                                }
                                scope.launch {
                                    snackbarHostState.showSnackbar("Copied to clipboard")
                                }
                            },
                            leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                        )
                        DropdownMenuItem(
                            text = { Text("Delete person") },
                            onClick = {
                                showMenu = false
                                showDeleteDialog = true
                            },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Cream,
                    titleContentColor = Charcoal,
                    navigationIconContentColor = Charcoal,
                    actionIconContentColor = Charcoal,
                ),
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            // Tab row
            TabRow(
                selectedTabIndex = pagerState.currentPage,
                containerColor = Cream,
                contentColor = Charcoal,
                indicator = { tabPositions ->
                    if (pagerState.currentPage < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                            color = Terracotta,
                        )
                    }
                },
            ) {
                Tab(
                    selected = pagerState.currentPage == 0,
                    onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                    text = { Text("Pinned") },
                    selectedContentColor = Terracotta,
                    unselectedContentColor = CharcoalFaint,
                )
                Tab(
                    selected = pagerState.currentPage == 1,
                    onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                    text = { Text("Timeline") },
                    selectedContentColor = Terracotta,
                    unselectedContentColor = CharcoalFaint,
                )
            }

            // Content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                when (page) {
                    0 -> PinnedTab(
                        facts = state.pinnedFacts,
                        onAddFact = viewModel::addFact,
                        onEditFact = viewModel::updateFact,
                        onDeleteFact = { fact ->
                            viewModel.deleteFact(fact)
                            scope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Fact deleted",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short,
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.restoreFact(fact)
                                }
                            }
                        },
                        onReorderFacts = viewModel::reorderFacts,
                    )
                    1 -> TimelineTab(
                        entries = state.timelineEntries,
                        onAddEntry = viewModel::addEntry,
                        onEditEntry = viewModel::updateEntry,
                        onDeleteEntry = { entry ->
                            viewModel.deleteEntry(entry)
                            scope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Entry deleted",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short,
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.restoreEntry(entry)
                                }
                            }
                        },
                        onPinEntry = viewModel::pinEntryToFacts,
                    )
                }
            }
        }
    }

    // Edit name dialog
    if (showEditNameDialog) {
        var editedName by remember { mutableStateOf(person?.person?.name ?: "") }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = Cream,
            title = { Text("Edit Name", style = MaterialTheme.typography.headlineMedium, color = Charcoal) },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Terracotta,
                        unfocusedBorderColor = WarmGray50,
                        cursorColor = Terracotta,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editedName.isNotBlank()) {
                        viewModel.updatePersonName(editedName.trim())
                        showEditNameDialog = false
                    }
                }) { Text("Save", color = Terracotta) }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) { Text("Cancel", color = Charcoal) }
            },
        )
    }

    // Manage tags dialog
    if (showTagsDialog && person != null) {
        var newTagName by remember { mutableStateOf("") }
        val currentTagIds = person.tags.map { it.id }.toSet()

        AlertDialog(
            onDismissRequest = { showTagsDialog = false },
            containerColor = Cream,
            title = { Text("Manage Tags", style = MaterialTheme.typography.headlineMedium, color = Charcoal) },
            text = {
                Column {
                    if (state.allTags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            state.allTags.forEach { tag ->
                                val isOn = tag.id in currentTagIds
                                TagChip(
                                    label = tag.name,
                                    isSelected = isOn,
                                    onClick = {
                                        if (isOn) viewModel.removeTagFromPerson(tag.id)
                                        else viewModel.addTagToPerson(tag.id)
                                    },
                                    onLongClick = { viewModel.deleteTag(tag) },
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Long-press a tag to delete it",
                            style = MaterialTheme.typography.labelSmall,
                            color = CharcoalFaint,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    OutlinedTextField(
                        value = newTagName,
                        onValueChange = { newTagName = it },
                        label = { Text("New tag") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Terracotta,
                            unfocusedBorderColor = WarmGray50,
                            cursorColor = Terracotta,
                            focusedLabelColor = Terracotta,
                        ),
                    )
                    if (newTagName.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = {
                            viewModel.createTag(newTagName.trim())
                            newTagName = ""
                        }) {
                            Text("+ Create \"${newTagName.trim()}\"", color = Terracotta)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTagsDialog = false }) {
                    Text("Done", color = Terracotta)
                }
            },
        )
    }

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Cream,
            title = { Text("Delete Person", style = MaterialTheme.typography.headlineMedium, color = Charcoal) },
            text = { Text("Are you sure you want to delete ${person?.person?.name}? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePerson { onNavigateBack() }
                    showDeleteDialog = false
                }) { Text("Delete", color = com.example.peoplenotes.ui.theme.ErrorWarm) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel", color = Charcoal) }
            },
        )
    }
}
