package nightkosh.forged_in_blocks.gametest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import nightkosh.forged_in_blocks.FiBItems;
import nightkosh.forged_in_blocks.FiBModInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class CraftingGameTests {

    private static void checkHint(GameTestHelper helper, SmithingRecipeInput input, ItemStack result) {
        if (input.template().isEmpty()) return;
        var item = input.template().getItem();
        helper.assertTrue(item instanceof SmithingTemplateItem, "Expected smithing template " + item);
        var template = (SmithingTemplateItem) item;
        var base = input.base().getHoverName().getString();
        var lines = new ArrayList<Component>();
        template.appendHoverText(input.template(), Item.TooltipContext.EMPTY, TooltipDisplay.DEFAULT,
                lines::add, TooltipFlag.NORMAL);
        helper.assertTrue(lines.stream().anyMatch(line -> line.getString().contains(base))
                && template.getBaseSlotDescription().getString().contains(base), "Missing base hint for " + base);
        var hint = template.getAdditionSlotDescription().getString();
        helper.assertTrue(hint.contains(result.getHoverName().getString()) == !input.addition().isEmpty(), "Wrong addition hint for " + base);
        if (!input.addition().isEmpty()) {
            var addition = input.addition().getHoverName().getString();
            var mapping = addition + " → " + result.getHoverName().getString();
            helper.assertTrue(hint.contains(mapping) && lines.stream().anyMatch(line -> line.getString().trim().equals(mapping)),
                    "Missing ingredient hint for " + addition);
        }
    }

    static void chainmail(GameTestHelper helper) {
        var level = helper.getLevel();
        var manager = level.recipeAccess();
        var fragment = weave(helper, 1, "ICICLCICI");
        helper.assertTrue(!manager.propertySet(RecipePropertySet.SMITHING_TEMPLATE).test(fragment)
                && manager.propertySet(RecipePropertySet.SMITHING_ADDITION).test(fragment),
                "Chainmail I must only fit the addition slot");
        var hints = new ArrayList<Component>();
        fragment.getItem().appendHoverText(fragment, Item.TooltipContext.EMPTY, TooltipDisplay.DEFAULT,
                hints::add, TooltipFlag.NORMAL);
        helper.assertTrue(hints.size() == 3 && hints.getFirst().getString().equals(
                Component.translatable("item.minecraft.smithing_template.applies_to").getString()),
                "Unexpected template or ingredient section for chainmail I");
        var small = weave(helper, 2, " F FLF I ");
        var large = weave(helper, 3, "FFFFLF F ");
        for (String part : List.of("boots", "helmet", "leggings", "chestplate")) {
            boolean heavy = part.equals("leggings") || part.equals("chestplate");
            boolean extra = part.equals("helmet") || part.equals("chestplate");
            var base = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("leather_" + part)));
            base.setDamageValue(10);
            helper.assertTrue(hints.stream().anyMatch(line -> line.getString().trim().equals(base.getHoverName().getString())) == extra,
                    "Incorrect chainmail fragment hint for " + part);
            var template = heavy ? large : small;
            var input = new SmithingRecipeInput(template, base, extra ? fragment : ItemStack.EMPTY);
            var result = manager.getRecipeFor(RecipeType.SMITHING, input, level).orElseThrow().value().assemble(input);
            checkHint(helper, input, result);
            SmithingComponentChecks.check(helper, input, result.getItem());
            helper.assertTrue(BuiltInRegistries.ITEM.getKey(result.getItem()).equals(
                    Identifier.withDefaultNamespace("chainmail_" + part)) && !result.isDamaged(), "Wrong chainmail " + part);
            var wrong = new SmithingRecipeInput(template, base, extra ? ItemStack.EMPTY : fragment);
            helper.assertTrue(manager.getRecipeFor(RecipeType.SMITHING, wrong, level).isEmpty(), "Wrong cost for " + part);
            result.setDamageValue(10);
            var iron = new ItemStack(FiBItems.UPGRADE_IRON_V1.get());
            var next = new SmithingRecipeInput(iron, result, extra ? new ItemStack(Items.IRON_BLOCK) : ItemStack.EMPTY);
            var upgraded = manager.getRecipeFor(RecipeType.SMITHING, next, level).orElseThrow().value().assemble(next);
            checkHint(helper, next, upgraded);
            SmithingComponentChecks.check(helper, next, upgraded.getItem());
            helper.assertTrue(BuiltInRegistries.ITEM.getKey(upgraded.getItem()).equals(
                    Identifier.withDefaultNamespace("iron_" + part)) && !upgraded.isDamaged(), "Wrong iron " + part);
            var wrongCost = new SmithingRecipeInput(iron, result, extra ? ItemStack.EMPTY : new ItemStack(Items.IRON_BLOCK));
            helper.assertTrue(manager.getRecipeFor(RecipeType.SMITHING, wrongCost, level).isEmpty(),
                    "Wrong iron block cost for chainmail " + part);
        }
        helper.succeed();
    }

    private static ItemStack weave(GameTestHelper helper, int tier, String pattern) {
        var level = helper.getLevel();
        var grid = CraftingInput.of(3, pattern.length() / 3, pattern.chars().mapToObj(c -> switch (c) {
            case 'I' -> new ItemStack(Items.IRON_INGOT);
            case 'C' -> new ItemStack(Items.IRON_CHAIN);
            case 'L' -> new ItemStack(Items.LEATHER);
            case 'F' -> new ItemStack(FiBItems.UPGRADE_CHAINMAIL_V1.get());
            default -> ItemStack.EMPTY;
        }).toList());
        var result = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().value().assemble(grid);
        var expected = Identifier.fromNamespaceAndPath(FiBModInfo.ID, "upgrade_chainmail_v" + tier);
        helper.assertTrue(result.getCount() == 1 && BuiltInRegistries.ITEM.getKey(result.getItem()).equals(expected),
                "Wrong chainmail upgrade V" + tier);
        return result;
    }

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

        void checkSmithing(GameTestHelper helper) {
            var level = helper.getLevel();
            var manager = level.recipeAccess();
            for (var material : List.of(original, block)) {
                helper.assertTrue(manager.getRecipeFor(RecipeType.CRAFTING, input(material), level).isEmpty(),
                        "Direct crafting still works for " + name);
            }

            var parts = name.split("_", 2);
            var metal = parts[0].equals("golden") ? "gold" : parts[0];
            long cost = String.join("", pattern).chars().filter(c -> c == 'X').count();
            var previous = switch (metal) {
                case "copper" -> cost >= 4 ? "leather" : "stone";
                case "diamond" -> "iron";
                default -> "copper";
            };
            var base = new ItemStack(BuiltInRegistries.ITEM.getValue(
                    Identifier.withDefaultNamespace(previous + "_" + parts[1])));
            base.setDamageValue(10);
            var template = ItemStack.EMPTY;
            if (cost > 1) {
                int tier = cost <= 3 ? 1 : cost <= 5 ? 2 : 3;
                var center = switch (metal) {
                    case "copper" -> Items.LEATHER;
                    case "diamond" -> Items.IRON_INGOT;
                    default -> Items.COPPER_INGOT;
                };
                var shape = switch (tier) {
                    case 1 -> "XCX";
                    case 2 -> " X XCX X ";
                    default -> "XXXXCXX X";
                };
                var grid = CraftingInput.of(3, shape.length() / 3, shape.chars().mapToObj(c ->
                        c == ' ' ? ItemStack.EMPTY : new ItemStack(c == 'X' ? block : center)).toList());
                template = manager.getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().value().assemble(grid);
                var expected = Identifier.fromNamespaceAndPath(FiBModInfo.ID, "upgrade_" + metal + "_v" + tier);
                helper.assertTrue(template.getCount() == 1 && expected.equals(BuiltInRegistries.ITEM.getKey(template.getItem())),
                        "Wrong template for " + name);
            }
            boolean extra = cost == 1 || cost == 3 || cost == 5 || cost == 8;
            var input = new SmithingRecipeInput(template, base, extra ? new ItemStack(block) : ItemStack.EMPTY);
            var match = manager.getRecipeFor(RecipeType.SMITHING, input, level);
            helper.assertTrue(match.isPresent(), "Missing smithing recipe for " + name);
            var result = match.orElseThrow().value().assemble(input);
            checkHint(helper, input, result);
            SmithingComponentChecks.check(helper, input, result.getItem());
            helper.assertTrue(Identifier.withDefaultNamespace(name).equals(BuiltInRegistries.ITEM.getKey(result.getItem()))
                    && !result.isDamaged(), "Wrong or damaged smithing result for " + name);
            var wrong = new SmithingRecipeInput(template, base, extra ? ItemStack.EMPTY : new ItemStack(block));
            helper.assertTrue(manager.getRecipeFor(RecipeType.SMITHING, wrong, level).isEmpty(),
                    "Wrong additional block accepted for " + name);
        }

        void checkBlocks(GameTestHelper helper) {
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
        }
    }

}
