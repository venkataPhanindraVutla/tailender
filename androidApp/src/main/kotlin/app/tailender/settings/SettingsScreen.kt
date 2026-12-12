package app.tailender.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.tailender.R
import app.tailender.theme.ThemeSetting
import app.tailender.ui.Screen
import app.tailender.ui.components.Eyebrow
import app.tailender.ui.components.InfoSheet
import app.tailender.ui.components.Segmented
import app.tailender.ui.components.TCard
import app.tailender.ui.components.TChip
import app.tailender.ui.components.TRow
import app.tailender.ui.components.TSwitchRow
import app.tailender.ui.components.TTextButton
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color

@Composable
fun SettingsContent(
    settings: Settings,
    pastRidesVisibleTo: String,
    onVisibility: (String) -> Unit,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    onRiskTests: (() -> Unit)?,
) {
    val p = T.palette
    val theme by settings.themeSetting.collectAsStateWithLifecycle()
    val glance by settings.glanceMode.collectAsStateWithLifecycle()
    val voice by settings.voiceInEarphones.collectAsStateWithLifecycle()
    val language by settings.voiceLanguage.collectAsStateWithLifecycle()
    var comingSoon by remember { mutableStateOf<Int?>(null) }

    Screen(stringResource(R.string.settings_title), action = {
        IconButton(onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back), tint = p.text.color) }
    }) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Eyebrow(stringResource(R.string.settings_riding))
            TCard {
                Text(stringResource(R.string.settings_theme), style = T.type.row)
                val themes = listOf(ThemeSetting.AUTOMATIC, ThemeSetting.DAY, ThemeSetting.NIGHT)
                Segmented(
                    listOf(stringResource(R.string.theme_automatic), stringResource(R.string.theme_day), stringResource(R.string.theme_night)),
                    themes.indexOf(theme), { settings.setThemeSetting(themes[it]) },
                )
                Text(stringResource(R.string.theme_automatic_detail), style = T.type.caption, color = p.textSecondary.color)
                TSwitchRow(stringResource(R.string.settings_glance), glance, settings::setGlanceMode, stringResource(R.string.settings_glance_detail))
                TSwitchRow(stringResource(R.string.settings_voice), voice, settings::setVoiceInEarphones)
                Text(stringResource(R.string.settings_voice_language), style = T.type.row)
                val languages = listOf("en", "hi")
                Segmented(listOf("English", "हिन्दी"), languages.indexOf(language).coerceAtLeast(0), { settings.setVoiceLanguage(languages[it]) })
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Eyebrow(stringResource(R.string.settings_privacy))
            TCard {
                // Location sharing is a fact, never a switch (DESIGN-SPEC §6).
                TRow(stringResource(R.string.settings_location), stringResource(R.string.settings_location_detail), leading = {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = p.textMuted.color, modifier = Modifier.size(20.dp))
                })
                Text(stringResource(R.string.settings_past_rides), style = T.type.row)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("club" to R.string.visibility_club, "riders" to R.string.visibility_riders, "only_me" to R.string.visibility_only_me).forEach { (v, label) ->
                        TChip(stringResource(label), pastRidesVisibleTo == v, { onVisibility(v) })
                    }
                }
                TRow(stringResource(R.string.settings_download), onClick = { comingSoon = R.string.settings_download })
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            TTextButton(stringResource(R.string.sign_out), onSignOut)
            if (onRiskTests != null) TTextButton(stringResource(R.string.risk_tests), onRiskTests, color = p.textSecondary.color)
        }
        TTextButton(stringResource(R.string.delete_account), { comingSoon = R.string.delete_account }, color = p.danger.color)
    }
    comingSoon?.let { InfoSheet(stringResource(it), stringResource(R.string.coming_before_launch), onDismiss = { comingSoon = null }) }
}
