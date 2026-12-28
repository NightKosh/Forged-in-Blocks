package nightkosh.forged_in_blocks.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import nightkosh.forged_in_blocks.FiBConfigs.RecipeMode;
import nightkosh.forged_in_blocks.FiBItems;
import nightkosh.forged_in_blocks.FiBModInfo;

import java.util.List;

final class UpgradeBookGameTests {
    private static final List<String> MATERIALS = List.of("copper", "iron", "gold", "diamond", "chainmail");

    static void check(GameTestHelper helper, RecipeMode mode) {
        var server = helper.getLevel().getServer();
        for (String material : MATERIALS) {
            for (int tier = 1; tier <= 3; tier++) {
                var id = Identifier.fromNamespaceAndPath(FiBModInfo.ID, "recipes/" + path(material, tier));
                helper.assertTrue((server.getAdvancements().get(id) != null) == (mode == RecipeMode.SMITHING),
                        "Unexpected advancement availability for " + id);
            }
        }
        if (mode == RecipeMode.SMITHING) {
            checkIngredient(helper, Items.COPPER_BLOCK.weathering().unaffected(), "copper");
            checkIngredient(helper, Items.COPPER_INGOT, "copper", "iron", "gold");
            checkIngredient(helper, Items.IRON_BLOCK, "iron");
            checkIngredient(helper, Items.IRON_INGOT, "iron", "diamond", "chainmail");
            checkIngredient(helper, Items.GOLD_BLOCK, "gold");
            checkIngredient(helper, Items.GOLD_INGOT, "gold");
            checkIngredient(helper, Items.DIAMOND_BLOCK, "diamond");
            checkIngredient(helper, Items.DIAMOND, "diamond");
            checkIngredient(helper, Items.LEATHER, "copper", "chainmail");
            checkIngredient(helper, Items.IRON_CHAIN, "chainmail");
            checkIngredient(helper, FiBItems.UPGRADE_CHAINMAIL_V1.get(), "chainmail");
            checkIngredient(helper, Items.STICK);
        }
        helper.succeed();
    }

    private static void checkIngredient(GameTestHelper helper, Item input, String... unlocked) {
        // A fresh book prevents earlier ingredients from masking a missing trigger.
        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.getInventory().setItem(0, new ItemStack(input));
            player.inventoryMenu.broadcastChanges();
            var expected = List.of(unlocked);
            for (String material : MATERIALS) {
                for (int tier = 1; tier <= 3; tier++) {
                    var id = Identifier.fromNamespaceAndPath(FiBModInfo.ID, path(material, tier));
                    var recipe = ResourceKey.create(Registries.RECIPE, id);
                    helper.assertTrue(player.getRecipeBook().contains(recipe) == expected.contains(material),
                            "Unexpected recipe book state for " + id + " after receiving " + input);
                }
            }
        } finally {
            helper.getLevel().getServer().getPlayerList().remove(player);
        }
    }

    private static String path(String material, int tier) {
        return "upgrade/upgrade_" + material + "_v" + tier;
    }
}
