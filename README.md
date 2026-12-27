# [Forged in Blocks](https://www.curseforge.com/minecraft/mc-mods/forged-in-blocks)  [![Curseforge](http://cf.way2muchnoise.eu/full_forged-in-blocks_downloads.svg)]() [![Curseforge](http://cf.way2muchnoise.eu/versions/For%20MC_forged-in-blocks_all.svg)]()

With this mod — copper, iron, golden and diamond equipment is forged from blocks, not ingots.

Forged in Blocks is a datapack that rethinks early-game progression in Minecraft, making equipment crafting more deliberate and meaningful.

Instead of crafting armor, weapons, and tools from ingots, their recipes now require metal blocks. Equipment is no longer an instant upgrade — it becomes the result of a significant investment of resources.

## Recipe modes

Set `RecipeMode` in `config/forged_in_blocks.toml` and restart the game or server.

* `BLOCKS` enables the block crafting recipes described below.
* `VANILLA` leaves crafting recipes unchanged.
* `SMITHING` (default for new configs) replaces direct equipment crafting with smithing. The shield still requires an iron block.

The old recipe toggle migrates automatically to `BLOCKS` when enabled and `VANILLA` when disabled. Anvil settings are independent.

## Smithing

Start with stone tools or leather armor. Upgrade to copper, then iron, then diamond. Gold is a separate upgrade from copper. Netherite upgrades remain unchanged.

Craft templates with blocks of the target material around a core. Use leather for copper, a copper ingot for iron or gold, and an iron ingot for diamond. Place the old item in the middle slot of the smithing table. Upgrading restores full durability.

| Equipment | Template | Additional block |
|---|---|---|
| Shovel, spear | None | Yes |
| Hoe, sword | V1 (2 blocks) | No |
| Pickaxe, axe | V1 | Yes |
| Boots | V2 (4 blocks) | No |
| Helmet | V2 | Yes |
| Leggings | V3 (7 blocks) | No |
| Chestplate | V3 | Yes |

## Block crafting

* Armor, tools, weapons, and shields made of copper, iron, gold, and diamond are now crafted from blocks instead of ingots.
* Early-game progression is slowed in a natural, organic way.
* Leather armor and alternative early equipment remain useful for longer.
* Anvils and item repair gain real importance.
* The Mending enchantment becomes far more valuable.

## Design philosophy

Forged in Blocks is not about making the game harder for the sake of difficulty.
Its goal is to restore weight and meaning to player decisions:

* Good equipment should be forged, not assembled from a handful of ingots.

The mod fits perfectly into vanilla-plus modpacks, hardcore survival worlds, and any setup where resource management and thoughtful progression matter.

## Compatibility

* Does not add new items.
* Works by overriding vanilla crafting recipes.
* May conflict with other datapacks or mods that modify the same recipes (priority is determined by load order).

## Requirements
1. [NeoForge](https://neoforged.net/) (check "build.gradle" file to know required NeoForge version)
2. [Jdk 25.0.1](https://jdk.java.net/archive/) (do not forget to enable its support in your IDE)
3. [Gradle 9.2.1](https://gradle.org/releases/)

## Get started
1. Clone mod repository
2. Download NeoForge
3. Download MDK from NeoForge
4. Import mod to your ide as "new Gradle project"

## Gradle commands
1. Running client
    ```
        gradlew runClient
    ```
2. Running Server
    ```
        gradlew runServer
    ```
3. Build mod as .jar file
    ```
        gradlew build
    ```
4. Run tests
    ```
        gradlew runGameTestServer
    ```
   with vanillaGameTests
    ```
        gradlew runGameTestServer -PvanillaGameTests
    ```
