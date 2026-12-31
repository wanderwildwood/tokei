package com.wanderwildwood.tokei.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.text.TextMMD
import com.wanderwildwood.tokei.R
import com.wanderwildwood.tokei.Times
import com.wanderwildwood.tokei.data.Settings
import com.wanderwildwood.tokei.noise.NoiseService
import com.wanderwildwood.tokei.noise.Preset

/** The minutes the sleep noise can be set to; 0 plays until stopped. */
private val LENGTHS = listOf(30, 60, 120, 0)

/**
 * Sleep noise: the sound's name large with when it stops under it, the sounds, the lengths, and
 * one button to start and stop it. Nothing on the page moves while it plays; the line under the
 * name says when it will end, not how long is left. The long note is behind "How it plays".
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoiseScreen() {
    val context = LocalContext.current
    val settings = remember { Settings(context) }
    val state by NoiseService.current.collectAsState()
    var preset by remember { mutableStateOf(Preset.of(settings.noisePreset)) }
    var minutes by remember { mutableIntStateOf(settings.noiseMinutes) }
    var how by rememberSaveable { mutableStateOf(false) }

    // Changing a choice while it plays starts it again on the new one.
    fun again() {
        if (state.playing) NoiseService.start(context, preset, minutes)
    }

    PagedColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 12.dp)) {
        item(key = "name") {
            Column(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                TextMMD(
                    text = stringResource(NoiseService.presetName(preset)),
                    style = MaterialTheme.typography.displayLarge,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.narrowToFit().semantics { heading() },
                )
                val line = when {
                    state.playing && state.endsAt > 0L -> stringResource(R.string.noise_ends_at, Times.time(context, state.endsAt))
                    state.playing || minutes == 0 -> stringResource(R.string.noise_until_stopped)
                    else -> stringResource(R.string.noise_stops_after, lengthName(minutes))
                }
                TextMMD(text = line, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
        item(key = "sound") {
            val group = stringResource(R.string.noise_sound)
            Row(Modifier.fillMaxWidth().selectableGroup().semantics { contentDescription = group }) {
                for (p in Preset.values()) {
                    Choice(stringResource(NoiseService.presetName(p)), preset == p, Modifier.weight(1f), fill = true) {
                        preset = p
                        settings.noisePreset = p.key
                        again()
                    }
                }
            }
        }
        item(key = "length") {
            val group = stringResource(R.string.noise_length)
            // The four stand in one row; with large text they go on to a second.
            FlowRow(
                Modifier.fillMaxWidth().padding(top = 8.dp).selectableGroup().semantics { contentDescription = group },
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                for (m in LENGTHS) {
                    val short = if (m == 30) stringResource(R.string.noise_len_30_short) else lengthName(m)
                    Choice(short, minutes == m, description = lengthName(m)) {
                        minutes = m
                        settings.noiseMinutes = m
                        again()
                    }
                }
            }
        }
        item(key = "go") {
            ButtonMMD(
                onClick = { if (state.playing) NoiseService.stop(context) else NoiseService.start(context, preset, minutes) },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp).heightIn(min = 56.dp),
            ) {
                TextMMD(
                    text = stringResource(if (state.playing) R.string.noise_stop else R.string.noise_start),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        item(key = "how") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button) { how = true },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextMMD(text = stringResource(R.string.noise_how), style = MaterialTheme.typography.bodyMedium)
                Icon(Icons.Chevron, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
            }
        }
    }

    if (how) HowDialog(onDismiss = { how = false })
}

/** One of a row of words: the chosen one is white on black. */
@Composable
private fun Choice(
    text: String,
    chosen: Boolean,
    modifier: Modifier = Modifier,
    fill: Boolean = false,
    description: String? = null,
    onClick: () -> Unit,
) {
    val ink = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .widthIn(min = 48.dp)
            .selectable(selected = chosen, role = Role.RadioButton, onClick = onClick)
            .semantics { if (description != null) contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        TextMMD(
            text = text,
            style = helperStyle(),
            fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal,
            color = if (chosen) MaterialTheme.colorScheme.surface else ink,
            textAlign = TextAlign.Center,
            modifier = (if (fill) Modifier.fillMaxWidth().padding(horizontal = 4.dp) else Modifier)
                .then(if (chosen) Modifier.background(ink, RoundedCornerShape(6.dp)) else Modifier)
                .padding(horizontal = 4.dp, vertical = 8.dp),
        )
    }
}

/** What the noise is and how it behaves; paged when large text or a sideways phone needs it. */
@Composable
private fun HowDialog(onDismiss: () -> Unit) {
    // A sentence to a row, so a page never cuts one.
    val lines = listOf(stringResource(R.string.noise_idle)) +
        stringResource(R.string.noise_note).split(Regex("(?<=[.]) +"))
    EInkDialog(onDismiss = onDismiss) {
        TextMMD(
            text = stringResource(R.string.noise_how),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(8.dp))
        ShortOrPaged(
            modifier = Modifier.weight(1f, fill = false),
            rows = lines.map { line -> { TextMMD(text = line, style = helperStyle(), modifier = Modifier.padding(bottom = 6.dp)) } },
        )
        Spacer(Modifier.height(8.dp))
        DialogButton(stringResource(R.string.close), onClick = onDismiss)
    }
}

@Composable
private fun lengthName(m: Int): String = when (m) {
    0 -> stringResource(R.string.noise_len_stopped)
    30 -> stringResource(R.string.noise_len_30)
    60 -> stringResource(R.string.noise_len_60)
    else -> stringResource(R.string.noise_len_120)
}
