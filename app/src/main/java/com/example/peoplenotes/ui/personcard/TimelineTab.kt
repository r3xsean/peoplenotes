package com.example.peoplenotes.ui.personcard

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.peoplenotes.data.entity.TimelineEntryEntity
import com.example.peoplenotes.ui.components.AddEntrySheet
import com.example.peoplenotes.ui.components.DateSeparator
import com.example.peoplenotes.ui.theme.Charcoal
import com.example.peoplenotes.ui.theme.ErrorWarm
import com.example.peoplenotes.ui.theme.CharcoalFaint
import com.example.peoplenotes.ui.theme.Terracotta
import com.example.peoplenotes.ui.theme.WarmGray50
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TimelineTab(
    entries: List<TimelineEntryEntity>,
    onAddEntry: (content: String, date: Long) -> Unit,
    onEditEntry: (TimelineEntryEntity) -> Unit,
    onDeleteEntry: (TimelineEntryEntity) -> Unit,
    onPinEntry: (TimelineEntryEntity) -> Unit,
) {
    var showAddSheet by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<TimelineEntryEntity?>(null) }
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text("No timeline entries yet", style = MaterialTheme.typography.bodyLarge, color = CharcoalFaint)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 80.dp),
            ) {
                itemsIndexed(entries, key = { _, entry -> entry.id }) { index, entry ->
                    // Show date separator for first entry and when date changes
                    if (index == 0) {
                        DateSeparator(dateText = dateFormat.format(Date(entry.date)))
                    } else {
                        val prevDate = formatDay(entries[index - 1].date)
                        val currDate = formatDay(entry.date)
                        if (prevDate != currDate) {
                            DateSeparator(dateText = dateFormat.format(Date(entry.date)))
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { editingEntry = entry }
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = entry.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Charcoal,
                        )
                    }
                }
            }
        }

        IconButton(
            onClick = { showAddSheet = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add entry", tint = Terracotta)
        }
    }

    if (showAddSheet) {
        AddTimelineEntrySheet(
            onDismiss = { showAddSheet = false },
            onAdd = { content, date ->
                onAddEntry(content, date)
                showAddSheet = false
            },
        )
    }

    editingEntry?.let { entry ->
        EditTimelineEntrySheet(
            entry = entry,
            onDismiss = { editingEntry = null },
            onSave = { updated ->
                onEditEntry(updated)
                editingEntry = null
            },
            onDelete = {
                onDeleteEntry(entry)
                editingEntry = null
            },
            onPin = {
                onPinEntry(entry)
                editingEntry = null
            },
        )
    }
}

private fun formatDay(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTimelineEntrySheet(
    onDismiss: () -> Unit,
    onAdd: (content: String, date: Long) -> Unit,
) {
    var content by remember { mutableStateOf("") }
    var selectedDate by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    AddEntrySheet(title = "Add Timeline Entry", onDismiss = onDismiss) {
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("What happened?") },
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
            value = dateFormat.format(Date(selectedDate)),
            onValueChange = {},
            label = { Text("Date") },
            readOnly = true,
            enabled = false,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true },
            colors = OutlinedTextFieldDefaults.colors(
                disabledBorderColor = WarmGray50,
                disabledTextColor = Charcoal,
                disabledLabelColor = CharcoalFaint,
            ),
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(
            onClick = { if (content.isNotBlank()) onAdd(content.trim(), selectedDate) },
            modifier = Modifier.align(Alignment.End),
        ) {
            Text("Add", color = Terracotta)
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { selectedDate = it }
                    showDatePicker = false
                }) {
                    Text("OK", color = Terracotta)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = Charcoal)
                }
            },
        ) {
            DatePicker(state = state)
        }
    }
}

@Composable
private fun EditTimelineEntrySheet(
    entry: TimelineEntryEntity,
    onDismiss: () -> Unit,
    onSave: (TimelineEntryEntity) -> Unit,
    onDelete: () -> Unit,
    onPin: () -> Unit,
) {
    var content by remember { mutableStateOf(entry.content) }

    AddEntrySheet(title = "Edit Entry", onDismiss = onDismiss) {
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("What happened?") },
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
            Row {
                TextButton(onClick = onDelete) {
                    Text("Delete", color = ErrorWarm)
                }
                TextButton(onClick = onPin) {
                    Text("Pin", color = Charcoal)
                }
            }
            TextButton(
                onClick = {
                    if (content.isNotBlank()) {
                        onSave(entry.copy(content = content.trim(), updatedAt = System.currentTimeMillis()))
                    }
                },
            ) {
                Text("Save", color = Terracotta)
            }
        }
    }
}
