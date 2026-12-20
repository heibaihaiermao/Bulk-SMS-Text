package com.heibaihaiermao.grouptext.feature.groups

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
fun AddGroupMembersScreen(
    groupId: String,
    onDone: () -> Unit,
    viewModel: AddGroupMembersViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(groupId) { viewModel.load(groupId) }
    LaunchedEffect(state.completed) { if (state.completed) onDone() }

    ScreenFrame(
        title = "Add Group Members",
        subtitle = "Select existing contacts from your shared directory.",
        reserveBackControl = true,
        compactTitle = true
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search contacts") }
            )
            Text("${state.selectedIds.size} selected", color = GroupTextColors.SecondaryText, style = MaterialTheme.typography.labelMedium)
            if (state.availableContacts.isEmpty()) {
                DirectoryEmptyState("No available contacts", "All existing contacts are already members, or the directory is empty.")
            } else {
                state.availableContacts.forEach { contact ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Checkbox(
                            checked = contact.id in state.selectedIds,
                            onCheckedChange = { checked -> viewModel.toggle(contact.id, checked) }
                        )
                        androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f)) {
                            ContactDirectoryRow(contact = contact, onClick = { viewModel.toggle(contact.id, contact.id !in state.selectedIds) })
                        }
                    }
                }
            }
            state.message?.let { Text(it, color = GroupTextColors.SecondaryText, style = MaterialTheme.typography.bodySmall) }
            Button(
                onClick = viewModel::addSelected,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.selectedIds.isNotEmpty() && !state.isSaving
            ) {
                Text(if (state.isSaving) "Adding…" else "Add Selected Contacts")
            }
        }
    }
}
