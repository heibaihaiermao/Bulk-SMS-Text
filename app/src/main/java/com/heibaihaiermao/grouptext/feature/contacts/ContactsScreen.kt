package com.heibaihaiermao.grouptext.feature.contacts

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import com.heibaihaiermao.grouptext.core.design.GroupTextColors
import com.heibaihaiermao.grouptext.core.design.ScreenFrame

@Composable
fun ContactsScreen() {
    ScreenFrame(title = "Contacts", subtitle = "Your shared local contact directory.") {
        Text(
            "Contact creation, search, editing, imports, and group memberships are implemented in Phase 2 and Phase 4.",
            style = MaterialTheme.typography.bodyMedium,
            color = GroupTextColors.SecondaryText,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
