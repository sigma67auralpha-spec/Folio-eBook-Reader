package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BookWithRelations
import com.example.data.model.ReadStatus
import com.example.data.model.ShelfEntity
import com.example.ui.components.BookCover
import com.example.ui.viewmodel.LibraryUiState
import kotlin.math.roundToInt

private sealed interface ActiveCollection {
    data class Smart(val title: String, val books: List<BookWithRelations>) : ActiveCollection
    data class Custom(val shelf: ShelfEntity) : ActiveCollection
    data class Series(val seriesName: String) : ActiveCollection
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ShelvesScreen(
    state: LibraryUiState,
    onOpenBook: (Long) -> Unit,
    onCreateShelf: (String) -> Unit,
    onRenameShelf: (ShelfEntity, String) -> Unit,
    onDeleteShelf: (ShelfEntity) -> Unit,
    onSelectTag: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeCollection by remember { mutableStateOf<ActiveCollection?>(null) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingShelf by remember { mutableStateOf<ShelfEntity?>(null) }

    if (activeCollection != null) {
        BackHandler { activeCollection = null }
        val (title, books) = when (val col = activeCollection!!) {
            is ActiveCollection.Smart -> col.title to col.books
            is ActiveCollection.Custom -> col.shelf.name to state.allBooks.filter { b ->
                b.shelves.any { it.id == col.shelf.id }
            }
            is ActiveCollection.Series -> col.seriesName to state.allBooks
                .filter { it.book.series.equals(col.seriesName, ignoreCase = true) }
                .sortedBy { it.book.seriesIndex }
        }

        Column(modifier = modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { activeCollection = null }) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back to shelves")
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${books.size} book${if (books.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (books.isEmpty()) {
                BoxEmptyHint("No books in this collection yet.")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(books, key = { it.book.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenBook(item.book.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BookCover(book = item.book, showFormatBadge = false, modifier = Modifier.width(50.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.book.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.book.author, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${item.book.progressPercent.roundToInt()}% • ${item.book.format.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val readingBooks = remember(state.allBooks) { state.allBooks.filter { it.book.readStatus == ReadStatus.READING } }
    val annotatedBooks = remember(state.allBooks) { state.allBooks.filter { it.highlights.isNotEmpty() } }
    val recentBooks = remember(state.allBooks) { state.allBooks.sortedByDescending { it.book.addedAt }.take(12) }
    val seriesNames = remember(state.allBooks) {
        state.allBooks.map { it.book.series.trim() }.filter { it.isNotEmpty() }.distinct().sorted()
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Shelves", style = MaterialTheme.typography.headlineLarge)
            if (selectedTab == 0) {
                Button(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("create_shelf_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("New Shelf")
                }
            }
        }

        val tabs = listOf(
            "Shelves",
            "Series (${seriesNames.size})",
            "Tags (${state.tags.size})"
        )
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, maxLines = 1) },
                    modifier = Modifier.testTag("shelves_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            "Smart Shelves",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    item {
                        ShelfSummaryCard(
                            icon = Icons.Outlined.AutoStories,
                            title = "Currently Reading",
                            count = readingBooks.size,
                            onClick = { activeCollection = ActiveCollection.Smart("Currently Reading", readingBooks) }
                        )
                    }
                    item {
                        ShelfSummaryCard(
                            icon = Icons.Outlined.FormatQuote,
                            title = "Annotated Books",
                            count = annotatedBooks.size,
                            onClick = { activeCollection = ActiveCollection.Smart("Annotated Books", annotatedBooks) }
                        )
                    }
                    item {
                        ShelfSummaryCard(
                            icon = Icons.Outlined.History,
                            title = "Recently Added",
                            count = recentBooks.size,
                            onClick = { activeCollection = ActiveCollection.Smart("Recently Added", recentBooks) }
                        )
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Personal Shelves",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (state.shelves.isEmpty()) {
                        item {
                            Text(
                                "Create custom shelves like Fiction, Reference, or Manga to group books without moving files.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(state.shelves, key = { it.id }) { shelf ->
                            val count = state.allBooks.count { b -> b.shelves.any { it.id == shelf.id } }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                tonalElevation = 1.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { activeCollection = ActiveCollection.Custom(shelf) }
                                    .testTag("shelf_card_${shelf.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.CollectionsBookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(shelf.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "$count book${if (count == 1) "" else "s"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { editingShelf = shelf }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Rename shelf")
                                    }
                                    IconButton(onClick = { onDeleteShelf(shelf) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete shelf")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                if (seriesNames.isEmpty()) {
                    BoxEmptyHint("No series yet. Edit a book's details or multi-select books in Library to group them into a series.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(seriesNames, key = { it }) { sName ->
                            val count = state.allBooks.count { it.book.series.equals(sName, ignoreCase = true) }
                            ShelfSummaryCard(
                                icon = Icons.Outlined.Layers,
                                title = sName,
                                count = count,
                                onClick = { activeCollection = ActiveCollection.Series(sName) }
                            )
                        }
                    }
                }
            }

            else -> {
                if (state.tags.isEmpty()) {
                    BoxEmptyHint("No tags yet. Add tags when editing a book's metadata to filter quickly across your library.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        item {
                            Text(
                                "Tap any tag to filter your Library",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                state.tags.forEach { tag ->
                                    val count = state.allBooks.count { b -> b.tags.any { it.name.equals(tag.name, ignoreCase = true) } }
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier
                                            .heightIn(min = 40.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { onSelectTag(tag.name) }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                "#${tag.name}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                            if (count > 0) {
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    "$count",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                                                )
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
    }

    if (showCreateDialog) {
        ShelfNameDialog(
            title = "Create Shelf",
            initialName = "",
            onDismiss = { showCreateDialog = false },
            onConfirm = { name ->
                onCreateShelf(name)
                showCreateDialog = false
            }
        )
    }

    editingShelf?.let { shelf ->
        ShelfNameDialog(
            title = "Rename Shelf",
            initialName = shelf.name,
            onDismiss = { editingShelf = null },
            onConfirm = { name ->
                onRenameShelf(shelf, name)
                editingShelf = null
            }
        )
    }
}

@Composable
private fun ShelfSummaryCard(
    icon: ImageVector,
    title: String,
    count: Int,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BoxEmptyHint(message: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ShelfNameDialog(
    title: String,
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Shelf Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("shelf_name_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onConfirm(name.trim()) },
                modifier = Modifier.testTag("confirm_shelf_name_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
