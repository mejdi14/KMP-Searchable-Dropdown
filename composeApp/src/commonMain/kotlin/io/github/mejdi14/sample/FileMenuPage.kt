package io.github.mejdi14.sample

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mejdi14.searchabledropdown.data.DropdownConfig
import io.github.mejdi14.searchabledropdown.data.DropdownShadow
import io.github.mejdi14.searchabledropdown.data.PopupAnimation
import io.github.mejdi14.searchabledropdown.data.SubItemsConfig
import io.github.mejdi14.searchabledropdown.data.listener.DropdownActionListener
import io.github.mejdi14.searchabledropdown.data.search.SearchSettings
import io.github.mejdi14.searchabledropdown.data.selection.SingleItemContentConfig
import io.github.mejdi14.searchabledropdown.ui.SearchableDropdown

private data class FileMenuPalette(
    val button: Color,
    val panel: Color,
    val highlight: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val destructive: Color,
    val destructiveHighlight: Color,
)

private val LightFileMenu = FileMenuPalette(
    button = Color(0xFFFFFFFF),
    panel = Color(0xFFFFFFFF),
    highlight = Color(0xFFF1F1F4),
    border = Color(0xFFE4E4E8),
    text = Color(0xFF18181B),
    muted = Color(0xFF8A8A92),
    destructive = Color(0xFFD93F4E),
    destructiveHighlight = Color(0x1FD93F4E),
)

private val DarkFileMenu = FileMenuPalette(
    button = Color(0xFF1C1C1E),
    panel = Color(0xFF1C1C1E),
    highlight = Color(0xFF2C2C30),
    border = Color(0xFF2E2E32),
    text = Color(0xFFF4F4F5),
    muted = Color(0xFF7A7A80),
    destructive = Color(0xFFF0616D),
    destructiveHighlight = Color(0x2BF0616D),
)

private data class FileMenuEntry(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val outcome: String? = null,
    val commandKey: String? = null,
    val enabled: Boolean = true,
    val startsGroup: Boolean = false,
    val destructive: Boolean = false,
    val children: List<FileMenuEntry> = emptyList(),
)

