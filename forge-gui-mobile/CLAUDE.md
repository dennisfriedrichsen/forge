# forge-gui-mobile: libGDX client

The mobile UI, shared by Android (`forge-gui-android`), iOS (`forge-gui-ios`) and the desktop dev
launcher (`forge-gui-mobile-dev`, main class `forge.app.Main`). Run it through the dev launcher to
try a change without a device: `tools/run-dev.sh mobile`.

## Layout

- `Forge.java`: app entry and screen navigation. `GuiMobile` implements `IGuiBase`.
- `screens/`: screens extend `FScreen`; the match screen is driven by `screens/match/MatchController`.
- `toolbox/`: the mobile widgets (`FButton`, `FLabel`, `FOptionPane`, …).
- `assets/`: `FSkin`, fonts, images. `Graphics` wraps libGDX drawing.
- `itemmanager/`, `deck/`, `card/`: card and deck lists and card rendering.
- `adventure/`: Adventure mode, which has its own `CLAUDE.md`.
- Tests: a handful under `test/`.

## Conventions

- Shared behaviour belongs in `forge-gui`; keep only libGDX-specific code here.
- Everything here ships to Android and iOS: stick to Java APIs both support (see the root `CLAUDE.md`).
- Screens must work on small phones and tablets in both orientations, and with touch only (no hover,
  no right-click, no keyboard shortcuts as the only way to do something).
- User-facing strings go through `Localizer` (see `forge-gui/CLAUDE.md`).

## Android

`forge-gui-android` is a thin backend (launcher plus a few patched libGDX classes). It needs the
Android SDK (Build-tools 35, API 35); Proguard is bundled under `forge-gui-android/tools`. Build and
debugging notes: `docs/Development/Android-Builds.md`, `docs/Development/Android-Debugging.md`.
