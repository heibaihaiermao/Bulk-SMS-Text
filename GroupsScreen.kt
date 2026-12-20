package com.heibaihaiermao.grouptext.feature.groups

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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

@Composable
fun GroupsScreen(
    onOpenGroup: (String) -> Unit,
    viewModel: GroupsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }

    ScreenFrame(title = "Groups", subtitle = "Organize contacts into reusable groups.") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { groupName = ""; showCreateDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Create Group")
            }
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::setQuery,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search groups") }
            )
            state.message?.let { Text(it, color = GroupTextColors.SecondaryText, style = MaterialTheme.typography.bodySmall) }
            if (state.groups.isEmpty()) {
                com.heibaihaiermao.grouptext.feature.contacts.DirectoryEmptyState(
                    title = if (state.query.isBlank()) "No groups yet" else "No matching groups",
                    description = if (state.query.isBlank()) "Create a group to organize contacts." else "Try another group name."
                )
            } else {
                state.groups.forEach { group ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenGroup(group.id) },
                        color = GroupTextColors.Page,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, GroupTextColors.Border)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(group.name, color = GroupTextColors.MainText, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    if (group.memberCount == 1) "1 member" else "${group.memberCount} members",
                                    color = GroupTextColors.SecondaryText,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text("›", color = GroupTextColors.SecondaryText, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Group") },
            text = {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    singleLine = true,
                    label = { Text("Group name") }
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.create(groupName); showCreateDialog = false }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}
