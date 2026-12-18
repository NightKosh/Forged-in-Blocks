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
import nightkosh.forged_in_blocks.ModInfo;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
@EventBusSubscriber(modid = ModInfo.ID)
public final class ModGameTests {

    private static final Map<Identifier, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

    private static void collectTests() {
        TESTS.put(id("anvil/repair"), AnvilGameTests::repair);
        TESTS.put(id("anvil/invalid_material"), AnvilGameTests::invalidMaterial);
        TESTS.put(id("anvil/expensive_repair"), AnvilGameTests::expensiveRepair);
        TESTS.put(id("anvil/unbreakable"), AnvilGameTests::unbreakable);
        CraftingGameTests.recipes().forEach(recipe ->
                TESTS.put(id("craft/" + recipe.name()), recipe::test));
        TESTS.put(id("resources"), ResourceGameTests::checkResources);
        TESTS.put(id("mod_files"), ResourceGameTests::checkModFiles);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ModInfo.ID, path);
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
