package com.wanderwildwood.tokei.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.divider.HorizontalDividerMMD
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.mudita.mmd.components.text.TextMMD
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.wanderwildwood.tokei.MainActivity
import com.wanderwildwood.tokei.NightActivity
import com.wanderwildwood.tokei.R

/** An alarm or a timer being made rather than changed. */
const val NEW = 0L

/**
 * The whole app: the stock Alarm app's list, with three more parts beside it under MMD's tabs
 * (timers, the stopwatch, the world clock, sleep noise), and a page that opens over them to make or change an
 * alarm or a timer, to add a city, or for the settings.
 */
@Composable
fun ClockApp(opening: MainActivity.Opening?, onOpened: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var alarm by rememberSaveable { mutableStateOf<Long?>(null) }
    var alarmPreset by rememberSaveable { mutableStateOf<Pair<Int, Int>?>(null) }
    var timer by rememberSaveable { mutableStateOf<Long?>(null) }
    var addCity by rememberSaveable { mutableStateOf(false) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var about by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(opening) {
        val o = opening ?: return@LaunchedEffect
        alarm = null
        timer = null
        addCity = false
        settings = false
        tab = o.tab.coerceIn(0, 4)
        if (o.newAlarm) {
            alarmPreset = if (o.hour >= 0) o.hour.coerceAtMost(23) to o.minute.coerceIn(0, 59) else null
            alarm = NEW
        }
        onOpened()
    }

    val a = alarm
    val t = timer
    when {
        a != null -> AlarmEditScreen(id = a, preset = alarmPreset, onDone = {
            alarm = null
            alarmPreset = null
        })
        t != null -> TimerEditScreen(id = t, onDone = { timer = null })
        addCity -> CityPicker(onDone = { addCity = false })
        settings -> {
            SettingsScreen(onBack = { settings = false }, onAbout = { about = true })
            if (about) AboutDialog(onDismiss = { about = false })
        }
        else -> {
            BackHandler(enabled = tab != 0) { tab = 0 }
            Main(
                tab = tab,
                onTab = { tab = it },
                onAlarm = { alarm = it },
                onTimer = { timer = it },
                onAddCity = { addCity = true },
                onSettings = { settings = true },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Main(
    tab: Int,
    onTab: (Int) -> Unit,
    onAlarm: (Long) -> Unit,
    onTimer: (Long) -> Unit,
    onAddCity: () -> Unit,
    onSettings: () -> Unit,
) {
    val context = LocalContext.current
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBarMMD(
                title = { TextMMD(text = stringResource(R.string.app_name)) },
                actions = {
                    // The + for the list on screen sits up here rather than floating at its foot,
                    // so no page of the list gives up a row's height to keep clear of it.
                    when (tab) {
                        0 -> BarButton(Icons.Add, stringResource(R.string.alarm_create)) { onAlarm(NEW) }
                        1 -> BarButton(Icons.Add, stringResource(R.string.timer_create)) { onTimer(NEW) }
                        3 -> BarButton(Icons.Add, stringResource(R.string.world_add), onAddCity)
                    }
                    // The night clock is its own sideways screen; back from it lands here again.
                    BarButton(Icons.Moon, stringResource(R.string.cd_night_clock)) {
                        context.startActivity(Intent(context, NightActivity::class.java))
                    }
                    BarButton(Icons.Settings, stringResource(R.string.cd_settings), onSettings)
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            // Five names fill the row at the phone's normal text size; larger, they broke mid-word.
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1f))) {
                StoneTabs(listOf(R.string.tab_alarms, R.string.tab_timers, R.string.tab_stopwatch, R.string.tab_world, R.string.tab_noise).map { stringResource(it) }, tab, onTab)
            }
            Box(Modifier.weight(1f)) {
                when (tab) {
                    0 -> AlarmsScreen(onEdit = onAlarm)
                    1 -> TimersScreen(onEdit = onTimer)
                    2 -> StopwatchScreen()
                    4 -> NoiseScreen()
                    else -> WorldScreen(onAdd = onAddCity)
                }
            }
        }
    }
}

