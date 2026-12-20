package com.heibaihaiermao.grouptext.feature.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heibaihaiermao.grouptext.domain.model.Contact
import com.heibaihaiermao.grouptext.domain.usecase.contacts.ObserveContactsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class ContactsViewModel @Inject constructor(
    observeContacts: ObserveContactsUseCase
) : ViewModel() {
    private val query = MutableStateFlow("")

    val uiState = query
        .flatMapLatest { value ->
            observeContacts(value).map { contacts -> ContactsUiState(value, contacts) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ContactsUiState())

    fun setQuery(value: String) {
        query.value = value
    }
}

data class ContactsUiState(
    val query: String = "",
    val contacts: List<Contact> = emptyList()
)
