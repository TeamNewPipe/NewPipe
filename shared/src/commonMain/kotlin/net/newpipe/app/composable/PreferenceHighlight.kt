/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.composable

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.relocation.bringIntoView
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import net.newpipe.app.navigation.Destination

private const val HIGHLIGHT_START_DELAY_MILLIS = 300L
private const val HIGHLIGHT_FADE_MILLIS = 150
private const val HIGHLIGHT_HOLD_MILLIS = 1_000L
private const val HIGHLIGHT_ALPHA = 0.2f

/**
 * The settings row to highlight once its screen shows it, as asked for by the settings search
 */
@Stable
class PreferenceHighlight {

    /**
     * @param title Title of the row to highlight
     * @param destination Screen that shows the row
     */
    data class Request(val title: String, val destination: Destination)

    var request: Request? by mutableStateOf(null)
        private set

    fun request(title: String, destination: Destination) {
        request = Request(title, destination)
    }

    fun clearUnlessShowing(destination: Destination?) {
        if (request?.destination != destination) {
            request = null
        }
    }

    internal fun consume() {
        request = null
    }
}

val LocalPreferenceHighlight = staticCompositionLocalOf<PreferenceHighlight?> { null }

fun Modifier.preferenceHighlight(title: String, color: Color): Modifier = this then
    PreferenceHighlightElement(title, color)

private data class PreferenceHighlightElement(val title: String, val color: Color) :
    ModifierNodeElement<PreferenceHighlightNode>() {

    override fun create() = PreferenceHighlightNode(title, color)

    override fun update(node: PreferenceHighlightNode) = node.update(title, color)

    override fun InspectorInfo.inspectableProperties() {
        name = "preferenceHighlight"
        properties["title"] = title
        properties["color"] = color
    }
}

private class PreferenceHighlightNode(private var title: String, private var color: Color) :
    Modifier.Node(),
    DrawModifierNode,
    CompositionLocalConsumerModifierNode {

    private val alpha = Animatable(0f)
    private var watchJob: Job? = null

    override fun onAttach() = watchRequests()

    fun update(title: String, color: Color) {
        this.color = color
        if (this.title != title) {
            this.title = title
            watchRequests()
        }
    }

    private fun watchRequests() {
        watchJob?.cancel()
        val highlight = currentValueOf(LocalPreferenceHighlight) ?: return
        // The node's coroutineScope is cancelled once the row leaves the screen
        watchJob = coroutineScope.launch {
            snapshotFlow { highlight.request?.title }
                .filter { requestedTitle -> requestedTitle == title }
                .collect {
                    highlight.consume()
                    delay(HIGHLIGHT_START_DELAY_MILLIS)
                    bringIntoView()
                    alpha.animateTo(HIGHLIGHT_ALPHA, tween(HIGHLIGHT_FADE_MILLIS))
                    delay(HIGHLIGHT_HOLD_MILLIS)
                    alpha.animateTo(0f, tween(HIGHLIGHT_FADE_MILLIS))
                }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val currentAlpha = alpha.value
        if (currentAlpha > 0f) {
            drawRect(color = color, alpha = currentAlpha)
        }
    }
}
