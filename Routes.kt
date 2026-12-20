package com.heibaihaiermao.grouptext.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object NewMessageRoute : NavKey

@Serializable
data object ContactsRoute : NavKey

@Serializable
data object GroupsRoute : NavKey

@Serializable
data object TemplatesRoute : NavKey

@Serializable
data object SettingsRoute : NavKey

@Serializable
data object SelectAudienceRoute : NavKey

@Serializable
data object SavedTemplatesPickerRoute : NavKey

@Serializable
data class ContactDetailsRoute(val contactId: String) : NavKey

@Serializable
data class ContactFormRoute(
    val contactId: String? = null,
    val initialGroupId: String? = null
) : NavKey

@Serializable
data class GroupDetailsRoute(val groupId: String) : NavKey

@Serializable
data class AddGroupMembersRoute(val groupId: String) : NavKey

enum class PrimaryTab(val label: String) {
    NEW_MESSAGE("New Message"),
    CONTACTS("Contacts"),
    GROUPS("Groups"),
    TEMPLATES("Templates")
}
