/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.screen.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import net.newpipe.app.composable.ReorderableItem
import net.newpipe.app.composable.TopAppBar
import net.newpipe.app.composable.rememberReorderableListState
import net.newpipe.app.model.MainPageTab
import net.newpipe.app.model.StreamingServiceInfo
import net.newpipe.app.navigation.Navigator
import net.newpipe.app.preferences.MainPageTabsPreferences.DEFAULT_TABS
import net.newpipe.app.preview.ThemePreviewProvider
import net.newpipe.app.screen.settings.model.MainPageTabEntry
import net.newpipe.app.screen.settings.model.MainPageTabType
import net.newpipe.app.viewmodel.settings.MainPageContentSettingsViewModel
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.cancel
import newpipe.shared.generated.resources.ic_add
import newpipe.shared.generated.resources.ic_drag_handle
import newpipe.shared.generated.resources.ic_settings_backup_restore
import newpipe.shared.generated.resources.main_page_content
import newpipe.shared.generated.resources.main_page_content_swipe_remove
import newpipe.shared.generated.resources.ok
import newpipe.shared.generated.resources.restore_defaults
import newpipe.shared.generated.resources.restore_defaults_confirmation
import newpipe.shared.generated.resources.saved_tabs_invalid_json
import newpipe.shared.generated.resources.select_a_kiosk
import newpipe.shared.generated.resources.tab_choose
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private const val HELP_KEY = "help"
private const val TAB_CONTENT_TYPE = "tab"

// TODO: offer these once their pickers are migrated
private val PENDING_PICKER_TYPES = setOf(
    MainPageTabType.CHANNEL,
    MainPageTabType.PLAYLIST,
    MainPageTabType.FEED_GROUP
)

@Composable
fun MainPageContentSettingsScreen(
    navigator: Navigator = koinInject(),
    viewModel: MainPageContentSettingsViewModel = koinViewModel()
) {
    val tabs by viewModel.tabs.collectAsStateWithLifecycle()
    val savedTabsInvalid by viewModel.savedTabsInvalid.collectAsStateWithLifecycle()

    MainPageContentSettingsScreenContent(
        tabs = tabs,
        services = viewModel.services,
        defaultKioskId = viewModel.defaultKioskId,
        feedGroupIconIds = viewModel.feedGroupIconIds,
        savedTabsInvalid = savedTabsInvalid,
        onAdd = viewModel::add,
        onRemove = viewModel::remove,
        onMove = viewModel::move,
        onRestoreDefaults = viewModel::restoreDefaults,
        onSavedTabsInvalidShown = viewModel::onSavedTabsInvalidShown,
        onNavigateUp = { navigator.navigateUp() }
    )
}

