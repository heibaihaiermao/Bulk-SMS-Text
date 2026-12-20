package com.heibaihaiermao.grouptext.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.PersonAddAlt1
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heibaihaiermao.grouptext.core.design.GroupTextColors
import com.heibaihaiermao.grouptext.core.design.ScreenFrame
import kotlin.math.ceil

@Composable
fun NewMessageScreen(
    onSelectAudience: () -> Unit,
    onOpenSavedTemplates: () -> Unit
) {
    var messageBody by rememberSaveable { mutableStateOf("") }
    val segmentCount = when {
        messageBody.isBlank() -> 0
        messageBody.length <= 160 -> 1
        else -> ceil(messageBody.length / 153.0).toInt()
    }
    
    ScreenFrame(title = "New Message") {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            MessageComposerCard(
                messageBody = messageBody,
                onMessageChanged = { messageBody = it },
                segmentCount = segmentCount
            )

            SavedTemplateShelf(onOpenSavedTemplates = onOpenSavedTemplates)

            HorizontalDivider(color = GroupTextColors.Border)

            RecipientSummary(
                onSelectAudience = onSelectAudience
            )

            Button(
                onClick = {},
                enabled = false, // Audience selection is not connected yet, so review remains unavailable.
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = Color(0xFFAFC2BF),
                    disabledContentColor = Color.White
                )
            ) {
                Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("Review and Send", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }

            RecentSendsEmptyState()
        }
    }
}

@Composable
private fun MessageComposerCard(
    messageBody: String,
    onMessageChanged: (String) -> Unit,
    segmentCount: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = GroupTextColors.Page,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, GroupTextColors.Border),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp),
                contentAlignment = Alignment.TopStart
            ) {
                if (messageBody.isEmpty()) {
                    Text(
                        text = "Write your message...",
                        color = GroupTextColors.SecondaryText.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                BasicTextField(
                    value = messageBody,
                    onValueChange = onMessageChanged,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        color = GroupTextColors.MainText,
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    ),
                    minLines = 3
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${messageBody.length} / 160",
                    color = GroupTextColors.SecondaryText,
                    fontSize = 12.sp
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    if (segmentCount == 1) "1 SMS segment" else "$segmentCount SMS segments",
                    color = GroupTextColors.SecondaryText,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun SavedTemplateShelf(onOpenSavedTemplates: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenSavedTemplates),
        color = GroupTextColors.SoftSurface,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.BookmarkBorder,
                    contentDescription = null,
                    tint = GroupTextColors.Brand
                )
                Text(
                    "Saved Templates",
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp),
                    color = GroupTextColors.MainText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = GroupTextColors.MainText
                )
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp),
                color = GroupTextColors.Page,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GroupTextColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "No saved templates yet",
                        color = GroupTextColors.MainText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Your saved message previews will appear here.",
                        color = GroupTextColors.SecondaryText,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun RecipientSummary(onSelectAudience: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clickable(onClick = onSelectAudience), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.PersonAddAlt1,
                contentDescription = null,
                tint = GroupTextColors.SecondaryText
            )
            Text(
                "Recipients",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp),
                color = GroupTextColors.MainText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = GroupTextColors.SecondaryText
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = GroupTextColors.Page,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, GroupTextColors.Border)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "No recipients selected yet",
                    color = GroupTextColors.MainText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    "Choose groups or add people to build your audience.",
                    color = GroupTextColors.SecondaryText,
                    fontSize = 13.sp
                )
                Button(
                    onClick = onSelectAudience,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GroupTextColors.Brand,
                        contentColor = Color.White
                    )
                ) {
                    Text("Select Recipients", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun RecentSendsEmptyState() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalDivider(color = GroupTextColors.Border)
        Text(
            "Recent Sends",
            color = GroupTextColors.MainText,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp
        )
        Text(
            "Your recent send summaries will appear here.",
            color = GroupTextColors.SecondaryText,
            fontSize = 13.sp
        )
    }
}