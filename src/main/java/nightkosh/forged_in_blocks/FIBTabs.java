package nightkosh.forged_in_blocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class FIBTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ModInfo.ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ADVANCED_FISHING_TAB =
            TABS.register("forged_in_blocks", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(FIBItems.UPGRADE_CHAINMAIL_V1.get()))
                    .title(Component.translatable("tab.forged_in_blocks"))
                    .displayItems((parameters, output) -> {

                        output.accept(new ItemStack(FIBItems.UPGRADE_COPPER_V1.get()));
                        output.accept(new ItemStack(FIBItems.UPGRADE_COPPER_V2.get()));
                        output.accept(new ItemStack(FIBItems.UPGRADE_COPPER_V3.get()));

                        output.accept(new ItemStack(FIBItems.UPGRADE_CHAINMAIL_V1.get()));
                        output.accept(new ItemStack(FIBItems.UPGRADE_CHAINMAIL_V2.get()));
                        output.accept(new ItemStack(FIBItems.UPGRADE_CHAINMAIL_V3.get()));

                        output.accept(new ItemStack(FIBItems.UPGRADE_IRON_V1.get()));
                        output.accept(new ItemStack(FIBItems.UPGRADE_IRON_V2.get()));
                        output.accept(new ItemStack(FIBItems.UPGRADE_IRON_V3.get()));

                        output.accept(new ItemStack(FIBItems.UPGRADE_GOLD_V1.get()));
                        output.accept(new ItemStack(FIBItems.UPGRADE_GOLD_V2.get()));
                        output.accept(new ItemStack(FIBItems.UPGRADE_GOLD_V3.get()));

                        output.accept(new ItemStack(FIBItems.UPGRADE_DIAMOND_V1.get()));
                        output.accept(new ItemStack(FIBItems.UPGRADE_DIAMOND_V2.get()));
                        output.accept(new ItemStack(FIBItems.UPGRADE_DIAMOND_V3.get()));
                    })
                    .build()
            );

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }

}
