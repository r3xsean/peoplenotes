package com.example.peoplenotes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.peoplenotes.data.entity.TagEntity
import com.example.peoplenotes.ui.theme.Charcoal
import com.example.peoplenotes.ui.theme.Cream
import com.example.peoplenotes.ui.theme.Terracotta
import com.example.peoplenotes.ui.theme.WarmGray50

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreatePersonDialog(
    availableTags: List<TagEntity>,
    onDismiss: () -> Unit,
    onCreate: (name: String, selectedTagIds: List<Long>) -> Unit,
    onCreateTag: (name: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    val selectedTagIds = remember { mutableStateListOf<Long>() }
    var newTagName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Cream,
        title = {
            Text(
                text = "New Person",
                style = MaterialTheme.typography.headlineMedium,
                color = Charcoal,
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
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
                Text(
                    text = "Tags",
                    style = MaterialTheme.typography.labelLarge,
                    color = Charcoal,
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (availableTags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        availableTags.forEach { tag ->
                            val isSelected = tag.id in selectedTagIds
                            TagChip(
                                label = tag.name,
                                isSelected = isSelected,
                                onClick = {
                                    if (isSelected) selectedTagIds.remove(tag.id)
                                    else selectedTagIds.add(tag.id)
                                },
                            )
                        }
                    }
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
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(onClick = {
                        onCreateTag(newTagName.trim())
                        newTagName = ""
                    }) {
                        Text("+ Create \"${newTagName.trim()}\"", color = Terracotta)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onCreate(name.trim(), selectedTagIds.toList())
                    }
                },
            ) {
                Text("Create", color = Terracotta)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Charcoal)
            }
        },
    )
}
