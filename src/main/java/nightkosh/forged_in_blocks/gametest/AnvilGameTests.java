package nightkosh.forged_in_blocks.gametest;

import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameType;
import nightkosh.forged_in_blocks.FiBConfigs;

import java.util.List;
import java.util.Map;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class AnvilGameTests {

    static ItemStack damagedPickaxe() {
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

    static void fill(AnvilMenu menu) {
        menu.getSlot(AnvilMenu.INPUT_SLOT).set(damagedPickaxe());
        menu.getSlot(AnvilMenu.ADDITIONAL_SLOT).set(new ItemStack(Items.IRON_INGOT,
                FiBConfigs.ANVIL_REPAIR_MATERIAL_PRICE.get()));
    }

    private static AnvilMenu menu(GameTestHelper helper) {
        return new AnvilMenu(1, helper.makeMockPlayer(GameType.SURVIVAL).getInventory());
    }

    static void enchantedTool(GameTestHelper helper) {
        var menu = menu(helper);
        var tool = damagedPickaxe();
        var enchantment = helper.getLevel().registryAccess().getOrThrow(Enchantments.EFFICIENCY);
        tool.enchant(enchantment, 3);
        menu.getSlot(0).set(tool);
        menu.getSlot(1).set(new ItemStack(Items.IRON_INGOT, FiBConfigs.ANVIL_REPAIR_MATERIAL_PRICE.get()));
        var result = menu.getSlot(2).getItem();
        helper.assertTrue(result.is(Items.IRON_PICKAXE) && result.getDamageValue() == 0
                && EnchantmentHelper.getItemEnchantmentLevel(enchantment, result) == 3, "Lost Efficiency III");
        helper.succeed();
    }

    static void namedTool(GameTestHelper helper) {
        var menu = menu(helper);
        var tool = damagedPickaxe();
        var name = Component.literal("Old reliable");
        tool.set(DataComponents.CUSTOM_NAME, name);
        menu.getSlot(0).set(tool);
        menu.getSlot(1).set(new ItemStack(Items.IRON_INGOT, FiBConfigs.ANVIL_REPAIR_MATERIAL_PRICE.get()));
        var result = menu.getSlot(2).getItem();
        helper.assertTrue(result.getDamageValue() == 0 && name.equals(result.get(DataComponents.CUSTOM_NAME)),
                "Repair lost the custom name");
        helper.succeed();
    }

    static void undamagedTool(GameTestHelper helper) {
        var menu = menu(helper);
        menu.getSlot(0).set(new ItemStack(Items.IRON_PICKAXE));
        menu.getSlot(1).set(new ItemStack(Items.IRON_INGOT, FiBConfigs.ANVIL_REPAIR_MATERIAL_PRICE.get()));
        helper.assertTrue(!menu.getSlot(2).hasItem(), "Undamaged tool accepted for repair");
        helper.succeed();
    }

    static void insufficientExperience(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var menu = new AnvilMenu(1, player.getInventory());
        fill(menu);
        helper.assertTrue(menu.getSlot(2).hasItem(), "Missing preview");
        menu.clicked(2, 0, ContainerInput.PICKUP, player);
        helper.assertTrue(menu.getCarried().isEmpty() && menu.getSlot(0).hasItem() && menu.getSlot(1).hasItem(),
                "Repair allowed without XP");
        helper.succeed();
    }

    static void cancelRepair(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.giveExperienceLevels(10);
        var menu = new AnvilMenu(1, player.getInventory());
        fill(menu);
        helper.assertTrue(menu.getSlot(2).hasItem(), "Missing preview");
        menu.clicked(1, 0, ContainerInput.PICKUP, player);
        helper.assertTrue(menu.getCarried().is(Items.IRON_INGOT) && !menu.getSlot(2).hasItem()
                && ItemStack.matches(menu.getSlot(0).getItem(), damagedPickaxe()) && player.experienceLevel == 10,
                "Cancelling changed the tool or charged XP");
        helper.succeed();
    }

    static void enchantedBook(GameTestHelper helper) {
        var menu = menu(helper);
        var enchantment = helper.getLevel().registryAccess().getOrThrow(Enchantments.EFFICIENCY);
        var tool = damagedPickaxe();
        menu.getSlot(0).set(tool);
        menu.getSlot(1).set(EnchantmentHelper.createBook(new EnchantmentInstance(enchantment, 2)));
        var result = menu.getSlot(2).getItem();
        helper.assertTrue(EnchantmentHelper.getItemEnchantmentLevel(enchantment, result) == 2
                && result.getDamageValue() == tool.getDamageValue(), "Book did not apply Efficiency II correctly");
        helper.succeed();
    }

    static void combineTools(GameTestHelper helper) {
        var menu = menu(helper);
        menu.getSlot(0).set(damagedPickaxe());
        menu.getSlot(1).set(damagedPickaxe());
        var result = menu.getSlot(2).getItem();
        helper.assertTrue(result.is(Items.IRON_PICKAXE) && result.getDamageValue() > 0
                && result.getDamageValue() < damagedPickaxe().getDamageValue(), "Expected partial durability gain");
        helper.succeed();
    }

    static void rename(GameTestHelper helper) {
        var menu = menu(helper);
        menu.getSlot(0).set(damagedPickaxe());
        menu.setItemName("Prospector");
        var result = menu.getSlot(2).getItem();
        helper.assertTrue("Prospector".equals(result.getHoverName().getString())
                && result.getDamageValue() == damagedPickaxe().getDamageValue() && menu.getCost() == 1,
                "Rename changed durability, name or vanilla cost");
        helper.succeed();
    }

    static void repairMaterials(GameTestHelper helper) {
        var materials = Map.of(Items.COPPER_PICKAXE, Items.COPPER_INGOT, Items.IRON_PICKAXE, Items.IRON_INGOT,
                Items.GOLDEN_PICKAXE, Items.GOLD_INGOT, Items.DIAMOND_PICKAXE, Items.DIAMOND,
                Items.NETHERITE_PICKAXE, Items.NETHERITE_INGOT);
        materials.forEach((item, material) -> {
            var menu = menu(helper);
            var tool = new ItemStack(item);
            tool.setDamageValue(tool.getMaxDamage() - 1);
            menu.getSlot(0).set(tool);
            menu.getSlot(1).set(new ItemStack(material, FiBConfigs.ANVIL_REPAIR_MATERIAL_PRICE.get()));
            var result = menu.getSlot(2).getItem();
            helper.assertTrue(result.is(item) && result.getDamageValue() == 0, "Failed to repair " + item);
        });
        helper.succeed();
    }

}
