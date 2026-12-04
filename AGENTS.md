# AGENTS.md

Guidance for AI coding agents working on the **ArkPets** repository.

## Project Overview

**ArkPets** is an Arknights desktop pets application.
It renders Spine models as interactive desktop pets, managed by a JavaFX GUI launcher.

- **Language**: Java 17, built with Gradle (use the bundled wrapper `gradlew`)
- **Operating System**: cross-platform — Windows, macOS, and Linux (X11/Wayland); see `docs/Platforms.md` for the feature support matrix
- **Localization**: user-facing strings and docs are written in Simplified Chinese

### Tech Stack

| Concern          | Library                                                                                          |
|------------------|--------------------------------------------------------------------------------------------------|
| Rendering        | Forked libGDX (`com.amilego.gdx`) 1.14 on LWJGL 3.3, always via ANGLE (GLES emulation) + Spine runtime 3.8 |
| Launcher GUI     | JavaFX 17 + JFoenix 9                                                                            |
| Window control   | JNA 5.12 (User32/X11/Wayland/Quartz bindings) and dbus-java (KWin/Mutter RPC on Wayland)          |
| JSON             | fastjson2                                                                                        |
| Logging          | reload4j via custom `Logger`                                                                     |
| Error reporting  | Sentry                                                                                           |
| CJK text search  | TiniPinyin + OpenCC4j (pinyin and traditional/simplified conversion for model search)            |

## Module Layout

Two Gradle modules (see `settings.gradle`), root package `cn.harryh.arkpets`:

```
core/     Pet runtime (libGDX app) and shared code, depended on by desktop
desktop/  Launcher (JavaFX app), main entry classes
assets/   Shared resources (desktop's resources directory points here)
docs/     User-facing docs, localized under en/ and zh_CN/ (plus the cross-platform matrix `Platforms.md`)
docs/scripts/  Packaging scripts referenced by dist tasks (Inno Setup .iss, macPackage.sh, appImagePackage.sh)
```

> **Docs layout**:
> `docs/en/` holds the English docs and `docs/zh_CN/` holds the Chinese docs.
> The root `README.md` is the Chinese README, and `docs/zh_CN/README.md` is a symlink to it.
> The changelog lives at `docs/zh_CN/CHANGELOG.md` and is not localized.

> **Non-standard source layout**:
> sources live directly in `src/` (i.e. `core/src/cn/harryh/...`), NOT in `src/main/java`.
> This is configured via `sourceSets` in each `build.gradle`; most dependency declarations live in the root `build.gradle`. There are currently no test sources in either module.

### Key Packages

> Here we use "P" to show packages under `cn.harryh.arkpets`, "C" to show classes under `cn.harryh.arkpets`.

**`/core`**:

| Package         | Responsibility                                                       |
|-----------------|----------------------------------------------------------------------|
| P `animations`  | Behavior state machine, animation clips, stochastic animation matrix |
| P `render`      | Custom shaders (ANGLE/GLES-compatible), post-process render passes, dynamic orthographic camera |
| P `platform`    | Cross-platform window control: `WindowSystem` (auto-detected per OS/desktop) selecting `HWndCtrl`/`HWndCtrlFactory` backends (User32, X11, KWin, Mutter, Quartz, Null) |
| P `natives`     | JNA bindings to native APIs (X11, Wayland, macOS CoreGraphics/HIServices, Windows TaskbarList) |
| P `rpc`         | DBus interfaces for KWin/Mutter (Wayland window control and plugin loading) |
| P `concurrent`  | Launcher & pet IPC: `SocketServer`, `SocketClient`, `ProcessPool`    |
| P `telemetry`   | Opt-in telemetry with a WAL design, see `docs/zh_CN/Telemetry.md`    |
| P `tray`        | System tray integration (`HostTray`, `MemberTrayProxy`/`MemberTrayImpl`, `TrayPopup`) |
| P `assets`      | Model metadata and search: `ModelItem`, `ModelsDataset`, `SkeletonLoader` |
| P `transitions` | Easing/transition helpers for smooth movement                        |
| P `utils`       | Shared utilities incl. `Logger`, `ArgPending` (CLI parsing), `Monitor` |
| C `ArkPets`     | The libGDX `ApplicationListener` for a single pet                    |
| C `ArkChar`     | The pet character entity rendering a Spine skeleton                  |
| C `ArkConfig`   | Config model persisted to `ArkPetsConfig.json`                       |
| C `Const`       | Global constants, paths, config file names, OS flags (`isMac`, `isLinux`) |

