package com.wanderwildwood.tokei.ui

import android.provider.Settings as AndroidSettings
import android.net.Uri
import android.content.Intent
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.mudita.mmd.components.text.TextMMD
import com.wanderwildwood.tokei.R
import com.wanderwildwood.tokei.Times
import com.wanderwildwood.tokei.alarm.SNOOZES
import com.wanderwildwood.tokei.alarm.SNOOZE_MAX
import com.wanderwildwood.tokei.alarm.SNOOZE_MIN
import com.wanderwildwood.tokei.data.Settings
import com.wanderwildwood.tokei.glance.GlanceProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit, onAbout: () -> Unit) {
    val context = LocalContext.current
    val s = remember { Settings(context) }
    var v by remember { mutableIntStateOf(0) }
    var check by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) {
        check++
        onPauseOrDispose { }
    }
    val problems = rememberProblems(check) { check++ }
    var pickSnooze by remember { mutableStateOf(false) }
    var pickRing by remember { mutableStateOf(false) }
    BackHandler { onBack() }

    // Read again after every change; [v] is only here to make that happen.
    val snooze = remember(v) { s.snoozeMinutes }
    val ring = remember(v) { s.ringMinutes }
    val rise = remember(v) { s.rise }
    val glance = remember(v) { s.onLockScreen }
    val sky = remember(v) { s.skyOnRing }
    // A row for another app shows only while that app is here, or while it is still switched on,
    // so it can be switched off. Looked at again on every return to this screen.
    val glanceHere = remember(check) { installed(context, GlanceProvider.READER) }
    val fill = remember(check, v) { AndroidSettings.canDrawOverlays(context) }
    val canAskToFill = remember { fillPage(context).resolveActivity(context.packageManager) != null }
    val skyHere = remember(check) { installed(context, SKY_PACKAGE) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBarMMD(
                title = { TextMMD(text = stringResource(R.string.settings_title)) },
                navigationIcon = { BarButton(Icons.Back, stringResource(R.string.cd_back), onBack) },
                actions = { BarButton(Icons.Info, stringResource(R.string.cd_about), onAbout) },
            )
        },
    ) { padding ->
        PagedColumn(modifier = Modifier.padding(padding).fillMaxSize(), contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 12.dp)) {
            item { Spacer(Modifier.height(8.dp)) }
            problems.forEachIndexed { i, p -> item(key = "problem:$i") { ProblemCard(p) } }

            item(key = "snooze") {
                OpenRow(stringResource(R.string.settings_snooze), Times.minutes(context, snooze)) { pickSnooze = true }
            }
            item(key = "ring") {
                OpenRow(stringResource(R.string.settings_ring_for), Times.minutes(context, ring)) { pickRing = true }
            }
            item(key = "rise") {
                SwitchRow(stringResource(R.string.settings_rise), rise, note = stringResource(R.string.settings_rise_note)) {
                    s.rise = it
                    v++
                }
            }
            if (canAskToFill) item(key = "fill") {
                SwitchRow(stringResource(R.string.settings_fill), fill, note = stringResource(R.string.settings_fill_note)) {
                    // The switch is Android's own: it opens the page where it is turned on or off.
                    runCatching { context.startActivity(fillPage(context)) }
                    v++
                }
            }
            if (DarkMode.ownSwitch(context)) item(key = "dark") {
                SwitchRow(stringResource(R.string.settings_dark), DarkMode.on) {
                    DarkMode.set(context, it)
                }
            }
            if (glanceHere || glance) item(key = "glance") {
                SwitchRow(stringResource(R.string.settings_glance), glance, note = stringResource(R.string.settings_glance_note)) {
                    s.onLockScreen = it
                    GlanceProvider.changed(context)
                    v++
                }
            }
            if (skyHere || sky) item(key = "sky") {
                SwitchRow(stringResource(R.string.settings_sky), sky, note = stringResource(R.string.settings_sky_note)) {
                    s.skyOnRing = it
                    v++
                }
            }
        }
    }

    if (pickSnooze) {
        SnoozeDialog(
            chosen = snooze,
            onPick = {
                s.snoozeMinutes = it
                v++
            },
            onDismiss = { pickSnooze = false },
        )
    }
    if (pickRing) {
        OptionsDialog(
            title = stringResource(R.string.settings_ring_for),
            options = listOf(1, 5, 10, 15, 30).map { it to Times.minutes(context, it) },
            chosen = ring,
            note = stringResource(R.string.settings_ring_for_note),
            onPick = {
                s.ringMinutes = it
                v++
            },
            onDismiss = { pickRing = false },
        )
    }
}

private const val SKY_PACKAGE = "com.wanderwildwood.soramoyo"

/** Whether [pkg] is installed with a launcher entry; the package is listed in the manifest's <queries>. */
private fun installed(context: android.content.Context, pkg: String): Boolean =
    context.packageManager.getLaunchIntentForPackage(pkg) != null

/**
 * The snooze lengths, and Other… at the foot for any length from 1 minute to 2 hours, typed or
 * stepped in one box. A length set that way is listed in its place among the others, as chosen.
 */
@Composable
private fun SnoozeDialog(chosen: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var other by remember { mutableStateOf(false) }
    var typed by remember { mutableIntStateOf(chosen.coerceIn(SNOOZE_MIN, SNOOZE_MAX)) }
    EInkDialog(onDismiss = onDismiss) {
        TextMMD(text = stringResource(R.string.settings_snooze), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        if (other) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                NumberBox(
                    typed, SNOOZE_MIN, SNOOZE_MAX, context.getString(R.string.cd_minutes), { typed = it },
                    width = 120, show = { it.toString() }, figures = 3,
                )
            }
            TextMMD(
                text = context.getString(R.string.unit_minutes),
                style = helperStyle(),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            TextMMD(
                text = stringResource(R.string.settings_snooze_other_note),
                style = helperStyle(),
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
            )
            DialogButtons(onCancel = { other = false }, onOk = {
                onPick(typed.coerceIn(SNOOZE_MIN, SNOOZE_MAX))
                onDismiss()
            })
        } else {
            for (m in (SNOOZES + chosen).distinct().sorted()) {
                ChoiceRow(Times.minutes(context, m), m == chosen) {
                    onPick(m)
                    onDismiss()
                }
            }
            ChoiceRow(stringResource(R.string.settings_snooze_other), false) { other = true }
        }
    }
}

/** Android's page for "Display over other apps", which lets the ringing screen up over an app in use. */
private fun fillPage(context: Context) =
    Intent(AndroidSettings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName))
