package com.wanderwildwood.tokei.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.wanderwildwood.tokei.MainActivity
import com.wanderwildwood.tokei.R
import com.wanderwildwood.tokei.Times
import com.wanderwildwood.tokei.data.Alarm
import com.wanderwildwood.tokei.data.Missed
import com.wanderwildwood.tokei.data.Ring
import com.wanderwildwood.tokei.data.Settings
import com.wanderwildwood.tokei.data.Store
import com.wanderwildwood.tokei.data.Why

/**
 * The notifications: one for what is ringing, which brings up the ringing screen over the lock
 * screen and has Snooze and Stop on it, and one listing what was missed.
 */
object Notifier {

    const val RINGING = "ringing"
    const val MISSED = "missed_light"

    /**
     * The ringing notification when the service could not be started (the system would not let
     * it, as when exact alarms are refused): this one makes the sound itself, the phone's alarm
     * sound over and over, so the alarm is never silent.
     */
    const val RINGING_SOUND = "ringing_sound"

    /** The same for an alarm or timer set to Silent with vibration: it buzzes, with no sound. */
    const val RINGING_BUZZ = "ringing_buzz"

    /** The same for an alarm or timer with a sound and vibration off: the sound, no buzz. */
    const val RINGING_SOUND_STILL = "ringing_sound_still"

    /** Silent, for the moment the service must show something before it finds nothing to ring. */
    private const val QUIET = "quiet"

    /** For a ring whose own screen is up over an app in use: the line in the shade, and no box on top. */
    const val RINGING_UNDER = "ringing_under"

    // A channel's settings are frozen once it exists, the light among them, so the one made
    // before the light was asked for moves to a new id (LightChannel). Not the ringing one:
    // an alarm that is ringing has the screen on.
    private const val MISSED_NO_LIGHT = "missed"
    const val RINGING_ID = 1
    private const val MISSED_ID = 2

