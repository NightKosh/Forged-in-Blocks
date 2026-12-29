package nightkosh.forged_in_blocks.gametest;

import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.registries.RegisterEvent;
import nightkosh.forged_in_blocks.FiBConfigs.RecipeMode;
import nightkosh.forged_in_blocks.FiBModInfo;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
@EventBusSubscriber(modid = FiBModInfo.ID)
public final class ModGameTests {

    private static final Map<Identifier, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

    private static void collectTests() {
        var mode = RecipeMode.valueOf(System.getProperty("forged_in_blocks.testMode", "BLOCKS"));
        TESTS.put(id("config/recipe_mode"), helper -> ConfigGameTests.recipeMode(helper, mode));
        TESTS.put(id("config/migration"), ConfigGameTests::migration);
        TESTS.put(id("config/anvil_price_ranges"), ConfigGameTests::anvilPriceRanges);
        TESTS.put(id("recipe_book/upgrades"), helper -> UpgradeBookGameTests.check(helper, mode));
        TESTS.put(id("assets/translations"), ItemAssetGameTests::translations);
        TESTS.put(id("assets/models"), ItemAssetGameTests::models);
        for (var recipe : CraftingGameTests.recipes()) {
            TESTS.put(id("craft/" + recipe.name()), helper -> {
                switch (mode) {
                    case VANILLA -> recipe.checkVanilla(helper);
                    case BLOCKS -> recipe.checkBlocks(helper);
                    case SMITHING -> {
                        if (recipe.name().equals("shield")) recipe.checkBlocks(helper);
                        else recipe.checkSmithing(helper);
                    }
                }
                helper.succeed();
            });
        }
        if (mode == RecipeMode.VANILLA) {
            TESTS.put(id("config/vanilla_repair"), ConfigGameTests::vanillaRepair);
            TESTS.put(id("config/vanilla_limit"), ConfigGameTests::vanillaLimit);
            TESTS.put(id("config/vanilla_wear"), ConfigGameTests::vanillaWear);
            return;
        }
        TESTS.put(id("anvil/enchanted_tool"), AnvilGameTests::enchantedTool);
        TESTS.put(id("anvil/named_tool"), AnvilGameTests::namedTool);
        TESTS.put(id("anvil/undamaged_tool"), AnvilGameTests::undamagedTool);
        TESTS.put(id("anvil/insufficient_experience"), AnvilGameTests::insufficientExperience);
        TESTS.put(id("anvil/cancel_repair"), AnvilGameTests::cancelRepair);
        TESTS.put(id("anvil/enchanted_book"), AnvilGameTests::enchantedBook);
        TESTS.put(id("anvil/combine_tools"), AnvilGameTests::combineTools);
        TESTS.put(id("anvil/rename"), AnvilGameTests::rename);
        TESTS.put(id("anvil/repair_materials"), AnvilGameTests::repairMaterials);
        TESTS.put(id("config/custom_prices"), ConfigGameTests::customPrices);
        TESTS.put(id("config/insufficient_materials"), ConfigGameTests::insufficientMaterials);
        TESTS.put(id("exploit/repeated_pickup"), AnvilExploitGameTests::repeatedPickup);
        TESTS.put(id("exploit/quick_move"), AnvilExploitGameTests::quickMove);
        TESTS.put(id("exploit/replace_material"), AnvilExploitGameTests::replaceMaterial);
        TESTS.put(id("exploit/remove_input"), AnvilExploitGameTests::removeInput);
        TESTS.put(id("exploit/close_menu"), AnvilExploitGameTests::closeMenu);
        TESTS.put(id("anvil/repair"), AnvilGameTests::repair);
        TESTS.put(id("anvil/invalid_material"), AnvilGameTests::invalidMaterial);
        TESTS.put(id("anvil/expensive_repair"), AnvilGameTests::expensiveRepair);
        TESTS.put(id("anvil/unbreakable"), AnvilGameTests::unbreakable);
        if (mode == RecipeMode.SMITHING) {
            TESTS.put(id("smithing/chainmail"), CraftingGameTests::chainmail);
        } else {
            TESTS.put(id("resources"), ResourceGameTests::checkResources);
        }
        TESTS.put(id("mod_files"), ResourceGameTests::checkModFiles);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(FiBModInfo.ID, path);
    }

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        if (GameTestHooks.isGametestEnabled()) {
            event.register(Registries.TEST_FUNCTION, registry -> {
                collectTests();
                TESTS.forEach(registry::register);
            });
        }
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(id("default"));
        for (var name : TESTS.keySet()) {
            event.registerTest(name, new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, name),
                    new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 20, 0, true)));
        }
    }

}
