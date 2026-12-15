package io.github.mejdi14.searchabledropdown.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import io.github.mejdi14.searchabledropdown.data.ToggleIcon
import org.jetbrains.compose.resources.painterResource

private const val COLLAPSED_ROTATION = 180f
private const val PULSE_SCALE = 0.5f
private const val PULSE_HALF_MILLIS = 300

@Composable
internal fun ToggleIconComposable(
    expanded: Boolean,
    toggleIcon: ToggleIcon,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 0f else COLLAPSED_ROTATION,
        animationSpec = if (toggleIcon.animateRotation) spring() else snap(),
        label = "toggleIconRotation",
    )
    val scale = remember { Animatable(1f) }
    val isFirstComposition = remember { mutableStateOf(true) }

    LaunchedEffect(expanded) {
        if (isFirstComposition.value) {
            isFirstComposition.value = false
        } else if (toggleIcon.animateScale) {
            scale.animateTo(PULSE_SCALE, animationSpec = tween(PULSE_HALF_MILLIS))
            scale.animateTo(1f, animationSpec = tween(PULSE_HALF_MILLIS))
        }
    }
    Icon(
        painter = painterResource(toggleIcon.iconDrawable),
        contentDescription = toggleIcon.contentDescription,
        tint = toggleIcon.iconTintColor ?: LocalContentColor.current,
        modifier = toggleIcon.modifier
            .size(toggleIcon.iconSize)
            .scale(scale.value)
            .rotate(rotation)
    )
}
