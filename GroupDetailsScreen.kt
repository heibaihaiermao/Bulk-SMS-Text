package com.heibaihaiermao.grouptext.feature.groups

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.heibaihaiermao.grouptext.core.design.GroupTextColors
import com.heibaihaiermao.grouptext.core.design.ScreenFrame
import com.heibaihaiermao.grouptext.feature.contacts.ContactDirectoryRow
import com.heibaihaiermao.grouptext.feature.contacts.DirectoryEmptyState

@Composable
fun GroupDetailsScreen(
    groupId: String,
    onOpenContact: (String) -> Unit,
    onAddExisting: () -> Unit,
    onAddManually: () -> Unit,
    onGroupDeleted: () -> Unit,
    viewModel: GroupDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }
    LaunchedEffect(groupId) { viewModel.load(groupId) }
    LaunchedEffect(state.deleted) { if (state.deleted) onGroupDeleted() }

    val group = state.group
    ScreenFrame(
        title = group?.name ?: "Group Details",
        subtitle = group?.let { if (state.members.size == 1) "1 member" else "${state.members.size} members" },
        reserveBackControl = true,
        compactTitle = true
    ) {
        if (state.isLoading) {
            Text("Loading group…", color = GroupTextColors.SecondaryText)
        } else if (group == null) {
            DirectoryEmptyState("Group not found", "This group may have been deleted.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = onAddExisting, modifier = Modifier.weight(1f)) { Text("Add Existing") }
                    OutlinedButton(onClick = onAddManually, modifier = Modifier.weight(1f)) { Text("Add Manually") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { groupName = group.name; showRenameDialog = true }, modifier = Modifier.weight(1f)) {
                        Text("Rename")
                    }
                    TextButton(onClick = { showDeleteDialog = true }, modifier = Modifier.weight(1f)) {
                        Text("Delete Group")
                    }
                }
                state.message?.let { Text(it, color = GroupTextColors.SecondaryText, style = MaterialTheme.typography.bodySmall) }
                if (state.members.isEmpty()) {
                    DirectoryEmptyState("No members yet", "Add existing contacts or add a person manually.")
                } else {
                    state.members.forEach { contact ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            ContactDirectoryRow(contact = contact, onClick = { onOpenContact(contact.id) })
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End) {
                                TextButton(onClick = { viewModel.remove(contact.id) }) { Text("Remove from group") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Group") },
            text = {
                OutlinedTextField(value = groupName, onValueChange = { groupName = it }, singleLine = true, label = { Text("Group name") })
            },
            confirmButton = {
                TextButton(onClick = { viewModel.rename(groupName); showRenameDialog = false }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete group?") },
            text = { Text("The group and its memberships will be removed. Contacts in this group will remain in your directory.") },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; viewModel.delete() }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Keep group") }
            }
        )
    }
}
