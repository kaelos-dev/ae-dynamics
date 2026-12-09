package net.kaelos.aedynamics.datagen.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.kaelos.aedynamics.AED;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModPartModelProvider implements DataProvider {
    private static final String[] STATUS_INDICATOR_FACES = {"east", "west", "up", "down"};

    private final PackOutput.PathProvider modelPaths;
    private final PackOutput.PathProvider partPaths;

    public ModPartModelProvider(PackOutput output) {
        this.modelPaths = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "models/part");
        this.partPaths = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "ae2/parts");
    }

    @Override
    public @NotNull CompletableFuture<?> run(@NotNull CachedOutput cache) {
        List<CompletableFuture<?>> futures = new ArrayList<>();

        // Part geometry models (assets/aedynamics/models/part/*.json)
        saveModel(cache, futures, "advanced_pattern_provider_base", advancedPatternProviderBase());
        saveModel(cache, futures, "advanced_pattern_provider_off", statusIndicator(modLoc("part/monitor_sides_status_off"), -1, false));
        saveModel(cache, futures, "advanced_pattern_provider_on", statusIndicator(modLoc("part/monitor_sides_status_on"), 1, true));
        saveModel(cache, futures, "advanced_pattern_provider_has_channel", statusIndicator(modLoc("part/monitor_sides_status_on"), 2, true));

        saveModel(cache, futures, "extreme_pattern_terminal_base", extremePatternTerminalBase());
        saveModel(cache, futures, "extreme_pattern_terminal_off", extremePatternTerminalOff());
        saveModel(cache, futures, "extreme_pattern_terminal_on", extremePatternTerminalOn());

        // AE2 26.1.2 part model definitions (assets/aedynamics/ae2/parts/*.json)
        savePartDef(cache, futures, "advanced_pattern_provider_part", advancedPatternProviderPartDef());
        savePartDef(cache, futures, "extreme_pattern_terminal", extremePatternTerminalPartDef());

        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private void saveModel(CachedOutput cache, List<CompletableFuture<?>> futures, String name, JsonObject json) {
        Path path = this.modelPaths.json(modLoc(name));
        futures.add(DataProvider.saveStable(cache, json, path));
    }

    private void savePartDef(CachedOutput cache, List<CompletableFuture<?>> futures, String name, JsonObject json) {
        Path path = this.partPaths.json(modLoc(name));
        futures.add(DataProvider.saveStable(cache, json, path));
    }

    private JsonObject advancedPatternProviderBase() {
        Identifier sides = modLoc("part/advanced_pattern_provider_sides");
        Identifier sidesStatus = modLoc("part/monitor_sides_status");
        Identifier back = modLoc("part/advanced_pattern_provider_back");
        Identifier front = modLoc("part/advanced_pattern_provider");

        JsonObject json = new JsonObject();
        JsonObject textures = new JsonObject();
        textures.addProperty("sides", sides.toString());
        textures.addProperty("sidesStatus", sidesStatus.toString());
        textures.addProperty("particle", back.toString());
        textures.addProperty("back", back.toString());
        textures.addProperty("front", front.toString());
        json.add("textures", textures);

        JsonArray elements = new JsonArray();

        JsonObject el1 = element(2, 2, 0, 14, 14, 2);
        JsonObject faces1 = new JsonObject();
        faces1.add("north", face("#front", 2, 2, 14, 14));
        faces1.add("east", face("#sides", 14, 2, 16, 14));
        faces1.add("south", face("#back", 2, 2, 14, 14));
        faces1.add("west", face("#sides", 0, 2, 2, 14));
        faces1.add("up", face("#sides", 2, 0, 14, 2));
        faces1.add("down", face("#sides", 2, 14, 14, 16));
        el1.add("faces", faces1);
        elements.add(el1);

        JsonObject el2 = element(5, 5, 3, 11, 11, 4);
        JsonObject faces2 = new JsonObject();
        faces2.add("north", face("#front", 5, 5, 11, 11));
        faces2.add("east", face("#sides", 12, 5, 13, 11));
        faces2.add("south", face("#back", 5, 5, 11, 11));
        faces2.add("west", face("#sides", 3, 5, 4, 11));
        faces2.add("up", face("#sides", 5, 3, 11, 4));
        faces2.add("down", face("#sides", 5, 12, 11, 13));
        el2.add("faces", faces2);
        elements.add(el2);

        JsonObject el3 = element(5, 5, 2, 11, 11, 3);
        JsonObject faces3 = new JsonObject();
        faces3.add("east", face("#sidesStatus", 13, 5, 14, 11));
        faces3.add("south", face("#back", 5, 5, 11, 11));
        faces3.add("west", face("#sidesStatus", 2, 5, 3, 11));
        faces3.add("up", face("#sidesStatus", 5, 2, 11, 3));
        faces3.add("down", face("#sidesStatus", 5, 13, 11, 14));
        el3.add("faces", faces3);
        elements.add(el3);

        json.add("elements", elements);
        return json;
    }

    private JsonObject statusIndicator(Identifier indicatorTexture, int tintIndex, boolean emissive) {
        JsonObject json = new JsonObject();
        json.addProperty("render_type", "minecraft:cutout");
        JsonObject textures = new JsonObject();
        textures.addProperty("indicator", indicatorTexture.toString());
        textures.addProperty("particle", "#indicator");
        json.add("textures", textures);

        JsonArray elements = new JsonArray();
        JsonObject el = element(5, 5, 2, 11, 11, 3);
        JsonObject faces = new JsonObject();
        for (String faceName : STATUS_INDICATOR_FACES) {
            JsonObject f = new JsonObject();
            f.addProperty("texture", "#indicator");
            if (tintIndex >= 0) {
                f.addProperty("tintindex", tintIndex);
            }
            if (emissive) {
                JsonObject neoforgeData = new JsonObject();
                neoforgeData.addProperty("light_emission", 15);
                f.add("neoforge_data", neoforgeData);
            }
            faces.add(faceName, f);
        }
        el.add("faces", faces);
        elements.add(el);
        json.add("elements", elements);
        return json;
    }

    private JsonObject extremePatternTerminalBase() {
        Identifier sides = modLoc("part/monitor_sides");
        Identifier back = modLoc("part/monitor_back");
        Identifier front = modLoc("part/monitor_front");

        JsonObject json = new JsonObject();
        json.addProperty("parent", "ae2:part/display_base");
        JsonObject textures = new JsonObject();
        textures.addProperty("sides", sides.toString());
        textures.addProperty("back", back.toString());
        textures.addProperty("front", front.toString());
        textures.addProperty("particle", back.toString());
        json.add("textures", textures);
        return json;
    }

    private JsonObject extremePatternTerminalOff() {
        JsonObject json = new JsonObject();
        json.addProperty("parent", "ae2:part/display_off");
        JsonObject textures = new JsonObject();
        textures.addProperty("lightsBright", modLoc("part/extreme_pattern_encoding_terminal_bright").toString());
        textures.addProperty("lightsMedium", modLoc("part/extreme_pattern_encoding_terminal_medium").toString());
        textures.addProperty("lightsDark", modLoc("part/extreme_pattern_encoding_terminal_dark").toString());
        json.add("textures", textures);
        return json;
    }

    private JsonObject extremePatternTerminalOn() {
        JsonObject json = new JsonObject();
        json.addProperty("render_type", "minecraft:cutout");
        JsonObject textures = new JsonObject();
        textures.addProperty("lightsBright", modLoc("part/extreme_pattern_encoding_terminal_bright").toString());
        textures.addProperty("lightsMedium", modLoc("part/extreme_pattern_encoding_terminal_medium").toString());
        textures.addProperty("lightsDark", modLoc("part/extreme_pattern_encoding_terminal_dark").toString());
        textures.addProperty("particle", "#lightsMedium");
        json.add("textures", textures);

        JsonArray elements = new JsonArray();
        elements.add(emissiveNorthElement("#lightsBright", 3));
        elements.add(emissiveNorthElement("#lightsMedium", 2));
        elements.add(emissiveNorthElement("#lightsDark", 1));
        json.add("elements", elements);
        return json;
    }

    private JsonObject advancedPatternProviderPartDef() {
        JsonArray models = new JsonArray();
        models.add(staticPartModel("aedynamics:part/advanced_pattern_provider_base"));
        models.add(statusIndicatorPartModel(
                "aedynamics:part/advanced_pattern_provider_has_channel",
                "aedynamics:part/advanced_pattern_provider_on",
                "aedynamics:part/advanced_pattern_provider_off"
        ));
        return compositePartDef(models);
    }

    private JsonObject extremePatternTerminalPartDef() {
        JsonArray models = new JsonArray();
        models.add(staticPartModel("aedynamics:part/extreme_pattern_terminal_base"));
        models.add(statusIndicatorPartModel(
                "aedynamics:part/extreme_pattern_terminal_on",
                "aedynamics:part/extreme_pattern_terminal_on",
                "aedynamics:part/extreme_pattern_terminal_off"
        ));
        models.add(statusIndicatorPartModel(
                "ae2:part/display_status_has_channel",
                "ae2:part/display_status_on",
                "ae2:part/display_status_off"
        ));
        return compositePartDef(models);
    }

    private static JsonObject compositePartDef(JsonArray models) {
        JsonObject model = new JsonObject();
        model.addProperty("type", "ae2:composite");
        model.add("models", models);

        JsonObject root = new JsonObject();
        root.add("model", model);
        return root;
    }

    private static JsonObject staticPartModel(String modelId) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", "ae2:model");
        obj.addProperty("model", modelId);
        return obj;
    }

    private static JsonObject statusIndicatorPartModel(String active, String powered, String unpowered) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", "ae2:status_indicator");
        obj.addProperty("active", active);
        obj.addProperty("powered", powered);
        obj.addProperty("unpowered", unpowered);
        return obj;
    }

    private static JsonObject emissiveNorthElement(String textureRef, int tintIndex) {
        JsonObject el = element(2, 2, 0, 14, 14, 2);
        JsonObject north = new JsonObject();
        north.addProperty("texture", textureRef);
        north.addProperty("tintindex", tintIndex);
        JsonObject neoforgeData = new JsonObject();
        neoforgeData.addProperty("light_emission", 15);
        north.add("neoforge_data", neoforgeData);

        JsonObject faces = new JsonObject();
        faces.add("north", north);
        el.add("faces", faces);
        return el;
    }

    private static JsonObject element(int x1, int y1, int z1, int x2, int y2, int z2) {
        JsonObject el = new JsonObject();
        el.add("from", intArray(x1, y1, z1));
        el.add("to", intArray(x2, y2, z2));
        return el;
    }

    private static JsonObject face(String texture, int u1, int v1, int u2, int v2) {
        JsonObject f = new JsonObject();
        f.add("uv", intArray(u1, v1, u2, v2));
        f.addProperty("texture", texture);
        return f;
    }

    private static JsonArray intArray(int... values) {
        JsonArray arr = new JsonArray();
        for (int v : values) {
            arr.add(v);
        }
        return arr;
    }

    private static Identifier modLoc(String path) {
        return Identifier.fromNamespaceAndPath(AED.MOD_ID, path);
    }

    @Override
    public @NotNull String getName() {
        return "Part Models: " + AED.MOD_ID;
    }
}
