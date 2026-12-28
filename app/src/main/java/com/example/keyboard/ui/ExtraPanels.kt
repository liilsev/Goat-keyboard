package com.example.keyboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClipHistory
import com.example.keyboard.EmojiData
import com.example.keyboard.EmojiSearch

@Composable
fun ClipboardHistoryPanel(
    history: ClipHistory,
    height: Float,
    ink: Color,
    accent: Color,
    onPaste: (String) -> Unit,
    onClose: () -> Unit,
) {
    val clips = history.clips.value
    Column(modifier = Modifier.fillMaxWidth().height(height.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Clipboard", style = MaterialTheme.typography.titleSmall, color = ink, modifier = Modifier.weight(1f))
            Text("Clear unpinned", color = accent, style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.clickable { history.clear() }.padding(8.dp))
            Icon(Icons.Default.Close, "Back to keys", tint = ink, modifier = Modifier.clickable(onClick = onClose).padding(8.dp).size(18.dp))
        }
        if (clips.isEmpty()) {
            Text("What you copy from now on appears here", color = ink.copy(alpha = 0.6f), modifier = Modifier.padding(8.dp))
        }
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            items(clips) { clip ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ink.copy(alpha = 0.08f))
                        .clickable { onPaste(clip.text) }
                        .padding(start = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(clip.text, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(vertical = 9.dp))
                    Icon(if (clip.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin, "Pin", tint = if (clip.pinned) accent else ink.copy(alpha = 0.6f),
                        modifier = Modifier.clickable { history.togglePin(clip) }.padding(9.dp).size(17.dp))
                    Icon(Icons.Default.DeleteOutline, "Delete", tint = ink.copy(alpha = 0.6f),
                        modifier = Modifier.clickable { history.remove(clip) }.padding(9.dp).size(17.dp))
                }
            }
        }
    }
}

/** Emoji grid with the recent ones first. */
@Composable
fun EmojiPanel(
    category: Int,
    height: Float,
    ink: Color,
    accent: Color,
    onCategory: (Int) -> Unit,
    onEmoji: (String) -> Unit,
    onSearch: () -> Unit,
    onLetters: () -> Unit,
    onBackspace: () -> Unit,
) {
    val context = LocalContext.current
    // Read once per category, so the grid does not move under the finger.
    val recents = remember(category) { EmojiSearch.recents(context) }
    val shown = if (category == 0) recents else EmojiData.categories[(category - 1).coerceIn(0, EmojiData.categories.lastIndex)].emojis
    Column(modifier = Modifier.fillMaxWidth().height(height.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (shown.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No recent emoji yet", color = ink.copy(alpha = 0.6f))
            }
        } else {
            LazyVerticalGrid(columns = GridCells.Adaptive(44.dp), modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(shown) { emoji ->
                    Box(Modifier.height(44.dp).clip(RoundedCornerShape(10.dp)).clickable { onEmoji(emoji) }, contentAlignment = Alignment.Center) {
                        Text(emoji, fontSize = 24.sp)
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("ABC", color = ink, modifier = Modifier.clickable(onClick = onLetters).padding(10.dp))
            Icon(Icons.Default.Search, "Search emoji", tint = accent,
                modifier = Modifier.clickable(onClick = onSearch).padding(8.dp).size(20.dp).testTag("emoji_search"))
            val icons = listOf("🕘") + EmojiData.categories.map { it.icon }
            icons.forEachIndexed { index, icon ->
                Box(
                    Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(10.dp))
                        .background(if (index == category) accent.copy(alpha = 0.25f) else Color.Transparent)
                        .clickable { onCategory(index) },
                    contentAlignment = Alignment.Center,
                ) { Text(icon, fontSize = 17.sp) }
            }
            Text("⌫", color = ink, fontSize = 20.sp, modifier = Modifier.clickable(onClick = onBackspace).padding(10.dp))
        }
    }
}

/** Shown above the letters while searching: what is typed goes into the search. */
@Composable
fun EmojiSearchBar(query: String, ink: Color, accent: Color, onEmoji: (String) -> Unit, onClose: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().height(42.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (query.isEmpty()) "Search emoji…" else query,
            color = if (query.isEmpty()) ink.copy(alpha = 0.55f) else accent,
            maxLines = 1,
            modifier = Modifier.width(104.dp).padding(start = 8.dp),
        )
        Row(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
            EmojiSearch.search(query).forEach { emoji ->
                Text(emoji, fontSize = 24.sp, modifier = Modifier.clickable { onEmoji(emoji) }.padding(horizontal = 6.dp))
            }
        }
        Icon(Icons.Default.Close, "Close search", tint = ink, modifier = Modifier.clickable(onClick = onClose).padding(9.dp).size(18.dp))
    }
}
