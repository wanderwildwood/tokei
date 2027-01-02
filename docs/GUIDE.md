# 時計 tokei — Time

Alarms, timers, a stopwatch and a world clock for the
[Mudita Kompakt](https://mudita.com/products/kompakt/), laid out like the phone's own Alarm app
and built with Mudita's [MMD](https://github.com/mudita/MMD) design system. It installs on any
Android 12 device.

*Tokei* is 時計 — a clock, the plain word for one.

| | |
|---|---|
| ![The alarms, in groups](../screenshots/1-alarms.png) | ![An alarm ringing over the lock screen, with the weather from Sky under it](../screenshots/2-ringing.png) |
| ![Setting an alarm](../screenshots/3-alarm.png) | ![Two timers running](../screenshots/4-timers.png) |
| ![The stopwatch with laps](../screenshots/5-stopwatch.png) | ![The world clock](../screenshots/6-world.png) |
| ![Alarms in two groups, Home and Office](../screenshots/7-groups.png) | ![What a group's name offers: skip the next one, or rename the group](../screenshots/8-group.png) |
| ![Noise for sleep, with when it stops](../screenshots/9-noise.png) | ![The night clock, turned sideways](../screenshots/10-night-clock.png) |

## What it does

- **Alarms, as many as you like.** Each has its time, the days it repeats on (or once), a name,
  a sound and vibration, and a switch. The time is typed on the number keys, or stepped with the
  arrows, to the minute.
- **Snooze for as long as you choose, on the ringing screen.** The round Snooze button puts it
  off for the length set in Settings (10 minutes to start with, or any length from 1 minute to
  2 hours under Other); under it, 5, 15 and 30 minutes and 1 hour each snooze for that long at
  a press.
- **Rings until it is answered**, on the alarm volume, so a phone set to silent still rings. If
  nobody answers it stops after 10 minutes (5, 15 or 30 can be chosen, or 1) and is listed as
  missed. It can start quiet and grow to full volume over a minute.
- **The sound** is the phone's own alarm sound, any of its other alarm sounds, a sound file of
  your own, or none, to vibrate only. Vibration is on or off for each alarm.
- **Skip the next one** of a repeating alarm, for a day off, without switching it off.
- **Groups of alarms**, such as Office and Home. Any alarm can be put in a group from its
  settings, by typing a name or picking one already in use. The Alarm tab lists a group's alarms
  together under its name, with one switch that turns all of them on or off: on means every one
  on again. Pressing the name offers **Skip the next one** for each of the group's repeating
  alarms, and a new name for the group. Changing over from office days to days at home is two
  presses.
- **Timers that ring.** As many as you like, each kept with its length and name to start again,
  and several can run at once. When one reaches zero it rings like an alarm, with the screen off
  or the phone locked, until it is stopped or given a minute more.
- **A stopwatch** with laps. It keeps counting with the app closed.
- **A world clock** for the cities you choose, each with its day and how far ahead or behind.
- **Noise for sleep.** The Noise tab plays a steady sound made as it plays, Soft, Deep or Fan,
  for 30 minutes, an hour, two hours, or until you stop it. It fades out at the end, plays at the
  media volume (the volume keys change it while Time is open) and keeps going with the screen off.
- **A night clock.** The moon in the top bar turns the screen sideways and shows the day and the
  time as large as it fits, for a bedside table. It turns to
  whichever side the phone stands on, so the cable can come out either way. Three words along the foot are its
  buttons: Backlight steps through as the phone has it, low and off; Black or White names the
  page and a press turns it to the other; Noise turns the sleep noise on and off. The screen stays on while it is open and is drawn again once a minute.
- **Never misses an alarm without saying so.** If an alarm or a timer could not ring — the app
  was stopped, the phone was off — the first screen and a notification say which one, when, and
  why, as far as the phone can tell: "10:53, Stopped: the app was stopped, so it could not ring".

## Ringing on time on a Kompakt

On the Kompakt forum, alarms that rang minutes late or not at all after a night asleep were
mended by two settings. Time's first screen asks for each, only while it is needed:

- **DuraSpeed** shuts apps down a few minutes after the screen goes dark, and an app shut down
  that way has its alarms canceled. Press **Open DuraSpeed**, tap **Open** there, switch Time
  on, then press **It's switched on**. If DuraSpeed stops the app again, the step comes back.
- **Battery saving** can hold an app back, so an alarm rings minutes late. Press **Allow** and
  let Time run without restriction.

On Android 14 and later (KompaktOS, for one), an app installed from a file is not allowed to fill
the screen until it is told it may, and an alarm then rings with only a notification. Time asks
for this too: press **Allow full screen** and turn the switch on. The DuraSpeed step shows only
on a phone that has DuraSpeed.

Alarms are set as the system's alarm clock, the kind that wakes the phone at the exact minute
whatever it is saving power for; the phone's alarm icon and Mudita's home screen show the next
one. They are set again after a restart, after the app is updated, and when the clock or the
time zone changes: 06:30 stays 06:30 local time after a flight. On the night the clocks go
forward a time that does not exist rings when the clock comes back; on the night they go back,
a time that happens twice rings once.

While you are using the phone, Android shows a ringing alarm or timer as a small box at the top.
To have it fill the screen then too, switch on **Full screen while you use the phone** in Settings
and allow Time on the page that opens.

During a call an alarm rings quietly and vibrates. On a phone in use it stays a box at the top, so
the call's own buttons are never covered.

## Using it in place of the stock clock

Time answers what Android's own clock answers, so most ways of reaching "the clock" can be
pointed at it. What it can and cannot take over, as found on a Kompakt (MuditaOS with Mudita
Launcher 1.5.0, inkOS 0.6):

| Where | What it opens now | Can Time take it? | How |
|---|---|---|---|
| Mudita's home screen, tapping the time | The stock Alarm app (`com.mudita.alarm`), by name | No | The launcher opens that one app and no other. Hiding the stock app makes the tap do nothing; it does not open Time. |
| Mudita's home screen, the next-alarm line | Whatever alarm is set next, from the system | Already does | Time's alarms show there; a snoozed one shows as snoozed. |
| inkOS, tapping the clock | An app picked in inkOS, or else whatever Android uses to show alarms | Yes | In inkOS settings, set the clock tap to open Time. Left unset, Android asks which app to use, unless one was chosen with **Always** before: pick Time, then **Always**. |
| The status bar's alarm icon and the next alarm on the lock screen | The app that set the alarm | Already does | Time's alarms open Time. |
| Other apps setting an alarm or a timer ("set an alarm for 6:30") | Android's clock (`com.android.deskclock`) until another app answers | Yes | The first time, Android asks which app: pick Time, then **Always**. |
| Glance | The app that wrote the line | Yes | Turn on **Next alarm on the lock screen** in Time's settings, and Time in Glance. |
| Katapult | Nothing: its clock is for reading | — | — |

Both stock clocks can stay installed. Hiding them (from a computer, with
`adb shell pm disable-user --user 0 com.mudita.alarm`, and the same for `com.android.deskclock`;
`pm enable` brings them back) stops their alarms from ringing too, so move any alarms over
first. With the stock Alarm app hidden, the time on Mudita's home screen no longer opens
anything.

## For other apps

Time answers the standard `android.provider.AlarmClock` actions: `SET_ALARM` (hour, minutes,
message, days, ringtone, vibrate, skip UI), `SHOW_ALARMS`, `SNOOZE_ALARM`, `DISMISS_ALARM`,
`SET_TIMER` (length, message, skip UI), `SHOW_TIMERS` and `DISMISS_TIMER`; and the stopwatch
and clock actions Android's own clock takes by name (`com.android.deskclock.action.SHOW_STOPWATCH`,
`START_STOPWATCH`, `PAUSE_STOPWATCH`, `LAP_STOPWATCH`, `RESET_STOPWATCH`, `SHOW_TIMERS`,
`SHOW_CLOCK`). Those that change anything need the `com.android.alarm.permission.SET_ALARM`
permission, as with Android's clock.

## With the other apps

- **Glance** ([hitome](https://github.com/wanderwildwood/hitome)) can show the next alarm, and
  any timer running, on the lock screen, once **Settings → Next alarm on the lock screen** is on.
- **Sky** ([soramoyo](https://github.com/wanderwildwood/soramoyo)) can put one line of weather
  under a ringing alarm (the temperature, the sky, and the day's high and low), once **Settings →
  Weather when an alarm rings** is on. Sky fetches it; Time only reads the line.

## What it does not do

- **Nothing leaves the phone.** The app has no internet permission. (Sky, if asked for its line,
  fetches the forecast itself, as it does when opened.)
- **No widgets, no bedtime tracking, no alarms by the month.** Not in this version.

## Building

```
./gradlew assembleDebug
```

A release build needs a keystore at `signing/signing.keystore` with a matching
`signing/signing.properties`. There is no fallback key in this repository: without one, a
release build comes out unsigned rather than wrongly signed.

## Getting it, and keeping it

Download <https://github.com/wanderwildwood/tokei/releases/latest/download/tokei.apk>
and sideload it. That address always points at the newest release, and every release
publishes a `.sha256` beside the APK if you would rather check than trust.

For updates without doing this by hand, add this repository to
[Obtainium](https://github.com/ImranR98/Obtainium):

    https://github.com/wanderwildwood/tokei

Questions, ideas, or just saying hello: the wander the dev Discord, <https://discord.gg/UMW8yJg7dQ>

## Privacy

Privacy: what the app stores and what it sends is set out in [PRIVACY.md](../PRIVACY.md).

## License

GPL-3.0-only. See [LICENSE](../LICENSE).

Copyright (C) 2026 wander wildwood

This program is free software: you can redistribute it and/or modify it under the terms of the
GNU General Public License as published by the Free Software Foundation, version 3.

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See
the GNU General Public License for more details.

You should have received a copy of the GNU General Public License along with this program. If
not, see <https://www.gnu.org/licenses/>.

Icons are from Material Symbols, Apache 2.0.

## Where it comes from

Time began as a fork of [Fossify Clock](https://github.com/FossifyOrg/Clock) (GPL-3.0), and its
history is kept in this repository. From it come the alarm and timer models, the arithmetic of
repeat days, the stopwatch's laps, the list of world-clock cities, and the way the ringing sound
loops on the alarm volume. Its screens and its shared library were replaced: the screens are
Mudita's MMD, laid out after the Kompakt's own Alarm app, and the part that sets alarms and
rings them is the one from [Medicine](https://github.com/wanderwildwood/fukuyaku), which keeps
a record of anything that did not ring.
