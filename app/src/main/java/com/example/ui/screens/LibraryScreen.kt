package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BookEntity
import com.example.data.model.BookWithRelations
import com.example.data.model.LibrarySortOrder
import com.example.data.model.LibraryViewMode
import com.example.data.model.ReadStatus
import com.example.data.model.ShelfEntity
import com.example.ui.components.BatchAssignShelvesDialog
import com.example.ui.components.BatchDeleteBooksDialog
import com.example.ui.components.BatchSetSeriesDialog
import com.example.ui.components.BatchSetStatusDialog
import com.example.ui.components.BookCover
import com.example.ui.components.formatBadgeColors
import com.example.ui.viewmodel.LibraryFilterChip
import com.example.ui.viewmodel.LibraryUiState
import kotlin.math.roundToInt

sealed interface LibraryDisplayEntry {
    val key: String

    data class SingleBook(val item: BookWithRelations) : LibraryDisplayEntry {
        override val key: String = "book_${item.book.id}"
    }

    data class SeriesStack(
        val seriesName: String,
        val books: List<BookWithRelations>
    ) : LibraryDisplayEntry {
        override val key: String = "series_${seriesName.lowercase()}"
        val completedCount: Int get() = books.count { it.book.readStatus == ReadStatus.FINISHED }
        val averageProgress: Float
            get() = if (books.isEmpty()) 0f else books.map { it.book.progressPercent.coerceIn(0f, 100f) }.average().toFloat()
        val leadBook: BookWithRelations
            get() = books.firstOrNull { it.book.readStatus == ReadStatus.READING }
                ?: books.firstOrNull { it.book.readStatus != ReadStatus.FINISHED }
                ?: books.first()
    }
}

