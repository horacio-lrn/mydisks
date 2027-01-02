package com.mydisks.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.mydisks.MyDisks.LOGGER;

/**
 * config/mydisks/config.json
 *
 * {
 *   "enable_resource_pack": true
 * }
 *
 * When the key is missing, the user is asked once on startup. When it is
 * false, the pack is generated but never enabled automatically.
 */
final class PackConfig {
    private static final String KEY = "enable_resource_pack";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private PackConfig() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("mydisks").resolve("config.json");
    }

    /** Returns the saved choice, or null when the user has not been asked yet. */
    static Boolean readEnabled() {
        Path file = file();
        if (!Files.isRegularFile(file)) {
            return null;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject json = GSON.fromJson(reader, JsonObject.class);
            if (json == null || !json.has(KEY) || !json.get(KEY).isJsonPrimitive()) {
                return null;
            }
            return json.get(KEY).getAsBoolean();
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read {}, treating the resource pack choice as unset", file, e);
            return null;
        }
    }

    static void writeEnabled(boolean enabled) {
        Path file = file();
        JsonObject json = new JsonObject();
        json.addProperty(KEY, enabled);
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, GSON.toJson(json).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            LOGGER.error("Could not save {}", file, e);
        }
    }
}
