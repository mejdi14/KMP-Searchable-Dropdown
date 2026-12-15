package io.github.mejdi14.searchabledropdown.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private const val SEPARATOR_ALPHA = 0.12f

@Composable
internal fun SearchSeparator() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(LocalContentColor.current.copy(alpha = SEPARATOR_ALPHA)))
}
