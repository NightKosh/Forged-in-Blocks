package nightkosh.forged_in_blocks.gametest;

import com.google.gson.JsonParser;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;
import nightkosh.forged_in_blocks.FiBModInfo;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Forged in Blocks
 *
 * @author NightKosh
 * @license Lesser GNU Public License v3 (http://www.gnu.org/licenses/lgpl.html)
 */
final class ResourceGameTests {

    static final String PACK = "mod/" + FiBModInfo.ID + ":data/" + FiBModInfo.ID + "/datapacks/overrides";

    static void checkModFiles(GameTestHelper helper) {
        var contents = ModList.get().getModContainerById(FiBModInfo.ID).orElseThrow()
                .getModInfo().getOwningFile().getFile().getContents();
        for (var path : List.of("pack.mcmeta", "data/" + FiBModInfo.ID + "/datapacks/overrides/pack.mcmeta",
                FiBModInfo.ID + ".mixins.json", "logo.png", "META-INF/neoforge.mods.toml")) {
            var file = contents.get(path);
            helper.assertTrue(file != null, "Missing mod file " + path);
            try (var stream = file.open()) {
                if (path.endsWith(".png")) {
                    helper.assertTrue(ImageIO.read(stream) != null, "Invalid image " + path);
                } else if (path.endsWith(".toml")) {
                    helper.assertTrue(stream.read() != -1, "Empty file " + path);
                } else {
                    var json = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
                    var field = path.endsWith(".mcmeta") ? "pack" : "mixins";
                    helper.assertTrue(json.has(field), "Missing " + field + " in " + path);
                }
            } catch (IOException e) {
                helper.fail("Cannot read " + path + ": " + e.getMessage());
            }
        }
        helper.succeed();
    }

    static void checkSmithingPack(GameTestHelper helper, boolean expected) {
        var server = helper.getLevel().getServer();
        var pack = "mod/" + FiBModInfo.ID + ":data/" + FiBModInfo.ID + "/datapacks/smithing";
        helper.assertTrue(server.getPackRepository().getSelectedIds().contains(pack) == expected,
                "Unexpected smithing pack selection");
        var path = Identifier.fromNamespaceAndPath(FiBModInfo.ID, "recipe/upgrade/upgrade_copper_v1.json");
        helper.assertTrue(server.getResourceManager().getResource(path).isPresent() == expected,
                "Unexpected upgrade recipe availability");
    }

    static void checkResources(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        helper.assertTrue(server.getPackRepository().getSelectedIds().contains(PACK), "Inactive pack " + PACK);
        checkSmithingPack(helper, false);
        var resources = server.getResourceManager();
        for (var recipe : CraftingGameTests.recipes()) {
            var path = Identifier.withDefaultNamespace("recipe/" + recipe.name() + ".json");
            var resource = resources.getResource(path);
            helper.assertTrue(resource.isPresent(), "Missing resource " + path);
            var source = resource.orElseThrow().sourcePackId();
            helper.assertTrue(PACK.equals(source), path + " loaded from " + source);
        }
        helper.succeed();
    }

}
