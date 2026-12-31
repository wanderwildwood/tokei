package com.wanderwildwood.tokei.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints

/**
 * Rows in a dialog: as tall as they are when they all fit, and a [PagedColumn] when they do not
 * (large text, a phone on its side). A PagedColumn alone takes all the height it is offered, which
 * left a dialog of five lines standing the whole screen tall.
 */
@Composable
internal fun ShortOrPaged(modifier: Modifier = Modifier, rows: List<@Composable () -> Unit>) {
    SubcomposeLayout(modifier) { constraints ->
        val loose = constraints.copy(minHeight = 0)
        val plain = subcompose("plain") {
            Column(Modifier.fillMaxWidth()) { rows.forEach { it() } }
        }.map { it.measure(loose.copy(maxHeight = Constraints.Infinity)) }
        val height = plain.maxOfOrNull { it.height } ?: 0
        val shown = if (!constraints.hasBoundedHeight || height <= constraints.maxHeight) plain else
            subcompose("paged") { PagedColumn { rows.forEach { row -> item { row() } } } }.map { it.measure(loose) }
        layout(constraints.maxWidth, shown.maxOfOrNull { it.height } ?: 0) { shown.forEach { it.place(0, 0) } }
    }
}
