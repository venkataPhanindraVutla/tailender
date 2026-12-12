package app.tailender.club

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.tailender.R
import app.tailender.ui.Screen
import app.tailender.ui.components.ButtonKind
import app.tailender.ui.components.Eyebrow
import app.tailender.ui.components.TButton
import app.tailender.ui.components.TCard
import app.tailender.ui.components.TRow
import app.tailender.ui.components.TTextButton
import app.tailender.ui.text
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color

@Composable
fun ClubScreen(model: ClubsModel, clubId: String, onBack: () -> Unit, onMembers: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(clubId) { if (clubId != PENDING_NEW && state.open?.club?.id != clubId) { model.close(); model.open(clubId) } }
    // Only show the club this route is for; once it has shown, losing it (the rider left) goes back.
    val mine = state.open?.takeIf { clubId == PENDING_NEW || it.club.id == clubId }
    var seen by remember { mutableStateOf(false) }
    LaunchedEffect(mine == null) { if (mine != null) seen = true else if (seen) onBack() }
    val open = mine ?: return
    val context = LocalContext.current
    var reviewing by remember { mutableStateOf(false) }
    var planTapped by remember { mutableStateOf(false) }
    val shareText = stringResource(R.string.club_share_text, open.club.name, open.club.code)
    Column {
        IconButton(onBack, Modifier.padding(start = 8.dp)) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back), tint = T.palette.text.color) }
        ClubContent(
            open,
            onReview = { reviewing = true },
            onPlan = { planTapped = true },
            onMembers = onMembers,
            onShare = {
                context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText), null))
            },
            onLeave = { model.leave(open.club.id) },
            planNote = if (planTapped) stringResource(R.string.rides_plan_soon) else null,
            message = state.message?.text(),
        )
    }
    if (reviewing) RequestsSheet(open.requests, onDecide = { id, approve -> model.review(id, approve) }, onDismiss = { reviewing = false })
}

/** DESIGN-SPEC §6 Clubs: ride ops only. Join requests are the only amber element; a rider sees no requests and no Plan a ride. */
@Composable
fun ClubContent(
    open: OpenClub,
    onReview: () -> Unit,
    onPlan: () -> Unit,
    onMembers: () -> Unit,
    onShare: () -> Unit,
    onLeave: () -> Unit,
    planNote: String? = null,
    message: String? = null,
) {
    val p = T.palette
    Screen(open.club.name) {
        Text(
            pluralStringResource(R.plurals.riders_count, open.memberCount, open.memberCount) + " · " + stringResource(R.string.club_your_role, roleName(open.myRole)),
            style = T.type.body, color = p.textSecondary.color,
        )

        if (open.isLeadOrCoLead && open.requests.isNotEmpty()) {
            val shape = RoundedCornerShape(20.dp)
            Row(
                Modifier.fillMaxWidth().background(p.signalSoft.color, shape).border(1.dp, p.signal.color, shape).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(pluralStringResource(R.plurals.join_requests, open.requests.size, open.requests.size), style = T.type.row, color = p.signalText.color, modifier = Modifier.weight(1f))
                TButton(stringResource(R.string.club_review), onReview, Modifier.width(120.dp), kind = ButtonKind.SIGNAL)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Eyebrow(stringResource(R.string.club_upcoming))
            TCard { Text(stringResource(R.string.club_no_rides), style = T.type.body, color = p.textSecondary.color) }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Eyebrow(stringResource(R.string.club_roles))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf(Role.lead to R.plurals.role_lead_count, Role.co_lead to R.plurals.role_co_lead_count, Role.sweep to R.plurals.role_sweep_count, Role.marshal to R.plurals.role_marshal_count)
                    .forEach { (role, res) ->
                        val n = open.roleCounts[role] ?: 0
                        Text(pluralStringResource(res, n, n), style = T.type.body)
                    }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Eyebrow(stringResource(R.string.club_members), Modifier.weight(1f))
                TTextButton(stringResource(R.string.club_all_members, open.memberCount), onMembers)
            }
            TCard { open.members.take(5).forEach { TRow(it.displayName, roleName(it.role)) } }
        }

        TCard {
            Eyebrow(stringResource(R.string.club_code))
            Text(open.club.code, style = T.type.code)
            TButton(stringResource(R.string.club_share_code), onShare, kind = ButtonKind.GHOST)
        }

        message?.let { Text(it, style = T.type.caption, color = p.textSecondary.color) }
        if (open.isLeadOrCoLead) {
            TButton(stringResource(R.string.club_plan_ride), onPlan)
            planNote?.let { Text(it, style = T.type.caption, color = p.textSecondary.color) }
        }
        TTextButton(stringResource(R.string.club_leave), onLeave, color = p.danger.color)
    }
}
