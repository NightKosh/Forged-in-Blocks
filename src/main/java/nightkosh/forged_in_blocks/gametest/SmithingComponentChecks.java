package nightkosh.forged_in_blocks.gametest;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPatterns;
import net.minecraft.world.level.GameType;

import java.util.List;
import java.util.Objects;

final class SmithingComponentChecks {
    static void check(GameTestHelper helper, SmithingRecipeInput input, Item target) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var menu = new SmithingMenu(1, player.getInventory());
        var base = input.base().copy();
        var registries = helper.getLevel().registryAccess();
        base.setDamageValue(base.getMaxDamage() - 1);
        base.set(DataComponents.CUSTOM_NAME, Component.literal("Искра").withStyle(ChatFormatting.GOLD));
        base.set(DataComponents.LORE, new ItemLore(List.of(Component.literal("First line"), Component.literal("Second line"))));
        base.set(DataComponents.REPAIR_COST, 15);
        base.enchant(registries.getOrThrow(Enchantments.UNBREAKING), 3);
        base.enchant(registries.getOrThrow(Enchantments.MENDING), 1);
        var tag = new CompoundTag();
        tag.putString("owner", "smith");
        tag.putInt("serial", 42);
        base.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        if (base.has(DataComponents.EQUIPPABLE)) {
            base.set(DataComponents.TRIM, new ArmorTrim(registries.getOrThrow(TrimMaterials.DIAMOND),
                    registries.getOrThrow(TrimPatterns.SENTRY)));
        }
        if (base.is(Items.LEATHER_HELMET) || base.is(Items.LEATHER_CHESTPLATE)
                || base.is(Items.LEATHER_LEGGINGS) || base.is(Items.LEATHER_BOOTS)) {
            base.set(DataComponents.DYED_COLOR, new DyedItemColor(0x2358B3));
        }

        var original = base.copy();
        var transition = base.getItem() + " -> " + target;
        menu.getSlot(0).set(input.template().copy());
        menu.getSlot(1).set(base);
        menu.getSlot(2).set(input.addition().copy());
        var output = menu.getSlot(3);
        helper.assertTrue(ItemStack.matches(original, menu.getSlot(1).getItem()), "Preview changed input: " + transition);
        helper.assertTrue(output.mayPickup(player) && output.getItem().is(target), "Missing preview: " + transition);
        var preview = output.getItem().copy();
        var result = output.remove(1);
        output.onTake(player, result);
        helper.assertTrue(ItemStack.matches(preview, result), "Pickup changed preview: " + transition);
        helper.assertTrue(result.getDamageValue() == 0 && result.getMaxDamage() == new ItemStack(target).getMaxDamage(),
                "Wrong durability: " + transition);
        for (var component : List.of(DataComponents.CUSTOM_NAME, DataComponents.LORE, DataComponents.REPAIR_COST,
                DataComponents.ENCHANTMENTS, DataComponents.CUSTOM_DATA, DataComponents.TRIM, DataComponents.DYED_COLOR)) {
            helper.assertTrue(Objects.equals(original.get(component), result.get(component)),
                    "Changed " + component + " during " + transition);
        }
    }
}
