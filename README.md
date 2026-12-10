# Ampy

[简体中文](./README.zh.md) | [繁體中文](./README.zh-Hant.md) | English

Ampy is a lightweight battery info app for Android 7.0+ (API 24+). It is tuned for Xiaomi / Redmi / POCO phones and works on other devices too. It is a fork of [PlusPlusBattery](https://github.com/dijia1124/PlusPlusBattery) by Runhui Zhou.

## Features

- **Live battery readings**: level, status, power, temperature, health, cycle count, voltage and current, with a live power and temperature chart. Current is positive while charging and negative while discharging.
- **Battery monitor**: show chosen readings in the notification bar or in a floating window. You pick which readings appear.
- **Cycle count history**: log the cycle count daily (automatically or by hand) and export it to CSV.
- **Logcat battery data** (experimental): read battery data that some ROMs print to logcat. Parsers exist for Xiaomi, OnePlus / OPPO / realme and Motorola, plus a generic fallback. With Root mode on it reads logcat through su.
- **Root mode** (optional): shows every value the kernel reports under `/sys/class/power_supply`, for any device:
  - real battery health from full-charge capacity versus design capacity, plus cycle count and the battery chip's own health figure where available
  - readable units (V, mA, mAh, °C, hours) with the raw value underneath
  - values that changed since the last refresh are highlighted
  - search across all values, and share the full dump as text
- **HyperOS-style UI** with a floating liquid-glass tab bar and a neutral grey theme in light and dark.

## Device support

| Device | Support |
| --- | --- |
| Xiaomi / Redmi / POCO | Main target. Dedicated logcat parser and hardened monitor notification. |
| OnePlus / OPPO / realme | Original PlusPlusBattery logcat parsing kept. |
| Other Android devices | Standard readings everywhere; root mode and the fallback parser where the kernel or ROM exposes data. |

What root mode and logcat show depends on the kernel and ROM.

## Download

Get the signed APK from [GitHub Releases](https://github.com/zenin1504/Ampy/releases). The `-R` in the version name means the build includes the Rust native core. F-Droid submission is pending.

## Setup tips

1. Install the APK and open Ampy.
2. (Optional) Turn on **Root mode** in Settings and grant root when asked.
3. (Optional) For a reliable monitor notification, turn off battery optimization for Ampy. On HyperOS / MIUI also allow **Autostart**; on ColorOS allow **Auto-launch**.

## Building

Requirements: JDK 17, Android SDK (platform 37), NDK 27.2.12479018, Rust (version pinned in `rust/rust-toolchain.toml`) and [cargo-ndk](https://github.com/bbqsrc/cargo-ndk).

```sh
./gradlew assembleDebug        # builds the Rust libraries and the APK
./gradlew testDebugUnitTest    # app unit tests
(cd rust && cargo test --locked)
```

The Rust core lives in `rust/` (see `rust/README.md`). If the native libraries fail to load, Ampy falls back to its Kotlin code paths.

## Credits

- [PlusPlusBattery](https://github.com/dijia1124/PlusPlusBattery) by Runhui Zhou and contributors, which Ampy is based on.
- [@shminer](https://github.com/shminer) for kernel sources and FCC / SOH insights in the original project.
- Material Icons by Google, see `THIRD_PARTY_NOTICES.md`.

## License

MIT. See `LICENSE`.
