<img src="screenshots/icon-512.png" width="96" alt="">

# Time

Alarms, timers, a stopwatch and a world clock, laid out like the phone's own Alarm app. For the [Mudita Kompakt](https://mudita.com/products/kompakt/) and other E Ink devices with Android 12 or later.

| | | | |
|---|---|---|---|
| ![Alarms](screenshots/1-alarms.png) | ![Ringing](screenshots/2-ringing.png) | ![Setting an alarm](screenshots/3-alarm.png) | ![Timers](screenshots/4-timers.png) |

## Features

- **Alarms:** as many as you like, with repeat days, names, sounds and skip the next one.
- **Snooze:** choose how long, right on the ringing screen.
- **Groups:** turn a set of alarms, such as Office or Home, on or off at once.
- **Timers and stopwatch:** several timers at once, and laps.
- **World clock:** the cities you choose, and how far ahead or behind.
- **Night clock:** a large sideways clock for the bedside.
- **Sleep noise:** a steady sound that fades out when you choose.
- **Missed alarms:** if one could not ring, it tells you which, when and why.

Everything it does, in detail: [the guide](docs/GUIDE.md).

## Good to know

- On the Kompakt, alarms can ring late or not at all unless Time is switched on in DuraSpeed and left unrestricted by battery saving. The first screen asks for each when needed.
- On Android 14 and later, also allow full screen when Time asks, or an alarm rings with only a notification.

## Install

Download [tokei.apk](https://github.com/wanderwildwood/tokei/releases/latest/download/tokei.apk) and open it on the phone. For updates, use [InkWell](https://github.com/kongeskog/inkwell) or [Obtainium](https://github.com/ImranR98/Obtainium).

## Privacy

It has no internet permission, and there is no account, no ads and no tracking. Glance can show your next alarm, and Sky can add the weather to a ringing alarm, only if you switch them on. The full list is in the [privacy policy](PRIVACY.md).

## Building

```
./gradlew assembleRelease
```

Without a signing key of your own in `signing/`, the APK comes out unsigned.

## Credits and license

Began as a fork of [Fossify Clock](https://github.com/FossifyOrg/Clock) (GPL-3.0), which gave the alarm and timer models and more. How the night clock tells which side is up on the Kompakt comes from [CompactClock](https://github.com/dvdaltizer/compactclock-for-kompakt) (MIT). The part that sets and rings alarms is from [Medicine](https://github.com/wanderwildwood/fukuyaku). Screens with Mudita's [MMD](https://github.com/mudita/MMD), icons from Material Symbols (Apache 2.0).

[GPL-3.0-only](LICENSE). Questions and ideas: [Discord](https://discord.gg/UMW8yJg7dQ).
