package nightkosh.forged_in_blocks.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class UpgradeTemplate extends SmithingTemplateItem {

    private final List<Component> bases;
    private final List<Component> ingredients;

    public static Item create(String material, int tier, Properties properties) {
        String base = switch (material) {
            case "copper" -> tier == 1 ? "stone" : "leather";
            case "chainmail" -> "leather";
            case "iron", "gold" -> "copper";
            case "diamond" -> "iron";
            default -> "unknown";
        };
        var bases = new ArrayList<Component>();
        var parts = new ArrayList<String>();
        var required = new ArrayList<Component>();
        var ingredients = new ArrayList<Component>();
        var resultMaterial = material.equals("gold") ?
                "golden" :
                material;
        var addition = Component.translatable(material.equals("chainmail") ?
                "item.forged_in_blocks.upgrade_chainmail_v1" :
                "block.minecraft." + material + "_block");

        var requiredParts = new ArrayList<String>();
        switch (tier) {
            case 1 -> {
                if (material.equals("chainmail")) {
                    bases.add(row(base, parts, "helmet"));
                    bases.add(row(base, parts, "chestplate"));
                } else {
                    bases.add(row(base, parts, "sword", "hoe"));
                    required.add(row(base, requiredParts, "pickaxe", "axe"));
                    if (material.equals("iron")) {
                        bases.add(row("chainmail", parts, "boots", "leggings"));
                        required.add(row("chainmail", requiredParts, "helmet", "chestplate"));
                    }
                }
            }
            case 2 -> {
                bases.add(row(base, parts, "boots"));
                required.add(row(base, requiredParts, "helmet"));
            }
            case 3 -> {
                bases.add(row(base, parts, "leggings"));
                required.add(row(base, requiredParts, "chestplate"));
            }
            default -> bases.add(row(base, parts, "Invalid upgrade tier " + tier));
        }

        bases.addAll(required);
        parts.addAll(requiredParts);
        for (String part : requiredParts) {
            ingredients.add(mapping(addition, Component.translatable("item.minecraft." + resultMaterial + "_" + part)));
        }
        var icons = parts.stream()
                .map(part -> Identifier.withDefaultNamespace("container/slot/" + part))
                .toList();

        return new UpgradeTemplate(bases, ingredients, icons, properties);
    }

    private static Component row(String base, List<String> slots, String... parts) {
        var names = Component.empty();
        for (String part : parts) {
            if (!names.getSiblings().isEmpty()) {
                names.append(", ");
            }
            names.append(Component.translatable("item.minecraft." + base + "_" + part));
            slots.add(part);
        }
        return names;
    }

    private UpgradeTemplate(List<Component> bases, List<Component> ingredients,
                            List<Identifier> icons, Properties properties) {
        super(CommonComponents.joinLines(bases), CommonComponents.joinLines(ingredients),
                CommonComponents.joinLines(bases), CommonComponents.joinLines(ingredients),
                List.copyOf(icons), List.of(), properties);
        this.bases = List.copyOf(bases);
        this.ingredients = List.copyOf(ingredients);
    }

    private static Component heading(String key) {
        return Component.translatable(key).withStyle(ChatFormatting.GRAY);
    }

    private static Component detail(Component text) {
        return CommonComponents.space()
                .append(text)
                .withStyle(ChatFormatting.BLUE);
    }

    private static Component mapping(Component ingredient, Component result) {
        return Component.empty()
                .append(ingredient)
                .append(Component.literal(" → ").withStyle(ChatFormatting.GRAY))
                .append(result);
    }

    @Override
    public void appendHoverText(
            ItemStack stack, TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag) {
        if (!ingredients.isEmpty()) {
            tooltip.accept(heading("item.minecraft.smithing_template"));
            tooltip.accept(CommonComponents.EMPTY);
        }
        tooltip.accept(heading("item.minecraft.smithing_template.applies_to"));
        bases.forEach(row -> tooltip.accept(detail(row)));
        if (!ingredients.isEmpty()) {
            tooltip.accept(heading("item.minecraft.smithing_template.ingredients"));
            ingredients.forEach(row -> tooltip.accept(detail(row)));
        }
    }

}
