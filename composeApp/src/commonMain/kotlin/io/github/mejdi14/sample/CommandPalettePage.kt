package io.github.mejdi14.sample

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Shell = Color(0xFFF3F3F3)
private val ShellRing = Color(0xFFDFE3E7)
private val CardBg = Color(0xFFFDFDFD)
private val Field = Color(0xFFF2F2F2)
private val RowOn = Color(0xFFF4F4F4)
private val Ink = Color(0xFF2A2A2A)
private val TextC = Color(0xFF3B3B3B)
private val Dim = Color(0xFF8F8F8F)
private val IconC = Color(0xFF555555)

private fun paletteIcon(data: String): ImageVector =
    ImageVector.Builder(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).addPath(
        pathData = PathParser().parsePathString(data).toNodes(),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.7f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
    ).build()

private val IcSearch = paletteIcon("M11 3a8 8 0 1 0 0 16a8 8 0 1 0 0 -16 M21 21l-4.35 -4.35")
private val IcClear = paletteIcon("M18 6L6 18 M6 6l12 12")
private val IcHistory = paletteIcon("M12 2a10 10 0 1 0 0 20a10 10 0 1 0 0 -20 M12 6v6l4 2")
private val IcBolt = paletteIcon("M13 2L3 14h9l-1 8l10 -12h-9l1 -8z")
private val IcFolder = paletteIcon("M22 19a2 2 0 0 1 -2 2H4a2 2 0 0 1 -2 -2V5a2 2 0 0 1 2 -2h5l2 3h9a2 2 0 0 1 2 2z")
private val IcPlus = paletteIcon("M12 5v14 M5 12h14")
private val IcArchive = paletteIcon("M21 8v13H3V8 M1 3h22v5H1z M10 12h4")
private val IcLink = paletteIcon("M10 13a5 5 0 0 0 7.54 .54l3 -3a5 5 0 0 0 -7.07 -7.07l-1.72 1.71 M14 11a5 5 0 0 0 -7.54 -.54l-3 3a5 5 0 0 0 7.07 7.07l1.71 -1.71")
private val IcBulb = paletteIcon("M9 18h6 M10 22h4 M15.09 14c.18 -.98 .65 -1.74 1.41 -2.5A4.65 4.65 0 0 0 18 8A6 6 0 0 0 6 8c0 1 .23 2.23 1.5 3.5A4.61 4.61 0 0 1 8.91 14")
private val IcGrid = paletteIcon("M3 3h7v7H3z M14 3h7v7h-7z M14 14h7v7h-7z M3 14h7v7H3z")
private val IcGear = paletteIcon("M4 21v-7 M4 10V3 M12 21v-9 M12 8V3 M20 21v-5 M20 12V3 M1 14h6 M9 8h6 M17 16h6")
private val IcHelp = paletteIcon("M12 2a10 10 0 1 0 0 20a10 10 0 1 0 0 -20 M9.09 9a3 3 0 0 1 5.83 1c0 2 -3 3 -3 3 M12 17h.01")
private val IcCheck = paletteIcon("M20 6L9 17l-5 -5")

private data class PaletteCommand(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val kw: String,
)

private data class PaletteFile(val title: String, val meta: String)

private val Commands = listOf(
    PaletteCommand("board", "Start a blank board", IcPlus, "new create project canvas"),
    PaletteCommand("archive", "Browse the archive", IcArchive, "old past history"),
    PaletteCommand("invite", "Share an invite link", IcLink, "member people team add"),
    PaletteCommand("ideas", "Ideas & feedback", IcBulb, "suggestion request vote"),
    PaletteCommand("overview", "Go to overview", IcGrid, "dashboard home stats"),
    PaletteCommand("settings", "Workspace settings", IcGear, "preferences account billing"),
    PaletteCommand("support", "Get support", IcHelp, "help centre docs contact"),
)

private val Files = listOf(
    PaletteFile("Q3 roadmap", "Board · edited 2h ago"),
    PaletteFile("Brand guidelines", "PDF · 4.2 MB"),
    PaletteFile("Pricing page copy", "Doc · edited yesterday"),
    PaletteFile("Team offsite photos", "Folder · 48 items"),
    PaletteFile("Onboarding checklist", "Doc · shared with you"),
    PaletteFile("Launch week plan", "Board · edited Mon"),
)

private sealed interface Entry {
    data class Section(val label: String, val icon: ImageVector) : Entry
    data class Cmd(val command: PaletteCommand) : Entry
    data class FileRow(val file: PaletteFile) : Entry
}

