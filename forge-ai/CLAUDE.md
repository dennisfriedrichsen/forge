# forge-ai: computer opponent

Depends on `forge-core` and `forge-game`.

## Layout

- `SpellApiToAi` maps each `ApiType` to a `SpellAbilityAi` subclass in `ai/ability/`
  (`ApiType.Draw` → `DrawAi`). That class decides whether, when and how to use the ability.
- `AiController` / `PlayerControllerAi`: the AI's side of every player decision.
- `ComputerUtil*` (`ComputerUtilCard`, `ComputerUtilCombat`, `ComputerUtilMana`, …): shared helpers.
  Check these before writing new evaluation code.
- `AiAttackController`, `AiBlockController`: combat.
- `SpecialCardAi`, `SpecialAiLogic`: card-specific logic, referenced from scripts via `AILogic$`.
  Prefer general logic; use these only when a card really needs its own.
- `simulation/`: game copying (`GameCopier`) and lookahead/plan code. A game copy must reproduce
  the state faithfully (phased-out permanents, counters, choices); a lossy copy makes the AI wrong
  in ways that are hard to trace.
- AI profiles (`Default.ai`, `Reckless.ai`, …) are in `forge-gui/res/ai`; their keys are in `AiProps`.

## Conventions

- Keep the AI cheap: decisions run many times per turn, often on phones. Cache rather than repeat
  expensive checks.
- AI tests live in `forge-gui-desktop/src/test/java/forge/ai/` and extend `AITest`. Use fixed seeds
  and set up the board directly rather than playing full games.
- Background on how the AI works: `docs/AI.md`.
