package nightkosh.forged_in_blocks.gametest;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.Config;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Blocks;
import nightkosh.forged_in_blocks.FiBConfigs;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class ConfigGameTests {

    static void anvilPriceRanges(GameTestHelper helper) {
        var config = CommentedConfig.inMemory();
        var xp = FiBConfigs.ANVIL_REPAIR_PRICE.getPath();
        var materials = FiBConfigs.ANVIL_REPAIR_MATERIAL_PRICE.getPath();
        FiBConfigs.SPEC.correct(config);
        helper.assertTrue(Integer.valueOf(1).equals(config.get(xp)) && Integer.valueOf(1).equals(config.get(materials)),
                "Unexpected default repair costs");
        config.set(xp, 32767);
        config.set(materials, 64);
        helper.assertTrue(FiBConfigs.SPEC.isCorrect(config), "Maximum repair prices rejected");
        for (var path : java.util.List.of(xp, materials)) {
            int max = path.equals(xp) ? 32767 : 64;
            for (int invalid : new int[]{-1, 0, max + 1}) {
                config.set(path, invalid);
                helper.assertTrue(!FiBConfigs.SPEC.isCorrect(config), "Accepted " + invalid + " for " + path);
                FiBConfigs.SPEC.correct(config);
                int corrected = config.get(path);
                helper.assertTrue(corrected >= 1 && corrected <= max, "Incorrect repair price for " + path);
            }
        }
        helper.succeed();
    }

    static void customPrices(GameTestHelper helper) {
        withPrices(() -> AnvilGameTests.repair(helper));
    }

    static void insufficientMaterials(GameTestHelper helper) {
        withPrices(() -> {
            var player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.giveExperienceLevels(20);
            var menu = new AnvilMenu(1, player.getInventory());
            menu.getSlot(0).set(AnvilGameTests.damagedPickaxe());
            menu.getSlot(1).set(new ItemStack(Items.IRON_INGOT, 2));
            helper.assertTrue(!menu.getSlot(2).hasItem(), "Two ingots paid for a three-ingot repair");
            helper.succeed();
        });
    }

    private static void withPrices(Runnable test) {
        int xp = FiBConfigs.ANVIL_REPAIR_PRICE.get();
        int materials = FiBConfigs.ANVIL_REPAIR_MATERIAL_PRICE.get();
        try {
            FiBConfigs.ANVIL_REPAIR_PRICE.set(7);
            FiBConfigs.ANVIL_REPAIR_MATERIAL_PRICE.set(3);
            test.run();
        } finally {
            FiBConfigs.ANVIL_REPAIR_PRICE.set(xp);
            FiBConfigs.ANVIL_REPAIR_MATERIAL_PRICE.set(materials);
        }
    }

    static void recipeMode(GameTestHelper helper, FiBConfigs.RecipeMode expected) {
        helper.assertTrue(FiBConfigs.RECIPE_MODE.get() == expected, "Expected recipe mode " + expected);
        ResourceGameTests.checkSmithingPack(helper, expected == FiBConfigs.RecipeMode.SMITHING);
        var selected = helper.getLevel().getServer().getPackRepository().getSelectedIds();
        helper.assertTrue(selected.contains(ResourceGameTests.PACK) == (expected == FiBConfigs.RecipeMode.BLOCKS),
                "Unexpected block recipe pack selection");
        helper.succeed();
    }

    static void migration(GameTestHelper helper) {
        var legacy = "Configs for Forged in Blocks Mod.Override armors/weapons/tools crafting recipes";
        var mode = "Configs for Forged in Blocks Mod.RecipeMode";
        var config = Config.inMemory();
        helper.assertTrue(!FiBConfigs.migrateRecipeMode(config), "Empty config changed");
        for (boolean enabled : new boolean[]{true, false}) {
            config.clear();
            config.set(legacy, enabled);
            var expected = enabled ? "BLOCKS" : "VANILLA";
            helper.assertTrue(FiBConfigs.migrateRecipeMode(config) && expected.equals(config.get(mode))
                    && !config.contains(legacy), "Failed to migrate legacy setting to " + expected);
            helper.assertTrue(!FiBConfigs.migrateRecipeMode(config), "Repeated migration changed config");
        }
        config.set(mode, "SMITHING");
        config.set(legacy, false);
        helper.assertTrue(!FiBConfigs.migrateRecipeMode(config) && "SMITHING".equals(config.get(mode)),
                "Legacy setting overrode explicit recipe mode");
        helper.succeed();
    }

    static void vanillaRepair(GameTestHelper helper) {
        var menu = new AnvilMenu(1, helper.makeMockPlayer(GameType.SURVIVAL).getInventory());
        var tool = AnvilGameTests.damagedPickaxe();
        int expected = tool.getDamageValue() - 2 * (tool.getMaxDamage() / 4);
        menu.getSlot(0).set(tool);
        menu.getSlot(1).set(new ItemStack(Items.IRON_INGOT, 2));
        var result = menu.getSlot(2).getItem();
        helper.assertTrue(result.is(Items.IRON_PICKAXE) && result.getDamageValue() == expected
                && menu.getCost() == 2 && menu.repairItemCountCost == 2, "Expected vanilla partial repair");
        helper.succeed();
    }

    static void vanillaLimit(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.giveExperienceLevels(100);
        var menu = new AnvilMenu(1, player.getInventory());
        var tool = AnvilGameTests.damagedPickaxe();
        tool.set(DataComponents.REPAIR_COST, 63);
        menu.getSlot(0).set(tool);
        menu.getSlot(1).set(AnvilGameTests.damagedPickaxe());
        helper.assertTrue(menu.getCost() >= 40 && !menu.getSlot(2).hasItem(), "Vanilla level cap missing");
        helper.succeed();
    }

    static void vanillaWear(GameTestHelper helper) {
        var chipped = AnvilBlock.damage(Blocks.ANVIL.defaultBlockState());
        helper.assertTrue(chipped != null && chipped.is(Blocks.CHIPPED_ANVIL), "Anvil did not chip");
        var damaged = AnvilBlock.damage(chipped);
        helper.assertTrue(damaged != null && damaged.is(Blocks.DAMAGED_ANVIL), "Anvil did not degrade");
        helper.assertTrue(AnvilBlock.damage(damaged) == null, "Damaged anvil did not break");
        helper.succeed();
    }

}
