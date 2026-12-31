package com.wanderwildwood.tokei.alarm

import com.wanderwildwood.tokei.ui.DarkSelection
import com.wanderwildwood.tokei.ui.helperStyle
import com.wanderwildwood.tokei.ui.houseTypography
import com.wanderwildwood.tokei.ui.smallBodyStyle
import android.content.Context
import android.app.KeyguardManager
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings as AndroidSettings
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.mmd.ThemeMMD
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.text.TextMMD
import com.wanderwildwood.tokei.R
import com.wanderwildwood.tokei.Times
import com.wanderwildwood.tokei.data.Plan
import com.wanderwildwood.tokei.data.Ring
import com.wanderwildwood.tokei.data.Settings
import com.wanderwildwood.tokei.data.Store
import com.wanderwildwood.tokei.ui.monochrome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.wanderwildwood.tokei.ui.ArmedScope

/**
 * The ringing screen, over the lock screen, laid out as the stock Alarm app's: the time large,
 * the name under it, a round Snooze in the middle and Stop at the foot. Snooze is for the length
 * set in Settings, with no other lengths to choose from here. A timer has a minute more
 * where Snooze is. When more than one thing rings, the newest is shown, and the next after it.
 */
class RingActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            ThemeMMD(colorScheme = monochrome, typography = houseTypography) { DarkSelection {
                ArmedScope {
                    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxSize()) {
                        Ringing(onDone = ::finish)
                    }
                }
            } }
        }
    }

    override fun onResume() {
        super.onResume()
        seen = true
    }

    companion object {
        /** Whether this screen has come up since [show] last asked for it. */
        @Volatile
        var seen = false
            private set

        /**
         * Whether [show] will bring this screen up over an app in use, so the notification need
         * not come down as a box on top of it. It takes the permission behind the switch in
         * Settings. Not in a call: the box leaves the call's own buttons in reach.
         */
        fun fillsWhileInUse(context: Context): Boolean =
            AndroidSettings.canDrawOverlays(context) &&
                context.getSystemService(PowerManager::class.java).isInteractive &&
                !context.getSystemService(KeyguardManager::class.java).isKeyguardLocked &&
                !inCall(context)

        private fun inCall(context: Context): Boolean =
            context.getSystemService(AudioManager::class.java).mode != AudioManager.MODE_NORMAL

        fun intent(context: Context): Intent = Intent(context, RingActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)

        /**
         * Brings the screen up straight away. With the phone locked or asleep the notification's
         * full-screen intent does it anyway; this is for a phone in use, where Android shows only a
         * notification at the top unless the switch in Settings is on.
         */
        fun show(context: Context) {
            seen = false
            if (inCall(context)) return
            try {
                context.startActivity(intent(context))
            } catch (e: Exception) {
                Log.w("tokei", "ringing screen not started directly: ${e.message}")
            }
        }
    }
}

