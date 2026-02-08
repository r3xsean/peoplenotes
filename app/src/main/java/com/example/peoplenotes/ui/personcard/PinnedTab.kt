package com.example.peoplenotes.ui.personcard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.peoplenotes.data.entity.PinnedFactEntity
import com.example.peoplenotes.ui.components.AddEntrySheet
import com.example.peoplenotes.ui.theme.Charcoal
import com.example.peoplenotes.ui.theme.ErrorWarm
import com.example.peoplenotes.ui.theme.CharcoalFaint
import com.example.peoplenotes.ui.theme.Terracotta
import com.example.peoplenotes.ui.theme.WarmGray50

@Composable
fun PinnedTab(
    facts: List<PinnedFactEntity>,
    onAddFact: (content: String, sinceDate: String?) -> Unit,
    onEditFact: (PinnedFactEntity) -> Unit,
    onDeleteFact: (PinnedFactEntity) -> Unit,
    onReorderFacts: (List<PinnedFactEntity>) -> Unit,
) {
    var showAddSheet by remember { mutableStateOf(false) }
    var editingFact by remember { mutableStateOf<PinnedFactEntity?>(null) }

    // Drag-to-reorder state
    val listState = rememberLazyListState()
    var draggedIndex by remember { mutableIntStateOf(-1) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val dragList = remember { mutableStateListOf<PinnedFactEntity>() }
    val currentFacts by rememberUpdatedState(facts)

    // Use facts directly when not dragging, dragList during active drag
    val displayList = if (draggedIndex >= 0) dragList else facts

    Box(modifier = Modifier.fillMaxSize()) {
        if (facts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text("No pinned facts yet", style = MaterialTheme.typography.bodyLarge, color = CharcoalFaint)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 80.dp),
            ) {
                itemsIndexed(displayList, key = { _, fact -> fact.id }) { index, fact ->
                    val isDragging = index == draggedIndex
                    val currentIndex by rememberUpdatedState(index)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isDragging) 1f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) dragOffset else 0f
                                shadowElevation = if (isDragging) 8f else 0f
                                alpha = if (isDragging) 0.9f else 1f
                            }
                            .pointerInput(fact.id) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        dragList.clear()
                                        dragList.addAll(currentFacts)
                                        draggedIndex = currentIndex
                                        dragOffset = 0f
                                    },
                                    onDrag = { change, offset ->
                                        change.consume()
                                        dragOffset += offset.y

                                        val items = listState.layoutInfo.visibleItemsInfo
                                        val draggingItem = items.find { it.index == draggedIndex }
                                        if (draggingItem != null) {
                                            val dragCenter = draggingItem.offset + draggingItem.size / 2 + dragOffset
                                            val target = items.find { info ->
                                                info.index != draggedIndex &&
                                                    dragCenter.toInt() in info.offset..(info.offset + info.size)
                                            }
                                            if (target != null) {
                                                val from = draggedIndex
                                                val to = target.index
                                                dragList.add(to, dragList.removeAt(from))
                                                draggedIndex = to
                                                val sizeDiff = if (to > from) -target.size else target.size
                                                dragOffset += sizeDiff
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        onReorderFacts(dragList.toList())
                                        draggedIndex = -1
                                        dragOffset = 0f
                                    },
                                    onDragCancel = {
                                        draggedIndex = -1
                                        dragOffset = 0f
                                    },
                                )
                            },
                    ) {
                        FactRow(
                            fact = fact,
                            onClick = { editingFact = fact },
                        )
                    }
                }
            }
        }

        // FAB
        IconButton(
            onClick = { showAddSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add fact", tint = Terracotta)
        }
    }

    if (showAddSheet) {
        AddFactSheet(
            onDismiss = { showAddSheet = false },
            onAdd = { content, sinceDate ->
                onAddFact(content, sinceDate)
                showAddSheet = false
            },
        )
    }

    editingFact?.let { fact ->
        EditFactSheet(
            fact = fact,
            onDismiss = { editingFact = null },
            onSave = { updated ->
                onEditFact(updated)
                editingFact = null
            },
            onDelete = {
                onDeleteFact(fact)
                editingFact = null
            },
        )
    }
}

@Composable
private fun FactRow(
    fact: PinnedFactEntity,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Text(
            text = fact.content,
            style = MaterialTheme.typography.bodyLarge,
            color = Charcoal,
        )
        if (fact.sinceDate != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "since ${fact.sinceDate}",
                style = MaterialTheme.typography.labelSmall,
                fontStyle = FontStyle.Italic,
                color = CharcoalFaint,
            )
        }
    }
}

@Composable
private fun AddFactSheet(
    onDismiss: () -> Unit,
    onAdd: (content: String, sinceDate: String?) -> Unit,
) {
    var content by remember { mutableStateOf("") }
    var sinceDate by remember { mutableStateOf("") }

    AddEntrySheet(title = "Add Pinned Fact", onDismiss = onDismiss) {
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Fact") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Terracotta,
                unfocusedBorderColor = WarmGray50,
                cursorColor = Terracotta,
                focusedLabelColor = Terracotta,
            ),
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = sinceDate,
            onValueChange = { sinceDate = it },
            label = { Text("Since (optional, e.g. 2024)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Terracotta,
                unfocusedBorderColor = WarmGray50,
                cursorColor = Terracotta,
                focusedLabelColor = Terracotta,
            ),
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(
            onClick = { if (content.isNotBlank()) onAdd(content.trim(), sinceDate) },
            modifier = Modifier.align(Alignment.End),
        ) {
            Text("Add", color = Terracotta)
        }
    }
}

@Composable
private fun EditFactSheet(
    fact: PinnedFactEntity,
    onDismiss: () -> Unit,
    onSave: (PinnedFactEntity) -> Unit,
    onDelete: () -> Unit,
) {
    var content by remember { mutableStateOf(fact.content) }
    var sinceDate by remember { mutableStateOf(fact.sinceDate ?: "") }

    AddEntrySheet(title = "Edit Fact", onDismiss = onDismiss) {
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Fact") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Terracotta,
                unfocusedBorderColor = WarmGray50,
                cursorColor = Terracotta,
                focusedLabelColor = Terracotta,
            ),
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = sinceDate,
            onValueChange = { sinceDate = it },
            label = { Text("Since (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Terracotta,
                unfocusedBorderColor = WarmGray50,
                cursorColor = Terracotta,
                focusedLabelColor = Terracotta,
            ),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = onDelete) {
                Text("Delete", color = ErrorWarm)
            }
            TextButton(
                onClick = {
                    if (content.isNotBlank()) {
                        onSave(
                            fact.copy(
                                content = content.trim(),
                                sinceDate = sinceDate.takeIf { it.isNotBlank() },
                                updatedAt = System.currentTimeMillis(),
                            ),
                        )
                    }
                },
            ) {
                Text("Save", color = Terracotta)
            }
        }
    }
}
