package com.heibaihaiermao.grouptext.feature.groups

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import com.heibaihaiermao.grouptext.core.design.GroupTextColors
import com.heibaihaiermao.grouptext.core.design.ScreenFrame

@Composable
fun GroupsScreen() {
    ScreenFrame(title = "Groups", subtitle = "Organize contacts into reusable groups.") {
        Text(
            "Group creation, membership management, search, and member counts are implemented in Phase 2.",
            style = MaterialTheme.typography.bodyMedium,
            color = GroupTextColors.SecondaryText,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
