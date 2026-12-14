/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.screen.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import net.newpipe.app.composable.LocalPreferenceHighlight
import net.newpipe.app.composable.TopAppBar
import net.newpipe.app.navigation.Destination
import net.newpipe.app.navigation.LocalNavigator
import net.newpipe.app.navigation.Navigator
import net.newpipe.app.preview.ThemePreviewProvider
import net.newpipe.app.screen.settings.model.PreferenceSearchItem
import net.newpipe.app.viewmodel.settings.SettingsSearchViewModel
import newpipe.shared.generated.resources.Res
import newpipe.shared.generated.resources.clear
import newpipe.shared.generated.resources.ic_close
import newpipe.shared.generated.resources.search
import newpipe.shared.generated.resources.search_no_results
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val NO_RESULTS_EMOTICON = "╰(°●°╰)"
private const val PLACEHOLDER_ALPHA = 0.6f
private const val BREADCRUMBS_ALPHA = 0.6f

@Composable
fun SettingsSearchScreen(
    navigator: Navigator = LocalNavigator.current,
    viewModel: SettingsSearchViewModel = koinViewModel()
) {
    val results by viewModel.results.collectAsStateWithLifecycle()
    val highlight = LocalPreferenceHighlight.current

    SettingsSearchScreenContent(
        results = results,
        onQueryChange = viewModel::search,
        onResultClick = { item ->
            highlight?.request(item.title, item.destination)
            navigator.replaceCurrent(item.destination)
        },
        onNavigateUp = { navigator.navigateUp() }
    )
}

/**
 * @param results Settings matching the query, or null while nothing is searched for
 */
@Composable
fun SettingsSearchScreenContent(
    results: List<PreferenceSearchItem>? = null,
    queryState: TextFieldState = rememberTextFieldState(),
    onQueryChange: (String) -> Unit = {},
    onResultClick: (PreferenceSearchItem) -> Unit = {},
    onNavigateUp: () -> Unit = {}
) {
    val currentOnQueryChange by rememberUpdatedState(onQueryChange)

    LaunchedEffect(queryState) {
        snapshotFlow { queryState.text.toString() }.collect { text -> currentOnQueryChange(text) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                onNavigateUp = onNavigateUp,
                titleContent = { SearchField(queryState) },
                actions = {
                    if (queryState.text.isNotEmpty()) {
                        IconButton(onClick = { queryState.clearText() }) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_close),
                                contentDescription = stringResource(Res.string.clear)
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(top = paddingValues.calculateTopPadding())

        when {
            results == null -> Unit

            results.isEmpty() -> NoResults(modifier)

            else -> LazyColumn(
                modifier = modifier,
                contentPadding = WindowInsets.navigationBars.asPaddingValues()
            ) {
                items(items = results) { item ->
                    SearchResultRow(item = item, onClick = { onResultClick(item) })
                }
            }
        }
    }
}

@Composable
private fun SearchField(state: TextFieldState) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val textStyle = MaterialTheme.typography.titleLarge.copy(color = LocalContentColor.current)

    // Opening the search starts typing right away
    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }

    BasicTextField(
        state = state,
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester),
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { keyboardController?.hide() },
        textStyle = textStyle,
        cursorBrush = SolidColor(LocalContentColor.current),
        decorator = { innerTextField ->
            // TODO: Replace with a material3 TextField once material3 is upgraded
            Box(contentAlignment = Alignment.CenterStart) {
                if (state.text.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.search),
                        modifier = Modifier.alpha(PLACEHOLDER_ALPHA),
                        style = textStyle
                    )
                }
                innerTextField()
            }
        }
    )
}

@Composable
private fun SearchResultRow(item: PreferenceSearchItem, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(text = item.title, style = MaterialTheme.typography.bodyLarge)
        if (item.summary.isNotEmpty()) {
            Text(text = item.summary, style = MaterialTheme.typography.bodyMedium)
        }
        if (item.breadcrumbs.isNotEmpty()) {
            Text(
                text = item.breadcrumbs,
                modifier = Modifier.alpha(BREADCRUMBS_ALPHA),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun NoResults(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = NO_RESULTS_EMOTICON,
            modifier = Modifier.padding(bottom = 10.dp),
            fontFamily = FontFamily.Monospace,
            fontSize = 35.sp
        )
        Text(text = stringResource(Res.string.search_no_results), fontSize = 24.sp)
    }
}

@PreviewWrapper(ThemePreviewProvider::class)
@PreviewLightDark
@Composable
private fun SettingsSearchScreenPreview() {
    SettingsSearchScreenContent(
        results = listOf(
            PreferenceSearchItem(
                title = "Default resolution",
                summary = "",
                entries = "720p",
                breadcrumbs = "Video and audio",
                destination = Destination.VideoAudioSettings
            ),
            PreferenceSearchItem(
                title = "Show higher resolutions",
                summary = "Only some devices can play 2K/4K videos",
                entries = "",
                breadcrumbs = "Video and audio",
                destination = Destination.VideoAudioSettings
            )
        ),
        queryState = rememberTextFieldState("resolution")
    )
}

@PreviewWrapper(ThemePreviewProvider::class)
@PreviewLightDark
@Composable
private fun SettingsSearchScreenNoResultsPreview() {
    SettingsSearchScreenContent(results = emptyList(), queryState = rememberTextFieldState("xyz"))
}