internal fun buildLibraryDisplayEntries(
    books: List<BookWithRelations>,
    groupSeries: Boolean
): List<LibraryDisplayEntry> {
    if (!groupSeries) return books.map { LibraryDisplayEntry.SingleBook(it) }

    val seriesBuckets = linkedMapOf<String, MutableList<BookWithRelations>>()
    val displayNames = hashMapOf<String, String>()
    for (item in books) {
        val raw = item.book.series.trim()
        if (raw.isNotEmpty()) {
            val norm = raw.lowercase()
            displayNames.putIfAbsent(norm, raw)
            seriesBuckets.getOrPut(norm) { mutableListOf() }.add(item)
        }
    }

    val emittedSeries = hashSetOf<String>()
    val entries = mutableListOf<LibraryDisplayEntry>()
    for (item in books) {
        val raw = item.book.series.trim()
        val norm = raw.lowercase()
        val bucket = if (raw.isNotEmpty()) seriesBuckets[norm] else null
        if (bucket != null && bucket.size >= 2) {
            if (emittedSeries.add(norm)) {
                val sortedVolumes = bucket.sortedWith(
                    compareBy<BookWithRelations>(
                        { if (it.book.seriesIndex > 0f) it.book.seriesIndex else Float.MAX_VALUE },
                        { it.book.title.lowercase() }
                    )
                )
                entries.add(
                    LibraryDisplayEntry.SeriesStack(
                        seriesName = displayNames[norm] ?: raw,
                        books = sortedVolumes
                    )
                )
            }
        } else {
            entries.add(LibraryDisplayEntry.SingleBook(item))
        }
    }
    return entries
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    state: LibraryUiState,
    onOpenBook: (Long) -> Unit,
    onImportBooks: () -> Unit,
    onLinkFolder: () -> Unit,
    onRescanAllFolders: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (LibraryFilterChip) -> Unit,
    onClearTagFilter: () -> Unit,
    onToggleViewMode: () -> Unit,
    onToggleGroupSeries: () -> Unit,
    onSelectSortOrder: (LibrarySortOrder) -> Unit,
    onEditMetadata: (BookWithRelations) -> Unit,
    onAssignShelves: (BookWithRelations) -> Unit,
    onCreateShelf: (String) -> Unit,
    onBatchAddToShelves: (Set<Long>, Set<Long>) -> Unit,
    onBatchSetSeries: (List<BookEntity>, String, Boolean) -> Unit,
    onBatchSetReadStatus: (List<BookEntity>, ReadStatus) -> Unit,
    onBatchDeleteBooks: (List<BookEntity>, Boolean) -> Unit,
    onRefreshBook: (BookEntity) -> Unit,
    onExportNotes: (BookEntity) -> Unit,
    onRemoveBook: (BookEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var moreMenuExpanded by remember { mutableStateOf(false) }
    var searchExpanded by remember { mutableStateOf(false) }
    var contextMenuBook by remember { mutableStateOf<BookWithRelations?>(null) }
    var activeSeriesName by remember { mutableStateOf<String?>(null) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedBookIds by remember { mutableStateOf(setOf<Long>()) }
    var showBatchShelves by remember { mutableStateOf(false) }
    var showBatchSeries by remember { mutableStateOf(false) }
    var showBatchStatus by remember { mutableStateOf(false) }
    var showBatchDelete by remember { mutableStateOf(false) }

    val showSearchBar = searchExpanded || state.searchQuery.isNotEmpty()

    BackHandler(enabled = selectionMode || (searchExpanded && state.searchQuery.isEmpty())) {
        if (selectionMode) {
            selectionMode = false
            selectedBookIds = emptySet()
        } else {
            searchExpanded = false
        }
    }

    val toggleBookSelected: (Long) -> Unit = { id ->
        selectedBookIds = if (id in selectedBookIds) selectedBookIds - id else selectedBookIds + id
    }
    val selectedBookEntities = remember(state.allBooks, selectedBookIds) {
        state.allBooks.filter { it.book.id in selectedBookIds }.map { it.book }
    }

    val displayEntries = remember(
        state.filteredBooks,
        state.preferences.groupSeriesInLibrary,
        state.searchQuery
    ) {
        buildLibraryDisplayEntries(
            books = state.filteredBooks,
            groupSeries = state.preferences.groupSeriesInLibrary && state.searchQuery.isBlank()
        )
    }

    val activeSeriesStack = remember(activeSeriesName, displayEntries) {
        activeSeriesName?.let { name ->
            displayEntries.filterIsInstance<LibraryDisplayEntry.SeriesStack>()
                .firstOrNull { it.seriesName.equals(name, ignoreCase = true) }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header row (or multi-select bar)
            if (selectionMode) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    selectionMode = false
                                    selectedBookIds = emptySet()
                                },
                                modifier = Modifier.testTag("exit_selection_mode_button")
                            ) {
                                Icon(Icons.Outlined.Close, contentDescription = "Exit selection mode")
                            }
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${selectedBookIds.size} selected",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val allFilteredIds = state.filteredBooks.map { it.book.id }.toSet()
                            val allSelected = allFilteredIds.isNotEmpty() && allFilteredIds.all { it in selectedBookIds }
                            IconButton(
                                onClick = {
                                    selectedBookIds = if (allSelected) emptySet() else allFilteredIds
                                },
                                modifier = Modifier.testTag("select_all_books_button")
                            ) {
                                Icon(
                                    Icons.Outlined.SelectAll,
                                    contentDescription = if (allSelected) "Clear selection" else "Select all"
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        val countText = "${state.allBooks.size} book${if (state.allBooks.size == 1) "" else "s"}"
                        val folderText = if (state.watchedFolders.isNotEmpty()) {
                            " • ${state.watchedFolders.size} linked folder${if (state.watchedFolders.size == 1) "" else "s"}"
                        } else ""
                        Text(
                            text = countText + folderText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (showSearchBar) {
                                    onSearchChange("")
                                    searchExpanded = false
                                } else {
                                    searchExpanded = true
                                }
                            },
                            modifier = Modifier.testTag("toggle_search_button")
                        ) {
                            Icon(
                                imageVector = if (showSearchBar) Icons.Outlined.Close else Icons.Outlined.Search,
                                contentDescription = if (showSearchBar) "Close search" else "Search library"
                            )
                        }
                        IconButton(
                            onClick = onToggleViewMode,
                            modifier = Modifier.testTag("toggle_view_mode_button")
                        ) {
                            Icon(
                                imageVector = if (state.preferences.libraryViewMode == LibraryViewMode.GRID)
                                    Icons.AutoMirrored.Outlined.ViewList else Icons.Outlined.GridView,
                                contentDescription = "Toggle grid or list view"
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { moreMenuExpanded = true },
                                modifier = Modifier.testTag("library_more_menu_button")
                            ) {
                                Icon(Icons.Outlined.MoreVert, contentDescription = "Library options")
                            }
                            DropdownMenu(
                                expanded = moreMenuExpanded,
                                onDismissRequest = { moreMenuExpanded = false }
                            ) {
                                Text(
                                    text = "Sort by",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                                LibrarySortOrder.entries.forEach { order ->
                                    val isCurrent = order == state.preferences.librarySortOrder
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                order.label,
                                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                        },
                                        trailingIcon = {
                                            if (isCurrent) {
                                                Icon(
                                                    Icons.Filled.Check,
                                                    contentDescription = "Selected",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        },
                                        onClick = {
                                            onSelectSortOrder(order)
                                            moreMenuExpanded = false
                                        }
                                    )
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                DropdownMenuItem(
                                    text = { Text("Group Series Stacks") },
                                    leadingIcon = {
                                        Icon(
                                            if (state.preferences.groupSeriesInLibrary)
                                                Icons.Filled.Layers else Icons.Outlined.Layers,
                                            contentDescription = null
                                        )
                                    },
                                    trailingIcon = {
                                        if (state.preferences.groupSeriesInLibrary) {
                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = "Enabled",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    onClick = {
                                        onToggleGroupSeries()
                                        moreMenuExpanded = false
                                    }
                                )
                                if (state.allBooks.isNotEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("Select Multiple Books") },
                                        leadingIcon = {
                                            Icon(Icons.Outlined.Checklist, contentDescription = null)
                                        },
                                        onClick = {
                                            selectionMode = true
                                            moreMenuExpanded = false
                                        }
                                    )
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                if (state.watchedFolders.isNotEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("Sync Linked Folders") },
                                        leadingIcon = {
                                            Icon(Icons.Outlined.Refresh, contentDescription = null)
                                        },
                                        onClick = {
                                            onRescanAllFolders()
                                            moreMenuExpanded = false
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Link Local Folder") },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.CreateNewFolder, contentDescription = null)
                                    },
                                    onClick = {
                                        onLinkFolder()
                                        moreMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (state.isImporting || state.isRefreshingFolders) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            AnimatedVisibility(visible = showSearchBar && !selectionMode) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search title, author, series, or #tag") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .testTag("library_search_input")
                )
            }

            if (!selectionMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.activeTagFilter != null) {
                        FilterChip(
                            selected = true,
                            onClick = onClearTagFilter,
                            label = { Text("#${state.activeTagFilter} ×") }
                        )
                    }
                    LibraryFilterChip.entries.forEach { chip ->
                        FilterChip(
                            selected = state.activeFilter == chip,
                            onClick = { onSelectFilter(chip) },
                            label = { Text(chip.label) },
                            modifier = Modifier.testTag("filter_chip_${chip.name.lowercase()}")
                        )
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = state.isRefreshingFolders,
                onRefresh = onRescanAllFolders,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                if (state.filteredBooks.isEmpty()) {
                    EmptyLibraryPlaceholder(
                        hasAnyBooks = state.allBooks.isNotEmpty(),
                        onImportBooks = onImportBooks,
                        onLinkFolder = onLinkFolder
                    )
                } else if (state.preferences.libraryViewMode == LibraryViewMode.GRID) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = state.preferences.libraryDensity.minCellDp.dp),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 96.dp, top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val hero = state.continueReadingBook
                        if (!selectionMode &&
                            state.preferences.showContinueReading &&
                            hero != null &&
                            state.searchQuery.isBlank() &&
                            state.activeFilter == LibraryFilterChip.ALL
                        ) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "continue_reading_hero") {
                                ContinueReadingCard(
                                    item = hero,
                                    showProgressBar = state.preferences.showProgressBars,
                                    onResume = { onOpenBook(hero.book.id) }
                                )
                            }
                        }
                        items(
                            items = displayEntries,
                            key = { it.key },
                            contentType = { entry ->
                                if (entry is LibraryDisplayEntry.SeriesStack) "series_stack" else "single_book"
                            }
                        ) { entry ->
                            when (entry) {
                                is LibraryDisplayEntry.SingleBook -> {
                                    val isSelected = entry.item.book.id in selectedBookIds
                                    BookGridCard(
                                        item = entry.item,
                                        showFormatBadge = state.preferences.showFormatBadges,
                                        showProgressBar = state.preferences.showProgressBars,
                                        showTitles = state.preferences.showGridTitles,
                                        selectionMode = selectionMode,
                                        isSelected = isSelected,
                                        onOpen = {
                                            if (selectionMode) {
                                                toggleBookSelected(entry.item.book.id)
                                            } else {
                                                onOpenBook(entry.item.book.id)
                                            }
                                        },
                                        onOpenMenu = {
                                            if (selectionMode) {
                                                toggleBookSelected(entry.item.book.id)
                                            } else {
                                                contextMenuBook = entry.item
                                            }
                                        }
                                    )
                                }
                                is LibraryDisplayEntry.SeriesStack -> {
                                    SeriesStackGridCard(
                                        stack = entry,
                                        showProgressBar = state.preferences.showProgressBars,
                                        onOpenStack = { activeSeriesName = entry.seriesName }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 96.dp, top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val hero = state.continueReadingBook
                        if (!selectionMode &&
                            state.preferences.showContinueReading &&
                            hero != null &&
                            state.searchQuery.isBlank() &&
                            state.activeFilter == LibraryFilterChip.ALL
                        ) {
                            item(key = "continue_reading_hero_list") {
                                ContinueReadingCard(
                                    item = hero,
                                    showProgressBar = state.preferences.showProgressBars,
                                    onResume = { onOpenBook(hero.book.id) }
                                )
                            }
                        }
                        items(
                            items = displayEntries,
                            key = { it.key },
                            contentType = { entry ->
                                if (entry is LibraryDisplayEntry.SeriesStack) "series_stack" else "single_book"
                            }
                        ) { entry ->
                            when (entry) {
                                is LibraryDisplayEntry.SingleBook -> {
                                    val isSelected = entry.item.book.id in selectedBookIds
                                    BookListRow(
                                        item = entry.item,
                                        showFormatBadge = state.preferences.showFormatBadges,
                                        showProgressBar = state.preferences.showProgressBars,
                                        selectionMode = selectionMode,
                                        isSelected = isSelected,
                                        onOpen = {
                                            if (selectionMode) {
                                                toggleBookSelected(entry.item.book.id)
                                            } else {
                                                onOpenBook(entry.item.book.id)
                                            }
                                        },
                                        onOpenMenu = {
                                            if (selectionMode) {
                                                toggleBookSelected(entry.item.book.id)
                                            } else {
                                                contextMenuBook = entry.item
                                            }
                                        }
                                    )
                                }
                                is LibraryDisplayEntry.SeriesStack -> {
                                    SeriesStackListRow(
                                        stack = entry,
                                        showProgressBar = state.preferences.showProgressBars,
                                        onOpenStack = { activeSeriesName = entry.seriesName }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectionMode) {
            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 6.dp,
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                val hasSelection = selectedBookIds.isNotEmpty()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    BatchBarButton(
                        icon = Icons.Outlined.FolderCopy,
                        label = "Shelf",
                        enabled = hasSelection,
                        testTag = "batch_action_shelf",
                        onClick = { showBatchShelves = true }
                    )
                    BatchBarButton(
                        icon = Icons.Outlined.Layers,
                        label = "Series",
                        enabled = hasSelection,
                        testTag = "batch_action_series",
                        onClick = { showBatchSeries = true }
                    )
                    BatchBarButton(
                        icon = Icons.Outlined.DoneAll,
                        label = "Status",
                        enabled = hasSelection,
                        testTag = "batch_action_status",
                        onClick = { showBatchStatus = true }
                    )
                    BatchBarButton(
                        icon = Icons.Outlined.DeleteOutline,
                        label = "Delete",
                        enabled = hasSelection,
                        isDestructive = true,
                        testTag = "batch_action_delete",
                        onClick = { showBatchDelete = true }
                    )
                }
            }
        } else {
            ExtendedFloatingActionButton(
                onClick = onImportBooks,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Import") },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .testTag("import_books_fab")
            )
        }
    }

    activeSeriesStack?.let { stack ->
        SeriesBooksBottomSheet(
            stack = stack,
            showProgressBar = state.preferences.showProgressBars,
            showFormatBadge = state.preferences.showFormatBadges,
            onDismiss = { activeSeriesName = null },
            onOpenBook = { bookId ->
                activeSeriesName = null
                onOpenBook(bookId)
            },
            onOpenMenu = { bookItem -> contextMenuBook = bookItem }
        )
    }

    contextMenuBook?.let { item ->
        BookActionsBottomSheet(
            item = item,
            onDismiss = { contextMenuBook = null },
            onOpen = {
                contextMenuBook = null
                activeSeriesName = null
                onOpenBook(item.book.id)
            },
            onSelectMultiple = {
                contextMenuBook = null
                activeSeriesName = null
                selectionMode = true
                selectedBookIds = selectedBookIds + item.book.id
            },
            onEditMetadata = {
                contextMenuBook = null
                onEditMetadata(item)
            },
            onAssignShelves = {
                contextMenuBook = null
                onAssignShelves(item)
            },
            onRefreshBook = {
                contextMenuBook = null
                onRefreshBook(item.book)
            },
            onExportNotes = {
                contextMenuBook = null
                onExportNotes(item.book)
            },
            onRemove = {
                contextMenuBook = null
                onRemoveBook(item.book)
            }
        )
    }

    if (showBatchShelves) {
        BatchAssignShelvesDialog(
            selectedCount = selectedBookIds.size,
            allShelves = state.shelves,
            onDismiss = { showBatchShelves = false },
            onCreateShelf = onCreateShelf,
            onSave = { shelfIds ->
                onBatchAddToShelves(selectedBookIds, shelfIds)
                showBatchShelves = false
                selectionMode = false
                selectedBookIds = emptySet()
            }
        )
    }

    if (showBatchSeries) {
        BatchSetSeriesDialog(
            selectedCount = selectedBookIds.size,
            onDismiss = { showBatchSeries = false },
            onSave = { seriesName, autoNumber ->
                onBatchSetSeries(selectedBookEntities, seriesName, autoNumber)
                showBatchSeries = false
                selectionMode = false
                selectedBookIds = emptySet()
            }
        )
    }

    if (showBatchStatus) {
        BatchSetStatusDialog(
            selectedCount = selectedBookIds.size,
            onDismiss = { showBatchStatus = false },
            onSelect = { status ->
                onBatchSetReadStatus(selectedBookEntities, status)
                showBatchStatus = false
                selectionMode = false
                selectedBookIds = emptySet()
            }
        )
    }

    if (showBatchDelete) {
        BatchDeleteBooksDialog(
            selectedCount = selectedBookIds.size,
            onDismiss = { showBatchDelete = false },
            onConfirm = { deleteLocalCopy ->
                onBatchDeleteBooks(selectedBookEntities, deleteLocalCopy)
                showBatchDelete = false
                selectionMode = false
                selectedBookIds = emptySet()
            }
        )
    }
}

@Composable
private fun ContinueReadingCard(
    item: BookWithRelations,
    showProgressBar: Boolean,
    onResume: () -> Unit
) {
    val book = item.book
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onResume)
            .testTag("continue_reading_card")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCover(
                book = book,
                showFormatBadge = false,
                modifier = Modifier.width(68.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.continue_reading).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (showProgressBar) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (book.progressPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (showProgressBar) "${book.progressPercent.roundToInt()}% • ${book.format.displayName}"
                        else book.format.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onResume,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 38.dp).testTag("resume_reading_button")
                    ) {
                        Text(stringResource(R.string.resume_reading))
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchBarButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    testTag: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val tint = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        isDestructive -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Icon(icon, contentDescription = label, tint = tint)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BookGridCard(
    item: BookWithRelations,
    showFormatBadge: Boolean,
    showProgressBar: Boolean,
    showTitles: Boolean = true,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    onOpen: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val book = item.book
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .then(
                if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium).padding(4.dp)
                else Modifier
            )
            .combinedClickable(onClick = onOpen, onLongClick = onOpenMenu)
            .testTag("book_grid_card_${book.id}")
    ) {
        Box {
            BookCover(book = book, showFormatBadge = showFormatBadge, modifier = Modifier.fillMaxWidth())
            if (selectionMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = if (isSelected) "Selected" else "Not selected",
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp)
                        .size(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                ) {
                    Icon(
                        Icons.Outlined.MoreVert,
                        contentDescription = "Options for ${book.title}",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (!showTitles && showProgressBar && book.progressPercent > 0.5f) {
                LinearProgressIndicator(
                    progress = { (book.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp)
                )
            }
        }
        if (showTitles) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = book.author,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (showProgressBar && book.progressPercent > 0.5f) {
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (book.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BookListRow(
    item: BookWithRelations,
    showFormatBadge: Boolean,
    showProgressBar: Boolean,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    onOpen: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val book = item.book
    val (badgeBg, badgeFg) = formatBadgeColors(book.format)
    Surface(
        shape = MaterialTheme.shapes.medium,
        tonalElevation = if (isSelected) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.medium)
                else Modifier
            )
            .combinedClickable(onClick = onOpen, onLongClick = onOpenMenu)
            .testTag("book_list_row_${book.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCover(book = book, showFormatBadge = false, modifier = Modifier.width(54.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(book.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(book.author, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (showFormatBadge) {
                        Surface(color = badgeBg, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = book.format.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeFg,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = if (showProgressBar) "${book.progressPercent.roundToInt()}% • ${book.readStatus.label}"
                        else book.readStatus.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (book.series.isNotBlank()) {
                        Text(
                            text = "• ${book.series}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (selectionMode) {
                Icon(
                    imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (isSelected) "Selected" else "Not selected",
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp)
                )
            } else {
                IconButton(onClick = onOpenMenu) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = "Book actions")
                }
            }
        }
    }
}

@Composable
private fun SeriesStackGridCard(
    stack: LibraryDisplayEntry.SeriesStack,
    showProgressBar: Boolean,
    onOpenStack: () -> Unit
) {
    val lead = stack.leadBook.book
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onOpenStack)
            .testTag("series_stack_card_${stack.seriesName}")
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(top = 6.dp, end = 6.dp)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .matchParentSize()
                    .padding(start = 10.dp, bottom = 10.dp)
            ) {}
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .matchParentSize()
                    .padding(start = 5.dp, top = 3.dp, end = 5.dp, bottom = 5.dp)
            ) {}
            Box(modifier = Modifier.padding(top = 6.dp, end = 6.dp)) {
                BookCover(
                    book = lead,
                    showFormatBadge = false,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            Icons.Filled.Layers,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${stack.books.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stack.seriesName,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${stack.books.size} books • ${stack.completedCount} finished",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (showProgressBar && stack.averageProgress > 0.5f) {
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { (stack.averageProgress / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp))
            )
        }
    }
}

@Composable
private fun SeriesStackListRow(
    stack: LibraryDisplayEntry.SeriesStack,
    showProgressBar: Boolean,
    onOpenStack: () -> Unit
) {
    val lead = stack.leadBook.book
    Surface(
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenStack)
            .testTag("series_stack_row_${stack.seriesName}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.width(58.dp)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier
                        .matchParentSize()
                        .padding(start = 5.dp, bottom = 5.dp)
                ) {}
                BookCover(
                    book = lead,
                    showFormatBadge = false,
                    modifier = Modifier.width(54.dp).padding(top = 4.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stack.seriesName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${stack.books.size} books",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "Next: ${lead.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (showProgressBar) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${stack.completedCount}/${stack.books.size} finished • ${stack.averageProgress.roundToInt()}% overall",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            Icon(
                Icons.Filled.Layers,
                contentDescription = "Open series stack",
                tint = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeriesBooksBottomSheet(
    stack: LibraryDisplayEntry.SeriesStack,
    showProgressBar: Boolean,
    showFormatBadge: Boolean,
    onDismiss: () -> Unit,
    onOpenBook: (Long) -> Unit,
    onOpenMenu: (BookWithRelations) -> Unit
) {
    val lead = stack.leadBook.book
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stack.seriesName,
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${stack.books.size} books • ${stack.completedCount} finished",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { onOpenBook(lead.id) },
                    modifier = Modifier.heightIn(min = 44.dp).testTag("series_continue_button")
                ) {
                    val numLabel = if (lead.seriesIndex > 0f) " #${formatSeriesIndex(lead.seriesIndex)}" else ""
                    Text(if (lead.readStatus == ReadStatus.READING) "Continue$numLabel" else "Read$numLabel")
                }
            }
            HorizontalDivider()
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(stack.books, key = { it.book.id }) { item ->
                    val b = item.book
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenBook(b.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BookCover(book = b, showFormatBadge = showFormatBadge, modifier = Modifier.width(46.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (b.seriesIndex > 0f) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = "#${formatSeriesIndex(b.seriesIndex)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = b.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${b.author} • ${b.readStatus.label}" +
                                        if (showProgressBar && b.progressPercent > 0.5f) " (${b.progressPercent.roundToInt()}%)" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (showProgressBar && b.progressPercent > 0.5f) {
                                    Spacer(Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { (b.progressPercent / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp))
                                    )
                                }
                            }
                            IconButton(onClick = { onOpenMenu(item) }) {
                                Icon(Icons.Outlined.MoreVert, contentDescription = "Book actions")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatSeriesIndex(idx: Float): String {
    val whole = idx.toInt()
    return if (idx == whole.toFloat()) whole.toString() else idx.toString()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookActionsBottomSheet(
    item: BookWithRelations,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onSelectMultiple: () -> Unit,
    onEditMetadata: () -> Unit,
    onAssignShelves: () -> Unit,
    onRefreshBook: () -> Unit,
    onExportNotes: () -> Unit,
    onRemove: () -> Unit
) {
    val book = item.book
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BookCover(book = book, showFormatBadge = false, modifier = Modifier.width(56.dp))
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(book.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(book.author, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${book.format.displayName} • ${formatFileSize(book.fileSizeBytes)} • ${book.totalUnits} ${if (book.format.name in listOf("PDF", "CBZ", "CBR")) "pages" else "chapters"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            if (book.description.isNotBlank()) {
                Text(
                    text = book.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
            if (item.tags.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item.tags.forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                "#${tag.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(4.dp))
            SheetActionRow(Icons.AutoMirrored.Outlined.MenuBook, "Read Book", onOpen)
            SheetActionRow(Icons.Outlined.Checklist, "Select Multiple Books", onSelectMultiple)
            SheetActionRow(Icons.Outlined.Edit, "Edit Metadata & Cover", onEditMetadata)
            SheetActionRow(Icons.Outlined.FolderCopy, "Organize into Shelves", onAssignShelves)
            SheetActionRow(Icons.Outlined.Refresh, "Re-parse Book Metadata & Cover", onRefreshBook)
            SheetActionRow(Icons.Outlined.FileDownload, "Export Notes & Highlights (.md)", onExportNotes)
            SheetActionRow(Icons.Outlined.DeleteOutline, "Remove from Library", onRemove, isDestructive = true)
        }
    }
}

private fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "Local"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return if (mb >= 1.0) String.format("%.1f MB", mb) else "${kb.roundToInt().coerceAtLeast(1)} KB"
}

@Composable
private fun SheetActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = tint)
    }
}

@Composable
private fun EmptyLibraryPlaceholder(
    hasAnyBooks: Boolean,
    onImportBooks: () -> Unit,
    onLinkFolder: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.AutoMirrored.Outlined.MenuBook,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (hasAnyBooks) "No matching books" else stringResource(R.string.empty_library_title),
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (hasAnyBooks) "Try adjusting your search or format filter." else stringResource(R.string.empty_library_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!hasAnyBooks) {
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onImportBooks,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("empty_import_button")
                ) {
                    Text(stringResource(R.string.import_books))
                }
                OutlinedButton(
                    onClick = onLinkFolder,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("empty_link_folder_button")
                ) {
                    Text(stringResource(R.string.scan_folder))
                }
            }
        }
    }
}
