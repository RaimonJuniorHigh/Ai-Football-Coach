package com.aifootballcoach.trainer.ui.drills

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aifootballcoach.trainer.data.AgeGroup
import com.aifootballcoach.trainer.data.DrillLibrary
import com.aifootballcoach.trainer.data.LibraryDrill
import com.aifootballcoach.trainer.data.StatType
import com.aifootballcoach.trainer.theme.CoachColors
import com.aifootballcoach.trainer.ui.components.CoachBottomSheet
import com.aifootballcoach.trainer.ui.components.CoachIcons
import com.aifootballcoach.trainer.ui.components.PillButton
import com.aifootballcoach.trainer.ui.components.ToggleChip

/** What the trainer has typed and picked on the drill library. */
data class DrillFilter(
    val query: String = "",
    val stat: StatType? = null,
    val allAges: Boolean = false,
)

/** "15 min · Half veld · 6–12 spelers" */
fun LibraryDrill.details(): String = "$minutes min · ${space.label} · $minPlayers–$maxPlayers spelers"

/** Design screen 09 — "Drill library". Filtered on the team's age group unless the trainer asks for all ages. */
@Composable
fun DrillsScreen(
    ageGroup: AgeGroup?,
    filter: DrillFilter,
    onFilterChange: (DrillFilter) -> Unit,
    openDrill: LibraryDrill?,
    onOpenDrill: (LibraryDrill?) -> Unit,
    onBack: () -> Unit,
) {
    val group = ageGroup.takeUnless { filter.allAges }
    val drills = DrillLibrary.search(filter.query, filter.stat, group)
    val statsInLibrary = StatType.entries.filter { stat -> DrillLibrary.all.any { it.stat == stat } }

    Box(Modifier.fillMaxSize().background(CoachColors.Paper)) {
        LazyColumn(
            Modifier
                .fillMaxSize()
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
                Spacer(Modifier.height(12.dp))
                Text(
                    if (group != null) "Passend bij ${group.label}" else "Alle leeftijden",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoachColors.Muted,
                )
                Text("Oefeningen", style = MaterialTheme.typography.headlineLarge, color = CoachColors.Ink)
                Spacer(Modifier.height(12.dp))
                SearchField(
                    value = filter.query,
                    onValueChange = { onFilterChange(filter.copy(query = it)) },
                    placeholder = "Zoek in ${DrillLibrary.all.size} oefeningen",
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        ToggleChip("Alle", selected = filter.stat == null, onClick = { onFilterChange(filter.copy(stat = null)) }, selectedColor = CoachColors.Ink)
                    }
                    items(statsInLibrary) { stat ->
                        ToggleChip(
                            stat.label,
                            selected = filter.stat == stat,
                            onClick = { onFilterChange(filter.copy(stat = if (filter.stat == stat) null else stat)) },
                            selectedColor = CoachColors.Ink,
                        )
                    }
                }
                if (ageGroup != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (filter.allAges) "Toon alleen oefeningen voor ${ageGroup.label}" else "Toon ook oefeningen voor andere leeftijden",
                        style = MaterialTheme.typography.labelMedium,
                        color = CoachColors.Pitch,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onFilterChange(filter.copy(allAges = !filter.allAges)) }
                            .padding(horizontal = 4.dp, vertical = 10.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            if (drills.isEmpty()) {
                item {
                    Text(
                        "Geen oefeningen gevonden. Probeer een ander woord of een ander onderdeel.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoachColors.Muted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CoachColors.Card)
                            .padding(14.dp),
                    )
                }
            }
            items(drills, key = { it.id }) { drill ->
                DrillCard(drill) { onOpenDrill(drill) }
                Spacer(Modifier.height(8.dp))
            }
            item { Spacer(Modifier.height(16.dp)) }
        }

        openDrill?.let { drill -> DrillSheet(drill, onClose = { onOpenDrill(null) }) }
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(percent = 50))
            .background(CoachColors.Card)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Icon(CoachIcons.Search, contentDescription = null, tint = CoachColors.Muted, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = CoachColors.Muted)
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = CoachColors.Ink),
                cursorBrush = SolidColor(CoachColors.Pitch),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun DrillThumb() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(CoachColors.Pitch),
    ) {
        Icon(CoachIcons.Pitch, contentDescription = null, tint = CoachColors.Lime, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun DrillCard(drill: LibraryDrill, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CoachColors.Card)
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        DrillThumb()
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(drill.name, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp), color = CoachColors.Ink)
            Text(drill.details(), style = MaterialTheme.typography.labelSmall, color = CoachColors.Muted)
        }
    }
}

@Composable
private fun DrillSheet(drill: LibraryDrill, onClose: () -> Unit) {
    CoachBottomSheet(onDismiss = onClose) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DrillThumb()
            Spacer(Modifier.width(12.dp))
            Column {
                Text(drill.stat.label.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp), color = CoachColors.Pitch)
                Text(drill.name, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 22.sp, lineHeight = 26.sp), color = CoachColors.Ink)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(drill.summary, style = MaterialTheme.typography.bodyMedium, color = CoachColors.Muted)
        Spacer(Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Tag("${drill.minutes} min")
            Tag(drill.space.label)
            Tag("${drill.minPlayers}–${drill.maxPlayers} spelers")
            Tag("Vanaf ${drill.from.label}")
        }
        Spacer(Modifier.height(14.dp))
        Text("Hoe het werkt", style = MaterialTheme.typography.labelSmall, color = CoachColors.Muted)
        Spacer(Modifier.height(4.dp))
        Text(drill.howItWorks, style = MaterialTheme.typography.bodyMedium, color = CoachColors.Ink)
        Spacer(Modifier.height(20.dp))
        PillButton(text = "Sluiten", onClick = onClose)
    }
}

@Composable
private fun Tag(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = CoachColors.Ink,
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(CoachColors.Chip)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}