@Composable
private fun Ringing(onDone: () -> Unit) {
    val context = LocalContext.current
    val version by Store.version.collectAsState()
    val settings = remember { Settings(context) }
    val ringing = remember(version) { settings.ringing }
    val top = ringing.lastOrNull()
    LaunchedEffect(top == null) { if (top == null) onDone() }
    // Back does not answer an alarm: it leaves it ringing, with this screen up.
    BackHandler { }
    if (top == null) return

    Column(
        Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (top.timer) TimerTop(top) else AlarmTop(top)
        Spacer(Modifier.weight(1f))
        if (top.timer) {
            BigRound(stringResource(R.string.ring_add_minute), null) {
                Engine.timerAction(context, top.id) { t, now -> Plan.addMinute(t, now) }
            }
        } else {
            val n = settings.snoozeMinutes
            BigRound(stringResource(R.string.ring_snooze), Times.minutes(context, n)) { Engine.snooze(context, top.id, n) }
        }
        Spacer(Modifier.weight(1f))
        val soundFailed by Ringer.soundFailed.collectAsState()
        if (soundFailed) {
            TextMMD(
                text = stringResource(R.string.ring_sound_failed),
                style = helperStyle(),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
        }
        if (ringing.size > 1) {
            TextMMD(
                text = context.resources.getQuantityString(R.plurals.ring_more, ringing.size - 1, ringing.size - 1),
                style = helperStyle(),
            )
            Spacer(Modifier.height(8.dp))
        }
        ButtonMMD(
            onClick = {
                if (top.timer) Engine.stopTimer(context, top.id) else Engine.dismiss(context, top.id)
            },
            modifier = Modifier.width(220.dp).height(64.dp),
        ) {
            TextMMD(text = stringResource(R.string.ring_stop), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

/** Snooze lengths offered in Settings, in minutes. */
val SNOOZES = listOf(5, 10, 15, 30, 60)

/** The range a snooze length of one's own, set under Other… in Settings, may take. */
const val SNOOZE_MIN = 1
const val SNOOZE_MAX = 120

@Composable
private fun AlarmTop(r: Ring) {
    val context = LocalContext.current
    val alarm = remember(r) { Store.get(context).alarm(r.id) }
    val (time, ampm) = Times.split(context, r.due)
    Spacer(Modifier.height(24.dp))
    BigTime(time, ampm)
    TextMMD(
        text = alarm?.label?.ifBlank { null } ?: stringResource(R.string.alarm),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
    )
    val weather = rememberSkyLine(r)
    if (weather != null) {
        Spacer(Modifier.height(12.dp))
        TextMMD(
            text = weather,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Sky's line of weather for the ringing screen, when the setting is on and Sky is installed;
 * null otherwise, and until it comes. Sky is asked to bring its forecast up to date first, which
 * it does at most once a half hour and waits up to twenty seconds for.
 */
@Composable
private fun rememberSkyLine(ring: Ring): String? {
    val context = LocalContext.current
    var line by remember(ring) { mutableStateOf<String?>(null) }
    LaunchedEffect(ring) {
        if (!Settings(context).skyOnRing) return@LaunchedEffect
        line = withContext(Dispatchers.IO) { skyLine(context) }
    }
    return line
}

private fun skyLine(context: Context): String? = try {
    val resolver = context.contentResolver
    resolver.call(SKY, "refresh", null, null)
    resolver.query(Uri.withAppendedPath(SKY, "line"), null, null, null, null)?.use { c ->
        if (!c.moveToFirst()) {
            Log.i("tokei", "Sky had no weather line to give")
            return null
        }
        val lead = c.getString(c.getColumnIndexOrThrow("lead")).orEmpty()
        val text = c.getString(c.getColumnIndexOrThrow("text")).orEmpty().trim()
        // One line on the ringing screen, however much another app hands back.
        listOf(lead, text).filter { it.isNotEmpty() }.joinToString(" · ").take(200).ifEmpty { null }
    }
} catch (e: Exception) {
    // Sky not installed, or too old to answer: no line.
    Log.i("tokei", "no weather line from Sky: ${e.javaClass.simpleName}")
    null
}

private val SKY: Uri = Uri.parse("content://com.wanderwildwood.soramoyo.alarm")

@Composable
private fun TimerTop(r: Ring) {
    val context = LocalContext.current
    val timer = remember(r) { Store.get(context).timer(r.id) }
    Spacer(Modifier.height(24.dp))
    TextMMD(text = stringResource(R.string.ring_timer_done), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    TextMMD(
        text = timer?.let { Engine.timerLabel(context, it) }.orEmpty(),
        style = MaterialTheme.typography.titleLarge,
        textAlign = TextAlign.Center,
    )
}

/** The time as the stock Alarm app draws it on this screen: large figures, AM or PM small at the top right. */
@Composable
fun BigTime(time: String, ampm: String, size: Int = 80) {
    Row(verticalAlignment = Alignment.Top) {
        TextMMD(text = time, fontSize = size.sp, lineHeight = (size * 1.1).sp, fontWeight = FontWeight.Normal)
        if (ampm.isNotEmpty()) {
            TextMMD(text = ampm, fontSize = (size * 0.3).sp, modifier = Modifier.padding(top = (size * 0.12).dp))
        }
    }
}

/** The round button in the middle of the ringing screen. */
@Composable
private fun BigRound(title: String, sub: String?, onClick: () -> Unit) {
    Box(
        Modifier
            .size(190.dp)
            .border(BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TextMMD(text = title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (sub != null) TextMMD(text = sub, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
