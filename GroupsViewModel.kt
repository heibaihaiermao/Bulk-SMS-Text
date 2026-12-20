package com.heibaihaiermao.grouptext.feature.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.heibaihaiermao.grouptext.domain.model.GroupSummary
import com.heibaihaiermao.grouptext.domain.usecase.groups.CreateGroupOutcome
import com.heibaihaiermao.grouptext.domain.usecase.groups.CreateGroupUseCase
import com.heibaihaiermao.grouptext.domain.usecase.groups.ObserveGroupsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class GroupsViewModel @Inject constructor(
    observeGroups: ObserveGroupsUseCase,
    private val createGroup: CreateGroupUseCase
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val message = MutableStateFlow<String?>(null)

    private val groups = query.flatMapLatest { value ->
        observeGroups(value).map { rows -> value to rows }
    }

    val uiState = combine(groups, message) { (value, rows), status ->
        GroupsUiState(query = value, groups = rows, message = status)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GroupsUiState())

    fun setQuery(value: String) { query.value = value }

    fun create(name: String) {
        viewModelScope.launch {
            when (val result = createGroup(name)) {
                is CreateGroupOutcome.Created -> message.value = "Group created."
                CreateGroupOutcome.InvalidName -> message.value = "Enter a group name."
            }
        }
    }

    fun clearMessage() { message.value = null }
}

data class GroupsUiState(
    val query: String = "",
    val groups: List<GroupSummary> = emptyList(),
    val message: String? = null
)
