package nightkosh.forged_in_blocks.gametest;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.fml.ModList;
import net.neoforged.fml.jarcontents.JarContents;
import nightkosh.forged_in_blocks.FiBItems;
import nightkosh.forged_in_blocks.FiBModInfo;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.TreeSet;

final class ItemAssetGameTests {
    private static final String ROOT = "assets/" + FiBModInfo.ID + "/";
    private static final Set<String> LANGUAGES = Set.of(
            "cs_cz", "de_de", "en_us", "es_es", "es_mx", "fr_fr", "hu_hu", "id_id", "it_it", "ja_jp",
            "ko_kr", "nl_nl", "pl_pl", "pt_br", "ru_ru", "tr_tr", "uk_ua", "vi_vn", "zh_cn", "zh_tw");
    private static final Gson JSON = new GsonBuilder().setStrictness(Strictness.STRICT).create();

    private static JarContents assets() {
        return ModList.get().getModContainerById(FiBModInfo.ID).orElseThrow()
                .getModInfo().getOwningFile().getFile().getContents();
    }

    private static InputStream open(JarContents files, String path) throws IOException {
        var stream = files.openFile(path);
        if (stream == null) throw new FileNotFoundException("Missing resource " + path);
        return stream;
    }

    private static JsonObject readJson(JarContents files, String path) {
        try (var reader = new InputStreamReader(open(files, path), StandardCharsets.UTF_8.newDecoder())) {
            var json = JSON.fromJson(reader, JsonObject.class);
            if (json == null) throw new IllegalArgumentException("Expected a JSON object");
            return json;
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Cannot read " + path + ": " + e.getMessage(), e);
        }
    }

    static void translations(GameTestHelper helper) {
        var files = assets();
        var paths = new TreeSet<String>();
        for (String language : LANGUAGES) paths.add(ROOT + "lang/" + language + ".json");
        // Check newly added translations as well as guarding against a deleted language.
        files.visitContent(ROOT + "lang", (path, file) -> {
            if (path.endsWith(".json")) paths.add(path);
        });
        var english = ROOT + "lang/en_us.json";
        var reference = readJson(files, english);
        var required = new TreeSet<String>();
        required.add("tab." + FiBModInfo.ID);
        FiBItems.ITEMS_REGISTER.getEntries().forEach(item -> required.add(item.get().getDescriptionId()));
        for (String key : required) helper.assertTrue(reference.has(key), english + " missing " + key);
        for (String path : paths) {
            var json = path.equals(english) ? reference : readJson(files, path);
            for (String key : reference.keySet()) {
                var value = json.get(key);
                helper.assertTrue(value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
                        && !value.getAsString().isBlank(), path + " missing or invalid translation for " + key);
            }
            for (String key : json.keySet()) helper.assertTrue(reference.has(key), path + " unexpected key " + key);
        }
        helper.succeed();
    }

    static void models(GameTestHelper helper) {
        var files = assets();
        for (var item : FiBItems.ITEMS_REGISTER.getEntries()) {
            String name = item.getId().getPath();
            String expected = FiBModInfo.ID + ":item/" + name;
            String definition = ROOT + "items/" + name + ".json";
            var model = readJson(files, definition).get("model");
            helper.assertTrue(model != null && model.isJsonObject(), definition + " missing model object");
            checkField(helper, definition, model.getAsJsonObject(), "type", "minecraft:model");
            checkField(helper, definition, model.getAsJsonObject(), "model", expected);

            String path = ROOT + "models/item/" + name + ".json";
            var json = readJson(files, path);
            checkField(helper, path, json, "parent", "minecraft:item/netherite_upgrade_smithing_template");
            var textures = json.get("textures");
            helper.assertTrue(textures != null && textures.isJsonObject(), path + " missing textures object");
            checkField(helper, path, textures.getAsJsonObject(), "layer0", expected);
        }
        helper.succeed();
    }

    private static void checkField(GameTestHelper helper, String path, JsonObject json, String key, String expected) {
        var value = json.get(key);
        helper.assertTrue(value != null && value.isJsonPrimitive() && expected.equals(value.getAsString()),
                path + " expected " + key + " = " + expected + ", got " + value);
    }
}
