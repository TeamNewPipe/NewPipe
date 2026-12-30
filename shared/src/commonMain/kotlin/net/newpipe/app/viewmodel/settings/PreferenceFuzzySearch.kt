/*
 * SPDX-FileCopyrightText: 2026 NewPipe e.V. <https://newpipe-ev.de>
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package net.newpipe.app.viewmodel.settings

import net.newpipe.app.screen.settings.model.PreferenceSearchItem

/**
 * The settings search's fuzzy matching and ranking
 */
internal object PreferenceFuzzySearch {
    private const val MIN_GENERAL_SCORE_RATIO = 0.3f
    private const val MAX_RESULTS = 20

    private val WEIGHTS: List<Pair<(PreferenceSearchItem) -> String, Float>> = listOf(
        PreferenceSearchItem::title to 1.5f,
        PreferenceSearchItem::summary to 1f,
        PreferenceSearchItem::entries to 1f
    )

    /**
     * Finds the items that roughly match [keyword], best matches first
     */
    fun search(items: List<PreferenceSearchItem>, keyword: String): List<PreferenceSearchItem> {
        if (keyword.isEmpty()) {
            return emptyList()
        }

        val maxScore = (keyword.length + 1) * 3 - 2

        return items
            .filter { item ->
                val score = fuzzyScore(item.allRelevantSearchFields.joinToString(";"), keyword)
                score.toFloat() / maxScore >= MIN_GENERAL_SCORE_RATIO
            }
            .sortedByDescending { item -> specificScore(item, keyword) }
            .take(MAX_RESULTS)
    }

    private fun specificScore(item: PreferenceSearchItem, keyword: String): Double = WEIGHTS
        .map { (field, weight) -> field(item) to weight }
        .filter { (text, _) -> text.isNotEmpty() }
        .map { (text, weight) -> fuzzyScore(text, keyword) * weight.toDouble() }
        .average()

    /**
     * Port of Apache Commons Text's FuzzyScore: one point for each character of [query] that is
     * found in [term] in order, and two more when it directly follows the previous match
     */
    fun fuzzyScore(term: String, query: String): Int {
        val termLowerCase = term.lowercase()
        val queryLowerCase = query.lowercase()

        var score = 0
        var termIndex = 0
        var previousMatchingCharacterIndex = Int.MIN_VALUE

        for (queryChar in queryLowerCase) {
            var termCharacterMatchFound = false
            while (termIndex < termLowerCase.length && !termCharacterMatchFound) {
                if (queryChar == termLowerCase[termIndex]) {
                    score++
                    if (previousMatchingCharacterIndex + 1 == termIndex) {
                        score += 2
                    }
                    previousMatchingCharacterIndex = termIndex
                    termCharacterMatchFound = true
                }
                termIndex++
            }
        }
        return score
    }
}
