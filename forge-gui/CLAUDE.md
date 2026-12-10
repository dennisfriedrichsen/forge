# forge-gui: shared GUI logic

Code used by both the desktop and mobile clients: game modes (`gamemodes/`: quest, limited,
gauntlet, puzzle, conquest, net play…), player controllers, preferences and the interfaces each
client implements. Must not depend on Swing or libGDX.

- `gui/interfaces/IGuiBase` and `IGuiGame` are what each client implements; reach the current client
  through `GuiBase.getInterface()`.
- Preferences: `localinstance/properties/ForgePreferences.java` (add the enum entry with its default).
- User-facing text: add a key to `res/languages/en-US.properties` and read it with
  `Localizer.getInstance().getMessage("lblKey")`. Don't hard-code strings. Other languages may lag
  behind en-US; adding the English key is enough.

This code ships to Android and iOS; see the root `CLAUDE.md` on Java APIs.

## res/: game data

No `CLAUDE.md` inside `res/`: that folder is copied into every release.

| Folder | Contents |
|---|---|
| `cardsfolder/` | One script per card, by first letter (`l/lightning_bolt.txt`); `upcoming/` for unreleased sets |
| `tokenscripts/` | Token definitions |
| `editions/` | Set files: card lists, collector numbers, booster contents |
| `ai/` | AI profiles (`*.ai`) |
| `languages/` | UI strings (`en-US.properties`) and card-name translations |
| `adventure/` | Adventure mode data; see `forge-gui-mobile/src/forge/adventure/CLAUDE.md` |
| `formats/`, `blockdata/`, `quest/`, `conquest/`, `puzzle/`, `skins/`, … | Mode-specific data |

### Card scripts

- Syntax: `docs/Card-scripting-API/`. Start from a similar card in a recent set; older scripts may use
  outdated forms.
- Run the linter (`CardScriptLinter`, in `gui/card/`) on what you changed before opening a PR (details in
  `docs/Development/Card-Script-Linting.md`):

  ```bash
  mvn -pl forge-gui-desktop -am test "-Dtest=CardScriptLinterTest#checkCards" "-Dsurefire.failIfNoSpecifiedTests=false" "-Dcardscript.path=forge-gui/res/cardsfolder/l/lightning_bolt.txt"
  ```

- Check the card in a game (Developer Mode lets you put it in hand or on the battlefield).
- No new Java tests for a script-only change.
- If a script needs a new engine parameter or effect, that's an engine change: see
  `forge-game/CLAUDE.md`, and give the AI a way to use it.
