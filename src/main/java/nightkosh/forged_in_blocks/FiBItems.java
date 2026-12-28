package nightkosh.forged_in_blocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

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

    public static final DeferredHolder<Item, Item> UPGRADE_COPPER_V1 =
            ITEMS_REGISTER.register("upgrade_copper_v1", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_copper_v1")))));
    public static final DeferredHolder<Item, Item> UPGRADE_COPPER_V2 =
            ITEMS_REGISTER.register("upgrade_copper_v2", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_copper_v2")))));
    public static final DeferredHolder<Item, Item> UPGRADE_COPPER_V3 =
            ITEMS_REGISTER.register("upgrade_copper_v3", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_copper_v3")))));

    public static final DeferredHolder<Item, Item> UPGRADE_CHAINMAIL_V1 =
            ITEMS_REGISTER.register("upgrade_chainmail_v1", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_chainmail_v1")))));
    public static final DeferredHolder<Item, Item> UPGRADE_CHAINMAIL_V2 =
            ITEMS_REGISTER.register("upgrade_chainmail_v2", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_chainmail_v2")))));
    public static final DeferredHolder<Item, Item> UPGRADE_CHAINMAIL_V3 =
            ITEMS_REGISTER.register("upgrade_chainmail_v3", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_chainmail_v3")))));

    public static final DeferredHolder<Item, Item> UPGRADE_IRON_V1 =
            ITEMS_REGISTER.register("upgrade_iron_v1", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_iron_v1")))));
    public static final DeferredHolder<Item, Item> UPGRADE_IRON_V2 =
            ITEMS_REGISTER.register("upgrade_iron_v2", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_iron_v2")))));
    public static final DeferredHolder<Item, Item> UPGRADE_IRON_V3 =
            ITEMS_REGISTER.register("upgrade_iron_v3", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_iron_v3")))));

    public static final DeferredHolder<Item, Item> UPGRADE_GOLD_V1 =
            ITEMS_REGISTER.register("upgrade_gold_v1", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_gold_v1")))));
    public static final DeferredHolder<Item, Item> UPGRADE_GOLD_V2 =
            ITEMS_REGISTER.register("upgrade_gold_v2", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_gold_v2")))));
    public static final DeferredHolder<Item, Item> UPGRADE_GOLD_V3 =
            ITEMS_REGISTER.register("upgrade_gold_v3", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_gold_v3")))));

    public static final DeferredHolder<Item, Item> UPGRADE_DIAMOND_V1 =
            ITEMS_REGISTER.register("upgrade_diamond_v1", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_diamond_v1")))));
    public static final DeferredHolder<Item, Item> UPGRADE_DIAMOND_V2 =
            ITEMS_REGISTER.register("upgrade_diamond_v2", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_diamond_v2")))));
    public static final DeferredHolder<Item, Item> UPGRADE_DIAMOND_V3 =
            ITEMS_REGISTER.register("upgrade_diamond_v3", () -> new Item(
                    new Item.Properties().setId(ResourceKey.create(
                            Registries.ITEM, fromNamespaceAndPath(FiBModInfo.ID, "upgrade_diamond_v3")))));

    public static void register(IEventBus eventBus) {
        ITEMS_REGISTER.register(eventBus);
    }

}
