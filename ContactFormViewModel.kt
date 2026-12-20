package com.heibaihaiermao.grouptext.feature.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heibaihaiermao.grouptext.domain.model.GroupSummary
import com.heibaihaiermao.grouptext.domain.phone.PhoneNumberNormalizationFailure
import com.heibaihaiermao.grouptext.domain.repository.ContactGroupAssignmentResult
import com.heibaihaiermao.grouptext.domain.usecase.contacts.ObserveContactGroupsUseCase
import com.heibaihaiermao.grouptext.domain.usecase.contacts.ObserveContactUseCase
import com.heibaihaiermao.grouptext.domain.usecase.contacts.SaveContactOutcome
import com.heibaihaiermao.grouptext.domain.usecase.contacts.SaveContactUseCase
import com.heibaihaiermao.grouptext.domain.usecase.contacts.SetContactGroupsUseCase
import com.heibaihaiermao.grouptext.domain.usecase.contacts.UpdateContactOutcome
import com.heibaihaiermao.grouptext.domain.usecase.contacts.UpdateContactUseCase
import com.heibaihaiermao.grouptext.domain.usecase.groups.ObserveGroupsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ContactFormViewModel @Inject constructor(
    private val observeContact: ObserveContactUseCase,
    private val observeContactGroups: ObserveContactGroupsUseCase,
    private val observeGroups: ObserveGroupsUseCase,
    private val saveContact: SaveContactUseCase,
    private val updateContact: UpdateContactUseCase,
    private val setContactGroups: SetContactGroupsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ContactFormUiState())
    val uiState = _uiState.asStateFlow()
    private var loadedKey: Pair<String?, String?>? = null

    fun load(contactId: String?, initialGroupId: String?) {
        val key = contactId to initialGroupId
        if (loadedKey == key) return
        loadedKey = key
        viewModelScope.launch {
            observeGroups().collect { groups ->
                _uiState.update { it.copy(groups = groups) }
            }
        }
        if (contactId == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    selectedGroupIds = if (initialGroupId == null) emptySet() else setOf(initialGroupId)
                )
            }
            return
        }
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val contact = observeContact(contactId).first()
            if (contact == null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "This contact could not be found.")
                }
                return@launch
            }
            val selected = observeContactGroups(contactId).first().map { it.id }.toSet()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    displayName = contact.displayName,
                    rawPhone = contact.rawPhone,
                    selectedGroupIds = selected
                )
            }
        }
    }

    fun setDisplayName(value: String) = _uiState.update { it.copy(displayName = value, errorMessage = null) }
    fun setRawPhone(value: String) = _uiState.update { it.copy(rawPhone = value, errorMessage = null) }
    fun toggleGroup(groupId: String, checked: Boolean) = _uiState.update { state ->
        state.copy(
            selectedGroupIds = if (checked) state.selectedGroupIds + groupId else state.selectedGroupIds - groupId,
            errorMessage = null
        )
    }

    fun save(contactId: String?) {
        val snapshot = _uiState.value
        if (snapshot.isSaving || snapshot.savedContactId != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            if (contactId == null) {
                when (val result = saveContact(
                    displayName = snapshot.displayName,
                    rawPhone = snapshot.rawPhone,
                    groupIds = snapshot.selectedGroupIds
                )) {
                    is SaveContactOutcome.Saved -> _uiState.update {
                        it.copy(
                            isSaving = false,
                            savedContactId = result.contact.id,
                            savedContactCreated = result.created
                        )
                    }
                    SaveContactOutcome.InvalidDisplayName -> showError("Enter a contact name.")
                    is SaveContactOutcome.InvalidPhone -> showError(phoneError(result.reason))
                    is SaveContactOutcome.MissingGroups -> showError("One or more selected groups no longer exist. Review your selection.")
                }
            } else {
                when (val result = updateContact(
                    contactId = contactId,
                    displayName = snapshot.displayName,
                    rawPhone = snapshot.rawPhone
                )) {
                    is UpdateContactOutcome.Updated -> when (
                        val membershipResult = setContactGroups(contactId, snapshot.selectedGroupIds)
                    ) {
                        is ContactGroupAssignmentResult.Updated -> _uiState.update {
                            it.copy(isSaving = false, savedContactId = contactId, savedContactCreated = false)
                        }
                        ContactGroupAssignmentResult.ContactNotFound -> showError("This contact no longer exists.")
                        is ContactGroupAssignmentResult.MissingGroups -> showError("One or more selected groups no longer exist. Review your selection.")
                    }
                    UpdateContactOutcome.InvalidDisplayName -> showError("Enter a contact name.")
                    is UpdateContactOutcome.InvalidPhone -> showError(phoneError(result.reason))
                    UpdateContactOutcome.ContactNotFound -> showError("This contact could not be found.")
                    is UpdateContactOutcome.DuplicatePhoneNumber -> showError(
                        "That phone number already belongs to ${result.existingContact.displayName}. Use that contact instead."
                    )
                }
            }
        }
    }

    private fun showError(message: String) {
        _uiState.update { it.copy(isSaving = false, errorMessage = message) }
    }

    private fun phoneError(reason: PhoneNumberNormalizationFailure): String = when (reason) {
        PhoneNumberNormalizationFailure.EMPTY_INPUT -> "Enter a phone number."
        PhoneNumberNormalizationFailure.INVALID_DEFAULT_REGION -> "The default country setting is not valid. Check Settings."
        PhoneNumberNormalizationFailure.INVALID_FORMAT -> "Enter a valid phone number, including the country code when needed."
        PhoneNumberNormalizationFailure.INVALID_NUMBER -> "This phone number is not valid. Check the number and try again."
        PhoneNumberNormalizationFailure.UNSUPPORTED_EXTENSION -> "Phone extensions are not supported. Enter the number without an extension."
    }
}

data class ContactFormUiState(
    val displayName: String = "",
    val rawPhone: String = "",
    val groups: List<GroupSummary> = emptyList(),
    val selectedGroupIds: Set<String> = emptySet(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val savedContactId: String? = null,
    val savedContactCreated: Boolean = false,
    val errorMessage: String? = null
)