private fun menuIcon(data: String): ImageVector =
    ImageVector.Builder(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = PathParser().parsePathString(data).toNodes(),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.8f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()

private const val PAGE_OUTLINE = "M14 3H6a2 2 0 0 0 -2 2v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2 -2V9z M14 3v6h6"

private val NewFileIcon = menuIcon("$PAGE_OUTLINE M12 12v6 M9 15h6")
private val ShareIcon = menuIcon("M4 13v6a2 2 0 0 0 2 2h12a2 2 0 0 0 2 -2v-6 M16 7l-4 -4l-4 4 M12 3v12")
private val LinkIcon = menuIcon(
    "M10 13a5 5 0 0 0 7.5 0.5l3 -3a5 5 0 0 0 -7 -7l-1.7 1.7 " +
        "M14 11a5 5 0 0 0 -7.5 -0.5l-3 3a5 5 0 0 0 7 7l1.7 -1.7"
)
private val EmailIcon = menuIcon("M4 5h16a2 2 0 0 1 2 2v10a2 2 0 0 1 -2 2H4a2 2 0 0 1 -2 -2V7a2 2 0 0 1 2 -2z M22 7l-10 7L2 7")
private val SlackIcon = menuIcon("M4 9h16 M4 15h16 M10 3l-2 18 M16 3l-2 18")
private val MessageIcon = menuIcon("M21 15a2 2 0 0 1 -2 2H7l-4 4V5a2 2 0 0 1 2 -2h14a2 2 0 0 1 2 2z")
private val InviteIcon = menuIcon("M16 21v-2a4 4 0 0 0 -4 -4H6a4 4 0 0 0 -4 4v2 M9 3a4 4 0 1 0 0 8a4 4 0 1 0 0 -8 M19 8v6 M16 11h6")
private val ExportIcon = menuIcon("M4 15v4a2 2 0 0 0 2 2h12a2 2 0 0 0 2 -2v-4 M8 11l4 4l4 -4 M12 15V3")
private val DocumentIcon = menuIcon("$PAGE_OUTLINE M8 13h8 M8 17h5")
private val MarkdownIcon = menuIcon("M4 5h16a2 2 0 0 1 2 2v10a2 2 0 0 1 -2 2H4a2 2 0 0 1 -2 -2V7a2 2 0 0 1 2 -2z M6 15V9l3 3l3 -3v6 M17 9v6 M15 13l2 2l2 -2")
private val ImageIcon = menuIcon("M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2 -2V5a2 2 0 0 1 2 -2z M9 7a2 2 0 1 0 0 4a2 2 0 1 0 0 -4 M21 15l-4 -4L6 21")
private val VectorIcon = menuIcon("M3 16h5v5H3z M16 3h5v5h-5z M5.5 16A10 10 0 0 1 16 5.5")
private val DuplicateIcon = menuIcon("M11 9h8a2 2 0 0 1 2 2v8a2 2 0 0 1 -2 2h-8a2 2 0 0 1 -2 -2v-8a2 2 0 0 1 2 -2z M5 15H4a2 2 0 0 1 -2 -2V4a2 2 0 0 1 2 -2h9a2 2 0 0 1 2 2v1")
private val DeleteIcon = menuIcon("M3 6h18 M8 6V4a2 2 0 0 1 2 -2h4a2 2 0 0 1 2 2v2 M19 6l-1 14a2 2 0 0 1 -2 2H8a2 2 0 0 1 -2 -2L5 6 M10 11v6 M14 11v6")
private val CommandKeyIcon = menuIcon("M15 6v12a3 3 0 1 0 3 -3H6a3 3 0 1 0 3 3V6a3 3 0 1 0 -3 3h12a3 3 0 1 0 -3 -3")

private val fileMenuEntries = listOf(
    FileMenuEntry(id = "new_file", label = "New file", icon = NewFileIcon, outcome = "New file created"),
    FileMenuEntry(
        id = "share",
        label = "Share",
        icon = ShareIcon,
        children = listOf(
            FileMenuEntry(id = "share_link", label = "Copy link", icon = LinkIcon, outcome = "Link copied", commandKey = "L"),
            FileMenuEntry(id = "share_email", label = "Email", icon = EmailIcon, outcome = "Shared by email"),
            FileMenuEntry(id = "share_slack", label = "Slack", icon = SlackIcon, outcome = "Shared to Slack"),
            FileMenuEntry(id = "share_message", label = "Message", icon = MessageIcon, enabled = false),
            FileMenuEntry(id = "share_invite", label = "Invite people", icon = InviteIcon, outcome = "Invite sent"),
        ),
    ),
    FileMenuEntry(
        id = "export",
        label = "Export",
        icon = ExportIcon,
        children = listOf(
            FileMenuEntry(id = "export_pdf", label = "PDF", icon = DocumentIcon, outcome = "Exported as PDF"),
            FileMenuEntry(id = "export_markdown", label = "Markdown", icon = MarkdownIcon, outcome = "Exported as Markdown"),
            FileMenuEntry(
                id = "export_image",
                label = "Image",
                icon = ImageIcon,
                children = listOf(
                    FileMenuEntry(id = "export_png", label = "PNG", icon = ImageIcon, outcome = "Exported as PNG"),
                    FileMenuEntry(id = "export_jpg", label = "JPG", icon = ImageIcon, outcome = "Exported as JPG"),
                    FileMenuEntry(id = "export_svg", label = "SVG", icon = VectorIcon, outcome = "Exported as SVG"),
                ),
            ),
        ),
    ),
    FileMenuEntry(id = "duplicate", label = "Duplicate", icon = DuplicateIcon, outcome = "File duplicated", commandKey = "D"),
    FileMenuEntry(
        id = "delete",
        label = "Delete",
        icon = DeleteIcon,
        outcome = "File deleted",
        startsGroup = true,
        destructive = true,
    ),
)

private val MenuShape = RoundedCornerShape(12.dp)
private val ButtonWidth = 64.dp
private val PanelWidth = 180.dp
private val RoomForOpenMenu = 200.dp
private val HeaderTrailingGap = 5.dp

@Composable
fun FileMenuPage() {
    val demoColors = LocalDemoColors.current
    val palette = if (demoColors.isDark) DarkFileMenu else LightFileMenu
    var lastOutcome by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 40.dp),
    ) {
        FileMenu(palette = palette, onEntryPicked = { lastOutcome = it.outcome })
        Spacer(Modifier.height(16.dp))
        Text(
            text = lastOutcome ?: "Pick an action from the menu",
            color = if (lastOutcome == null) demoColors.muted else demoColors.onSurface,
            fontSize = 14.sp,
        )

        Spacer(Modifier.height(RoomForOpenMenu))
        Text(
            text = "File menu",
            color = demoColors.onSurface,
            fontFamily = FontFamily.Serif,
            fontSize = 30.sp,
            letterSpacing = (-0.4).sp,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "Items can hold more items. Hover, tap or use the arrow keys to open Share and Export, and each level flies out in its own panel.",
            color = demoColors.muted,
            fontSize = 15.sp,
            lineHeight = 23.sp,
            modifier = Modifier.widthIn(max = 420.dp),
        )
    }
}

