package io.github.mejdi14.searchabledropdown.ui.item

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics

@Composable
internal fun SelectorSlot(isHidden: Boolean, selector: @Composable () -> Unit) {
    if (isHidden) {
        Box(Modifier.alpha(0f).clearAndSetSemantics {}) { selector() }
    } else {
        selector()
    }
}
