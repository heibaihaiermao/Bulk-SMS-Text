package com.heibaihaiermao.grouptext.core.design

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ScreenFrame(
    title: String,
    subtitle: String? = null,
    reserveBackControl: Boolean = false,
    compactTitle: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 68.dp, bottom = 28.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (reserveBackControl) Spacer(Modifier.width(44.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = if (compactTitle) 22.sp else 28.sp,
                    lineHeight = if (compactTitle) 28.sp else 34.sp,
                    fontWeight = if (compactTitle) FontWeight.SemiBold else FontWeight.Bold,
                    letterSpacing = if (compactTitle) (-0.45).sp else (-0.6).sp
                ),
                color = GroupTextColors.MainText
            )
        }
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = GroupTextColors.SecondaryText,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        Column(
            modifier = Modifier.padding(top = if (subtitle == null) 12.dp else 16.dp),
            content = content
        )
    }
}