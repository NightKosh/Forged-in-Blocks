package nightkosh.forged_in_blocks.gametest;

import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Blocks;
import nightkosh.forged_in_blocks.FiBConfigs;

import java.util.List;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class AnvilGameTests {

    private static ItemStack damagedPickaxe() {
        var tool = new ItemStack(Items.IRON_PICKAXE);
        tool.setDamageValue(tool.getMaxDamage() - 1);
        return tool;
    }

    static void repair(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var menu = new AnvilMenu(1, player.getInventory());
        int xp = FiBConfigs.ANVIL_REPAIR_PRICE.get();
        int materials = FiBConfigs.ANVIL_REPAIR_MATERIAL_PRICE.get();
        player.giveExperienceLevels(xp + 5);
        var tool = damagedPickaxe();
        int damage = tool.getDamageValue();
        menu.getSlot(AnvilMenu.INPUT_SLOT).set(tool);
        menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).set(new ItemStack(Items.IRON_INGOT, materials + 2));

        helper.assertTrue(tool.getDamageValue() == damage, "Preview repaired the input for free");
        helper.assertTrue(menu.getCost() == xp, "Unexpected repair cost: " + menu.getCost());
        var result = menu.getSlot(AnvilMenu.RESULT_SLOT).safeTake(1, 1, player);
        helper.assertTrue(result.is(Items.IRON_PICKAXE) && result.getDamageValue() == 0,
                "Expected a fully repaired iron pickaxe");
        helper.assertTrue(player.experienceLevel == 5, "Incorrect number of levels charged");
        helper.assertTrue(menu.getSlot(AnvilMenu.INPUT_SLOT).getItem().isEmpty(), "Input was not consumed");
        helper.assertTrue(menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).getItem().getCount() == 2,
                "Incorrect number of ingots consumed");
        helper.succeed();
    }

    static void invalidMaterial(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var menu = new AnvilMenu(1, player.getInventory());
        menu.getSlot(AnvilMenu.INPUT_SLOT).set(damagedPickaxe());
        menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).set(new ItemStack(Items.GOLD_INGOT));
        helper.assertTrue(menu.getSlot(AnvilMenu.RESULT_SLOT).getItem().isEmpty(),
                "Gold should not repair an iron pickaxe");
        helper.succeed();
    }

    static void expensiveRepair(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.giveExperienceLevels(100);
        var menu = new AnvilMenu(1, player.getInventory());
        var tool = damagedPickaxe();
        tool.set(DataComponents.REPAIR_COST, 63);
        menu.getSlot(AnvilMenu.INPUT_SLOT).set(tool);
        // Combining tools bypasses the fixed material price and exercises the level limit.
        menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).set(damagedPickaxe());
        helper.assertTrue(menu.getCost() >= 40, "Expected a cost of at least 40 levels");
        var result = menu.getSlot(AnvilMenu.RESULT_SLOT).safeTake(1, 1, player);
        helper.assertTrue(result.is(Items.IRON_PICKAXE), "High-cost repair was blocked");
        helper.succeed();
    }

    static void unbreakable(GameTestHelper helper) {
        for (var block : List.of(Blocks.ANVIL, Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL)) {
            var state = block.defaultBlockState();
            helper.assertTrue(AnvilBlock.damage(state) == state, "Anvil degraded: " + block);
        }
        helper.succeed();
    }

}
