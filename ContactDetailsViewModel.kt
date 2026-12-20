package com.heibaihaiermao.grouptext.feature.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heibaihaiermao.grouptext.domain.model.Contact
import com.heibaihaiermao.grouptext.domain.model.Group
import com.heibaihaiermao.grouptext.domain.usecase.contacts.DeleteContactUseCase
import com.heibaihaiermao.grouptext.domain.usecase.contacts.ObserveContactGroupsUseCase
import com.heibaihaiermao.grouptext.domain.usecase.contacts.ObserveContactUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ContactDetailsViewModel @Inject constructor(
    private val observeContact: ObserveContactUseCase,
    private val observeContactGroups: ObserveContactGroupsUseCase,
    private val deleteContact: DeleteContactUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ContactDetailsUiState())
    val uiState = _uiState.asStateFlow()
    private var loadedId: String? = null

    fun load(contactId: String) {
        if (loadedId == contactId) return
        loadedId = contactId
        viewModelScope.launch {
            combine(observeContact(contactId), observeContactGroups(contactId)) { contact, groups ->
                ContactDetailsUiState(contact = contact, groups = groups, isLoading = false)
            }.collect { state -> _uiState.value = state }
        }
    }

    fun delete() {
        val id = loadedId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            val deleted = deleteContact(id)
            _uiState.update { it.copy(isDeleting = false, deleted = deleted) }
        }
    }
}

data class ContactDetailsUiState(
    val contact: Contact? = null,
    val groups: List<Group> = emptyList(),
    val isLoading: Boolean = true,
    val isDeleting: Boolean = false,
    val deleted: Boolean = false
)
