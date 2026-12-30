/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.compose.serialization.serializers.SnapshotStateListSerializer
import net.newpipe.app.composable.LocalPreferenceHighlight
import net.newpipe.app.composable.PreferenceHighlight
import org.koin.compose.navigation3.koinEntryProvider
import org.koin.core.annotation.KoinExperimentalAPI

/**
 * Navigation display for compose screens
 *
 * @param startDestination Starting destination for the app
 * @param onCloseRequest Callback to close the app
 */
@OptIn(KoinExperimentalAPI::class)
@Composable
fun NavDisplay(
    startDestination: Destination,
    onCloseRequest: () -> Unit
) {
    val backstack = rememberSerializable(serializer = SnapshotStateListSerializer<Destination>()) {
        mutableStateListOf(startDestination)
    }
    val currentOnCloseRequest by rememberUpdatedState(onCloseRequest)
    val navigator = remember(backstack) { Navigator(backstack) { currentOnCloseRequest() } }

    val preferenceHighlight = remember { PreferenceHighlight() }

    LaunchedEffect(backstack, preferenceHighlight) {
        snapshotFlow { backstack.lastOrNull() }
            .collect { destination -> preferenceHighlight.clearUnlessShowing(destination) }
    }

    CompositionLocalProvider(
        LocalNavigator provides navigator,
        LocalPreferenceHighlight provides preferenceHighlight
    ) {
        NavDisplay(
            backStack = backstack,
            onBack = { navigator.navigateUp() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = koinEntryProvider()
        )
    }
}
