# Forge (dennisfriedrichsen fork)

Forge is a Java implementation of Magic: The Gathering with a desktop client (Swing) and mobile
clients (libGDX: Android, iOS and a desktop dev launcher). Maven multi-module, Java 17.

Folders below have their own `CLAUDE.md` with module-specific notes; read them when working there.
Contributor rules, including the section on AI coding agents and on tests, apply to every change:

@CONTRIBUTING.md

## Modules

Dependencies flow one way: `forge-core` → `forge-game` → `forge-ai` → `forge-gui` → platform clients.
Never import a later module from an earlier one (the engine knows nothing about the GUI).

| Module | What it is |
|---|---|
| `forge-core` | Card database, card/deck data, shared utilities (`Localizer`, collections) |
| `forge-game` | Rules engine |
| `forge-ai` | Computer opponent |
| `forge-gui` | GUI logic shared by desktop and mobile; `res/` holds card scripts, editions, translations and other data |
| `forge-gui-desktop` | Swing client; also where almost all tests live |
| `forge-gui-mobile` | libGDX client shared by Android, iOS and `forge-gui-mobile-dev`; includes Adventure mode |
| `forge-gui-mobile-dev` | Runs the mobile client on the desktop (LWJGL) |
| `forge-gui-android`, `forge-gui-ios` | Thin platform backends |
| `forge-lda`, `forge-installer`, `adventure-editor` | Rarely touched tools |

## Check gameplay changes against the rules

Any change to what a player can do or choose, in the engine, the AI or a prompt, must follow the
current Comprehensive Rules (https://magic.wizards.com/en/rules, with TXT/PDF downloads) and, for a
specific card, its Gatherer rulings (https://gatherer.wizards.com). Look the rule up rather than
working from memory, cite its number in the PR description, and say so when the text doesn't settle
the case instead of guessing. Changes that don't touch gameplay (layout, tooling, docs) don't need this.

## Shared code runs on Android and iOS

`forge-core`, `forge-game`, `forge-ai`, `forge-gui` and `forge-gui-mobile` ship to Android and to iOS
(MobiVM, via a Java 8 downgrade). Avoid newer Java APIs Android lacks (e.g. `StringBuilder.isEmpty()`)
and anything the iOS pipeline can't bridge. When unsure, use the older, plainer API.

## Build and test

```bash
mvn -U -B clean -P windows-linux install -DskipTests          # full build
mvn -pl forge-gui-desktop -am install -DskipTests              # one module and what it needs
mvn -pl forge-gui-desktop -am test -Dtest=ReplacementHandlerTest -Dsurefire.failIfNoSpecifiedTests=false   # one test class
```

- macOS app bundle: `-P osx` instead of `-P windows-linux`.
- `forge-gui-ios` is not in the default reactor; see `forge-gui-ios/CLAUDE.md`.
- Tests use TestNG. Most are under `forge-gui-desktop/src/test`, including engine and AI tests.
- Run a client with `tools/run-dev.sh desktop` or `tools/run-dev.sh mobile` (desktop also takes
  `puzzle /abs/path.pzl` to open straight into a puzzle). Don't hand-roll `java -cp ... forge.view.Main`:
  without the `--add-opens` flags the script passes, startup crashes on Java 17+. Developer Mode in
  Preferences helps set up game states to check a change.
- Developer docs live in `docs/` (mirrored to the wiki): `docs/Development/`, `docs/Card-scripting-API/`,
  `docs/Adventure/`.

## Fork workflow

- `master` mirrors `upstream/master` (Card-Forge/forge) exactly. Never commit to it.
- `forge-dennis` is the fork's integration branch. Never commit to it directly: branch, then open a
  draft PR with `--base forge-dennis`. Upstream changes come in by merging `master` into
  `forge-dennis` (merge, don't rebase).
- Work meant for Card-Forge branches from a freshly fetched `upstream/master` and targets its
  `master`. These `CLAUDE.md` files exist only on the fork, so they won't be in those branches.
  When a change has no fork-only purpose, ask which target it's for.
- GitHub Actions is off on this fork. Releases are built locally with `tools/release.sh`
  (see `tools/RELEASING.md`).
