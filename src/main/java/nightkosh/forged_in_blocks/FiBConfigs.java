package nightkosh.forged_in_blocks;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.nio.file.Files;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
public class FiBConfigs {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final String SECTION = "Configs for Forged in Blocks Mod";
    public enum RecipeMode { SMITHING, BLOCKS, VANILLA }
    public static final ModConfigSpec.EnumValue<RecipeMode> RECIPE_MODE;

    // anvil
    public static ModConfigSpec.ConfigValue<Boolean> ANVIL_CONSTANT_PRICE;
    public static final ModConfigSpec.IntValue ANVIL_REPAIR_PRICE;
    public static final ModConfigSpec.IntValue ANVIL_REPAIR_MATERIAL_PRICE;
    public static ModConfigSpec.ConfigValue<Boolean> ANVIL_NO_EXP_LIMIT;
    public static ModConfigSpec.ConfigValue<Boolean> UNBREAKABLE_ANVIL;

    // other
    public static ModConfigSpec.ConfigValue<Boolean> DEBUG_MODE;

    static {
        BUILDER.push(SECTION);

        // recipes
        RECIPE_MODE = BUILDER.comment("SMITHING upgrades equipment at the smithing table. ",
                        "BLOCKS requires resource blocks for equipment. ",
                        "VANILLA leaves recipes unchanged. ",
                        "Restart the game or server after changing this setting.")
                .gameRestart()
                .defineEnum("RecipeMode", RecipeMode.SMITHING);

        // anvil
        ANVIL_CONSTANT_PRICE = BUILDER.define("Anvil repair price is constant", true);
        ANVIL_REPAIR_PRICE = BUILDER.comment("Experience levels per repair. For costs above 39, enable Remove experience limits.")
                .defineInRange("Anvil repair price", 1, 1, Short.MAX_VALUE);
        ANVIL_REPAIR_MATERIAL_PRICE = BUILDER.comment("Repair materials consumed per repair. Must fit in one stack.")
                .defineInRange("Anvil repair material price", 1, 1, 64);
        ANVIL_NO_EXP_LIMIT = BUILDER.define("Remove experience limits", true);
        UNBREAKABLE_ANVIL = BUILDER.define("Unbreakable Anvil", true);

        // other
        DEBUG_MODE = BUILDER.comment("Enable additional dev logs")
                .define("Debug Mode", false);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    public static void migrateRecipeMode() {
        // Should be run before NeoForge removes unrecognized keys during config validation.
        var path = FMLPaths.CONFIGDIR.get().resolve(FiBModInfo.ID + ".toml");
        if (Files.isRegularFile(path)) {
            try (var config = CommentedFileConfig.builder(path).sync().build()) {
                config.load();
                if (migrateRecipeMode(config)) {
                    config.save();
                }
            } catch (RuntimeException e) {
                ForgedInBlocks.LOGGER.warn("Could not migrate recipe mode in {}", path, e);
            }
        }
    }

    //TODO remove after a few updates
    public static boolean migrateRecipeMode(Config config) {
        var legacy = SECTION + ".Override armors/weapons/tools crafting recipes";
        var mode = SECTION + ".RecipeMode";
        if (config.contains(mode) || !(config.get(legacy) instanceof Boolean enabled)) {
            return false;
        }
        config.set(mode, (enabled ? RecipeMode.BLOCKS : RecipeMode.VANILLA).name());
        config.remove(legacy);
        return true;
    }
}
