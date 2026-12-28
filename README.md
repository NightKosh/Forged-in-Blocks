# Forged in Blocks

[![CurseForge downloads](https://cf.way2muchnoise.eu/full_forged-in-blocks_downloads.svg)](https://www.curseforge.com/minecraft/mc-mods/forged-in-blocks)
[![Minecraft versions](https://cf.way2muchnoise.eu/versions/For%20MC_forged-in-blocks_all.svg)](https://www.curseforge.com/minecraft/mc-mods/forged-in-blocks/files)

Forged in Blocks is a NeoForge mod that rethinks early-game progression in Minecraft, making equipment crafting more deliberate and meaningful in cost o. Additionally, it lets you carry your favorite tools, weapons and armor from one material to the next. Craft upgrade templates from resource blocks, then use them at a smithing table. Each upgrade restores full durability and keeps enchantments, custom names, lore, armor trims and prior work penalties.

## Choose a recipe mode

Edit `config/forged_in_blocks.toml` after the first launch, then restart the game or server.

| `RecipeMode` | How you get equipment |
| --- | --- |
| `SMITHING` | **Default for new configs.** Upgrade existing equipment at a smithing table. |
| `BLOCKS` | Use the familiar crafting grid patterns with resource blocks in place of ingots or diamonds. No previous equipment is needed. |
| `VANILLA` | Keep Minecraft's original recipes. |

Both `SMITHING` and `BLOCKS` require an iron block to craft a shield. The 15 upgrade items remain visible in the creative inventory in every mode. Their recipes are available only in `SMITHING`.

## Smithing

### Upgrade paths

- **Tools and weapons** follow stone → copper → iron → diamond.
- **Armor** follows leather → copper → iron → diamond. You can also go from leather through chainmail to iron.
- **Gold** branches off from copper for both tools and armor.
- **Netherite** uses the vanilla upgrade recipe.

### Templates and costs

Use blocks of the **target** material. The center item is leather for copper, a copper ingot for iron or gold, and an iron ingot for diamond. Collect ingredients to unlock recipes in the recipe book.

In the crafting grids below, `B` is a resource block, `C` is the center item and `.` is an empty slot.

```text
V1          V2          V3
. . .       . B .       B B B
B C B       B C B       B C B
. . .       . B .       B . B
```

At the smithing table, always put the old item in the middle. The total includes the blocks used to craft the template. Chainmail uses the separate recipes below.

| Equipment | Left slot | Right slot | Total blocks |
| --- | --- | --- | ---: |
| Shovel, spear | Empty | 1 block | 1 |
| Hoe, sword | V1 | Empty | 2 |
| Pickaxe, axe | V1 | 1 block | 3 |
| Boots | V2 | Empty | 4 |
| Helmet | V2 | 1 block | 5 |
| Leggings | V3 | Empty | 7 |
| Chestplate | V3 | 1 block | 8 |

### Chainmail

Chainmail Upgrade V1 is a fragment. Craft it with leather in the center, four iron ingots in the corners and four iron chains along the edges. Use fragments to craft the two templates.

- **V2** requires leather in the center, fragments above, left and right, and an iron ingot below.
- **V3** requires leather in the center and six fragments filling the top row, both sides and the bottom center.

For each step, put the matching armor piece in the middle slot. The table shows the left and right slots in order.

| Armor | Leather → Chainmail | Chainmail → Iron |
| --- | --- | --- |
| Boots | Chainmail V2 + empty | Iron V1 + empty |
| Helmet | Chainmail V2 + Chainmail V1 | Iron V1 + iron block |
| Leggings | Chainmail V3 + empty | Iron V1 + empty |
| Chestplate | Chainmail V3 + Chainmail V1 | Iron V1 + iron block |

## Anvil repairs

Anvil settings are independent of the recipe mode. By default, one valid repair material and one experience level fully repair a damaged item. Combining two items or applying an enchanted book uses the usual cost calculation.

```toml
["Configs for Forged in Blocks Mod"]
RecipeMode = "SMITHING"
"Anvil repair price is constant" = true
"Anvil repair price" = 1
"Anvil repair material price" = 1
"Remove experience limits" = true
"Unbreakable Anvil" = true
```

The fixed price accepts **1–32,767 levels** and **1–64 material items**. The materials must fit in one slot. Keep `Remove experience limits` enabled for costs of 40 levels or more in survival.

To restore vanilla anvil behavior, set all three anvil switches to `false`. Selecting `VANILLA` alone only changes recipes.

## Compatibility

The mod uses built-in data packs. Other mods or data packs that replace the same recipes may conflict, depending on load order.

## Building and testing

| Task | Command |
| --- | --- |
| Build the mod | `./gradlew build` |
| Start the development client | `./gradlew runClient` |
| Start the development server | `./gradlew runServer` |
| Test block crafting | `./gradlew runGameTestServer` |
| Test smithing | `./gradlew runGameTestServer -PsmithingGameTests` |
| Test vanilla recipes and anvil behavior | `./gradlew runGameTestServer -PvanillaGameTests` |

Each test run creates its own configuration under `runs/`. The unflagged test command runs the `BLOCKS` suite even though new game configs default to `SMITHING`.
