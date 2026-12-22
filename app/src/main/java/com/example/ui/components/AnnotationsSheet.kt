package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BookmarkEntity
import com.example.data.model.HighlightColor
import com.example.data.model.HighlightEntity
import com.example.engine.BookChapter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderIndexAndNotesSheet(
    chapters: List<BookChapter>,
    totalPages: Int,
    currentUnit: Int,
    bookmarks: List<BookmarkEntity>,
    highlights: List<HighlightEntity>,
    onDismiss: () -> Unit,
    onJumpToLocation: (chapterIndex: Int, paragraphIndex: Int) -> Unit,
    onDeleteBookmark: (BookmarkEntity) -> Unit,
    onDeleteHighlight: (HighlightEntity) -> Unit,
    onExportNotesMarkdown: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Contents") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Notes (${highlights.size})") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Bookmarks (${bookmarks.size})") })
            }

            when (selectedTab) {
                0 -> {
                    if (chapters.isNotEmpty()) {
                        LazyColumn(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            items(chapters, key = { it.index }) { ch ->
                                val isCurrent = ch.index == currentUnit
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            onJumpToLocation(ch.index, 0)
                                            onDismiss()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = ch.title,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${ch.index + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            items(totalPages) { page ->
                                val isCurrent = page == currentUnit
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable {
                                            onJumpToLocation(page, 0)
                                            onDismiss()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Page ${page + 1}",
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        OutlinedButton(
                            onClick = onExportNotesMarkdown,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("export_notes_md_button")
                        ) {
                            Icon(Icons.Outlined.FileDownload, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Export Notes to Markdown (.md)")
                        }
                        Spacer(Modifier.height(10.dp))
                        if (highlights.isEmpty()) {
                            Text(
                                "Long-press any paragraph while reading to highlight passages and add personal notes.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(highlights, key = { it.id }) { hl ->
                                    val chapterLabel = chapters.getOrNull(hl.chapterIndex)?.title
                                        ?: "Section ${hl.chapterIndex + 1}"
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        tonalElevation = 1.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onJumpToLocation(hl.chapterIndex, hl.paragraphIndex.coerceAtLeast(0))
                                                onDismiss()
                                            }
                                            .testTag("highlight_item_${hl.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .padding(top = 4.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(hl.color.hex).copy(alpha = 0.95f))
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "“${hl.quoteText}”",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (hl.noteText.isNotBlank()) {
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = hl.noteText,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = chapterLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(onClick = { onDeleteHighlight(hl) }) {
                                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete highlight")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (bookmarks.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                            Text(
                                "No bookmarks yet. Tap the bookmark icon in the reader bar to mark a spot.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            items(bookmarks, key = { it.id }) { bm ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clickable {
                                            onJumpToLocation(bm.unitIndex, 0)
                                            onDismiss()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(bm.label, style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            "Section ${bm.unitIndex + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteBookmark(bm) }) {
                                        Icon(Icons.Outlined.BookmarkRemove, contentDescription = "Delete bookmark")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HighlightNoteDialog(
    quotePreview: String,
    initialNote: String = "",
    initialColor: HighlightColor = HighlightColor.AMBER,
    onDismiss: () -> Unit,
    onSave: (note: String, color: HighlightColor) -> Unit
) {
    var note by remember { mutableStateOf(initialNote) }
    var color by remember { mutableStateOf(initialColor) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Highlight & Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "“${quotePreview.take(180)}${if (quotePreview.length > 180) "…" else ""}”",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HighlightColor.entries.forEach { option ->
                        val selected = option == color
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(option.hex).copy(alpha = 0.95f))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { color = option }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Personal margin note (optional)") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("highlight_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(note, color) },
                modifier = Modifier.testTag("save_highlight_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

internal fun extractWordRanges(text: String): List<IntRange> {
    if (text.isBlank()) return emptyList()
    val ranges = mutableListOf<IntRange>()
    var i = 0
    while (i < text.length) {
        if (!text[i].isWhitespace()) {
            val start = i
            while (i < text.length && !text[i].isWhitespace()) i++
            ranges.add(start until i)
        } else {
            i++
        }
    }
    return ranges
}

internal fun computeSentenceRange(text: String, charOffset: Int): IntRange {
    if (text.isEmpty()) return 0 until 0
    val safeOffset = charOffset.coerceIn(0, text.length - 1)
    var s = safeOffset
    while (s > 0) {
        val prev = text[s - 1]
        if (prev == '.' || prev == '!' || prev == '?' || prev == '\n') {
            break
        }
        s--
    }
    while (s < text.length && text[s].isWhitespace()) s++

    var e = safeOffset
    while (e < text.length) {
        val ch = text[e]
        e++
        if (ch == '.' || ch == '!' || ch == '?' || ch == '\n') break
    }
    while (e > s && text[e - 1].isWhitespace()) e--
    return if (s < e) s until e else 0 until text.length
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TextSelectionActionSheet(
    fullText: String,
    initialTapCharOffset: Int,
    enableHighlights: Boolean,
    enableTts: Boolean,
    onDismiss: () -> Unit,
    onCopy: (selectedText: String) -> Unit,
    onLookupTranslate: (selectedText: String) -> Unit,
    onSpeak: (selectedText: String) -> Unit,
    onSaveHighlight: (selectedText: String, startOffset: Int, endOffset: Int, note: String, color: HighlightColor) -> Unit
) {
    val words = remember(fullText) { extractWordRanges(fullText) }
    val initialWordIndex = remember(fullText, initialTapCharOffset) {
        if (words.isEmpty()) 0
        else {
            val exact = words.indexOfFirst { initialTapCharOffset in it }
            if (exact >= 0) exact
            else words.indices.minByOrNull { idx ->
                val r = words[idx]
                minOf(
                    kotlin.math.abs(initialTapCharOffset - r.first),
                    kotlin.math.abs(initialTapCharOffset - r.last)
                )
            } ?: 0
        }
    }

    var startWordIdx by remember(fullText, initialTapCharOffset) { mutableIntStateOf(initialWordIndex) }
    var endWordIdx by remember(fullText, initialTapCharOffset) { mutableIntStateOf(initialWordIndex) }
    var scopeMode by remember(fullText, initialTapCharOffset) { mutableIntStateOf(0) } // 0=Word/Custom, 1=Sentence, 2=Paragraph
    var note by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(HighlightColor.AMBER) }

    val (selStart, selEnd) = remember(fullText, words, startWordIdx, endWordIdx, scopeMode) {
        if (words.isEmpty()) {
            0 to fullText.length
        } else if (scopeMode == 2) {
            0 to fullText.length
        } else {
            val sIdx = startWordIdx.coerceIn(0, words.lastIndex)
            val eIdx = endWordIdx.coerceIn(sIdx, words.lastIndex)
            words[sIdx].first to (words[eIdx].last + 1).coerceAtMost(fullText.length)
        }
    }
    val selectedText = remember(fullText, selStart, selEnd) {
        fullText.substring(selStart.coerceIn(0, fullText.length), selEnd.coerceIn(selStart, fullText.length))
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Select Text", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = scopeMode == 0 && startWordIdx == endWordIdx,
                    onClick = {
                        scopeMode = 0
                        startWordIdx = initialWordIndex
                        endWordIdx = initialWordIndex
                    },
                    label = { Text("Word") },
                    modifier = Modifier.testTag("selection_scope_word")
                )
                FilterChip(
                    selected = scopeMode == 1,
                    onClick = {
                        scopeMode = 1
                        val sent = computeSentenceRange(fullText, initialTapCharOffset)
                        if (words.isNotEmpty()) {
                            val sIdx = words.indexOfFirst { it.last >= sent.first }.coerceAtLeast(0)
                            val eIdx = words.indexOfLast { it.first <= sent.last }.coerceAtLeast(sIdx)
                            startWordIdx = sIdx
                            endWordIdx = eIdx
                        }
                    },
                    label = { Text("Sentence") },
                    modifier = Modifier.testTag("selection_scope_sentence")
                )
                FilterChip(
                    selected = scopeMode == 2,
                    onClick = {
                        scopeMode = 2
                        if (words.isNotEmpty()) {
                            startWordIdx = 0
                            endWordIdx = words.lastIndex
                        }
                    },
                    label = { Text("Paragraph") },
                    modifier = Modifier.testTag("selection_scope_paragraph")
                )
            }

            if (words.size in 2..75) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 165.dp)
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        words.forEachIndexed { idx, range ->
                            val wordText = fullText.substring(range.first, (range.last + 1).coerceAtMost(fullText.length))
                            val isSelected = scopeMode == 2 || idx in startWordIdx..endWordIdx
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isSelected) Color(selectedColor.hex).copy(alpha = 0.85f) else Color.Transparent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        scopeMode = 0
                                        if (idx < startWordIdx) {
                                            startWordIdx = idx
                                        } else if (idx > endWordIdx) {
                                            endWordIdx = idx
                                        } else if (startWordIdx == endWordIdx) {
                                            startWordIdx = idx
                                            endWordIdx = idx
                                        } else {
                                            startWordIdx = idx
                                            endWordIdx = idx
                                        }
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = wordText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (words.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Start:", style = MaterialTheme.typography.labelMedium)
                        OutlinedButton(
                            onClick = {
                                scopeMode = 0
                                if (startWordIdx > 0) startWordIdx--
                            },
                            enabled = startWordIdx > 0,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("◀") }
                        OutlinedButton(
                            onClick = {
                                scopeMode = 0
                                if (startWordIdx < endWordIdx) startWordIdx++
                            },
                            enabled = startWordIdx < endWordIdx,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("▶") }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("End:", style = MaterialTheme.typography.labelMedium)
                        OutlinedButton(
                            onClick = {
                                scopeMode = 0
                                if (endWordIdx > startWordIdx) endWordIdx--
                            },
                            enabled = endWordIdx > startWordIdx,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("◀") }
                        OutlinedButton(
                            onClick = {
                                scopeMode = 0
                                if (endWordIdx < words.lastIndex) endWordIdx++
                            },
                            enabled = endWordIdx < words.lastIndex,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("▶") }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "“$selectedText”",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onCopy(selectedText)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("selection_copy_button")
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Copy", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        onLookupTranslate(selectedText)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("selection_lookup_button")
                ) {
                    Icon(Icons.Outlined.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Look Up", maxLines = 1)
                }
                if (enableTts) {
                    OutlinedButton(
                        onClick = {
                            onSpeak(selectedText)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("selection_speak_button")
                    ) {
                        Icon(Icons.Outlined.Headphones, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Speak", maxLines = 1)
                    }
                }
            }

            if (enableHighlights) {
                HorizontalDivider()
                Text("Highlight & Note", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    HighlightColor.entries.forEach { option ->
                        val selected = option == selectedColor
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(option.hex).copy(alpha = 0.95f))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = option }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Margin note (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("selection_note_input")
                )
                Button(
                    onClick = {
                        onSaveHighlight(selectedText, selStart, selEnd, note, selectedColor)
                        onDismiss()
                    },
                    enabled = selectedText.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("save_selection_highlight_button")
                ) {
                    Text("Save Highlight")
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
fun FootnotePopupDialog(
    title: String,
    footnoteText: String,
    onDismiss: () -> Unit,
    onJumpToLocation: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = footnoteText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onJumpToLocation()
                    onDismiss()
                },
                modifier = Modifier.testTag("footnote_jump_button")
            ) {
                Text("Jump to Location")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
