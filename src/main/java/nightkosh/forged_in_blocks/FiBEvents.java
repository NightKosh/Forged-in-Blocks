package nightkosh.forged_in_blocks;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.AnvilUpdateEvent;

import static net.minecraft.resources.Identifier.fromNamespaceAndPath;
import static nightkosh.forged_in_blocks.ForgedInBlocks.LOGGER;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
@EventBusSubscriber(modid = FiBModInfo.ID)
public class FiBEvents {

    @SubscribeEvent
    public static void onAddPackFindersEvent(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.SERVER_DATA) {
            switch (FiBConfigs.RECIPE_MODE.get()) {
                case BLOCKS -> addRecipePack(event, "overrides", "Recipe Overrides");
                case SMITHING -> addRecipePack(event, "smithing", "Smithing Upgrades");
                case VANILLA -> {}
            }
        }
    }

    private static void addRecipePack(AddPackFindersEvent event, String folder, String title) {
        if (FiBConfigs.DEBUG_MODE.get()) {
            LOGGER.info("Loading recipe pack {}", folder);
        }
        event.addPackFinders(
                fromNamespaceAndPath(FiBModInfo.ID, "data/" + FiBModInfo.ID + "/datapacks/" + folder),
                PackType.SERVER_DATA,
                Component.literal("Forged in Blocks: " + title),
                PackSource.BUILT_IN,
                true,
                Pack.Position.TOP
        );
    }

    @SubscribeEvent
    public static void onAnvilUpdateEvent(AnvilUpdateEvent event) {
        var itemToRepair = event.getLeft();
        var material = event.getRight();
        if (!itemToRepair.isEmpty() && !material.isEmpty() &&
                !itemToRepair.is(Items.ENCHANTED_BOOK) && !material.is(Items.ENCHANTED_BOOK) &&
                itemToRepair.getItem().isDamaged(itemToRepair) &&
                !itemToRepair.getItem().equals(material.getItem()) &&
                itemToRepair.isValidRepairItem(material)) {
            if (FiBConfigs.ANVIL_CONSTANT_PRICE.get()) {
                int materialCost = FiBConfigs.ANVIL_REPAIR_MATERIAL_PRICE.get();
                if (material.getCount() < materialCost) {
                    event.setCanceled(true);
                    return;
                }
                if (FiBConfigs.DEBUG_MODE.get()) {
                    LOGGER.info("AnvilUpdateEvent triggered. Going to change repair experience cost");
                }
                event.setXpCost(FiBConfigs.ANVIL_REPAIR_PRICE.get());
                event.setMaterialCost(materialCost);
                itemToRepair.setDamageValue(0);
                event.setOutput(itemToRepair);
            }
        }
    }

}