@Composable
fun CommandPalettePage() {
    var query by remember { mutableStateOf("") }
    var active by remember { mutableStateOf(0) }
    var ranId by remember { mutableStateOf<String?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }
    val recent = remember { mutableStateListOf("board", "archive", "invite", "ideas") }

    LaunchedEffect(ranId) {
        if (ranId != null) {
            kotlinx.coroutines.delay(500)
            ranId = null
        }
    }
    LaunchedEffect(toast) {
        if (toast != null) {
            kotlinx.coroutines.delay(1900)
            toast = null
        }
    }

    val q = query.trim().lowercase()
    val matched = Commands.filter {
        q.isEmpty() || it.title.lowercase().contains(q) || it.kw.contains(q)
    }
    val matchedFiles = if (q.isEmpty()) emptyList() else Files.filter { it.title.lowercase().contains(q) }

    val entries = buildList {
        val recentCmds = recent.mapNotNull { id -> matched.firstOrNull { it.id == id } }
        val rest = matched.filter { it.id !in recent }
        if (recentCmds.isNotEmpty()) {
            add(Entry.Section("Jump back in", IcHistory))
            recentCmds.forEach { add(Entry.Cmd(it)) }
        }
        if (rest.isNotEmpty()) {
            add(Entry.Section("Shortcuts", IcBolt))
            rest.forEach { add(Entry.Cmd(it)) }
        }
        if (matchedFiles.isNotEmpty()) {
            add(Entry.Section("Files", IcFolder))
            matchedFiles.forEach { add(Entry.FileRow(it)) }
        }
    }
    val rowIndices = entries.indices.filter { entries[it] !is Entry.Section }

    LaunchedEffect(query) { active = 0 }

    fun runCommand(c: PaletteCommand) {
        ranId = c.id
        toast = c.title
        recent.remove(c.id)
        recent.add(0, c.id)
        while (recent.size > 4) recent.removeAt(recent.lastIndex)
        query = ""
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFFD6E5F0), Color(0xFFE7EDF2)),
                    center = Offset(900f, 90f),
                    radius = 900f,
                )
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(26.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .shadow(22.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(Shell)
                    .border(1.dp, ShellRing, RoundedCornerShape(22.dp))
                    .padding(11.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardBg)
                        .padding(top = 10.dp, bottom = 8.dp),
                ) {
                    SearchBar(
                        query = query,
                        onQuery = { query = it },
                        onClear = { query = "" },
                    )

                    if (entries.isEmpty()) {
                        EmptyState(query)
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 330.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(top = 14.dp),
                        ) {
                            entries.forEachIndexed { i, entry ->
                                when (entry) {
                                    is Entry.Section -> SectionLabel(
                                        entry,
                                        first = i == 0,
                                    )

                                    is Entry.Cmd -> PaletteRow(
                                        icon = entry.command.icon,
                                        label = entry.command.title,
                                        query = q,
                                        meta = null,
                                        isActive = rowIndices.indexOf(i) == active,
                                        ran = ranId == entry.command.id,
                                        onClick = {
                                            active = rowIndices.indexOf(i)
                                            runCommand(entry.command)
                                        },
                                    )

                                    is Entry.FileRow -> PaletteRow(
                                        icon = IcFolder,
                                        label = entry.file.title,
                                        query = q,
                                        meta = entry.file.meta,
                                        isActive = rowIndices.indexOf(i) == active,
                                        ran = false,
                                        onClick = {
                                            active = rowIndices.indexOf(i)
                                            toast = entry.file.title
                                            query = ""
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        ToastPill(
            message = toast,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 28.dp),
        )
    }
}

@Composable
private fun SearchBar(query: String, onQuery: (String) -> Unit, onClear: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .height(36.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(Field)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(IcSearch, null, tint = IconC, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(9.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    "Search commands, people or files…",
                    color = Color(0xFF6B6B6B),
                    fontSize = 13.5.sp,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = TextStyle(color = Ink, fontSize = 13.5.sp),
                cursorBrush = SolidColor(Ink),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (query.isNotEmpty()) {
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFE4E4E4))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onClear() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(IcClear, null, tint = Color(0xFF666666), modifier = Modifier.size(11.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(section: Entry.Section, first: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (first) 0.dp else 18.dp)
            .padding(start = 15.dp, end = 15.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(section.icon, null, tint = Dim, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(7.dp))
        Text(section.label, color = Dim, fontSize = 11.sp)
    }
}

@Composable
private fun PaletteRow(
    icon: ImageVector,
    label: String,
    query: String,
    meta: String?,
    isActive: Boolean,
    ran: Boolean,
    onClick: () -> Unit,
) {
    val bg = when {
        ran -> Color(0xFFE9EEF3)
        isActive -> RowOn
        else -> Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp)
            .height(29.dp)
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onClick() }
            .padding(start = 17.dp, end = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = IconC, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(13.dp))
        Text(
            text = highlight(label, query),
            color = TextC,
            fontSize = 13.5.sp,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        if (meta != null) {
            Text(meta, color = Dim, fontSize = 11.5.sp, modifier = Modifier.padding(end = 4.dp))
        }
    }
}

private fun highlight(label: String, query: String): AnnotatedString {
    if (query.isEmpty()) return AnnotatedString(label)
    val i = label.lowercase().indexOf(query)
    if (i < 0) return AnnotatedString(label)
    return buildAnnotatedString {
        append(label.substring(0, i))
        withStyle(SpanStyle(color = Ink, fontWeight = FontWeight.SemiBold)) {
            append(label.substring(i, i + query.length))
        }
        append(label.substring(i + query.length))
    }
}

@Composable
private fun EmptyState(query: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 30.dp, start = 16.dp, end = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = buildAnnotatedString {
                append("Nothing matches ")
                withStyle(SpanStyle(color = Ink, fontWeight = FontWeight.Medium)) { append("“$query”") }
                append(". Try a different word.")
            },
            color = Dim,
            fontSize = 13.sp,
            lineHeight = 21.sp,
        )
    }
}

@Composable
private fun ToastPill(message: String?, modifier: Modifier) {
    val visible = message != null
    val alpha by animateFloatAsState(if (visible) 1f else 0f, label = "toast")
    if (alpha <= 0.01f) return
    Row(
        modifier = modifier
            .graphicsLayer { this.alpha = alpha; translationY = (1f - alpha) * 12f }
            .height(38.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(Color(0xFF1F1F1F))
            .padding(start = 10.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF2F2F2F)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(IcCheck, null, tint = Color(0xFF4ADE80), modifier = Modifier.size(12.dp))
        }
        Text(message ?: "", color = Color(0xFFF4F4F4), fontSize = 13.sp)
    }
}
