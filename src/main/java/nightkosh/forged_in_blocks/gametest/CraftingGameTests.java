package nightkosh.forged_in_blocks.gametest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.List;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class CraftingGameTests {

    static List<RecipeCase> recipes() {
        var cases = new ArrayList<RecipeCase>();
        addEquipment(cases, "copper", Items.COPPER_BLOCK.weathering().unaffected(), Items.COPPER_INGOT);
        addEquipment(cases, "iron", Items.IRON_BLOCK, Items.IRON_INGOT);
        addEquipment(cases, "golden", Items.GOLD_BLOCK, Items.GOLD_INGOT);
        addEquipment(cases, "diamond", Items.DIAMOND_BLOCK, Items.DIAMOND);
        cases.add(new RecipeCase("shield", Items.IRON_BLOCK, Items.IRON_INGOT, "WXW", "WWW", " W "));
        return cases;
    }

    private static void addEquipment(List<RecipeCase> cases, String prefix, Item block, Item original) {
        cases.add(new RecipeCase(prefix + "_axe", block, original, "XX", "X#", " #"));
        cases.add(new RecipeCase(prefix + "_hoe", block, original, "XX", " #", " #"));
        cases.add(new RecipeCase(prefix + "_pickaxe", block, original, "XXX", " # ", " # "));
        cases.add(new RecipeCase(prefix + "_shovel", block, original, "X", "#", "#"));
        cases.add(new RecipeCase(prefix + "_spear", block, original, "  X", " # ", "#  "));
        cases.add(new RecipeCase(prefix + "_sword", block, original, "X", "X", "#"));
        cases.add(new RecipeCase(prefix + "_helmet", block, original, "XXX", "X X"));
        cases.add(new RecipeCase(prefix + "_chestplate", block, original, "X X", "XXX", "XXX"));
        cases.add(new RecipeCase(prefix + "_leggings", block, original, "XXX", "X X", "X X"));
        cases.add(new RecipeCase(prefix + "_boots", block, original, "X X", "X X"));
    }

    record RecipeCase(String name, Item block, Item original, String... pattern) {
        private CraftingInput input(Item material) {
            var slots = new ArrayList<ItemStack>();
            for (var row : pattern) {
                for (char symbol : row.toCharArray()) {
                    slots.add(switch (symbol) {
                        case 'X' -> new ItemStack(material);
                        case '#' -> new ItemStack(Items.STICK);
                        case 'W' -> new ItemStack(Items.OAK_PLANKS);
                        case ' ' -> ItemStack.EMPTY;
                        default -> throw new IllegalArgumentException("Unknown symbol " + symbol);
                    });
                }
            }
            return CraftingInput.of(pattern[0].length(), pattern.length, slots);
        }

        void checkVanilla(GameTestHelper helper) {
            var level = helper.getLevel();
            var manager = level.recipeAccess();
            var match = manager.getRecipeFor(RecipeType.CRAFTING, input(original), level);
            helper.assertTrue(match.isPresent() && match.get().id().identifier().equals(Identifier.withDefaultNamespace(name)),
                    "Missing vanilla recipe for " + name);
            helper.assertTrue(manager.getRecipeFor(RecipeType.CRAFTING, input(block), level).isEmpty(),
                    "Block recipe still active for " + name);
        }

        void test(GameTestHelper helper) {
            var level = helper.getLevel();
            var manager = level.recipeAccess();
            var id = Identifier.withDefaultNamespace(name);
            var grid = input(block);
            var match = manager.getRecipeFor(RecipeType.CRAFTING, grid, level);
            helper.assertTrue(match.isPresent(), "No block recipe for " + id);
            var recipe = match.orElseThrow();
            helper.assertTrue(recipe.id().identifier().equals(id), "Unexpected recipe " + recipe.id());
            var result = recipe.value().assemble(grid);
            helper.assertTrue(result.getCount() == 1 && id.equals(BuiltInRegistries.ITEM.getKey(result.getItem())),
                    "Expected one " + id + ", got " + result);
            helper.assertTrue(manager.getRecipeFor(RecipeType.CRAFTING, input(original), level).isEmpty(),
                    "Original recipe still works for " + id);
            helper.succeed();
        }
    }

}
