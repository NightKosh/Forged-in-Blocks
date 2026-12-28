package nightkosh.forged_in_blocks;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
@Mod(FiBModInfo.ID)
public class ForgedInBlocks {

    public static ForgedInBlocks INSTANCE;

    public static final Logger LOGGER = LogManager.getLogger(FiBModInfo.ID);

    public ForgedInBlocks(IEventBus eventBus, ModContainer container) {
        INSTANCE = this;

        FiBConfigs.migrateRecipeMode();
        container.registerConfig(ModConfig.Type.LOCAL, FiBConfigs.SPEC, FiBModInfo.ID + ".toml");

        FiBItems.register(eventBus);
        FiBTabs.register(eventBus);
    }

}
