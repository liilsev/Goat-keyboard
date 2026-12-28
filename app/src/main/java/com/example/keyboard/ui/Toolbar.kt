package com.example.keyboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AccountState
import com.example.keyboard.SuggestionCandidate

/**
 * The strip above the keys. While there is something to suggest it shows up to
 * three words; otherwise it shows the tools.
 */
@Composable
fun GoatToolbar(
    suggestions: List<SuggestionCandidate>,
    status: String,
    ink: Color,
    accent: Color,
    account: AccountState?,
    onAccount: () -> Unit,
    onMenu: () -> Unit,
    onPick: (String) -> Unit,
    onClipboard: () -> Unit,
    onCursor: () -> Unit,
    onTheme: () -> Unit,
    onEmoji: () -> Unit,
    onVoice: (() -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(42.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (account != null && account.signedIn) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onAccount)
                    .semantics { contentDescription = "Goat Account" }
                    .testTag("toolbar_account_button"),
                contentAlignment = Alignment.Center,
            ) {
                AccountPicture(account, 28.dp, accent)
            }
        }
        ToolButton(Icons.Default.GridView, "Keyboard shortcuts", ink, "toolbar_shortcuts_button", onMenu)
        when {
            status.isNotEmpty() -> Text(
                status,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = accent,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            suggestions.isNotEmpty() -> {
                // The correction, or else the first suggestion, sits in the middle.
                val three = suggestions.take(3)
                val main = three.firstOrNull { it.isAutoCorrect } ?: three.first()
                val others = three - main
                val ordered = listOfNotNull(others.getOrNull(0), main, others.getOrNull(1))
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    ordered.forEachIndexed { index, item ->
                        if (index > 0) Box(Modifier.width(1.dp).height(18.dp).background(ink.copy(alpha = 0.18f)))
                        Text(
                            item.text,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onPick(item.text) }
                                .padding(horizontal = 6.dp, vertical = 9.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (item == main) accent else ink,
                            fontWeight = if (item == main) FontWeight.SemiBold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            else -> Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ToolButton(Icons.Default.ContentPaste, "Clipboard", ink, "toolbar_clipboard_button", onClipboard)
                ToolButton(Icons.Default.OpenWith, "Cursor", ink, "toolbar_cursor_button", onCursor)
                ToolButton(Icons.Default.Palette, "Quick themes", ink, "toolbar_theme_button", onTheme)
            }
        }
        ToolButton(Icons.Default.EmojiEmotions, "Emoji", ink, "toolbar_emoji_button", onEmoji)
        if (onVoice != null) ToolButton(Icons.Default.Mic, "Voice typing", accent, "toolbar_voice_button", onVoice)
    }
}

@Composable
private fun ToolButton(icon: ImageVector, label: String, tint: Color, tag: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = label }
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, null, tint = tint.copy(alpha = 0.88f), modifier = Modifier.size(20.dp))
    }
}
