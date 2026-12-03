package com.aifootballcoach.trainer.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.unit.dp
import com.aifootballcoach.trainer.data.Availability
import com.aifootballcoach.trainer.data.greetingFor
import com.aifootballcoach.trainer.data.longLabel
import com.aifootballcoach.trainer.data.now
import com.aifootballcoach.trainer.data.LibraryDrill
import com.aifootballcoach.trainer.data.SessionDraft
import com.aifootballcoach.trainer.data.TeamRepository
import com.aifootballcoach.trainer.data.ageGroup
import com.aifootballcoach.trainer.theme.CoachColors
import com.aifootballcoach.trainer.ui.account.AccountScreen
import com.aifootballcoach.trainer.ui.account.AccountSheet
import com.aifootballcoach.trainer.ui.brief.BriefFlow
import com.aifootballcoach.trainer.ui.drills.DrillFilter
import com.aifootballcoach.trainer.ui.drills.DrillsScreen
import com.aifootballcoach.trainer.ui.components.CoachBottomBar
import com.aifootballcoach.trainer.ui.components.Tab
import com.aifootballcoach.trainer.ui.player.PlayerFlow
import com.aifootballcoach.trainer.ui.session.SessionReviewFlow
import com.aifootballcoach.trainer.ui.sessions.SessionDetailScreen
import com.aifootballcoach.trainer.ui.sessions.SessionLists
import com.aifootballcoach.trainer.ui.sessions.SessionStatus
import com.aifootballcoach.trainer.ui.sessions.SessionsScreen
import com.aifootballcoach.trainer.ui.squad.SquadScreen

/** Height of the floating tab bar plus its bottom margin; content scrolls under it. */
private val BottomBarSpace = 60.dp + 12.dp + 16.dp

/** The signed-in app: tab content with the floating bottom bar on top. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MainShell(
    repository: TeamRepository,
    initialTab: Tab = Tab.Today,
    onDarkBackground: (Boolean) -> Unit = {},
) {
    var tab by remember { mutableStateOf(initialTab) }
    var openPlayerId by remember { mutableStateOf<String?>(null) }
    var briefOpen by remember { mutableStateOf(false) }
    var reviewOpen by remember { mutableStateOf(false) }
    var accountOpen by remember { mutableStateOf(false) }
    var accountSheet by remember { mutableStateOf<AccountSheet?>(null) }
    var drillsOpen by remember { mutableStateOf(false) }
    var drillFilter by remember { mutableStateOf(DrillFilter()) }
    var openDrill by remember { mutableStateOf<LibraryDrill?>(null) }
    var openSession by remember { mutableStateOf<SessionDraft?>(null) }
    val players = remember { repository.players() }
    // Read again each time the shell is shown, so new drill results show up after closing a player.
    val needsYou = repository.needsYou()

    val statusBar = WindowInsets.statusBars.asPaddingValues()
    val navBar = WindowInsets.navigationBars.asPaddingValues()
    val contentPadding = PaddingValues(
        top = statusBar.calculateTopPadding(),
        bottom = navBar.calculateBottomPadding() + BottomBarSpace,
    )

    if (briefOpen) {
        BriefFlow(
            repository = repository,
            onClose = { briefOpen = false },
            onDrafted = {
                briefOpen = false
                tab = Tab.Today
            },
            onDarkBackground = onDarkBackground,
        )
        return
    }

    val draft = repository.nextSessionDraft()
    if (reviewOpen && draft != null) {
        val closeReview = {
            onDarkBackground(false)
            reviewOpen = false
        }
        SessionReviewFlow(
            repository = repository,
            draft = draft,
            onClose = closeReview,
            onSent = closeReview,
            onDarkBackground = onDarkBackground,
        )
        return
    }

    if (accountOpen) {
        BackHandler { if (accountSheet != null) accountSheet = null else accountOpen = false }
        AccountScreen(
            teamName = repository.loadTeam().name,
            squadSize = players.size,
            openSheet = accountSheet,
            onOpenSheet = { accountSheet = it },
            onBack = { accountOpen = false },
        )
        return
    }

    openSession?.let { session ->
        BackHandler { openSession = null }
        SessionDetailScreen(session, onBack = { openSession = null })
        return
    }

    if (drillsOpen) {
        BackHandler { if (openDrill != null) openDrill = null else drillsOpen = false }
        DrillsScreen(
            ageGroup = repository.loadTeam().ageGroup,
            filter = drillFilter,
            onFilterChange = { drillFilter = it },
            openDrill = openDrill,
            onOpenDrill = { openDrill = it },
            onBack = { drillsOpen = false },
        )
        return
    }

    openPlayerId?.let { playerId ->
        PlayerFlow(repository, startPlayerId = playerId, onClose = { openPlayerId = null })
        return
    }

    Box(Modifier.fillMaxSize().background(CoachColors.Paper)) {
        when (tab) {
            Tab.Today -> TodayScreen(
                dateLabel = now().date.longLabel(),
                greeting = greetingFor(now().hour),
                draft = draft,
                stats = SquadStats(
                    available = players.count { it.availability == Availability.In },
                    squad = players.size,
                    needsAttention = needsYou.size,
                ),
                needsYou = needsYou,
                onReviewDraft = { reviewOpen = true },
                onOpenAttention = { openPlayerId = it.player.id },
                contentPadding = contentPadding,
                onOpenAccount = { accountOpen = true },
            )

            Tab.Squad -> SquadScreen(
                teamName = repository.loadTeam().name,
                players = players,
                overall = { repository.overall(it.id) },
                onOpenPlayer = { openPlayerId = it.id },
                contentPadding = contentPadding,
            )

            Tab.Assistant -> AssistantScreen(onNewSession = { briefOpen = true }, contentPadding = contentPadding)

            Tab.Sessions -> SessionsScreen(
                sessions = SessionLists.build(now().date, repository.loadTeam(), draft, repository.sentSessions()),
                squadSize = players.size,
                onNewSession = { briefOpen = true },
                onOpenUpcoming = { session ->
                    when (session.status) {
                        SessionStatus.Draft -> reviewOpen = true
                        SessionStatus.Empty -> briefOpen = true
                        SessionStatus.Sent -> openSession = session.session
                    }
                },
                contentPadding = contentPadding,
                onOpenDrills = { drillsOpen = true },
                onOpenPast = { openSession = it.session },
            )
        }

        CoachBottomBar(
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        )
    }
}
