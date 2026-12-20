package com.heibaihaiermao.grouptext.feature.contacts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.heibaihaiermao.grouptext.core.design.GroupTextColors
import com.heibaihaiermao.grouptext.core.design.ScreenFrame
import com.heibaihaiermao.grouptext.domain.model.Contact

@Composable
fun ContactsScreen(
    onAddContact: () -> Unit,
    onOpenContact: (String) -> Unit,
    viewModel: ContactsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenFrame(title = "Contacts", subtitle = "Your shared local contact directory.") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onAddContact, modifier = Modifier.fillMaxWidth()) {
                Text("Add Contact")
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search contacts") },
                placeholder = { Text("Name or phone number") }
            )
            Text(
                "${state.contacts.size} contacts",
                style = MaterialTheme.typography.labelMedium,
                color = GroupTextColors.SecondaryText
            )
            if (state.contacts.isEmpty()) {
                DirectoryEmptyState(
                    title = if (state.query.isBlank()) "No contacts yet" else "No matching contacts",
                    description = if (state.query.isBlank()) {
                        "Add a contact to start building your shared directory."
                    } else {
                        "Try another name or phone number."
                    }
                )
            } else {
                state.contacts.forEach { contact ->
                    ContactDirectoryRow(contact = contact, onClick = { onOpenContact(contact.id) })
                }
            }
        }
    }
}

@Composable
internal fun ContactDirectoryRow(contact: Contact, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = GroupTextColors.Page,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, GroupTextColors.Border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(contact.displayName, color = GroupTextColors.MainText, style = MaterialTheme.typography.titleSmall)
                Text(contact.rawPhone, color = GroupTextColors.SecondaryText, style = MaterialTheme.typography.bodySmall)
            }
            Text("›", color = GroupTextColors.SecondaryText, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
internal fun DirectoryEmptyState(title: String, description: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = GroupTextColors.SoftSurface,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = GroupTextColors.MainText, style = MaterialTheme.typography.titleSmall)
            Text(description, color = GroupTextColors.SecondaryText, style = MaterialTheme.typography.bodySmall)
        }
    }
}
