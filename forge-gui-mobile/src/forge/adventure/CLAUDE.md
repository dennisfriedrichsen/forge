# Adventure mode

An overworld RPG mode built on the mobile client. Code here; data in `forge-gui/res/adventure`.

## Code

- `scene/`: one class per screen (`GameScene`, `DuelScene`, `ShopScene`, `InventoryScene`, …), all
  extending `Scene`/`UIScene`.
- `stage/`: the world and point-of-interest map stages that the scenes render.
- `world/`, `pointofintrest/` (sic): world generation, biomes, towns and dungeons.
- `player/`: the player's save state (deck, inventory, quests, gold, shards).
- `data/`: `*Data` classes that JSON files in `res/adventure` deserialize into (`EnemyData`,
  `ItemData`, `RewardData`, `AdventureQuestData`, …). Changing a field here changes the data format:
  keep old saves and mods loading.
- `character/`, `util/`: sprites/actors and helpers (`Config` resolves data files per plane).

## Data

`forge-gui/res/adventure/common/` holds the default data; each plane folder (`Shandalar Old Border`,
`Innistrad`, `Realm of Legends`, …) overrides only the files it has (`Config.getFile` checks the
plane first, then `common/`). Maps are Tiled `.tmx` files; enemies, items, rewards, quests and
dialogs are JSON.
Authoring guides: `docs/Adventure/`.

## Conventions

- New Adventure features should be discussed with upstream developers before building (see
  `CONTRIBUTING.md`); prefer extending existing systems over adding parallel ones.
- A data change to a file in `common/` doesn't reach planes that override that file. Check which
  planes have their own copy and update those too when the change should apply everywhere.