@Composable
private fun FileMenu(palette: FileMenuPalette, onEntryPicked: (FileMenuEntry) -> Unit) {
    val expanded = remember { mutableStateOf(false) }

    SearchableDropdown(
        items = fileMenuEntries,
        itemContentConfig = SingleItemContentConfig.Custom(
            content = { entry, _ -> FileMenuRow(entry, palette) },
            header = { _, _ -> FileButtonLabel(palette) },
        ),
        modifier = Modifier
            .width(ButtonWidth)
            .pointerInput(expanded) { detectTapGestures { expanded.value = !expanded.value } },
        searchSettings = SearchSettings(searchEnabled = false),
        dropdownConfig = DropdownConfig(
            headerBackgroundColor = palette.button,
            headerHeight = 36.dp,
            contentBackgroundColor = palette.panel,
            shape = MenuShape,
            maxHeight = 240.dp,
            dropdownShadow = DropdownShadow(elevation = 6.dp, shape = MenuShape),
            horizontalPadding = 16.dp,
            headerPlaceholder = { FileButtonLabel(palette) },
            headerTrailing = { _, _ -> },
            separationSpace = 6.dp,
            borderBrush = SolidColor(palette.border),
            popupWidth = PanelWidth,
            selectedItemBackgroundColor = Color.Transparent,
            highlightedItemBackgroundColor = palette.highlight,
            popupAnimation = PopupAnimation.Fade(durationMillis = 140),
            reorderKey = { it.id },
            dropdownActionListener = object : DropdownActionListener<FileMenuEntry>() {
                override fun onItemSelect(item: FileMenuEntry) = onEntryPicked(item)
            },
            subItemsConfig = SubItemsConfig(
                subItems = { it.children },
                itemEnabled = { it.enabled },
                startsGroup = { it.startsGroup },
                highlightColor = { if (it.destructive) palette.destructiveHighlight else null },
                highlightShape = RoundedCornerShape(8.dp),
                panelWidth = PanelWidth,
            ),
        ),
        expanded = expanded,
    )
}

@Composable
private fun FileButtonLabel(palette: FileMenuPalette) {
    Text(
        text = "File",
        color = palette.text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentWidth(unbounded = true)
            .offset(x = HeaderTrailingGap / 2),
    )
}

@Composable
private fun FileMenuRow(entry: FileMenuEntry, palette: FileMenuPalette) {
    val contentColor = if (entry.destructive) palette.destructive else palette.text
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = entry.icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(15.dp),
        )
        Text(
            text = entry.label,
            color = contentColor,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        entry.commandKey?.let { CommandShortcut(it, palette.muted) }
    }
}

@Composable
private fun CommandShortcut(key: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = CommandKeyIcon,
            contentDescription = "Command",
            tint = color,
            modifier = Modifier.size(11.dp),
        )
        Text(text = key, color = color, fontSize = 12.sp)
    }
}
