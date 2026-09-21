package io.github.mejdi14.searchabledropdown.ui.item

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mejdi14.searchabledropdown.data.DefaultDropdownItem
import io.github.mejdi14.searchabledropdown.data.listener.MultipleRemoveItemListener
import kmp_searchable_dropdown.searchabledropdown.generated.resources.Res
import kmp_searchable_dropdown.searchabledropdown.generated.resources.cross_icon
import org.jetbrains.compose.resources.painterResource

private val ChipBackground = Color(0x1F808080)
private val ChipRemoveTint = Color(0xFF9E9E9E)

@Composable
internal fun <T : Any> DefaultHeaderChip(
    item: T,
    defaultDropdownItem: DefaultDropdownItem<T>,
    removeItemListener: MultipleRemoveItemListener<T>,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(ChipBackground)
            .padding(
                start = if (defaultDropdownItem.withIcon) 4.dp else 12.dp,
                end = 10.dp,
                top = 4.dp,
                bottom = 4.dp,
            ),
    ) {
        if (defaultDropdownItem.withIcon) {
            Box(Modifier.size(22.dp)) { defaultDropdownItem.icon(item) }
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = defaultDropdownItem.title.get(item).toString(),
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.width(6.dp))
        Icon(
            painter = painterResource(Res.drawable.cross_icon),
            contentDescription = "Remove",
            tint = ChipRemoveTint,
            modifier = Modifier
                .size(14.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { removeItemListener.onRemove(item) },
        )
    }
}
