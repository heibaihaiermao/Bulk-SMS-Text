package com.heibaihaiermao.grouptext.core.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonAddAlt1
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.compose.ui.text.style.TextAlign
import com.heibaihaiermao.grouptext.R
import com.heibaihaiermao.grouptext.core.design.GroupTextColors
import com.heibaihaiermao.grouptext.feature.contacts.ContactsScreen
import com.heibaihaiermao.grouptext.feature.groups.GroupsScreen
import com.heibaihaiermao.grouptext.feature.home.NewMessageScreen
import com.heibaihaiermao.grouptext.feature.settings.SettingsScreen
import com.heibaihaiermao.grouptext.feature.templates.TemplatesScreen

@Composable
fun GroupTextApp() {
    var selectedTab by rememberSaveable { mutableStateOf(PrimaryTab.NEW_MESSAGE) }

    val newMessageStack = rememberNavBackStack(NewMessageRoute)
    val contactsStack = rememberNavBackStack(ContactsRoute)
    val groupsStack = rememberNavBackStack(GroupsRoute)
    val templatesStack = rememberNavBackStack(TemplatesRoute)

    val activeStack = when (selectedTab) {
        PrimaryTab.NEW_MESSAGE -> newMessageStack
        PrimaryTab.CONTACTS -> contactsStack
        PrimaryTab.GROUPS -> groupsStack
        PrimaryTab.TEMPLATES -> templatesStack
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GroupTextColors.Page)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = GroupTextColors.Page,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                PrimaryBottomNavigation(
                    selectedTab = selectedTab,
                    onTabSelected = { requestedTab ->
                        if (requestedTab == selectedTab) {
                            while (activeStack.size > 1) activeStack.removeLastOrNull()
                        } else {
                            selectedTab = requestedTab
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavDisplay(
                    backStack = activeStack,
                    onBack = { if (activeStack.size > 1) activeStack.removeLastOrNull() },
                    // The approved interaction uses an immediate page change, not a slide or fade.
                    transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                    popTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                    predictivePopTransitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
                    entryProvider = entryProvider {
                        entry<NewMessageRoute> {
                            NewMessageScreen(
                                onSelectAudience = { activeStack.add(SelectAudienceRoute) },
                                onOpenSavedTemplates = { activeStack.add(SavedTemplatesPickerRoute) }
                            )
                        }
                        entry<ContactsRoute> { ContactsScreen() }
                        entry<GroupsRoute> { GroupsScreen() }
                        entry<TemplatesRoute> { TemplatesScreen() }
                        entry<SettingsRoute> { SettingsScreen() }
                        entry<SelectAudienceRoute> {
                            ShellPlaceholderScreen(
                                title = "Select Audience",
                                phaseLabel = "Phase 3",
                                description = "The unified audience builder will be implemented after the Contacts and Groups foundations."
                            )
                        }
                        entry<SavedTemplatesPickerRoute> {
                            ShellPlaceholderScreen(
                                title = "Saved Templates",
                                phaseLabel = "Phase 4",
                                description = "The saved-template picker and template insertion workflow will be implemented in Phase 4."
                            )
                        }
                    }
                )
            }
        }

        // Fixed artwork is drawn AFTER the scrollable Scaffold, so scrolling content
        // can never paint over the wave. The SVG's white lower field matches the page.
        WaveHeader(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(1f)
        )
        FixedTopControls(
            canGoBack = activeStack.size > 1,
            onBack = { if (activeStack.size > 1) activeStack.removeLastOrNull() },
            onSettings = { activeStack.add(SettingsRoute) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(2f)
        )
    }
}

@Composable
private fun WaveHeader(modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .clipToBounds()
    ) {
        val naturalHeight = maxWidth * (110f / 424f)
        Image(
            painter = painterResource(R.drawable.top_wave),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .fillMaxWidth()
                .requiredHeight(naturalHeight)
                .align(Alignment.TopCenter)
                // Less-negative offset moves the layered wave transition down.
                .offset(y = -(naturalHeight * 0.12f))
        )
    }
}

@Composable
private fun FixedTopControls(
    canGoBack: Boolean,
    onBack: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 22.dp)
            .height(48.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (canGoBack) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .semantics { contentDescription = "Back" }
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = null,
                    tint = GroupTextColors.SecondaryText
                )
            }
        } else {
            Box(modifier = Modifier.size(44.dp))
        }
        Box(modifier = Modifier.weight(1f))
        IconButton(
            onClick = onSettings,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .semantics { contentDescription = "Settings" }
        ) {
            Icon(
                Icons.Outlined.Settings,
                contentDescription = null,
                tint = GroupTextColors.SecondaryText
            )
        }
    }
}

@Composable
private fun PrimaryBottomNavigation(
    selectedTab: PrimaryTab,
    onTabSelected: (PrimaryTab) -> Unit
) {
    NavigationBar(
        modifier = Modifier.padding(horizontal = 14.dp),
        containerColor = Color.White,
        tonalElevation = 0.dp,
        windowInsets = NavigationBarDefaults.windowInsets
    ) {
        val items = listOf(
            Triple(PrimaryTab.NEW_MESSAGE, Icons.Outlined.Home, "New Message"),
            Triple(PrimaryTab.CONTACTS, Icons.Outlined.PersonOutline, "Contacts"),
            Triple(PrimaryTab.GROUPS, Icons.Outlined.PersonAddAlt1, "Groups"),
            Triple(PrimaryTab.TEMPLATES, Icons.Outlined.BookmarkBorder, "Templates")
        )
        items.forEach { (tab, icon, label) ->
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) },
                icon = { Icon(icon, contentDescription = null) },
                label = { Text(
                    text = label,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    fontSize = 10.sp,
                    softWrap = false
                ) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = GroupTextColors.Brand,
                    selectedTextColor = GroupTextColors.Brand,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = GroupTextColors.SecondaryText,
                    unselectedTextColor = GroupTextColors.SecondaryText
                )
            )
        }
    }
}

@Composable
private fun ShellPlaceholderScreen(
    title: String,
    phaseLabel: String,
    description: String
) {
    com.heibaihaiermao.grouptext.core.design.ScreenFrame(
        title = title,
        reserveBackControl = true,
        compactTitle = true
    ) {
        Surface(
            color = GroupTextColors.SoftSurface,
            shape = MaterialTheme.shapes.large
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    phaseLabel,
                    color = GroupTextColors.Brand,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    description,
                    color = GroupTextColors.SecondaryText,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
            }
        }
    }
}
