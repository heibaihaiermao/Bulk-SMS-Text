package com.heibaihaiermao.grouptext.feature.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heibaihaiermao.grouptext.domain.model.Contact
import com.heibaihaiermao.grouptext.domain.repository.AddGroupMembersResult
import com.heibaihaiermao.grouptext.domain.usecase.contacts.ObserveContactsUseCase
import com.heibaihaiermao.grouptext.domain.usecase.groups.AddContactsToGroupUseCase
import com.heibaihaiermao.grouptext.domain.usecase.groups.ObserveGroupMembersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AddGroupMembersViewModel @Inject constructor(
    private val observeContacts: ObserveContactsUseCase,
    private val observeGroupMembers: ObserveGroupMembersUseCase,
    private val addContactsToGroup: AddContactsToGroupUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddGroupMembersUiState())
    val uiState = _uiState.asStateFlow()
    private val query = MutableStateFlow("")
    private var loadedGroupId: String? = null

    fun load(groupId: String) {
        if (loadedGroupId == groupId) return
        loadedGroupId = groupId
        viewModelScope.launch {
            combine(
                query.flatMapLatest(observeContacts),
                observeGroupMembers(groupId)
            ) { contacts, members ->
                val memberIds = members.map { it.id }.toSet()
                contacts.filterNot { it.id in memberIds }
            }.collect { available -> _uiState.update { it.copy(availableContacts = available) } }
        }
    }

    fun setQuery(value: String) { query.value = value; _uiState.update { it.copy(query = value) } }

    fun toggle(contactId: String, checked: Boolean) = _uiState.update { state ->
        state.copy(selectedIds = if (checked) state.selectedIds + contactId else state.selectedIds - contactId)
    }

    fun addSelected() {
        val groupId = loadedGroupId ?: return
        val selected = _uiState.value.selectedIds
        if (selected.isEmpty() || _uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, message = null) }
            when (val result = addContactsToGroup(groupId, selected)) {
                is AddGroupMembersResult.Added -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        completed = true,
                        message = "${result.addedCount} added; ${result.alreadyAssignedCount} already assigned."
                    )
                }
                AddGroupMembersResult.GroupNotFound -> _uiState.update {
                    it.copy(isSaving = false, message = "This group no longer exists.")
                }
                is AddGroupMembersResult.MissingContacts -> _uiState.update {
                    it.copy(isSaving = false, message = "Some selected contacts no longer exist. Review your selection.")
                }
            }
        }
    }
}

data class AddGroupMembersUiState(
    val query: String = "",
    val availableContacts: List<Contact> = emptyList(),
    val selectedIds: Set<String> = emptySet(),
    val isSaving: Boolean = false,
    val completed: Boolean = false,
    val message: String? = null
)
