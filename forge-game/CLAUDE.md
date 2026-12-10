# forge-game: rules engine

Implements the Comprehensive Rules: game state, zones, priority, the stack, combat, costs, mana,
triggers, replacement effects and static abilities. Depends only on `forge-core`.

## How a card script becomes behaviour

- A script line like `A:SP$ Draw | ...` names an API type. `ability/ApiType.java` maps each one to an
  effect class in `ability/effects/` (`Draw` → `DrawEffect`). `AbilityFactory` parses the line.
- Triggers (`T:Mode$ ...`): `trigger/TriggerType.java` → a `Trigger*` class; run by `TriggerHandler`.
- Replacements (`R:Event$ ...`): `replacement/ReplacementType.java`; run by `ReplacementHandler`.
- Statics (`S:Mode$ ...`): `staticability/StaticAbilityMode.java` and the `StaticAbility*` classes.
- Script syntax reference: `docs/Card-scripting-API/`.

## Conventions

- Prefer extending an existing effect, trigger mode or parameter over adding a new one. Search
  `ability/effects/` and the card scripts for something that already does the job.
- Fix rules bugs at the rule, not for the one card that exposed them. Cite the Comprehensive Rules
  number in the PR description when the change is rules-driven.
- The GUI sees the game only through view objects (`GameView`, `CardView`, `PlayerView`, …, built on
  `forge.trackable`). New state the GUI needs goes into the view, not a direct reference to the model.
- Every new effect or API type needs AI support in `forge-ai` (`SpellApiToAi`), or the AI can't use it.
- This code ships to Android and iOS; see the root `CLAUDE.md` on Java APIs.

## Tests

A few unit tests live in `forge-game/src/test`. Game-level tests are in `forge-gui-desktop/src/test`
(`forge/gamesimulationtests/`, `forge/ai/` with base class `AITest`). Add to those rather than
building new harnesses.
