package io.github.mejdi14.sample.demo

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun AvatarImage(avatar: DrawableResource, size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(avatar),
        contentDescription = null,
        modifier = modifier.size(size).clip(CircleShape),
    )
}
