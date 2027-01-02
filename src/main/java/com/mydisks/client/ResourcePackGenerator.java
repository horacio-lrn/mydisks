package com.mydisks.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mydisks.DiscLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.text.LiteralText;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import static com.mydisks.MyDisks.LOGGER;
import static com.mydisks.MyDisks.MOD_ID;

/**
 * Builds a resource pack in .minecraft/resourcepacks/MyDisks Generated that
 * gives every loaded disc its sound (sounds.json + .ogg), item model,
 * item texture (cover .png or a vanilla fallback) and translations, then
 * enables that pack and reloads resources.
 */
public final class ResourcePackGenerator {
    static final String PACK_FOLDER = "MyDisks Generated";
    private static final String ENABLED_ENTRY = "file/" + PACK_FOLDER;
    /** pack_format 6 is the resource pack format used by Minecraft 1.16.x. */
    private static final int PACK_FORMAT_1_16 = 6;
    private static final String FALLBACK_TEXTURE = "minecraft:item/music_disc_cat";
    private static final String GROUP_KEY = "itemGroup." + MOD_ID + ".discs";
    private static boolean askedThisSession = false;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ResourcePackGenerator() {
    }

    public static void generateAndEnable(MinecraftClient client, List<DiscLoader.LoadedDisc> discs) {
        Path packRoot = FabricLoader.getInstance().getGameDir()
                .resolve("resourcepacks")
                .resolve(PACK_FOLDER);
        try {
            generate(packRoot, discs);
        } catch (IOException e) {
            LOGGER.error("Could not generate the MyDisks resource pack in {}", packRoot, e);
            return;
        }
        Boolean choice = PackConfig.readEnabled();
        if (choice == null) {
            // Client start can run again after a resource reload, so ask at most once per game session.
            if (askedThisSession) {
                return;
            }
            askedThisSession = true;
            client.openScreen(new ConfirmScreen(
                    yes -> {
                        LOGGER.info("MyDisks resource pack prompt answered: {}", yes);
                        PackConfig.writeEnabled(yes);
                        client.openScreen(null);
                        if (yes) {
                            enable(client);
                        } else {
                            LOGGER.info("MyDisks resource pack left disabled by the player");
                        }
                    },
                    new LiteralText("MyDisks"),
                    new LiteralText("MyDisks necesita activar su paquete de recursos para que los discos tengan portada y suenen. "
                            + "¿Quieres activarlo ahora? Puedes cambiar esta elección en config/mydisks/config.json."),
                    new LiteralText("Activar"),
                    new LiteralText("No, lo haré yo")));
            return;
        }
        if (choice) {
            enable(client);
        } else {
            LOGGER.info("MyDisks resource pack not enabled (enable_resource_pack is false in config/mydisks/config.json)");
        }
    }

    static void generate(Path root, List<DiscLoader.LoadedDisc> discs) throws IOException {
        Path assets = root.resolve("assets").resolve(MOD_ID);

        writeJson(root.resolve("pack.mcmeta"), packMeta());

        JsonObject sounds = new JsonObject();
        JsonObject lang = new JsonObject();
        lang.addProperty(GROUP_KEY, "MyDisks");

        for (DiscLoader.LoadedDisc disc : discs) {
            String name = disc.identifier.getPath();

            copy(disc.soundFile, assets.resolve("sounds").resolve(name + ".ogg"));

            String texture = FALLBACK_TEXTURE;
            if (disc.coverFile != null) {
                copy(disc.coverFile, assets.resolve("textures").resolve("item").resolve(name + ".png"));
                texture = MOD_ID + ":item/" + name;
            }

            writeJson(assets.resolve("models").resolve("item").resolve(name + ".json"), itemModel(texture));
            sounds.add(name, soundEntry(name));

            String label = disc.artist.isEmpty() ? disc.title : disc.title + " - " + disc.artist;
            lang.addProperty("item." + MOD_ID + "." + name, label);
        }

        writeJson(assets.resolve("sounds.json"), sounds);
        writeFile(assets.resolve("lang").resolve("en_us.json"), GSON.toJson(lang));
        writeFile(assets.resolve("lang").resolve("es_es.json"), GSON.toJson(lang));
    }

    private static JsonObject packMeta() {
        JsonObject pack = new JsonObject();
        pack.addProperty("pack_format", PACK_FORMAT_1_16);
        pack.addProperty("description", "Generated by MyDisks. Do not edit; it is rebuilt on every start.");
        JsonObject root = new JsonObject();
        root.add("pack", pack);
        return root;
    }

    private static JsonObject itemModel(String texture) {
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", texture);
        JsonObject model = new JsonObject();
        model.addProperty("parent", "item/generated");
        model.add("textures", textures);
        return model;
    }

    private static JsonObject soundEntry(String name) {
        JsonObject sound = new JsonObject();
        sound.addProperty("name", MOD_ID + ":" + name);
        sound.addProperty("stream", true);
        JsonArray sounds = new JsonArray();
        sounds.add(sound);
        JsonObject entry = new JsonObject();
        entry.add("sounds", sounds);
        return entry;
    }

    /**
     * Minecraft loads packs from its ResourcePackManager, not from the options
     * list. The pack was created after the manager scanned the folder, so scan
     * again, enable it in the manager, then store the same list in the options.
     */
    private static void enable(MinecraftClient client) {
        ResourcePackManager manager = client.getResourcePackManager();
        manager.scanPacks();
        List<String> enabled = new ArrayList<>(manager.getEnabledNames());
        if (enabled.contains(ENABLED_ENTRY)) {
            LOGGER.info("MyDisks resource pack already enabled, no reload needed");
            return;
        }
        enabled.add(ENABLED_ENTRY);
        manager.setEnabledProfiles(enabled);
        client.options.resourcePacks.clear();
        client.options.resourcePacks.addAll(enabled);
        client.options.write();
        client.reloadResources();
        LOGGER.info("MyDisks resource pack enabled in the manager and resources reloaded");
    }

    private static void writeJson(Path file, Object json) throws IOException {
        writeFile(file, GSON.toJson(json));
    }

    private static void writeFile(Path file, String content) throws IOException {
        Files.createDirectories(file.getParent());
        Files.write(file, content.getBytes(StandardCharsets.UTF_8));
    }

    private static void copy(Path source, Path target) throws IOException {
        Files.createDirectories(target.getParent());
        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
    }

    /** Removes only the generated pack folder, never anything else. */
    private static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(root)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.delete(path);
                } catch (IOException e) {
                    throw new RuntimeException("Could not delete " + path, e);
                }
            });
        }
    }
}
