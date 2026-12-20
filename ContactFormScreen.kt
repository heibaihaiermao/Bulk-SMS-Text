package com.heibaihaiermao.grouptext.feature.contacts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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

@Composable
fun ContactFormScreen(
    contactId: String?,
    initialGroupId: String?,
    onSaved: (String) -> Unit,
    viewModel: ContactFormViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(contactId, initialGroupId) { viewModel.load(contactId, initialGroupId) }

    ScreenFrame(
        title = if (contactId == null) "Add Contact" else "Edit Contact",
        subtitle = if (contactId == null) "Save this person to your shared directory." else "Update contact details and group memberships.",
        reserveBackControl = true,
        compactTitle = true
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(color = GroupTextColors.Brand)
        } else if (state.savedContactId != null) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(color = GroupTextColors.SoftSurface, shape = MaterialTheme.shapes.medium) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            when {
                                contactId != null -> "Contact updated."
                                initialGroupId != null && state.savedContactCreated -> "Contact saved and added to this group."
                                initialGroupId != null -> "This phone number already exists. The existing contact was reused and added to this group."
                                state.savedContactCreated -> "Contact saved to your directory."
                                else -> "This phone number already exists. The existing contact was reused."
                            },
                            color = GroupTextColors.MainText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                Button(
                    onClick = { onSaved(state.savedContactId!!) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        when {
                            initialGroupId != null -> "Return to Group"
                            contactId != null -> "Done"
                            else -> "View Contact"
                        }
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = state.displayName,
                    onValueChange = viewModel::setDisplayName,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Name") }
                )
                OutlinedTextField(
                    value = state.rawPhone,
                    onValueChange = viewModel::setRawPhone,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Phone number") },
                    placeholder = { Text("Enter phone number") }
                )
                Text("Group memberships", style = MaterialTheme.typography.titleSmall, color = GroupTextColors.MainText)
                Text(
                    "A contact can belong to more than one group, or no groups.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GroupTextColors.SecondaryText
                )
                if (state.groups.isEmpty()) {
                    Text("No groups available yet.", color = GroupTextColors.SecondaryText, style = MaterialTheme.typography.bodySmall)
                } else {
                    state.groups.forEach { group ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Checkbox(
                                checked = group.id in state.selectedGroupIds,
                                onCheckedChange = { checked -> viewModel.toggleGroup(group.id, checked) }
                            )
                            Text(group.name, color = GroupTextColors.MainText)
                        }
                    }
                }
                state.errorMessage?.let { message ->
                    Surface(color = GroupTextColors.SoftSurface, shape = MaterialTheme.shapes.medium) {
                        Text(
                            message,
                            modifier = Modifier.padding(12.dp),
                            color = GroupTextColors.MainText,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Button(
                    onClick = { viewModel.save(contactId) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSaving
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator()
                    } else {
                        Text(if (contactId == null) "Save Contact" else "Save Changes")
                    }
                }
            }
        }
    }
}