**`/desktop`**:

| Package               | Responsibility                                         |
|-----------------------|--------------------------------------------------------|
| `controllers`         | JavaFX UI page modules and dialogs (incl. `Titlebar`, force a style with `--ui-style`) |
| `guitasks`            | Background GUI tasks (downloads, unzip, update checks) |
| `guitasks/envchecker` | Platform environment checks (X11 compositor, KWin/GNOME plugin, accessibility) |
| `network`             | HTTP layer, update APIs, CDN integration               |
| `startup`             | Boot startup abstraction: `WindowsStartupConfig`, `XDGStartupConfig`, `LaunchdStartupConfig`, `NullStartupConfig` |
| `natives`             | Startup-related JNA bindings (`IShellLink`, `IPersistFile`) and `MacUIHelper` |
| `utils/markdown`      | CommonMark to JavaFX FXML rendering for announcements  |

### Process Architecture

`BootstrapLauncher` (the single main class, `desktop/.../BootstrapLauncher.java`) dispatches on CLI flags:
without `--direct-start` it boots the JavaFX launcher (`ArkHomeFX`);
with `--direct-start` it boots the libGDX pet app (`ArkPets`) directly.
The JavaFX launcher starts pets either embedded
or as separate processes via the socket-based IPC in `core/.../concurrent`
(spawned with `ProcessPool.submit(BootstrapLauncher.class, ...)`).
Notable CLI flags: `--config`, `--ui-style`, `--glfw-lib`, `--load-lib`, plus log-level flags.
CLI options are documented in `docs/zh_CN/CmdLine.md` (English version at `docs/en/CmdLine.md`).
Platform quirks: macOS boots with an async GLFW library and a Swing/AWT bootstrap (no `XstartOnFirstThread`); Linux disables libdecor.

## Building

```shell
# Run the launcher GUI
gradlew desktop:run
# Run with debugger attached
gradlew desktop:debug
# Compile check
# This is the fastest way to verify changes
gradlew desktop:classes
# Distribution artifacts: jar, zip, plus the installer matching the current OS
# - exe on Windows (requires Inno Setup on PATH)
# - dmg on macOS (requires create-dmg)
# - AppImage on Linux (requires linuxdeploy + appimagetool)
# Output goes into desktop/build/dist/
gradlew desktop:distAll
```

The build CI is available at `.github/workflows/build.yml`:
a matrix of Windows, macOS, and Ubuntu runners each builds the platform artifacts
(Gradle 8.14.3, Liberica JDK 17, `SENTRY_DSN` injected as a Gradle property).
To cross-build for another OS, set `forceJavaFXPlatform` / `forceLWJGLPlatform` in `gradle.properties`.

## Conventions

### Practices

- **Encoding**: UTF-8 is enforced on all Java compilation tasks. Do not rely on platform default charset.
- **Logging**: use `cn.harryh.arkpets.utils.Logger` (`Logger.debug/info/warn/error`), never `System.out`.
- **Config**: new settings need a field in `ArkConfig` (with `@JSONField(defaultValue = ...)` and a `@since` tag), a default in `assets/ArkPetsConfigDefault.json`, and a UI control in `desktop/.../controllers/SettingsModule` if user-facing.

### Comments

- **Copyright header**: every `.java` file starts with a custom copyright block; keep it when creating files.
- **Comments and Javadoc**: written in English. Javadoc sentences use third-person singular verbs (e.g. "Gets the..."), matching existing style.

### VCS

- **Commit messages**: conventional commits style written in English.
- **Changelog**: `docs/zh_CN/CHANGELOG.md` uses a custom table format. When asked to update the changelog, follow the skill at `.agents/skills/update-changelog/SKILL.md`.
