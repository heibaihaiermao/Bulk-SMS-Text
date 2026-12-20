package com.heibaihaiermao.grouptext.feature.templates

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import com.heibaihaiermao.grouptext.core.design.GroupTextColors
import com.heibaihaiermao.grouptext.core.design.ScreenFrame

@Composable
fun TemplatesScreen() {
    ScreenFrame(title = "Templates", subtitle = "Save messages you use regularly.") {
        Text(
            "Template creation, editing, favourites, search, and safe copy-into-draft behaviour are implemented in Phase 4.",
            style = MaterialTheme.typography.bodyMedium,
            color = GroupTextColors.SecondaryText,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}
