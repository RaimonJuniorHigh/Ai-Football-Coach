package com.aifootballcoach.trainer.ui.account

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aifootballcoach.trainer.data.AgeGroup
import com.aifootballcoach.trainer.theme.CoachColors
import com.aifootballcoach.trainer.ui.components.CoachBottomSheet
import com.aifootballcoach.trainer.ui.components.CoachIcons
import com.aifootballcoach.trainer.ui.components.PillButton

/** The info sheets that open from the privacy card. */
enum class AccountSheet { AssistantData, HandOver, DeleteData }

/**
 * Design screen 23 — "Account & privacy".
 * There's no real sign-in yet (the app signs in anonymously), so there's no name and no sign-out button.
 * Handing over the team and deleting its data need a function in the database first; for now the sheets explain what will happen.
 */
@Composable
fun AccountScreen(
    teamName: String,
    ageGroup: AgeGroup? = AgeGroup.fromTeamName(teamName),
    squadSize: Int,
    openSheet: AccountSheet?,
    onOpenSheet: (AccountSheet?) -> Unit,
    onBack: () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(CoachColors.Paper)) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(56.dp).clip(CircleShape).background(CoachColors.Chip),
                ) {
                    Icon(CoachIcons.Person, contentDescription = null, tint = CoachColors.Muted, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Trainer", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 22.sp, lineHeight = 26.sp), color = CoachColors.Ink)
                    Text("Hoofdtrainer · $teamName", style = MaterialTheme.typography.labelSmall, color = CoachColors.Muted)
                }
            }

            Spacer(Modifier.height(20.dp))
            Card {
                ValueRow("Rol", "Hoofdtrainer")
                HorizontalDivider(color = CoachColors.Paper)
                ValueRow("Team", "$teamName · $squadSize spelers")
                HorizontalDivider(color = CoachColors.Paper)
                ValueRow("Leeftijdscategorie", ageGroup?.label ?: "Niet gekozen")
                HorizontalDivider(color = CoachColors.Paper)
                ValueRow("Meldingen", "Komt later")
                HorizontalDivider(color = CoachColors.Paper)
                ValueRow("Taal", "Nederlands")
            }

            Spacer(Modifier.height(20.dp))
            Text("Privacy", style = MaterialTheme.typography.labelSmall, color = CoachColors.Muted, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
            Card {
                LinkRow("Wat de assistent ziet") { onOpenSheet(AccountSheet.AssistantData) }
                HorizontalDivider(color = CoachColors.Paper)
                LinkRow("Team overdragen aan een andere trainer") { onOpenSheet(AccountSheet.HandOver) }
                HorizontalDivider(color = CoachColors.Paper)
                LinkRow("Teamgegevens verwijderen", color = CoachColors.Alert) { onOpenSheet(AccountSheet.DeleteData) }
            }
            Spacer(Modifier.height(24.dp))
        }

        when (openSheet) {
            AccountSheet.AssistantData -> InfoSheet(
                title = "Wat de assistent ziet",
                onClose = { onOpenSheet(null) },
            ) {
                Paragraph("Om een training voor te stellen gebruikt de assistent alleen:")
                Bullet("wie er bij de training is")
                Bullet("de stats per onderdeel (1–20) van je selectie")
                Bullet("de focus, ruimte en intensiteit die jij kiest")
                Spacer(Modifier.height(8.dp))
                Paragraph("De app vraagt geen adres, telefoonnummer, geboortedatum of medische gegevens van spelers. Er gaat niks naar spelers zonder dat jij het goedkeurt.")
            }

            AccountSheet.HandOver -> InfoSheet(
                title = "Team overdragen",
                onClose = { onOpenSheet(null) },
            ) {
                Paragraph("Stop je als trainer, dan geef je het team met alle spelers en stats door aan je opvolger. Jij hebt daarna geen toegang meer.")
                Spacer(Modifier.height(8.dp))
                NotYet()
            }

            AccountSheet.DeleteData -> InfoSheet(
                title = "Teamgegevens verwijderen",
                onClose = { onOpenSheet(null) },
            ) {
                Paragraph("Hiermee verdwijnen het team, alle spelers, hun stats en de trainingen voorgoed. Dat kan niet ongedaan worden gemaakt.")
                Spacer(Modifier.height(8.dp))
                NotYet()
            }

            null -> Unit
        }
    }
}

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CoachColors.Card),
        content = content,
    )
}

@Composable
private fun ValueRow(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = CoachColors.Ink, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.labelSmall, color = CoachColors.Muted)
    }
}

@Composable
private fun LinkRow(label: String, color: Color = CoachColors.Ink, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = color, modifier = Modifier.weight(1f))
        Icon(CoachIcons.ChevronRight, contentDescription = null, tint = CoachColors.Muted, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun InfoSheet(title: String, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    CoachBottomSheet(onDismiss = onClose) {
        Text(title, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 22.sp, lineHeight = 26.sp), color = CoachColors.Ink)
        Spacer(Modifier.height(12.dp))
        content()
        Spacer(Modifier.height(20.dp))
        PillButton(text = "Sluiten", onClick = onClose)
    }
}

@Composable
private fun Paragraph(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = CoachColors.Ink)
}

@Composable
private fun Bullet(text: String) {
    Row(Modifier.padding(start = 4.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(CoachColors.Pitch))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = CoachColors.Ink)
    }
}

@Composable
private fun NotYet() {
    Text(
        "Dit kan nog niet in de app. Het komt samen met inloggen met een eigen account.",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = CoachColors.Muted,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CoachColors.Chip)
            .padding(12.dp),
    )
}
