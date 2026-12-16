<p align="center">
  <img src="doc/asset/logo.png" width="160" height="160" alt="Hannibomb Logo">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Rust-000000?style=for-the-badge&logo=rust&logoColor=white" alt="Rust">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white&labelColor=222" alt="Kotlin">
  <img src="https://img.shields.io/badge/Android-13%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=222" alt="Android 13+">
  <a href="https://hannibomb.pages.dev"><img src="https://img.shields.io/badge/Docs-hannibomb-FFB2B9?style=for-the-badge&logo=cloudflarepages&logoColor=black&labelColor=222" alt="Documentation"></a>
  <a href="https://github.com/Hanninie23/hannibomb/releases"><img src="https://img.shields.io/github/v/release/Hanninie23/hannibomb?label=Release&style=for-the-badge&logo=github&logoColor=white&labelColor=222" alt="Latest Release"></a>
  <a href="https://github.com/Hanninie23/hannibomb/releases"><img src="https://img.shields.io/github/downloads/Hanninie23/hannibomb/total?label=Downloads&style=for-the-badge&logo=github&logoColor=white&labelColor=222" alt="Total Downloads"></a>
  <a href="https://ko-fi.com/P6I12C1POZ"><img src="https://img.shields.io/badge/Ko--fi-Support-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white&labelColor=222" alt="Support on Ko-fi"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/GPLv3-white?style=for-the-badge&logo=gnu&logoColor=white&label=License&labelColor=222" alt="License"></a>
</p>

## About Hannibomb
Yet another Android performance module. Looks familiar at first glance, though it handles things a bit differently once a game is running.

Documentation is available at [hannibomb.pages.dev](https://hannibomb.pages.dev).

> [!NOTE]
> This module is an experimental project for rooted devices. Features and tuning behaviors may change between releases.

## Features
- System daemon for runtime tuning and profile management
- Per-game profiles for target FPS, refresh rates, and automated Do Not Disturb
- Telemetry and session recording for FPS, temperature, and battery metrics
- Compose manager app with an optional floating HUD overlay
- `hannibombctl` CLI for terminal monitoring and profile switching

Keep an eye on the next few updates; something interesting is on the way.

## Screenshots
Screen captures and short notes for each app screen are in [App Screenshots](doc/screenshots.md).

## Build from Termux with GitHub Actions

See [BUILD_WITH_TERMUX.md](BUILD_WITH_TERMUX.md) for the one-command Termux setup. It creates a fresh GitHub source repository, pushes the source, dispatches `.github/workflows/build.yml`, and downloads the build artifact.

## Documentation
- [App Screenshots](doc/screenshots.md)
- [hannibombctl CLI Reference](doc/hannibombctl.md)
- [Installation Guide](https://hannibomb.pages.dev/getting-started/installation/)
- [Configuration and Profiles](https://hannibomb.pages.dev/getting-started/configuration/)
- [Telemetry API](https://hannibomb.pages.dev/reference/stats-api/)
- [Architecture Overview](https://hannibomb.pages.dev/architecture/overview/)

## Resources
- [Releases](https://github.com/Hanninie23/hannibomb/releases)
- [Issue Tracker](https://github.com/Hanninie23/hannibomb/issues)

## Support
Star the repository on GitHub or buy a coffee on [Ko-fi](https://ko-fi.com/P6I12C1POZ).

## License
Hannibomb is open-source software licensed under [GPLv3](LICENSE).


## Hannibomb Toolkit

The Manager includes an optional Toolkit tab:

- **Color Enhancer** — runtime SurfaceFlinger color-factor control based on the method documented by Ayunda Risu Color Enhancer. Support depends on the ROM; the neutral value is `1.0`.
- **Network Toolkit** — kernel-reported TCP congestion algorithms, Private DNS provider selection with a saved original setting for restore, and a basic connection test.

Network settings are capability-checked and changes are not forced on unsupported devices. TCP congestion selection is runtime-only and may be reapplied by Hannibomb at startup. The broader PingPimp VPN merge, firewall, IRQ and NIC controls are not part of this integration. See [third-party notices](THIRD_PARTY_NOTICES.md) for upstream credits and licenses.
