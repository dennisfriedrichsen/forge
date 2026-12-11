# forge-gui-desktop: Swing client

Main class `forge.view.Main`. Run it with `tools/run-dev.sh desktop [args]`, which builds this
checkout and passes the `--add-opens` flags the packaged launchers use; startup crashes without them.
`puzzle /abs/path.pzl` opens straight into a puzzle (format: `forge-gui/res/puzzle/*.pzl`).

## Layout

- `screens/` (`home`, `match`, `deckeditor`, `workshop`, `bazaar`): screens are split into a view
  (`V*`, e.g. `VHomeUI`) and a controller (`C*`, e.g. `CHomeUI`). Follow that split.
- `toolbox/`: Forge's Swing widgets (`FButton`, `FLabel`, …) and `FSkin` for skinned colours, fonts
  and images. Use these rather than raw Swing components so skins and scaling work.
- `itemmanager/`, `deckchooser/`: card and deck lists shared across screens.
- Shared behaviour belongs in `forge-gui` so mobile gets it too; keep only Swing-specific code here.
- New UI should follow `docs/Development/UI-Guidelines.md`. User-facing strings go through
  `Localizer` (see `forge-gui/CLAUDE.md`).

## Tests

Almost every test in the project lives in `src/test` here (TestNG), engine and AI tests included:

- `forge/ai/`: AI tests, base class `AITest`; `forge/ai/simulation/` uses `SimulationTest`.
- `forge/gamesimulationtests/`: engine behaviour and Comprehensive Rules tests.
- `forge/gui/card/CardScriptLinterTest`: card-script linter.

Surefire sets `user.home` to `target/test-home`, so tests don't touch your real Forge profile.
Some tests open Swing windows (CI runs them under Xvfb).

## macOS app

```bash
mvn -B -U -pl forge-gui-desktop -am -P osx package -DskipTests
```

Fork releases (DMG, version tag shown in **Help → About Forge**) are built by `tools/release.sh`;
see `tools/RELEASING.md`.