    fun channels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(RINGING, context.getString(R.string.channel_ringing), NotificationManager.IMPORTANCE_HIGH).apply {
                description = context.getString(R.string.channel_ringing_about)
                // The service plays the sound and the vibration, on the alarm stream.
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(RINGING_SOUND, context.getString(R.string.channel_ringing_sound), NotificationManager.IMPORTANCE_HIGH).apply {
                description = context.getString(R.string.channel_ringing_sound_about)
                setSound(
                    android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM),
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(RINGING_SOUND_STILL, context.getString(R.string.channel_ringing_sound_still), NotificationManager.IMPORTANCE_HIGH).apply {
                description = context.getString(R.string.channel_ringing_sound_still_about)
                setSound(
                    android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM),
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(RINGING_BUZZ, context.getString(R.string.channel_ringing_buzz), NotificationManager.IMPORTANCE_HIGH).apply {
                description = context.getString(R.string.channel_ringing_buzz_about)
                setSound(null, null)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 600, 600)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(RINGING_UNDER, context.getString(R.string.channel_ringing_under), NotificationManager.IMPORTANCE_LOW).apply {
                description = context.getString(R.string.channel_ringing_under_about)
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(QUIET, context.getString(R.string.channel_quiet), NotificationManager.IMPORTANCE_MIN).apply {
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
            },
        )
        LightChannel.ensure(
            nm,
            MISSED_NO_LIGHT,
            NotificationChannel(MISSED, context.getString(R.string.channel_missed), NotificationManager.IMPORTANCE_DEFAULT),
        )
    }

    fun build(context: Context, r: Ring, channel: String = RINGING, more: (NotificationCompat.Builder) -> Unit = {}): Notification {
        channels(context)
        val store = Store.get(context)
        val title: String
        val text: String
        if (r.timer) {
            val t = store.timer(r.id)
            title = context.getString(R.string.ring_timer_done)
            text = t?.let { Engine.timerLabel(context, it) }.orEmpty()
        } else {
            val a = store.alarm(r.id)
            title = Times.time(context, r.due)
            text = a?.label?.ifBlank { null } ?: context.getString(R.string.alarm)
        }
        val b = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notify)
            .setContentTitle(title)
            .setContentText(text)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            // Not setSilent: it groups the notification so as to hold back its alert, which
            // stops the full-screen intent too. The channel has no sound of its own anyway.
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setContentIntent(screen(context))
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        // Under the ringing screen there is nothing left to bring up.
        if (channel != RINGING_UNDER) b.setFullScreenIntent(screen(context), true)
        if (r.timer) {
            b.addAction(0, context.getString(R.string.ring_add_minute), action(context, ActionReceiver.TIMER_ADD, r.id))
            b.addAction(0, context.getString(R.string.ring_stop), action(context, ActionReceiver.TIMER_STOP, r.id))
        } else {
            val n = Settings(context).snoozeMinutes
            b.addAction(0, context.getString(R.string.ring_snooze_for, Times.minutes(context, n)), action(context, ActionReceiver.SNOOZE, r.id))
            b.addAction(0, context.getString(R.string.ring_stop), action(context, ActionReceiver.DISMISS, r.id))
        }
        more(b)
        return b.build()
    }

    /**
     * Posts the ringing notification without the service, when the service could not be started.
     * It sounds on its own channel, over and over, and goes at the end of the ringing time like
     * the service's ringing; then the next catch-up writes it down as rung and not answered.
     * An alarm or timer set to Silent keeps to that: it only buzzes, or with vibration off, only
     * shows; one with a sound and vibration off sounds without a buzz, as the service would have it.
     */
    fun ringing(context: Context, r: Ring) {
        val settings = Settings(context)
        val store = Store.get(context)
        val (sound, vibrate) = if (r.timer) {
            store.timer(r.id)?.let { it.sound to it.vibrate } ?: ("" to true)
        } else {
            store.alarm(r.id)?.let { it.sound to it.vibrate } ?: ("" to true)
        }
        val channel = ringingChannel(sound, vibrate)
        val full = settings.ringMinutes * 60_000L
        val left = if (settings.ringSince > 0L) settings.ringSince + full - System.currentTimeMillis() else full
        val n = build(context, r, channel) {
            it.setTimeoutAfter(left.coerceIn(1_000L, full.coerceAtLeast(1_000L)))
            it.setDeleteIntent(ended(context))
        }
        // Insistent: the sound goes on until it is answered or the notification goes.
        n.flags = n.flags or Notification.FLAG_INSISTENT
        context.getSystemService(NotificationManager::class.java).notify(RINGING_ID, n)
    }

    /** The channel [ringing] uses, so it sounds and buzzes as the alarm or timer is set to. */
    fun ringingChannel(sound: String, vibrate: Boolean): String = when {
        sound != Alarm.SILENT && vibrate -> RINGING_SOUND
        sound != Alarm.SILENT -> RINGING_SOUND_STILL
        vibrate -> RINGING_BUZZ
        else -> RINGING
    }

    /** What the service shows for the moment before it stops, when there was nothing to ring. */
    fun placeholder(context: Context): Notification {
        channels(context)
        return NotificationCompat.Builder(context, QUIET)
            .setSmallIcon(R.drawable.ic_notify)
            .setContentTitle(context.getString(R.string.app_name))
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()
    }

    /**
     * Sent when the sounding notification times out, and set as a system alarm for the end of
     * the ringing time: catch up, and write it down.
     */
    fun ended(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        3,
        Intent(context, AlarmReceiver::class.java).setAction(AlarmReceiver.RING_ENDED),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    /** Whether the ringing notification is up: the service's, or the one that rings on its own. */
    fun ringingShown(context: Context): Boolean = runCatching {
        context.getSystemService(NotificationManager::class.java).activeNotifications.any { it.id == RINGING_ID }
    }.getOrDefault(false)

    fun cancelRinging(context: Context) {
        context.getSystemService(NotificationManager::class.java).cancel(RINGING_ID)
    }

    /** Says what was missed: the newest first, every one with its reason. */
    fun missed(context: Context, list: List<Missed>) {
        if (list.isEmpty()) return
        channels(context)
        val all = Store.get(context).missed()
        val lines = all.take(6).map { line(context, it) }
        val b = NotificationCompat.Builder(context, MISSED)
            .setSmallIcon(R.drawable.ic_notify)
            .setContentTitle(context.resources.getQuantityString(R.plurals.missed_title, all.size, all.size))
            .setContentText(lines.first())
            .setStyle(NotificationCompat.BigTextStyle().bigText(lines.joinToString("\n")))
            .setAutoCancel(true)
            .setContentIntent(Engine.show(context, MainActivity.TAB_ALARMS))
        context.getSystemService(NotificationManager::class.java).notify(MISSED_ID, b.build())
    }

    fun cancelMissed(context: Context) {
        context.getSystemService(NotificationManager::class.java).cancel(MISSED_ID)
    }

    /** "Missed 06:30, Wake up: the app was stopped". */
    fun line(context: Context, m: Missed): String {
        val what = if (m.timer) context.getString(R.string.missed_timer, m.label) else m.label.ifBlank { context.getString(R.string.alarm) }
        val why = context.getString(
            when (m.why) {
                Why.STOPPED -> R.string.why_stopped
                Why.PHONE_OFF -> R.string.why_phone_off
                Why.UNANSWERED -> R.string.why_unanswered
                Why.UNKNOWN -> R.string.why_unknown
            },
        )
        return context.getString(R.string.missed_line, Times.whenShort(context, m.due), what, why)
    }

    private fun action(context: Context, what: String, id: Long): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, ActionReceiver::class.java)
            .setAction(what)
            // Each one its own intent, so one never stands in for another.
            .setData(Uri.parse("tokei://ring/$id/$what"))
            .putExtra(ActionReceiver.EXTRA_ID, id),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun screen(context: Context): PendingIntent = PendingIntent.getActivity(
        context,
        RINGING_ID,
        RingActivity.intent(context),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
}
