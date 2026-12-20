package com.heibaihaiermao.grouptext.feature.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heibaihaiermao.grouptext.domain.model.Contact
import com.heibaihaiermao.grouptext.domain.model.Group
import com.heibaihaiermao.grouptext.domain.usecase.groups.DeleteGroupUseCase
import com.heibaihaiermao.grouptext.domain.usecase.groups.ObserveGroupMembersUseCase
import com.heibaihaiermao.grouptext.domain.usecase.groups.ObserveGroupUseCase
import com.heibaihaiermao.grouptext.domain.usecase.groups.RemoveContactFromGroupUseCase
import com.heibaihaiermao.grouptext.domain.usecase.groups.RenameGroupOutcome
import com.heibaihaiermao.grouptext.domain.usecase.groups.RenameGroupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class GroupDetailsViewModel @Inject constructor(
    private val observeGroup: ObserveGroupUseCase,
    private val observeMembers: ObserveGroupMembersUseCase,
    private val renameGroup: RenameGroupUseCase,
    private val deleteGroup: DeleteGroupUseCase,
    private val removeContact: RemoveContactFromGroupUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(GroupDetailsUiState())
    val uiState = _uiState.asStateFlow()
    private var loadedId: String? = null

    fun load(groupId: String) {
        if (loadedId == groupId) return
        loadedId = groupId
        viewModelScope.launch {
            combine(observeGroup(groupId), observeMembers(groupId)) { group, members ->
                GroupDetailsUiState(group = group, members = members, isLoading = false)
            }.collect { state -> _uiState.value = state }
        }
    }

    fun rename(name: String) {
        val id = loadedId ?: return
        viewModelScope.launch {
            when (val result = renameGroup(id, name)) {
                is RenameGroupOutcome.Renamed -> _uiState.update { it.copy(message = "Group renamed.") }
                RenameGroupOutcome.InvalidName -> _uiState.update { it.copy(message = "Enter a group name.") }
                RenameGroupOutcome.GroupNotFound -> _uiState.update { it.copy(message = "This group could not be found.") }
            }
        }
    }

    fun remove(contactId: String) {
        val id = loadedId ?: return
        viewModelScope.launch {
            val removed = removeContact(id, contactId)
            _uiState.update { it.copy(message = if (removed) "Contact removed from this group." else "This membership no longer exists.") }
        }
    }

    fun delete() {
        val id = loadedId ?: return
        viewModelScope.launch {
            if (deleteGroup(id)) _uiState.update { it.copy(deleted = true) }
            else _uiState.update { it.copy(message = "This group could not be found.") }
        }
    }
}

data class GroupDetailsUiState(
    val group: Group? = null,
    val members: List<Contact> = emptyList(),
    val isLoading: Boolean = true,
    val deleted: Boolean = false,
    val message: String? = null
)
