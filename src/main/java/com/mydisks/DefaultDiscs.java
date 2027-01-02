package com.mydisks;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.mydisks.MyDisks.LOGGER;

/**
 * Ships a few ready-to-use discs inside the JAR. Each bundled folder holds a
 * disc.json plus the audio and optional cover it names. On startup each folder
 * is copied into config/mydisks/discs/ if it does not exist yet. Folders that
 * already exist are never touched, so user edits are kept.
 */
public final class DefaultDiscs {
    private static final String RESOURCE_ROOT = "/mydisks_defaults/";
    private static final String[] DISC_IDS = {"noemtreuenaldiari", "mebegutelcervell"};
    private static final Gson GSON = new Gson();

    private DefaultDiscs() {
    }

    public static void extractMissing(Path discsRoot) {
        for (String id : DISC_IDS) {
            Path target = discsRoot.resolve(id);
            if (Files.exists(target)) {
                continue;
            }
            try {
                String base = RESOURCE_ROOT + id + "/";
                DiscLoader.DiscJson data = readDiscJson(base + "disc.json");
                Files.createDirectories(target);
                copyResource(base + "disc.json", target.resolve("disc.json"));
                copyResource(base + data.sound, target.resolve(data.sound));
                if (data.cover != null && !data.cover.isEmpty()) {
                    copyResource(base + data.cover, target.resolve(data.cover));
                }
                LOGGER.info("Created default disc folder '{}'", id);
            } catch (IOException | IllegalStateException | JsonParseException e) {
                LOGGER.error("Could not create default disc folder '{}'", id, e);
            }
        }
    }

    private static DiscLoader.DiscJson readDiscJson(String resource) throws IOException {
        try (Reader reader = new InputStreamReader(openResource(resource), StandardCharsets.UTF_8)) {
            DiscLoader.DiscJson data = GSON.fromJson(reader, DiscLoader.DiscJson.class);
            if (data == null || data.sound == null || data.sound.isEmpty()) {
                throw new IllegalStateException("Bundled " + resource + " has no 'sound' field");
            }
            return data;
        }
    }

    private static void copyResource(String resource, Path target) throws IOException {
        try (InputStream in = openResource(resource)) {
            Files.copy(in, target);
        }
    }

    private static InputStream openResource(String resource) throws IOException {
        InputStream in = DefaultDiscs.class.getResourceAsStream(resource);
        if (in == null) {
            throw new IOException("Missing bundled resource " + resource);
        }
        return in;
    }
}
