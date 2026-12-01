package com.aifootballcoach.trainer.ui.sessions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aifootballcoach.trainer.data.SessionBlock
import com.aifootballcoach.trainer.data.SessionDraft
import com.aifootballcoach.trainer.data.dayMonth
import com.aifootballcoach.trainer.data.dayName
import com.aifootballcoach.trainer.theme.CoachColors
import com.aifootballcoach.trainer.ui.components.CoachIcons

/** Minute in the session at which each block starts: 0, 12, 27, ... */
fun startMinutes(blocks: List<SessionBlock>): List<Int> = blocks.runningFold(0) { start, block -> start + block.minutes }.dropLast(1)

/**
 * Design screen 08 — "Approved session": the blocks of a sent session in order, with the minute each one starts.
 * There's no start time of the training yet, so the blocks show the minute in the session (0', 12', ...) instead of a clock time.
 */
@Composable
fun SessionDetailScreen(session: SessionDraft, onBack: () -> Unit) {
    val starts = startMinutes(session.blocks)
    val space = session.blocks.firstOrNull()?.space?.label
    val subtitle = listOfNotNull(space, session.sentTo?.let { "$it spelers" }).joinToString(" · ")

    LazyColumn(
        Modifier
            .fillMaxSize()
            .background(CoachColors.Paper)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp),
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(CoachColors.Card)
                    .clickable(onClick = onBack),
            ) {
                Icon(CoachIcons.ChevronLeft, contentDescription = "Terug", tint = CoachColors.Ink, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "${if (session.sentTo != null) "Verstuurd" else "Concept"} · ${session.minutes} min",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                color = CoachColors.Pitch,
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(CoachColors.PitchSoft)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                session.date?.let { "${it.dayName()} ${it.dayMonth()}" } ?: "${session.day} ${session.dateLabel}",
                style = MaterialTheme.typography.headlineLarge,
                color = CoachColors.Ink,
            )
            if (session.theme.isNotBlank()) {
                Text(session.theme, style = MaterialTheme.typography.bodyMedium, color = CoachColors.Ink)
            }
            if (subtitle.isNotEmpty()) {
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = CoachColors.Muted)
            }
            Spacer(Modifier.height(16.dp))
        }

        itemsIndexed(session.blocks, key = { _, block -> block.id }) { index, block ->
            BlockRow(start = starts[index], block = block)
            Spacer(Modifier.height(8.dp))
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun BlockRow(start: Int, block: SessionBlock) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CoachColors.Card)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Column(Modifier.width(52.dp)) {
            Text("$start'", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CoachColors.Ink)
            Text("${block.minutes} min", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = CoachColors.Muted)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(block.drill, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp), color = CoachColors.Ink)
            Text(block.summary, style = MaterialTheme.typography.labelSmall, color = CoachColors.Muted)
        }
    }
}