@Composable
fun MainPageContentSettingsScreenContent(
    tabs: List<MainPageTabEntry> = DEFAULT_TABS.mapIndexed { index, tab -> MainPageTabEntry(index.toLong(), tab) },
    services: List<StreamingServiceInfo> = emptyList(),
    defaultKioskId: String? = null,
    feedGroupIconIds: Map<Int, Int> = emptyMap(),
    savedTabsInvalid: Boolean = false,
    onAdd: (MainPageTab) -> Unit = {},
    onRemove: (key: Long) -> Unit = {},
    onMove: (fromKey: Long, toKey: Long) -> Unit = { _, _ -> },
    onRestoreDefaults: () -> Unit = {},
    onSavedTabsInvalidShown: () -> Unit = {},
    onNavigateUp: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showKioskPicker by rememberSaveable { mutableStateOf(false) }
    var showRestoreDialog by rememberSaveable { mutableStateOf(false) }
    // Tab rows are keyed by their entry key, so the keys handed back are always longs
    val reorderState = rememberReorderableListState(
        onMove = { fromKey, toKey -> onMove(fromKey as Long, toKey as Long) }
    )
    val savedTabsInvalidText = stringResource(Res.string.saved_tabs_invalid_json)

    LaunchedEffect(savedTabsInvalid) {
        if (!savedTabsInvalid) {
            return@LaunchedEffect
        }
        scope.launch { snackbarHostState.showSnackbar(savedTabsInvalidText) }
        onSavedTabsInvalidShown()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = stringResource(Res.string.main_page_content),
                onNavigateUp = onNavigateUp,
                actions = {
                    IconButton(onClick = { showRestoreDialog = true }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_settings_backup_restore),
                            contentDescription = stringResource(Res.string.restore_defaults)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(
                    painter = painterResource(Res.drawable.ic_add),
                    contentDescription = stringResource(Res.string.tab_choose)
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding()),
            state = reorderState.lazyListState,
            contentPadding = WindowInsets.navigationBars.asPaddingValues()
        ) {
            item(key = HELP_KEY) {
                Text(
                    text = stringResource(Res.string.main_page_content_swipe_remove),
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            items(
                items = tabs,
                key = { entry -> entry.key },
                contentType = { TAB_CONTENT_TYPE }
            ) { entry ->
                ReorderableItem(state = reorderState, key = entry.key) { handleModifier ->
                    MainPageTabRow(
                        title = entry.tab.title(services),
                        icon = entry.tab.icon(defaultKioskId, feedGroupIconIds),
                        // A single tab has nowhere to go, like the legacy screen
                        handleModifier = if (tabs.size > 1) handleModifier else Modifier,
                        onRemove = { onRemove(entry.key) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        val availableTypes = remember(tabs) {
            MainPageTabType.available(tabs.map { entry -> entry.tab }) - PENDING_PICKER_TYPES
        }
        AddTabDialog(
            types = availableTypes,
            onSelect = { type ->
                showAddDialog = false
                val tab = type.simpleTab
                when {
                    tab != null -> onAdd(tab)
                    type == MainPageTabType.KIOSK -> showKioskPicker = true
                }
            },
            onDismiss = { showAddDialog = false }
        )
    }

    if (showKioskPicker) {
        KioskPickerDialog(
            services = services,
            onSelect = { kiosk ->
                showKioskPicker = false
                onAdd(kiosk)
            },
            onDismiss = { showKioskPicker = false }
        )
    }

    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text(text = stringResource(Res.string.restore_defaults)) },
            text = { Text(text = stringResource(Res.string.restore_defaults_confirmation)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestoreDialog = false
                        onRestoreDefaults()
                    }
                ) {
                    Text(text = stringResource(Res.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) {
                    Text(text = stringResource(Res.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun MainPageTabRow(
    title: String,
    icon: DrawableResource,
    handleModifier: Modifier,
    onRemove: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState()

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
            onRemove()
        }
    }

    SwipeToDismissBox(state = dismissState, backgroundContent = {}) {
        ListItem(
            leadingContent = {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            },
            headlineContent = {
                Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            trailingContent = {
                Icon(
                    painter = painterResource(Res.drawable.ic_drag_handle),
                    contentDescription = null,
                    modifier = handleModifier
                )
            }
        )
    }
}

@Composable
private fun AddTabDialog(
    types: List<MainPageTabType>,
    onSelect: (MainPageTabType) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(Res.string.tab_choose)) },
        text = {
            LazyColumn {
                items(items = types, key = { type -> type.name }) { type ->
                    DialogRow(icon = type.icon(), title = type.title(), onClick = { onSelect(type) })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.cancel))
            }
        }
    )
}

@Composable
private fun KioskPickerDialog(
    services: List<StreamingServiceInfo>,
    onSelect: (MainPageTab.Kiosk) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(Res.string.select_a_kiosk)) },
        text = {
            LazyColumn {
                services.forEach { service ->
                    items(
                        items = service.kioskIds,
                        key = { kioskId -> "${service.serviceId}/$kioskId" }
                    ) { kioskId ->
                        DialogRow(
                            icon = serviceIcon(service.serviceId),
                            title = "${service.name}/${kioskName(kioskId)}",
                            onClick = { onSelect(MainPageTab.Kiosk(service.serviceId, kioskId)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.cancel))
            }
        }
    )
}

@Composable
private fun DialogRow(icon: DrawableResource, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(24.dp)
        )
        Text(text = title, modifier = Modifier.padding(start = 16.dp))
    }
}

@PreviewWrapper(ThemePreviewProvider::class)
@PreviewLightDark
@Composable
private fun MainPageContentSettingsScreenPreview() {
    MainPageContentSettingsScreenContent(
        tabs = listOf(
            MainPageTab.DefaultKiosk,
            MainPageTab.Kiosk(serviceId = 0, kioskId = "Trending"),
            MainPageTab.Channel(serviceId = 0, url = "https://example.com", name = "NewPipe"),
            MainPageTab.LocalPlaylist(playlistId = 1, name = "Music"),
            MainPageTab.FeedGroup(groupId = 1, name = "News", iconRes = null)
        ).mapIndexed { index, tab -> MainPageTabEntry(index.toLong(), tab) },
        services = listOf(StreamingServiceInfo(serviceId = 0, name = "YouTube", kioskIds = listOf("Trending")))
    )
}
