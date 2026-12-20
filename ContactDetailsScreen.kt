package com.heibaihaiermao.grouptext.feature.contacts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.heibaihaiermao.grouptext.core.design.GroupTextColors
import com.heibaihaiermao.grouptext.core.design.ScreenFrame

@Composable
fun ContactDetailsScreen(
    contactId: String,
    onEditContact: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: ContactDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    LaunchedEffect(contactId) { viewModel.load(contactId) }
    LaunchedEffect(state.deleted) { if (state.deleted) onDeleted() }

    ScreenFrame(title = state.contact?.displayName ?: "Contact Details", reserveBackControl = true, compactTitle = true) {
        val contact = state.contact
        if (state.isLoading) {
            Text("Loading contact…", color = GroupTextColors.SecondaryText)
        } else if (contact == null) {
            DirectoryEmptyState("Contact not found", "This contact may have been deleted.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Phone number", color = GroupTextColors.SecondaryText, style = MaterialTheme.typography.labelMedium)
                    Text(contact.rawPhone, color = GroupTextColors.MainText, style = MaterialTheme.typography.bodyLarge)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Group memberships", color = GroupTextColors.MainText, style = MaterialTheme.typography.titleSmall)
                    if (state.groups.isEmpty()) {
                        Text("This contact is not assigned to a group.", color = GroupTextColors.SecondaryText, style = MaterialTheme.typography.bodySmall)
                    } else {
                        state.groups.forEach { group ->
                            Text(group.name, color = GroupTextColors.SecondaryText, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                Button(onClick = onEditContact, modifier = Modifier.fillMaxWidth()) {
                    Text("Edit Contact")
                }
                OutlinedButton(onClick = { showDeleteConfirmation = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Delete Contact")
                }
            }
        }
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete contact?") },
            text = { Text("This removes the contact from the shared directory and all of its group memberships.") },
            confirmButton = {
                TextButton(onClick = { showDeleteConfirmation = false; viewModel.delete() }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) { Text("Keep contact") }
            }
        )
    }
}
