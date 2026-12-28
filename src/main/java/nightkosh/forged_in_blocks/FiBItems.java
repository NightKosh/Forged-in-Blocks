package nightkosh.forged_in_blocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import nightkosh.forged_in_blocks.item.UpgradeTemplate;

import static net.minecraft.resources.Identifier.fromNamespaceAndPath;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class FiBItems {

    public static final DeferredRegister<Item> ITEMS_REGISTER =
            DeferredRegister.create(Registries.ITEM, FiBModInfo.ID);

    public static final DeferredHolder<Item, Item> UPGRADE_COPPER_V1 = upgrade("copper", 1);
    public static final DeferredHolder<Item, Item> UPGRADE_COPPER_V2 = upgrade("copper", 2);
    public static final DeferredHolder<Item, Item> UPGRADE_COPPER_V3 = upgrade("copper", 3);

    public static final DeferredHolder<Item, Item> UPGRADE_CHAINMAIL_V1 = upgrade("chainmail", 1);
    public static final DeferredHolder<Item, Item> UPGRADE_CHAINMAIL_V2 = upgrade("chainmail", 2);
    public static final DeferredHolder<Item, Item> UPGRADE_CHAINMAIL_V3 = upgrade("chainmail", 3);

    public static final DeferredHolder<Item, Item> UPGRADE_IRON_V1 = upgrade("iron", 1);
    public static final DeferredHolder<Item, Item> UPGRADE_IRON_V2 = upgrade("iron", 2);
    public static final DeferredHolder<Item, Item> UPGRADE_IRON_V3 = upgrade("iron", 3);

    public static final DeferredHolder<Item, Item> UPGRADE_GOLD_V1 = upgrade("gold", 1);
    public static final DeferredHolder<Item, Item> UPGRADE_GOLD_V2 = upgrade("gold", 2);
    public static final DeferredHolder<Item, Item> UPGRADE_GOLD_V3 = upgrade("gold", 3);

    public static final DeferredHolder<Item, Item> UPGRADE_DIAMOND_V1 = upgrade("diamond", 1);
    public static final DeferredHolder<Item, Item> UPGRADE_DIAMOND_V2 = upgrade("diamond", 2);
    public static final DeferredHolder<Item, Item> UPGRADE_DIAMOND_V3 = upgrade("diamond", 3);

    private static DeferredHolder<Item, Item> upgrade(String material, int tier) {
        String name = "upgrade_" + material + "_v" + tier;
        return ITEMS_REGISTER.register(name, () -> UpgradeTemplate.create(
                material,
                tier,
                new Item.Properties()
                        .setId(ResourceKey.create(
                                Registries.ITEM,
                                fromNamespaceAndPath(FiBModInfo.ID, name)))));
    }

    public static void register(IEventBus eventBus) {
        ITEMS_REGISTER.register(eventBus);
    }

}
